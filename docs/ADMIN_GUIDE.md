# Hướng dẫn quản trị — Dành cho Quản trị viên (Admin)

> Chỉ tài khoản có vai trò `ADMIN` mới vào được các mục dưới đây
> (`/admin/*`). Mọi thao tác quản trị đều nên được ghi nhật ký
> (`audit_logs`) để đối soát khi cần.

## 1. Quản lý tài khoản

### 1.1. Xem và tìm tài khoản

- Vào **Quản lý người dùng** (`/admin/users`): danh sách tất cả tài khoản
  kèm vai trò (`ADMIN` / `LIBRARIAN` / `READER`) và trạng thái
  (`ACTIVE` / `LOCKED`).
- Tìm theo tên đăng nhập, họ tên hoặc email.

### 1.2. Tạo tài khoản nhân viên (thủ thư)

1. Bấm **Thêm người dùng**, chọn vai trò `LIBRARIAN`.
2. Nhập họ tên, email, số điện thoại, tên đăng nhập; đặt mật khẩu tạm
   (tối thiểu 8 ký tự) và dặn nhân viên đổi ngay sau lần đăng nhập đầu.
3. Hệ thống tự tạo mã nhân viên (`NV...`) trong bảng `employees`.
4. **Không tạo tài khoản ADMIN mới bừa bãi** — chỉ cấp khi thật sự cần,
   và thu hồi ngay khi người đó không còn làm quản trị.

### 1.3. Khóa / mở khóa tài khoản

- Tài khoản vi phạm (mất sách nhiều lần, nợ phí lâu ngày, nghi bị lộ mật
  khẩu...) → bấm **Khóa** (trạng thái `LOCKED`): tài khoản đó không đăng
  nhập và không mượn được nữa, nhưng lịch sử mượn/trả/phạt vẫn giữ nguyên.
- Mở khóa: bấm **Mở khóa** sau khi đã xử lý xong vi phạm / thu hồi phí.
- Tài khoản độc giả khóa/mở tương tự trong **Quản lý độc giả**
  (`/readers`) — trạng thái độc giả và trạng thái tài khoản đăng nhập là
  hai trạng thái riêng, cần kiểm tra cả hai khi xử lý khiếu nại.

### 1.4. Đặt lại mật khẩu cho người dùng

- Admin đặt lại mật khẩu tạm cho tài khoản bị quên mật khẩu; người dùng
  phải đổi ngay sau khi đăng nhập lại (`/change-password`).
- **Không bao giờ** hỏi hay lưu mật khẩu của người khác dưới dạng plain
  text; mật khẩu chỉ lưu dạng BCrypt trong DB.

## 2. Quản lý danh mục dữ liệu

- **Thể loại** (`/categories`), **Tác giả** (`/authors`), **Nhà xuất bản**
  (`/publishers`), **Kệ sách** (`/shelves`): thêm/sửa/xóa.
- Xóa là **xóa mềm** (`deleted_at`): dữ liệu biến mất khỏi danh sách dùng
  hàng ngày nhưng lịch sử mượn/trả liên quan vẫn còn trong DB.
- **Sách** (`/books`): thêm sách mới (nhập ISBN, tiêu đề, tác giả, NXB,
  năm xuất bản, số trang...), tải ảnh bìa (JPEG/PNG/WebP, ≤ 5 MB).
- **Bản sao** (`/copies`): thêm bản sao cho một cuốn sách (mã `BC...`,
  barcode, kệ). Đổi trạng thái bản sao (`AVAILABLE` / `MAINTENANCE` /
  `LOST` / `DAMAGED`) khi kiểm kê hoặc khi sách hư/mất.
- **Lưu ý kho (BR-KHO-01):** `available_copies` của sách chỉ thay đổi
  cùng transaction với thay đổi trạng thái bản sao. Nếu phát hiện số liệu
  kho lệch (số bản trống không khớp số bản sao AVAILABLE), dừng cho mượn
  cuốn đó và báo cho người phụ trách kỹ thuật kiểm tra — không sửa tay
  trực tiếp trong DB.

## 3. Cấu hình hệ thống (`/admin/settings`)

Các giá trị trong bảng `system_settings` — **không sửa code khi muốn đổi
quy tắc**, chỉ chỉnh ở đây:

| Key | Mặc định | Ý nghĩa |
|---|---|---|
| `max_borrow_books` | 5 | Số bản sao tối đa 1 độc giả mượn cùng lúc |
| `borrow_days` | 14 | Số ngày mượn chuẩn |
| `max_renewals` | 1 | Số lần gia hạn tối đa mỗi cuốn |
| `fine_per_day` | 5000 | Phí quá hạn (VNĐ/ngày/cuốn) |
| `fine_lost_book` | 200000 | Phí mất sách (VNĐ/cuốn) |
| `fine_damaged_book` | 100000 | Phí hư hỏng (VNĐ/cuốn) |
| `allow_reader_registration` | true | Cho phép khách tự đăng ký tài khoản |
| `session_timeout_minutes` | 30 | Timeout phiên đăng nhập (phút) |

