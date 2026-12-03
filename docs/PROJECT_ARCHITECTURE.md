# Kiến trúc hệ thống — Library Management System

## 1. Tổng quan kiến trúc: MVC trên Jakarta Servlet / JSP

```
Browser ──▶ Caddy/Nginx (reverse proxy, HTTPS) ──▶ Tomcat 10.1 (WAR)
                                                              │
                                   ┌──────────── Filter ──────┤
                                   │  AuthFilter (đăng nhập) │
                                   │  AuthorizationFilter    │
                                   │  (quyền theo role)      │
                                   ▼                         ▼
                              Controller (Servlet mỏng)
                                   │ chỉ parse request/response
                                   ▼
                              Service (nghiệp vụ + transaction)
                                   │ validation, business rules
                                   ▼
                              DAO (JDBC PreparedStatement)
                                   ▼
                              MySQL 8 (HikariCP? không — dùng
                              DataSource qua JNDI/DriverManager
                              pool đơn giản trong DbUtil)
```

> Ghi chú: để giữ đúng stack bắt buộc (không Spring), project dùng JDBC thuần với
> `DbUtil` quản lý connection pool đơn giản (dựa trên `MysqlDataSource` của
> `mysql-connector-j`) và transaction thủ công qua `Connection.setAutoCommit(false)`.

## 2. Cấu trúc package

```
com.library
├── controller/   AuthController, BookController, ReaderController,
│                 BorrowController, ReturnController, FineController,
│                 CategoryController, AuthorController, PublisherController,
│                 ShelfController, CopyController, DashboardController,
│                 NotificationController, AdminController, SettingsController
├── service/      AuthService, BookService, ReaderService, BorrowService,
│                 ReturnService, FineService, NotificationService,
│                 DashboardService, CatalogService, SettingsService
├── dao/          UserDao, ReaderDao, EmployeeDao, BookDao, BookCopyDao,
│                 CategoryDao, AuthorDao, PublisherDao, ShelfDao,
│                 BorrowDao, ReturnDao, FineDao, NotificationDao,
│                 SettingsDao, AuditLogDao, DashboardDao (+ BaseDao)
├── model/        User, Reader, Employee, Book, BookCopy, Category, Author,
│                 Publisher, Shelf, BorrowRequest, BorrowDetail,
│                 ReturnRecord, Fine, FinePayment, Notification,
│                 SystemSetting, AuditLog, Role
├── dto/          BookDto, BorrowRequestDto, DashboardStatsDto,
│                 PagedResult<T>, ReaderDto
├── filter/       AuthFilter, AuthorizationFilter, CharacterEncodingFilter
├── listener/     AppContextListener (khởi tạo DataSource, scheduler nhắc hạn)
├── util/         DbUtil, PasswordUtil (BCrypt), CsrfUtil, ValidationUtil,
│                 DateUtil, FileUploadUtil
├── exception/    AppException, NotFoundException, ValidationException,
│                 UnauthorizedException, BusinessException
└── validation/   Validator, BookValidator, ReaderValidator, BorrowValidator
```

## 3. Quy tắc phân tầng

- **JSP** chỉ hiển thị (JSTL `c:out` chống XSS). Không SQL, không business logic.
- **Controller** chỉ: đọc tham số, gọi Service, chọn view/redirect, set flash message.
- **Service** chứa nghiệp vụ + transaction + kiểm tra quyền nghiệp vụ.
- **DAO** chỉ SQL qua `PreparedStatement`, map `ResultSet` → Model.
- Mọi lỗi nghiệp vụ ném `BusinessException`/`ValidationException`,
  Controller bắt và chuyển thành thông báo thân thiện, không lộ stack trace.

## 4. Bảo mật

- Mật khẩu: BCrypt (`org.mindrot:jbcrypt`, cost 12).
- Session: `HttpSession`, timeout theo `system_settings`, regenerate session id sau login,
  cookie `HttpOnly`, `SameSite=Lax` (Secure khi HTTPS).
- CSRF: token theo session, kiểm tra ở mọi POST (trừ login).
- Upload ảnh bìa: kiểm tra MIME (`image/jpeg|png|webp`), kích thước ≤ 5 MB,
  lưu ngoài `WEB-INF/uploads`, tên file ngẫu nhiên.

## 5. Cấu hình

Biến môi trường (xem `.env.example`): `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`,
`DB_PASSWORD`, `APP_CONTEXT_PATH`. Không commit secret. Cấu hình nghiệp vụ
(giới hạn mượn, phí) nằm trong bảng `system_settings`.

## 6. Triển khai

Docker Compose: `app` (Tomcat 10.1 + WAR) + `db` (MySQL 8, volume bền vững)
+ `proxy` (Caddy, HTTPS qua Let's Encrypt khi có domain). Xem `docs/DEPLOYMENT.md`.
