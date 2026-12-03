-- ============================================================
-- Library Management System — seed.sql (dữ liệu mẫu)
-- Mật khẩu demo (đổi ngay sau khi đăng nhập lần đầu):
--   admin / Admin@123 | librarian1, librarian2 / Lib@123
--   reader1..reader10 / Reader@123
-- Mật khẩu lưu dạng BCrypt, KHÔNG plain text.
-- ============================================================
USE library_db;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS=0;
TRUNCATE TABLE audit_logs;
TRUNCATE TABLE notifications;
TRUNCATE TABLE fine_payments;
TRUNCATE TABLE fines;
TRUNCATE TABLE return_records;
TRUNCATE TABLE borrow_details;
TRUNCATE TABLE borrow_requests;
TRUNCATE TABLE book_copies;
TRUNCATE TABLE book_authors;
TRUNCATE TABLE books;
TRUNCATE TABLE shelves;
TRUNCATE TABLE publishers;
TRUNCATE TABLE authors;
TRUNCATE TABLE categories;
TRUNCATE TABLE employees;
TRUNCATE TABLE readers;
TRUNCATE TABLE users;
TRUNCATE TABLE roles;
TRUNCATE TABLE system_settings;
SET FOREIGN_KEY_CHECKS=1;

INSERT INTO roles (id, name, description) VALUES
(1,'ADMIN','Quản trị hệ thống'),(2,'LIBRARIAN','Thủ thư'),(3,'READER','Độc giả');

INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('max_borrow_books','5','Số bản sao tối đa 1 độc giả được mượn cùng lúc'),
('borrow_days','14','Số ngày mượn chuẩn'),
('max_renewals','1','Số lần gia hạn tối đa mỗi cuốn'),
('fine_per_day','5000','Phí quá hạn VNĐ/ngày/cuốn'),
('fine_lost_book','200000','Phí mất sách VNĐ/cuốn'),
('fine_damaged_book','100000','Phí hư hỏng VNĐ/cuốn'),
('allow_reader_registration','true','Cho phép khách tự đăng ký tài khoản độc giả'),
('session_timeout_minutes','30','Thời gian timeout phiên đăng nhập (phút)');

INSERT INTO users (id, username, password_hash, full_name, email, phone, role_id, status) VALUES
(1,'admin','$2a$12$X/mZ3yLgqipB8vzJPwBHxugWlAV5tt6ZACC15nqSsAPwywezWhSju','Quản Trị Viên','admin@library.local','0900000001',1,'ACTIVE'),
(2,'librarian1','$2a$12$hYhTZuwOFw3ssaSHK.MUy.AmTfsF/.dSmAGatJSeKK4mk2krL5k9.','Trần Thị Lan','lan@library.local','0900000002',2,'ACTIVE'),
(3,'librarian2','$2a$12$hYhTZuwOFw3ssaSHK.MUy.AmTfsF/.dSmAGatJSeKK4mk2krL5k9.','Phạm Văn Hùng','hung@library.local','0900000003',2,'ACTIVE'),
(4,'reader1','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 01','reader1@example.com','0910000001',3,'ACTIVE'),
(5,'reader2','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 02','reader2@example.com','0910000002',3,'ACTIVE'),
(6,'reader3','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 03','reader3@example.com','0910000003',3,'ACTIVE'),
(7,'reader4','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 04','reader4@example.com','0910000004',3,'ACTIVE'),
(8,'reader5','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 05','reader5@example.com','0910000005',3,'ACTIVE'),
(9,'reader6','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 06','reader6@example.com','0910000006',3,'ACTIVE'),
(10,'reader7','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 07','reader7@example.com','0910000007',3,'ACTIVE'),
(11,'reader8','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 08','reader8@example.com','0910000008',3,'ACTIVE'),
(12,'reader9','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 09','reader9@example.com','0910000009',3,'ACTIVE'),
(13,'reader10','$2a$12$3XeYrhNHaAdZIl7DXqRfYuiLpKECHTEhjC3XWTXyFfX/ojjrZGWlW','Độc Giả 10','reader10@example.com','0910000010',3,'ACTIVE');

INSERT INTO employees (user_id, employee_code, full_name, email, phone, position, hire_date, status) VALUES
(2,'NV001','Trần Thị Lan','lan@library.local','0900000002','LIBRARIAN','2023-01-15','ACTIVE'),
(3,'NV002','Phạm Văn Hùng','hung@library.local','0900000003','LIBRARIAN','2023-06-01','ACTIVE');

INSERT INTO readers (user_id, reader_code, full_name, email, phone, address, date_of_birth, registered_date, status) VALUES
(4,'DG001','Độc Giả 01','reader1@example.com','0910000001','Số 1 đường Lê Lợi, TP.HCM','1991-02-12','2024-02-10','ACTIVE'),
(5,'DG002','Độc Giả 02','reader2@example.com','0910000002','Số 2 đường Lê Lợi, TP.HCM','1992-03-13','2024-03-10','ACTIVE'),
(6,'DG003','Độc Giả 03','reader3@example.com','0910000003','Số 3 đường Lê Lợi, TP.HCM','1993-04-14','2024-04-10','ACTIVE'),
(7,'DG004','Độc Giả 04','reader4@example.com','0910000004','Số 4 đường Lê Lợi, TP.HCM','1994-05-15','2024-05-10','ACTIVE'),
(8,'DG005','Độc Giả 05','reader5@example.com','0910000005','Số 5 đường Lê Lợi, TP.HCM','1995-06-16','2024-06-10','ACTIVE'),
(9,'DG006','Độc Giả 06','reader6@example.com','0910000006','Số 6 đường Lê Lợi, TP.HCM','1996-07-17','2024-07-10','ACTIVE'),
(10,'DG007','Độc Giả 07','reader7@example.com','0910000007','Số 7 đường Lê Lợi, TP.HCM','1997-08-18','2024-08-10','ACTIVE'),
(11,'DG008','Độc Giả 08','reader8@example.com','0910000008','Số 8 đường Lê Lợi, TP.HCM','1998-09-19','2024-09-10','ACTIVE'),
(12,'DG009','Độc Giả 09','reader9@example.com','0910000009','Số 9 đường Lê Lợi, TP.HCM','1999-01-11','2024-01-10','ACTIVE'),
(13,'DG010','Độc Giả 10','reader10@example.com','0910000010','Số 10 đường Lê Lợi, TP.HCM','1990-02-12','2024-02-10','ACTIVE');

