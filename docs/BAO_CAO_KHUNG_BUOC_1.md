# BÁO CÁO HOÀN THIỆN KHUNG BƯỚC 1 – DỰ ÁN QUẢN LÝ THUÊ & TRẢ PHÒNG KHÁCH SẠN

**Ngày lập:** 06/12/2026  
**Kiến trúc:** MVC (JSP / Jakarta Servlet 6.0 / JDBC thuần / MySQL) – Mô hình xử lý phân tán, dữ liệu tập trung  
**Mục tiêu Bước 1:** Chuẩn hóa và "đóng băng" cơ sở dữ liệu, bộ Model, hằng số nghiệp vụ, bộ lọc phân quyền (`Filter`), cấu hình dùng chung và layout cơ bản trên nhánh `main` để 2 thành viên có thể tách nhánh làm song song không bị Git conflict.

---

## 1. Kiến trúc & Quy tắc chống conflict đã thiết lập

1. **Cấu hình Git & Thư viện (`.gitignore`):**
   - Đã mở ngoại lệ `!src/main/webapp/WEB-INF/lib/*.jar` để `mysql-connector-j-9.7.0.jar` được đồng bộ qua Git cho cả 2 máy.
   - Đã ignore `src/main/java/db.properties` và cung cấp file mẫu `src/main/java/db.properties.example` để mỗi máy tự cấu hình port/user/password XAMPP riêng mà không conflict `DBUtils.java`.
2. **Routing bằng Annotation (`@WebServlet`, `@WebFilter`):**
   - Không khai báo Servlet/Filter trong `WEB-INF/web.xml` để tránh 2 người sửa chung file XML.
3. **Tách biệt thư mục theo Role / Module:**
   - `controller.auth.*` → Công khai & xác thực (`/home`, `/login`, `/logout`, `/register`, `/rooms`, ...)
   - `controller.customer.*` → Chức năng Khách hàng (`/customer/*`)
   - `controller.staff.*` → Chức năng Lễ tân & Vận hành (`/staff/*`)
   - `controller.admin.*` → Chức năng Quản trị (`/admin/*`)
   - Toàn bộ JSP đặt trong `src/main/webapp/WEB-INF/views/` (`public/`, `auth/`, `customer/`, `staff/`, `admin/`, `common/`) để bắt buộc đi qua Servlet & `AuthFilter`.
4. **Dọn bỏ code mẫu cũ (`JSPTemplate`):**
   - Đã xóa `template_db.sql` cùng các file mẫu `Item*`, `Category*`, `StatRow`, `add/edit/delete/list/stats.jsp` để repo sạch, chỉ chứa code dự án Khách sạn.

---

## 2. Cơ sở dữ liệu (`database/hotel_db.sql`) – Khớp 100% đặc tả nghiệp vụ

Database `hotel_db` (charset `utf8mb4_unicode_ci`, engine `InnoDB`) gồm **16 bảng**, ánh xạ đầy đủ các mục `1`–`7` và các nghiệp vụ mở rộng `A1–A4`, `B5–B7`, `B9` trong `BT Nhóm CNWeb.md`:

