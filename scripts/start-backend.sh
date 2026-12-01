#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ ! -f .env ]]; then
  echo "No se encontró .env. Copia .env.example a .env y configura sus valores." >&2
  exit 1
fi

set -a
source .env
set +a

mvn clean package -DskipTests

services=(vehiculos-service ventas-service rabbit-admin-service kafka-admin-service bff-service)
for service in "${services[@]}"; do
  jar="$ROOT_DIR/$service/target/$service-1.0.0.jar"
  if [[ ! -f "$jar" ]]; then
    echo "No se encontró el JAR esperado: $jar" >&2
    exit 1
  fi
done

mkdir -p logs
: > logs/pids

for service in "${services[@]}"; do
  jar="$ROOT_DIR/$service/target/$service-1.0.0.jar"
  nohup java -Xmx256m -Xms128m -jar "$jar" > "logs/$service.log" 2>&1 &
  pid=$!
  printf '%s %s\n' "$service" "$pid" >> logs/pids
  echo "Iniciado $service (PID $pid)"
done
