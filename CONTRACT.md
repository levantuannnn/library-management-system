# CONTRACT — Hợp đồng kỹ thuật chung (đọc kỹ trước khi code)

Dự án: `~/workspace/library-management-system` · Package gốc: `com.library`
Stack: Java 17, Jakarta Servlet 6.0 (Tomcat 10.1), JSP + JSTL 3.0, JDBC,
MySQL 8 (`mysql-connector-j` 8.3.x), jBCrypt 0.4, JUnit 5 + Mockito.
DB: `library_db`, schema tại `database/schema.sql`, seed tại `database/seed.sql`.
Cấu hình nghiệp vụ: bảng `system_settings` (keys: max_borrow_books=5,
borrow_days=14, max_renewals=1, fine_per_day=5000, fine_lost_book=200000,
fine_damaged_book=100000, allow_reader_registration=true, session_timeout_minutes=30).
KHÔNG hardcode các giá trị này trong Service — đọc qua `SettingsDao`/`SettingsService`.

## 1. Phân chia file (KHÔNG sửa file ngoài phạm vi của mình)

- **Backend (A):** `pom.xml`, `src/main/java/com/library/{model,dao,service,util,exception,validation,filter,listener}/**`,
  `src/main/resources/db.properties` (chỉ placeholder, không secret thật).
- **Frontend (B):** `src/main/java/com/library/controller/**`, toàn bộ `src/main/webapp/**`
  (JSP đặt tại `src/main/webapp/views/{auth,admin,librarian,reader,books,readers,borrow,return,fines,reports,common}/`,
  CSS `assets/css/style.css`, JS `assets/js/app.js`, `WEB-INF/web.xml`).
- **Tests/DevOps (C):** `src/test/**`, `Dockerfile`, `docker-compose.yml`, `.dockerignore`,
  `.env.example`, `scripts/*`, `.github/workflows/ci.yml`,
  `docs/{DEPLOYMENT,USER_GUIDE,ADMIN_GUIDE,SECURITY_REVIEW,TEST_REPORT}.md`, `README.md`.

## 2. DbUtil API (A tạo, B/C dùng)

```java
package com.library.util;
public final class DbUtil {
  public static Connection getConnection() throws SQLException; // đọc env DB_HOST (mặc định localhost), DB_PORT (3306), DB_NAME (library_db), DB_USER (library_app), DB_PASSWORD
  public static void closeQuietly(AutoCloseable... resources);
  public static void rollbackQuietly(Connection conn);
}
```

## 3. Model — 1 class/bảng, field camelCase map đúng cột DB

`Role, User(id,username,passwordHash,fullName,email,phone,roleId,roleName,status,createdAt,updatedAt,deletedAt),
Reader(id,userId,readerCode,fullName,email,phone,address,dateOfBirth,registeredDate,status),
Employee(id,userId,employeeCode,fullName,email,phone,position,hireDate,status),
Category(id,name,description), Author(id,name,bio,birthYear),
Publisher(id,name,address,phone,email), Shelf(id,code,name,location,capacity),
Book(id,isbn,title,categoryId,publisherId,publishedYear,language,pages,description,coverImage,totalCopies,availableCopies,status),
BookCopy(id,copyCode,barcode,bookId,shelfId,status,conditionNote,acquiredDate),
BorrowRequest(id,requestCode,readerId,librarianId,status,requestDate,approveDate,borrowDate,dueDate,returnDate,notes),
BorrowDetail(id,borrowRequestId,bookCopyId,status,dueDate,returnDate,renewedCount),
ReturnRecord(id,borrowDetailId,returnedBy,returnDate,conditionOnReturn,lateDays,fineAmount,notes),
Fine(id,readerId,borrowRequestId,borrowDetailId,type,amount,paidAmount,status),
FinePayment(id,fineId,amount,paymentMethod,paidBy,paymentDate,note),
Notification(id,userId,title,message,type,read,relatedId,createdAt),
SystemSetting(settingKey,settingValue,description), AuditLog(id,userId,action,entityType,entityId,details,ipAddress,createdAt)`.
Enum trạng thái dùng `String` đúng giá trị DB (AVAILABLE/BORROWED/LOST/DAMAGED, PENDING/APPROVED/REJECTED/BORROWED/RETURNED/PARTIAL_RETURNED/OVERDUE/CANCELLED, UNPAID/PARTIAL/PAID, ACTIVE/LOCKED).

## 4. DTO

`dto/PagedResult<T>` (fields: `items`, `page`, `pageSize`, `totalItems`, `totalPages`; constructor đầy đủ),
`dto/BookDto` (extends/kèm: `Book book`, `categoryName`, `publisherName`, `authorNames`, `availableCopies`),
`dto/DashboardStatsDto` (fields public kiểu long/BigDecimal: totalBooks, totalCopies, totalReaders, totalEmployees, borrowedBooks, availableBooks, overdueBooks, totalUnpaidFines, todayBorrows, todayReturns, pendingRequests, myBorrowed, myOverdue, myUnpaidFines; `borrowByMonth` List<Map<String,Object>>, `topBooks` List<BookDto>).

