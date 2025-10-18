package com.example.loadbalancer.strategy;

import com.example.loadbalancer.core.Backend;

import java.util.List;
import java.util.Random;

public class RandomStrategy  implements LoadBalancingStrategy {

    private final Random random = new Random();

    @Override
    public Backend selectBackend(List<Backend> backends) {
        if (backends.isEmpty()) return null; // If we have not configured any backend then exit

        // Let built in randomiser decide which backend to pick from the list of backends
        return backends.get(random.nextInt(backends.size()));
    }
}




