<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Room, model.RoomMaintenanceLog, model.RoomType, model.Stay, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Room> rooms = (List<Room>) request.getAttribute("rooms");
    List<RoomType> allRoomTypes = (List<RoomType>) request.getAttribute("allRoomTypes");
    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    Integer selectedRoomTypeId = (Integer) request.getAttribute("selectedRoomTypeId");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    Integer minCapacity = (Integer) request.getAttribute("minCapacity");
    String checkIn = ValidationUtils.esc((String) request.getAttribute("checkIn"));
    String checkOut = ValidationUtils.esc((String) request.getAttribute("checkOut"));
    String typeKeyword = ValidationUtils.esc((String) request.getAttribute("typeKeyword"));
    Room detailRoom = (Room) request.getAttribute("detailRoom");
    List<Stay> detailStays = (List<Stay>) request.getAttribute("detailStays");
    List<RoomMaintenanceLog> detailLogs = (List<RoomMaintenanceLog>) request.getAttribute("detailLogs");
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
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Mã phòng, số phòng, loại..." style="min-width: 170px;">
            <select name="roomTypeId">
                <option value="">Tất cả loại phòng</option>
                <% if (allRoomTypes != null) {
                    for (RoomType rt : allRoomTypes) {
                        boolean sel = selectedRoomTypeId != null && selectedRoomTypeId.intValue() == rt.getRoomTypeId(); %>
                        <option value="<%= rt.getRoomTypeId() %>" <%= sel ? "selected" : "" %>><%= ValidationUtils.esc(rt.getTypeCode()) %> — <%= ValidationUtils.esc(rt.getTypeName()) %></option>
                <%  }
                   } %>
            </select>
            <input type="number" name="minCapacity" value='<%= minCapacity != null ? minCapacity : "" %>' min="1" placeholder="Sức chứa &ge;" style="width: 110px;">
            <select name="status">
                <option value="">Tất cả tình trạng</option>
                <option value="Available" <%= "Available".equals(selectedStatus) ? "selected" : "" %>>Available (Trống)</option>
                <option value="Occupied" <%= "Occupied".equals(selectedStatus) ? "selected" : "" %>>Occupied (Đang thuê)</option>
                <option value="Cleaning" <%= "Cleaning".equals(selectedStatus) ? "selected" : "" %>>Cleaning (Đang dọn)</option>
                <option value="Maintenance" <%= "Maintenance".equals(selectedStatus) ? "selected" : "" %>>Maintenance (Bảo trì)</option>
            </select>
            <input type="date" name="checkIn" value="<%= checkIn %>" title="Khả dụng từ ngày">
            <input type="date" name="checkOut" value="<%= checkOut %>" title="Khả dụng đến ngày">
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
                        <strong>#<%= r.getRoomId() %> · <%= ValidationUtils.esc(r.getRoomNumber()) %></strong>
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
                        <div style="display:flex; gap:6px; align-items:center; flex-wrap:wrap;">
                        <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/rooms?detailId=<%= r.getRoomId() %>">Chi tiết</a>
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
                        </div>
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

<div class="panel">
    <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px; margin-bottom:12px;">
        <div>
            <div class="eyebrow">DANH MỤC HẠNG PHÒNG ĐANG PHỤC VỤ</div>
            <h3 style="margin:0;">Bảng giá &amp; Tiêu chuẩn loại phòng</h3>
        </div>
        <form class="filter-form" action="<%= ctx %>/staff/rooms" method="get">
            <input type="hidden" name="keyword" value="<%= keyword %>">
            <input type="hidden" name="roomTypeId" value="<%= selectedRoomTypeId != null ? selectedRoomTypeId : "" %>">
            <input type="hidden" name="status" value="<%= ValidationUtils.esc(selectedStatus) %>">
            <input type="hidden" name="minCapacity" value="<%= minCapacity != null ? minCapacity : "" %>">
            <input type="hidden" name="checkIn" value="<%= ValidationUtils.esc(checkIn) %>">
            <input type="hidden" name="checkOut" value="<%= ValidationUtils.esc(checkOut) %>">
            <input type="text" name="typeKeyword" value="<%= typeKeyword %>" placeholder="Tìm mã hoặc tên loại phòng..." style="min-width: 220px;">
            <button type="submit" class="btn btn-sm">Tìm loại phòng</button>
            <% if (!typeKeyword.isEmpty()) { %>
                <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/rooms">Xóa lọc</a>
            <% } %>
        </form>
    </div>
    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Mã</th>
                    <th>Loại phòng</th>
                    <th>Sức chứa</th>
                    <th>Giá cơ bản</th>
                    <th>Tiện nghi</th>
                    <th>Mô tả</th>
                </tr>
            </thead>
            <tbody>
            <% if (roomTypes != null && !roomTypes.isEmpty()) {
                for (RoomType rt : roomTypes) { %>
                <tr>
                    <td><strong><%= ValidationUtils.esc(rt.getTypeCode()) %></strong></td>
                    <td><%= ValidationUtils.esc(rt.getTypeName()) %></td>
                    <td><%= rt.getStandardCapacity() %> khách</td>
                    <td><%= String.format("%,.0f", rt.getBasePrice()) %>₫ / đêm</td>
                    <td style="font-size: 12.5px; color: var(--text-secondary);"><%= rt.getAmenities() != null ? ValidationUtils.esc(rt.getAmenities()) : "—" %></td>
                    <td style="font-size: 12.5px; color: var(--text-secondary);"><%= rt.getDescription() != null ? ValidationUtils.esc(rt.getDescription()) : "—" %></td>
                </tr>
            <%  }
               } else { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted); padding:16px;">Không tìm thấy loại phòng phù hợp.</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<% if (detailRoom != null) { %>
