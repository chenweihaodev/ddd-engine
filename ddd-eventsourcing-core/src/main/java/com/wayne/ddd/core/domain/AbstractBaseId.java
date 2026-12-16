package com.wayne.ddd.core.domain;

import java.util.Objects;

public abstract class AbstractBaseId<T> implements BaseId<T>{

    private final T value;

    protected AbstractBaseId(T value) {
        Objects.requireNonNull(value, String.format("the value of %s must not be null", this.getClass().getSimpleName()));
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AbstractBaseId<?> that = (AbstractBaseId<?>) o;
        return Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "[" + value + "]";
    }
}
