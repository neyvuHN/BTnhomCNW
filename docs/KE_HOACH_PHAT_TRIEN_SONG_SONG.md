# KẾ HOẠCH PHÁT TRIỂN SONG SONG (BƯỚC 2) & QUY TRÌNH GIT

**Dự án:** Website Quản lý Thuê – Trả phòng Khách sạn (**Aurore Boutique Hotel**)  
**Tham chiếu đặc tả:** [BT Nhóm CNWeb.md](BT%20Nh%C3%B3m%20CNWeb.md) | **Khung nền:** [BAO_CAO_KHUNG_BUOC_1.md](BAO_CAO_KHUNG_BUOC_1.md)

---

## 1. Mốc 0: Đồng bộ xuất phát (Trước khi tách nhánh)

1. **Máy đang giữ khung Bước 1:** Commit và đẩy toàn bộ code hiện tại lên `main`:
   ```bash
   git add .
   git commit -m "chore: hoan thien khung buoc 1 va giao dien Aurore"
   git push origin main
   ```
2. **Máy thứ 2:**
   - `git clone <link-repo>`
   - Bật XAMPP (Apache + MySQL), vào `http://localhost/phpmyadmin` import `database/hotel_db.sql`.
   - Nếu khác port `3306` hoặc có mật khẩu `root`: sao chép `src/main/java/db.properties.example` thành `src/main/java/db.properties` và chỉnh thông số máy mình.
   - Import project vào Eclipse (**Dynamic Web Project**, Tomcat v10.1), chạy thử `/home` và `/login`.

---

## 2. Lộ trình 3 Đợt làm song song (Người A & Người B)

### ĐỢT 1 — Luồng Lõi (Đặt phòng → Nhận phòng → Trả phòng → Hóa đơn)
*Mục tiêu: Cuối Đợt 1, hệ thống chạy thông suốt toàn bộ quy trình cơ bản nhất.*

| Thứ tự | Người A (Nhánh `feat/p1-core-a`) | Người B (Nhánh `feat/p1-core-b`) |
| :---: | :--- | :--- |
| **1** | **Giao điểm trước:** Tạo `BookingDAO.updateStatus(...)` và `RoomDAO.updateStatus(...)` | **Danh mục độc lập:** CRUD & tìm kiếm Dịch vụ phát sinh (`/admin/services`, `ServiceDAO`) |
| **2** | Đăng ký tài khoản (`/register`), Hồ sơ cá nhân & đổi mật khẩu (`/profile`), Admin quản lý tài khoản + khóa/mở/đặt lại mật khẩu (`/admin/users`) | **Nhận phòng & Phiếu thuê:** `/staff/stays` (`StayDAO` – phân phòng `Available`, lập phiếu thuê `CheckedIn`, test trước với dữ liệu mẫu `BK20261201`/`ST20261201`) |
| **3** | Admin CRUD Loại phòng (`/admin/room-types`) & Phòng (`/admin/rooms`), Staff xem/tìm kiếm phòng & khách hàng (`/staff/customers` – tạo hồ sơ khách tại quầy) | **Trả phòng & Hóa đơn cơ bản:** Xác nhận trả phòng (`CheckedOut`, phòng chuyển `Cleaning`), lập hóa đơn (`InvoiceDAO`), ghi nhận thanh toán (`PaymentDAO`, trạng thái `Unpaid`/`PartiallyPaid`/`Paid`), Customer xem hóa đơn (`/customer/invoices`) |
| **4** | **Đặt phòng:** Customer đặt online theo loại & số lượng phòng (`/customer/bookings`, tạm giữ `Pending` 15 phút) + Staff duyệt/từ chối/tạo đơn tại quầy (`/staff/bookings`) | — |

> **Mốc Push / Pull Đợt 1 (Ghép lần 1):**
> 1. **Người A** merge `feat/p1-core-a` vào `main` trước (đẩy `BookingDAO` & `RoomDAO` chuẩn lên).
> 2. **Người B** chạy `git pull origin main` về nhánh của B → nối Check-in/Check-out vào `BookingDAO.updateStatus` & `RoomDAO.updateStatus` thật → test thông từ Đặt phòng → Duyệt → Check-in → Check-out → Hóa đơn.
> 3. **Người B** merge `feat/p1-core-b` vào `main` → **Người A** chạy `git pull origin main` để đồng bộ.

