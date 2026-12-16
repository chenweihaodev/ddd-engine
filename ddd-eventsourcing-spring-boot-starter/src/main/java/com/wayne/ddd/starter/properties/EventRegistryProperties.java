package com.wayne.ddd.starter.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ddd.event.registry")
public class EventRegistryProperties {

    /**
     * 开启自动注册
     */
    private boolean autoRegister = false;

    /**
     * 扫描事件包
     */
    private String[] basePackage;


}
