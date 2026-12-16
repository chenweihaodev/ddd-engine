package com.wayne.ddd.demo.domain.model;

import com.wayne.ddd.core.domain.BaseId;

import java.util.Random;

public record WalletId  (
    String value
) implements BaseId<String> {

    private static final String PREFIX = "WLT";

    public static WalletId generate() {
        String value = PREFIX + (new Random().nextInt(900000) + 100000);
        return new WalletId(value);
    }

    public static WalletId valueOf(String value) {
        return new WalletId(value);
    }

    @Override
    public String getValue() {
        return value;
    }
}
