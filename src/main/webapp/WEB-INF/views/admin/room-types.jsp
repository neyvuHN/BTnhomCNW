<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.RoomType, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    String selectedActive = (String) request.getAttribute("selectedActive");
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">CƠ SỞ LƯU TRÚ (ADMIN)</div>
        <h2>Quản lý Loại phòng</h2>
        <p class="page-subtitle">Thêm, sửa, ngừng kinh doanh hoặc xóa loại phòng chưa phát sinh dữ liệu liên kết.</p>
    </div>
    <button type="button" class="btn" onclick="openModal('createRtModal')">+ Thêm loại phòng</button>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/admin/room-types" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Tìm mã, tên loại phòng, tiện nghi..." style="min-width: 250px;">
            <select name="active">
                <option value="">Tất cả trạng thái</option>
                <option value="1" <%= "1".equals(selectedActive) ? "selected" : "" %>>Đang kinh doanh</option>
                <option value="0" <%= "0".equals(selectedActive) ? "selected" : "" %>>Ngừng kinh doanh</option>
            </select>
            <button type="submit" class="btn btn-sm">Tìm kiếm</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/admin/room-types">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Tổng: <strong><%= roomTypes != null ? roomTypes.size() : 0 %></strong> loại phòng</div>
    </div>

    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Mã</th>
                    <th>Tên loại phòng</th>
                    <th>Sức chứa</th>
                    <th>Giá cơ bản</th>
                    <th>Tiện nghi</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
            <% if (roomTypes != null && !roomTypes.isEmpty()) {
                for (RoomType rt : roomTypes) { %>
                <tr>
                    <td><strong><%= ValidationUtils.esc(rt.getTypeCode()) %></strong></td>
                    <td>
                        <div style="font-weight: 600;"><%= ValidationUtils.esc(rt.getTypeName()) %></div>
                        <% if (rt.getDescription() != null && !rt.getDescription().isEmpty()) { %>
                            <div style="font-size: 12px; color: var(--text-muted);"><%= ValidationUtils.esc(rt.getDescription()) %></div>
                        <% } %>
                    </td>
                    <td><%= rt.getStandardCapacity() %> khách</td>
                    <td><strong><%= String.format("%,.0f", rt.getBasePrice()) %>₫</strong> / đêm</td>
                    <td style="max-width: 240px; font-size: 12.5px; color: var(--text-secondary);">
                        <%= rt.getAmenities() != null ? ValidationUtils.esc(rt.getAmenities()) : "—" %>
                    </td>
                    <td>
                        <span class='badge <%= rt.isActive() ? "badge-success" : "badge-warning" %>'>
                            <%= rt.isActive() ? "Đang kinh doanh" : "Ngừng kinh doanh" %>
                        </span>
                    </td>
                    <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                            <button type="button" class="btn btn-outline btn-sm"
                                    data-id="<%= rt.getRoomTypeId() %>"
                                    data-code="<%= ValidationUtils.esc(rt.getTypeCode()) %>"
                                    data-name="<%= ValidationUtils.esc(rt.getTypeName()) %>"
                                    data-cap="<%= rt.getStandardCapacity() %>"
                                    data-price="<%= (long) rt.getBasePrice() %>"
                                    data-amenities="<%= ValidationUtils.esc(rt.getAmenities()) %>"
                                    data-desc="<%= ValidationUtils.esc(rt.getDescription()) %>"
                                    data-image="<%= ValidationUtils.esc(rt.getImageUrl()) %>"
                                    data-active="<%= rt.isActive() ? "1" : "0" %>"
                                    onclick="openEditRtModal(this)">
                                Sửa
                            </button>
                            <form action="<%= ctx %>/admin/room-types" method="post" style="display:inline;">
                                <input type="hidden" name="action" value="toggleActive">
                                <input type="hidden" name="roomTypeId" value="<%= rt.getRoomTypeId() %>">
                                <button type="submit" class="btn btn-secondary btn-sm">
                                    <%= rt.isActive() ? "Ngừng KD" : "Mở lại" %>
                                </button>
                            </form>
                            <form action="<%= ctx %>/admin/room-types" method="post" style="display:inline;"
                                  data-confirm="Xóa loại phòng <%= ValidationUtils.esc(rt.getTypeCode()) %>? Chỉ xóa được khi chưa có phòng hoặc đơn đặt."
                                  onsubmit="return confirm(this.dataset.confirm);">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="roomTypeId" value="<%= rt.getRoomTypeId() %>">
                                <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
                            </form>
                        </div>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">Không tìm thấy loại phòng phù hợp.</td></tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<!-- Modal Them loai phong -->
<div id="createRtModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Thêm loại phòng mới</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('createRtModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/admin/room-types" method="post">
            <input type="hidden" name="action" value="create">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 12px;">
                    <div class="form-row">
                        <label>Mã loại *</label>
                        <input type="text" name="typeCode" placeholder="VD: VIP" required>
                    </div>
                    <div class="form-row">
                        <label>Tên loại phòng *</label>
                        <input type="text" name="typeName" placeholder="Phòng Hạng Sang..." required>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Sức chứa *</label>
                        <input type="number" name="standardCapacity" min="1" value="2" required>
                    </div>
                    <div class="form-row">
                        <label>Giá cơ bản (VNĐ) *</label>
                        <input type="number" name="basePrice" min="1000" step="1000" value="500000" required>
                    </div>
                    <div class="form-row">
                        <label>Trạng thái</label>
                        <select name="isActive">
                            <option value="1">Đang kinh doanh</option>
                            <option value="0">Ngừng kinh doanh</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <label>Tiện nghi</label>
                    <input type="text" name="amenities" placeholder="Wifi, Điều hòa, Smart TV, Minibar...">
                </div>
                <div class="form-row">
                    <label>Mô tả</label>
                    <textarea name="description" rows="2"></textarea>
                </div>
                <div class="form-row">
                    <label>Đường dẫn ảnh (tùy chọn)</label>
                    <input type="text" name="imageUrl" placeholder="assets/images/...">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('createRtModal')">Hủy</button>
                <button type="submit" class="btn btn-sm">Lưu loại phòng</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal Sua loai phong -->
<div id="editRtModal" class="bt-modal-backdrop">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3>Cập nhật loại phòng</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('editRtModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/admin/room-types" method="post">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="roomTypeId" id="editRtId">
            <div class="bt-modal-body panel" style="border:none; box-shadow:none; margin:0; padding:20px 24px;">
                <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 12px;">
                    <div class="form-row">
                        <label>Mã loại *</label>
                        <input type="text" name="typeCode" id="editRtCode" required>
                    </div>
                    <div class="form-row">
                        <label>Tên loại phòng *</label>
                        <input type="text" name="typeName" id="editRtName" required>
                    </div>
                </div>
                <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px;">
                    <div class="form-row">
                        <label>Sức chứa *</label>
                        <input type="number" name="standardCapacity" id="editRtCap" min="1" required>
                    </div>
                    <div class="form-row">
                        <label>Giá cơ bản (VNĐ) *</label>
                        <input type="number" name="basePrice" id="editRtPrice" min="1000" step="1000" required>
                    </div>
                    <div class="form-row">
                        <label>Trạng thái</label>
                        <select name="isActive" id="editRtActive">
                            <option value="1">Đang kinh doanh</option>
                            <option value="0">Ngừng kinh doanh</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <label>Tiện nghi</label>
                    <input type="text" name="amenities" id="editRtAmenities">
                </div>
                <div class="form-row">
                    <label>Mô tả</label>
                    <textarea name="description" id="editRtDesc" rows="2"></textarea>
                </div>
                <div class="form-row">
                    <label>Đường dẫn ảnh</label>
                    <input type="text" name="imageUrl" id="editRtImage">
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('editRtModal')">Đóng</button>
                <button type="submit" class="btn btn-sm">Lưu thay đổi</button>
            </div>
        </form>
    </div>
</div>

<script>
function openEditRtModal(btn) {
    var d = btn.dataset;
    document.getElementById('editRtId').value = d.id || '';
    document.getElementById('editRtCode').value = d.code || '';
    document.getElementById('editRtName').value = d.name || '';
    document.getElementById('editRtCap').value = d.cap || '';
    document.getElementById('editRtPrice').value = d.price || '';
    document.getElementById('editRtAmenities').value = d.amenities || '';
    document.getElementById('editRtDesc').value = d.desc || '';
    document.getElementById('editRtImage').value = d.image || '';
    document.getElementById('editRtActive').value = d.active === '1' ? '1' : '0';
    openModal('editRtModal');
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
