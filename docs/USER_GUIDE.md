# Hướng dẫn sử dụng — Dành cho Độc giả (Reader) và Thủ thư (Librarian)

> Tài liệu này mô tả luồng sử dụng theo thiết kế của hệ thống
> (CONTRACT + `docs/USE_CASE.md` + `docs/BUSINESS_RULES.md`). Tên nút và
> đường dẫn theo quy ước Frontend (CONTRACT mục 9). Nếu giao diện thực tế
> khác đôi chút, luồng nghiệp vụ vẫn như mô tả dưới đây.

## 1. Đăng nhập / Đăng xuất

1. Mở trang đăng nhập (`/login`).
2. Nhập **tên đăng nhập** và **mật khẩu**, bấm **Đăng nhập**.
   - Sai mật khẩu nhiều lần liên tiếp có thể bị khóa tài khoản — liên hệ
     thủ thư/quản trị để mở khóa (xem `ADMIN_GUIDE.md`).
3. Lần đầu đăng nhập bằng tài khoản demo, hệ thống yêu cầu **đổi mật khẩu**
   — đặt mật khẩu mới tối thiểu 8 ký tự (nên gồm chữ hoa, chữ thường, số,
   ký tự đặc biệt).
4. **Đăng xuất** (`/logout`) khi dùng máy chung; phiên đăng nhập tự hết hạn
   sau 30 phút không thao tác (mặc định, Admin có thể chỉnh).

### Tự đăng ký tài khoản độc giả

- Nếu thư viện bật đăng ký online (`allow_reader_registration=true`),
  bấm **Đăng ký** (`/register`), điền họ tên, email, số điện thoại, tên
  đăng nhập và mật khẩu, rồi chờ xác nhận. Tài khoản mới đăng ký chỉ mượn
  được khi ở trạng thái ACTIVE.

### Quên mật khẩu / Đổi mật khẩu

- **Đổi mật khẩu:** vào `/change-password`, nhập mật khẩu cũ + mật khẩu mới.
  Hệ thống yêu cầu nhập đúng mật khẩu cũ.
- **Quên mật khẩu:** liên hệ thủ thư/quản trị để được cấp lại (hệ thống
  không tự gửi email đặt lại mật khẩu).

## 2. Tìm sách (dành cho mọi vai trò)

1. Vào mục **Tìm sách / Danh mục** (`/catalog`).
2. Nhập từ khóa (tên sách, tác giả, ISBN) vào ô tìm kiếm; có thể lọc theo
   **thể loại, tác giả, nhà xuất bản** và sắp xếp theo tên/năm xuất bản.
3. Bấm vào một cuốn sách để xem chi tiết: mô tả, tác giả, nhà xuất bản,
   năm xuất bản, **số bản còn trống** (`available_copies`) và vị trí kệ.
4. Sách có `available_copies = 0` thì không mượn được — có thể xem sách
   khác cùng thể loại.

## 3. Mượn sách

### 3.1. Độc giả gửi yêu cầu online

1. Ở trang chi tiết sách còn trống, chọn **Mượn sách** (hoặc thêm nhiều
   cuốn vào yêu cầu mượn).
2. Ghi chú nếu cần, rồi **Gửi yêu cầu**. Trạng thái ban đầu: `PENDING`
   (chờ duyệt).
3. Theo dõi trạng thái yêu cầu ở mục **Phiếu mượn của tôi**:
   - `PENDING` — đang chờ thủ thư duyệt.
   - `APPROVED` — đã duyệt, chờ tới quầy nhận sách.
   - `REJECTED` — bị từ chối (xem lý do trong chi tiết phiếu).
   - `BORROWED` — đã nhận sách, đang trong thời gian mượn.
   - `CANCELLED` — bạn đã hủy yêu cầu (chỉ hủy được khi còn `PENDING`).
4. **Quy tắc mượn cần nhớ:**
   - Tối đa **5 cuốn** đang mượn cùng lúc (mặc định, xem `system_settings`).
   - Thời gian mượn chuẩn **14 ngày** kể từ ngày nhận sách.
   - Có **phí chưa trả** (quá hạn/mất/hư) thì không mượn thêm được cho đến
     khi thanh toán hết.
   - Tài khoản bị khóa (LOCKED) thì không mượn được.

### 3.2. Thủ thư cho mượn tại quầy

1. Vào mục **Mượn / Trả** (`/borrow`), chọn **Cho mượn trực tiếp**.
2. Tìm độc giả theo mã độc giả (`DG...`) hoặc tên; kiểm tra độc giả đang
   ACTIVE và không có phí chưa trả.
