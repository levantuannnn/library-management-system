-- ============================================================
-- Library Management System — seed-tidb.sql (TiDB Cloud)
-- Ban tuong thich TiDB cua database/seed.sql (MySQL goc VAN GIU NGUYEN).
-- Noi dung du lieu GIONG HET ban goc (30 sach, 60 ban sao, 13 user...).
--
-- Thay doi DUY NHAT so voi ban goc: TRUNCATE TABLE -> DELETE FROM.
-- Ly do: TiDB han che TRUNCATE tren bang co khoa ngoai (FK) ngay ca khi
-- SET FOREIGN_KEY_CHECKS=0; DELETE theo thu tu con-truoc-cha thi chay
-- duoc tren ca TiDB lan MySQL. Thu tu DELETE da sap theo con -> cha.
-- Mat khau demo dang BCrypt, KHONG plain text (giong ban goc).
-- ============================================================
-- (File goc: database/seed.sql — du lieu mau)
-- Mật khẩu demo (đổi ngay sau khi đăng nhập lần đầu):
--   admin / Admin@123 | librarian1, librarian2 / Lib@123
--   reader1..reader10 / Reader@123
-- Mật khẩu lưu dạng BCrypt, KHÔNG plain text.
-- ============================================================
USE library_db;
SET NAMES utf8mb4;
-- Xoa du lieu cu (DELETE thay TRUNCATE de tuong thich TiDB, xem header).
SET FOREIGN_KEY_CHECKS=0;
DELETE FROM audit_logs;
DELETE FROM notifications;
DELETE FROM fine_payments;
DELETE FROM fines;
DELETE FROM return_records;
DELETE FROM borrow_details;
DELETE FROM borrow_requests;
DELETE FROM book_copies;
DELETE FROM book_authors;
DELETE FROM books;
DELETE FROM shelves;
DELETE FROM publishers;
DELETE FROM authors;
DELETE FROM categories;
DELETE FROM employees;
DELETE FROM readers;
DELETE FROM users;
DELETE FROM roles;
DELETE FROM system_settings;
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

INSERT INTO categories (id, name, description) VALUES
(1,'Văn học Việt Nam','Thể loại Văn học Việt Nam'),
(2,'Văn học nước ngoài','Thể loại Văn học nước ngoài'),
(3,'Khoa học','Thể loại Khoa học'),
(4,'Công nghệ thông tin','Thể loại Công nghệ thông tin'),
(5,'Lịch sử','Thể loại Lịch sử'),
(6,'Kinh tế','Thể loại Kinh tế'),
(7,'Thiếu nhi','Thể loại Thiếu nhi'),
(8,'Kỹ năng sống','Thể loại Kỹ năng sống'),
(9,'Tiểu thuyết','Thể loại Tiểu thuyết'),
(10,'Truyện tranh','Thể loại Truyện tranh');

INSERT INTO authors (id, name, bio, birth_year) VALUES
(1,'Nguyễn Nhật Ánh','Tác giả nổi tiếng.',1955),
(2,'Nam Cao','Tác giả nổi tiếng.',1956),
(3,'Tô Hoài','Tác giả nổi tiếng.',1957),
(4,'Nguyễn Du','Tác giả nổi tiếng.',1958),
(5,'Hồ Chí Minh','Tác giả nổi tiếng.',1959),
(6,'J.K. Rowling','Tác giả nổi tiếng.',1960),
(7,'Haruki Murakami','Tác giả nổi tiếng.',1961),
(8,'Nguyễn Ngọc Tư','Tác giả nổi tiếng.',1962),
(9,'Paulo Coelho','Tác giả nổi tiếng.',1963),
(10,'George Orwell','Tác giả nổi tiếng.',1964),
(11,'Jane Austen','Tác giả nổi tiếng.',1965),
(12,'Mark Twain','Tác giả nổi tiếng.',1966),
(13,'Antoine de Saint-Exupéry','Tác giả nổi tiếng.',1967),
(14,'Gabriel García Márquez','Tác giả nổi tiếng.',1968),
(15,'Ernest Hemingway','Tác giả nổi tiếng.',1969);