| STT | Bảng | Nghiệp vụ tương ứng & Ghi chú thiết kế |
| :-: | :--- | :--- |
| 1 | `users` | Tài khoản đăng nhập (`Customer`, `Staff`, `Admin`) và trạng thái `Active` / `Locked` (Mục 2, 3.1, 3.2). |
| 2 | `customers` | Hồ sơ khách hàng (`user_id` cho phép `NULL` với khách đặt trực tiếp tại quầy) + thông tin thành viên `loyalty_tier`, `next_year_tier`, `annual_spending`, `spending_year`, `loyalty_points` phục vụ xét hạng cho năm kế tiếp (Mục 3.5, 3.9). |
| 3 | `room_types` | Danh mục loại phòng, sức chứa tiêu chuẩn, tiện nghi, giá cơ bản, `is_active` ưu tiên ngừng kinh doanh thay vì xóa cứng (Mục 3.3, 5). |
| 4 | `rooms` | Phòng thực tế với 4 trạng thái chuẩn: `Available`, `Occupied`, `Cleaning`, `Maintenance` (Mục 3.4). |
| 5 | `system_policies` | Lưu cấu hình động cho Admin: giữ đơn `Pending` 15 phút, cọc 20%, thời hạn thanh toán cọc, mốc hoàn tiền hủy 3 ngày (100%) / 1–2 ngày (50%) / trong ngày (0%), ngưỡng & tỷ lệ giảm hạng `Member/Silver/Gold/Platinum`, tỷ lệ tích/đổi điểm (Mục 2.4, 3.6, 3.9). |
| 6 | `bookings` | Đơn đặt phòng theo **loại phòng & số lượng phòng** (`room_quantity`), phân biệt `Online` / `WalkIn`, `hold_expires_at` (15 phút), `deposit_due_at`, đầy đủ 8 trạng thái: `Pending`, `Confirmed`, `Rejected`, `Cancelled`, `CheckedIn`, `Completed`, `NoShow`, `Expired` (Mục 3.6). |
| 7 | `stays` | Phiếu thuê / lưu trú gắn với phòng thực tế được phân công, hỗ trợ trạng thái `CheckedIn` / `CheckedOut` độc lập với thanh toán (Mục 3.7, 3.8). |
| 8 | `room_upgrades` | Lịch sử đổi / nâng cấp phòng: phòng cũ, phòng mới, thời điểm, lý do, phần chênh lệch giá (Mục 3.7 – B7). |
| 9 | `services` | Danh mục dịch vụ phát sinh và trạng thái `is_active` (Mục 3.8 – A3). |
| 10 | `stay_services` | Dịch vụ khách sử dụng trong thời gian lưu trú gắn với `stay_id` (Mục 3.8 – A3). |
| 11 | `invoices` | Hóa đơn tổng hợp tiền phòng, dịch vụ, chênh lệch nâng cấp, phụ phí, giảm giá hạng thành viên, giảm giá điểm, trừ cọc & thanh toán trước; quản lý 4 trạng thái thanh toán tách biệt: `Unpaid`, `PartiallyPaid`, `Paid`, `Refunded` (Mục 3.8, 3.9). |
| 12 | `payments` | Giao dịch riêng cho từng khoản `Deposit`, `Payment`, `Refund` kèm phương thức, thời gian, mã tham chiếu và trạng thái (Mục 3.6, 3.8 – A1). |
| 13 | `room_maintenance_logs` | Lịch sử công việc vệ sinh (`Cleaning`) và sự cố/bảo trì (`Maintenance`) theo từng phòng (Mục 3.8 – A2). |
| 14 | `loyalty_transactions` | Lịch sử tích điểm (`Earn`), đổi điểm (`Redeem`) và điều chỉnh (`Adjust`) (Mục 3.9). |
| 15 | `notifications` | Thông báo nội bộ cho tài khoản `Customer` (`Booking`, `Deposit`, `CheckIn`, `Cancellation`, `Loyalty`, `System`) kèm trạng thái đã đọc/chưa đọc (Mục 3.10 – A4). |
| 16 | `reviews` | Đánh giá sau lưu trú (`UNIQUE(stay_id)` đảm bảo mỗi lượt lưu trú chỉ đánh giá 1 lần), phản hồi của Staff/Admin và trạng thái kiểm duyệt `Visible`/`Hidden` của Admin (Mục 3.13 – B9). |

### Tài khoản mẫu có sẵn trong `hotel_db.sql`
- **Admin:** `admin` / `123456`
- **Staff:** `staff1` / `123456`
- **Customer:** `khach1` / `123456` và `khach2` / `123456`

---

## 3. Danh sách các file đã tạo trong Bộ khung Bước 1

