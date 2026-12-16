package com.wayne.ddd.starter.autoconfigure;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.repository.EventStore;
import com.wayne.ddd.starter.reposiroty.DefaultMybatisEventStore;
import com.wayne.ddd.starter.reposiroty.po.EventRecordMapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@AutoConfigureAfter({EventCodecAutoConfiguration.class})
public class RepositoryAutoConfiguration {

    @ConditionalOnClass(name = "com.baomidou.mybatisplus.core.mapper.BaseMapper")
    @MapperScan(basePackageClasses = EventRecordMapper.class)
    public static class OutboxMybatisAutoConfiguration {

        @Bean
        public EventStore eventStore(DomainEventCodec eventCodec) {
            return new DefaultMybatisEventStore(eventCodec);
        }
    }

}
