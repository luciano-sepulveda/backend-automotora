#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FIXTURE="$ROOT_DIR/venta-nack.json"
MANAGEMENT_URL="http://localhost:15672"

if [[ ! -f "$FIXTURE" ]]; then
  echo "No se encontró el fixture inválido: $FIXTURE" >&2
  exit 1
fi

if ! command -v curl >/dev/null 2>&1 || ! command -v base64 >/dev/null 2>&1; then
  echo "Se requieren curl y base64 para publicar el mensaje de prueba." >&2
  exit 1
fi

payload="$(base64 < "$FIXTURE" | tr -d '\n')"
response="$(curl --silent --show-error --fail \
  --user guest:guest \
  --header 'content-type: application/json' \
  --data-binary "{\"properties\":{},\"routing_key\":\"ventas\",\"payload\":\"$payload\",\"payload_encoding\":\"base64\"}" \
  "$MANAGEMENT_URL/api/exchanges/%2F/ventas.exchange/publish")"

if ! grep -Eq '"routed"[[:space:]]*:[[:space:]]*true' <<< "$response"; then
  echo "RabbitMQ no enrutó el mensaje. Respuesta: $response" >&2
  exit 1
fi

echo "venta-nack.json publicado en ventas.exchange; RabbitMQ confirmó el enrutamiento."
echo "Revisa logs/ventas-service.log para ver el payload al llegar a ventas.dlq."
