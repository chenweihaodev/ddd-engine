package com.wayne.ddd.core.domain;

public interface IAggregateRoot<ID> {

    ID getId();

    int getVersion();
}
