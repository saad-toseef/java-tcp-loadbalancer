package com.example.loadbalancer;

import com.example.loadbalancer.core.LoadBalancer;
import com.example.loadbalancer.core.TcpLoadBalancerServer;
import com.example.loadbalancer.health.HealthCheckerService;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws  Exception  {

        // Load the config from the config file - else it will use the default value
        Config config = ConfigLoader.load(Path.of("config.properties"));
        LoadBalancer loadBalancer = new LoadBalancer(config);

        System.out.println("Load Balancer config loaded. Running algorithm is: " + config.getAlgorithm());

        TcpLoadBalancerServer tcpLoadBalanceServer =
                new TcpLoadBalancerServer(config.getIncomingPort() , loadBalancer);

        HealthCheckerService healthCheckerService =
                new HealthCheckerService(loadBalancer , config.getHealthIntervalSec() , config.getHealthTimeoutMs());

        Thread mianLoadBalancerThread = new Thread(tcpLoadBalanceServer, "*** TCP Load Balancer ***");
        mianLoadBalancerThread.start();

        Thread.sleep(1000);

        Thread healthThread = new Thread(healthCheckerService,"*** Health Check Service ***");
        healthThread.start();
   }
}