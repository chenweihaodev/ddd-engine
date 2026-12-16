package com.wayne.ddd.starter.autoconfigure;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.DomainEventRegistry;
import com.wayne.ddd.core.event.DomainEventSerializer;
import com.wayne.ddd.starter.event.codec.DefaultEventCodec;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.context.annotation.Bean;

import java.util.List;

@AutoConfiguration
@AutoConfigureAfter({EventRegistryAutoConfiguration.class, EventSerializerAutoConfiguration.class})
public class EventCodecAutoConfiguration {

    @Bean
    public DomainEventCodec domainEventCodec(List<DomainEventRegistry> registries, List<DomainEventSerializer> serializers) {
        return new DefaultEventCodec(registries, serializers);
    }

}
