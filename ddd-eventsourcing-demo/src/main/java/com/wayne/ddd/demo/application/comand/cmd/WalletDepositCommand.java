package com.wayne.ddd.demo.application.comand.cmd;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletDepositCommand {

    String walletId;

    BigDecimal amount;
}
