<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Notification, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    int unreadCount = request.getAttribute("unreadCount") != null ? (Integer) request.getAttribute("unreadCount") : 0;
    int totalCount = request.getAttribute("totalCount") != null ? (Integer) request.getAttribute("totalCount") : 0;
    String selectedType = (String) request.getAttribute("selectedType");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    if (selectedType == null) selectedType = "";
    if (selectedStatus == null) selectedStatus = "";

    String success = (String) request.getAttribute("SUCCESS");
    String error = (String) request.getAttribute("ERROR");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">HỘP THƯ THÔNG BÁO NỘI BỘ</div>
        <h2>Thông báo của tôi</h2>
        <p class="page-subtitle">Cập nhật kịp thời trạng thái đơn đặt phòng, đặt cọc 20%, nhắc lịch nhận phòng, hoàn tiền hủy phòng và ưu đãi thành viên.</p>
    </div>
    <% if (unreadCount > 0) { %>
        <form action="<%= ctx %>/customer/notifications" method="post" style="margin: 0;">
            <input type="hidden" name="action" value="markAllRead">
            <button type="submit" class="btn btn-outline">Đánh dấu tất cả đã đọc (<%= unreadCount %>)</button>
        </form>
    <% } %>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 16px; margin-bottom: 20px;">
    <div class="panel" style="margin-bottom: 0; padding: 16px 20px;">
        <div class="eyebrow">TỔNG THÔNG BÁO</div>
        <div style="font-size: 26px; font-weight: 700; color: var(--text-primary);"><%= totalCount %></div>
    </div>
    <div class="panel" style="margin-bottom: 0; padding: 16px 20px;">
        <div class="eyebrow">CHƯA ĐỌC</div>
        <div style="font-size: 26px; font-weight: 700; color: var(--accent-primary);"><%= unreadCount %></div>
    </div>
    <div class="panel" style="margin-bottom: 0; padding: 16px 20px;">
        <div class="eyebrow">ĐÃ ĐỌC</div>
        <div style="font-size: 26px; font-weight: 700; color: var(--success-text);"><%= Math.max(0, totalCount - unreadCount) %></div>
    </div>
