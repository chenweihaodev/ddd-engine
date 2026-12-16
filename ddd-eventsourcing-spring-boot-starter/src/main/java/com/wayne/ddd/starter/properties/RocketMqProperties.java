package com.wayne.ddd.starter.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.rocketmq.shaded.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ddd.event.rocketmq")
public class RocketMqProperties {

    @Value("${rocketmq.producer.endpoints:}")
    private String defaultProducerEndpoints;
    @Value("${rocketmq.producer.access-key:}")
    private String defaultProducerAccessKey;
    @Value("${rocketmq.producer.secret-key:}")
    private String defaultProducerSecretKey;
    @Value("${rocketmq.push-consumer.endpoints:${rocketmq.consumer.endpoints:}}")
    private String defaultConsumerEndpoints;
    @Value("${rocketmq.consumer.access-key:}")
    private String defaultConsumerAccessKey;
    @Value("${rocketmq.consumer.secret-key:}")
    private String defaultConsumerSecretKey;

    private ClientConfig producer = new ClientConfig();
    private ClientConfig consumer = new ClientConfig();

    public ClientConfig getProducer() {
        return new ClientConfig(
                StringUtils.defaultIfBlank(producer.getEndpoints(), defaultProducerEndpoints),
                StringUtils.defaultIfBlank(producer.getAccessKey(), defaultProducerAccessKey),
                StringUtils.defaultIfBlank(producer.getSecretKey(), defaultProducerSecretKey));
    }

    public ClientConfig getConsumer() {
        return new ClientConfig(
                StringUtils.defaultIfBlank(consumer.getEndpoints(), defaultConsumerEndpoints),
                StringUtils.defaultIfBlank(consumer.getAccessKey(), defaultConsumerAccessKey),
                StringUtils.defaultIfBlank(consumer.getSecretKey(), defaultConsumerSecretKey));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientConfig {
        private String endpoints;
        private String accessKey;
        private String secretKey;
    }
}
