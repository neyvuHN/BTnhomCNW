<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Booking, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    Booking b = (Booking) request.getAttribute("booking");
    String success = (String) request.getAttribute("SUCCESS");
    String error = (String) request.getAttribute("ERROR");
    String st = b.getStatus();
    String badgeCls = "Confirmed".equals(st) || "Completed".equals(st) ? "badge-success"
            : ("Pending".equals(st) ? "badge-warning"
            : ("CheckedIn".equals(st) ? "badge-info" : "badge-danger"));
    boolean canCancel = AppConstants.BOOKING_PENDING.equals(st) || AppConstants.BOOKING_CONFIRMED.equals(st);
%>

<div class="page-header">
    <div>
        <div class="eyebrow">CHI TIẾT ĐƠN ĐẶT PHÒNG</div>
        <h2>Đơn <%= ValidationUtils.esc(b.getBookingCode()) %></h2>
        <p class="page-subtitle">Theo dõi trạng thái giữ chỗ, thông tin tiền cọc và thời gian lưu trú.</p>
    </div>
    <a class="btn btn-outline" href="<%= ctx %>/customer/bookings">&larr; Danh sách đơn</a>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div style="display: grid; grid-template-columns: 1.4fr 1fr; gap: 24px; align-items: start;">
    <div class="panel">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
            <h3 style="margin: 0;">Thông tin đặt phòng</h3>
            <span class="badge <%= badgeCls %>"><%= ValidationUtils.esc(st) %></span>
        </div>

        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 14px; font-size: 14px;">
            <div>
                <div style="color: var(--text-muted); font-size: 12px;">LOẠI PHÒNG</div>
                <strong><%= ValidationUtils.esc(b.getRoomTypeName()) %></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 12px;">SỐ LƯỢNG &amp; KHÁCH</div>
                <strong><%= b.getRoomQuantity() %> phòng · <%= b.getGuestCount() %> khách</strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 12px;">PHÒNG THỰC TẾ</div>
                <strong><%= (b.getAssignedRooms() != null && !b.getAssignedRooms().isEmpty()) ? ("Phòng " + ValidationUtils.esc(b.getAssignedRooms())) : "Phân phòng khi nhận phòng" %></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 12px;">NGÀY NHẬN PHÒNG</div>
                <strong><%= b.getCheckInDate() %></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 12px;">NGÀY TRẢ PHÒNG</div>
                <strong><%= b.getCheckOutDate() %></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 12px;">NGUỒN ĐẶT</div>
                <strong><%= ValidationUtils.esc(b.getBookingSource()) %></strong>
            </div>
            <div>
                <div style="color: var(--text-muted); font-size: 12px;">NGÀY TẠO ĐƠN</div>
                <strong><%= b.getCreatedAt() != null ? b.getCreatedAt().toString().substring(0, 16) : "—" %></strong>
            </div>
        </div>

        <% if (b.getSpecialRequests() != null && !b.getSpecialRequests().isEmpty()) { %>
            <div style="margin-top: 16px; padding-top: 12px; border-top: 1px solid var(--border-subtle);">
                <div style="color: var(--text-muted); font-size: 12px;">YÊU CẦU BỔ SUNG</div>
                <p style="margin: 4px 0 0 0;"><%= ValidationUtils.esc(b.getSpecialRequests()) %></p>
            </div>
        <% } %>

        <% if (b.getCancelReason() != null && !b.getCancelReason().isEmpty()) { %>
            <div style="margin-top: 16px; padding: 12px; background: var(--danger-bg); color: var(--danger-text); border-radius: var(--radius-sm);">
                <strong>Lý do từ chối / hủy:</strong> <%= ValidationUtils.esc(b.getCancelReason()) %>
            </div>
        <% } %>
    </div>

    <div class="panel">
        <div class="eyebrow">CHI PHÍ &amp; ĐẶT CỌC</div>
        <h3 style="margin-bottom: 14px;">Thanh toán dự kiến</h3>
        <div style="display: flex; flex-direction: column; gap: 10px; font-size: 14px;">
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Tổng tiền phòng dự kiến</span>
                <strong><%= String.format("%,.0f", b.getEstimatedTotal()) %>₫</strong>
            </div>
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Tiền cọc yêu cầu (20%)</span>
                <strong><%= String.format("%,.0f", b.getRequiredDeposit()) %>₫</strong>
            </div>
            <div style="display:flex; justify-content:space-between;">
                <span style="color: var(--text-secondary);">Tiền cọc đã thanh toán</span>
                <strong><%= String.format("%,.0f", b.getPaidDeposit()) %>₫</strong>
            </div>
            <% if (AppConstants.BOOKING_PENDING.equals(st) && b.getHoldExpiresAt() != null) { %>
                <div style="padding: 10px; background: var(--warning-bg); color: var(--warning-text); border-radius: var(--radius-sm); font-size: 13px;">
                    Đơn đang tạm giữ chỗ 15 phút đến <strong><%= b.getHoldExpiresAt().toString().substring(0, 19) %></strong>.
                    Sau thời điểm này nếu chưa được xác nhận, đơn sẽ tự chuyển sang Expired.
                </div>
            <% } %>
            <% if (AppConstants.BOOKING_CONFIRMED.equals(st) && b.getDepositDueAt() != null && b.getPaidDeposit() < b.getRequiredDeposit()) { %>
                <div style="padding: 10px; background: var(--info-bg); color: var(--info-text); border-radius: var(--radius-sm); font-size: 13px;">
                    Đơn đã được xác nhận. Hạn thanh toán cọc: <strong><%= b.getDepositDueAt().toString().substring(0, 19) %></strong>.
                </div>
            <% } %>
        </div>

        <% if (canCancel) { %>
            <hr style="border:none; border-top:1px solid var(--border-subtle); margin: 16px 0;">
            <form action="<%= ctx %>/customer/bookings" method="post"
                  onsubmit="return confirm('Xác nhận hủy đơn <%= ValidationUtils.esc(b.getBookingCode()) %>?');">
                <input type="hidden" name="action" value="cancel">
                <input type="hidden" name="bookingId" value="<%= b.getBookingId() %>">
                <div class="form-row">
                    <label for="cancelReason">Lý do hủy đơn</label>
                    <input id="cancelReason" type="text" name="cancelReason" placeholder="Thay đổi lịch trình...">
                </div>
                <button type="submit" class="btn btn-danger btn-sm">Yêu cầu hủy đơn</button>
            </form>
        <% } %>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
