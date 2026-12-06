package com.payflow.wallet;

import com.payflow.user.Role;
import com.payflow.user.User;
import com.payflow.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@TestPropertySource(properties = {
        "jwt.secret=test-secret-key-that-is-at-least-256-bits-long-for-payflow",
        "spring.flyway.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:payflow-concurrency;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class WalletConcurrencyTest {

    @Autowired private UserRepository userRepository;
    @Autowired private WalletRepository walletRepository;
    @Autowired private WalletService walletService;

    private User user;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        walletRepository.deleteAll();
        user = userRepository.save(new User(
                "concurrent-user",
                "concurrent@example.com",
                "hash",
                "Concurrent",
                Role.USER));
        walletService.createWalletForUser(user);
    }

    @Test
    void concurrentDepositsAreAccumulated() throws InterruptedException {
        int threads = 8;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    walletService.deposit(user.getId(), new BigDecimal("10.00"), "concurrent deposit");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        start.countDown();
        pool.shutdown();
        assert pool.awaitTermination(20, TimeUnit.SECONDS);

        Wallet wallet = walletRepository.findByUserId(user.getId()).orElseThrow();
        assertEquals(new BigDecimal("80.00"), wallet.getBalance());
    }
}