3. Quét/chọn từng **bản sao** (mã `BC...` / barcode) — mỗi bản sao chỉ
   mượn được cho 1 người tại 1 thời điểm, hệ thống chặn mượn trùng.
4. Xác nhận: hệ thống tạo phiếu ở trạng thái `BORROWED`, in/ghi **hạn trả**
   (ngày mượn + 14 ngày) cho độc giả.

### 3.3. Duyệt / Từ chối yêu cầu online (Thủ thư)

1. Vào **Danh sách yêu cầu mượn**, lọc trạng thái `PENDING`.
2. Mở phiếu, kiểm tra độc giả + các bản sao còn trống.
3. **Duyệt** (`approve`) → phiếu thành `APPROVED`; **Từ chối** (`reject`)
   → nhập lý do → phiếu thành `REJECTED`. Độc giả nhận được thông báo
   trong mục **Thông báo** của họ.

### 3.4. Gia hạn

- Mỗi cuốn chỉ được gia hạn **tối đa 1 lần** (mặc định).
- Chỉ gia hạn được khi phiếu đang `BORROWED`, **chưa quá hạn** và độc giả
  không có phí chưa trả.
- Thủ thư bấm **Gia hạn** trên chi tiết phiếu mượn đang mượn; hạn trả mới
  = hạn cũ + 14 ngày.

## 4. Trả sách

### 4.1. Thủ thư nhận trả

1. Vào mục **Trả sách** (`/return`), tìm phiếu đang `BORROWED` theo mã
   phiếu (`BR...`) hoặc mã độc giả.
2. Chọn các cuốn độc giả trả; với mỗi cuốn ghi **tình trạng khi trả**:
   - `GOOD` — sách tốt: không phát sinh phí (trừ khi quá hạn).
   - `DAMAGED` — sách hư: phát sinh phí hư hỏng (mặc định 100.000 VNĐ).
   - `LOST` — báo mất: phát sinh phí mất sách (mặc định 200.000 VNĐ),
     bản sao chuyển trạng thái `LOST`.
3. Bấm **Xác nhận trả**. Hệ thống tự tính phí quá hạn (nếu có) và cập nhật
   số bản còn trống.

### 4.2. Phí quá hạn — cách tính

- **Số ngày trễ** = ngày trả thực tế − hạn trả (trả đúng hạn hoặc sớm thì
  tính 0 ngày).
- **Phí** = số ngày trễ × **5.000 VNĐ/ngày/cuốn** (mặc định).
- Ví dụ: hạn trả 15/11, trả ngày 20/11 → trễ 5 ngày → phí 25.000 VNĐ/cuốn.
- Mỗi cuốn chỉ có tối đa 1 khoản phí quá hạn, 1 khoản phí mất, 1 khoản phí
  hư — không tính trùng.

## 5. Xem và nộp phạt

1. Độc giả vào mục **Phí phạt của tôi** (`/fines`); thủ thư vào mục
   **Quản lý phí phạt** để xem tất cả.
2. Mỗi khoản phí có trạng thái: `UNPAID` (chưa trả), `PARTIAL` (trả một
   phần), `PAID` (đã trả đủ).
3. Nộp phạt tại quầy: thủ thư mở khoản phí, nhập số tiền + hình thức
   (tiền mặt/chuyển khoản), bấm **Xác nhận thanh toán**. Trả đủ thì trạng
   thái thành `PAID`; trả một phần thì thành `PARTIAL` và còn dư nợ.
4. **Lưu ý:** còn phí `UNPAID`/`PARTIAL` thì không mượn thêm được.

## 6. Thông báo

- Mục **Thông báo** (`/notifications`) hiển thị các sự kiện: phiếu được
  duyệt/từ chối, sách sắp đến hạn, phí quá hạn phát sinh.
- Bấm vào thông báo để đánh dấu đã đọc; số thông báo chưa đọc hiển thị
  trên thanh điều hướng.

## 7. Trang cá nhân

- Vào **Hồ sơ của tôi** (`/profile`) để xem thông tin cá nhân, lịch sử
  mượn/trả và tổng phí chưa trả.
- Đổi mật khẩu tại `/change-password` (mục 1).
- Nếu thông tin cá nhân sai (tên, điện thoại, email), báo thủ thư cập nhật
  — độc giả không tự sửa mã độc giả hay trạng thái tài khoản.
