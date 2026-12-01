#!/usr/bin/env bash
set -euo pipefail

services=(
  "vehiculos-service:8081"
  "ventas-service:8082"
  "rabbit-admin-service:8083"
  "kafka-admin-service:8084"
  "bff-service:8080"
)

for entry in "${services[@]}"; do
  service="${entry%%:*}"
  port="${entry##*:}"
  if curl --silent --show-error --fail --max-time 3 \
    "http://localhost:$port/actuator/health" >/dev/null 2>&1; then
    printf '%-22s UP\n' "$service"
  else
    printf '%-22s DOWN\n' "$service"
  fi
done
