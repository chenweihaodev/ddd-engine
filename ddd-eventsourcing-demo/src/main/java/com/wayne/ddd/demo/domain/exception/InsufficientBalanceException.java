package com.wayne.ddd.demo.domain.exception;

import com.wayne.ddd.core.exception.DomainException;

public class InsufficientBalanceException extends DomainException {

    public InsufficientBalanceException() {
        super("wallet.insufficient.balance", new Object[]{}, "钱包余额不足");
    }
}
