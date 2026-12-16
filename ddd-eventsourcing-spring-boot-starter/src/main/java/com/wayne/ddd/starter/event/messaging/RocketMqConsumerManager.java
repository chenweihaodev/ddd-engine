package com.wayne.ddd.starter.event.messaging;

import com.wayne.ddd.starter.properties.MessagingProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.consumer.FilterExpression;
import org.apache.rocketmq.client.apis.consumer.FilterExpressionType;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.apache.rocketmq.client.core.RocketMQListener;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
public class RocketMqConsumerManager implements InitializingBean, DisposableBean {

    private final ClientConfiguration clientConfiguration;
    private final RocketMQListener mqListener;
    private List<MessagingProperties.ListenerConfig> listeners;
    List<PushConsumer> activeConsumers = new ArrayList<>();

    public RocketMqConsumerManager(ClientConfiguration clientConfiguration, MessagingProperties properties, RocketMQListener mqListener) {
        this.clientConfiguration = clientConfiguration;
        this.listeners = properties.getListeners();
        this.mqListener = mqListener;
    }

    @Override
    public void afterPropertiesSet() {
        if (listeners == null || listeners.isEmpty()) return;

        ClientServiceProvider provider = ClientServiceProvider.loadService();

        for (MessagingProperties.ListenerConfig config : listeners) {
            try {
                FilterExpression filterExpression = new FilterExpression(
                        StringUtils.hasText(config.getTag()) ? config.getTag() : "*",
                        FilterExpressionType.TAG);

                PushConsumer pushConsumer = provider.newPushConsumerBuilder()
                        .setClientConfiguration(clientConfiguration)
                        .setConsumerGroup(config.getConsumerGroup())
                        .setSubscriptionExpressions(Collections.singletonMap(config.getTopic(), filterExpression))
                        .setMessageListener(mqListener)
                        .build();

                activeConsumers.add(pushConsumer);
                log.info("Started RocketMQ PushConsumer. Group: {}, Topic: {}", config.getConsumerGroup(), config.getTopic());
            } catch (ClientException e) {
                log.error("Failed to start RocketMQ PushConsumer. Group: {}, Topic: {}", config.getConsumerGroup(), config.getTopic(), e);
                throw new RuntimeException("RocketMQ Consumer initialization failed", e);
            }
        }
    }

    @Override
    public void destroy() {
        if (activeConsumers.isEmpty()) return;

        log.info("Stopping {} RocketMQ PushConsumers...", activeConsumers.size());
        for (PushConsumer consumer : activeConsumers) {
            try {
                consumer.close();
                log.info("RocketMQ PushConsumer closed successfully.");
            } catch (Exception e) {
                log.error("Error occurred while closing RocketMQ PushConsumer.", e);
            }
        }
        activeConsumers.clear();
    }
}
