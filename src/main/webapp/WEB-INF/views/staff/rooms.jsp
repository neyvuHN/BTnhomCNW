<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Room, model.RoomType, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Room> rooms = (List<Room>) request.getAttribute("rooms");
    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    Integer selectedRoomTypeId = (Integer) request.getAttribute("selectedRoomTypeId");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">TRA CỨU &amp; VẬN HÀNH LỄ TÂN</div>
        <h2>Tra cứu Phòng &amp; Tình trạng</h2>
        <p class="page-subtitle">Xem danh sách phòng, loại phòng và cập nhật tình trạng vận hành (Available / Cleaning / Maintenance).</p>
    </div>
    <div style="display: flex; gap: 8px; flex-wrap: wrap;">
        <span class="badge badge-success">Available: <%= request.getAttribute("countAvailable") %></span>
        <span class="badge badge-info">Occupied: <%= request.getAttribute("countOccupied") %></span>
        <span class="badge badge-warning">Cleaning: <%= request.getAttribute("countCleaning") %></span>
        <span class="badge badge-danger">Maintenance: <%= request.getAttribute("countMaintenance") %></span>
    </div>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/staff/rooms" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Tìm số phòng, loại phòng..." style="min-width: 220px;">
            <select name="roomTypeId">
                <option value="">Tất cả loại phòng</option>
                <% if (roomTypes != null) {
                    for (RoomType rt : roomTypes) {
                        boolean sel = selectedRoomTypeId != null && selectedRoomTypeId.intValue() == rt.getRoomTypeId(); %>
                        <option value="<%= rt.getRoomTypeId() %>" <%= sel ? "selected" : "" %>><%= ValidationUtils.esc(rt.getTypeCode()) %> — <%= ValidationUtils.esc(rt.getTypeName()) %></option>
                <%  }
                   } %>
            </select>
            <select name="status">
                <option value="">Tất cả tình trạng</option>
                <option value="Available" <%= "Available".equals(selectedStatus) ? "selected" : "" %>>Available (Trống)</option>
                <option value="Occupied" <%= "Occupied".equals(selectedStatus) ? "selected" : "" %>>Occupied (Đang thuê)</option>
                <option value="Cleaning" <%= "Cleaning".equals(selectedStatus) ? "selected" : "" %>>Cleaning (Đang dọn)</option>
                <option value="Maintenance" <%= "Maintenance".equals(selectedStatus) ? "selected" : "" %>>Maintenance (Bảo trì)</option>
            </select>
            <button type="submit" class="btn btn-sm">Tìm kiếm</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/rooms">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Hiển thị: <strong><%= rooms != null ? rooms.size() : 0 %></strong> phòng</div>
    </div>

    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Số phòng</th>
                    <th>Loại phòng</th>
                    <th>Tầng</th>
                    <th>Sức chứa</th>
                    <th>Giá / đêm</th>
                    <th>Tình trạng</th>
                    <th>Cập nhật trạng thái vận hành</th>
                </tr>
            </thead>
            <tbody>
            <% if (rooms != null && !rooms.isEmpty()) {
                for (Room r : rooms) {
                    String st = r.getStatus();
                    String badgeCls = "Available".equals(st) ? "badge-success"
                            : ("Occupied".equals(st) ? "badge-info"
                            : ("Cleaning".equals(st) ? "badge-warning" : "badge-danger"));
            %>
                <tr>
                    <td>
                        <strong><%= ValidationUtils.esc(r.getRoomNumber()) %></strong>
                        <% if (r.getDescription() != null && !r.getDescription().isEmpty()) { %>
                            <div style="font-size: 12px; color: var(--text-muted);"><%= ValidationUtils.esc(r.getDescription()) %></div>
                        <% } %>
                    </td>
                    <td><%= ValidationUtils.esc(r.getRoomTypeCode()) %> — <%= ValidationUtils.esc(r.getRoomTypeName()) %></td>
                    <td>Tầng <%= r.getFloor() %></td>
                    <td><%= r.getCapacity() %> khách</td>
                    <td><strong><%= String.format("%,.0f", r.getPricePerNight()) %>₫</strong></td>
                    <td><span class="badge <%= badgeCls %>"><%= ValidationUtils.esc(st) %></span></td>
                    <td>
                        <% if (AppConstants.ROOM_OCCUPIED.equals(st)) { %>
                            <span style="font-size: 12.5px; color: var(--text-muted);">Đang thuê (chờ trả phòng)</span>
                        <% } else { %>
                            <form action="<%= ctx %>/staff/rooms" method="post" style="display:flex; gap:6px; align-items:center;">
                                <input type="hidden" name="action" value="updateStatus">
                                <input type="hidden" name="roomId" value="<%= r.getRoomId() %>">
                                <select name="status" style="padding: 5px 8px; font-size: 13px;">
                                    <option value="Available" <%= "Available".equals(st) ? "selected" : "" %>>Available</option>
                                    <option value="Cleaning" <%= "Cleaning".equals(st) ? "selected" : "" %>>Cleaning</option>
                                    <option value="Maintenance" <%= "Maintenance".equals(st) ? "selected" : "" %>>Maintenance</option>
                                </select>
                                <button type="submit" class="btn btn-outline btn-sm">Cập nhật</button>
                            </form>
                        <% } %>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">Không có phòng phù hợp.</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<% if (roomTypes != null && !roomTypes.isEmpty()) { %>
<div class="panel">
    <div class="eyebrow">DANH MỤC HẠNG PHÒNG ĐANG PHỤC VỤ</div>
    <h3 style="margin-bottom: 12px;">Bảng giá &amp; Tiêu chuẩn loại phòng</h3>
    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Mã</th>
                    <th>Loại phòng</th>
                    <th>Sức chứa</th>
                    <th>Giá cơ bản</th>
                    <th>Tiện nghi</th>
                </tr>
            </thead>
            <tbody>
            <% for (RoomType rt : roomTypes) { %>
                <tr>
                    <td><strong><%= ValidationUtils.esc(rt.getTypeCode()) %></strong></td>
                    <td><%= ValidationUtils.esc(rt.getTypeName()) %></td>
                    <td><%= rt.getStandardCapacity() %> khách</td>
                    <td><%= String.format("%,.0f", rt.getBasePrice()) %>₫ / đêm</td>
                    <td style="font-size: 12.5px; color: var(--text-secondary);"><%= rt.getAmenities() != null ? ValidationUtils.esc(rt.getAmenities()) : "—" %></td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>
<% } %>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
