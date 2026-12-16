package com.wayne.ddd.starter.autoconfigure;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.messaging.DomainEventProducer;
import com.wayne.ddd.core.event.messaging.InboundEventTransformer;
import com.wayne.ddd.starter.event.messaging.RocketMqConsumerManager;
import com.wayne.ddd.starter.event.messaging.RocketMqDomainEventConsumer;
import com.wayne.ddd.starter.event.messaging.RocketMqDomainEventProducer;
import com.wayne.ddd.starter.properties.MessagingProperties;
import com.wayne.ddd.starter.properties.RocketMqProperties;
import org.apache.rocketmq.client.apis.*;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;

@AutoConfiguration
@ConditionalOnClass(name = "org.apache.rocketmq.client.apis.ClientServiceProvider")
@EnableConfigurationProperties({RocketMqProperties.class, MessagingProperties.class})
public class RocketMQAutoConfiguration {

    @Bean
    @ConditionalOnExpression("#{@environment.getProperty('rocketmq.producer.endpoints') != null || @environment.getProperty('ddd.event.rocketmq.producer.endpoints') != null}")
    public DomainEventProducer rocketMqDomainEventProducer(RocketMqProperties rocketMqProperties, MessagingProperties messagingProperties, DomainEventCodec eventCodec) throws ClientException {
        ClientConfiguration config = buildClientConfig(rocketMqProperties.getProducer());
        Producer producer = ClientServiceProvider.loadService().newProducerBuilder()
                .setClientConfiguration(config)
                .build();
        return new RocketMqDomainEventProducer(producer, eventCodec, messagingProperties);
    }

    @Bean
    @ConditionalOnProperty(name = "ddd.event.messaging.listeners[0].topic")
    public RocketMqDomainEventConsumer rocketMqDomainEventConsumer(DomainEventPublisher eventPublisher, DomainEventCodec eventCodec, List<InboundEventTransformer> transformers, MessagingProperties messagingProperties) {
        return new RocketMqDomainEventConsumer(eventPublisher, eventCodec, transformers, messagingProperties);
    }

    @Bean
    @ConditionalOnProperty(name = "ddd.event.messaging.listeners[0].topic")
    public RocketMqConsumerManager rocketMqConsumerManager(RocketMqProperties rocketMqProperties, MessagingProperties properties, RocketMqDomainEventConsumer messageListener) {
        ClientConfiguration clientConfiguration = buildClientConfig(rocketMqProperties.getConsumer());
        return new RocketMqConsumerManager(clientConfiguration, properties, messageListener);
    }

    private ClientConfiguration buildClientConfig(RocketMqProperties.ClientConfig config) {
        ClientConfigurationBuilder builder = ClientConfiguration.newBuilder()
                .setEndpoints(config.getEndpoints())
                .setRequestTimeout(Duration.ofSeconds(10));
        if (StringUtils.hasText(config.getAccessKey()) && StringUtils.hasText(config.getSecretKey())) {
            builder.setCredentialProvider(new StaticSessionCredentialsProvider(
                    config.getAccessKey(), config.getSecretKey()));
        }
        return builder.build();
    }
}