### A. Cấu hình & Database
- `.gitignore`
- `database/hotel_db.sql`
- `src/main/java/db.properties.example`

### B. Utils & Filter (`src/main/java/utils/`, `src/main/java/filter/`)
- `utils/AppConstants.java` – Tập trung toàn bộ hằng số Role, Status của Room/Booking/Stay/Invoice/Payment/Maintenance/Loyalty/Notification/Review và giá trị chính sách mặc định.
- `utils/DBUtils.java` – Đọc `db.properties` (nếu có) hoặc fallback `localhost:3306/hotel_db`, `root`, mật khẩu rỗng; có thêm `rollbackQuietly(Connection)` hỗ trợ giao dịch (transaction).
- `utils/AuthUtils.java` – Kiểm tra login, `getSessionCustomerId()`, `isCustomer()`, `isStaff()`, `isAdmin()`, `isStaffOrAdmin()` (Admin có toàn bộ quyền Staff theo Mục 2.4), `getDashboardPathByRole()`.
- `filter/AuthFilter.java` – Chặn theo prefix URL:
  - Công khai cho `Guest`: `/`, `/home`, `/rooms`, `/room-detail`, `/login`, `/register`, `/logout`, `/assets/*`.
  - `/customer/*` → Chỉ `Customer`.
  - `/staff/*` → `Staff` hoặc `Admin`.
  - `/admin/*` → Chỉ `Admin`.
  - Trả về HTTP 403 (`error.jsp`) khi sai quyền; tự động đăng xuất nếu tài khoản bị `Locked`.

### C. Bộ 16 Model (`src/main/java/model/`)
- `User.java`, `Customer.java`, `RoomType.java`, `Room.java`, `Booking.java`, `Stay.java`, `RoomUpgrade.java`, `Service.java`, `StayService.java`, `Invoice.java`, `Payment.java`, `RoomMaintenanceLog.java`, `LoyaltyTransaction.java`, `Notification.java`, `Review.java`, `SystemPolicy.java`.

### D. DAO & Controller nền tảng đã chạy được
- `dao/UserDAO.java`, `dao/CustomerDAO.java`, `dao/RoomTypeDAO.java`
- `controller/auth/HomeServlet.java` (`GET /home` – nạp động danh sách loại phòng & tổng số phòng từ DB)
- `controller/auth/RoomSearchServlet.java` (`GET /rooms` – tra cứu, lọc & đề xuất hạng phòng khả dụng theo ngày, số khách, số phòng, ngân sách)
- `controller/auth/LoginServlet.java` (`GET/POST /login` – tự nạp `LOGIN_USER` và `LOGIN_CUSTOMER_ID` vào session)
- `controller/auth/LogoutServlet.java` (`GET /logout`)
- `controller/customer/CustomerDashboardServlet.java` (`GET /customer/dashboard`)
- `controller/staff/StaffDashboardServlet.java` (`GET /staff/dashboard`)
- `controller/admin/AdminDashboardServlet.java` (`GET /admin/dashboard`)

### E. Cấu trúc Giao diện, Layout & Assets (`src/main/webapp/`)
- `index.jsp` (redirect `/home`)
- `WEB-INF/web.xml` (cấu hình `<error-page>` 403/404/500 trỏ về `error.jsp`; **không khai báo Servlet/Filter tại đây**)
- `assets/images/hero-room.jpg` (ảnh hero trang chủ)
- `assets/js/validation.js` (validate ngày nhận/trả, format VNĐ, Custom Boutique Calendar, Custom Select Dropdown, helper `openModal`/`closeModal`)
- `assets/css/` (tách theo tầng, chỉ tạo file đang dùng):
  - `base/`: `variables.css`, `reset.css`, `typography.css`
  - `components/`: `buttons.css`, `forms.css`, `tables.css`, `badges.css`, `cards.css`, `modal.css`, `datepicker-select.css`
  - `layouts/`: `customer-layout.css`, `admin-layout.css`
  - `pages/`: `home.css`, `auth.css` *(các file như `calendar.css`, `booking.css`, `reports.css` sẽ tạo khi code chức năng tương ứng)*
  - `main.css` (gom `base/*` + `components/*`)
