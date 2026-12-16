package com.wayne.ddd.demo.infrastructure.projection;

import com.wayne.ddd.demo.domain.event.WalletCreatedEvent;
import com.wayne.ddd.demo.domain.event.WalletDepositedEvent;
import com.wayne.ddd.demo.domain.event.WalletWithdrawnEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 投影钱包相关信息表
 */
@Component
public class WalletProjection {

    @EventListener(WalletCreatedEvent.class)
    public void on(WalletCreatedEvent event) {
        // 数据库表操作，如在钱包信息表中插入一条新的钱包信息
    }

    @EventListener(WalletDepositedEvent.class)
    public void on(WalletDepositedEvent event) {
        // 数据库表操作，如修改余额及添加余额记录表
    }

    @EventListener(WalletWithdrawnEvent.class)
    public void on(WalletWithdrawnEvent event) {
        // 数据库表操作，如修改余额及添加余额记录表
    }
}
