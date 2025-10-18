# Java TCP LoadBalancer

A simple load balancer which support pluggable load balancer starartgies and built in health checker service. Supports Round-robin and random algorithms and ablity to add it new algorithm by using easy to extend Strategy and factory design patterns.

## Configuration

Edit `config.properties`:
## Running
```properties
incoming.port=9090
backend.servers=127.0.0.1:8081,127.0.0.1:8082
instances=4
algorithm=ROUNDROBIN
health.interval.sec=5
health.timeout.ms=1000
`````

# Compile and run
`mvn compile exec:java -Dexec.mainClass="com.example.loadbalancer.Main"` 
Note - Ensure backend servers are running and listening on the configured ports.

## Testing

`mvn test`
Has Unit and end-to-end integration which simulates a temporary backend for tests