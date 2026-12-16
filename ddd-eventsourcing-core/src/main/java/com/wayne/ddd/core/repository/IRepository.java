package com.wayne.ddd.core.repository;

public interface IRepository<T, ID> {

    void save(T aggregate);

    T findById(ID id);
}
