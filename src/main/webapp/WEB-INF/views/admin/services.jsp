<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Quản lý Dịch vụ phát sinh" scope="request"/>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<div class="admin-page-header" style="display:flex; justify-content:space-between; align-items:center; margin-bottom:20px;">
    <div>
        <h2 style="margin:0;">Danh mục Dịch vụ phát sinh</h2>
        <p style="margin:4px 0 0; color:#666;">Quản lý giá và trạng thái các dịch vụ bổ sung (giặt ủi, ăn sáng, đưa đón...)</p>
    </div>
</div>

<c:if test="${not empty param.msg}">
    <div class="alert alert-success" style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        <c:choose>
            <c:when test="${param.msg == 'created'}">Đã thêm dịch vụ mới thành công.</c:when>
            <c:when test="${param.msg == 'updated'}">Đã cập nhật thông tin dịch vụ.</c:when>
        </c:choose>
    </div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert alert-danger" style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        ${error}
    </div>
</c:if>

<div style="display:grid; grid-template-columns: 340px 1fr; gap:24px; align-items:start;">
    <!-- Form Thêm / Sửa -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <h3 style="margin-top:0;">${editService != null ? 'Cập nhật dịch vụ' : 'Thêm dịch vụ mới'}</h3>
        <form method="post" action="${pageContext.request.contextPath}/admin/services">
            <input type="hidden" name="action" value="${editService != null ? 'update' : 'create'}"/>
            <c:if test="${editService != null}">
                <input type="hidden" name="serviceId" value="${editService.serviceId}"/>
            </c:if>

            <div class="form-group" style="margin-bottom:12px;">
                <label>Mã dịch vụ *</label>
                <input type="text" name="serviceCode" class="form-control" required maxlength="20"
                       placeholder="VD: SV_LAUNDRY" value="${editService != null ? editService.serviceCode : ''}"/>
            </div>
            <div class="form-group" style="margin-bottom:12px;">
                <label>Tên dịch vụ *</label>
                <input type="text" name="serviceName" class="form-control" required maxlength="100"
                       placeholder="VD: Giặt ủi cao cấp" value="${editService != null ? editService.serviceName : ''}"/>
            </div>
            <div class="form-group" style="margin-bottom:12px;">
                <label>Đơn giá (VNĐ) *</label>
                <input type="number" name="unitPrice" class="form-control" required min="0" step="1000"
                       value="${editService != null ? editService.unitPrice : ''}"/>
            </div>
            <div class="form-group" style="margin-bottom:12px;">
                <label>Mô tả</label>
                <textarea name="description" class="form-control" rows="3"
                          placeholder="Mô tả chi tiết dịch vụ...">${editService != null ? editService.description : ''}</textarea>
            </div>
            <div class="form-group" style="margin-bottom:16px; display:flex; align-items:center; gap:8px;">
                <input type="checkbox" id="isActive" name="isActive"
                       <c:if test="${editService == null || editService.active}">checked</c:if>/>
                <label for="isActive" style="margin:0;">Đang hoạt động</label>
            </div>

            <div style="display:flex; gap:8px;">
                <button type="submit" class="btn btn-primary" style="flex:1;">
                    ${editService != null ? 'Lưu thay đổi' : 'Thêm dịch vụ'}
                </button>
                <c:if test="${editService != null}">
                    <a href="${pageContext.request.contextPath}/admin/services" class="btn btn-secondary">Hủy</a>
                </c:if>
            </div>
        </form>
    </div>

    <!-- Danh sách & Tìm kiếm -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <form method="get" action="${pageContext.request.contextPath}/admin/services"
              style="display:flex; gap:10px; margin-bottom:16px;">
            <input type="text" name="keyword" class="form-control" placeholder="Tìm theo mã, tên, mô tả..."
                   value="${keyword}" style="flex:1;"/>
            <select name="status" class="form-control" style="width:180px;">
                <option value="all" ${status == 'all' ? 'selected' : ''}>Tất cả trạng thái</option>
                <option value="active" ${status == 'active' ? 'selected' : ''}>Đang hoạt động</option>
                <option value="inactive" ${status == 'inactive' ? 'selected' : ''}>Ngừng cung cấp</option>
            </select>
            <button type="submit" class="btn btn-primary">Tìm kiếm</button>
        </form>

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
                <c:forEach var="s" items="${services}">
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;">${s.serviceCode}</td>
                        <td style="padding:10px;">
                            <div>${s.serviceName}</div>
                            <small style="color:#777;">${s.description}</small>
                        </td>
                        <td style="padding:10px;">
                            <fmt:formatNumber value="${s.unitPrice}" type="number" groupingUsed="true"/> ₫
                        </td>
                        <td style="padding:10px;">
                            <span class="badge ${s.active ? 'badge-success' : 'badge-secondary'}">
                                ${s.active ? 'Hoạt động' : 'Ngừng'}
                            </span>
                        </td>
                        <td style="padding:10px; text-align:right; white-space:nowrap;">
                            <a href="${pageContext.request.contextPath}/admin/services?editId=${s.serviceId}"
                               class="btn btn-sm btn-secondary">Sửa</a>
                            <form method="post" action="${pageContext.request.contextPath}/admin/services"
                                  style="display:inline;">
                                <input type="hidden" name="action" value="toggle"/>
                                <input type="hidden" name="serviceId" value="${s.serviceId}"/>
                                <input type="hidden" name="active" value="${!s.active}"/>
                                <button type="submit" class="btn btn-sm ${s.active ? 'btn-warning' : 'btn-success'}">
                                    ${s.active ? 'Khóa' : 'Mở'}
                                </button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty services}">
                    <tr>
                        <td colspan="5" style="padding:24px; text-align:center; color:#888;">
                            Không tìm thấy dịch vụ nào.
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
