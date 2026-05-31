package com.example.warehouse.inventory.infrastructure.lock;

import com.example.warehouse.inventory.application.service.DistributedLockService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
public class RedissonLockService implements DistributedLockService {

    private final RedissonClient redissonClient;

    public RedissonLockService(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    @Override
    public <T> T executeWithLock(List<String> keys, Supplier<T> task) {
        if (keys == null || keys.isEmpty()) {
            return task.get();
        }

        // Generate full lock keys
        RLock[] locks = keys.stream()
                .map(key -> redissonClient.getLock("lock:inventory:" + key))
                .toArray(RLock[]::new);

        // Group into a MultiLock
        RLock multiLock = redissonClient.getMultiLock(locks);

        try {
            // Attempt to acquire lock with 10s wait and 10s lease time
            boolean acquired = multiLock.tryLock(10, 10, TimeUnit.SECONDS);
            if (!acquired) {
                throw new RuntimeException("Could not acquire lock for keys: " + keys);
            }
            try {
                return task.get();
            } finally {
                if (multiLock.isHeldByCurrentThread()) {
                    multiLock.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Lock acquisition interrupted for keys: " + keys, e);
        }
    }
}
