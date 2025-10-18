package com.example.loadbalancer.strategy;

import com.example.loadbalancer.core.Backend;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinStrategy implements LoadBalancingStrategy {

    private final AtomicInteger requestIndex = new AtomicInteger(0);

    @Override
    public Backend selectBackend(List<Backend> backends) {
        if (backends.isEmpty()) return null; // If we have not configured any backend then exit

        // Let's get the next backend
        int next = Math.abs(requestIndex.getAndIncrement() % backends.size());
        return backends.get(next);
    }
}