## 5. DAO — tên method bắt buộc (C test theo tên này)

Mỗi DAO: `findById(int)`, `findAll()`, `insert(T)` trả về id (int), `update(T)` boolean.
Riêng: `UserDao.findByUsername(String)`; `ReaderDao.findByUserId(int)`, `findByCode(String)`,
`search(String keyword,int page,int pageSize)`; `BookDao.search(String keyword,Integer categoryId,Integer authorId,Integer publisherId,int page,int pageSize,String sortBy)`,
`findByIsbn(String)`, `findCopiesByBook(int)`, `findCopyById(int)`, `insertCopy(BookCopy)`, `updateCopy(BookCopy)`,
`findCopyByIdForUpdate(Connection,int)` (SELECT ... FOR UPDATE), `updateAvailableCopies(Connection,int,int)`;
`BorrowDao.findRequestById(int)`, `findDetailsByRequest(int)`, `insertRequest(Connection,BorrowRequest)` trả id,
`insertDetail(Connection,BorrowDetail)`, `updateRequest(Connection,BorrowRequest)`, `updateDetail(Connection,BorrowDetail)`,
`searchRequests(String status,Integer readerId,int page,int pageSize)`;
`FineDao.findUnpaidByReader(int)`, `findByDetailAndType(int,String)`, `insert(Connection,Fine)`, `update(Connection,Fine)`, `insertPayment(Connection,FinePayment)`;
`SettingsDao.get(String key)` trả `String` (null nếu không có), `getAll()`, `update(String,String)`;
`NotificationDao.findByUser(int,boolean unreadOnly)`, `insert(Notification)`, `markRead(int,int)`, `countUnread(int)`;
`AuditLogDao.insert(AuditLog)`; `CategoryDao/AuthorDao/PublisherDao/ShelfDao` dùng CRUD chuẩn + `softDelete(int)`.
Mọi DAO dùng `PreparedStatement`, không nối chuỗi SQL. Method nhận `Connection` KHÔNG đóng connection đó.

## 6. Service — chữ ký bắt buộc (B chỉ gọi các method này)

```java
AuthService: User login(String username, String rawPassword); void changePassword(int userId,String oldPw,String newPw); User getUserById(int id);
BookService: PagedResult<BookDto> search(String kw,Integer catId,Integer authorId,Integer pubId,int page,int size,String sortBy);
  BookDto getDetail(int bookId); int createBook(Book b, List<Integer> authorIds); void updateBook(Book b, List<Integer> authorIds);
  void softDeleteBook(int bookId); List<BookCopy> listCopies(int bookId); int addCopy(BookCopy c); void updateCopyStatus(int copyId,String status,String note);
  List<Category> listCategories(); int saveCategory(Category c); void deleteCategory(int id);
  List<Author> listAuthors(); int saveAuthor(Author a); void deleteAuthor(int id);
  List<Publisher> listPublishers(); int savePublisher(Publisher p); void deletePublisher(int id);
  List<Shelf> listShelves(); int saveShelf(Shelf s);
ReaderService: PagedResult<Reader> search(String kw,int page,int size); Reader getById(int id); Reader getByUserId(int userId);
  int createReader(Reader r,String username,String rawPassword); void updateReader(Reader r); void setStatus(int readerId,String status);
  List<BorrowRequest> borrowHistory(int readerId);
BorrowService: BorrowRequest createRequest(int readerId,List<Integer> copyIds,String notes);
  BorrowRequest createDirectLoan(int readerId,List<Integer> copyIds,int librarianId);
  void approve(int requestId,int librarianId); void reject(int requestId,int librarianId,String reason);
  void confirmBorrow(int requestId,int librarianId); void renew(int detailId,int userId);
  PagedResult<BorrowRequest> listRequests(String status,Integer readerId,int page,int size);
  BorrowRequest getRequestDetail(int requestId); void cancelRequest(int requestId,int readerId);
ReturnService: void returnCopies(int requestId,List<Integer> detailIds,int librarianId,Map<Integer,String> conditions);
  void returnAll(int requestId,int librarianId);
FineService: List<Fine> listByReader(int readerId); PagedResult<Fine> listAll(String status,int page,int size);
  void pay(int fineId,java.math.BigDecimal amount,String method,int paidBy); java.math.BigDecimal totalUnpaid(int readerId);
NotificationService: List<Notification> listForUser(int userId,boolean unreadOnly); void markRead(int id,int userId);
  int countUnread(int userId); void notify(int userId,String title,String message,String type,Integer relatedId);
DashboardService: DashboardStatsDto adminStats(); DashboardStatsDto librarianStats(); DashboardStatsDto readerStats(int readerId);
  List<java.util.Map<String,Object>> borrowByMonth(int months); List<BookDto> topBorrowedBooks(int limit);
SettingsService: java.util.Map<String,String> getAll(); String get(String key); void update(String key,String value);
AuditLogService (them o vong tich hop): List<AuditLog> listRecent(int limit);
FineService (them o vong tich hop): Fine getFineById(int fineId);
BorrowService (them o vong tich hop): List<BorrowDetail> listDetails(int requestId); BorrowRequest.getRequestDetail() tra ve kem details.
Quy tac trang thai chi tiet muon: PENDING (phieu cho duyet) -> BORROWED (da xac nhan) -> RETURNED/LOST/DAMAGED/OVERDUE. Chi tiet PENDING khong dem vao so sach dang muon, nhung dem vao gioi han muon.
```
Mọi Service: constructor không tham số (tự tạo DAO) VÀ constructor nhận DAO (để test/mock).
Ngoại lệ nghiệp vụ: `BusinessException extends AppException`, `ValidationException`, `NotFoundException`, `UnauthorizedException`.
Mượn/trả/phạt: transaction thủ công, `SELECT ... FOR UPDATE` trên `book_copies`, rollback khi lỗi, kiểm tra đủ BR trong `docs/BUSINESS_RULES.md`.

