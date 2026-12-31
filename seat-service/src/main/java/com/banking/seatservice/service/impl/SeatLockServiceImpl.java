package com.banking.seatservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * Distributed Seat Locking using REDIS
 * Key -> seat:lock:{showId}:{seatNumber}
 * Value -> userId
 * TTL -> 5 mints
 */

@Service
@RequiredArgsConstructor
public class SeatLockServiceImpl {

    private final StringRedisTemplate redisTemplate;
    private final Long HOLD_MINUTES = 10L;

    public String generateKey(String showId, String seatNumber) {
        return "seat:lock:" + showId + ":" + seatNumber;
    }

    /**
     * This is to get all the Owners list of all the seatNumbers
     * we wil provide
     *
     * @param seatNumbersKeysList
     * @return
     */
    public List<String> getOwnersList(List<String> seatNumbersKeysList) {
        return redisTemplate.opsForValue().multiGet(seatNumbersKeysList);
    }


    public boolean tryToLockSeat(Long showId, String seatNumber, Long currentUserId) {
        String key = generateKey(showId.toString(), seatNumber);
        String owner = currentUserId.toString();
        Boolean isLockAcquired = redisTemplate.opsForValue().setIfAbsent(key, owner, Duration.ofMinutes(HOLD_MINUTES));
        return Boolean.TRUE.equals(isLockAcquired);
    }

    public boolean isActualSeatOwner(Long showId, String seatNumber, Long currentUserId) {
        return !currentUserId.toString().equals(redisTemplate.opsForValue().get(generateKey(showId.toString(), seatNumber)));
    }

    public boolean tryReleaseSeatLockFromSeat(Long showId, String seatNumber, Long currentUserId) {
        String seatLockKey = generateKey(showId.toString(), seatNumber);
        Long result = redisTemplate.execute(RELEASE_SEAT_LOCK_SCRIPT, List.of(seatLockKey), currentUserId.toString());
        return Long.valueOf(1L).equals(result);
    }

    private static final RedisScript<Long> RELEASE_SEAT_LOCK_SCRIPT = new DefaultRedisScript<>(
            """
                    local owner = redis.call('GET',KEYS[1])
                    
                    if owner == ARGV[1] then
                        return redis.call('DEL',KEYS[1])
                    end
                    
                    return 0
                    """,
            Long.class
    );
}
