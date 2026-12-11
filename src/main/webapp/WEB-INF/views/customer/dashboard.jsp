<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<div class="page-header">
    <div>
        <div class="eyebrow">CỔNG KHÁCH HÀNG</div>
        <h2>Không gian lưu trú của bạn</h2>
        <p class="page-subtitle">Theo dõi đơn đặt phòng, tiền cọc, hóa đơn, điểm thành viên và đánh giá sau lưu trú.</p>
    </div>
    <a class="btn" href="<%= request.getContextPath() %>/rooms">Tìm &amp; Đặt phòng mới</a>
</div>

<div class="grid-cards">
    <div class="card">
        <div>
            <div class="card-meta">ĐẶT PHÒNG TRỰC TUYẾN</div>
            <h3>Đơn đặt phòng của tôi</h3>
            <p>Xem trạng thái đơn (Pending 15 phút, Confirmed, CheckedIn), thanh toán cọc 20% hoặc yêu cầu hủy phòng.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/customer/bookings">Mở danh sách đơn</a>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">THANH TOÁN &amp; DỊCH VỤ</div>
            <h3>Hóa đơn &amp; Giao dịch</h3>
            <p>Kiểm tra tiền phòng, dịch vụ phát sinh, tiền cọc đã trừ, hoàn tiền và lịch sử giao dịch.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/customer/invoices">Xem hóa đơn</a>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">KHÁCH HÀNG THÂN THIẾT</div>
            <h3>Hạng &amp; Điểm thưởng</h3>
            <p>Theo dõi hạng Member / Silver / Gold / Platinum, chi tiêu tích lũy trong năm và quy đổi điểm giảm giá.</p>
        </div>
        <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/customer/loyalty">Xem ưu đãi</a>
    </div>
    <div class="card">
        <div>
            <div class="card-meta">CẬP NHẬT &amp; PHẢN HỒI</div>
            <h3>
                Thông báo &amp; Đánh giá
                <% Integer unreadObj = (Integer) request.getAttribute("unreadNotifications");
                   if (unreadObj != null && unreadObj > 0) { %>
                    <span class="badge badge-warning" style="margin-left: 6px; vertical-align: middle;"><%= unreadObj %> mới</span>
                <% } %>
            </h3>
            <p>Nhận thông báo về hạn đặt cọc, xác nhận đơn và gửi đánh giá dịch vụ sau khi hoàn tất lưu trú.</p>
        </div>
        <div style="display: flex; gap: 8px; flex-wrap: wrap;">
            <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/customer/notifications">Xem thông báo</a>
            <a class="btn btn-outline btn-sm" href="<%= request.getContextPath() %>/customer/reviews">Đánh giá lưu trú</a>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
