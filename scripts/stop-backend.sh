#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PID_FILE="$ROOT_DIR/logs/pids"

if [[ ! -f "$PID_FILE" ]]; then
  echo "No se encontró $PID_FILE; no hay PID guardados."
  exit 0
fi

while read -r service pid; do
  [[ -n "${service:-}" && -n "${pid:-}" ]] || continue
  if kill -0 "$pid" 2>/dev/null; then
    kill "$pid"
    echo "Detenido $service (PID $pid)"
  else
    echo "$service (PID $pid) ya estaba detenido."
  fi
done < "$PID_FILE"

: > "$PID_FILE"
