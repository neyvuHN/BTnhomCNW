<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    Object statusObj = request.getAttribute("errorCode");
    if (statusObj == null) {
        statusObj = request.getAttribute("jakarta.servlet.error.status_code");
    }
    String errorCode = statusObj != null ? String.valueOf(statusObj) : "500";
    String errorTitle = (String) request.getAttribute("errorTitle");
    String errorMessage = (String) request.getAttribute("errorMessage");

    if (errorTitle == null) {
        if ("403".equals(errorCode)) {
            errorTitle = "Không có quyền truy cập";
        } else if ("404".equals(errorCode)) {
            errorTitle = "Không tìm thấy trang";
        } else {
            errorTitle = "Đã xảy ra lỗi hệ thống";
        }
    }
    if (errorMessage == null) {
        if ("403".equals(errorCode)) {
            errorMessage = "Bạn không có quyền truy cập vào chức năng hoặc dữ liệu này.";
        } else if ("404".equals(errorCode)) {
            errorMessage = "Đường dẫn bạn truy cập không tồn tại hoặc chức năng đang được phát triển.";
        } else {
            errorMessage = "Yêu cầu không thể hoàn tất lúc này. Vui lòng thử lại sau.";
        }
    }
%>

<div class="panel" style="max-width: 640px; margin: 36px auto;">
    <div class="eyebrow">MÃ LỖI <%= errorCode %></div>
    <h2><%= errorCode %> — <%= errorTitle %></h2>
    <div class="error"><%= errorMessage %></div>
    <div style="display: flex; gap: 10px;">
        <a class="btn" href="<%= request.getContextPath() %>/home">Quay về trang chủ</a>
        <a class="btn btn-outline" href="javascript:history.back()">Quay lại</a>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
