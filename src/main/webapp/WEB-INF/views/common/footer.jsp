<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    boolean isFullBleed = Boolean.TRUE.equals(request.getAttribute("isFullBleedPage"));
    if (!isFullBleed) {
%>
</main>
<% } %>
<footer class="site-footer">
    <div class="footer-inner">
        <div>
            <strong class="font-serif" style="font-size: 16px; letter-spacing: 0.06em;">AURORE BOUTIQUE HOTEL</strong>
            <span style="margin-left: 10px;">— Không gian nghỉ dưỡng tinh tế, kết nối thiên nhiên &amp; kiến trúc hiện đại.</span>
        </div>
        <div>Hệ thống Quản lý Thuê – Trả phòng Khách sạn (JSP / Servlet / MySQL)</div>
    </div>
</footer>
</body>
</html>
