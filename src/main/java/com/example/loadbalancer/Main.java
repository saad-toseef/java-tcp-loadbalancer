package com.example.loadbalancer;

import com.example.loadbalancer.core.LoadBalancer;
import com.example.loadbalancer.core.TcpLoadBalancerServer;

import java.nio.file.Path;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws  Exception  {

        // Load the config from the config file - else it will use the default value
        Config config = ConfigLoader.load(Path.of("config.properties"));
        LoadBalancer loadBalancer = new LoadBalancer(config);

        System.out.println("Load Balancer config loaded. Running algorithm is: " + config.getAlgorithm());

        TcpLoadBalancerServer tcpLoadBalanceServer =
                new TcpLoadBalancerServer(config.getIncomingPort() , loadBalancer);

        new Thread(tcpLoadBalanceServer, "*** TCP Load Balancer ***").start();
   }
}