- `WEB-INF/views/common/`:
  - `customer-header.jsp` & `customer-footer.jsp` (Layout Top Navbar cho **Guest, Customer, Auth**)
  - `admin-header.jsp` & `admin-footer.jsp` (Layout Sidebar + Topbar cho **Staff & Admin**, phân nhóm quyền rõ ràng)
  - `error.jsp` (trang lỗi dùng chung cho 403 / 404 / 500)
- `WEB-INF/views/public/home.jsp`, `WEB-INF/views/public/rooms.jsp`, `WEB-INF/views/auth/login.jsp`
- `WEB-INF/views/customer/dashboard.jsp`, `WEB-INF/views/staff/dashboard.jsp`, `WEB-INF/views/admin/dashboard.jsp`

---

## 4. Quy chuẩn giao diện & Lưu ý thống nhất khi 2 bên (hoặc AI) code Bước 2

### A. Chọn đúng Layout & Gắn CSS riêng theo trang
1. **Trang cho Guest / Customer / Auth** (`home`, `rooms`, `login`, `register`, `customer/*`):
   - Nhúng `<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />` và `customer-footer.jsp`.
2. **Trang cho Staff / Admin** (`staff/*`, `admin/*`):
   - Nhúng `<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />` và `admin-footer.jsp`.
   - Trong Servlet, set `req.setAttribute("activeMenu", "<tên-mục>")` (vd `"bookings"`, `"calendar"`, `"stays"`, `"housekeeping"`, `"customers"`, `"reviews"`, `"room-types"`, `"admin-rooms"`, `"services"`, `"users"`, `"policies"`, `"stats"`) để Sidebar tự tô xanh mục đang mở.
3. **Nạp CSS riêng (nếu cần):**
   - Phần lớn các trang CRUD/bảng dùng luôn `main.css` + `admin-layout.css` là đủ, **không cần tạo thêm file CSS**.
   - Nếu trang có giao diện đặc thù (ví dụ Lịch phòng `calendar.css`, Đặt phòng `booking.css`, Thống kê `reports.css`), tạo file trong `assets/css/pages/<ten-trang>.css` và trong Servlet set `req.setAttribute("pageCss", "<ten-trang>.css")` — header sẽ tự động nhúng thêm đúng file đó.

### B. Các lưu ý kỹ thuật BẮT BUỘC để không lỗi & không conflict
1. **Không sửa tùy tiện file dùng chung:** Không sửa `base/*`, `components/*`, `layouts/*`, `AppConstants.java`, `AuthFilter.java`, `web.xml`, `hotel_db.sql` nếu chưa trao đổi với bạn còn lại. Nếu buộc phải bổ sung, làm gọn trên 1 commit nhỏ rồi merge `main` ngay để bên kia pull về.
2. **Quy tắc viết CSS an toàn (chống vỡ giao diện trang khác):**
   - Chỉ viết class theo module/component (vd `.cal-grid`, `.booking-summary`), **tránh đặt rule rộng trực tiếp lên tag HTML** (`div`, `table`, `button`, `input`, `a`) ở file ngoài `base/`.
   - Các component có sẵn để tái sử dụng ngay: `.page-header`, `.eyebrow`, `.page-subtitle`, `.panel`, `.grid-cards`, `.card`, `.card-meta`, `.price-tag`, `.toolbar`, `.filter-form`, `.form-row`, `.table-wrap`, `.bt-table`, `.btn`, `.btn-outline`, `.btn-secondary`, `.btn-danger`, `.btn-sm`, `.badge-*`, `.error`, `.success`, `.bt-modal-backdrop` (`openModal(id)` / `closeModal(id)`), `class="boutique-select"`, `data-bt-date-input`.
