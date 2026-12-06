<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<div class="page-header">
    <div>
        <div class="eyebrow">CỔNG QUẢN TRỊ HỆ THỐNG</div>
        <h2>Quản trị toàn diện Aurore</h2>
        <p class="page-subtitle">Quản lý danh mục phòng, dịch vụ, tài khoản phân quyền, chính sách vận hành và thống kê doanh thu.</p>
    </div>
    <a class="btn" href="<%= request.getContextPath() %>/staff/dashboard">Chuyển sang Vận hành (Staff)</a>
</div>

<div class="grid-cards">
    <div class="card">
        <div>
            <div class="card-meta">CƠ SỞ LƯU TRÚ</div>
            <h3>Loại phòng &amp; Phòng</h3>
            <p>Thêm, cập nhật, ngừng kinh doanh loại phòng và phòng khách sạn (chỉ Admin có quyền CRUD cơ bản).</p>
        </div>
        <div style="display: flex; gap: 8px;">
            <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/admin/room-types">Loại phòng</a>
            <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/admin/rooms">Phòng</a>
        </div>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">DỊCH VỤ &amp; TÀI KHOẢN</div>
            <h3>Dịch vụ &amp; Phân quyền</h3>
            <p>Quản lý danh mục dịch vụ phát sinh, đơn giá và tài khoản Customer / Staff / Admin.</p>
        </div>
        <div style="display: flex; gap: 8px;">
            <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/admin/services">Dịch vụ</a>
            <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/admin/users">Tài khoản</a>
        </div>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">QUY TẮC VẬN HÀNH</div>
            <h3>Chính sách &amp; Loyalty</h3>
            <p>Thiết lập giữ đơn 15 phút, cọc 20%, mức hoàn hủy, quy tắc tích điểm, đổi điểm và thăng hạng.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/admin/policies">Cấu hình chính sách</a>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">BÁO CÁO TỔNG HỢP</div>
            <h3>Thống kê hệ thống</h3>
            <p>Theo dõi tình trạng phòng, lượt đặt phòng, lưu trú, doanh thu, dịch vụ và phân bố hạng thành viên.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/admin/stats">Xem thống kê</a>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
