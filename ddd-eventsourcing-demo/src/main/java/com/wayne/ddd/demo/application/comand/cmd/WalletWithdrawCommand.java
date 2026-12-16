package com.wayne.ddd.demo.application.comand.cmd;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletWithdrawCommand {

    String walletId;

    BigDecimal amount;
}
