<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.SystemPolicy, utils.ValidationUtils" %>
<%
    request.setAttribute("pageTitle", "Cấu hình Chính sách hệ thống");
    List<SystemPolicy> policies = (List<SystemPolicy>) request.getAttribute("policies");
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<div class="admin-page-header" style="margin-bottom:20px;">
    <h2 style="margin:0;">Cấu hình Chính sách động</h2>
    <p style="margin:4px 0 0; color:#666;">Điều chỉnh thời gian giữ chỗ, tỷ lệ cọc, mốc hoàn hủy, quy tắc tích/đổi điểm và ngưỡng hạng.</p>
</div>

<% if ("updated".equals(msg)) { %>
    <div style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        Đã cập nhật chính sách thành công.
    </div>
<% } %>
<% if (error != null && !error.isEmpty()) { %>
    <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        <%= ValidationUtils.esc(error) %>
    </div>
<% } %>

<div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
    <table class="table" style="width:100%; border-collapse:collapse;">
        <thead>
            <tr style="border-bottom:2px solid #eee; text-align:left;">
                <th style="padding:10px;">Khóa chính sách</th>
                <th style="padding:10px;">Mô tả</th>
                <th style="padding:10px;">Giá trị</th>
                <th style="padding:10px; text-align:right;">Lưu</th>
            </tr>
        </thead>
        <tbody>
            <% if (policies != null && !policies.isEmpty()) {
                   for (SystemPolicy p : policies) { %>
                <tr style="border-bottom:1px solid #f0f0f0;">
                    <td style="padding:10px; font-weight:600;"><%= ValidationUtils.esc(p.getPolicyKey()) %></td>
                    <td style="padding:10px; color:#555;"><%= p.getDescription() != null ? ValidationUtils.esc(p.getDescription()) : "" %></td>
                    <td colspan="2" style="padding:10px;">
                        <form method="post" action="<%= ctx %>/admin/policies" style="display:flex; gap:8px; justify-content:flex-end;">
                            <input type="hidden" name="policyKey" value="<%= ValidationUtils.esc(p.getPolicyKey()) %>"/>
                            <input type="text" name="policyValue" class="form-control" required
                                   value="<%= ValidationUtils.esc(p.getPolicyValue()) %>" style="width:200px;"/>
                            <button type="submit" class="btn btn-sm btn-primary">Cập nhật</button>
                        </form>
                    </td>
                </tr>
            <%     }
               } else { %>
                <tr>
                    <td colspan="4" style="padding:24px; text-align:center; color:#888;">
                        Chưa có dữ liệu chính sách.
                    </td>
                </tr>
            <% } %>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