INSERT INTO publishers (id, name, address, phone, email) VALUES
(1,'NXB Trẻ','TP. Hồ Chí Minh','0280000001','contact1@nxb.local'),
(2,'NXB Kim Đồng','TP. Hồ Chí Minh','0280000002','contact2@nxb.local'),
(3,'NXB Giáo Dục','TP. Hồ Chí Minh','0280000003','contact3@nxb.local'),
(4,'NXB Văn Học','TP. Hồ Chí Minh','0280000004','contact4@nxb.local'),
(5,'NXB Tổng Hợp TP.HCM','TP. Hồ Chí Minh','0280000005','contact5@nxb.local'),
(6,'NXB Hội Nhà Văn','TP. Hồ Chí Minh','0280000006','contact6@nxb.local'),
(7,'NXB Lao Động','TP. Hồ Chí Minh','0280000007','contact7@nxb.local'),
(8,'NXB Thế Giới','TP. Hồ Chí Minh','0280000008','contact8@nxb.local');

INSERT INTO shelves (id, code, name, location, capacity) VALUES
(1,'A01','Kệ A01','Tầng 1 - Khu A',200),(2,'A02','Kệ A02','Tầng 1 - Khu A',200),
(3,'B01','Kệ B01','Tầng 1 - Khu B',200),(4,'B02','Kệ B02','Tầng 2 - Khu B',200),
(5,'C01','Kệ C01','Tầng 2 - Khu C',150),(6,'C02','Kệ C02','Tầng 2 - Khu C',150);

INSERT INTO books (id, isbn, title, category_id, publisher_id, published_year, language, pages, description, cover_image, total_copies, available_copies, status) VALUES
(1,'9786041000018','Cho Tôi Xin Một Vé Đi Tuổi Thơ',1,1,2008,'vi',200,'Câu chuyện tuổi thơ đầy ắp kỷ niệm.',NULL,2,1,'ACTIVE'),
(2,'9786041000025','Mắt Biếc',1,1,2019,'vi',200,'Mối tình đầu trong trẻo và day dứt.',NULL,2,1,'ACTIVE'),
(3,'9786041000032','Chí Phèo',1,4,1941,'vi',200,'Tác phẩm hiện thực phê phán kinh điển.',NULL,2,2,'ACTIVE'),
(4,'9786041000049','Dế Mèn Phiêu Lưu Ký',7,2,1941,'vi',200,'Hành trình của chú dế mèn dũng cảm.',NULL,2,1,'ACTIVE'),
(5,'9786041000056','Truyện Kiều',1,4,1820,'vi',200,'Kiệt tác văn học Việt Nam.',NULL,2,1,'ACTIVE'),
(6,'9786041000063','Harry Potter và Hòn Đá Phù Thủy',9,2,1997,'vi',200,'Cậu bé phù thủy bắt đầu hành trình tại Hogwarts.',NULL,2,1,'ACTIVE'),
(7,'9786041000070','Rừng Na Uy',9,8,1987,'vi',200,'Tiểu thuyết nổi tiếng của Murakami.',NULL,2,2,'ACTIVE'),
(8,'9786041000087','Cánh Đồng Bất Tận',1,1,2005,'vi',200,'Truyện ngắn về miền Tây sông nước.',NULL,2,2,'ACTIVE'),
(9,'9786041000094','Nhà Giả Kim',9,8,1988,'vi',200,'Hành trình theo đuổi giấc mơ.',NULL,2,2,'ACTIVE'),
(10,'9786041000100','1984',9,8,1949,'vi',200,'Tiểu thuyết phản địa đàng kinh điển.',NULL,2,2,'ACTIVE'),
(11,'9786041000117','Kiêu Hãnh và Định Kiến',9,8,1813,'vi',200,'Tình yêu và định kiến xã hội Anh.',NULL,2,2,'ACTIVE'),
(12,'9786041000124','Những Cuộc Phiêu Lưu Của Tom Sawyer',7,2,1876,'vi',200,'Tuổi thơ nước Mỹ bên sông Mississippi.',NULL,2,2,'ACTIVE'),
(13,'9786041000131','Hoàng Tử Bé',7,2,1943,'vi',200,'Câu chuyện triết lý cho mọi lứa tuổi.',NULL,2,2,'ACTIVE'),
(14,'9786041000148','Trăm Năm Cô Đơn',9,8,1967,'vi',200,'Sử thi gia đình Buendía.',NULL,2,2,'ACTIVE'),
(15,'9786041000155','Ông Già và Biển Cả',9,8,1952,'vi',200,'Ý chí con người trước biển cả.',NULL,2,2,'ACTIVE'),
(16,'9786041000162','Lập Trình Java Cơ Bản',4,3,2022,'vi',200,'Giáo trình Java cho người mới bắt đầu.',NULL,2,2,'ACTIVE'),
(17,'9786041000179','Cấu Trúc Dữ Liệu và Giải Thuật',4,3,2021,'vi',200,'Nền tảng thuật toán cho lập trình viên.',NULL,2,2,'ACTIVE'),
(18,'9786041000186','Cơ Sở Dữ Liệu MySQL',4,3,2023,'vi',200,'Thiết kế và quản trị cơ sở dữ liệu MySQL.',NULL,2,2,'ACTIVE'),
(19,'9786041000193','Lịch Sử Việt Nam',5,3,2020,'vi',200,'Dòng chảy lịch sử dân tộc.',NULL,2,2,'ACTIVE'),
(20,'9786041000209','Kinh Tế Học Cơ Bản',6,6,2021,'vi',200,'Nhập môn kinh tế học.',NULL,2,2,'ACTIVE'),
(21,'9786041000216','Đắc Nhân Tâm',8,6,1936,'vi',200,'Nghệ thuật giao tiếp và thu phục lòng người.',NULL,2,2,'ACTIVE'),
(22,'9786041000223','Tư Duy Nhanh và Chậm',8,6,2011,'vi',200,'Hai hệ thống tư duy của con người.',NULL,2,2,'ACTIVE'),
(23,'9786041000230','Doraemon - Tập 1',10,2,1970,'vi',200,'Chú mèo máy đến từ tương lai.',NULL,2,2,'ACTIVE'),
(24,'9786041000247','Thám Tử Lừng Danh Conan - Tập 1',10,2,1994,'vi',200,'Thám tử nhí phá án.',NULL,2,2,'ACTIVE'),
(25,'9786041000254','Số Đỏ',1,4,1936,'vi',200,'Tiểu thuyết trào phúng của Vũ Trọng Phụng.',NULL,2,2,'ACTIVE'),
(26,'9786041000261','Tắt Đèn',1,4,1939,'vi',200,'Số phận người nông dân trước Cách mạng.',NULL,2,2,'ACTIVE'),
(27,'9786041000278','Tôi Thấy Hoa Vàng Trên Cỏ Xanh',1,1,2010,'vi',200,'Tuổi thơ miền quê yên bình.',NULL,2,2,'ACTIVE'),
(28,'9786041000285','Clean Code - Mã Sạch',4,7,2008,'vi',200,'Nghệ thuật viết mã dễ đọc, dễ bảo trì.',NULL,2,2,'ACTIVE'),
(29,'9786041000292','Design Patterns - Mẫu Thiết Kế',4,7,1994,'vi',200,'Các mẫu thiết kế phần mềm kinh điển.',NULL,2,2,'ACTIVE'),
(30,'9786041000308','Vũ Trụ Trong Vỏ Hạt Dẻ',3,8,2001,'vi',200,'Vũ trụ học cho mọi người.',NULL,2,2,'ACTIVE');

