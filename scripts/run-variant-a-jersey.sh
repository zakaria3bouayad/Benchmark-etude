#!/usr/bin/env bash
#
# Launches the Jersey variant with the Prometheus JMX exporter attached.
# The script downloads the javaagent the first time it is used.
#
# Usage:
#   scripts/run-variant-a-jersey.sh
# Optional environment variables:
#   JAVA_BIN              : path to java executable (default: java on PATH)
#   JMX_AGENT_VERSION     : defaults to 0.20.0
#   JMX_EXPORTER_PORT     : defaults to 9091
#   JDBC_URL / JDBC_USER / JDBC_PASSWORD : JDBC overrides for the app
#
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAVA_BIN=${JAVA_BIN:-java}
JMX_AGENT_VERSION=${JMX_AGENT_VERSION:-0.20.0}
JMX_EXPORTER_PORT=${JMX_EXPORTER_PORT:-9091}
JMX_AGENT_JAR="${ROOT_DIR}/docker/prometheus/jmx_prometheus_javaagent-${JMX_AGENT_VERSION}.jar"
JMX_EXPORTER_CONFIG="${ROOT_DIR}/docker/prometheus/jmx-exporter-config.yml"
JERSEY_JAR="${ROOT_DIR}/variant-a-jersey/target/variant-a-jersey-1.0.0.jar"

download_agent() {
  local url="https://repo1.maven.org/maven2/io/prometheus/jmx/jmx_prometheus_javaagent/${JMX_AGENT_VERSION}/jmx_prometheus_javaagent-${JMX_AGENT_VERSION}.jar"
  echo "Downloading JMX exporter agent (${JMX_AGENT_VERSION})..."
  curl -fsSL "${url}" -o "${JMX_AGENT_JAR}"
}

ensure_agent() {
  if [[ ! -f "${JMX_AGENT_JAR}" ]]; then
    mkdir -p "$(dirname "${JMX_AGENT_JAR}")"
    download_agent
  fi
}

ensure_agent

if [[ ! -f "${JERSEY_JAR}" ]]; then
  echo "The Jersey shaded JAR is missing. Build it first with:"
  echo "  mvn -pl variant-a-jersey -am package"
  exit 1
fi

exec "${JAVA_BIN}" \
  -javaagent:"${JMX_AGENT_JAR}=${JMX_EXPORTER_PORT}:${JMX_EXPORTER_CONFIG}" \
  -Djdbc.url="${JDBC_URL:-jdbc:postgresql://localhost:5432/benchmark_rest}" \
  -Djdbc.user="${JDBC_USER:-benchuser}" \
  -Djdbc.password="${JDBC_PASSWORD:-bench123}" \
  -jar "${JERSEY_JAR}"

