# Security Review — Hệ thống Quản lý Thư viện

> **Phạm vi và trạng thái:** Checklist này soát theo CONTRACT, `docs/BUSINESS_RULES.md`
> và `docs/PROJECT_ARCHITECTURE.md`. Tính đến 02/12/2026, code Backend
> (A) và Frontend (B) **đang được viết song song** — chưa có code để kiểm
> chứng trực tiếp, nên cột "Trạng thái" ghi **"Chưa kiểm chứng"** ở các mục
> thuộc về code, kèm theo **cách kiểm chứng** để chạy lại khi code xong.
> Chỉ mục nào kiểm chứng được từ file DevOps/test trong phạm vi QA+DevOps
> (C) mới ghi "Đạt". **Không ghi "Đạt" cho thứ chưa kiểm chứng.**

## 1. Checklist

| # | Hạng mục | Yêu cầu | Trạng thái | Cách kiểm chứng / Ghi chú |
|---|---|---|---|---|
| SEC-01 | Mật khẩu — BCrypt | Chỉ lưu BCrypt, cost 12; không lưu plain text; mật khẩu yếu (< 8 ký tự) bị từ chối; đổi mật khẩu yêu cầu mật khẩu cũ đúng | Chưa kiểm chứng (code) — Test sẵn: `PasswordUtilTest` | Chạy `mvn test -Dtest=PasswordUtilTest`; grep code: không có `password` plain text trong DB/seed (seed chỉ chứa hash `$2b$10$...`) |
| SEC-02 | SQL Injection | Mọi DAO dùng `PreparedStatement`, không nối chuỗi SQL (CONTRACT mục 5) | Chưa kiểm chứng (code) | Grep `src/main/java/com/library/dao`: tìm `+` nối vào SQL / `Statement` / `createQuery` với chuỗi nối — phải bằng 0 |
| SEC-03 | CSRF | Mọi POST có token `_csrf` (lấy từ session), server kiểm tra token (`CsrfUtil.isValid`); token tạo lúc login, regenerate session id | Chưa kiểm chứng (code) | Kiểm tra mọi `<form method="post">` trong JSP đều có hidden `_csrf`; test thủ công: POST không token phải bị từ chối (403/chuyển login) |
| SEC-04 | XSS | Mọi dữ liệu người dùng hiển thị qua JSTL `c:out` (escape); không dùng `${...}` thô trong JSP; không `innerHTML` với dữ liệu người dùng ở JS | Chưa kiểm chứng (code) | Grep JSP: `${` ngoài `c:out` / `fn:escapeXml`; test nhập `<script>alert(1)</script>` vào tên sách/độc giả rồi xem trang danh sách |
| SEC-05 | Session / Cookie | Cookie `HttpOnly`, `SameSite=Lax` (Secure khi HTTPS); regenerate session id sau login (`request.changeSessionId()`); timeout theo `session_timeout_minutes` (mặc định 30) | Chưa kiểm chứng (code) | Kiểm tra header `Set-Cookie` khi login; kiểm tra `web.xml`/listener set timeout; test: session cũ sau login không dùng được nữa |
| SEC-06 | Phân quyền | Kiểm tra quyền ở server (Filter + Service), không chỉ ẩn button: `/admin/*` chỉ ADMIN; `/librarian/*` ADMIN hoặc LIBRARIAN; `/reader/*` đã đăng nhập | Chưa kiểm chứng (code) | Test thủ công: đăng nhập Reader rồi truy cập trực tiếp `/admin/users` và `/librarian/...` phải bị chặn; tương tự Librarian vào `/admin/*` |
| SEC-07 | Upload ảnh bìa | Chỉ nhận MIME `image/jpeg`, `image/png`, `image/webp`; kích thước ≤ 5 MB; lưu ngoài `WEB-INF/uploads`, tên file ngẫu nhiên (không dùng tên gốc) | Chưa kiểm chứng (code) | Test upload file `.jsp`/`.exe` đổi đuôi `.png`, file ảnh > 5 MB — đều phải bị từ chối; kiểm tra file lưu có tên ngẫu nhiên |
| SEC-08 | Lộ stack trace / thông tin nhạy cảm | Lỗi nghiệp vụ trả thông báo thân thiện, không lộ stack trace; log server không ghi mật khẩu/token; trang lỗi chung (không hiện chi tiết exception) | Chưa kiểm chứng (code) | Gây lỗi cố ý (vd URL sai id, DB dừng) rồi xem trang lỗi trả về; grep log sau khi login: không có mật khẩu |
| SEC-09 | Secret không commit | Không commit `.env`, mật khẩu thật, private key, file backup DB lên Git; `.env.example` chỉ chứa placeholder | Đạt (phạm vi C) | `.env.example` chỉ có `doi-mat-khau-manh`; `.dockerignore` loại `.env`, `backups/`; **còn cần:** Backend/Frontend thêm `.gitignore` cho `.env`, `target/`, `backups/` ở repo (khi tạo repo) |
| SEC-10 | MySQL không public | Port 3306 không mở ra Internet (firewall + compose không map port); app dùng user `library_app` (quyền hạn chế), không dùng root | Đạt (cấu hình) | `docker-compose.yml` không có `ports:` cho service `db`; `DEPLOYMENT.md` mục 3.2 chỉ mở 22/80/443; kiểm tra lại bằng `nmap`/quét port sau deploy |
| SEC-11 | App không chạy root | Container app chạy user `tomcat` (non-root); file WAR và thư mục Tomcat thuộc về user đó | Đạt (Dockerfile) | `Dockerfile` có `USER tomcat` + `chown tomcat:tomcat`; kiểm tra sau deploy: `docker compose exec app whoami` → `tomcat` |
| SEC-12 | HTTPS | Production chạy sau Caddy/Nginx với Let's Encrypt; HTTP redirect sang HTTPS; cookie `Secure` khi HTTPS | Chưa kiểm chứng (chưa deploy) | Sau deploy có domain: kiểm tra `https://<DOMAIN>/` có chứng chỉ hợp lệ; `curl -i http://<DOMAIN>/` phải redirect 301 sang HTTPS |
| SEC-13 | Phụ thuộc (dependencies) | Không dùng thư viện có CVE nghiêm trọng đã biết; cập nhật định kỳ | Chưa kiểm chứng | Chạy `mvn dependency-check` hoặc `mvn versions:display-dependency-updates` khi có pom; rà soát trước mỗi lần deploy lớn |
| SEC-14 | Rate limiting / chống dò mật khẩu | Đăng nhập sai nhiều lần bị khóa/chậm lại (nếu có); không lộ "username đúng, mật khẩu sai" vs "username không tồn tại" | Chưa kiểm chứng (code) | Xem `AuthService`/`AuthController` có đếm lần sai/khóa tạm không; test: đăng nhập sai 10 lần liên tiếp rồi đăng nhập đúng |

