# Demo thứ 6 (04/12/2026) trước thầy cô — Cloudflare Tunnel + chạy local

## Kết luận nhanh
Được. Demo bằng Cloudflare Quick Tunnel + Docker local là đủ cho buổi demo trước thầy cô.
Không cần GitHub, Render, TiDB, thẻ, hay mật khẩu gì thêm.

## Hạn chế phải biết trước
- Link Tunnel đổi mỗi lần chạy lại, và mất khi tắt máy / tắt lệnh `cloudflared`.
- Chỉ dùng để demo, không phải link cố định để nộp lâu dài.
- Máy demo phải bật và có mạng ổn định trong suốt buổi demo.
- Lần đầu mở link có thể chờ 5-10 giây.

## ⚠️ Bắt buộc nếu bạn đã chạy bản ZIP cũ — sửa lỗi font tiếng Việt trước

Bản ZIP mới nhất đã sửa lỗi font, nhưng **chỉ nạp lại dữ liệu khi volume MySQL còn trống**. Nếu máy bạn đã chạy bản cũ, dữ liệu cũ vẫn bị lỗi font (`CÃ´ng nghá»‡...`, `Ká»‡ A01`) dù đã giải nén ZIP mới — vì `docker compose up` không chạy lại `seed.sql`.

Tối nay (03/12), sau khi giải nén ZIP mới đè lên thư mục cũ, chạy **1 trong 2 cách** (chọn 1):

**Cách A — nạp lại dữ liệu (giữ nguyên container):**
```cmd
docker compose exec -T db mysql --default-character-set=utf8mb4 -u root -pdoi-mat-khau-root-manh library_db < database\seed.sql
docker compose restart app
```
Lưu ý: tài khoản bạn tự đăng ký thử sẽ bị mất, mật khẩu admin về lại `Admin@123`.

**Cách B — xóa hẳn volume rồi chạy lại từ đầu:**
```cmd
docker compose down -v
docker compose up -d --build
```
Lần đầu chờ 5–10 phút; MySQL sẽ tự nạp lại schema + seed đã sửa.

Kiểm tra ngay sau đó: mở trang Thể loại / Kệ sách — phải hiện **“Công nghệ thông tin”, “Kệ A01”, “Tầng 1 - Khu A”** đúng tiếng Việt. Nếu vẫn lỗi, đừng demo vội, báo lại cho mình.

## Chuẩn bị trước tối thứ 5 (03/12)
1. Cài Docker Desktop, mở lên cho chạy.
2. Giải nén file ZIP `library-management-system.zip`.
3. Trong thư mục dự án, copy `.env.example` thành `.env`:
   - Windows: `copy .env.example .env`
   - Mac/Linux: `cp .env.example .env`
4. Chạy: `docker compose up -d --build` — lần đầu chờ 5-10 phút.
5. Mở `http://localhost:8080/library-management-system/login` và đăng nhập thử.

## Tài khoản demo (đổi mật khẩu sau demo nếu cần)
- Admin: `admin / Admin@123`
- Librarian: `librarian1 / Lib@123`
- Reader: `reader1 / Reader@123`

## Sáng thứ 6 (04/12) — trước giờ demo 30 phút
1. Mở Docker Desktop, kiểm tra app + MySQL đang chạy:
   `docker compose ps`
   Nếu chưa chạy: `docker compose up -d`
2. Mở lại `http://localhost:8080/library-management-system/login` để chắc app lên.
3. Cài `cloudflared` (chỉ 1 lần):
   - Windows: `winget install --id Cloudflare.cloudflared`
   - Mac: `brew install cloudflared`
   - Ubuntu/Debian: tải file `.deb` từ GitHub Cloudflare rồi `sudo dpkg -i cloudflared.deb`
4. Chạy Tunnel, giữ nguyên cửa sổ terminal này, đừng tắt:
   `cloudflared tunnel --url http://localhost:8080`
5. Copy link `https://....trycloudflare.com` hiện ra, mở thử trên điện thoại / máy khác.
   Link đầy đủ để vào app: `https://....trycloudflare.com/library-management-system/login`
6. Đăng nhập thử bằng link đó một lần nữa trước khi demo.

## Kịch bản demo gợi ý (5-7 phút)
1. Reader đăng nhập, tìm sách, xem chi tiết, gửi yêu cầu mượn.
2. Librarian đăng nhập, duyệt yêu cầu mượn, tạo phiếu mượn.
3. Reader xem sách đang mượn + hạn trả.
4. Librarian xác nhận trả sách, hệ thống tính phí nếu quá hạn.
5. Admin xem dashboard, thống kê, top sách mượn nhiều nhất.

## Kế hoạch dự phòng (nếu Tunnel không lên)
- Ưu tiên 1: Demo trực tiếp bằng `localhost:8080` trên máy chiếu / laptop của bạn — không cần mạng ngoài.
- Ưu tiên 2: Chạy lại lệnh Tunnel để lấy link mới, thử lại sau 1 phút.
- Ưu tiên 3: Khởi động lại Docker: `docker compose restart`, rồi chạy lại Tunnel.
- Luôn sạc pin laptop, chuẩn bị sẵn 4G / phát wifi dự phòng nếu wifi trường yếu.

## Kiểm tra nhanh trước khi demo
- [ ] Đã nạp lại seed mới (Cách A hoặc B ở trên) — trang Thể loại / Kệ sách hiện đúng tiếng Việt
- [ ] Docker đang chạy, `docker compose ps` thấy app + db đều healthy/up
- [ ] Vào được bằng localhost
- [ ] Vào được bằng link Tunnel trên máy khác
- [ ] Đăng nhập được cả 3 tài khoản demo
- [ ] Đã thử đủ luồng mượn -> trả 1 lần
