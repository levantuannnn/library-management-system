# TEST REPORT — Hệ thống Quản lý Thư viện

> **Kết quả thật, không bịa.** Chạy lần cuối: 02/12/2026, Java 17.0.21.1, Maven 3.8.7,
> MySQL 8.0.46 (host), Tomcat 10.1.62 (smoke test).
>
> | Lệnh | Kết quả |
> |---|---|
> | `mvn -o -B test` | **84 test chạy: 65 pass, 0 fail, 0 error, 19 skipped** — BUILD SUCCESS |
> | `mvn -o -B package -DskipTests` | **BUILD SUCCESS** — WAR `target/library-management-system.war` (7,8 MB) |
> | Nạp `database/schema.sql` + `database/seed.sql` vào MySQL 8.0.46 | OK: 30 đầu sách, 60 bản sao, 13 user, 10 độc giả, 5 phiếu mượn, 3 khoản phạt |
> | Kiểm tra khóa `SELECT ... FOR UPDATE` (2 session MySQL) | **Pass:** session 2 bị `ERROR 1205 Lock wait timeout` khi session 1 đang giữ khóa bản sao → chống mượn trùng |
> | Kiểm tra nhất quán kho | **Pass:** 0 đầu sách lệch `available_copies` so với số bản sao AVAILABLE thực tế |
> | Smoke test Tomcat 10.1.62 + WAR | **Pass:** `GET /login` → 200, trang đăng nhập có form + CSRF token; `POST /login` khi DB không tới được → trang lỗi thân thiện (alert), **0 dòng stack trace** trong HTML |
> | Kiểm tra hash BCrypt seed (Python `bcrypt.checkpw`) | **Pass:** cả 13 tài khoản seed khớp mật khẩu demo (admin/Admin@123, librarian/Lib@123, reader/Reader@123) |
> | Kiểm tra ISBN seed (check digit ISBN-13) | **Pass:** 30 ISBN duy nhất, đều thỏa check digit |
>
> Ghi chú về `-o` (offline): máy sandbox này chặn TCP trực tiếp của tiến
> trình Java (xem mục 3), nên Maven không tải được dependency trực tiếp.
> Local repository đã được điền bằng curl qua egress proxy
> (`/tmp/resolve.py` + vòng lặp `fixloop.py`), rồi build/test chạy với
> `mvn -o`. **Trên máy bình thường có Internet, chạy `mvn -B test` /
> `mvn -B package` trực tiếp là đủ** — không cần bước này.

## 1. Cách chạy test

```bash
cd ~/workspace/library-management-system

# 1. Unit test (không cần DB):
mvn -B test -Dtest='PasswordUtilTest,FineCalculatorTest,ValidationUtilTest,ValidatorTest,BorrowServiceTest'

# 2. Toàn bộ test (DAO integration test sẽ SKIP nếu không có MySQL test):
mvn -B test

# 3. Toàn bộ test kèm MySQL test — đặt cả 2 bộ biến trỏ cùng một DB test
#    (DAO dùng DbUtil đọc DB_*, fixture dùng TEST_DB_* — xem
#    src/test/java/com/library/dao/DatabaseTestSupport.java):
export DB_HOST=localhost DB_PORT=3306 DB_NAME=library_db \
       DB_USER=library_app DB_PASSWORD='<mat-khau-test>'
export TEST_DB_HOST=localhost TEST_DB_PORT=3306 TEST_DB_NAME=library_db \
       TEST_DB_USER=library_app TEST_DB_PASSWORD='<mat-khau-test>'
mvn -B test
```

Kết quả chi tiết nằm ở `target/surefire-reports/` (file `.txt` từng class
+ `*.xml`).

## 2. Kết quả theo class (lần chạy 02/12/2026)

| Class | Chạy | Pass | Fail | Error | Skipped |
|---|---|---|---|---|---|
| `PasswordUtilTest` | 5 | 5 | 0 | 0 | 0 |
| `FineCalculatorTest` | 9 | 9 | 0 | 0 | 0 |
| `ValidationUtilTest` | 42 | 42 | 0 | 0 | 0 |
| `ValidatorTest` | 7 | 7 | 0 | 0 | 0 |
| `BorrowServiceTest` | 2 | 2 | 0 | 0 | 0 |
| `BookDaoTest` | 8 | 0 | 0 | 0 | 8 |
| `UserDaoTest` | 5 | 0 | 0 | 0 | 5 |
| `BorrowDaoTest` | 6 | 0 | 0 | 0 | 6 |
| **Tổng** | **84** | **65** | **0** | **0** | **19** |

