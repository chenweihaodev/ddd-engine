package com.wayne.ddd.starter.event.registry;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.DomainEventRegistry;
import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;
import org.reflections.util.ConfigurationBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AnnotationEventRegistry implements DomainEventRegistry {

    private final Map<String, Class<? extends IDomainEvent>> eventTypeMap = new HashMap<>();

    public AnnotationEventRegistry(String... basePackage) {
        if (basePackage == null || basePackage.length == 0) {
            throw new IllegalArgumentException("Base packages cannot be empty");
        }

        Reflections reflections = new Reflections(new ConfigurationBuilder()
                .forPackages(basePackage)
                .setScanners(new SubTypesScanner(false)));

        Set<Class<? extends IDomainEvent>> eventClasses = reflections.getSubTypesOf(IDomainEvent.class);
        scanAnnotatedEventClasses(eventClasses);
    }

    private void scanAnnotatedEventClasses(Set<Class<? extends IDomainEvent>> eventClasses) {

        for (Class<? extends IDomainEvent> eventClass : eventClasses) {
            DomainEvent annotation = eventClass.getAnnotation(DomainEvent.class);
            if (annotation == null) {
                continue;
            }

            // 如果注解指定了别名，注册别名
            if (annotation.value() != null && !annotation.value().isBlank()) {
                register(annotation.value(), eventClass);
            }

            // 默认用全限定名注册（防止不同包下同名事件冲突）
            register(eventClass.getName(), eventClass);

            // 兼容类名注册
            register(eventClass.getSimpleName(), eventClass);
        }
    }

    private void register(String typeName, Class<? extends IDomainEvent> eventClass) {
        Class<? extends IDomainEvent> existing = eventTypeMap.putIfAbsent(typeName, eventClass);
        if (existing != null && !existing.equals(eventClass)) {
            throw new IllegalArgumentException(String.format(
                    "Duplicate event type registered: '%s'. Existing: %s, New: %s",
                    typeName, existing.getName(), eventClass.getName()));
        }
    }

    @Override
    public Class<? extends IDomainEvent> getEventClass(String eventType) {
        return eventTypeMap.get(eventType);
    }

}
