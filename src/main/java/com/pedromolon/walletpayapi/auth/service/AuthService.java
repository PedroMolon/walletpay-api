package com.pedromolon.walletpayapi.auth.service;

import com.pedromolon.walletpayapi.auth.dto.RegisterRequest;
import com.pedromolon.walletpayapi.auth.dto.RegisterResponse;
import com.pedromolon.walletpayapi.exceptions.EmailAlreadyRegisteredException;
import com.pedromolon.walletpayapi.user.User;
import com.pedromolon.walletpayapi.user.UserRepository;
import com.pedromolon.walletpayapi.user.UserRole;
import com.pedromolon.walletpayapi.wallet.Wallet;
import com.pedromolon.walletpayapi.wallet.WalletRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, WalletRepository walletRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail((normalizedEmail))) {
            throw new EmailAlreadyRegisteredException();
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User user = new User(
                request.name().trim(),
                normalizedEmail,
                passwordHash,
                UserRole.USER
        );

        User savedUser = userRepository.save(user);

        Wallet wallet = new Wallet(savedUser);
        Wallet savedWallet = walletRepository.save(wallet);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedWallet.getId(),
                savedUser.getCreatedAt()
        );
    }

}
