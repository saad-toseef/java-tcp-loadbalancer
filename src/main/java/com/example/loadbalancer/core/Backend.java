package com.example.loadbalancer.core;

import java.net.InetSocketAddress;

public class Backend {
    private final InetSocketAddress address;
    private volatile boolean alive = true;

    public Backend(String host, int port) {
        this.address = new InetSocketAddress(host, port);
    }

    public InetSocketAddress getAddress() {
        return address;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    @Override
    public String toString() {
        return address.getHostString() + ":" + address.getPort() + (alive ? " [Y]" : " [N]");
    }
}