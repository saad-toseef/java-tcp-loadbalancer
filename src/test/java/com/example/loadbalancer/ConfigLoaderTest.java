package com.example.loadbalancer;

import java.nio.file.Path;
import java.util.List;

import com.example.loadbalancer.algorithms.AlgorithmType;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConfigLoaderTest {

	@Test
	void load_from_real_config_file() throws Exception {
	    // Test file
		Path path = Path.of(
	        getClass().getClassLoader().getResource("test-config.properties").toURI()
	    );

	    Config cfg = ConfigLoader.load(path);

	    // Verify each property matches the file contents
	    assertEquals(9090, cfg.getIncomingPort());
	    assertEquals(List.of("127.0.0.1:8081", "127.0.0.1:8082"), cfg.getBackendServers());
	    assertEquals(4, cfg.getInstances());
	    assertEquals(AlgorithmType.ROUNDROBIN, cfg.getAlgorithm());
	    assertEquals(5, cfg.getHealthIntervalSec());
	    assertEquals(1000, cfg.getHealthTimeoutMs());
	}
}