## 2. Các lỗi thường gặp cần tránh (đã ghi trong CONTRACT — nhắc lại)

- **Không hardcode** giá trị cấu hình nghiệp vụ (`max_borrow_books`,
  `fine_per_day`...) trong Service — đọc qua `SettingsDao`/`SettingsService`.
- **Không nối chuỗi SQL** — kể cả ở câu `ORDER BY`/`LIKE`: `sortBy` phải
  kiểm tra nằm trong danh sách cho phép trước khi đưa vào SQL.
- **Không tin dữ liệu từ client:** mọi kiểm tra quyền/validation làm lại ở
  server; ẩn button ở giao diện không phải là bảo mật.
- **Không log secret:** mật khẩu, token CSRF, `DB_PASSWORD`,
  `MYSQL_ROOT_PASSWORD` không bao giờ xuất hiện trong log, URL hay
  thông báo lỗi.
- **Không dùng tài khoản root MySQL cho app:** app chỉ dùng `library_app`
  (quyền `SELECT, INSERT, UPDATE, DELETE` trên `library_db`).

## 3. Khi nào chạy lại review này

- Sau khi Backend + Frontend giao code lần đầu (chạy toàn bộ cột "Cách
  kiểm chứng").
- Trước mỗi lần deploy production.
- Sau mỗi lần đổi lớn về auth, upload, phân quyền hoặc cấu hình proxy/DB.
