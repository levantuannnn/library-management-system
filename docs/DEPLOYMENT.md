# Hướng dẫn triển khai — Hệ thống Quản lý Thư viện

> **Trạng thái deploy — ĐỌC TRƯỚC:** Tính đến thời điểm viết tài liệu này
> (02/12/2026), **chưa có VPS, chưa có domain, chưa có GitHub repo** cho dự
> án. Vì vậy **chưa deploy production ở đâu cả**, và tài liệu này chỉ là
> hướng dẫn chuẩn bị sẵn. **Không tạo tài khoản cloud, không mua dịch vụ,
> không đăng ký domain khi chưa có phê duyệt của user (Van).** Khi Van
> duyệt phương án (đặc biệt là Oracle Cloud Always Free — mục 4, ưu tiên
> số 1), mới làm theo các bước dưới đây.

## 1. Yêu cầu chung

| Thành phần | Phiên bản |
|---|---|
| Java (JDK) | 17 (Temurin/OpenJDK) |
| Maven | 3.9.x |
| Tomcat | 10.1 (Jakarta Servlet 6.0) |
| MySQL | 8.0 |
| Docker / Docker Compose | mới nhất (khuyến nghị cho deploy) |
| Caddy | 2.x (reverse proxy + HTTPS tự động, chỉ khi có domain) |

Cấu hình ứng dụng đọc từ biến môi trường (xem `DbUtil`, CONTRACT mục 2):
`DB_HOST` (mặc định `localhost`), `DB_PORT` (`3306`), `DB_NAME`
(`library_db`), `DB_USER` (`library_app`), `DB_PASSWORD`.

## 2. Chạy local (dev)

### 2.1. Cách 1 — Docker Compose (khuyến nghị)

```bash
cd ~/workspace/library-management-system
cp .env.example .env
# Mở .env và ĐỔI DB_PASSWORD + MYSQL_ROOT_PASSWORD thành mật khẩu mạnh.
docker compose up -d --build
```

- App: http://localhost:8080/library-management-system/
- DB: MySQL 8 trong container `library-db`, **không public port 3306**.
  Truy vấn DB từ host: `docker compose exec db mysql -u root -p`
- Xem log: `./scripts/logs.sh` (app) hoặc `./scripts/logs.sh db`
- Dừng (giữ data): `docker compose down` — volume `db_data` còn nguyên.
- Làm lại từ đầu (XÓA HẾT dữ liệu): `docker compose down -v` rồi `up` lại.
  Lần `up` đầu tiên sau khi volume trống, `schema.sql` + `seed.sql` tự chạy.

### 2.2. Cách 2 — Maven + Tomcat local (không Docker)

```bash
# 1. Cài MySQL 8 local, tạo DB + user:
#    mysql -u root -p
#    CREATE DATABASE library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
#    CREATE USER 'library_app'@'localhost' IDENTIFIED BY '<mat-khau-manh>';
#    GRANT SELECT, INSERT, UPDATE, DELETE ON library_db.* TO 'library_app'@'localhost';
# 2. Nạp schema + seed:
mysql -u root -p library_db < database/schema.sql
mysql -u root -p library_db < database/seed.sql

# 3. Build WAR (cần file pom.xml do Backend cung cấp):
export DB_HOST=localhost DB_NAME=library_db DB_USER=library_app DB_PASSWORD='<mat-khau-manh>'
mvn -B package

# 4. Deploy WAR lên Tomcat 10.1:
cp target/library-management-system.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/catalina.sh run
# App: http://localhost:8080/library-management-system/
```

### 2.3. Tài khoản demo (chỉ dùng cho dev/test — xem README.md)

| Tài khoản | Mật khẩu | Vai trò |
|---|---|---|
| `admin` | `Admin@123` | Quản trị |
| `librarian1` | `Lib@123` | Thủ thư |
| `reader1` | `Reader@123` | Độc giả |

**Đổi mật khẩu ngay sau lần đăng nhập đầu tiên.** Tuyệt đối không dùng
tài khoản demo ở production; seed chỉ nạp ở môi trường dev/test.

