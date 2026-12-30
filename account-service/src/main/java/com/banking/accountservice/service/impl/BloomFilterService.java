package com.banking.accountservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class BloomFilterService {
    private final StringRedisTemplate redisTemplate;

    private static final String USERNAME_FILTER =
            "banking:account:usernames:v1";

    public Boolean mightContains(String userName) {
        Object result = redisTemplate.execute(
                (RedisCallback<Object>) connection ->
                        connection.execute(
                                "BF.EXISTS",
                                USERNAME_FILTER.getBytes(StandardCharsets.UTF_8),
                                userName.getBytes(StandardCharsets.UTF_8)
                        )
        );

        return result instanceof Number number
                && number.longValue() == 1;
    }

    public void add(String username) {

        redisTemplate.execute(
                (RedisCallback<Object>) connection ->
                        connection.execute(
                                "BF.ADD",
                                USERNAME_FILTER.getBytes(StandardCharsets.UTF_8),
                                username.getBytes(StandardCharsets.UTF_8)
                        )
        );
    }
}
