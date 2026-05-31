package com.example.warehouse.inventory.application.service;

import java.util.List;
import java.util.function.Supplier;

public interface DistributedLockService {
    <T> T executeWithLock(List<String> keys, Supplier<T> task);
}
