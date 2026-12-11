<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Locale, model.Review, model.Room, model.RoomType, model.User, utils.AuthUtils, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    User loginUser = AuthUtils.getLoginUser(request);
    boolean isCustomer = AuthUtils.isCustomer(loginUser);
    boolean isStaffOrAdmin = AuthUtils.isStaffOrAdmin(loginUser);

    RoomType rt = (RoomType) request.getAttribute("roomType");
    List<Room> rooms = (List<Room>) request.getAttribute("rooms");
    List<Review> reviews = (List<Review>) request.getAttribute("reviews");
    String checkIn = (String) request.getAttribute("checkIn");
    String checkOut = (String) request.getAttribute("checkOut");
    long nights = request.getAttribute("nights") != null ? (Long) request.getAttribute("nights") : 1L;
    int guests = (Integer) request.getAttribute("guests");
    int roomQty = (Integer) request.getAttribute("roomQty");
    String dateError = (String) request.getAttribute("dateError");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">CHI TIẾT HẠNG PHÒNG · <%= ValidationUtils.esc(rt.getTypeCode()) %></div>
        <h2><%= ValidationUtils.esc(rt.getTypeName()) %></h2>
        <p class="page-subtitle">
            Sức chứa tiêu chuẩn <strong><%= rt.getStandardCapacity() %> khách/phòng</strong> ·
            Giá niêm yết <strong><%= String.format("%,.0f", rt.getBasePrice()) %>₫ / đêm</strong>
        </p>
    </div>
    <a class="btn btn-outline" href="<%= ctx %>/rooms?checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&guests=<%= guests %>&roomQty=<%= roomQty %>">&larr; Quay lại danh sách</a>
</div>

<% if (dateError != null) { %>
    <div class="error"><%= ValidationUtils.esc(dateError) %></div>
<% } %>

