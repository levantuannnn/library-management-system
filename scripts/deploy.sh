#!/usr/bin/env bash
# deploy.sh — deploy lên máy đang chạy (local hoặc VPS): build image,
# kéo service lên, chờ app healthy rồi in URL kiểm tra.
# KHÔNG tự tạo VPS/tài khoản/mua dịch vụ — máy đích phải có sẵn Docker
# và file .env đã cấu hình. Xem docs/DEPLOYMENT.md trước khi chạy lần đầu.
# Chạy:  ./scripts/deploy.sh
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

if [[ ! -f .env ]]; then
  echo "Lỗi: chưa có file .env. Chạy:  cp .env.example .env  rồi đổi mật khẩu trong .env." >&2
  exit 1
fi

# Nạp APP_PORT... từ .env để in đúng URL kiểm tra (chỉ trong shell này).
set -a
# shellcheck disable=SC1091
source .env
set +a

if ! command -v docker >/dev/null 2>&1; then
  echo "Lỗi: chưa cài Docker. Xem docs/DEPLOYMENT.md để cài đặt." >&2
  exit 1
fi

echo "==> Build image"
docker compose build

echo "==> Khởi động services (db + app)"
docker compose up -d

echo "==> Chờ app healthy (tối đa ~2 phút)"
for i in $(seq 1 24); do
  status="$(docker inspect -f '{{.State.Health.Status}}' library-app 2>/dev/null || echo "chua-co")"
  if [[ "$status" == "healthy" ]]; then
    echo "App đã healthy."
    break
  fi
  echo "  ... trạng thái hiện tại: $status (lần $i/24)"
  sleep 5
done

docker compose ps
echo ""
echo "Kiểm tra:  curl -i http://localhost:${APP_PORT:-8080}/library-management-system/"
echo "Xem log:   ./scripts/logs.sh"
