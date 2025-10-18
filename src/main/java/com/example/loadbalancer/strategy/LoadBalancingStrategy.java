package com.example.loadbalancer.strategy;

import com.example.loadbalancer.core.Backend;

import java.util.List;

public interface LoadBalancingStrategy {
    Backend selectBackend(List<Backend> backends);
}
