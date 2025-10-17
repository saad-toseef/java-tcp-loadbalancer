package com.example.loadbalancer.algorithms;

/**
 * Possible Load Balancer Algorithms
 * The value is read from the config on start-up and
 * assigned to the enum based on the string name
 */

public enum AlgorithmType {
    ROUNDROBIN("roundrobin"),
    RANDOM("random");

    private final String algorithmName;

    AlgorithmType(String algorithmName) {
        this.algorithmName = algorithmName;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public static AlgorithmType fromString(String configValue) {

        if (configValue == null || configValue.isEmpty()) return AlgorithmType.ROUNDROBIN;

        // Try mapping to an enum type
        for (AlgorithmType algorithm : values()) {

            if (algorithm.algorithmName.equalsIgnoreCase(configValue) ||
                    algorithm.name().equalsIgnoreCase(configValue)) {
                return algorithm;
            }
        }
        return ROUNDROBIN;
    }

}
