package com.wayne.ddd.core.repository;

import java.time.LocalDateTime;

public interface ITemporalRepository<T, ID> extends IRepository<T, ID>{

    T findById(ID id,  LocalDateTime occurredOn);

    T findById(ID id, int version);
}
