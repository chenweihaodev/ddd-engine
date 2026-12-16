package com.wayne.ddd.starter.outbox;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.outbox.*;
import com.wayne.ddd.starter.event.publisher.EventPublisherRouter;
import com.wayne.ddd.starter.properties.OutboxProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
public class DefaultOutboxService implements OutboxService{

    private final OutboxStore outboxRepository;
    private final OutboxProperties outboxProperties;
    private final EventPublisherRouter eventPublisherRouter;
    private final DomainEventCodec eventCodec;

    public DefaultOutboxService(OutboxStore outboxRepository, OutboxProperties outboxProperties, EventPublisherRouter eventPublisherRouter, DomainEventCodec eventCodec) {
        this.outboxRepository = outboxRepository;
        this.outboxProperties = outboxProperties;
        this.eventPublisherRouter = eventPublisherRouter;
        this.eventCodec = eventCodec;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OutboxMessage> fetchPending() {
        return outboxRepository.findPending(outboxProperties.getBatchSize());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OutboxMessage> fetchRetryable() {
        return outboxRepository.findRetryable(outboxProperties.getBatchSize(), outboxProperties.getMaxAttempts(), LocalDateTime.now());
    }

    @Override
    @Transactional
    public int cleanupProcessed() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(outboxProperties.getRetentionDays());
        return outboxRepository.deleteProcessedBefore(cutoff);
    }

    @Override
    @Transactional
    public void record(OutboxMessage message) {
        try {
            outboxRepository.save(message);
        } catch (DuplicateKeyException e) {
            log.warn("Event {} already exists in outbox, skipping.", message.getEventId());
        }
    }

    @Override
    @Transactional
    public void recordAll(List<OutboxMessage> events) {
        if (CollectionUtils.isEmpty(events)) return;
        if (outboxProperties.isSaveBatch()) {
            // 如果发件箱表有 event_id 唯一索引，批量插入如果抛出异常，说明数据库已有该事件（极端并发下）
            // 为了不让整个批次回滚，可以在 Repository 层用 INSERT IGNORE 或 ON DUPLICATE KEY UPDATE
            outboxRepository.saveBatch(events);
            return;
        }
        events.forEach(this::record);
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
        message.markAsFailed(reason);
        outboxRepository.updateStatus(message, OutboxStatus.PROCESSING);

        if (message.getRetryCount() == outboxProperties.getAlertThreshold()) {
            // 防死循环：失败事件本身为告警事件，则不在触发告警
            if (AlertableEvent.class.isAssignableFrom(message.getPayload().getClass())) {
                return;
            }

            try {
                Class<? extends IDomainEvent> alertClass = outboxProperties.getAlertEventClass();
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
