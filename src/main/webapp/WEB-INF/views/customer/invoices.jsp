<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Hóa đơn của tôi" scope="request"/>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp"/>

<div class="container" style="padding:32px 16px; max-width:1100px; margin:0 auto;">
    <h2 style="margin-bottom:8px;">Hóa đơn của tôi</h2>
    <p style="color:#666; margin-bottom:24px;">Theo dõi chi tiết tiền phòng, dịch vụ phát sinh và trạng thái thanh toán.</p>

    <c:if test="${not empty error}">
        <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
            ${error}
        </div>
    </c:if>

    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <table class="table" style="width:100%; border-collapse:collapse;">
            <thead>
                <tr style="border-bottom:2px solid #eee; text-align:left;">
                    <th style="padding:10px;">Mã hóa đơn</th>
                    <th style="padding:10px;">Phòng</th>
                    <th style="padding:10px;">Tiền phòng</th>
                    <th style="padding:10px;">Dịch vụ & Phụ thu</th>
                    <th style="padding:10px;">Tổng phải trả</th>
                    <th style="padding:10px;">Đã thanh toán</th>
                    <th style="padding:10px;">Trạng thái</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="inv" items="${invoices}">
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;">${inv.invoiceCode}</td>
                        <td style="padding:10px;">${not empty inv.roomNumber ? inv.roomNumber : '-'}</td>
                        <td style="padding:10px;">
                            <fmt:formatNumber value="${inv.roomCharge}" type="number" groupingUsed="true"/> ₫
                        </td>
                        <td style="padding:10px;">
                            <fmt:formatNumber value="${inv.serviceCharge + inv.surcharge}" type="number" groupingUsed="true"/> ₫
                        </td>
                        <td style="padding:10px; font-weight:600;">
                            <fmt:formatNumber value="${inv.finalPayable}" type="number" groupingUsed="true"/> ₫
                        </td>
                        <td style="padding:10px;">
                            <fmt:formatNumber value="${inv.paidAmount}" type="number" groupingUsed="true"/> ₫
                        </td>
                        <td style="padding:10px;">
                            <span class="badge ${inv.paymentStatus == 'Paid' ? 'badge-success' : (inv.paymentStatus == 'PartiallyPaid' ? 'badge-warning' : 'badge-secondary')}">
                                ${inv.paymentStatus}
                            </span>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty invoices}">
                    <tr>
                        <td colspan="7" style="padding:24px; text-align:center; color:#888;">
                            Bạn chưa có hóa đơn nào.
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp"/>