INSERT INTO book_authors (book_id, author_id) VALUES
(1,1),
(2,1),
(3,2),
(4,3),
(5,4),
(6,6),
(7,7),
(8,8),
(9,9),
(10,10),
(11,11),
(12,12),
(13,13),
(14,14),
(15,15),
(16,1),
(17,1),
(18,1),
(19,1),
(20,1),
(21,1),
(22,1),
(23,1),
(24,1),
(25,2),
(26,2),
(27,1),
(28,1),
(29,1),
(30,1);

INSERT INTO book_copies (id, copy_code, barcode, book_id, shelf_id, status, condition_note, acquired_date) VALUES
(1,'BC0001','97860411000001',1,2,'BORROWED',NULL,'2024-01-15'),
(2,'BC0002','97860411000002',1,2,'AVAILABLE',NULL,'2024-01-15'),
(3,'BC0003','97860411000003',2,3,'BORROWED',NULL,'2024-01-15'),
(4,'BC0004','97860411000004',2,3,'AVAILABLE',NULL,'2024-01-15'),
(5,'BC0005','97860411000005',3,4,'AVAILABLE',NULL,'2024-01-15'),
(6,'BC0006','97860411000006',3,4,'AVAILABLE',NULL,'2024-01-15'),
(7,'BC0007','97860411000007',4,5,'BORROWED',NULL,'2024-01-15'),
(8,'BC0008','97860411000008',4,5,'AVAILABLE',NULL,'2024-01-15'),
(9,'BC0009','97860411000009',5,6,'BORROWED',NULL,'2024-01-15'),
(10,'BC0010','97860411000010',5,6,'AVAILABLE',NULL,'2024-01-15'),
(11,'BC0011','97860411000011',6,1,'AVAILABLE',NULL,'2024-01-15'),
(12,'BC0012','97860411000012',6,1,'DAMAGED',NULL,'2024-01-15'),
(13,'BC0013','97860411000013',7,2,'AVAILABLE',NULL,'2024-01-15'),
(14,'BC0014','97860411000014',7,2,'AVAILABLE',NULL,'2024-01-15'),
(15,'BC0015','97860411000015',8,3,'AVAILABLE',NULL,'2024-01-15'),
(16,'BC0016','97860411000016',8,3,'AVAILABLE',NULL,'2024-01-15'),
(17,'BC0017','97860411000017',9,4,'AVAILABLE',NULL,'2024-01-15'),
(18,'BC0018','97860411000018',9,4,'AVAILABLE',NULL,'2024-01-15'),
(19,'BC0019','97860411000019',10,5,'AVAILABLE',NULL,'2024-01-15'),
(20,'BC0020','97860411000020',10,5,'AVAILABLE',NULL,'2024-01-15'),
(21,'BC0021','97860411000021',11,6,'AVAILABLE',NULL,'2024-01-15'),
(22,'BC0022','97860411000022',11,6,'AVAILABLE',NULL,'2024-01-15'),
(23,'BC0023','97860411000023',12,1,'AVAILABLE',NULL,'2024-01-15'),
(24,'BC0024','97860411000024',12,1,'AVAILABLE',NULL,'2024-01-15'),
(25,'BC0025','97860411000025',13,2,'AVAILABLE',NULL,'2024-01-15'),
(26,'BC0026','97860411000026',13,2,'AVAILABLE',NULL,'2024-01-15'),
(27,'BC0027','97860411000027',14,3,'AVAILABLE',NULL,'2024-01-15'),
(28,'BC0028','97860411000028',14,3,'AVAILABLE',NULL,'2024-01-15'),
(29,'BC0029','97860411000029',15,4,'AVAILABLE',NULL,'2024-01-15'),
(30,'BC0030','97860411000030',15,4,'AVAILABLE',NULL,'2024-01-15'),
(31,'BC0031','97860411000031',16,5,'AVAILABLE',NULL,'2024-01-15'),
(32,'BC0032','97860411000032',16,5,'AVAILABLE',NULL,'2024-01-15'),
(33,'BC0033','97860411000033',17,6,'AVAILABLE',NULL,'2024-01-15'),
(34,'BC0034','97860411000034',17,6,'AVAILABLE',NULL,'2024-01-15'),
(35,'BC0035','97860411000035',18,1,'AVAILABLE',NULL,'2024-01-15'),
(36,'BC0036','97860411000036',18,1,'AVAILABLE',NULL,'2024-01-15'),
(37,'BC0037','97860411000037',19,2,'AVAILABLE',NULL,'2024-01-15'),
(38,'BC0038','97860411000038',19,2,'AVAILABLE',NULL,'2024-01-15'),
(39,'BC0039','97860411000039',20,3,'AVAILABLE',NULL,'2024-01-15'),
(40,'BC0040','97860411000040',20,3,'AVAILABLE',NULL,'2024-01-15'),
(41,'BC0041','97860411000041',21,4,'AVAILABLE',NULL,'2024-01-15'),
(42,'BC0042','97860411000042',21,4,'AVAILABLE',NULL,'2024-01-15'),
(43,'BC0043','97860411000043',22,5,'AVAILABLE',NULL,'2024-01-15'),
(44,'BC0044','97860411000044',22,5,'AVAILABLE',NULL,'2024-01-15'),
(45,'BC0045','97860411000045',23,6,'AVAILABLE',NULL,'2024-01-15'),
(46,'BC0046','97860411000046',23,6,'AVAILABLE',NULL,'2024-01-15'),
(47,'BC0047','97860411000047',24,1,'AVAILABLE',NULL,'2024-01-15'),
(48,'BC0048','97860411000048',24,1,'AVAILABLE',NULL,'2024-01-15'),
(49,'BC0049','97860411000049',25,2,'AVAILABLE',NULL,'2024-01-15'),
(50,'BC0050','97860411000050',25,2,'AVAILABLE',NULL,'2024-01-15'),
(51,'BC0051','97860411000051',26,3,'AVAILABLE',NULL,'2024-01-15'),
(52,'BC0052','97860411000052',26,3,'AVAILABLE',NULL,'2024-01-15'),
(53,'BC0053','97860411000053',27,4,'AVAILABLE',NULL,'2024-01-15'),
(54,'BC0054','97860411000054',27,4,'AVAILABLE',NULL,'2024-01-15'),
(55,'BC0055','97860411000055',28,5,'AVAILABLE',NULL,'2024-01-15'),
(56,'BC0056','97860411000056',28,5,'AVAILABLE',NULL,'2024-01-15'),
(57,'BC0057','97860411000057',29,6,'AVAILABLE',NULL,'2024-01-15'),
(58,'BC0058','97860411000058',29,6,'AVAILABLE',NULL,'2024-01-15'),
(59,'BC0059','97860411000059',30,1,'AVAILABLE',NULL,'2024-01-15'),
(60,'BC0060','97860411000060',30,1,'AVAILABLE',NULL,'2024-01-15');

