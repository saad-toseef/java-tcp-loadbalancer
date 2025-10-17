package com.example.loadbalancer;

import com.example.loadbalancer.algorithms.AlgorithmType;

import java.util.List;

/**
 * Loads the configuration from the app config file
 * sample config
 * incoming.port=9090
 * backend.servers=127.0.0.1:8081,127.0.0.1:8082
 * instances=1
 * algorithm=roundrobin
 * health.interval.sec=5
 * health.timeout.ms=1000
 */
public class  Config {

    private final int incomingPort ;
    private final List<String> backendServers;
    private final int instances;
    private final AlgorithmType algorithm;
    private final int healthIntervalSec;
    private final int healthTimeoutMs;

    /**
     * Class constructor - Read the config data and passing them to internal objects
     * @param incomingPort
     * @param backendServers
     * @param instances
     * @param algorithm
     * @param healthIntervalSec
     * @param healthTimeoutMs
     */
    public Config(int incomingPort, List<String> backendServers, int instances, AlgorithmType algorithm, int healthIntervalSec, int healthTimeoutMs) {
        this.incomingPort = incomingPort;

        this.backendServers = backendServers;
        this.instances = instances;
        this.algorithm = algorithm;
        this.healthIntervalSec = healthIntervalSec;
        this.healthTimeoutMs = healthTimeoutMs;
    }

    public int getIncomingPort() {
        return incomingPort;
    }
    public List<String> getBackendServers()
    {
        return backendServers;
    }
    public int getInstances() {
        return instances;
    }
    public AlgorithmType getAlgorithm() {
        return algorithm;
    }
    public int getHealthIntervalSec() {
        return healthIntervalSec;
    }
    public int getHealthTimeoutMs() {
        return healthTimeoutMs;
    }

}