---

### ĐỢT 2 — Nghiệp vụ vận hành mở rộng (Cọc, Hủy, Dịch vụ, Buồng phòng, Thông báo)
*Cả 2 tạo nhánh mới từ `main` sau Mốc 1.*

| Thứ tự | Người A (Nhánh `feat/p2-a-deposit-notif`) | Người B (Nhánh `feat/p2-b-service-housekeeping`) |
| :---: | :--- | :--- |
| **1** | **Giao điểm trước:** `NotificationDAO` (`create(...)`, `findByUserId(...)`) + `/customer/notifications` (đọc/đánh dấu đã đọc) | **Dịch vụ phát sinh trong lưu trú:** `StayServiceDAO` (ghi nhận dịch vụ vào phiếu thuê đang ở, cộng vào hóa đơn; Customer xem danh sách dịch vụ đã dùng) |
| **2** | **Đặt cọc 20% & Hủy phòng / NoShow (A1):** Ghi nhận giao dịch cọc, hoàn tiền theo mốc (trước ≥3 ngày: 100%, 1–2 ngày: 50%, trong ngày: 0%), xử lý NoShow, tự động chuyển `Expired` sau 15 phút | **Vệ sinh & Bảo trì (A2, `/staff/housekeeping`):** `RoomMaintenanceLogDAO` (tiếp nhận phòng `Cleaning` → `Available`, ghi nhận sự cố `Maintenance` & lịch sử bảo trì) |
| **3** | Tinh chỉnh `/rooms` (B6 – xếp hạng đề xuất phòng theo ngân sách, sức chứa, tiện nghi) | **Nâng cấp phòng (B7):** Đổi phòng sang hạng cao hơn/phòng trống khác trong thời gian lưu trú còn lại, lưu `room_upgrades` & tính chênh lệch giá vào hóa đơn |

> **Mốc Push / Pull Đợt 2 (Ghép lần 2):**
> 1. **Người A** merge `feat/p2-a-deposit-notif` vào `main` trước (đẩy `NotificationDAO.create(...)` lên).
> 2. **Người B** chạy `git pull origin main` → gắn gọi `NotificationDAO.create(...)` khi Check-in / Check-out / Thanh toán đủ → test lại toàn luồng.
> 3. **Người B** merge `feat/p2-b-service-housekeeping` vào `main` → **Người A** chạy `git pull origin main`.

---

### ĐỢT 3 — Chức năng nâng cao & Hoàn thiện (Calendar, Loyalty, Review, Chính sách, Thống kê)
*Cả 2 tạo nhánh mới từ `main` sau Mốc 2.*

| Thứ tự | Người A (Nhánh `feat/p3-a-calendar-review`) | Người B (Nhánh `feat/p3-b-loyalty-stats`) |
| :---: | :--- | :--- |
| **1** | **Lịch đặt phòng Calendar (B5, `/staff/calendar`):** Tạo `assets/css/pages/calendar.css`, hiển thị phòng × ngày/tháng phân màu `Pending` / `Confirmed` / `CheckedIn` | **Khách hàng thân thiết (3.9, `LoyaltyDAO`, `/customer/loyalty`):** Áp giảm giá hạng trước (`Member/Silver/Gold/Platinum`), đổi điểm (100đ = 10.000₫, tối đa 10% tiền phòng), tích điểm (1đ/10.000₫ thực chi sau khi thanh toán đủ), cập nhật `annual_spending` & `next_year_tier`; Staff tra cứu hạng tại quầy |
| **2** | **Đánh giá & Phản hồi (B9, `/customer/reviews`, `/staff/reviews`):** Customer đánh giá 1 lần sau khi lưu trú hoàn tất, Staff/Admin phản hồi, Admin kiểm duyệt ẩn/hiện, hiển thị điểm trung bình trên `/rooms` | **Chính sách động (`/admin/policies`):** `SystemPolicyDAO` cho Admin cấu hình giữ chỗ 15p, tỷ lệ cọc 20%, mốc hoàn hủy, quy tắc tích/đổi điểm, ngưỡng thăng hạng & loại thông báo |
| **3** | — | **Báo cáo Thống kê (`/admin/stats`):** `StatsDAO` (tổng số & tình trạng phòng, số khách hàng, lượt đặt/lưu trú, doanh thu, dịch vụ được dùng nhiều, khách theo hạng thành viên) |

