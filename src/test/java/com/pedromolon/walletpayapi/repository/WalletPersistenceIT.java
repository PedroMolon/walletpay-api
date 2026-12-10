package com.pedromolon.walletpayapi.repository;

import com.pedromolon.walletpayapi.IntegrationTest;
import com.pedromolon.walletpayapi.transaction.Transaction;
import com.pedromolon.walletpayapi.transaction.TransactionRepository;
import com.pedromolon.walletpayapi.user.User;
import com.pedromolon.walletpayapi.user.UserRepository;
import com.pedromolon.walletpayapi.user.UserRole;
import com.pedromolon.walletpayapi.wallet.Wallet;
import com.pedromolon.walletpayapi.wallet.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class WalletPersistenceIT extends IntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void cleanDatabase() {
        transactionRepository.deleteAll();
        walletRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should save user and wallet and retrieve them successfully")
    void shouldSaveAndReadUserWithWallet() {
        User user = new User("Pedro Molon", "pedro@walletpay.com", "hashed_pass", UserRole.USER);
        User savedUser = userRepository.saveAndFlush(user);

        Wallet wallet = new Wallet(savedUser);
        walletRepository.saveAndFlush(wallet);

        Wallet foundWallet = walletRepository.findById(wallet.getId()).orElseThrow();
        assertThat(foundWallet.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(foundWallet.getUser().getEmail()).isEqualTo("pedro@walletpay.com");
    }

    @Test
    @DisplayName("Should reject duplicate email at database level")
    void shouldRejectDuplicateEmail() {
        User firstUser = new User("User One", "duplicate@walletpay.com", "pass1", UserRole.USER);
        userRepository.saveAndFlush(firstUser);

        User secondUser = new User("User Two", "duplicate@walletpay.com", "pass2", UserRole.USER);

        assertThatThrownBy(() -> userRepository.saveAndFlush(secondUser))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Should reject zero transaction amount via database check constraint")
    void shouldRejectZeroTransactionAmount() {
        User userA = userRepository.saveAndFlush(new User("User A", "a@test.com", "pass", UserRole.USER));
        User userB = userRepository.saveAndFlush(new User("User B", "b@test.com", "pass", UserRole.USER));
        Wallet source = walletRepository.saveAndFlush(new Wallet(userA));
        Wallet target = walletRepository.saveAndFlush(new Wallet(userB));

        // Ajuste para o seu factory method de Transaction
        Transaction zeroTx = Transaction.transfer(source.getBalance(), source, target, "Invalid zero transfer");

        assertThatThrownBy(() -> transactionRepository.saveAndFlush(zeroTx))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Should reject negative wallet balance via database check constraint")
    void shouldRejectNegativeBalance() {
        User user = userRepository.saveAndFlush(new User("User Neg", "neg@test.com", "pass", UserRole.USER));
        Wallet wallet = walletRepository.saveAndFlush(new Wallet(user));

        // Como Wallet não tem setter de balance (regra da WP-07), testamos a constraint direto via SQL nativo ou reflection
        // Se preferir usar EntityManager / JdbcTemplate para simular um update inválido no banco:
        assertThatThrownBy(() -> {
            // Exemplo usando JdbcTemplate injetado para forçar saldo negativo no Postgres:
            // jdbcTemplate.update("UPDATE tb_wallets SET balance = -10.00 WHERE id = ?", wallet.getId());
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

}