3. **Quy tắc viết thuộc tính `class` trong JSP (tránh lỗi HTML Formatter):**
   - Khi chèn biểu thức Java `<%= ... %>` có chuỗi `"..."` vào thuộc tính `class` của thẻ HTML, **LUÔN dùng nháy đơn bao ngoài thuộc tính HTML**:  
     `class='sidebar-link <%= "bookings".equals(am) ? "active" : "" %>'`  
   - *Lý do:* Nếu dùng nháy kép `class="<%= "..." %>"` thì trình format HTML của IDE có thể cắt nhầm dấu `"` giữa chừng và ngắt dòng gây lỗi `String literal is not properly closed` (500 JSP).
4. **Kiểm tra quyền sở hữu dữ liệu (Data Ownership – Mục 6):**
   - Với mọi Servlet dưới `/customer/*` (xem chi tiết đơn, thanh toán cọc, hủy đơn, xem hóa đơn, đánh giá), luôn lấy `customerId` từ Session qua `AuthUtils.getSessionCustomerId(req)` và kiểm tra bản ghi có thuộc `customerId` đó hay không trước khi trả dữ liệu hoặc cập nhật DB. Không bao giờ chỉ dựa vào `id` truyền trên URL.
5. **Tài nguyên tĩnh & Cache:**
   - Mọi CSS/JS/ảnh mới đều đặt trong `src/main/webapp/assets/...` (đã mở quyền trong `AuthFilter`). Khi thay đổi CSS/JS dùng chung, có thể tăng biến `ver` trong `customer-header.jsp` / `admin-header.jsp` để trình duyệt nạp bản mới ngay.

---

## 5. Kết quả kiểm tra biên dịch

- **Biên dịch toàn bộ mã nguồn Java (`javac` JDK 25 + `Tomcat 10.1 servlet-api.jar` + `mysql-connector-j-9.7.0.jar`):**
  - Tổng số file Java: **31 file**
  - Kết quả: **Thành công (`EXIT_CODE=0`, 0 lỗi)**

---

## 6. Hướng dẫn máy thứ 2 kéo code về & bắt đầu làm song song (Bước 2)

### Thiết lập môi trường lần đầu (trên mỗi máy)
1. Mở XAMPP, bật **Apache** và **MySQL**.
2. Vào `http://localhost/phpmyadmin`, tạo/import file `database/hotel_db.sql` để có database `hotel_db` và dữ liệu mẫu.
3. Nếu XAMPP máy bạn dùng port khác `3306` hoặc có mật khẩu `root`: sao chép `src/main/java/db.properties.example` thành `src/main/java/db.properties` và sửa thông tin kết nối máy bạn.
4. Import project vào Eclipse dưới dạng **Dynamic Web Project** (JRE Java 25 / Tomcat v10.1), Add and Remove project vào Tomcat v10.1 Server rồi chạy thử `http://localhost:8080/BTnhomCNW/` và đăng nhập với `admin`, `staff1`, `khach1` (`123456`).

### Quy ước chia nhánh & tránh conflict ở Bước 2
- **Không sửa trực tiếp trên `main`.** Mỗi người tạo branch riêng theo module mình phụ trách (vd feat/booking-a1, feat/checkout-invoice):
#### Bước 2: Chia đôi 14 nghiệp vụ cho 2 người (Tách nhánh song song)

Ranh giới tự nhiên nhất trong đề tài này là **thời điểm khách bước vào quầy nhận phòng (Check-in)**. Chia theo ranh giới này giúp 2 bạn **sở hữu hoàn toàn tách biệt** các file Servlet, JSP và DAO của mình:

