# Deploy lên Render Free + TiDB Cloud — Hệ thống Quản lý Thư viện

> **Trạng thái: CHƯA deploy thật.** Tài liệu này là hướng dẫn chuẩn bị sẵn
> (code, `Dockerfile.render`, `render.yaml`, script import DB đã làm xong và
> đã kiểm chứng build/test ở local — xem mục 6). **Chưa có tài khoản TiDB,
> chưa có repo GitHub, chưa có service Render nào được tạo.** Không bịa URL
> `.onrender.com` — URL thật chỉ có sau khi bạn làm xong bước 3–4 dưới đây.

## Tóm tắt phương án

| Thành phần | Dịch vụ | Gói | Vì sao chọn |
|---|---|---|---|
| App (Tomcat 10.1 + WAR) | Render Web Service, Runtime Docker | **Free** — 512 MB RAM, 0.1 CPU, 750 giờ/tháng | Đăng nhập bằng GitHub, **không cần thẻ** |
| Database (MySQL) | **TiDB Cloud, Starter cluster** | **Free** — 5 GiB row + 5 GiB columnar, 50M Request Units/tháng/instance, tối đa 5 instance | MySQL-compatible, **không cần thẻ**, region Singapore |

**Không dùng:**
- **Postgres của Render** — Postgres free hết hạn sau **30 ngày** rồi xóa dữ liệu.
- **Aiven free MySQL** — đã bị khai tử, dịch vụ free **xóa ngày 21/12/2026**, không dùng được nữa.

## 0. Tương thích TiDB — đã kiểm tra

Kiểm tra ngày 02/12/2026 trên `database/schema.sql`, `database/seed.sql`,
`database/migrations/` và toàn bộ SQL trong code Java (`SELECT ... FOR UPDATE`,
`GROUP_CONCAT`):

| Hạng mục | Kết quả |
|---|---|
| Trigger / stored procedure / event / UDF / FULLTEXT / JSON | **Không có** — không có gì phải bỏ |
| `ENGINE=InnoDB` (19 bảng) | TiDB chấp nhận cú pháp, bỏ qua (chỉ có 1 engine) |
| `AUTO_INCREMENT`, `ENUM`, khóa ngoại (FK), `DECIMAL(12,2)`, `TIMESTAMP DEFAULT CURRENT_TIMESTAMP / ON UPDATE` | TiDB hỗ trợ |
| `SELECT ... FOR UPDATE` (chống mượn trùng 1 bản sao) | TiDB hỗ trợ trong pessimistic transaction (mặc định của TiDB Cloud) — **chưa kiểm chứng live** (chưa có TiDB thật) |
| `GROUP_CONCAT` (liệt kê tác giả) | TiDB hỗ trợ |
| `TRUNCATE TABLE` trong `seed.sql` | TiDB hạn chế TRUNCATE trên bảng có FK → **đã đổi thành `DELETE FROM`** trong bản TiDB |
| `CREATE DATABASE` | Tài khoản `<prefix>.root` của TiDB thường có quyền tạo DB; nếu báo lỗi quyền thì bỏ qua — DB đã tạo sẵn ở bước 1 |

Vì vậy repo có thêm bản TiDB riêng, **bản MySQL gốc giữ nguyên**:
- `database/tidb/schema-tidb.sql` — giống `schema.sql`, khác duy nhất:
  `borrow_details.status` đã gồm `PENDING` (gộp luôn migration V4, nên
  import TiDB **không cần** chạy thêm V4).
- `database/tidb/seed-tidb.sql` — dữ liệu **giống hệt** bản gốc
  (30 sách, 60 bản sao, 13 user, 10 độc giả, 5 phiếu, 3 phạt),
  khác duy nhất: `TRUNCATE TABLE` → `DELETE FROM` (thứ tự con-trước-cha).
  Đã đối chiếu bằng `diff`: ngoài 19 dòng TRUNCATE/DELETE và header,
  hai file seed giống nhau 100%.

Code Java cũng đã sửa để nối TiDB: `DbUtil` hỗ trợ `DB_USE_SSL=true`
(TLS bắt buộc, port 4000) và `DB_URL` làm override tùy chọn
(xem `src/main/java/com/library/util/DbUtil.java` + test
`src/test/java/com/library/util/DbUtilTest.java`). Mặc định
`DB_USE_SSL=false` nên chạy local/MySQL và docker-compose cũ không đổi.

