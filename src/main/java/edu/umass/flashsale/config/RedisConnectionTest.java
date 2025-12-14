package edu.umass.flashsale.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisConnectionTest implements CommandLineRunner {

    @Autowired
    private RedisTemplate<String, Long> redisTemplate;

    @Override
    public void run(String... args) {
        try {
            // Test connection
            redisTemplate.opsForValue().set("connection-test", 1l);
            Long value = redisTemplate.opsForValue().get("connection-test");

            if (1l==value) {
                System.out.println("✅ ✅ ✅ Redis connection SUCCESSFUL! ✅ ✅ ✅");
                redisTemplate.delete("connection-test");
            }
        } catch (Exception e) {
            System.err.println("❌ ❌ ❌ Redis connection FAILED! ❌ ❌ ❌");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}