package com.example.loadbalancer;

import com.example.loadbalancer.core.Backend;
import com.example.loadbalancer.core.LoadBalancer;
import com.example.loadbalancer.strategy.AlgorithmType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
public class LoadBalancerTest {

    @Test
    @DisplayName("Load Balancer - Backend selection as round robin")
    void loadBalancerRoundRobinSelectionTest() {

        Config config = new Config(9090 , List.of("127.0.0.1:8081", "127.0.0.1:8082") , 2, AlgorithmType.ROUNDROBIN , 5 ,1000);
        LoadBalancer loadBalancer = new LoadBalancer(config);

        /* Round Robin checking */
        Backend firstBackend = loadBalancer.getNextBackend();
        Backend secondBackend = loadBalancer.getNextBackend();
        Backend thirdBackend = loadBalancer.getNextBackend();

        assertEquals(firstBackend.getAddress() , loadBalancer.backends().get(0).getAddress());
        assertEquals(secondBackend.getAddress() , loadBalancer.backends().get(1).getAddress());
        assertEquals(thirdBackend.getAddress() , loadBalancer.backends().get(0).getAddress()); // should first and so forth
    }

    @Test
    @DisplayName("Load Balancer - Backend selection as Random")
    void loadBalancerRandomSelectionTest() {

        Config config = new Config(9090 , List.of("127.0.0.1:8081", "127.0.0.1:8082") , 2, AlgorithmType.RANDOM , 5 ,1000);
        LoadBalancer loadBalancer = new LoadBalancer(config);

        /* ensure we get a valid object */
        Backend backend = loadBalancer.getNextBackend();
        assertNotNull(backend);
    }

}
