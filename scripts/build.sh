#!/usr/bin/env bash
# build.sh — build WAR (nếu có Maven) + build Docker image của app.
# Chạy từ thư mục gốc của project:  ./scripts/build.sh
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

if ! command -v docker >/dev/null 2>&1; then
  echo "Lỗi: chưa cài Docker. Xem docs/DEPLOYMENT.md để cài đặt." >&2
  exit 1
fi

# Build WAR trước (để lỗi biên dịch lộ ra sớm, trước khi đóng image).
# Dockerfile cũng build WAR ở stage 1; bước này chỉ là kiểm tra sớm.
if command -v mvn >/dev/null 2>&1; then
  echo "==> mvn -B -DskipTests package"
  mvn -B -DskipTests package
else
  echo "==> Không tìm thấy mvn — bỏ qua bước build WAR local, Dockerfile sẽ build trong image."
fi

echo "==> docker compose build"
docker compose build

echo "Build xong. Chạy thử:  docker compose up -d"