<div id="roomDetailModal" class="bt-modal-backdrop open">
    <div class="bt-modal" style="max-width: 720px;">
        <div class="bt-modal-header">
            <h3>Chi tiết Phòng #<%= detailRoom.getRoomId() %> · P.<%= ValidationUtils.esc(detailRoom.getRoomNumber()) %></h3>
            <a class="bt-modal-close" href="<%= ctx %>/staff/rooms" style="text-decoration:none;">&times;</a>
        </div>
        <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px; max-height:75vh; overflow-y:auto;">
            <div style="display:grid; grid-template-columns:repeat(3,1fr); gap:10px; margin-bottom:14px; font-size:13.5px;">
                <div><strong>Loại:</strong> <%= ValidationUtils.esc(detailRoom.getRoomTypeCode()) %> — <%= ValidationUtils.esc(detailRoom.getRoomTypeName()) %></div>
                <div><strong>Tầng:</strong> Tầng <%= detailRoom.getFloor() %> · <strong>Sức chứa:</strong> <%= detailRoom.getCapacity() %> khách</div>
                <div><strong>Giá/đêm:</strong> <%= String.format("%,.0f", detailRoom.getPricePerNight()) %>₫ · <strong>Trạng thái:</strong> <%= ValidationUtils.esc(detailRoom.getStatus()) %></div>
            </div>
            <% if (detailRoom.getDescription() != null) { %>
                <p style="margin-top:0; font-size:13px; color:var(--text-secondary);"><strong>Mô tả:</strong> <%= ValidationUtils.esc(detailRoom.getDescription()) %></p>
            <% } %>
            <h4 style="margin:12px 0 8px;">Lịch sử lưu trú gần đây</h4>
            <table class="bt-table">
                <thead><tr><th>Mã phiếu</th><th>Khách hàng</th><th>Nhận</th><th>Trả dự kiến</th><th>Trạng thái</th></tr></thead>
                <tbody>
                <% if (detailStays != null && !detailStays.isEmpty()) {
                    for (Stay stItem : detailStays) { %>
                    <tr>
                        <td><strong><%= ValidationUtils.esc(stItem.getStayCode()) %></strong></td>
                        <td><%= ValidationUtils.esc(stItem.getCustomerName()) %></td>
                        <td><%= stItem.getActualCheckIn() %></td>
                        <td><%= stItem.getExpectedCheckOut() %></td>
                        <td><span class="badge badge-info"><%= ValidationUtils.esc(stItem.getStatus()) %></span></td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="5" style="text-align:center; color:var(--text-muted);">Chưa có lượt lưu trú nào.</td></tr>
                <% } %>
                </tbody>
            </table>
            <h4 style="margin:16px 0 8px;">Lịch sử vệ sinh &amp; bảo trì</h4>
            <table class="bt-table">
                <thead><tr><th>Loại</th><th>Mô tả</th><th>Trạng thái</th><th>Thời gian</th></tr></thead>
                <tbody>
                <% if (detailLogs != null && !detailLogs.isEmpty()) {
                    for (RoomMaintenanceLog lg : detailLogs) { %>
                    <tr>
                        <td><%= ValidationUtils.esc(lg.getTaskType()) %></td>
                        <td><%= lg.getIssueDescription() != null ? ValidationUtils.esc(lg.getIssueDescription()) : "—" %></td>
                        <td><span class="badge badge-warning"><%= ValidationUtils.esc(lg.getStatus()) %></span></td>
                        <td><%= lg.getCreatedAt() %></td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="4" style="text-align:center; color:var(--text-muted);">Chưa có lịch sử vệ sinh/bảo trì.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
        <div class="bt-modal-footer">
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/rooms">Đóng</a>
        </div>
    </div>
</div>
<% } %>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
