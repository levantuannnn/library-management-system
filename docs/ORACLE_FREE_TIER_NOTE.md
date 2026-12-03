# Ghi chú nghiên cứu: Oracle Cloud Always Free cho dự án này

> Mục đích: đầu vào cho `docs/DEPLOYMENT.md` (Stage 12–14) và cho quyết định VPS.
> Kiểm chứng ngày 2026-12-02 từ Oracle Docs + thông báo Oracle Community.
> File này KHÔNG thuộc phạm vi CONTRACT.md của subagent C nên không xung đột —
> subagent C cứ dùng nội dung này khi viết DEPLOYMENT.md.
> Trạng thái dự án lúc ghi: Stage 1–3 xong, backend/frontend đang code song song,
> apt đang cài JDK 17 + Maven + Docker nền; chưa có VPS/domain/GitHub repo.

## 1. Mức free hiện tại — đã thay đổi, đừng dùng số cũ

Nguồn chính: Oracle Docs "Always Free Resources"
(https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm)
và Oracle Community, bài "OCI Always Free: Updated Ampere A1 Compute Allocation",
đăng 2026-07-21
(https://community.oracle.com/customerconnect/discussion/970310/oci-always-free-updated-ampere-a1-compute-allocation).

| Tài nguyên | Mức Always Free hiện tại |
|---|---|
| Ampere A1 `VM.Standard.A1.Flex` (Arm) | **2 OCPU / 12 GB RAM tổng** = 1.500 OCPU-giờ + 9.000 GB-giờ/tháng |
| AMD Micro `VM.Standard.E2.1.Micro` | Tối đa 2 VM, mỗi VM 1/8 OCPU + 1 GB RAM |
| Block storage | 200 GB tổng (boot + data; boot tối thiểu 47 GB/VM) |
| Outbound data | 10 TB/tháng |
| Autonomous DB | 2 DB × (1 OCPU, 20 GB) — dự án không dùng (dùng MySQL 8 tự chạy) |

**Điểm sửa quan trọng:** mức A1 cũ là **4 OCPU / 24 GB**, đã bị cắt một nửa
từ **15/06/2026**. Mọi tài liệu/hướng dẫn còn ghi 4/24 đều lỗi thời. Kế hoạch
triển khai của dự án phải tính theo **2 OCPU / 12 GB**.

## 2. Sizing đề xuất (vừa với 2 OCPU / 12 GB)

- **1 VM A1 duy nhất: 2 OCPU / 6 GB RAM**, chạy Docker Compose gồm:
  `app` (Tomcat 10.1 + WAR) + `db` (MySQL 8, volume bền vững) + Caddy
  (reverse proxy + HTTPS). Tomcat + MySQL cho thư viện quy mô này tốn
  khoảng 2–3 GB RAM, vẫn còn dư headroom.
- Không nên tách app và DB thành 2 VM A1 1 OCPU mỗi cái trừ khi cần cô lập —
  tốn thêm boot volume (47 GB × 2) và phức tạp hơn, lợi ích không đáng kể
  ở quy mô này.
- **Kiến trúc Arm64:** image Tomcat / MySQL 8 / Caddy đều có bản arm64 chính
  thức, nhưng khi build image custom phải build/check theo arm64, không dùng
  image chỉ có amd64. `docker-compose.yml` cần ghi rõ `platform: linux/arm64`
  nếu image có nhiều kiến trúc.

## 3. Rủi ro phải tính trước khi deploy

1. **Thu hồi instance nhàn rỗi:** Oracle có thể reclaim instance Always Free
   nếu trong 7 ngày mà CPU (p95) < 20% VÀ network < 20% VÀ memory < 20%
   (chỉ áp dụng memory cho A1). Cách giảm rủi ro: giữ traffic thật/health
   check đều đặn, backup DB định kỳ ra ngoài VPS (script `backup-db.sh` đã
   nằm trong kế hoạch Stage 15) để mất VM vẫn khôi phục được.
2. **Home region cố định:** Always Free chỉ dùng được ở home region chọn lúc
   đăng ký, không đổi được. Cần hỏi Van region nào (nên chọn region gần VN
   có capacity A1, ví dụ Singapore) trước khi tạo tenancy.
3. **Hết capacity A1:** region đông thường báo "out of capacity" — phải thử
   lại nhiều lần/khung giờ khác nhau, hoặc đổi shape tạm thời. Không phải lỗi
   cấu hình.
4. **Không trial trả phí:** theo yêu cầu của Van — không đăng ký gói trả phí,
   không dùng free trial có nguy cơ tự tính phí, không nâng cấp Pay As You Go
   khi chưa được Van đồng ý. Tài khoản Oracle thường yêu cầu thẻ để xác minh;
   việc đăng ký và nhập thẻ là việc của Van, Jewel không tự làm.

## 4. Checklist quyết định cho Stage 14 (cần Van)

- [ ] Đã có tài khoản Oracle Cloud chưa? Home region là gì? Đã tạo VM A1 nào chưa?
- [ ] GitHub repo: tạo mới hay dùng repo có sẵn? Tên repo + public/private?
- [ ] Domain: đã có chưa, hay dùng public IP để test trước? (HTTPS đầy đủ chỉ
      có khi có domain + Let's Encrypt qua Caddy.)
- [ ] Nếu không tạo được VPS miễn phí: báo rõ nguyên nhân + phương án 0 đồng
      thay thế, không tự chuyển sang trả phí.

Không có 4 mục trên thì vẫn làm được Stage 1–13; chỉ Stage 14–15 mới bị chặn.
