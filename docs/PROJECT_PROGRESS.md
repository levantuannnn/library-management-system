# Tiến độ dự án — Library Management System

Cập nhật: 02/12/2026 (Stage 1–13 hoàn thành về code/docs; Stage 14–15 chờ user).

## Stage 1 — Phân tích yêu cầu ✅ Hoàn thành
- `docs/REQUIREMENTS.md`, `docs/USE_CASE.md` (Use Case Diagram Mermaid), `docs/BUSINESS_RULES.md`.

## Stage 2–3 — Kiến trúc & Database ✅ Hoàn thành
- `docs/PROJECT_ARCHITECTURE.md`, `docs/DATABASE_DESIGN.md` (ERD Mermaid).
- `database/schema.sql` (19 bảng), `database/seed.sql` (1 admin, 2 librarian, 10 reader,
  30 đầu sách, 60 bản sao, 5 phiếu mượn, 3 phạt, 4 thông báo),
  `database/migrations/V1__initial_schema.sql`, `V2__seed_core.sql`, `V3__seed_catalog.sql`,
  `V4__borrow_detail_pending_status.sql` (thêm trạng thái PENDING cho chi tiết phiếu),
  `database/README.md`, `CONTRACT.md` (hợp đồng kỹ thuật chung).
- **Đã kiểm chứng trên MySQL 8.0.46 thật:** nạp schema + seed không lỗi; đếm đúng
  thiết kế; `available_copies` nhất quán 100%; ISBN seed đã sửa thành duy nhất +
  hợp lệ check digit; 13 hash BCrypt seed đã kiểm chứng khớp mật khẩu demo.

## Stage 4–9 — Backend + Frontend ✅ Hoàn thành (code), đã build thành công
- Backend (67 file Java + `pom.xml`): model/dao/service/util/filter/listener/exception/validation.
- Frontend (16 controller + 45 JSP + CSS/JS + `web.xml`).
- Vòng tích hợp đã sửa: getters `DashboardStatsDto` (JSP EL), gỡ `@WebFilter` trùng
  `web.xml`, trạng thái PENDING cho chi tiết phiếu chờ duyệt, trang chi tiết phiếu +
  form trả sách hiển thị chi tiết thật (checkbox thay vì nhập tay), `FineService.getFineById`,
  `AuditLogService` + trang audit-logs hiển thị dữ liệu thật, thêm `mockito-junit-jupiter`
  vào `pom.xml`, sửa `BookController.doDelete` thành `protected`.
- **Build thật:** `mvn -o -B package` → BUILD SUCCESS, WAR 7,8 MB
  (`target/library-management-system.war`).
- **Smoke test thật (Tomcat 10.1.62):** WAR deploy OK, `GET /login` → 200
  (form + CSRF token), POST login khi mất DB → lỗi thân thiện, 0 stack trace.

## Stage 10–11 — Testing & QA ✅ Hoàn thành (trong giới hạn sandbox)
- `mvn -o -B test`: **84 chạy — 65 pass, 0 fail, 0 error, 19 skipped** (BUILD SUCCESS).
  Xem chi tiết `docs/TEST_REPORT.md`.
- 19 DAO integration test skip vì sandbox chặn TCP của tiến trình Java tới MySQL
  (quyền `databases: Deny`) — không phải lỗi code. Bù bằng kiểm chứng tay trên
  MySQL thật: khóa `SELECT ... FOR UPDATE` chặn mượn trùng (session 2 gặp
  ERROR 1205 lock-wait-timeout).
- 4 lỗi test đã sửa xong (email `..`, SĐT có khoảng trắng, stub mock sai overload,
  `getInt()` trên mock) — xem `docs/TEST_REPORT.md` mục 2.1.

## Stage 12–13 — Docker & CI/CD ✅ Hoàn thành (chưa chạy container thật)
- `Dockerfile`, `docker-compose.yml`, `.dockerignore`, `.env.example`, 6 scripts
  (`build/deploy/backup-db/restore-db/restart/logs.sh`), `.github/workflows/ci.yml`,
  `docs/DEPLOYMENT.md`, `docs/USER_GUIDE.md`, `docs/ADMIN_GUIDE.md`,
  `docs/SECURITY_REVIEW.md`, `docs/ORACLE_FREE_TIER_NOTE.md`, `README.md`.
