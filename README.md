# Hệ thống Quản lý Thư viện (Library Management System)

Hệ thống quản lý thư viện chạy trên web: tra cứu và mượn/trả sách, quản
lý độc giả, tính phí quá hạn/mất/hư, thông báo, báo cáo thống kê và quản
trị hệ thống — phân quyền theo 3 vai trò: **Quản trị (Admin)**,
**Thủ thư (Librarian)**, **Độc giả (Reader)**.

## Công nghệ

- **Backend:** Java 17, Jakarta Servlet 6.0 (Tomcat 10.1), JSP + JSTL 3.0, JDBC
- **Database:** MySQL 8 (`mysql-connector-j` 8.3.x)
- **Bảo mật:** BCrypt (jBCrypt, cost 12), CSRF token, session regenerate sau login
- **Test:** JUnit 5 + Mockito (+ Testcontainers MySQL, optional)
- **Deploy:** Docker + Docker Compose, Caddy (reverse proxy + HTTPS Let's Encrypt)

Chi tiết kỹ thuật: xem [`CONTRACT.md`](CONTRACT.md) (hợp đồng kỹ thuật
chung), [`docs/PROJECT_ARCHITECTURE.md`](docs/PROJECT_ARCHITECTURE.md)
và [`docs/BUSINESS_RULES.md`](docs/BUSINESS_RULES.md).

## Cách chạy

### Docker Compose (khuyến nghị)

```bash
cp .env.example .env
# Mở .env và ĐỔI DB_PASSWORD + MYSQL_ROOT_PASSWORD thành mật khẩu mạnh.
docker compose up -d --build
# Mở: http://localhost:8080/library-management-system/
```

Dừng (giữ dữ liệu): `docker compose down`.
Xem hướng dẫn đầy đủ: [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md).

### Local (Maven + Tomcat, không Docker)

```bash
# 1. Tạo DB + nạp schema/seed (MySQL 8):
mysql -u root -p library_db < database/schema.sql
mysql -u root -p library_db < database/seed.sql

# 2. Build + deploy WAR lên Tomcat 10.1:
export DB_HOST=localhost DB_NAME=library_db DB_USER=library_app DB_PASSWORD='<mat-khau>'
mvn -B package
cp target/library-management-system.war $CATALINA_HOME/webapps/
```

## Tài khoản demo

> ⚠️ **Chỉ dùng cho dev/test. Đổi mật khẩu ngay sau lần đăng nhập đầu
> tiên. Không dùng tài khoản demo ở production.**

| Tài khoản | Mật khẩu | Vai trò |
|---|---|---|
| `admin` | `Admin@123` | Quản trị viên |
| `librarian1` | `Lib@123` | Thủ thư |
| `reader1` | `Reader@123` | Độc giả |

(Còn `librarian2` / `Lib@123` và `reader2`–`reader10` / `Reader@123` trong
`database/seed.sql`.)

## Quy tắc nghiệp vụ chính

- Mượn tối đa **5 cuốn**/độc giả, thời gian mượn **14 ngày**, gia hạn tối
  đa **1 lần**/cuốn.
- Phí quá hạn **5.000 VNĐ/ngày/cuốn**; phí mất sách 200.000 VNĐ, phí hư
  hỏng 100.000 VNĐ (mặc định — Admin chỉnh được trong Cài đặt).
- Một bản sao tại một thời điểm chỉ thuộc về 1 phiếu đang mượn
  (ép bằng transaction + `SELECT ... FOR UPDATE`).
- Có phí chưa trả thì không mượn thêm được.
- Xem đầy đủ: [`docs/BUSINESS_RULES.md`](docs/BUSINESS_RULES.md).

## Cấu trúc thư mục

```
library-management-system/
├── CONTRACT.md                  # Hợp đồng kỹ thuật chung (đọc trước khi code)
├── Dockerfile                   # Java 17 + Tomcat 10.1, chạy user tomcat
├── docker-compose.yml           # app + db (MySQL 8) + proxy Caddy (profile proxy)
├── .env.example                 # Mẫu biến môi trường (không mật khẩu thật)
├── pom.xml                      # Maven (jakarta.servlet, mysql-connector-j, jbcrypt, junit5, mockito)
├── database/
│   ├── schema.sql               # Schema MySQL 8 (utf8mb4, InnoDB)
│   └── seed.sql                 # Dữ liệu mẫu (30 sách, 10 độc giả, ...)
├── src/
│   ├── main/java/com/library/
│   │   ├── model/ dao/ service/ dto/ util/ validation/
│   │   ├── exception/ filter/ listener/ controller/
│   │   └── resources/db.properties
│   ├── main/webapp/             # JSP (views/*), assets/css, assets/js, WEB-INF/web.xml
│   └── test/java/com/library/   # Unit + integration test
│       ├── util/                # PasswordUtilTest, FineCalculatorTest, ValidationUtilTest
│       ├── validation/          # ValidatorTest
│       ├── dao/                 # BookDaoTest, BorrowDaoTest, UserDaoTest (+ DatabaseTestSupport)
│       └── service/             # BorrowServiceTest (transaction mượn trùng)
├── scripts/
│   ├── build.sh deploy.sh restart.sh logs.sh
│   └── backup-db.sh restore-db.sh
├── .github/workflows/ci.yml     # CI: mvn test + package + docker build (không push/deploy)
└── docs/
    ├── REQUIREMENTS.md USE_CASE.md DATABASE_DESIGN.md PROJECT_ARCHITECTURE.md
    ├── BUSINESS_RULES.md PROJECT_PROGRESS.md
    ├── DEPLOYMENT.md            # Chạy local, deploy VPS, Oracle Cloud Free Tier
    ├── USER_GUIDE.md            # Hướng dẫn Độc giả / Thủ thư
    ├── ADMIN_GUIDE.md           # Hướng dẫn Quản trị
    ├── SECURITY_REVIEW.md       # Checklist bảo mật
    └── TEST_REPORT.md           # Báo cáo test (kết quả thật, không bịa)
```

## Tài liệu

- [Hướng dẫn triển khai](docs/DEPLOYMENT.md) — local, VPS Ubuntu, Oracle
  Cloud Always Free (0 đồng), backup/restore/rollback.
- [Hướng dẫn sử dụng](docs/USER_GUIDE.md) — đăng nhập, tìm sách, mượn/trả,
  xem và nộp phạt.
- [Hướng dẫn quản trị](docs/ADMIN_GUIDE.md) — tài khoản, cấu hình, backup,
  nhật ký, xử lý sự cố.
- [Security Review](docs/SECURITY_REVIEW.md) — checklist BCrypt,
  PreparedStatement, CSRF, XSS, cookie, upload, secret.
- [Test Report](docs/TEST_REPORT.md) — 47 test case, cách chạy, giới hạn
  đã biết (hiện chưa chạy được — xem báo cáo).

## Kiểm thử

```bash
mvn -B test           # unit test + DAO test (DAO test tự skip nếu không có MySQL test)
```

Cách chạy kèm MySQL test và bảng test case đầy đủ: xem
[`docs/TEST_REPORT.md`](docs/TEST_REPORT.md).

## Trạng thái deploy

> **Chưa deploy production** — chưa có VPS, domain hay GitHub repo. Xem
> [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md) (đầu tài liệu) để biết phương
> án ưu tiên (Oracle Cloud Always Free) và các bước cần phê duyệt trước
> khi tạo tài khoản/mua dịch vụ.
# library-management-system