</div>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/customer/notifications" method="get">
            <select name="type">
                <option value="">Tất cả loại thông báo</option>
                <option value="<%= AppConstants.NOTIF_BOOKING %>" <%= AppConstants.NOTIF_BOOKING.equals(selectedType) ? "selected" : "" %>>Đặt phòng (Booking)</option>
                <option value="<%= AppConstants.NOTIF_DEPOSIT %>" <%= AppConstants.NOTIF_DEPOSIT.equals(selectedType) ? "selected" : "" %>>Đặt cọc (Deposit)</option>
                <option value="<%= AppConstants.NOTIF_CHECKIN %>" <%= AppConstants.NOTIF_CHECKIN.equals(selectedType) ? "selected" : "" %>>Nhận phòng (CheckIn)</option>
                <option value="<%= AppConstants.NOTIF_CANCELLATION %>" <%= AppConstants.NOTIF_CANCELLATION.equals(selectedType) ? "selected" : "" %>>Hủy &amp; Hoàn tiền (Cancellation)</option>
                <option value="<%= AppConstants.NOTIF_LOYALTY %>" <%= AppConstants.NOTIF_LOYALTY.equals(selectedType) ? "selected" : "" %>>Thành viên (Loyalty)</option>
                <option value="<%= AppConstants.NOTIF_SYSTEM %>" <%= AppConstants.NOTIF_SYSTEM.equals(selectedType) ? "selected" : "" %>>Hệ thống (System)</option>
            </select>
            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="unread" <%= "unread".equals(selectedStatus) ? "selected" : "" %>>Chưa đọc</option>
                <option value="read" <%= "read".equals(selectedStatus) ? "selected" : "" %>>Đã đọc</option>
            </select>
            <button type="submit" class="btn btn-sm">Lọc</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/customer/notifications">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">
            Hiển thị: <strong><%= notifications != null ? notifications.size() : 0 %></strong> thông báo
        </div>
    </div>

    <% if (notifications != null && !notifications.isEmpty()) { %>
        <div style="display: flex; flex-direction: column; gap: 12px;">
            <% for (Notification n : notifications) {
                String type = n.getNotificationType();
                String typeLabel;
                String typeBadge;
                if (AppConstants.NOTIF_BOOKING.equals(type)) {
                    typeLabel = "Đặt phòng";
                    typeBadge = "badge-info";
                } else if (AppConstants.NOTIF_DEPOSIT.equals(type)) {
                    typeLabel = "Đặt cọc";
                    typeBadge = "badge-warning";
                } else if (AppConstants.NOTIF_CHECKIN.equals(type)) {
                    typeLabel = "Nhận phòng";
                    typeBadge = "badge-success";
                } else if (AppConstants.NOTIF_CANCELLATION.equals(type)) {
                    typeLabel = "Hủy & Hoàn tiền";
                    typeBadge = "badge-danger";
                } else if (AppConstants.NOTIF_LOYALTY.equals(type)) {
                    typeLabel = "Thành viên";
                    typeBadge = "badge-success";
                } else {
                    typeLabel = "Hệ thống";
                    typeBadge = "";
                }
                boolean unread = !n.isRead();
                String boxBg = unread ? "var(--bg-warm-tint)" : "var(--bg-surface)";
                String boxBorder = unread ? "1px solid var(--accent-primary)" : "1px solid var(--border-subtle)";
            %>
                <div style='padding: 16px 18px; border-radius: var(--radius-md); background: <%= boxBg %>; border: <%= boxBorder %>; display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; flex-wrap: wrap;'>
                    <div style="flex: 1; min-width: 260px;">
                        <div style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap; margin-bottom: 6px;">
                            <span class='badge <%= typeBadge %>'><%= typeLabel %></span>
                            <% if (unread) { %>
                                <span class="badge badge-warning">Mới</span>
                            <% } else { %>
                                <span style="font-size: 11.5px; color: var(--text-muted);">Đã đọc</span>
                            <% } %>
                            <span style="font-size: 12px; color: var(--text-muted);">
                                <%= n.getCreatedAt() != null ? n.getCreatedAt().toString().substring(0, 16) : "" %>
                            </span>
                        </div>
                        <h4 style="margin: 0 0 6px 0; font-size: 15.5px; color: var(--text-primary);">
                            <%= ValidationUtils.esc(n.getTitle()) %>
                        </h4>
                        <p style="margin: 0; font-size: 13.5px; color: var(--text-secondary); line-height: 1.55;">
                            <%= ValidationUtils.esc(n.getContent()) %>
                        </p>
                    </div>
                    <div style="display: flex; gap: 8px; align-items: center; flex-shrink: 0;">
                        <% if (n.getRelatedBookingId() != null) { %>
                            <a class="btn btn-outline btn-sm"
                               href="<%= ctx %>/customer/bookings?action=detail&id=<%= n.getRelatedBookingId() %>">
                                Xem đơn
                            </a>
                        <% } %>
                        <% if (unread) { %>
                            <form action="<%= ctx %>/customer/notifications" method="post" style="margin: 0;">
                                <input type="hidden" name="action" value="markRead">
                                <input type="hidden" name="notificationId" value="<%= n.getNotificationId() %>">
                                <button type="submit" class="btn btn-sm">Đánh dấu đã đọc</button>
                            </form>
                        <% } %>
                    </div>
                </div>
            <% } %>
        </div>
    <% } else { %>
        <div style="text-align: center; padding: 32px 16px; color: var(--text-muted);">
            Không có thông báo nào phù hợp với bộ lọc hiện tại.
        </div>
    <% } %>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