- Đổi xong kiểm tra lại bằng một phiếu mượn thử trước khi áp dụng rộng rãi.
- Đổi `fine_*` chỉ ảnh hưởng các khoản phí phát sinh **sau** thời điểm đổi,
  không tính lại phí đã tạo trước đó.

## 4. Báo cáo và thống kê (`/admin/reports`)

- **Dashboard Admin:** tổng số sách/bản sao, độc giả, nhân viên, sách
  đang mượn, sách quá hạn, phí chưa trả, yêu cầu chờ duyệt, mượn/trả
  trong ngày, biểu đồ mượn theo tháng, sách mượn nhiều nhất.
- **Báo cáo:** danh sách phiếu quá hạn, độc giả nợ phí, sách ít mượn
  (phục vụ kiểm kê/thanh lý). Xuất dữ liệu để đối soát khi cần.

## 5. Nhật ký hệ thống (Audit log)

- Vào **Nhật ký** (`/admin/audit-logs`): xem ai đã làm gì, với đối tượng
  nào, vào lúc nào, từ IP nào (bảng `audit_logs`).
- Dùng để điều tra khiếu nại (vd: "ai đã duyệt phiếu này?", "ai đổi
  trạng thái bản sao?").
- **Không xóa nhật ký** để "dọn dẹp" — nếu DB phình to, bàn với người phụ
  trách kỹ thuật về chính sách lưu trữ (archive) thay vì xóa.

## 6. Backup và khôi phục

- **Backup định kỳ:** xem `docs/DEPLOYMENT.md` mục 5 — script
  `./scripts/backup-db.sh` (khuyến nghị cron mỗi đêm 2h sáng), file lưu
  tại `backups/library_db_YYYYMMDD_HHMMSS.sql.gz`, giữ 30 ngày.
- **Kiểm tra backup:** mỗi tháng restore thử 1 file backup lên DB test
  để chắc chắn file backup dùng được — backup chưa từng restore thử thì
  chưa thể tin.
- **Restore:** `./scripts/restore-db.sh backups/<file>.sql.gz` — script
  hỏi xác nhận (gõ đúng tên DB) vì sẽ ghi đè toàn bộ DB. Chỉ Admin/DevOps
  được chạy lệnh này, và phải báo trước cho thủ thư vì app sẽ dừng trong
  lúc restore.
- **Tải backup ra khỏi VPS** (scp/rsync) để phòng trường hợp mất VPS —
  xem `docs/DEPLOYMENT.md` mục 4.2.

## 7. Vận hành hàng ngày

| Việc | Tần suất | Lệnh / vị trí |
|---|---|---|
| Kiểm tra app + DB đang chạy | Mỗi ngày | `docker compose ps`, `./scripts/logs.sh` |
| Xem phiếu quá hạn, nhắc độc giả | Mỗi ngày | Dashboard / Báo cáo quá hạn |
| Backup DB | Mỗi đêm (cron) | `./scripts/backup-db.sh` |
| Cập nhật hệ thống (apt + image) | Mỗi tháng | `sudo apt update && sudo apt upgrade -y`, rồi `docker compose pull` + `./scripts/deploy.sh` (làm ngoài giờ mở cửa) |
| Đổi mật khẩu admin | Mỗi 3 tháng | `/change-password` |
| Rà soát tài khoản ADMIN/LIBRARIAN | Mỗi quý | `/admin/users` — thu hồi tài khoản không còn dùng |

## 8. Xử lý sự cố thường gặp

| Triệu chứng | Kiểm tra / xử lý |
|---|---|
| Không mở được trang web | `docker compose ps` (app/db có chạy không?), `./scripts/logs.sh` xem lỗi, `ufw status` (cổng 80/443 có mở không?) |
| Đăng nhập báo sai mật khẩu dù đúng | Kiểm tra trạng thái tài khoản (có bị LOCKED không?), thử đặt lại mật khẩu; xem log app |
| Không mượn được dù sách còn trống | Kiểm tra: độc giả có phí chưa trả? Đã mượn đủ 5 cuốn? Bản sao có đang BORROWED bởi phiếu khác? (BR-MƯỢN-03) |
| Số bản trống lệch với thực tế | Dừng cho mượn cuốn đó, kiểm kê bản sao, báo kỹ thuật — không sửa tay `available_copies` trong DB |
| Hết dung lượng ổ đĩa | `docker system prune`, xóa backup cũ trong `backups/`, kiểm tra log Tomcat phình to |
| Nghi bị tấn công / tài khoản lạ | Khóa tài khoản nghi vấn, xem audit log, đổi mật khẩu admin, xem `SECURITY_REVIEW.md` |
