#!/usr/bin/env bash
# restart.sh — khởi động lại app (mặc định) hoặc toàn bộ stack.
# Chạy:  ./scripts/restart.sh            (chỉ restart service app)
#       ./scripts/restart.sh all         (restart app + db)
#       ./scripts/restart.sh app db      (restart các service chỉ định)
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

if [[ "${1:-}" == "all" ]]; then
  echo "==> Restart toàn bộ stack"
  docker compose restart
else
  SERVICES=("${@:-app}")
  echo "==> Restart service: ${SERVICES[*]}"
  docker compose restart "${SERVICES[@]}"
fi

docker compose ps