- `docker compose config -q` → exit 0. **Chưa chạy `docker compose up` được:**
  `dockerd` trong sandbox không tạo được bridge network (thiếu quyền NET_ADMIN).
  Cần chạy trên máy/VPS có Docker đầy đủ.

## Stage 14–15 — Chuẩn bị deploy ⏳ Đang làm (Render Free + TiDB Cloud)
- **02/12/2026 — Render Free + TiDB Cloud (Van chọn, thay Oracle làm
  phương án deploy trước vì không cần thẻ):** đã chuẩn bị xong code/docs,
  **chưa deploy thật** (chưa có tài khoản TiDB, chưa có repo GitHub,
  chưa có service Render — xem `docs/RENDER_DEPLOY.md`).
- File mới: `Dockerfile.render`, `docker/render-entrypoint.sh` (Tomcat
  nghe `$PORT` của Render), `render.yaml` (Blueprint, 1 web service Free,
  region Singapore), `scripts/render-init-db.sh` (import DB lên TiDB bằng
  TLS, port 4000), `database/tidb/schema-tidb.sql` + `seed-tidb.sql`
  (bản MySQL gốc giữ nguyên; khác duy nhất: TRUNCATE → DELETE FROM),
  `docs/RENDER_DEPLOY.md` (hướng dẫn từng bước tiếng Việt).
- Code sửa: `DbUtil` hỗ trợ `DB_USE_SSL` / `DB_SSL_MODE` / `DB_URL`
  (TiDB bắt buộc TLS) + test mới `DbUtilTest` (5 test build URL, không
  cần DB thật); `db.properties` + `.env.example` thêm chú thích TiDB.
  Mặc định `DB_USE_SSL=false` nên local/docker-compose cũ không đổi.
- **Kiểm chứng Render (xem `docs/TEST_REPORT.md` mục 6, chạy thật
  02/12/2026 16:11):** `render.yaml` parse OK bằng PyYAML;
  `mvn test`: **89 chạy — 70 pass, 0 fail, 0 error, 19 skipped**
  (19 skip là DAO cũ do sandbox chặn TCP; `DbUtilTest` mới 5/5 pass);
  `mvn package -DskipTests`: BUILD SUCCESS, WAR 7,8 MB.
  `docker build -f Dockerfile.render` chưa chạy được (cell này không có
  docker CLI; cell trước dockerd thiếu NET_ADMIN).
- Phương án Oracle Cloud Always Free (0 đồng) vẫn giữ trong
  `docs/DEPLOYMENT.md` mục 4 làm phương án dài hạn (máy luôn bật, không
  ngủ) — chưa làm vì Van chưa có tài khoản Oracle.
- Cần user làm (không ai khác làm thay được): tạo TiDB Cloud Starter
  (GitHub/Google, không cần thẻ) + tạo database `library_db` + import DB
  bằng script; tạo repo GitHub + push code; tạo Render Web Service +
  điền env vars TiDB. Không mua/tạo tài khoản trả phí khi chưa được duyệt.

## Lỗi còn tồn / Rủi ro
- Sandbox chặn TCP của Java (`other_tcp` + `databases` Deny): Maven không tải
  dependency trực tiếp (đã workaround: local repo điền bằng curl + `mvn -o`);
  Java không nối MySQL (19 DAO test skip; login thật chưa kiểm chứng trong
  sandbox). Trên máy/VPS bình thường các giới hạn này không tồn tại.
  → Muốn chạy đủ test tại đây: mở quyền Databases cho Muse
  (Settings → Permissions → Direct network protocols → databases → Ask).
- Docker daemon không chạy được trong sandbox (thiếu NET_ADMIN) → chưa kiểm
  chứng `docker compose up` và deploy container thật.
- File `.env` local (mật khẩu dev) đã tạo để chạy MySQL host; đã thêm vào
  `.gitignore`, không commit.

## Cần phê duyệt
- VPS (Oracle Cloud Always Free) / domain / GitHub repo: chưa có, cần user quyết định trước Stage 14.
- Không tự ý mua dịch vụ, không nâng cấp Pay As You Go khi chưa được duyệt.
