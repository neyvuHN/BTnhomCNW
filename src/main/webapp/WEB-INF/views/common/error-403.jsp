<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="panel" style="max-width: 620px; margin: 32px auto;">
    <div class="eyebrow">TRUY CẬP BỊ TỪ CHỐI</div>
    <h2>403 — Không có quyền truy cập</h2>
    <div class="error">
        Bạn không có quyền truy cập vào chức năng hoặc dữ liệu này.
    </div>
    <a class="btn" href="<%= request.getContextPath() %>/home">Quay về trang chủ</a>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
