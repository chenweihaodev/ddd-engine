package com.wayne.ddd.starter.autoconfigure;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.wayne.ddd.starter.common.DddMetaObjectHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@AutoConfiguration
public class DddEngineAutoConfiguration {

    @Bean
    @ConditionalOnClass(name = "com.fasterxml.jackson.databind.ObjectMapper")
    public ObjectMapper dddObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();

        // 注册 Java 8 日期时间模块
        objectMapper.registerModule(new JavaTimeModule());

        // 禁用将日期序列化为时间戳
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 其他配置
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return objectMapper;
    }

    @ConditionalOnClass(name = "org.springframework.data.redis.core.RedisTemplate")
    public static class RedisAutoConfiguration {
        @Bean
        public RedisTemplate<String, Object> dddRedisTemplate(RedisConnectionFactory connectionFactory, @Autowired(required = false) ObjectMapper dddObjectMapper) {
            RedisTemplate<String, Object> template = new RedisTemplate<>();
            template.setConnectionFactory(connectionFactory);

            // 使用String的序列化方式
            template.setKeySerializer(new StringRedisSerializer());
            template.setHashKeySerializer(new StringRedisSerializer());

            // 使用Jackson2JsonRedisSerialize 替换默认序列化
            if (dddObjectMapper != null) {
                Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(dddObjectMapper, Object.class);
                template.setValueSerializer(serializer);
                template.setHashValueSerializer(serializer);
            }

            template.afterPropertiesSet();
            return template;
        }
    }

    @ConditionalOnClass(name = "com.baomidou.mybatisplus.core.mapper.BaseMapper")
    public static class MybatisAutoConfiguration {

        @Bean
        public MetaObjectHandler metaObjectHandler() {
            return new DddMetaObjectHandler();
        }
    }

}