## 3. Deploy VPS Ubuntu LTS (Docker — phương án chuẩn)

Áp dụng cho mọi VPS Ubuntu 22.04/24.04 LTS (kể cả VM Oracle Free Tier, mục 4).

### 3.1. Chuẩn bị VPS

```bash
# 1. Cập nhật hệ thống
sudo apt update && sudo apt upgrade -y

# 2. Cài Docker + Compose plugin (theo docs chính thức của Docker)
sudo apt install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] \
  https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
  | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt update && sudo apt install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
sudo usermod -aG docker "$USER"   # đăng nhập lại để có hiệu lực

# 3. Kiểm tra
docker --version && docker compose version
```

### 3.2. Firewall — chỉ mở 22/80/443

```bash
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable
sudo ufw status verbose
# KHÔNG mở 3306 (MySQL) hay 8080 ra Internet — xem SECURITY_REVIEW.md.
```

### 3.3. Đưa code lên VPS + chạy

```bash
# 1. Clone repo (sau khi đã có GitHub repo — hiện CHƯA có, xem đầu tài liệu)
git clone <repo-url> library-management-system
cd library-management-system

# 2. Cấu hình
cp .env.example .env
nano .env   # đổi DB_PASSWORD, MYSQL_ROOT_PASSWORD; đặt DOMAIN nếu có domain

# 3. Deploy
./scripts/deploy.sh
# Chưa có domain: mở http://<IP-VPS>:8080/library-management-system/
```

### 3.4. Có domain — Caddy + Let's Encrypt (HTTPS tự động)

```bash
# 1. Trỏ DNS: tạo bản ghi A  <DOMAIN> -> <IP-VPS> (ở nhà cung cấp domain),
#    chờ DNS lan truyền (kiểm tra: dig +short <DOMAIN>).
# 2. Đặt DOMAIN trong .env, vd: DOMAIN=thuvien.example.com
# 3. Bật profile proxy (Caddy tự xin và gia hạn chứng chỉ Let's Encrypt):
docker compose --profile proxy up -d
# 4. Kiểm tra: https://<DOMAIN>/library-management-system/
#    (lần đầu Caddy cần vài chục giây để xin chứng chỉ)
```