Số 84 lượt chạy (không phải 47 test case thiết kế) là do các
`@ParameterizedTest` (ValidationUtil) chạy nhiều ca trên cùng một method.

### 2.1. Lỗi đã gặp và đã sửa (đều có trong lần chạy cuối: 0 fail)

| Lỗi | Nguyên nhân | Cách sửa |
|---|---|---|
| `ValidationUtilTest.invalidEmails`: `user@example..com` được coi là hợp lệ | Regex email cho phép `..` liên tiếp | `isValidEmail` từ chối `..`, local-part/domain bắt đầu/kết thúc bằng `.`/`-` |
| `ValidationUtilTest.invalidPhones`: `0901 234 567` được coi là hợp lệ | `isValidPhone` tự loại bỏ khoảng trắng/gạch ngang trước khi kiểm tra | Chỉ kiểm tra đúng chuỗi đã trim, không chuẩn hóa |
| `BorrowServiceTest` (2 test): `NotFoundException: Khong tim thay doc gia id=1` | Test stub `readerDao.findById(int)` nhưng Service gọi overload `findById(Connection, int)` | Test stub thêm overload có `Connection` |
| `BorrowServiceTest.createRequestSucceeds...`: `Vuot gioi han muon toi da 0 cuon` | Mockito mock `SettingsDao`: `getInt()` là method cụ thể nên không dùng stub `get()` | Test stub thêm `settingsDao.getInt(...)` |
| `BookController.doDelete` biên dịch lỗi | Khai `private` trong khi `HttpServlet.doDelete` là `protected` | Đổi thành `protected` + `@Override` |
| `BorrowServiceTest` biên dịch lỗi: `package org.mockito.junit.jupiter does not exist` | Mockito 5 tách `mockito-junit-jupiter` thành artifact riêng, không còn trong `mockito-core` | Thêm dependency `mockito-junit-jupiter:5.11.0` (test scope) vào `pom.xml` |

### 2.2. Integration test DAO — 19 skipped (không phải pass, không phải fail)

