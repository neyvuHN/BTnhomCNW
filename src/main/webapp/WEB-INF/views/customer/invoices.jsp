<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.NumberFormat, java.util.Locale, model.Invoice" %>
<%
    request.setAttribute("pageTitle", "Hóa đơn của tôi");
    List<Invoice> invoices = (List<Invoice>) request.getAttribute("invoices");
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
%>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp"/>

<div class="container" style="padding:32px 16px; max-width:1100px; margin:0 auto;">
    <h2 style="margin-bottom:8px;">Hóa đơn của tôi</h2>
    <p style="color:#666; margin-bottom:24px;">Theo dõi chi tiết tiền phòng, dịch vụ phát sinh và trạng thái thanh toán.</p>

    <% if (error != null && !error.isEmpty()) { %>
        <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
            <%= error %>
        </div>
    <% } %>

    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); min-width:0;">
        <div class="table-wrap">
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
                <% if (invoices != null && !invoices.isEmpty()) {
                       for (Invoice inv : invoices) {
                           String badgeClass = "Paid".equals(inv.getPaymentStatus()) ? "badge-success"
                                   : ("PartiallyPaid".equals(inv.getPaymentStatus()) ? "badge-warning" : "badge-secondary"); %>
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;"><%= inv.getInvoiceCode() %></td>
                        <td style="padding:10px;"><%= inv.getRoomNumber() != null ? inv.getRoomNumber() : "-" %></td>
                        <td style="padding:10px;"><%= nf.format(inv.getRoomCharge()) %> ₫</td>
                        <td style="padding:10px;"><%= nf.format(inv.getServiceCharge() + inv.getSurcharge()) %> ₫</td>
                        <td style="padding:10px; font-weight:600;"><%= nf.format(inv.getFinalPayable()) %> ₫</td>
                        <td style="padding:10px;"><%= nf.format(inv.getPaidAmount()) %> ₫</td>
                        <td style="padding:10px;">
                            <span class='badge <%= badgeClass %>'><%= inv.getPaymentStatus() %></span>
                        </td>
                    </tr>
                <%     }
                   } else { %>
                    <tr>
                        <td colspan="7" style="padding:24px; text-align:center; color:#888;">
                            Bạn chưa có hóa đơn nào.
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp"/>
