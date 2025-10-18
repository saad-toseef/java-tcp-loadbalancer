package com.example.loadbalancer.core;

import com.example.loadbalancer.Config;
import com.example.loadbalancer.strategy.AlgorithmFactory;
import com.example.loadbalancer.strategy.LoadBalancingStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LoadBalancer {
    
    private final List<Backend> backends;
    private final LoadBalancingStrategy strategy;
    
    public LoadBalancer(Config config) {
        // Load the config and assign the values we need
        this.backends = populateBackend(config.getBackendServers());
        this.strategy = AlgorithmFactory.Strategy(config.getAlgorithm());
    }
    
    private List<Backend> populateBackend(List<String> backendServers ) {

        List<Backend> backends = new ArrayList<>();
        
        for (String backendServer : backendServers) {

            String[] parts = backendServer.split(":");
            Backend backend = new Backend(parts[0] , Integer.parseInt(parts[1]));
            backends.add(backend);
        }

        return backends;
    } 
    
    public List<Backend> backends() {
        return backends;
    }

    // Load Balancer must return a backend based on the strategy supplied
    public Backend getNextBackend() {
        // Only return an alive backend
        List<Backend> aliveBackend = backends.stream().filter(Backend::isAlive).toList();
        return strategy.selectBackend(aliveBackend);
    }



}
