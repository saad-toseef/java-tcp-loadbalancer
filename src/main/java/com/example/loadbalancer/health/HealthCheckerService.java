package com.example.loadbalancer.health;

import com.example.loadbalancer.core.Backend;
import com.example.loadbalancer.core.LoadBalancer;

import java.io.IOException;
import java.net.Socket;
import java.util.List;

public class HealthCheckerService implements Runnable {

    private final LoadBalancer loadBalancer;
    private final int intervalSeconds;
    private final int timeoutMs;
    private volatile boolean running = true;

    public HealthCheckerService(LoadBalancer loadBalancer, int intervalSeconds, int timeoutMs) {
        this.loadBalancer = loadBalancer;
        this.intervalSeconds = intervalSeconds;
        this.timeoutMs = timeoutMs;
    }

    @Override
    public void run() {
        while (running) {
            try {
                List<Backend> backends = loadBalancer.backends();
                for (Backend backend : backends) {
                    boolean isAlive = checkBackend(backend);
                    backend.setAlive(isAlive);
                    System.out.println("Health Check - Is Alive " + backend + " -> " + (isAlive ? "Y" : "N"));
                }
                Thread.sleep(intervalSeconds * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private boolean checkBackend(Backend backend) {
        try (Socket socket = new Socket()) {
            socket.connect(backend.getAddress(), timeoutMs);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public void stop() {
        running = false;
    }
}
