package com.wayne.ddd.demo.application.comand.service;

import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.demo.application.comand.cmd.WalletDepositCommand;
import com.wayne.ddd.demo.application.comand.cmd.WalletWithdrawCommand;
import com.wayne.ddd.demo.domain.model.Wallet;
import com.wayne.ddd.demo.domain.model.WalletId;
import com.wayne.ddd.demo.infrastructure.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WalletApplicationService {

    private final WalletRepository walletRepository;

    public WalletApplicationService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public WalletId createWallet() {
        Wallet wallet = Wallet.create(WalletId.generate());

        walletRepository.save(wallet);

        return wallet.getId();
    }

    public Snapshot getWallet(String id) {
        return Optional.ofNullable(walletRepository.findById(WalletId.valueOf(id))).map(Wallet::createSnapshot).orElse(null);
    }

    public Snapshot deposit(WalletDepositCommand command) {
        Wallet wallet = walletRepository.findById(WalletId.valueOf(command.getWalletId()));
        if (wallet == null) return null;

        wallet.deposit(command.getAmount());

        walletRepository.save(wallet);

        return wallet.createSnapshot();
    }

    public Snapshot withdraw(WalletWithdrawCommand command) {
        Wallet wallet = walletRepository.findById(WalletId.valueOf(command.getWalletId()));
        if (wallet == null) return null;

        wallet.withdraw(command.getAmount());

        walletRepository.save(wallet);

        return wallet.createSnapshot();
    }
}
