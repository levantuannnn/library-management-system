#!/usr/bin/env bash
# restore-db.sh — khôi phục MySQL từ file backup (.sql hoặc .sql.gz).
# CẢNH BÁO: ghi đè toàn bộ DB hiện tại — script hỏi xác nhận trước khi làm.
# Chạy:  ./scripts/restore-db.sh backups/library_db_20261202_213000.sql.gz
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

BACKUP_FILE="${1:-}"
if [[ -z "$BACKUP_FILE" ]]; then
  echo "Cách dùng: $0 backups/<file>.sql[.gz]" >&2
  echo "Liệt kê backup hiện có:" >&2
  ls -lh backups/ 2>/dev/null || echo "  (chưa có thư mục backups/)" >&2
  exit 1
fi
if [[ ! -f "$BACKUP_FILE" ]]; then
  echo "Lỗi: không tìm thấy file backup: $BACKUP_FILE" >&2
  exit 1
fi

if [[ ! -f .env ]]; then
  echo "Lỗi: chưa có file .env (cần MYSQL_ROOT_PASSWORD và DB_NAME)." >&2
  exit 1
fi

set -a
# shellcheck disable=SC1091
source .env
set +a

DB_NAME="${DB_NAME:-library_db}"

echo "BẠN SẮP GHI ĐÈ TOÀN BỘ DATABASE '$DB_NAME' BẰNG FILE:"
echo "  $BACKUP_FILE"
echo "Dữ liệu hiện tại trong '$DB_NAME' sẽ MẤT nếu không có trong file backup."
read -r -p "Gõ chính xác tên DB ($DB_NAME) để xác nhận khôi phục: " CONFIRM
if [[ "$CONFIRM" != "$DB_NAME" ]]; then
  echo "Đã hủy khôi phục (xác nhận không khớp)."
  exit 1
fi

if ! docker compose ps db --format '{{.State}}' 2>/dev/null | grep -q "running"; then
  echo "Lỗi: container db chưa chạy. Chạy:  docker compose up -d db" >&2
  exit 1
fi

echo "==> Dừng app tạm thời để tránh ghi dữ liệu trong lúc restore"
docker compose stop app || true

echo "==> Restore DB '$DB_NAME' từ $BACKUP_FILE"
if [[ "$BACKUP_FILE" == *.gz ]]; then
  gunzip -c "$BACKUP_FILE" | docker compose exec -T db mysql -u root -p"$MYSQL_ROOT_PASSWORD"
else
  docker compose exec -T db mysql -u root -p"$MYSQL_ROOT_PASSWORD" < "$BACKUP_FILE"
fi

echo "==> Khởi động lại app"
docker compose start app

echo "Restore xong. Kiểm tra:  docker compose ps  và  ./scripts/logs.sh app"
