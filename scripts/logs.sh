#!/usr/bin/env bash
# logs.sh — xem log của một service (mặc định: app), theo dõi trực tiếp.
# Chạy:  ./scripts/logs.sh            (log app, follow)
#       ./scripts/logs.sh db          (log db, follow)
#       ./scripts/logs.sh app --tail 200   (xem 200 dòng cuối rồi follow)
# Thoát: Ctrl+C (container vẫn chạy).
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

SERVICE="${1:-app}"
shift || true

docker compose logs -f "$SERVICE" "$@"
