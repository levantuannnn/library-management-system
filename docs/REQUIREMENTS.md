# Yêu cầu phần mềm — Hệ thống Quản lý Thư viện (Library Management System)

> Phiên bản: 1.0 — 02/12/2026 · Ngôn ngữ: tiếng Việt · Stack: Java 17, JSP/Servlet (Jakarta, Tomcat 10.1), JDBC, MySQL 8, Maven, Bootstrap 5

## 1. Tổng quan

Hệ thống quản lý thư viện cho thư viện vừa và nhỏ: quản lý đầu sách, bản sao vật lý,
độc giả, nhân viên, mượn/trả, tiền phạt, thông báo, thống kê/báo cáo. Ba vai trò:
**ADMIN** (quản trị toàn hệ thống), **LIBRARIAN** (thủ thư, vận hành mượn/trả),
**READER** (độc giả, tra cứu và gửi yêu cầu mượn).

## 2. Functional Requirements

| ID | Yêu cầu | Actor | Ưu tiên |
|----|---------|-------|---------|
| FR-01 | Đăng nhập/đăng xuất bằng username + mật khẩu (BCrypt) | Tất cả | Must |
| FR-02 | Đổi mật khẩu (yêu cầu nhập mật khẩu cũ) | Tất cả | Must |
| FR-03 | Phân quyền theo role, chặn truy cập trái phép ở server | Tất cả | Must |
| FR-04 | CRUD đầu sách (thêm/sửa/xóa mềm/xem chi tiết) | Admin, Librarian | Must |
| FR-05 | Tìm kiếm/lọc/phân trang/sắp xếp sách | Tất cả | Must |
| FR-06 | Upload ảnh bìa (kiểm tra MIME, kích thước ≤ 5 MB) | Admin, Librarian | Should |
| FR-07 | CRUD thể loại, tác giả (N–N với sách), nhà xuất bản, kệ sách | Admin, Librarian | Must |
| FR-08 | Quản lý bản sao sách (mã bản sao, barcode, vị trí, trạng thái AVAILABLE/BORROWED/LOST/DAMAGED) | Admin, Librarian | Must |
| FR-09 | CRUD độc giả, mã độc giả, khóa/mở tài khoản | Admin, Librarian | Must |
| FR-10 | Đăng ký tài khoản độc giả (nếu `allow_reader_registration=true`) | Khách/Reader | Should |
| FR-11 | Reader gửi yêu cầu mượn (1 phiếu, nhiều bản sao) | Reader | Must |
| FR-12 | Librarian duyệt/từ chối yêu cầu mượn | Librarian | Must |
| FR-13 | Tạo phiếu mượn trực tiếp tại quầy | Librarian | Must |
| FR-14 | Gia hạn (tối đa `max_renewals` lần, không gia hạn khi quá hạn hoặc đã có phạt chưa trả) | Librarian, Reader | Must |
| FR-15 | Trả sách từng cuốn hoặc toàn bộ phiếu, cập nhật trạng thái bản sao + kho | Librarian | Must |
| FR-16 | Tính phí quá hạn theo `fine_per_day`, phí mất/hư theo cấu hình | Hệ thống | Must |
| FR-17 | Quản lý tiền phạt: UNPAID/PARTIAL/PAID, thanh toán một phần, lịch sử thanh toán | Admin, Librarian | Must |
| FR-18 | Thông báo: duyệt/từ chối, sắp đến hạn, quá hạn, tiền phạt; đánh dấu đã đọc | Tất cả | Should |
| FR-19 | Dashboard Admin/Librarian/Reader với số liệu thật + biểu đồ Chart.js | Tất cả | Must |
| FR-20 | Báo cáo: top 10 sách mượn nhiều nhất, mượn theo tháng, sách quá hạn | Admin | Should |
| FR-21 | Nhật ký hoạt động (audit log) cho thao tác quan trọng | Admin | Should |
| FR-22 | Quản lý cấu hình hệ thống (`system_settings`) | Admin | Must |
| FR-23 | Quản lý tài khoản nhân viên | Admin | Must |

