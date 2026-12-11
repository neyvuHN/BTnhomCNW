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
    String selectedActive = (String) request.getAttribute("selectedActive");
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">CƠ SỞ LƯU TRÚ (ADMIN)</div>
        <h2>Quản lý Phòng khách sạn</h2>
        <p class="page-subtitle">Quản lý danh mục phòng thực tế, tầng, sức chứa, giá thuê và trạng thái khai thác.</p>
    </div>
    <button type="button" class="btn" onclick="openModal('createRoomModal')">+ Thêm phòng mới</button>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/admin/rooms" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Tìm số phòng, mô tả..." style="min-width: 190px;">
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
            <select name="active">
                <option value="">Khai thác: Tất cả</option>
                <option value="1" <%= "1".equals(selectedActive) ? "selected" : "" %>>Đang khai thác</option>
                <option value="0" <%= "0".equals(selectedActive) ? "selected" : "" %>>Ngừng khai thác</option>
            </select>
            <button type="submit" class="btn btn-sm">Lọc</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/admin/rooms">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Tổng: <strong><%= rooms != null ? rooms.size() : 0 %></strong> phòng</div>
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
                    <th>Khai thác</th>
                    <th>Thao tác</th>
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
                        <span class='badge <%= r.isActive() ? "badge-success" : "badge-warning" %>'>
                            <%= r.isActive() ? "Hoạt động" : "Ngừng" %>
                        </span>
                    </td>
                    <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                            <button type="button" class="btn btn-outline btn-sm"
                                    data-id="<%= r.getRoomId() %>"
                                    data-num="<%= ValidationUtils.esc(r.getRoomNumber()) %>"
                                    data-rtid="<%= r.getRoomTypeId() %>"
                                    data-floor="<%= r.getFloor() %>"
                                    data-cap="<%= r.getCapacity() %>"
                                    data-price="<%= (long) r.getPricePerNight() %>"
                                    data-status="<%= ValidationUtils.esc(r.getStatus()) %>"
                                    data-desc="<%= ValidationUtils.esc(r.getDescription()) %>"
                                    data-active="<%= r.isActive() ? "1" : "0" %>"
                                    onclick="openEditRoomModal(this)">
                                Sửa
                            </button>
                            <form action="<%= ctx %>/admin/rooms" method="post" style="display:inline;">
                                <input type="hidden" name="action" value="toggleActive">
                                <input type="hidden" name="roomId" value="<%= r.getRoomId() %>">
                                <button type="submit" class="btn btn-secondary btn-sm">
                                    <%= r.isActive() ? "Ngừng" : "Mở" %>
                                </button>
                            </form>
                            <% if (!AppConstants.ROOM_OCCUPIED.equals(st)) { %>
                                <form action="<%= ctx %>/admin/rooms" method="post" style="display:inline;"
                                      onsubmit="return confirm('Xóa phòng <%= ValidationUtils.esc(r.getRoomNumber()) %>? Chỉ xóa được nếu chưa có dữ liệu lưu trú.');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="roomId" value="<%= r.getRoomId() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
                                </form>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr><td colspan="8" style="text-align: center; color: var(--text-muted); padding: 24px;">Không tìm thấy phòng phù hợp.</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Them phong -->
<div id="createRoomModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Thêm phòng mới</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('createRoomModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/admin/rooms" method="post">
            <input type="hidden" name="action" value="create">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 12px;">
                    <div class="form-row">
                        <label>Số phòng *</label>
                        <input type="text" name="roomNumber" placeholder="VD: 104" required>
                    </div>
                    <div class="form-row">
                        <label>Loại phòng *</label>
                        <select name="roomTypeId" id="createRoomTypeSelect" required onchange="syncCreateRoomDefaults()">
                            <% if (roomTypes != null) {
                                for (RoomType rt : roomTypes) { %>
                                    <option value="<%= rt.getRoomTypeId() %>"
                                            data-cap="<%= rt.getStandardCapacity() %>"
                                            data-price="<%= (long) rt.getBasePrice() %>">
                                        <%= ValidationUtils.esc(rt.getTypeCode()) %> — <%= ValidationUtils.esc(rt.getTypeName()) %>
                                    </option>
                            <%  }
                               } %>
                        </select>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Tầng *</label>
                        <input type="number" name="floor" min="1" value="1" required>
                    </div>
                    <div class="form-row">
                        <label>Sức chứa *</label>
                        <input type="number" name="capacity" id="createRoomCap" min="1" value="2" required>
                    </div>
                    <div class="form-row">
                        <label>Giá / đêm (VNĐ) *</label>
                        <input type="number" name="pricePerNight" id="createRoomPrice" min="1000" step="1000" value="500000" required>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Tình trạng ban đầu</label>
                        <select name="status">
                            <option value="Available">Available (Trống)</option>
                            <option value="Cleaning">Cleaning (Đang dọn)</option>
                            <option value="Maintenance">Maintenance (Bảo trì)</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label>Trạng thái khai thác</label>
                        <select name="isActive">
                            <option value="1">Đang khai thác</option>
                            <option value="0">Ngừng khai thác</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <label>Mô tả phòng</label>
                    <textarea name="description" rows="2"></textarea>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('createRoomModal')">Hủy</button>
                <button type="submit" class="btn btn-sm">Lưu phòng</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Sua phong -->
<div id="editRoomModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Cập nhật phòng</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('editRoomModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/admin/rooms" method="post">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="roomId" id="editRoomId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 12px;">
                    <div class="form-row">
                        <label>Số phòng *</label>
                        <input type="text" name="roomNumber" id="editRoomNumber" required>
                    </div>
                    <div class="form-row">
                        <label>Loại phòng *</label>
                        <select name="roomTypeId" id="editRoomTypeId" required>
                            <% if (roomTypes != null) {
                                for (RoomType rt : roomTypes) { %>
                                    <option value="<%= rt.getRoomTypeId() %>"><%= ValidationUtils.esc(rt.getTypeCode()) %> — <%= ValidationUtils.esc(rt.getTypeName()) %></option>
                            <%  }
                               } %>
                        </select>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Tầng *</label>
                        <input type="number" name="floor" id="editRoomFloor" min="1" required>
                    </div>
                    <div class="form-row">
                        <label>Sức chứa *</label>
                        <input type="number" name="capacity" id="editRoomCap" min="1" required>
                    </div>
                    <div class="form-row">
                        <label>Giá / đêm (VNĐ) *</label>
                        <input type="number" name="pricePerNight" id="editRoomPrice" min="1000" step="1000" required>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Tình trạng</label>
                        <select name="status" id="editRoomStatus">
                            <option value="Available">Available</option>
                            <option value="Occupied">Occupied</option>
                            <option value="Cleaning">Cleaning</option>
                            <option value="Maintenance">Maintenance</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label>Khai thác</label>
                        <select name="isActive" id="editRoomActive">
                            <option value="1">Đang khai thác</option>
                            <option value="0">Ngừng khai thác</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <label>Mô tả phòng</label>
                    <textarea name="description" id="editRoomDesc" rows="2"></textarea>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editRoomModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Lưu thay đổi</button>
            </div>
        </form>
    </div>
</div>

<script>
function syncCreateRoomDefaults() {
    var sel = document.getElementById('createRoomTypeSelect');
    if (!sel || sel.selectedIndex < 0) return;
    var opt = sel.options[sel.selectedIndex];
    if (opt.dataset.cap) document.getElementById('createRoomCap').value = opt.dataset.cap;
    if (opt.dataset.price) document.getElementById('createRoomPrice').value = opt.dataset.price;
}
function openEditRoomModal(btn) {
    var d = btn.dataset;
    document.getElementById('editRoomId').value = d.id || '';
    document.getElementById('editRoomNumber').value = d.num || '';
    document.getElementById('editRoomTypeId').value = d.rtid || '';
    document.getElementById('editRoomFloor').value = d.floor || '';
    document.getElementById('editRoomCap').value = d.cap || '';
    document.getElementById('editRoomPrice').value = d.price || '';
    document.getElementById('editRoomStatus').value = d.status || 'Available';
    document.getElementById('editRoomDesc').value = d.desc || '';
    document.getElementById('editRoomActive').value = d.active === '1' ? '1' : '0';
    openModal('editRoomModal');
}
document.addEventListener('DOMContentLoaded', syncCreateRoomDefaults);
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