| Hạng mục | Người A — Tiền lưu trú, Khách hàng & Đặt phòng | Người B — Vận hành lưu trú, Thanh toán & Thống kê |
| :--- | :--- | :--- |
| **Nghiệp vụ chính** | • Đăng ký, Đăng nhập, Profile cá nhân (3.1, 3.2)<br>• Quản lý Tài khoản & Hồ sơ Khách hàng (2.4, 3.5)<br>• CRUD Loại phòng & Phòng (3.3, 3.4 danh mục)<br>• Tìm kiếm & Đề xuất phòng theo ngân sách (3.12 / B6)<br>• Đặt phòng Online & Tại quầy, giữ chỗ 15 phút (3.6)<br>• Đặt cọc 20%, Hủy phòng/Hoàn tiền, NoShow (3.6 / A1)<br>• Lịch đặt phòng dạng Calendar (3.11 / B5)<br>• Thông báo (3.10 / A4) & Đánh giá/Phản hồi (3.13 / B9) | • Nhận phòng, phân phòng thực tế, lập phiếu thuê (3.7)<br>• Đổi / Nâng cấp phòng & tính chênh lệch giá (3.7 / B7)<br>• Vệ sinh phòng & Bảo trì/Sự cố (3.4 vận hành, 3.8 / A2)<br>• Dịch vụ phát sinh CRUD + ghi nhận vào phiếu thuê (3.8 / A3)<br>• Trả phòng, lập hóa đơn & ghi nhận thanh toán tách biệt (3.8)<br>• Chương trình Khách hàng thân thiết: tích điểm, đổi điểm, thăng hạng (3.9)<br>• Cấu hình chính sách & Thống kê doanh thu/phòng/khách (2.4) |
| **DAO sở hữu** | `UserDAO`, `CustomerDAO`, `RoomTypeDAO`, `RoomDAO`, `BookingDAO`, `NotificationDAO`, `ReviewDAO` | `StayDAO`, `RoomUpgradeDAO`, `HousekeepingDAO` (`RoomMaintenanceLogDAO`), `ServiceDAO`, `StayServiceDAO`, `InvoiceDAO`, `PaymentDAO`, `LoyaltyDAO`, `PolicyDAO` (`SystemPolicyDAO`), `StatsDAO` |
| **Điểm giao tiếp (chỉ vài hàm)** | Cung cấp sẵn các hàm chuẩn để Người B gọi:<br>• `BookingDAO.updateStatus(bookingId, status)`<br>• `RoomDAO.updateStatus(roomId, status)`<br>• `NotificationDAO.create(...)` | Khi xử lý Check-in / Check-out / Nâng cấp / Thanh toán đủ thì gọi các hàm đã chốt bên Người A (và lưu dữ liệu xuống DB theo schema chung) — **không sửa file DAO của Người A**. |

*(Mẹo tiến độ: Đừng code hết 14 mục mới ghép. Chia làm 3 đợt để ghép sớm: **Đợt 1 (Luồng lõi):** Auth + CRUD Phòng/Loại phòng + Đặt phòng + Check-in/Check-out + Hóa đơn cơ bản; **Đợt 2:** Cọc/Hủy/NoShow + Dịch vụ phát sinh + Vệ sinh/Bảo trì; **Đợt 3:** Calendar + Đề xuất phòng + Upgrade + Loyalty + Thông báo + Đánh giá + Thống kê.)*
- **Không tự ý sửa file của phần người kia hoặc file dùng chung** (`AppConstants.java`, `AuthFilter.java`, `customer-header.jsp`, `admin-header.jsp`, `assets/css/base/*`, `assets/css/components/*`, `hotel_db.sql`). Nếu buộc phải bổ sung vào file chung, trao đổi trước, cập nhật gọn trên 1 commit nhỏ rồi merge `main` ngay để người kia `git pull origin main`.
- Nếu màn hình có CSS/JS phức tạp (ví dụ Lịch đặt phòng Calendar), tạo file riêng (`assets/css/pages/calendar.css`, `assets/js/calendar.js`) và truyền `req.setAttribute("pageCss", "calendar.css")` trong Servlet thay vì sửa file CSS chung.
