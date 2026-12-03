#!/usr/bin/env bash
# ============================================================
# Import schema + seed (ban TiDB) len TiDB Cloud.
# Xem huong dan: docs/RENDER_DEPLOY.md (muc 2).
#
# Cach dung (khong hardcode host/user/pass trong file):
#   export TIDB_HOST='<host>.tidbcloud.com'
#   export TIDB_USER='<prefix>.root'        # username TiDB co prefix, vd abc123.root
#   export TIDB_PASSWORD='<mat-khau-tidb>'  # hoac de trong de go tay khi hoi
#   ./scripts/render-init-db.sh
#
# Tuy chon:
#   TIDB_DATABASE (mac dinh: library_db) — PHẢI tao truoc tren TiDB
#   dashboard (Cluster -> Databases -> Create Database).
#   TIDB_SCHEMA (mac dinh: database/tidb/schema-tidb.sql)
#   TIDB_SEED   (mac dinh: database/tidb/seed-tidb.sql)
#   TIDB_SKIP_SEED=1 — chi nap schema, khong nap seed.
#
# Yeu cau: cai san mysql client (mysql --version). Ket noi bat buoc TLS:
# --ssl-mode=REQUIRED, cong 4000.
# ============================================================
set -euo pipefail

TIDB_HOST="${TIDB_HOST:-}"
TIDB_USER="${TIDB_USER:-}"
TIDB_PASSWORD="${TIDB_PASSWORD:-}"
TIDB_DATABASE="${TIDB_DATABASE:-library_db}"
TIDB_SCHEMA="${TIDB_SCHEMA:-database/tidb/schema-tidb.sql}"
TIDB_SEED="${TIDB_SEED:-database/tidb/seed-tidb.sql}"

if ! command -v mysql >/dev/null 2>&1; then
  echo "LOI: chua co mysql client. Cai dat: sudo apt install -y mysql-client (Ubuntu/Debian) hoac brew install mysql-client (macOS)." >&2
  exit 1
fi
if [ -z "$TIDB_HOST" ] || [ -z "$TIDB_USER" ]; then
  echo "LOI: thieu TIDB_HOST hoac TIDB_USER. Xem phan 'Cach dung' o dau file." >&2
  exit 1
fi
if [ ! -f "$TIDB_SCHEMA" ]; then
  echo "LOI: khong tim thay schema: $TIDB_SCHEMA (chay script tu thu muc goc cua repo)." >&2
  exit 1
fi

# Mat khau: uu tien env TIDB_PASSWORD; neu trong thi mysql se hoi tay (-p).
PASS_ARGS=()
if [ -n "$TIDB_PASSWORD" ]; then
  PASS_ARGS=(-p"$TIDB_PASSWORD")
else
  PASS_ARGS=(-p)
fi

MYSQL_CMD=(mysql --ssl-mode=REQUIRED -h "$TIDB_HOST" -P 4000 -u "$TIDB_USER" "${PASS_ARGS[@]}")

echo "1/3 Kiem tra ket noi + database '$TIDB_DATABASE' da ton tai..."
"${MYSQL_CMD[@]}" -e "USE \`$TIDB_DATABASE\`; SELECT 'OK: da ket noi duoc database $TIDB_DATABASE';" \
  || { echo "LOI: khong vao duoc database '$TIDB_DATABASE'. Hay tao database nay truoc tren TiDB Cloud dashboard (Cluster -> Databases -> Create Database), roi chay lai script." >&2; exit 1; }

echo "2/3 Nap schema: $TIDB_SCHEMA"
"${MYSQL_CMD[@]}" "$TIDB_DATABASE" < "$TIDB_SCHEMA"

if [ "${TIDB_SKIP_SEED:-0}" != "1" ]; then
  if [ ! -f "$TIDB_SEED" ]; then
    echo "LOI: khong tim thay seed: $TIDB_SEED" >&2
    exit 1
  fi
  echo "3/3 Nap seed: $TIDB_SEED"
  "${MYSQL_CMD[@]}" "$TIDB_DATABASE" < "$TIDB_SEED"
else
  echo "3/3 Bo qua seed (TIDB_SKIP_SEED=1)."
fi

echo "Kiem tra nhanh so luong du lieu:"
"${MYSQL_CMD[@]}" "$TIDB_DATABASE" -e \
  "SELECT (SELECT COUNT(*) FROM books) AS books, (SELECT COUNT(*) FROM book_copies) AS copies, (SELECT COUNT(*) FROM users) AS users, (SELECT COUNT(*) FROM readers) AS readers;"
echo "XONG: database TiDB da san sang cho Render."
