package com.reservationservice.service.impl;

import com.reservationservice.exception.SeatException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class SeatLockService {
    private static final Duration SEAT_LOCK_TTL = Duration.ofMinutes(20);

    private final StringRedisTemplate redisTemplate;

    public void tryLockSeat(Long eventId, Long seatId, Long userId) {
        String key = buildKey(eventId, seatId);
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(key, String.valueOf(userId), SEAT_LOCK_TTL);

        if (!Boolean.TRUE.equals(acquired)) {
            throw new SeatException("Seat is already reserved!");
        }
    }

    public void releaseLockIfPresent(Long eventId, Long seatId, Long userId) {
        String key = buildKey(eventId, seatId);
        String currentOwner = redisTemplate.opsForValue().get(key);

        if (currentOwner != null && currentOwner.equals(String.valueOf(userId))) {
            redisTemplate.delete(key);
        }
    }

    public boolean isLocked(Long eventId, Long seatId) {
        String key = buildKey(eventId, seatId);
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    private String buildKey(Long eventId, Long seatId) {
        return "seat:" + eventId + ":" + seatId;
    }
}
