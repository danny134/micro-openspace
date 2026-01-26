package com.openspace.manager.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class BookingLockService {

    private final StringRedisTemplate redisTemplate;

    public boolean tryLock(Long deskId, Long userId) {
        String key = "lock:desk:" + deskId;
        // setIfAbsent equivalent to SETNX
        // Locks the desk for 5 minutes
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, String.valueOf(userId), Duration.ofMinutes(5));
        return Boolean.TRUE.equals(success);
    }

    public void unlock(Long deskId) {
        redisTemplate.delete("lock:desk:" + deskId);
    }
}
