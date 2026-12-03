# Thiết kế Database — Library Management System

- Engine: MySQL 8, InnoDB, charset `utf8mb4`, collation `utf8mb4_unicode_ci`.
- Quy ước: mọi bảng có `id` (PK, auto-increment), `created_at`, `updated_at`
  (`TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`);
  bảng nghiệp vụ có `deleted_at` (soft delete). Tiền tệ: `DECIMAL(12,2)` VNĐ.

## ERD (Mermaid)

```mermaid
erDiagram
    roles ||--o{ users : "has"
    users ||--o| readers : "is"
    users ||--o| employees : "is"
    users ||--o{ notifications : "receives"
    users ||--o{ audit_logs : "performs"
    categories ||--o{ books : "groups"
    publishers ||--o{ books : "publishes"
    authors }o--o{ books : "writes"
    books ||--o{ book_copies : "has copies"
    shelves ||--o{ book_copies : "stores"
    readers ||--o{ borrow_requests : "makes"
    users ||--o{ borrow_requests : "processes"
    borrow_requests ||--o{ borrow_details : "contains"
    book_copies ||--o{ borrow_details : "borrowed as"
    borrow_details ||--o{ return_records : "returned in"
    readers ||--o{ fines : "owes"
    borrow_requests ||--o{ fines : "causes"
    borrow_details ||--o{ fines : "causes"
    fines ||--o{ fine_payments : "paid by"
    users ||--o{ fine_payments : "collects"
```

## Quan hệ chính

| Quan hệ | Loại | Ghi chú |
|---------|------|---------|
| roles 1–N users | FK `users.role_id` | Role cố định: ADMIN, LIBRARIAN, READER |
| users 1–1 readers / employees | FK `readers.user_id`, `employees.user_id` (UNIQUE) | 1 tài khoản = 1 hồ sơ nghiệp vụ |
| books N–N authors | Bảng nối `book_authors` (PK kép) | 1 sách nhiều tác giả |
| books 1–N book_copies | FK `book_copies.book_id` | Phân biệt đầu sách vs bản vật lý |
| shelves 1–N book_copies | FK `book_copies.shelf_id` | Vị trí lưu trữ |
| borrow_requests 1–N borrow_details | FK `borrow_details.borrow_request_id` | 1 phiếu nhiều cuốn |
| book_copies 1–N borrow_details | FK `borrow_details.book_copy_id` | Lịch sử mượn của từng bản sao |
| borrow_details 1–N return_records | FK `return_records.borrow_detail_id` | 1 cuốn có thể có nhiều lần trả? Không — tối đa 1 lần trả thành công, các bản ghi khác là ghi nhận mất/hư |
| fines 1–N fine_payments | FK `fine_payments.fine_id` | Hỗ trợ thanh toán một phần |
| system_settings | key–value, `setting_key` UNIQUE | Cấu hình nghiệp vụ |

## Index quan trọng

- `books(isbn)` UNIQUE, `books(title)`, `books(category_id)`, `books(deleted_at)`.
- `book_copies(copy_code)` UNIQUE, `book_copies(barcode)` UNIQUE, `book_copies(book_id, status)`.
- `borrow_requests(reader_id, status)`, `borrow_details(book_copy_id, status)`,
  `fines(reader_id, status)`, `notifications(user_id, is_read)`, `users(username)` UNIQUE.

## Toàn vẹn & đồng thời

- Mượn bản sao: transaction `READ COMMITTED` + `SELECT ... FOR UPDATE` trên
  `book_copies` rồi mới UPDATE trạng thái → BORROWED và giảm `books.available_copies`.
- Trả/phạt: cùng 1 transaction cập nhật `borrow_details`, `book_copies`,
  `books.available_copies`, `return_records`, `fines`.
- Không xóa cứng dữ liệu có lịch sử; dùng `deleted_at`.

## Migrations

`database/migrations/`: `V1__initial_schema.sql` (= schema.sql),
`V2__seed_core.sql` (= phần seed tài khoản/cấu hình), `V3__seed_catalog.sql`
(= sách/bản sao mẫu). Chạy lần lượt theo tên file.
