-- V4: borrow_details.status them gia tri PENDING cho chi tiet cua phieu cho duyet.
USE library_db;
ALTER TABLE borrow_details MODIFY status ENUM('PENDING','BORROWED','RETURNED','LOST','DAMAGED','OVERDUE') NOT NULL DEFAULT 'BORROWED';
