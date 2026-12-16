package com.wayne.ddd.demo.infrastructure.handler;

import com.wayne.ddd.demo.infrastructure.transformer.WalletDepositedContract;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WalletDepositHandler {

    @EventListener(WalletDepositedContract.class)
    public void on(WalletDepositedContract contract) {
        log.info("Process: " + contract.toString());
    }
}
