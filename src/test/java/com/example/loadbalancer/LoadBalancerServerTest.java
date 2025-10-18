package com.example.loadbalancer;

import com.example.loadbalancer.core.Backend;
import com.example.loadbalancer.core.LoadBalancer;
import com.example.loadbalancer.core.TcpLoadBalancerServer;
import com.example.loadbalancer.health.HealthCheckerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

public class LoadBalancerServerTest {
    private static final String CONFIG_PATH = "src/test/resources/test-config.properties";
    private volatile boolean backendIsRunning = true;

    @Test
    @DisplayName("End-to-End test of load balancer strategy selection")
    void testLoadBalancerSelectsBackends() throws Exception {
        // Load a test config from file
        Config config = ConfigLoader.load(Path.of(CONFIG_PATH));
        LoadBalancer loadBalancer = new LoadBalancer(config);

        // Simulate requests (no real sockets)
        Backend backend1 = loadBalancer.getNextBackend();
        Backend backend2 = loadBalancer.getNextBackend();
        Backend backend3 = loadBalancer.getNextBackend();

        // Should pick alive backends in a round-robin or whatever algorithm
        List<Backend> usedBackends = List.of(backend1, backend2, backend3);
        assertTrue(usedBackends.containsAll(loadBalancer.backends()), "Should have picked all known backends");

        // Simulate one backend going down
        backend1.setAlive(false);
        Backend next = loadBalancer.getNextBackend();
        assertNotEquals(backend1, next, "Dead backend should not be selected");
    }

    @Test
    @DisplayName("End-to-end TCP Integration Test (Backends + LoadBalancer + Client)")
    void integrationTest() throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(4);
        // Start backend TCP echo servers
        executor.submit(() -> startEchoServer(8081, "BackendServer1"));
        executor.submit(() -> startEchoServer(8082, "BackendServer2"));

        // Load config & start Load Balancer
        Config config = ConfigLoader.load(Path.of(CONFIG_PATH));
        LoadBalancer loadBalancer = new LoadBalancer(config);

        TcpLoadBalancerServer server =
                new TcpLoadBalancerServer(config.getIncomingPort(), loadBalancer);
        executor.submit(server);

        Thread.sleep(1000); // Give time for servers to start

        HealthCheckerService healthCheckerService =
                new HealthCheckerService(loadBalancer, 1, 500);
        Thread hcThread = new Thread(healthCheckerService, "Health Checker -Test");

        hcThread.setDaemon(true);
        hcThread.start();

        Thread.sleep(1000); // Give time for servers to start

        // Client connects to Load Balancer
        try (Socket socket = new Socket("127.0.0.1", config.getIncomingPort())) {
            socket.setSoTimeout(3000); // ⏱ Prevent infinite hanging

            try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                String msg = "hello load balancer";
                out.println(msg);

                String response = in.readLine(); // Will time out if no response

                assertNotNull(response, "Response should not be null");
                assertTrue(response.contains("BackendServer1") || response.contains("BackendServer2"),
                        "Response must come from one of the backends");
            }
        } finally {
            server.stop();
            executor.shutdownNow();
            backendIsRunning = false;
        }
    }

    @Test
    @DisplayName("Check if all backends are health")
    void bothBackendsHealthy() throws Exception {

        startEchoServer(8081, "BackendServer1");
        startEchoServer(8082, "BackendServer1");

        Config config = ConfigLoader.load(Path.of("src/test/resources/test-config.properties"));
        LoadBalancer loadBalancer = new LoadBalancer(config);

        HealthCheckerService healthCheckerService = new HealthCheckerService (loadBalancer, 1, 500);
        new Thread(healthCheckerService).start();

        Thread.sleep(2000);

        long alive = loadBalancer.backends().stream().filter(Backend::isAlive).count();
        assertEquals(2, alive);
    }

    /**
     * Simple echo backend server - in a new thread
     */
    private void startEchoServer(int port, String name) {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                serverSocket.setSoTimeout(1000); // timeout to check running flag
                while (backendIsRunning) {
                    try {
                        Socket client = serverSocket.accept();
                        new Thread(() -> handleClient(client, name)).start();
                    } catch (java.net.SocketTimeoutException e) {
                        // ignore, loop again
                    }
                }
            } catch (Exception ignored) {}
        }).start();
    }
    private void handleClient(Socket socket, String backendName) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                out.println("[" + backendName + "] " + line);
            }
        } catch (Exception ignored) {
        }
    }
}