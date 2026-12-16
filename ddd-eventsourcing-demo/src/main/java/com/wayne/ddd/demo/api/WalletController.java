package com.wayne.ddd.demo.api;

import com.wayne.ddd.core.exception.DomainException;
import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.demo.application.comand.cmd.WalletDepositCommand;
import com.wayne.ddd.demo.application.comand.cmd.WalletWithdrawCommand;
import com.wayne.ddd.demo.application.comand.service.WalletApplicationService;
import com.wayne.ddd.demo.domain.model.WalletId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class WalletController {

    @Autowired
    public WalletApplicationService walletApplicationService;

    @PostMapping("/wallet/create")
    public WalletId createWallet() {
        return walletApplicationService.createWallet();
    }

    @GetMapping("/wallet/{id}")
    public Snapshot getWallet(@PathVariable("id") String id) {
        return walletApplicationService.getWallet(id);
    }

    @PostMapping("/wallet/deposit")
    public Snapshot deposit(@RequestBody WalletDepositCommand command) {
        return walletApplicationService.deposit(command);
    }

    @PostMapping("/wallet/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody WalletWithdrawCommand command) {
        try {
            return ResponseEntity.ok(walletApplicationService.withdraw(command));
        } catch (DomainException e) {
            return ResponseEntity.ok(e.getMessage());
        }

    }
}
