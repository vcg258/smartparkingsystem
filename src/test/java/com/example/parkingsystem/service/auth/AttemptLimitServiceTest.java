package com.example.parkingsystem.service.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttemptLimitServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 12, 0);

    private final AttemptLimitService service = AttemptLimitService.INSTANCE;

    @BeforeEach
    void setUp() {
        service.reset("a");
        service.reset("b");
    }

    private void useAllAttempts(String key) {
        for (int i = 0; i < AttemptLimitService.MAX_ATTEMPTS; i++) {
            assertTrue(service.tryAttempt(key, NOW));
        }
    }

    @Test
    @DisplayName("5번까지 허용하고 6번째부터 막는다")
    void blocksAfterMaxAttempts() {
        useAllAttempts("a");

        assertFalse(service.tryAttempt("a", NOW));
    }

    @Test
    @DisplayName("제한 시간이 지나면 다시 허용한다")
    void allowsAgainAfterWindow() {
        useAllAttempts("a");

        assertFalse(service.tryAttempt("a", NOW.plus(AttemptLimitService.WINDOW).minusSeconds(1)));
        assertTrue(service.tryAttempt("a", NOW.plus(AttemptLimitService.WINDOW)));
    }

    @Test
    @DisplayName("다른 키의 시도 횟수에는 영향을 주지 않는다")
    void countsPerKey() {
        useAllAttempts("a");

        assertTrue(service.tryAttempt("b", NOW));
    }

    @Test
    @DisplayName("초기화하면 다시 허용한다")
    void allowsAgainAfterReset() {
        useAllAttempts("a");
        service.reset("a");

        assertTrue(service.tryAttempt("a", NOW));
    }
}