## 3. Non-functional Requirements

| ID | Yêu cầu | Chỉ tiêu |
|----|---------|----------|
| NFR-01 | Hiệu năng | Trang danh sách < 2 s với 10.000 đầu sách (có index + phân trang) |
| NFR-02 | Bảo mật | BCrypt (cost 10+), PreparedStatement 100%, CSRF token, XSS escape (JSTL `c:out`), HttpOnly + SameSite cookie, không lộ stack trace |
| NFR-03 | Toàn vẹn dữ liệu | Mượn/trả/phạt chạy trong transaction, `SELECT ... FOR UPDATE` chống mượn trùng 1 bản sao |
| NFR-04 | Khả dụng | Docker Compose khởi động lại không mất dữ liệu (volume MySQL bền vững) |
| NFR-05 | Tương thích | Java 17, Tomcat 10.1, MySQL 8, trình duyệt hiện đại; responsive Desktop/Tablet/Mobile |
| NFR-06 | Bảo trì | MVC nghiêm ngặt: không SQL/business logic trong JSP; Controller mỏng, Service nghiệp vụ, DAO JDBC |
| NFR-07 | Kiểm thử | Unit + integration test; không báo pass nếu chưa chạy thật |
| NFR-08 | Triển khai | Chạy được bằng 1 lệnh `docker compose up -d`; MySQL không public port |

## 4. Business Requirements

- BR-1: Giảm thời gian xử lý mượn/trả tại quầy xuống dưới 2 phút/phiếu.
- BR-2: Mọi khoản phạt đều truy vết được tới phiếu mượn và bản sao cụ thể.
- BR-3: Không mất lịch sử khi xóa mềm sách/độc giả (soft delete).
- BR-4: Vận hành với ngân sách 0 đồng (ưu tiên Oracle Cloud Always Free).

## 5. User Stories (rút gọn, đầy đủ xem USE_CASE.md)

- US-01: Là độc giả, tôi muốn tìm sách theo tên/tác giả/thể loại để biết sách còn hay hết.
- US-02: Là độc giả, tôi muốn gửi yêu cầu mượn online để không phải đến quầy xếp hàng.
- US-03: Là thủ thư, tôi muốn duyệt yêu cầu mượn trong 1 màn hình để xử lý nhanh.
- US-04: Là thủ thư, tôi muốn hệ thống tự tính phí quá hạn để không tính sai.
- US-05: Là admin, tôi muốn xem dashboard tổng quan để biết sách nào được mượn nhiều nhất.
- US-06: Là độc giả, tôi muốn xem hạn trả và tiền phạt của mình để trả đúng hạn.

## 6. Acceptance Criteria (mẫu — áp dụng cho mọi chức năng)

- AC-1: Chức năng chỉ truy cập được với đúng role; trái role → 403/chuyển về trang đăng nhập.
- AC-2: Dữ liệu sai (validation) hiển thị lỗi rõ ràng, không ghi DB, không crash.
- AC-3: Mọi thay đổi kho/trạng thái đều nhất quán sau khi transaction commit/rollback.
- AC-4: Dashboard hiển thị số liệu thật từ DB, không hardcode.
- AC-5: Không có button chết: mọi button đều thực hiện đúng hành động hoặc bị vô hiệu hóa có lý do.

## 7. Ràng buộc hệ thống

- Không dùng Spring Boot/Hibernate/JPA/React/Node.js.
- Dùng `jakarta.servlet` (Tomcat 10.1), JSTL 3.0, `mysql-connector-j` 8.x.
- Không lưu mật khẩu plain text; không commit secret; không dùng tài khoản MySQL root cho ứng dụng.
- Không giả lập thanh toán trực tuyến khi chưa tích hợp cổng thanh toán thật.
