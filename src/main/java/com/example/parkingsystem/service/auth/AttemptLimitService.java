package com.example.parkingsystem.service.auth;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public enum AttemptLimitService {
    INSTANCE;

    static final int MAX_ATTEMPTS = 5;
    static final Duration WINDOW = Duration.ofMinutes(10);

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    private record Attempt(int count, LocalDateTime startedAt) {
    }

    // 시도 횟수를 먼저 올리고, 제한을 넘었으면 false (동시 요청으로 제한을 넘길 수 없게 검증 전에 호출)
    public boolean tryAttempt(String key) {
        return tryAttempt(key, LocalDateTime.now());
    }

    boolean tryAttempt(String key, LocalDateTime now) {
        // 제한 시간이 지난 기록 정리
        attempts.values().removeIf(attempt -> !now.isBefore(attempt.startedAt().plus(WINDOW)));

        Attempt current = attempts.compute(key, (k, attempt) -> attempt == null
                ? new Attempt(1, now)
                : new Attempt(attempt.count() + 1, attempt.startedAt()));

        return current.count() <= MAX_ATTEMPTS;
    }

    // 인증에 성공하면 기록 삭제
    public void reset(String key) {
        attempts.remove(key);
    }
}