INSERT INTO borrow_requests (id, request_code, reader_id, librarian_id, status, request_date, approve_date, borrow_date, due_date, return_date, notes) VALUES
(1,'BR0001',1,2,'BORROWED','2026-11-20 09:00:00','2026-11-20 09:30:00','2026-11-20','2026-12-04',NULL,'Mượn tại quầy'),
(2,'BR0002',2,2,'RETURNED','2026-11-10 10:00:00','2026-11-10 10:15:00','2026-11-10','2026-11-24','2026-11-22','Đã trả đủ'),
(3,'BR0003',3,NULL,'PENDING','2026-12-01 08:00:00',NULL,NULL,NULL,NULL,'Yêu cầu online'),
(4,'BR0004',4,3,'OVERDUE','2026-11-05 09:00:00','2026-11-05 09:20:00','2026-11-05','2026-11-19',NULL,'Quá hạn'),
(5,'BR0005',5,2,'RETURNED','2026-11-01 09:00:00','2026-11-01 09:10:00','2026-11-01','2026-11-15','2026-11-20','Trả trễ 5 ngày');

INSERT INTO borrow_details (id, borrow_request_id, book_copy_id, status, due_date, return_date, renewed_count) VALUES
(1,1,1,'BORROWED','2026-12-04',NULL,0),
(2,1,3,'BORROWED','2026-12-04',NULL,0),
(3,2,5,'RETURNED','2026-11-24','2026-11-22',0),
(5,4,7,'OVERDUE','2026-11-19',NULL,0),
(6,4,9,'OVERDUE','2026-11-19',NULL,0),
(7,5,11,'RETURNED','2026-11-15','2026-11-20',0);