<div class="split-detail-grid">
    <div class="panel">
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:8px; margin-bottom:12px;">
            <div>
                <% if (rt.getReviewCount() > 0) { %>
                    <span style="color:#C98A1A; font-weight:700; font-size:15px;">&#9733; <%= String.format(Locale.US, "%.1f", rt.getAverageRating()) %> / 5.0</span>
                    <span style="color:var(--text-muted); font-size:13px;">(<%= rt.getReviewCount() %> đánh giá)</span>
                <% } else { %>
                    <span style="color:var(--text-muted); font-size:13px;">Chưa có đánh giá</span>
                <% } %>
            </div>
            <span class='badge <%= rt.getAvailableCount() >= roomQty ? "badge-success" : "badge-warning" %>'>
                Còn <%= rt.getAvailableCount() %> phòng khả dụng (<%= checkIn %> &rarr; <%= checkOut %>)
            </span>
        </div>

        <p style="font-size:14.5px; line-height:1.65; color:var(--text-secondary);">
            <%= rt.getDescription() != null ? ValidationUtils.esc(rt.getDescription()) : "Hạng phòng thiết kế tinh tế, đầy đủ tiện nghi nghỉ dưỡng tiêu chuẩn." %>
        </p>

        <% if (rt.getAmenities() != null && !rt.getAmenities().isEmpty()) { %>
            <div style="margin-top:14px;">
                <div class="eyebrow" style="margin-bottom:8px;">TIỆN NGHI TRONG PHÒNG</div>
                <div style="display:flex; flex-wrap:wrap; gap:6px;">
                    <% for (String am : rt.getAmenities().split(",")) {
                        String t = am.trim();
                        if (t.isEmpty()) continue; %>
                        <span class="badge"><%= ValidationUtils.esc(t) %></span>
                    <% } %>
                </div>
            </div>
        <% } %>

        <hr style="border:none; border-top:1px solid var(--border-subtle); margin:18px 0;">

        <div class="eyebrow" style="margin-bottom:8px;">DANH SÁCH PHÒNG THUỘC HẠNG NÀY (<%= rooms != null ? rooms.size() : 0 %>)</div>
        <div class="table-wrap">
            <table class="bt-table">
                <thead>
                    <tr>
                        <th>Số phòng</th>
                        <th>Tầng</th>
                        <th>Sức chứa</th>
                        <th>Giá / đêm</th>
                        <th>Tình trạng</th>
                    </tr>
                </thead>
                <tbody>
                <% if (rooms != null && !rooms.isEmpty()) {
                    for (Room r : rooms) {
                        String st = r.getStatus();
                        String cls = "Available".equals(st) ? "badge-success" : ("Occupied".equals(st) ? "badge-info" : ("Cleaning".equals(st) ? "badge-warning" : "badge-danger"));
                %>
                    <tr>
                        <td><strong><%= ValidationUtils.esc(r.getRoomNumber()) %></strong></td>
                        <td>Tầng <%= r.getFloor() %></td>
                        <td><%= r.getCapacity() %> khách</td>
                        <td><%= String.format("%,.0f", r.getPricePerNight()) %>₫</td>
                        <td><span class="badge <%= cls %>"><%= ValidationUtils.esc(st) %></span></td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; color:var(--text-muted);">Chưa có phòng nào thuộc hạng này.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>

    <div class="panel">
        <div class="eyebrow">ĐẶT PHÒNG THEO HẠNG</div>
        <h3 style="margin-bottom:12px;">Kiểm tra lịch &amp; Đặt ngay</h3>
        <form action="<%= ctx %>/room-detail" method="get" style="margin-bottom:16px;">
            <input type="hidden" name="id" value="<%= rt.getRoomTypeId() %>">
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:10px;">
                <div class="form-row">
                    <label>Ngày nhận</label>
                    <input type="date" name="checkIn" value="<%= checkIn %>" required>
                </div>
                <div class="form-row">
                    <label>Ngày trả</label>
                    <input type="date" name="checkOut" value="<%= checkOut %>" required>
                </div>
            </div>
            <div style="display:grid; grid-template-columns:1fr 1fr; gap:10px;">
                <div class="form-row">
                    <label>Số phòng</label>
                    <input type="number" name="roomQty" min="1" max="20" value="<%= roomQty %>" required>
                </div>
                <div class="form-row">
                    <label>Số khách</label>
                    <input type="number" name="guests" min="1" max="50" value="<%= guests %>" required>
                </div>
            </div>
            <button type="submit" class="btn btn-outline btn-sm" style="width:100%;">Cập nhật kiểm tra phòng trống</button>
        </form>

        <div style="padding:12px; background:var(--bg-warm-tint); border-radius:var(--radius-sm); margin-bottom:14px; font-size:13.5px;">
            <div style="display:flex; justify-content:space-between; margin-bottom:6px;">
                <span>Tạm tính (<%= nights %> đêm &times; <%= roomQty %> phòng):</span>
                <strong style="color:var(--accent-primary);"><%= String.format("%,.0f", rt.getBasePrice() * nights * roomQty) %>₫</strong>
            </div>
            <div style="font-size:12px; color:var(--text-muted);">
                Khách sạn sẽ phân công số phòng thực tế khi xác nhận hoặc làm thủ tục nhận phòng.
            </div>
        </div>

        <% if (isCustomer) { %>
            <% if (rt.getAvailableCount() >= roomQty) { %>
                <a class="btn" style="width:100%; text-align:center;"
                   href="<%= ctx %>/customer/bookings?action=new&roomTypeId=<%= rt.getRoomTypeId() %>&checkIn=<%= checkIn %>&checkOut=<%= checkOut %>&roomQty=<%= roomQty %>&guests=<%= guests %>">
                    Đặt hạng phòng này ngay
                </a>
            <% } else { %>
                <div class="error" style="margin-bottom:0;">Không đủ <%= roomQty %> phòng trống trong khoảng ngày đã chọn.</div>
            <% } %>
        <% } else if (isStaffOrAdmin) { %>
            <a class="btn btn-secondary" style="width:100%; text-align:center;" href="<%= ctx %>/staff/bookings?action=walkin">
                Tạo đơn tại quầy (Cổng Lễ tân)
            </a>
        <% } else { %>
            <a class="btn" style="width:100%; text-align:center;" href="<%= ctx %>/login">
                Đăng nhập tài khoản Customer để đặt phòng
            </a>
        <% } %>
    </div>
</div>

<div class="panel" style="margin-top:20px;">
    <div class="eyebrow">ĐÁNH GIÁ TỪ KHÁCH HÀNG</div>
    <h3 style="margin-bottom:14px;">Phản hồi thực tế sau lưu trú (<%= reviews != null ? reviews.size() : 0 %>)</h3>
    <% if (reviews != null && !reviews.isEmpty()) {
        for (Review rv : reviews) { %>
        <div style="padding:12px 0; border-bottom:1px solid var(--border-subtle);">
            <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-bottom:4px;">
                <strong><%= ValidationUtils.esc(rv.getCustomerName()) %> · Phòng <%= ValidationUtils.esc(rv.getRoomNumber()) %></strong>
                <span style="color:#C98A1A; font-weight:700;"><%= rv.getRating() %> / 5 &#9733;</span>
            </div>
            <div style="font-size:13.5px; color:var(--text-primary);"><%= ValidationUtils.esc(rv.getComment()) %></div>
            <% if (rv.getStaffReply() != null && !rv.getStaffReply().trim().isEmpty()) { %>
                <div style="margin-top:8px; padding:8px 12px; background:var(--bg-warm-tint); border-left:3px solid var(--accent-primary); font-size:13px;">
                    <strong>Phản hồi từ khách sạn:</strong> <%= ValidationUtils.esc(rv.getStaffReply()) %>
                </div>
            <% } %>
        </div>
    <%  }
       } else { %>
        <p style="margin:0; color:var(--text-muted);">Chưa có đánh giá hiển thị cho hạng phòng này.</p>
    <% } %>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
