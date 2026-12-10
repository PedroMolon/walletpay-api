package com.pedromolon.walletpayapi.wallet;

import com.pedromolon.walletpayapi.user.User;
import com.pedromolon.walletpayapi.user.UserRepository;
import com.pedromolon.walletpayapi.user.UserRole;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Teste de persistência da WP-07.
 * Usa o PostgreSQL do Docker (profile dev) até a WP-08 trazer o Testcontainers.
 * Cada teste roda em uma transação que sofre rollback no final, então o banco não fica sujo.
 */
@SpringBootTest
@Transactional
class UserWalletPersistenceTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveSalvarELerUsuarioComCarteira() {
        User user = userRepository.save(novoUsuario());
        Wallet wallet = walletRepository.save(new Wallet(user));

        // Grava no banco e limpa o cache do Hibernate para a leitura vir mesmo do PostgreSQL
        entityManager.flush();
        entityManager.clear();

        Wallet encontrada = walletRepository.findByUserId(user.getId()).orElseThrow();

        assertThat(encontrada.getId()).isEqualTo(wallet.getId());
        assertThat(encontrada.getUser().getId()).isEqualTo(user.getId());
        assertThat(encontrada.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(encontrada.getVersion()).isNotNull();
        assertThat(encontrada.getCreatedAt()).isNotNull();
        assertThat(encontrada.getUpdatedAt()).isNotNull();
    }

    @Test
    void devePreencherAuditoriaDoUsuario() {
        User user = userRepository.save(novoUsuario());

        entityManager.flush();
        entityManager.clear();

        User encontrado = userRepository.findById(user.getId()).orElseThrow();

        assertThat(encontrado.getCreatedAt()).isNotNull();
        assertThat(encontrado.getUpdatedAt()).isNotNull();
        assertThat(encontrado.getRole()).isEqualTo(UserRole.USER);
    }

    @Test
    void deveBuscarUsuarioPorEmail() {
        User user = userRepository.save(novoUsuario());

        entityManager.flush();
        entityManager.clear();

        assertThat(userRepository.findByEmail(user.getEmail())).isPresent();
        assertThat(userRepository.existsByEmail(user.getEmail())).isTrue();
        assertThat(userRepository.existsByEmail("naoexiste@walletpay.dev")).isFalse();
    }

    @Test
    void naoDevePermitirDuasCarteirasParaOMesmoUsuario() {
        User user = userRepository.save(novoUsuario());
        walletRepository.saveAndFlush(new Wallet(user));

        // Constraint UNIQUE em user_id (V2__create_wallets.sql)
        assertThatThrownBy(() -> walletRepository.saveAndFlush(new Wallet(user)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private User novoUsuario() {
        // E-mail aleatório para não colidir com dados que já existam no banco de dev
        String email = "teste-" + UUID.randomUUID() + "@walletpay.dev";
        return new User("Usuário Teste", email, "hash-fake", UserRole.USER);
    }
}