## 1. Tạo TiDB Cloud (không cần thẻ)

1. Vào TiDB Cloud, đăng ký bằng **GitHub hoặc Google** (không cần thẻ).
2. Tạo cluster mới: gói **Starter** (free), region **Singapore**
   (`ap-southeast-1`) — gần Việt Nam nhất, trễ thấp.
3. Tạo database: Cluster → **Databases** → Create Database → tên
   **`library_db`** (khớp `DB_NAME` trong `render.yaml`).
4. Mở IP allowlist: Cluster → **Networking** → cho phép `0.0.0.0/0`
   (Render không có IP cố định ở gói free nên phải mở all — chấp nhận được
   cho demo vì tài khoản DB chỉ có quyền trên `library_db`; **không** dùng
   tài khoản này cho dữ liệu nhạy cảm thật).
5. Lấy thông tin kết nối: Cluster → **Connect** → chọn **MySQL** / **General**,
   ghi lại:
   - **Host**: dạng `<...>.tidbcloud.com`
   - **Port**: `4000`
   - **Username**: dạng `<prefix>.root` (ví dụ `abc123.root` — **nhớ cả
     phần prefix**, không chỉ `root`)
   - **Password**: mật khẩu bạn đặt lúc tạo cluster (đừng để lộ cho ai,
     đừng commit vào repo)

## 2. Import database lên TiDB

Cần máy có `mysql` client (Ubuntu: `sudo apt install -y mysql-client`).

```bash
cd ~/workspace/library-management-system   # thu muc goc cua repo
export TIDB_HOST='<host>.tidbcloud.com'
export TIDB_USER='<prefix>.root'
export TIDB_PASSWORD='<mat-khau-tidb>'
./scripts/render-init-db.sh
```

Script làm 3 việc: (1) kiểm tra đã tạo database `library_db` chưa
(nếu chưa sẽ báo lỗi và dừng — quay lại bước 1.3); (2) nạp
`database/tidb/schema-tidb.sql`; (3) nạp `database/tidb/seed-tidb.sql`,
rồi in số lượng kiểm tra — đúng sẽ là **30 books, 60 copies,
13 users, 10 readers**.

Cách chạy tay (nếu không dùng script): kết nối TLS bắt buộc, cổng 4000:

```bash
mysql --ssl-mode=REQUIRED -h '<host>.tidbcloud.com' -P 4000 \
  -u '<prefix>.root' -p library_db < database/tidb/schema-tidb.sql
mysql --ssl-mode=REQUIRED -h '<host>.tidbcloud.com' -P 4000 \
  -u '<prefix>.root' -p library_db < database/tidb/seed-tidb.sql
```

## 3. Đưa code lên GitHub (repo chưa tồn tại)

Repo GitHub cho dự án **chưa được tạo** — bạn (Van) cần tạo và push.
Mình không tự push vì chưa có remote/credentials.

```bash
# 1. Trên github.com: New repository, ten goi y library-management-system,
#    de Public (Render Free doc duoc repo public; repo Private van duoc
#    neu ban cap quyen Render doc repo — chon Public cho don gian).
# 2. O may local, trong thu muc goc cua repo:
cd ~/workspace/library-management-system
git init
git add .
git commit -m "Library Management System: Java JSP/Servlet + Render/TiDB deploy"
git branch -M main
git remote add origin https://github.com/<ten-ban>/library-management-system.git
git push -u origin main
```

Kiểm tra trước khi push: file `.env` (chứa mật khẩu dev) **đã có trong
`.gitignore`** nên sẽ không bị push. Không commit mật khẩu TiDB hay
Render vào repo — mọi secret chỉ điền trên dashboard (bước 4).

## 4. Tạo Web Service trên Render (không cần thẻ)

1. Vào Render, đăng nhập bằng **GitHub** (không cần thẻ).
2. **New → Web Service** → chọn repo `library-management-system`.
3. Cấu hình (khớp `render.yaml` ở root repo — Render tự đọc file này
   nếu bạn deploy bằng Blueprint; deploy tay thì điền giống hệt):
   - **Runtime:** Docker
   - **Dockerfile Path:** `./Dockerfile.render`
   - **Plan:** Free
   - **Region:** Singapore
   - **Health Check Path:** `/library-management-system/`
