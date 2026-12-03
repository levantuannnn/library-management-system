#!/usr/bin/env bash
# backup-db.sh — sao lưu MySQL (container db) bằng mysqldump.
# File backup: backups/library_db_YYYYMMDD_HHMMSS.sql.gz
# Giữ lại backup 30 ngày gần nhất (file cũ hơn tự xóa).
# Chạy:  ./scripts/backup-db.sh
# Khôi phục: ./scripts/restore-db.sh backups/<file>.sql.gz
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

if [[ ! -f .env ]]; then
  echo "Lỗi: chưa có file .env (cần MYSQL_ROOT_PASSWORD và DB_NAME)." >&2
  exit 1
fi

# Nạp biến môi trường từ .env (chỉ trong shell này, không in ra log).
set -a
# shellcheck disable=SC1091
source .env
set +a

DB_NAME="${DB_NAME:-library_db}"
BACKUP_DIR="$PROJECT_ROOT/backups"
mkdir -p "$BACKUP_DIR"

TIMESTAMP="$(date +%Y%m%d_%H%M%S)"
BACKUP_FILE="$BACKUP_DIR/${DB_NAME}_${TIMESTAMP}.sql.gz"

if ! docker compose ps db --format '{{.State}}' 2>/dev/null | grep -q "running"; then
  echo "Lỗi: container db chưa chạy. Chạy:  docker compose up -d db" >&2
  exit 1
fi

echo "==> Backup DB '$DB_NAME' -> $BACKUP_FILE"
docker compose exec -T db mysqldump \
  -u root -p"$MYSQL_ROOT_PASSWORD" \
  --single-transaction --routines --events --databases "$DB_NAME" \
  | gzip > "$BACKUP_FILE"

ls -lh "$BACKUP_FILE"

# Dọn backup cũ hơn 30 ngày.
find "$BACKUP_DIR" -name "${DB_NAME}_*.sql.gz" -type f -mtime +30 -delete || true

echo "Backup xong."
