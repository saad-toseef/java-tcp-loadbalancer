package com.example.loadbalancer.strategy;

// Pick up the strategy from the provided Algorithm
public class AlgorithmFactory {

    public static LoadBalancingStrategy Strategy (AlgorithmType algorithmType) {

        switch (algorithmType) {

            case RANDOM -> {
                return new RandomStrategy();
            }
            case ROUNDROBIN -> {
                return new RoundRobinStrategy();
            }
            default -> throw new IllegalStateException("This load balancer strategy isn't support in this version: " + algorithmType);
        }

    }

}
