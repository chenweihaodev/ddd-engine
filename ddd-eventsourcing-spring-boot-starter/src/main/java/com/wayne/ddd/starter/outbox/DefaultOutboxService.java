package com.wayne.ddd.starter.outbox;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.exception.DuplicateOutboxEventException;
import com.wayne.ddd.core.outbox.*;
import com.wayne.ddd.starter.event.publisher.EventPublisherRouter;
import com.wayne.ddd.starter.properties.OutboxProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
public class DefaultOutboxService implements OutboxService{

    private final OutboxStore outboxRepository;
    private final OutboxProperties outboxProperties;
    private final EventPublisherRouter eventPublisherRouter;
    private final DomainEventCodec eventCodec;
    private final OutboxRetryPolicy retryPolicy;

    public DefaultOutboxService(OutboxStore outboxRepository, OutboxProperties outboxProperties, EventPublisherRouter eventPublisherRouter, DomainEventCodec eventCodec, OutboxRetryPolicy retryPolicy) {
        this.outboxRepository = outboxRepository;
        this.outboxProperties = outboxProperties;
        this.eventPublisherRouter = eventPublisherRouter;
        this.eventCodec = eventCodec;
        this.retryPolicy = retryPolicy;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OutboxMessage> fetchPending() {
        return outboxRepository.findPending(outboxProperties.getBatch().getBatchSize());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OutboxMessage> fetchRetryable() {
        return outboxRepository.findRetryable(outboxProperties.getBatch().getBatchSize(), outboxProperties.getRetry().getMaxAttempts(), LocalDateTime.now());
    }

    @Override
    @Transactional
    public int cleanupProcessed() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(outboxProperties.getBatch().getRetentionDays());
        return outboxRepository.deleteProcessedBefore(cutoff);
    }

    @Override
    @Transactional
    public void record(OutboxMessage message) {
        try {
            outboxRepository.save(message);
        } catch (DuplicateKeyException e) {
            if (outboxProperties.getDuplicateStrategy() == DuplicateOutboxStrategy.THROW) {
                throw new DuplicateOutboxEventException(message.getEventId(), e);
            }
            log.warn("Event {} already exists in outbox, skipping.", message.getEventId());
        }
    }

    @Override
    @Transactional
    public void recordAll(List<OutboxMessage> messages) {
        if (CollectionUtils.isEmpty(messages)) return;
        if (outboxProperties.getBatch().isSaveBatch()) {
            try {
                outboxRepository.saveBatch(messages);
            } catch (DuplicateKeyException e) {
                if (outboxProperties.getDuplicateStrategy() == DuplicateOutboxStrategy.THROW) {
                    List<String> eventIds = messages.stream()
                            .map(OutboxMessage::getEventId)
                            .toList();
                    throw new DuplicateOutboxEventException(eventIds, e);
                }
                // IGNORE：降级逐条，避免整批被吞
                messages.forEach(this::record);
            }
            return;
        }
        messages.forEach(this::record);
    }

    @Override
    @Transactional(noRollbackFor = Exception.class, timeout = 30000)
    public boolean processMessage(OutboxMessage message) {
        TransactionStatus status = TransactionAspectSupport.currentTransactionStatus();

        // 标记为处理中
        if (!markAsProcessing(message)) return false;

        Object savepoint = status.createSavepoint();
        try {
            // 获取原事件
            IDomainEvent domainEvent = message.getPayload();

            // 路由发布
            eventPublisherRouter.route(domainEvent).forEach(publish -> publish.publish(domainEvent));

            markAsProcessed(message);
            return true;
        } catch (Exception e) {
            log.error("Outbox process exception for event ID: " + message.getEventId(), e);
            status.rollbackToSavepoint(savepoint);
            markAsFailed(message, e.getMessage());
            return false;
        } finally {
            status.releaseSavepoint(savepoint);
        }
    }

    /**
     * 状态机操作：利用乐观锁（通过预期的状态值）防止并发
     * @param message
     * @return
     */
    private boolean markAsProcessing(OutboxMessage message) {
        OutboxStatus expected = message.getStatus();
        message.markAsProcessing();
        return outboxRepository.updateStatus(message, expected);
    }

    private void markAsProcessed(OutboxMessage message) {
        message.markAsProcessed();
        outboxRepository.updateStatus(message, OutboxStatus.PROCESSING);
    }

    private void markAsFailed(OutboxMessage message, String reason) {
        Duration delay = retryPolicy.nextDelay(message.getRetryCount());
        LocalDateTime nextRetryTime = LocalDateTime.now().plus(delay);
        message.markAsFailed(reason, nextRetryTime);
        outboxRepository.updateStatus(message, OutboxStatus.PROCESSING);

        if (message.getRetryCount() == outboxProperties.getRetry().getAlertThreshold()) {
            // 防死循环：失败事件本身为告警事件，则不在触发告警
            if (AlertableEvent.class.isAssignableFrom(message.getPayload().getClass())) {
                return;
            }

            try {
                Class<? extends IDomainEvent> alertClass = outboxProperties.getRetry().getAlertEventClass();
                IDomainEvent alertEvent = createAlertEvent(alertClass, message, reason);
                if (alertClass.getAnnotation(DomainEvent.class).useOutbox()) {
                    record(OutboxMessage.wrap(alertEvent));
                } else {
                    eventPublisherRouter.route(alertEvent).forEach(publish -> publish.publish(alertEvent));
                }
            } catch (Exception e) {
                // 此处吞噬掉异常，否则影响主业务
                log.error("Failed to publish outbox exception event", e);
            }
        }
    }

    private IDomainEvent createAlertEvent(Class<? extends IDomainEvent> clazz, OutboxMessage message, String error) {
        IDomainEvent originalEvent = message.getPayload();
        EventMetadata metadata = EventMetadata.of(clazz.getSimpleName(), originalEvent.aggregateType(), originalEvent.aggregateId(), originalEvent.version());
        IDomainEvent event = OutboxExceptionEvent.of(metadata, error, originalEvent.eventId(), originalEvent.eventType(), message.getRetryCount());
        return clazz == OutboxExceptionEvent.class ? event : eventCodec.decode(eventCodec.encode(event), clazz);
    }

}
