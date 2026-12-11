# Nguyên tắc chung cho AI khi phát triển dự án BTnhomCNW (Aurore Boutique Hotel)

Mọi thành viên (Người A & Người B) và AI hỗ trợ trong dự án này phải tuân thủ các quy tắc dưới đây trên tất cả các đợt phát triển.

## 1. Tài liệu tham chiếu bắt buộc
Trước khi code bất kỳ chức năng nào, phải đọc đúng phần liên quan trong 3 file:
1. `docs/BT Nhóm CNWeb.md` — Đặc tả nghiệp vụ chuẩn (nguồn chân lý về luồng xử lý, trạng thái, phân quyền, ràng buộc dữ liệu).
2. `docs/KE_HOACH_PHAT_TRIEN_SONG_SONG.md` — Phân chia phạm vi Người A / Người B theo 3 Đợt và các điểm giao tiếp DAO.
3. `docs/BAO_CAO_KHUNG_BUOC_1.md` — Quy chuẩn kiến trúc MVC, layout header/footer, CSS components và quy tắc tránh conflict.

## 2. Quy chuẩn kỹ thuật & Chống conflict
- **Ranh giới file:** Chỉ sửa DAO/Servlet/JSP thuộc phạm vi mình phụ trách ở Đợt đang làm. Không tự ý sửa `AppConstants.java`, `AuthFilter.java`, `database/hotel_db.sql`, `web.xml`, `assets/css/base/*`, `assets/css/components/*` nếu chưa thống nhất với thành viên còn lại.
- **Bảo mật & Phân quyền:** Kiểm tra phân quyền ở Servlet (không chỉ ẩn nút ở JSP). Mọi endpoint `/customer/*` bắt buộc kiểm tra **Data Ownership** qua `AuthUtils.getSessionCustomerId(req)`.
- **An toàn JSP:** Khi chèn biểu thức Java `<%= ... %>` có chuỗi `"..."` vào thuộc tính `class`, luôn dùng nháy đơn bao ngoài: `class='sidebar-link <%= ... %>'`.
- **Kiểm tra biên dịch:** Sau khi hoàn thành code, phải biên dịch sạch toàn bộ mã nguồn Java (`0` lỗi) trước khi báo xong.

## 3. Quy tắc BẮT BUỘC sau khi code xong mỗi Đợt (Đợt 1 / Đợt 2 / Đợt 3)
Ngay khi hoàn thành việc code (BE + FE) cho một Đợt của Người A hoặc Người B, AI **bắt buộc** thực hiện đủ 2 việc sau:

### 3.1. Đánh dấu chú thích các nghiệp vụ đã làm trong `docs/BT Nhóm CNWeb.md`
- Sử dụng mã kí hiệu theo **Đợt** và **Người phụ trách**:
  - Người A: `[Đ1-A1]`, `[Đ1-A2]`... (Đợt 1); `[Đ2-A1]`, `[Đ2-A2]`... (Đợt 2); `[Đ3-A1]`, `[Đ3-A2]`... (Đợt 3).
  - Người B: `[Đ1-B1]`, `[Đ1-B2]`... (Đợt 1); `[Đ2-B1]`, `[Đ2-B2]`... (Đợt 2); `[Đ3-B1]`, `[Đ3-B2]`... (Đợt 3).
- Đánh dấu trực tiếp đoạn văn bản tương ứng trong `docs/BT Nhóm CNWeb.md` theo đúng cú pháp:
  `[kí hiệu] {nội dung nghiệp vụ trong file nghiệp vụ}`
  - Nếu một đoạn tương ứng nhiều mã kí hiệu, gộp trong cùng ngoặc vuông: `[Đ1-B1, Đ1-B2] {nội dung...}`.
  - Tuyệt đối không xóa, rút gọn hay làm sai lệch câu chữ gốc của file đặc tả.
- **Lưu ý tránh Git conflict khi đánh dấu chung file `docs/BT Nhóm CNWeb.md`:** Người nào merge vào `main` sau phải `git pull origin main` trước rồi mới bổ sung các dấu `[Đx-B...]` / `[Đx-A...]` của mình lên trên bản mới nhất.

### 3.2. Liệt kê Checklist nghiệp vụ cần test trong câu trả lời
- In ra danh sách các nghiệp vụ cần test cho Đợt vừa hoàn thành, nhóm rõ theo từng vai trò / màn hình (`Guest`, `Customer`, `Staff`, `Admin`).
- Mỗi gạch đầu dòng gắn đúng mã `[kí hiệu]` đã đánh dấu trong `docs/BT Nhóm CNWeb.md` kèm đường dẫn/vị trí dòng đối chiếu trong file nghiệp vụ.
- Checklist phải bao gồm cả:
  1. Luồng chính (happy path),
  2. Các điều kiện biên / validation / trạng thái nghiệp vụ,
  3. Kiểm tra phân quyền (`403`) và Data Ownership (chống sửa ID trên URL).