> **Mốc Push / Pull Đợt 3 (Ghép cuối & Nghiệm thu):**
> 1. Hai phần ở Đợt 3 độc lập hoàn toàn: ai xong trước merge `main` trước, người còn lại `git pull origin main` rồi merge tiếp.
> 2. Sau khi cả 2 cùng lên `main`, test chéo toàn bộ 4 vai trò (`Guest`, `Customer`, `Staff`, `Admin`) trên cùng dữ liệu mẫu.

---

## 3. Quy trình Git hằng ngày (Tránh conflict 99%)

1. **Chỉ merge vào `main` khi code biên dịch sạch (0 lỗi) và đã chạy test được trên Tomcat.**
2. **Pull `main` ngay khi đồng đội vừa merge:**
   ```bash
   git pull origin main
   ```
3. **Ai sở hữu DAO/Servlet/JSP nào chỉ sửa file đó.** Không tự ý sửa `AppConstants.java`, `AuthFilter.java`, `hotel_db.sql` hay `assets/css/base/*`, `components/*` khi chưa thống nhất trước.

---

## 4. Bảng đối chiếu độ phủ nghiệp vụ (100% theo `BT Nhóm CNWeb.md`)

| Mục đặc tả | Nội dung nghiệp vụ | Người phụ trách | Đợt |
| :--- | :--- | :---: | :---: |
| **3.1** | Đăng ký tài khoản (`Customer` mặc định, tự tạo hồ sơ khách hàng) | Người A | Đợt 1 |
| **3.2 & 6** | Đăng nhập, Session, `AuthFilter` 4 vai trò & kiểm tra Data Ownership | Khung Bước 1 + A/B | Đã có nền |
| **3.3** | Quản lý loại phòng (Admin CRUD, Staff/Guest/Customer xem & tìm) | Người A | Đợt 1 |
| **3.4** | Quản lý phòng (Admin CRUD, Staff cập nhật trạng thái vận hành) | Người A (CRUD) & B (Vận hành) | Đợt 1–2 |
| **3.5** | Quản lý khách hàng (tạo khách tại quầy, tìm kiếm, sửa, profile cá nhân) | Người A | Đợt 1 |
| **3.6 & A1** | Đặt phòng Online/Tại quầy, giữ chỗ 15p (`Expired`), Cọc 20%, Hủy hoàn tiền, NoShow | Người A | Đợt 1–2 |
| **3.7 & B7** | Nhận phòng, phân công phòng thực tế, phiếu thuê & Nâng cấp phòng | Người B | Đợt 1–2 |
| **3.8, A2, A3** | Trả phòng, tách trạng thái thanh toán, hóa đơn, giao dịch, Dịch vụ phát sinh, Vệ sinh & Bảo trì | Người B | Đợt 1–2 |
| **3.9** | Chương trình Khách hàng thân thiết (4 hạng, `next_year_tier`, tích/đổi điểm) | Người B | Đợt 3 |
| **3.10 & A4** | Thông báo nội bộ trạng thái đơn, cọc, nhận phòng, hủy, thành viên | Người A | Đợt 2 |
| **3.11 & B5** | Lịch đặt phòng dạng Calendar | Người A | Đợt 3 |
| **3.12 & B6** | Tìm kiếm & Đề xuất phòng phù hợp theo nhu cầu, ngân sách | Khung Bước 1 + Người A | Bước 1 & Đợt 2 |
| **3.13 & B9** | Đánh giá sau lưu trú, phản hồi của Staff/Admin, kiểm duyệt & điểm TB | Người A | Đợt 3 |
| **3.14 & 2.4** | Tìm kiếm trên toàn bộ 10 đối tượng, Quản lý tài khoản, Chính sách & Thống kê | Người A & B | Đợt 1–3 |
