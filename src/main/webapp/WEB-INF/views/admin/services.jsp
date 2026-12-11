<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.NumberFormat, java.util.Locale, model.Service, utils.ValidationUtils" %>
<%
    request.setAttribute("pageTitle", "Quản lý Dịch vụ phát sinh");
    List<Service> services = (List<Service>) request.getAttribute("services");
    Service editService = (Service) request.getAttribute("editService");
    String keyword = request.getAttribute("keyword") != null ? (String) request.getAttribute("keyword") : "";
    String status = request.getAttribute("status") != null ? (String) request.getAttribute("status") : "all";
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
    String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<div class="admin-page-header" style="display:flex; justify-content:space-between; align-items:center; margin-bottom:20px;">
    <div>
        <h2 style="margin:0;">Danh mục Dịch vụ phát sinh</h2>
        <p style="margin:4px 0 0; color:#666;">Quản lý giá và trạng thái các dịch vụ bổ sung (giặt ủi, ăn sáng, đưa đón...)</p>
    </div>
</div>

<% if (msg != null && !msg.isEmpty()) { %>
    <div class="alert alert-success" style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        <%= "created".equals(msg) ? "Đã thêm dịch vụ mới thành công."
            : ("updated".equals(msg) ? "Đã cập nhật thông tin dịch vụ."
            : ("deleted".equals(msg) ? "Đã xóa dịch vụ chưa phát sinh dữ liệu." : "")) %>
    </div>
<% } %>
<% if (error != null && !error.isEmpty()) { %>
    <div class="alert alert-danger" style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        <%= ValidationUtils.esc(error) %>
    </div>
<% } %>

<div class="split-sidebar-grid">
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); min-width:0;">
        <h3 style="margin-top:0;"><%= editService != null ? "Cập nhật dịch vụ" : "Thêm dịch vụ mới" %></h3>
        <form method="post" action="<%= ctx %>/admin/services">
            <input type="hidden" name="action" value="<%= editService != null ? "update" : "create" %>"/>
            <% if (editService != null) { %>
                <input type="hidden" name="serviceId" value="<%= editService.getServiceId() %>"/>
            <% } %>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Mã dịch vụ *</label>
                <input type="text" name="serviceCode" class="form-control" required maxlength="20"
                       placeholder="VD: SV_LAUNDRY" value="<%= editService != null ? ValidationUtils.esc(editService.getServiceCode()) : "" %>"/>
            </div>
            <div class="form-group" style="margin-bottom:12px;">
                <label>Tên dịch vụ *</label>
                <input type="text" name="serviceName" class="form-control" required maxlength="100"
                       placeholder="VD: Giặt ủi cao cấp" value="<%= editService != null ? ValidationUtils.esc(editService.getServiceName()) : "" %>"/>
            </div>
            <div class="form-group" style="margin-bottom:12px;">
                <label>Đơn giá (VNĐ) *</label>
                <input type="number" name="unitPrice" class="form-control" required min="0" step="1000"
                       value="<%= editService != null ? (long) editService.getUnitPrice() : "" %>"/>
            </div>
            <div class="form-group" style="margin-bottom:12px;">
                <label>Mô tả</label>
                <textarea name="description" class="form-control" rows="3"
                          placeholder="Mô tả chi tiết dịch vụ..."><%= editService != null && editService.getDescription() != null ? ValidationUtils.esc(editService.getDescription()) : "" %></textarea>
            </div>
            <div class="form-group" style="margin-bottom:16px; display:flex; align-items:center; gap:8px;">
                <input type="checkbox" id="isActive" name="isActive"
                       <%= (editService == null || editService.isActive()) ? "checked" : "" %>/>
                <label for="isActive" style="margin:0;">Đang hoạt động</label>
            </div>

            <div style="display:flex; gap:8px;">
                <button type="submit" class="btn btn-primary" style="flex:1;">
                    <%= editService != null ? "Lưu thay đổi" : "Thêm dịch vụ" %>
                </button>
                <% if (editService != null) { %>
                    <a href="<%= ctx %>/admin/services" class="btn btn-secondary">Hủy</a>
                <% } %>
            </div>
        </form>
    </div>

    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); min-width:0;">
        <form method="get" action="<%= ctx %>/admin/services"
              style="display:flex; gap:10px; margin-bottom:16px; flex-wrap:wrap;">
            <input type="text" name="keyword" class="form-control" placeholder="Tìm theo mã, tên, mô tả..."
                   value="<%= keyword %>" style="flex:1; min-width:180px;"/>
            <select name="status" class="form-control" style="width:180px;">
                <option value="all" <%= "all".equals(status) ? "selected" : "" %>>Tất cả trạng thái</option>
                <option value="active" <%= "active".equals(status) ? "selected" : "" %>>Đang hoạt động</option>
                <option value="inactive" <%= "inactive".equals(status) ? "selected" : "" %>>Ngừng cung cấp</option>
            </select>
            <button type="submit" class="btn btn-primary">Tìm kiếm</button>
        </form>

        <div class="table-wrap">
        <table class="table" style="width:100%; border-collapse:collapse;">
            <thead>
                <tr style="border-bottom:2px solid #eee; text-align:left;">
                    <th style="padding:10px;">Mã</th>
                    <th style="padding:10px;">Tên dịch vụ</th>
                    <th style="padding:10px;">Đơn giá</th>
                    <th style="padding:10px;">Trạng thái</th>
                    <th style="padding:10px; text-align:right;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (services != null && !services.isEmpty()) {
                       for (Service s : services) { %>
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;"><%= ValidationUtils.esc(s.getServiceCode()) %></td>
                        <td style="padding:10px;">
                            <div><%= ValidationUtils.esc(s.getServiceName()) %></div>
                            <small style="color:#777;"><%= s.getDescription() != null ? ValidationUtils.esc(s.getDescription()) : "" %></small>
                        </td>
                        <td style="padding:10px;"><%= nf.format(s.getUnitPrice()) %> ₫</td>
                        <td style="padding:10px;">
                            <span class='badge <%= s.isActive() ? "badge-success" : "badge-secondary" %>'>
                                <%= s.isActive() ? "Hoạt động" : "Ngừng" %>
                            </span>
                        </td>
                        <td style="padding:10px; text-align:right; white-space:nowrap;">
                            <a href="<%= ctx %>/admin/services?editId=<%= s.getServiceId() %>"
                               class="btn btn-sm btn-secondary">Sửa</a>
                            <form method="post" action="<%= ctx %>/admin/services" style="display:inline;">
                                <input type="hidden" name="action" value="toggle"/>
                                <input type="hidden" name="serviceId" value="<%= s.getServiceId() %>"/>
                                <input type="hidden" name="active" value="<%= !s.isActive() %>"/>
                                <button type="submit" class='btn btn-sm <%= s.isActive() ? "btn-warning" : "btn-success" %>'>
                                    <%= s.isActive() ? "Khóa" : "Mở" %>
                                </button>
                            </form>
                            <form method="post" action="<%= ctx %>/admin/services" style="display:inline;"
                                  onsubmit="return confirm('Xóa dịch vụ <%= s.getServiceCode() %>? Chỉ xóa được khi chưa phát sinh trong lưu trú.');">
                                <input type="hidden" name="action" value="delete"/>
                                <input type="hidden" name="serviceId" value="<%= s.getServiceId() %>"/>
                                <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                            </form>
                        </td>
                    </tr>
                <%     }
                   } else { %>
                    <tr>
                        <td colspan="5" style="padding:24px; text-align:center; color:#888;">
                            Không tìm thấy dịch vụ nào.
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