4. Điền **Environment Variables** (mục nào ghi `sync: false` trong
   `render.yaml` thì phải điền tay trên dashboard):
   | Biến | Giá trị |
   |---|---|
   | `DB_HOST` | host TiDB ở bước 1.5 |
   | `DB_PORT` | `4000` |
   | `DB_NAME` | `library_db` |
   | `DB_USER` | `<prefix>.root` |
   | `DB_PASSWORD` | mật khẩu TiDB |
   | `DB_USE_SSL` | `true` |
   | `JAVA_OPTS` | `-Xms128m -Xmx256m` |
5. Bấm **Create Web Service**. Lần build đầu mất **5–10 phút**
   (Maven tải dependency + build WAR).

## 5. Kiểm tra sau deploy

- Mở URL Render cấp, dạng `https://<ten-service>.onrender.com`
  rồi vào: `https://<ten-service>.onrender.com/library-management-system/login`
- Đăng nhập thử bằng tài khoản demo (xem `README.md`):
  `admin / Admin@123`, `librarian1 / Lib@123`, `reader1 / Reader@123`.
  **Đổi mật khẩu ngay sau lần đăng nhập đầu tiên** — tài khoản demo chỉ
  để test, không dùng lâu dài.
- Thử 1 luồng end-to-end: tìm sách → tạo phiếu mượn → duyệt → trả sách
  → kiểm tra tiền phạt / lịch sử.

## 6. Giới hạn — đọc trước khi coi đây là “production”

1. **Render Free ngủ sau 15 phút không có traffic.** Lần truy cập đầu
   sau khi ngủ phải chờ **~1 phút** để service thức dậy. Đây là giới
   hạn của gói free, không sửa được.
2. **750 giờ/tháng.** 1 service chạy liên tục 24/7 = ~720 giờ/tháng,
   vừa đủ cho **duy nhất 1 service**. Đừng tạo thêm service free khác
   trong cùng workspace kẻo hết giờ và bị suspend đến tháng sau.
3. **512 MB RAM / 0.1 CPU.** Đã chỉnh heap `-Xms128m -Xmx256m` cho vừa.
   App chạy được cho demo/lớp học, nhưng sẽ chậm khi nhiều người dùng
   cùng lúc.
4. **TiDB Starter scale-to-zero.** Sau một lúc không dùng, cluster về
   0 và lần truy cập đầu tiên có thể **chậm thêm vài chục giây** để
   cluster thức dậy. Dữ liệu trong TiDB thì vẫn giữ nguyên.
5. **Upload ảnh bìa sẽ mất khi Render restart.** Render Free **không có
   persistent disk** — file upload lưu trong container
   (`/assets/images/covers`) sẽ mất mỗi lần deploy/restart. Chỉ dùng
   demo; muốn giữ ảnh lâu dài phải dùng object storage (S3/Cloudflare R2)
   — ngoài phạm vi gói free này.
6. **Chưa kiểm chứng ở đây:** `docker build -f Dockerfile.render` và
   deploy thật lên Render/TiDB **chưa chạy được trong sandbox**
   (Docker daemon không tạo được bridge network — thiếu quyền NET_ADMIN;
   chưa có tài khoản TiDB/Render). `render.yaml` đã kiểm tra cú pháp
   bằng PyYAML (OK), `Dockerfile.render` đã review kỹ và dùng cùng
   stage build Maven với `Dockerfile` gốc (đã build WAR thành công).
   Xem nhật ký kiểm chứng ở `docs/TEST_REPORT.md` (mục Render).

## 7. Checklist nhanh

- [ ] TiDB Starter cluster (Singapore) + database `library_db` đã tạo
- [ ] `render-init-db.sh` chạy xong: 30 books / 60 copies / 13 users
- [ ] Code đã push lên GitHub (`.env` không bị push theo)
- [ ] Render Web Service (Docker, Free, Singapore) đã tạo, env vars
      TiDB đã điền đủ
- [ ] Mở được trang `/login`, đăng nhập demo thành công
- [ ] Đã đổi mật khẩu tài khoản demo
