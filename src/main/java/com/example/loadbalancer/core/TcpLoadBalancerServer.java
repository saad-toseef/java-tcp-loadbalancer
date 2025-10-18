package com.example.loadbalancer.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Accepts incoming TCP connections and forwards to the
 * configured backend using a load balancing strategy
 * defined in the application configuration file
 */
public class TcpLoadBalancerServer implements Runnable {

    private final int incomingPost;
    private final LoadBalancer loadBalancer;
    private volatile boolean isRunning = true;
    private static final int MAX_BUFFER_SIZE = 8192;

    public TcpLoadBalancerServer(int incomingPort, LoadBalancer loadBalancer) {
        this.incomingPost = incomingPort;
        this.loadBalancer = loadBalancer;
        System.out.println("Load Balancer - Starting TCP Load balancer on port " + incomingPost);
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(incomingPost)) {
            while (isRunning) {
                Socket socket = serverSocket.accept();
                System.out.println("Load Balancer - Accepted connection from client " +
                        socket.getRemoteSocketAddress());
                //  Now start the client request handler thread
                new Thread(() -> handleClientRequest(socket)).start();
            }
        } catch (IOException e) {
            System.err.println("Load Balancer Stopping " + e.getMessage());
        }
    }

    private void handleClientRequest(Socket clientSocket) {
        Backend backend = loadBalancer.getNextBackend();

        if (backend == null) {
            System.err.println("Load Balancer - No backend available, closing client.");
            try { clientSocket.close(); } catch (IOException ignored) {}
            return;
        }

        System.out.println("Load Balancer - Routing client " + clientSocket.getRemoteSocketAddress() +
                " -> backend " + backend);

        try (Socket backendSocket = new Socket(
                backend.getAddress().getHostName(),
                backend.getAddress().getPort());

             InputStream clientIn = clientSocket.getInputStream();
             OutputStream clientOut = clientSocket.getOutputStream();

             InputStream backendIn = backendSocket.getInputStream();
             OutputStream backendOut = backendSocket.getOutputStream()) {

            System.out.println("Load Balancer - Established backend connection: " + backendSocket.getRemoteSocketAddress());

            Thread clientToBackend = new Thread(() -> {
                System.out.println("Load Balancer - Forwarding CLIENT -> BACKEND");
                forwardRequest(clientIn, backendOut, "CLIENT -> BACKEND");
            });

            Thread backendToClient = new Thread(() -> {
                System.out.println("Load Balancer - Forwarding BACKEND -> CLIENT");
                forwardRequest(backendIn, clientOut, "BACKEND -> CLIENT");
            });

            clientToBackend.start();
            backendToClient.start();

            clientToBackend.join();
            backendToClient.join();

            System.out.println("Load Balancer - Closing connection with " + clientSocket.getRemoteSocketAddress());

        } catch (Exception e) {
            System.err.println("Load Balancer - Connection error: " + e.getMessage());
        } finally {
            try { clientSocket.close(); } catch (IOException ignored) {}
        }
    }

    private void forwardRequest(InputStream in, OutputStream out, String directionMessage) {
        byte[] buffer = new byte[MAX_BUFFER_SIZE];
        int bytesRead;
        try {
            while ((bytesRead = in.read(buffer)) != -1) {
                System.out.println("Load Balancer - " + directionMessage + " " + bytesRead + " byte(s)");
                out.write(buffer, 0, bytesRead);
                out.flush();
            }
        } catch (IOException e) {
            System.err.println("Load Balancer - " + directionMessage + " stopped: " + e.getMessage());
        }
    }

    public void stop() {
        isRunning = false;
        System.out.println("Stopping load balancer...");
    }
}
