package com.wayne.ddd.starter.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "ddd.event.messaging")
public class MessagingProperties {

    private String defaultTopic = "ddd-domain-events";

    private String tagFormat = "{aggregateType}:{eventType}";

    private boolean enableFifo = false;

    private List<ListenerConfig> listeners = new ArrayList<>();

    @Data
    public static class ListenerConfig {
        private String topic;
        private String tag;
        private String consumerGroup;
    }
}
