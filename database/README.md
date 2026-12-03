# Database — Hướng dẫn

## Chạy schema + seed (local, MySQL 8)

```bash
mysql -h localhost -u root -p < database/schema.sql
mysql -h localhost -u root -p < database/seed.sql
# hoặc chạy migration lần lượt:
mysql -h localhost -u root -p < database/migrations/V1__initial_schema.sql
mysql -h localhost -u root -p < database/migrations/V2__seed_core.sql
mysql -h localhost -u root -p < database/migrations/V3__seed_catalog.sql
```

## Docker Compose (khuyên dùng)

```bash
cp .env.example .env   # sửa DB_PASSWORD
docker compose up -d
# MySQL tự chạy schema.sql + seed.sql lần đầu (mount vào /docker-entrypoint-initdb.d)
```

## Tài khoản demo (đổi mật khẩu ngay sau lần đăng nhập đầu)

| Tài khoản | Mật khẩu | Vai trò |
|-----------|----------|---------|
| admin | Admin@123 | ADMIN |
| librarian1 / librarian2 | Lib@123 | LIBRARIAN |
| reader1 … reader10 | Reader@123 | READER |

Mật khẩu lưu dạng BCrypt trong `users.password_hash`, không plain text.

## Dữ liệu seed

- 3 roles, 8 cấu hình hệ thống, 1 admin, 2 nhân viên, 10 độc giả.
- 10 thể loại, 15 tác giả, 8 NXB, 6 kệ sách.
- 30 đầu sách, 60 bản sao (6 đang mượn/quá hạn, 1 hư hỏng).
- 5 phiếu mượn mẫu (đang mượn, đã trả, chờ duyệt, quá hạn, trả trễ),
  3 khoản phạt (1 đã trả, 2 chưa trả), 4 thông báo mẫu.

## Backup / Restore

```bash
./scripts/backup-db.sh    # mysqldump -> backups/library_db_YYYYMMDD_HHMMSS.sql
./scripts/restore-db.sh backups/<file>.sql
```
