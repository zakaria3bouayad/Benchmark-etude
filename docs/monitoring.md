# Monitoring & Observability Checklist

This document describes how to align the three variants with the benchmark monitoring
requirements and how to validate the observability stack end‑to‑end.

## 1. HikariCP Alignment

| Variant | Pool name            | maxPoolSize | minIdle | connectionTimeout | idleTimeout | maxLifetime | autoCommit |
|---------|---------------------|-------------|---------|-------------------|-------------|-------------|------------|
| Jersey  | `benchmarkHikariCP` | 20          | 10      | 20 s              | 300 s       | 1800 s      | false      |
| Spring MVC | `variantC-HikariCP` | 20      | 10      | 20 s              | 300 s       | 1800 s      | false      |
| Spring Data REST | `variantD-HikariCP` | 20 | 10 | 20 s | 300 s | 1800 s | false |

The Spring variants pick these values from their respective `application.properties`.
The Jersey variant inherits the same values from `META-INF/persistence.xml`.

## 2. Jersey – JMX Exporter

Use the helper script to start the Jersey shaded jar with the Prometheus
`jmx_prometheus_javaagent` attached:

```bash
cd /Users/zineb/Desktop/rest-benchmark
mvn -pl variant-a-jersey -am package      # build the shaded jar (if not already done)
scripts/run-variant-a-jersey.sh           # downloads the agent if missing and starts the app
```

Environment variables you may override:

| Variable            | Default value                                 |
|---------------------|-----------------------------------------------|
| `JAVA_BIN`          | `java` on the PATH                            |
| `JMX_AGENT_VERSION` | 0.20.0                                        |
| `JMX_EXPORTER_PORT` | 9091                                          |
| `JDBC_URL`          | `jdbc:postgresql://localhost:5432/benchmark_rest` |
| `JDBC_USER`         | `benchuser`                                   |
| `JDBC_PASSWORD`     | `bench123`                                    |

The script keeps the agent jar under `docker/prometheus/` so Prometheus can scrape it at
`host.docker.internal:9091`.

## 3. Spring Variants – Actuator Prometheus Endpoints

Both Spring Boot variants expose Prometheus metrics via Actuator:

| Variant | App port | Management port | Prometheus endpoint              |
|---------|----------|-----------------|----------------------------------|
| Spring MVC | 8082 | 9092 | `http://localhost:9092/actuator/prometheus` |
| Spring Data REST | 8083 | 8084 | `http://localhost:8084/actuator/prometheus` |

The Prometheus configuration (`docker/prometheus.yml`) points to the management ports.

## 4. Prometheus & Grafana Validation

1. Start the monitoring stack:
   ```bash
   cd docker
   docker compose up -d postgres prometheus grafana influxdb
   ```
2. Verify Prometheus sees all targets:
   ```bash
   curl http://localhost:9090/api/v1/targets | jq '.data.activeTargets[] | {job, health, endpoint}'
   ```
   You should see `variant-a-jersey`, `variant-c-springmvc`, and `variant-d-springdata`
   reporting `up`.
3. Grafana is provisioned with Prometheus and InfluxDB data sources. Sign in at
   `http://localhost:3000` (admin/admin123) and import the dashboards under
   `docker/grafana/dashboards`.

## 5. JMeter → InfluxDB Backend Listener

A ready-to-use Backend Listener template is available at
`docker/jmeter/backend-listener.properties`. In your JMeter test plan:

1. Add **Backend Listener**,
2. Choose **InfluxDBBackendListenerClient**,
3. Load the properties file (or copy/paste the keys).

The configuration points to the InfluxDB bucket created by docker-compose
(`org=perf`, `bucket=jmeter`, token `my-super-secret-auth-token`).

### Quick Sanity Test

```bash
curl -H "Authorization: Token my-super-secret-auth-token" \
     "http://localhost:8086/api/v2/query?org=perf" \
     --data 'from(bucket:"jmeter") |> range(start: -5m) |> limit(n:5)'
```

This returns the most recent JMeter metrics, confirming that the Backend Listener is
pushing data successfully.

## 6. Disable Caching

- HTTP: the Spring variants rely on Spring MVC defaults (no caching headers). For Jersey,
  the JAX-RS resources return uncached representations by default; if reverse proxies are
  added later, ensure they do not introduce caching.
- Hibernate L2 cache: explicitly disabled in the Spring variants (`hibernate.cache.use_second_level_cache=false`)
  and not enabled in the Jersey persistence unit.

With these steps, the three variants expose a consistent set of metrics, Prometheus/Grafana
ingest them, and JMeter load tests are captured in InfluxDB.

