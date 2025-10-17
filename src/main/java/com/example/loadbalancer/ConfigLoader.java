package com.example.loadbalancer;

import com.example.loadbalancer.algorithms.AlgorithmType;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class ConfigLoader {

    private static final String PROP_INCOMING_PORT_NAME ="incoming.port";
    private static final String PROP_INCOMING_PORT_DEF ="9090";

    private static final String PROP_BACKEND_SERVERS_NAME ="backend.servers";
    private static final String PROP_BACKEND_SERVERS_DEF ="127.0.0.1:8081,127.0.0.1:8082";

    private static final String PROP_INSTANCES_NAME ="instances";
    private static final String PROP_INSTANCES_DEF ="1";

    private static final String PROP_ALGORITHM_NAME ="algorithm";
    private static final String PROP_ALGORITHM_DEF ="roundrobin";

    private static final String PROP_HEALTH_INTERVAL_NAME ="health.interval.sec";
    private static final String PROP_HEALTH_INTERVAL_DEF ="5";

    private static final String PROP_HEALTH_TIMEOUT_NAME ="health.timeout.ms";
    private static final String PROP_HEALTH_TIMEOUT_DEF ="1000";

    public static Config load(Path path) throws IOException {
        // Load the properties
        Properties properties = new Properties();
        try (FileInputStream fileInputStream = new FileInputStream(path.toFile())) {
            properties.load(fileInputStream);
        }

        int incomingPort = Integer.parseInt(properties.getProperty(PROP_INCOMING_PORT_NAME, PROP_INCOMING_PORT_DEF));

        String backendsProp = properties.getProperty(PROP_BACKEND_SERVERS_NAME, PROP_BACKEND_SERVERS_DEF);
        List<String> backends = Arrays.stream(backendsProp.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        int instances = Integer.parseInt(properties.getProperty(PROP_INSTANCES_NAME, PROP_INSTANCES_DEF));
        AlgorithmType algorithm = AlgorithmType.fromString(properties.getProperty(PROP_ALGORITHM_NAME, PROP_ALGORITHM_DEF));
        int healthIntervalSec = Integer.parseInt(properties.getProperty(PROP_HEALTH_INTERVAL_NAME, PROP_HEALTH_INTERVAL_DEF));
        int healthTimeoutMs = Integer.parseInt(properties.getProperty(PROP_HEALTH_TIMEOUT_NAME, PROP_HEALTH_TIMEOUT_DEF));

        // Now get the Config class
        return new Config(incomingPort, backends, instances, algorithm, healthIntervalSec, healthTimeoutMs);
    }

}