19 test `BookDaoTest`/`UserDaoTest`/`BorrowDaoTest` đều skip qua
`DatabaseTestSupport.assumeDatabaseAvailable()`. Nguyên nhân đã kiểm chứng:
tiến trình Java trong sandbox này **không mở được kết nối TCP tới MySQL**
(kể cả `127.0.0.1:3306`): socket Java nhận được thông báo chặn của
sandbox ("Database connections is turned off ... switch databases from
Deny to Ask") thay vì gói tin MySQL handshake, gây lỗi
`PacketTooBigException` ở Connector/J. MySQL server vẫn khỏe
(`max_allowed_packet = 64 MB`, đăng nhập bằng `mysql` CLI và Python
đều OK). **Muốn chạy 19 test này: mở quyền Databases cho Muse
(Settings → Permissions → Direct network protocols → databases → Ask),
hoặc chạy trên máy khác có Java được phép nối MySQL.**

Bù lại, logic DAO/SQL đã được kiểm chứng bằng tay trên MySQL thật:
- `schema.sql` + `seed.sql` nạp không lỗi; đếm đúng thiết kế.
- `available_copies` nhất quán 100% với trạng thái bản sao.
- Khóa `SELECT ... FOR UPDATE`: session 2 bị lock-wait-timeout khi
  session 1 đang giữ bản sao — đúng BR-MƯỢN-03.
- `BorrowDaoTest.doubleBorrowSameCopyIsRejectedAndRolledBack`
  (TC-BRW-06) ở tầng Service đã pass qua `BorrowServiceTest`
  (mock): mượn trùng → `BusinessException`, không insert gì thêm.

## 3. Giới hạn đã biết (không phải lỗi code — là điều kiện môi trường)

1. **Sandbox chặn TCP của tiến trình Java** (cả `other_tcp` và
   `databases` đều Deny): Maven không tải dependency trực tiếp
   (đã workaround bằng local repo điền qua curl + `mvn -o`); Java
   không nối được MySQL (19 DAO test skip; login thật trên Tomcat
   chưa kiểm chứng được trong sandbox — chỉ kiểm chứng được trang
   login render + lỗi thân thiện khi mất DB). Trên máy/VPS bình
   thường, các giới hạn này không tồn tại.
2. **Docker runtime không kiểm chứng được ở đây:** `dockerd` không
   tạo được bridge network (`operation not permitted` — thiếu
   quyền NET_ADMIN). `docker compose config -q` đã validate OK
   (exit 0); `Dockerfile`/`docker-compose.yml` chỉ mới được review
   bằng mắt + kiểm tra cú pháp, chưa chạy container thật. Cần chạy
   `docker compose up -d --build` trên máy có Docker đầy đủ.
3. **Testcontainers không dùng được ở đây:** không có Docker daemon;
   DAO test dùng MySQL qua env `TEST_DB_*` + tự skip khi không có DB.
4. **CI chưa cấp MySQL:** `.github/workflows/ci.yml` hiện chỉ chạy
   `mvn test` không kèm DB, nên DAO test sẽ SKIP trên CI; unit/service
   test chạy đầy đủ. Muốn DAO test chạy trên CI thì thêm MySQL service
   container vào workflow + đặt `TEST_DB_*`/`DB_*`.
5. **ISBN seed đã sửa:** ISBN seed ban đầu (`9786041111111`...) không
   thỏa check digit ISBN-13; đã tạo lại ISBN duy nhất, hợp lệ check
   digit (`9786041000018`, ...) và nạp lại seed thành công.

## 4. Giả định đã xác nhận (mục cũ của QA — nay đã đối chiếu với Backend)

| # | Giả định | Kết luận |
|---|---|---|
| A1 | `PasswordUtil.hash` dùng jBCrypt `gensalt(12)` | ✅ Đúng — TC-PW-01..05 pass |
| A2 | `FineCalculator.overdueFine` chặn số ngày âm về 0 | ✅ Đúng — TC-FINE-04 pass |
| A3 | ISBN seed không thỏa check digit | ✅ Đã sửa seed (xem mục 3.5); `ValidationUtil` có kiểm tra check digit |
| A4 | DAO `findById`/`findByIsbn`/`findByUsername` trả `null` khi không tìm thấy | ✅ Đúng theo code DAO |
| A5 | DAO `insertDetail`/`updateRequest`/`updateDetail` nhận `Connection` và không đóng nó | ✅ Đúng theo code DAO |
| A6 | `BorrowService` có constructor 5 DAO theo thứ tự `(BorrowDao, BookDao, ReaderDao, FineDao, SettingsDao)` | ✅ Đúng — có thêm overload 7 DAO; test biên dịch + pass |
| A7 | API các lớp Validator | ✅ `Validator`/`BookValidator`/`ReaderValidator`/`BorrowValidator` tồn tại; `ValidatorTest` pass |
| A8 | Model có JavaBean setter chuẩn | ✅ Đúng — test DAO/service biên dịch + pass |

## 5. Nhật ký chạy test

| Ngày | Lệnh | Kết quả | Ghi chú |
|---|---|---|---|
| 02/12/2026 | `mvn -o -B test` | **84 chạy: 65 pass, 0 fail, 0 error, 19 skip** — BUILD SUCCESS | Lần đầu: 3 fail + 1 error (mục 2.1), đã sửa hết và chạy lại xanh |
| 02/12/2026 | `mvn -o -B package` | **BUILD SUCCESS** — WAR 7,8 MB | `target/library-management-system.war` |
| 02/12/2026 | Nạp `schema.sql` + `seed.sql` vào MySQL 8.0.46 | OK | 30 sách / 60 bản sao / 13 user / 10 độc giả / 5 phiếu / 3 phạt |
| 02/12/2026 | Kiểm tra khóa `SELECT ... FOR UPDATE` (2 session) | **Pass** | Session 2 lock-wait-timeout (ERROR 1205) |
| 02/12/2026 | Smoke test Tomcat 10.1.62 + WAR | **Pass** (giới hạn: chưa login được do sandbox chặn DB) | `GET /login` 200; POST login lỗi thân thiện, 0 stack trace |
| 02/12/2026 | `docker compose config -q` | exit 0 | Chưa chạy container thật (dockerd thiếu NET_ADMIN) |
| 02/12/2026 16:11 | `mvn -o -B test` (sau khi thêm DbUtil SSL + DbUtilTest) | **89 chạy: 70 pass, 0 fail, 0 error, 19 skip** — BUILD SUCCESS | `DbUtilTest` mới 5/5 pass; 19 skip vẫn là DAO cũ (mục 2.2) |
| 02/12/2026 16:11 | `mvn -o -B package -DskipTests` (sau khi sửa DbUtil) | **BUILD SUCCESS** — WAR 7,8 MB | Cần kèm `-Dmaven.repo.local=/home/hatch/.m2/repository -s /home/hatch/.m2/settings.xml` ở cell này (Maven mặc định dùng `/root/.m2/repository` trống) |

## 6. Deploy Render Free + TiDB Cloud (02/12/2026)

Chuẩn bị deploy theo `docs/RENDER_DEPLOY.md`. **Chưa deploy thật**
(chưa có tài khoản TiDB/Render, chưa có repo GitHub).

### 6.1. Tương thích TiDB — đã kiểm tra bằng tay (không cần DB thật)

- `database/schema.sql` + `seed.sql` + `migrations/` + toàn bộ SQL trong
  code Java: **không có** trigger / stored procedure / event / UDF /
  FULLTEXT / JSON. `ENGINE=InnoDB`, `AUTO_INCREMENT`, `ENUM`, FK,
  `DECIMAL`, `TIMESTAMP ... ON UPDATE`, `GROUP_CONCAT` đều được TiDB hỗ trợ.
- Thay đổi duy nhất cho TiDB: `TRUNCATE TABLE` → `DELETE FROM` trong
  `database/tidb/seed-tidb.sql` (TiDB hạn chế TRUNCATE trên bảng có FK).
  Đã đối chiếu bằng `diff`: ngoài 19 dòng TRUNCATE/DELETE và header,
  file seed TiDB giống hệt bản gốc (cùng 30 sách / 60 bản sao / 13 user).
- `database/tidb/schema-tidb.sql` = bản gốc + `borrow_details.status`
  đã gồm `PENDING` (gộp V4, import TiDB không cần chạy thêm V4).
- `SELECT ... FOR UPDATE` (chống mượn trùng): TiDB hỗ trợ trong
  pessimistic transaction (mặc định TiDB Cloud) — **chưa kiểm chứng live**.

### 6.2. Kết quả kiểm chứng Render (chạy thật ở local)

| Kiểm tra | Kết quả |
|---|---|
| `render.yaml` parse bằng PyYAML | **OK** — 1 web service, plan free, region singapore, dockerfilePath `./Dockerfile.render`, đủ 7 env vars (`DB_HOST/DB_PORT=4000/DB_NAME/DB_USER/DB_PASSWORD/DB_USE_SSL=true/JAVA_OPTS=-Xms128m -Xmx256m`) |
| `bash -n scripts/render-init-db.sh` + `sh -n docker/render-entrypoint.sh` | **OK** — đúng cú pháp, không hardcode secret |
| `DbUtilTest` (mới, 5 test build JDBC URL, không cần DB thật) | **5/5 pass** — URL mặc định giữ `useSSL=false`; URL TiDB (port 4000) có `useSSL=true&requireSSL=true&sslMode=REQUIRED&verifyServerCertificate=false`; `VERIFY_IDENTITY` bật verify |
| `mvn -B -o test` (toàn bộ, 02/12/2026 16:11) | **89 chạy: 70 pass, 0 fail, 0 error, 19 skipped — BUILD SUCCESS.** Tăng từ 84 lên 89 nhờ 5 test `DbUtilTest` mới; 19 skipped vẫn là 19 DAO integration test cũ (sandbox chặn TCP của Java tới MySQL, xem mục 2.2). Lưu ý môi trường: cell này Maven mặc định dùng repo `/root/.m2/repository` (trống) — phải chạy kèm `-Dmaven.repo.local=/home/hatch/.m2/repository -s /home/hatch/.m2/settings.xml` mới dùng được repo đã điền sẵn. |
| `mvn -B -o package -DskipTests` (WAR, 02/12/2026 16:11) | **BUILD SUCCESS** — WAR 7,8 MB (`target/library-management-system.war`, build lại sau khi sửa `DbUtil`) |
| `docker build -f Dockerfile.render` | **Chưa chạy được ở đây:** cell này **không có sẵn docker CLI** (chưa cài docker.io); ở cell trước dockerd còn không tạo được bridge network (thiếu NET_ADMIN). Chỉ mới review bằng mắt + dùng cùng stage build Maven với `Dockerfile` gốc (đã build WAR thành công) + `render.yaml` parse OK. Cần chạy trên máy có Docker đầy đủ hoặc để Render build. |
| Deploy thật lên Render / TiDB | **Chưa làm** — cần user tạo TiDB + GitHub repo + Render service (xem `docs/RENDER_DEPLOY.md` mục 1–4). Không bịa URL `.onrender.com`. |