INSERT INTO return_records (borrow_detail_id, returned_by, return_date, condition_on_return, late_days, fine_amount, notes) VALUES
(3,2,'2026-11-22 10:00:00','GOOD',0,0,'Trả đúng hạn'),
(7,2,'2026-11-20 10:00:00','GOOD',5,25000,'Trả trễ 5 ngày');

INSERT INTO fines (id, reader_id, borrow_request_id, borrow_detail_id, type, amount, paid_amount, status) VALUES
(1,5,5,7,'OVERDUE',25000,25000,'PAID'),
(2,4,4,5,'OVERDUE',65000,0,'UNPAID'),
(3,4,4,6,'OVERDUE',65000,0,'UNPAID');

INSERT INTO fine_payments (fine_id, amount, payment_method, paid_by, payment_date, note) VALUES
(1,25000,'CASH',2,'2026-11-20 10:05:00','Thanh toán đủ phí quá hạn');

INSERT INTO notifications (user_id, title, message, type, is_read, related_id) VALUES
(4,'Yêu cầu mượn đã được duyệt','Phiếu BR0001 của bạn đã được duyệt. Hạn trả: 04/12/2026.','BORROW_APPROVED',0,1),
(7,'Sách sắp đến hạn','Phiếu BR0004 sắp đến hạn trả. Vui lòng trả sách đúng hạn.','DUE_SOON',0,4),
(7,'Phí quá hạn','Bạn có 2 khoản phí quá hạn chưa thanh toán, tổng 130.000 VNĐ.','FINE',0,2),
(6,'Yêu cầu mượn đang chờ duyệt','Phiếu BR0003 của bạn đang chờ thủ thư duyệt.','BORROW_PENDING',0,3);
