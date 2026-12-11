<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.NumberFormat, java.util.Locale, model.Customer, model.LoyaltyTransaction" %>
<%
    request.setAttribute("pageTitle", "Khách hàng thân thiết");
    Customer customer = (Customer) request.getAttribute("customer");
    List<LoyaltyTransaction> transactions = (List<LoyaltyTransaction>) request.getAttribute("transactions");
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
%>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp"/>

<div class="container" style="padding:32px 16px; max-width:1000px; margin:0 auto;">
    <h2 style="margin-bottom:8px;">Chương trình Khách hàng thân thiết</h2>
    <p style="color:#666; margin-bottom:24px;">Theo dõi hạng thành viên, điểm tích lũy và lịch sử giao dịch điểm.</p>

    <% if (error != null && !error.isEmpty()) { %>
        <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
            <%= error %>
        </div>
    <% } %>

    <% if (customer != null) { %>
        <div style="display:grid; grid-template-columns: repeat(4, 1fr); gap:16px; margin-bottom:24px;">
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Hạng hiện tại</div>
                <div style="font-size:22px; font-weight:700; color:#1b4332; margin-top:4px;"><%= customer.getLoyaltyTier() %></div>
            </div>
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Hạng dự kiến năm tới</div>
                <div style="font-size:22px; font-weight:700; color:#2d6a4f; margin-top:4px;"><%= customer.getNextYearTier() != null ? customer.getNextYearTier() : customer.getLoyaltyTier() %></div>
            </div>
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Điểm tích lũy</div>
                <div style="font-size:22px; font-weight:700; color:#b45309; margin-top:4px;"><%= nf.format(customer.getLoyaltyPoints()) %> đ</div>
            </div>
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Chi tiêu trong năm</div>
                <div style="font-size:20px; font-weight:700; margin-top:4px;"><%= nf.format(customer.getAnnualSpending()) %> ₫</div>
            </div>
        </div>
    <% } %>

    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <h3 style="margin-top:0;">Lịch sử giao dịch điểm</h3>
        <table class="table" style="width:100%; border-collapse:collapse;">
            <thead>
                <tr style="border-bottom:2px solid #eee; text-align:left;">
                    <th style="padding:10px;">Loại</th>
                    <th style="padding:10px;">Số điểm</th>
                    <th style="padding:10px;">Mô tả</th>
                    <th style="padding:10px;">Thời gian</th>
                </tr>
            </thead>
            <tbody>
                <% if (transactions != null && !transactions.isEmpty()) {
                       for (LoyaltyTransaction tx : transactions) { %>
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;"><%= tx.getTransactionType() %></td>
                        <td style="padding:10px;"><%= tx.getPointsChange() %></td>
                        <td style="padding:10px;"><%= tx.getDescription() != null ? tx.getDescription() : "" %></td>
                        <td style="padding:10px;"><%= tx.getCreatedAt() %></td>
                    </tr>
                <%     }
                   } else { %>
                    <tr>
                        <td colspan="4" style="padding:20px; text-align:center; color:#888;">
                            Chưa có giao dịch điểm nào.
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp"/>