## 7. Util — API bắt buộc (C test theo API này)

```java
PasswordUtil: static String hash(String raw); static boolean check(String raw,String hash); // BCrypt, cost 12
ValidationUtil: static boolean isValidEmail(String); static boolean isValidIsbn(String); static boolean isValidPhone(String); static void requireNonBlank(String field,String value);
FineCalculator: static java.math.BigDecimal overdueFine(int lateDays, java.math.BigDecimal perDay); static int lateDays(java.time.LocalDate due, java.time.LocalDate returned);
CsrfUtil: static String generateToken(); static boolean isValid(HttpSession session,String token);
DateUtil: static java.time.LocalDate parseDate(String); static String formatDate(java.time.LocalDate);
FileUploadUtil: static String saveCoverImage(Part part,String uploadDir) throws ValidationException; // kiểm tra MIME jpeg/png/webp, <=5MB
```

## 8. Filter/Listener (A)

- `CharacterEncodingFilter` (UTF-8, `/*`), `AuthFilter` (`/*`, cho qua `/login`, `/register`, `/assets/*`, `/css/*`, `/js/*`; chưa login → redirect `/login`),
  `AuthorizationFilter`: `/admin/*` chỉ ADMIN; `/librarian/*` ADMIN hoặc LIBRARIAN; `/reader/*` đã đăng nhập; `/views/admin/*` chỉ ADMIN (tương tự cho librarian/reader).
- `AppContextListener`: khởi tạo, kiểm tra kết nối DB lúc start (log lỗi, không crash app nếu DB chưa có — để Tomcat vẫn lên).
- Session timeout: đọc `session_timeout_minutes` từ settings (mặc định 30), set ở login.
- Login xong: regenerate session id (`request.changeSessionId()`), lưu `sessionUser` (User) + `csrfToken`.

## 9. Controller/JSP quy ước (B)

- Controller là Servlet, `@WebServlet`, map: `/login`, `/logout`, `/register`, `/change-password`, `/dashboard`,
  `/books/*`, `/readers/*`, `/borrow/*`, `/return/*`, `/fines/*`, `/catalog/*` (tìm sách),
  `/categories/*`, `/authors/*`, `/publishers/*`, `/shelves/*`, `/copies/*`,
  `/admin/*` (dashboard, users, settings, audit-logs, reports), `/notifications/*`, `/profile`.
- Mọi POST có CSRF token (hidden input `_csrf`, lấy từ session). PRG pattern: POST xong redirect + flash message qua session (`flashSuccess`/`flashError`).
- JSP dùng JSTL (`c:out` cho mọi dữ liệu người dùng), Bootstrap 5 CDN, Chart.js CDN cho dashboard.
  Layout chung: `views/common/header.jsp`, `footer.jsp`, `sidebar.jsp` (menu theo role), `layout.jsp` (nếu dùng include).
- Không SQL/logic nghiệp vụ trong JSP. Không button chết. Empty/loading/error states đầy đủ.
- Upload ảnh bìa: form `enctype=multipart/form-data`, input `coverImage`.

## 10. Pom (A) — dependencies bắt buộc

`jakarta.servlet-api 6.0.0` (provided), `jakarta.servlet.jsp.jstl-api 3.0.0` + `org.glassfish.web:jakarta.servlet.jsp.jstl 3.0.1`,
`com.mysql:mysql-connector-j 8.3.0`, `org.mindrot:jbcrypt 0.4`, `com.google.code.gson:gson 2.10.1` (cho JSON dashboard API nếu cần),
JUnit 5 `org.junit.jupiter:junit-jupiter 5.10.2` (test), `org.mockito:mockito-core 5.11.0` (test), `org.testcontainers:mysql 1.19.7` (test, optional),
`maven-war-plugin 3.4.0`, `maven-compiler-plugin` (release 17), war name `library-management-system`, `maven-surefire-plugin 3.2.5`.
