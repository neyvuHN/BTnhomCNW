<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.NumberFormat, java.util.Locale, model.Invoice, model.StayService" %>
<%
    request.setAttribute("pageTitle", "Hóa đơn của tôi");
    List<Invoice> invoices = (List<Invoice>) request.getAttribute("invoices");
    List<StayService> stayServices = (List<StayService>) request.getAttribute("stayServices");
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
                    <th style="padding:10px;">Dịch vụ, Nâng cấp &amp; Phụ thu</th>
                    <th style="padding:10px;">Cọc đã trừ</th>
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
                        <td style="padding:10px;">
                            <div><%= nf.format(inv.getServiceCharge() + inv.getUpgradeCharge() + inv.getSurcharge()) %> ₫</div>
                            <% if (inv.getUpgradeCharge() > 0 || inv.getSurcharge() > 0) { %>
                                <small style="color:#777;">
                                    <%= inv.getServiceCharge() > 0 ? ("DV: " + nf.format(inv.getServiceCharge()) + "₫ ") : "" %>
                                    <%= inv.getUpgradeCharge() > 0 ? ("Nâng cấp: " + nf.format(inv.getUpgradeCharge()) + "₫ ") : "" %>
                                    <%= inv.getSurcharge() > 0 ? ("Phụ thu: " + nf.format(inv.getSurcharge()) + "₫") : "" %>
                                </small>
                            <% } %>
                        </td>
                        <td style="padding:10px; color:#1f4e37;">
                            <%= inv.getDepositDeducted() > 0 ? ("-" + nf.format(inv.getDepositDeducted()) + " ₫") : "0 ₫" %>
                        </td>
                        <td style="padding:10px; font-weight:600;"><%= nf.format(inv.getFinalPayable()) %> ₫</td>
                        <td style="padding:10px;"><%= nf.format(inv.getPaidAmount()) %> ₫</td>
                        <td style="padding:10px;">
                            <span class='badge <%= badgeClass %>'><%= inv.getPaymentStatus() %></span>
                        </td>
                    </tr>
                <%     }
                   } else { %>
                    <tr>
                        <td colspan="8" style="padding:24px; text-align:center; color:#888;">
                            Bạn chưa có hóa đơn nào.
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
        </div>
    </div>

    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06); margin-top:24px; min-width:0;">
        <h3 style="margin-top:0;">Dịch vụ phát sinh đã sử dụng</h3>
        <div class="table-wrap">
        <table class="table" style="width:100%; border-collapse:collapse;">
            <thead>
                <tr style="border-bottom:2px solid #eee; text-align:left;">
                    <th style="padding:10px;">Mã DV</th>
                    <th style="padding:10px;">Tên dịch vụ</th>
                    <th style="padding:10px;">Số lượng</th>
                    <th style="padding:10px;">Đơn giá</th>
                    <th style="padding:10px;">Thành tiền</th>
                    <th style="padding:10px;">Thời gian</th>
                </tr>
            </thead>
            <tbody>
                <% if (stayServices != null && !stayServices.isEmpty()) {
                       for (StayService ss : stayServices) { %>
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;"><%= ss.getServiceCode() %></td>
                        <td style="padding:10px;"><%= ss.getServiceName() %></td>
                        <td style="padding:10px;"><%= ss.getQuantity() %></td>
                        <td style="padding:10px;"><%= nf.format(ss.getUnitPrice()) %> ₫</td>
                        <td style="padding:10px; font-weight:600;"><%= nf.format(ss.getTotalPrice()) %> ₫</td>
                        <td style="padding:10px;"><%= ss.getUsedAt() %></td>
                    </tr>
                <%     }
                   } else { %>
                    <tr>
                        <td colspan="6" style="padding:20px; text-align:center; color:#888;">
                            Chưa có dịch vụ phát sinh nào.
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp"/>
