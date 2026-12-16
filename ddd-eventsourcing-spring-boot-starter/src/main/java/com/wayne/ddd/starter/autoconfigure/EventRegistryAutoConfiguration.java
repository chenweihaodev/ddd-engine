package com.wayne.ddd.starter.autoconfigure;

import com.wayne.ddd.core.event.DomainEventRegistry;
import com.wayne.ddd.starter.event.registry.AnnotationEventRegistry;
import com.wayne.ddd.starter.event.registry.BuiltInEventRegistry;
import com.wayne.ddd.starter.properties.EventRegistryProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@AutoConfiguration
@EnableConfigurationProperties(EventRegistryProperties.class)
public class EventRegistryAutoConfiguration {

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public BuiltInEventRegistry builtInEventRegistry() {
        return new BuiltInEventRegistry();
    }

    @Bean
    @ConditionalOnProperty(prefix = "ddd.event.registry", name = "auto-register", havingValue = "true")
    public DomainEventRegistry annotationEventRegistry(EventRegistryProperties properties) {
        return new AnnotationEventRegistry(properties.getBasePackage());
    }

}
