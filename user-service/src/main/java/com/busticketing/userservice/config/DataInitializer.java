package com.busticketing.userservice.config;

import com.busticketing.userservice.model.User;
import com.busticketing.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        userRepository.save(User.builder()
                .firstName("Marielle")
                .lastName("Lepson")
                .email("marielle@user.com")
                .password(passwordEncoder.encode("password123"))
                .phone("1111111")
                .address("Somewhere")
                .build());

        userRepository.save(User.builder()
                .firstName("Shams")
                .lastName("Ismayilova")
                .email("shams@user.com")
                .password(passwordEncoder.encode("password123"))
                .phone("3333333")
                .address("Somewhere")
                .build());

        userRepository.save(User.builder()
                .firstName("Mattias")
                .lastName("Kimst")
                .email("mattias@user.com")
                .password(passwordEncoder.encode("password123"))
                .phone("4444444")
                .address("Somewhere")
                .build());
    }
}
