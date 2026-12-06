<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<div class="page-header">
    <div>
        <div class="eyebrow">CỔNG LỄ TÂN &amp; VẬN HÀNH</div>
        <h2>Điều hành hoạt động khách sạn</h2>
        <p class="page-subtitle">Tiếp nhận đơn đặt phòng, phân công phòng, làm thủ tục Check-in / Check-out, dịch vụ và buồng phòng.</p>
    </div>
    <a class="btn" href="<%= request.getContextPath() %>/staff/calendar">Mở lịch phòng Calendar</a>
</div>

<div class="grid-cards">
    <div class="card">
        <div>
            <div class="card-meta">ĐẶT PHÒNG &amp; CỌC</div>
            <h3>Xử lý Đơn đặt phòng</h3>
            <p>Duyệt / từ chối đơn online, tạo đơn cho khách tại quầy, ghi nhận tiền cọc 20%, xử lý hủy &amp; NoShow.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/staff/bookings">Quản lý đơn</a>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">NHẬN PHÒNG &amp; LƯU TRÚ</div>
            <h3>Thuê – Trả &amp; Nâng cấp</h3>
            <p>Phân phòng thực tế, lập phiếu thuê, ghi nhận dịch vụ phát sinh, đổi/nâng cấp phòng, trả phòng &amp; lập hóa đơn.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/staff/stays">Quản lý lưu trú</a>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">BUỒNG PHÒNG</div>
            <h3>Vệ sinh &amp; Bảo trì</h3>
            <p>Tiếp nhận phòng Cleaning sau khi trả phòng, báo sự cố Maintenance và mở lại trạng thái Available.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/staff/housekeeping">Cập nhật buồng phòng</a>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">HỒ SƠ LƯU TRÚ</div>
            <h3>Khách hàng &amp; Thành viên</h3>
            <p>Tìm kiếm hồ sơ khách hàng, tạo hồ sơ khách tại quầy và tra cứu hạng thành viên áp dụng ưu đãi.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/staff/customers">Tra cứu khách hàng</a>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