Lưu ý: nếu muốn dùng Nginx thay Caddy, cấu trúc tương tự (reverse proxy
tới `app:8080` + certbot cho Let's Encrypt) — Caddy được chọn mặc định vì
không cần cấu hình chứng chỉ tay.

## 4. Oracle Cloud Always Free — phương án 0 đồng (ƯU TIÊN SỐ 1)

Đây là phương án deploy production được ưu tiên khi Van phê duyệt, vì
miễn phí vĩnh viễn trong giới hạn Free Tier (không phải trial 30 ngày).

### 4.1. Tạo tài khoản và VM (làm tay trên console Oracle Cloud)

1. Đăng ký tài khoản Oracle Cloud (cần thẻ thanh toán để xác minh danh
   tính — Oracle có thể tạm giữ ~1 USD để xác minh rồi hoàn lại; **chỉ làm
   khi Van đồng ý dùng thẻ**).
2. Tạo VM với cấu hình Always Free:
   - **Shape: Ampere A1 (ARM)** — Free Tier cho tối đa 4 OCPU + 24 GB RAM
     miễn phí (chia cho các VM). Đề xuất cho app này: **2 OCPU + 12 GB RAM**
     cho 1 VM là dư dả (Tomcat + MySQL chạy chung thoải mái).
   - Image: **Ubuntu 22.04/24.04 LTS (ARM)**.
   - Boot volume: tối đa 200 GB miễn phí (dùng 50 GB là đủ).
   - VCN/subnet mặc định; **mở Security List/NSG chỉ cho 22/80/443**
     (ingress), giống mục 3.2.
3. Tải private key SSH lúc tạo VM, giữ cẩn thận; đăng nhập:
   `ssh -i <key>.pem ubuntu@<IP-VPS>`.
4. Cài Docker theo mục 3.1 rồi deploy theo mục 3.3/3.4.

### 4.2. Giới hạn tài nguyên — tránh phát sinh phí

- **Chỉ dùng tài nguyên trong hạn Always Free:** VM Ampere A1 ≤ 4 OCPU /
  24 GB RAM tổng, boot volume ≤ 200 GB, outbound data ≤ 10 TB/tháng.
- **KHÔNG nâng cấp lên Pay As You Go (PAYG)** khi chưa được Van phê duyệt
  bằng văn bản (tin nhắn/xác nhận rõ ràng). Tài khoản ở chế độ Free Tier
  thuần sẽ không tự trừ tiền, nhưng nếu vô tình tạo tài nguyên ngoài Free
  Tier (vd shape Intel, block volume vượt hạn) thì có thể phát sinh phí.
- **Kiểm tra định kỳ:** vào Oracle Console → Billing → Cost Analysis,
  xem chi phí tháng hiện tại = 0; đặt Budget Alert (vd cảnh báo khi chi
  phí > 0 USD) ngay sau khi tạo tài khoản.
- **Backup offsite:** VM free vẫn có thể mất (sự cố tài khoản/vùng).
  Chạy `./scripts/backup-db.sh` theo lịch (mục 5) và tải file backup về
  máy local hoặc nơi lưu trữ khác — đừng chỉ để backup trong VM.

### 4.3. Nếu Oracle hết capacity Ampere A1

Khu vực (region) đôi khi báo "Out of capacity" cho shape A1 free. Cách xử
lý: thử lại vào khung giờ thấp điểm, hoặc đổi region (vd Singapore →
Tokyo), **không** chuyển sang shape trả phí khi chưa được duyệt.

## 5. Backup / Restore / Rollback

### 5.1. Backup (chạy định kỳ — khuyến nghị cron mỗi đêm)

```bash
./scripts/backup-db.sh
# File: backups/library_db_YYYYMMDD_HHMMSS.sql.gz (giữ 30 ngày gần nhất)
# Đặt cron trên VPS (crontab -e), vd chạy 2h sáng mỗi ngày:
#   0 2 * * * cd /opt/library-management-system && ./scripts/backup-db.sh >> /var/log/library-backup.log 2>&1
# Sau đó tải file backup ra khỏi VPS (scp/rsync) — xem mục 4.2.
```

### 5.2. Restore (ghi đè DB — script hỏi xác nhận)

```bash
./scripts/restore-db.sh backups/library_db_20261202_020000.sql.gz
# Script yêu cầu gõ đúng tên DB để xác nhận, dừng app trong lúc restore,
# rồi khởi động lại app.
```

### 5.3. Rollback code (khi bản deploy mới lỗi)

```bash
# 1. Về lại commit/tag cũ đã chạy ổn:
git log --oneline -10            # xem lịch sử
git checkout <tag-cu | commit-cu>
# 2. Build + chạy lại:
./scripts/deploy.sh
# 3. Nếu lỗi do dữ liệu (migration hỏng): restore DB từ backup gần nhất
#    (mục 5.2) — chỉ làm khi chắc chắn, vì sẽ mất dữ liệu mới hơn backup.
```

Quy trình deploy an toàn: backup DB trước mỗi lần deploy production
(`./scripts/backup-db.sh`), ghi lại tag/commit đang chạy, deploy xong
kiểm tra healthcheck + đăng nhập thử một tài khoản trước khi công bố.

## 6. Kiểm tra sau deploy (checklist)

- [ ] `docker compose ps` — cả `app` và `db` đều `running`, app `healthy`.
- [ ] `curl -i http://localhost:8080/library-management-system/` trả HTTP
      200 hoặc 302 (redirect về `/login`).
- [ ] Đăng nhập được bằng tài khoản admin (đã đổi mật khẩu demo).
- [ ] Tạo/tìm/mượn/trả 1 cuốn sách thử end-to-end.
- [ ] `ufw status` chỉ mở 22/80/443; không mở 3306/8080 ra Internet.
- [ ] Backup chạy thử thành công (`./scripts/backup-db.sh`).
- [ ] Có domain: `https://<DOMAIN>/` có chứng chỉ hợp lệ, HTTP tự
      redirect sang HTTPS (Caddy làm tự động).
