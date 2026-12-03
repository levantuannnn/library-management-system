# Business Rules — Hệ thống Quản lý Thư viện

Tất cả giá trị cấu hình nằm trong bảng `system_settings` (Admin chỉnh được),
không hardcode trong code. Giá trị mặc định:

| Key | Mặc định | Ý nghĩa |
|-----|----------|---------|
| `max_borrow_books` | 5 | Số bản sao tối đa 1 độc giả được mượn cùng lúc |
| `borrow_days` | 14 | Số ngày mượn chuẩn (hạn trả = ngày mượn + số này) |
| `max_renewals` | 1 | Số lần gia hạn tối đa cho mỗi cuốn |
| `fine_per_day` | 5000 | Phí quá hạn (VNĐ/ngày/cuốn) |
| `fine_lost_book` | 200000 | Phí mất sách (VNĐ/cuốn) |
| `fine_damaged_book` | 100000 | Phí hư hỏng (VNĐ/cuốn) |
| `allow_reader_registration` | true | Cho phép khách tự đăng ký tài khoản độc giả |
| `session_timeout_minutes` | 30 | Thời gian timeout của phiên đăng nhập |

## Quy tắc nghiệp vụ

1. **BR-MƯỢN-01 — Độc giả hợp lệ:** Chỉ độc giả có trạng thái ACTIVE mới được mượn.
   Độc giả LOCKED bị chặn ở cả yêu cầu online và phiếu tại quầy.
2. **BR-MƯỢN-02 — Giới hạn mượn:** `số cuốn đang mượn + số cuốn yêu cầu mới ≤ max_borrow_books`.
3. **BR-MƯỢN-03 — Bản sao duy nhất:** Một bản sao (`book_copies.id`) tại một thời điểm chỉ
   thuộc về tối đa 1 phiếu đang BORROWED. Ép bằng transaction + `SELECT ... FOR UPDATE`.
4. **BR-MƯỢN-04 — Phạt chưa trả:** Độc giả có phạt UNPAID/PARTIAL thì không được mượn thêm
   cho đến khi thanh toán hết (cấu hình được bằng rule này; mặc định áp dụng).
5. **BR-TRẢ-01 — Tính phí quá hạn:** `late_days = max(0, ngày trả thực tế − due_date)`;
   phí = `late_days × fine_per_day` cho từng cuốn.
6. **BR-TRẢ-02 — Không tính trùng:** Mỗi `borrow_detail` chỉ có tối đa 1 phạt OVERDUE,
   1 phạt LOST, 1 phạt DAMAGED. Service kiểm tra trước khi tạo.
7. **BR-TRẢ-03 — Mất/hư:** Trả với tình trạng LOST/DAMAGED tạo phạt tương ứng,
   bản sao chuyển trạng thái LOST/DAMAGED và không tăng `available_copies`.
8. **BR-GIAHẠN-01:** Chỉ gia hạn khi phiếu BORROWED, chưa quá hạn,
   `renewed_count < max_renewals`, độc giả không có phạt chưa trả.
9. **BR-XÓA-01 — Soft delete:** Xóa sách/độc giả/tác giả là xóa mềm (`deleted_at`),
   không xóa lịch sử mượn/trả/phạt liên quan.
10. **BR-KHO-01 — Nhất quán kho:** `books.available_copies` chỉ thay đổi cùng transaction
    với thay đổi trạng thái `book_copies`; lệch kho là lỗi nghiêm trọng.
11. **BR-THÔNG-BÁO-01:** Mọi thay đổi trạng thái phiếu (duyệt/từ chối/quá hạn/phạt)
    đều tạo notification cho độc giả.
12. **BR-BẢO-MẬT-01:** Mật khẩu chỉ lưu dạng BCrypt; mật khẩu yếu (< 8 ký tự) bị từ chối;
    đổi mật khẩu yêu cầu mật khẩu cũ đúng.
13. **BR-PHÂN-QUYỀN-01:** Mọi kiểm tra quyền thực hiện ở server (Filter + Service),
    không chỉ ẩn button ở giao diện.
