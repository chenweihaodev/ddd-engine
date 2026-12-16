package com.wayne.ddd.starter.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wayne.ddd.core.event.DomainEventSerializer;
import com.wayne.ddd.starter.event.serializer.JacksonEventSerializer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@AutoConfiguration
public class EventSerializerAutoConfiguration {

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    @ConditionalOnClass(name = "com.fasterxml.jackson.databind.ObjectMapper")
    public DomainEventSerializer jacksonDomainEventSerializer(ObjectMapper dddObjectMapper) {
        return new JacksonEventSerializer(dddObjectMapper);
    }

}
