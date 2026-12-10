package com.pedromolon.walletpayapi.transaction;

import com.pedromolon.walletpayapi.wallet.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findBySourceWalletIdOrTargetWalletOrderByCreatedAtDesc(UUID sourceWallet, UUID targetWallet);
}
