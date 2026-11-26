package com.ecommerce.userservice.repository;

import com.ecommerce.userservice.model.Cart;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository
public class CartRepository {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String KEY_PREFIX = "cart:";
    private static final Duration DEFAULT_TTL = Duration.ofDays(7);

    public CartRepository(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String getRedisKey(String id) {
        return KEY_PREFIX + id;
    }

    public void save(Cart cart) {
        String key = getRedisKey(cart.getId());
        redisTemplate.opsForValue().set(key, cart, DEFAULT_TTL);
    }

    public Cart findById(String id) {
        String key = getRedisKey(id);
        return (Cart) redisTemplate.opsForValue().get(key);
    }

    public void delete(String id) {
        String key = getRedisKey(id);
        redisTemplate.delete(key);
    }
}
