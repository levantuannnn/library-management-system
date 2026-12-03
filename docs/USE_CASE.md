# Use Case — Hệ thống Quản lý Thư viện

## 1. Actors

| Actor | Mô tả |
|-------|-------|
| ADMIN | Quản trị toàn hệ thống: tài khoản, nhân viên, cấu hình, báo cáo, nhật ký |
| LIBRARIAN | Thủ thư: vận hành sách, độc giả, mượn/trả, phạt |
| READER | Độc giả: tra cứu, yêu cầu mượn, theo dõi mượn/trả/phạt của mình |
| Khách (Guest) | Chưa đăng nhập: chỉ xem trang đăng nhập/đăng ký (nếu được phép) |

## 2. Use Case Diagram (Mermaid)

```mermaid
flowchart TB
    subgraph Hệ thống Quản lý Thư viện
        UC01([Đăng nhập / Đăng xuất])
        UC02([Đổi mật khẩu])
        UC03([Quản lý sách])
        UC04([Quản lý thể loại / tác giả / NXB / kệ])
        UC05([Quản lý bản sao & kho sách])
        UC06([Quản lý độc giả])
        UC07([Quản lý nhân viên & tài khoản])
        UC08([Tìm kiếm & xem chi tiết sách])
        UC09([Gửi yêu cầu mượn])
        UC10([Duyệt / từ chối yêu cầu mượn])
        UC11([Tạo phiếu mượn tại quầy])
        UC12([Gia hạn sách])
        UC13([Trả sách])
        UC14([Quản lý tiền phạt & thanh toán])
        UC15([Xem thông báo])
        UC16([Xem dashboard & báo cáo])
        UC17([Quản lý cấu hình hệ thống])
        UC18([Xem nhật ký hoạt động])
        UC19([Đăng ký tài khoản độc giả])
    end
    ADMIN --> UC01 & UC02 & UC03 & UC04 & UC05 & UC06 & UC07 & UC08 & UC10 & UC11 & UC12 & UC13 & UC14 & UC15 & UC16 & UC17 & UC18
    LIBRARIAN --> UC01 & UC02 & UC03 & UC04 & UC05 & UC06 & UC08 & UC10 & UC11 & UC12 & UC13 & UC14 & UC15 & UC16
    READER --> UC01 & UC02 & UC08 & UC09 & UC12 & UC14 & UC15 & UC16 & UC19
    Guest --> UC01 & UC19
```

## 3. Luồng nghiệp vụ chính

### UC-09/UC-10/UC-11 — Mượn sách
1. Reader tìm sách còn `AVAILABLE` → gửi yêu cầu mượn (chọn 1..N bản sao).
2. Hệ thống kiểm tra: độc giả không bị khóa, chưa vượt `max_borrow_books`,
   không có phạt UNPAID quá hạn, mỗi bản sao còn AVAILABLE (khóa `SELECT ... FOR UPDATE`).
3. Librarian duyệt → phiếu chuyển `APPROVED` → xác nhận mượn → bản sao thành `BORROWED`,
   `available_copies` giảm, `due_date = borrow_date + borrow_days`.
4. Từ chối → phiếu `REJECTED`, bản sao giữ nguyên, gửi thông báo cho Reader.

### UC-13 — Trả sách
1. Librarian chọn phiếu → trả từng cuốn hoặc toàn bộ.
2. Hệ thống tính `late_days = max(0, return_date - due_date)`, phí = `late_days × fine_per_day`.
3. Nếu mất/hư: tạo phạt loại LOST/DAMAGED theo cấu hình, bản sao → LOST/DAMAGED.
4. Bản sao trả tốt → AVAILABLE, `available_copies` tăng. Tạo `return_records` + `fines` (nếu có)
   trong cùng transaction.

### UC-12 — Gia hạn
- Chỉ khi phiếu đang BORROWED, chưa quá hạn, `renewed_count < max_renewals`,
  độc giả không có phạt UNPAID. Hạn mới = hạn cũ + `borrow_days`.

### UC-14 — Tiền phạt
- Phạt UNPAID → thanh toán một phần → PARTIAL → đủ → PAID. Mỗi lần thanh toán ghi `fine_payments`.
- Không tạo trùng phạt cho cùng một `borrow_detail` + loại phí (unique constraint logic ở Service).

## 4. Ngoại lệ

| Tình huống | Hành vi hệ thống |
|------------|------------------|
| Hết sách / bản sao đã bị mượn | Từ chối yêu cầu, báo rõ bản sao không khả dụng |
| Độc giả bị khóa | Chặn tạo yêu cầu/phiếu mượn, báo lý do |
| Vượt giới hạn mượn | Chặn, hiển thị giới hạn hiện tại |
| Trả bản sao chưa mượn | Từ chối, không đổi trạng thái |
| Transaction thất bại | Rollback toàn bộ, kho/trạng thái không đổi, báo lỗi |
| Phiên hết hạn | Chuyển về trang đăng nhập |
| Truy cập trái role | 403 + ghi audit log |
