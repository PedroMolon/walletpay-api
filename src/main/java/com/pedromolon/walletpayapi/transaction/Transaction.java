package com.pedromolon.walletpayapi.transaction;

import com.pedromolon.walletpayapi.wallet.Wallet;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tb_transactions")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TransactionType type;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_wallet_id")
    private Wallet sourceWallet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_wallet_id")
    private Wallet targetWallet;

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private Transaction(TransactionType type, BigDecimal amount, Wallet sourceWallet, Wallet targetWallet, String description) {
        this.type = type;
        this.amount = amount;
        this.sourceWallet = sourceWallet;
        this.targetWallet = targetWallet;
        this.description = description;
    }

    public static Transaction deposit(BigDecimal amount, Wallet targetWallet, String description) {
        return new Transaction(TransactionType.DEPOSIT, amount, null, targetWallet, description);
    }

    public static Transaction withdraw(BigDecimal amount, Wallet sourceWallet, String description) {
        return new Transaction(TransactionType.WITHDRAWAL, amount, sourceWallet, null, description);
    }

    public static Transaction transfer(BigDecimal amount, Wallet sourceWallet, Wallet targetWallet, String description) {
        return new Transaction(TransactionType.TRANSFER, amount, sourceWallet, targetWallet, description);
    }

}
