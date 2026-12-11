<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.NumberFormat, java.util.Locale, dao.LoyaltyDAO, model.Customer, model.LoyaltyTransaction, utils.ValidationUtils" %>
<%
    request.setAttribute("pageTitle", "Khách hàng thân thiết");
    Customer customer = (Customer) request.getAttribute("customer");
    List<LoyaltyTransaction> transactions = (List<LoyaltyTransaction>) request.getAttribute("transactions");
    LoyaltyDAO.LoyaltyPolicy policy = (LoyaltyDAO.LoyaltyPolicy) request.getAttribute("loyaltyPolicy");
    Double tierDiscountRateObj = (Double) request.getAttribute("tierDiscountRate");
    int tierDiscountPct = tierDiscountRateObj != null ? (int) Math.round(tierDiscountRateObj * 100) : 0;
    String error = (String) request.getAttribute("error");
    NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
%>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp"/>

<div class="container" style="padding:32px 16px; max-width:1000px; margin:0 auto;">
    <h2 style="margin-bottom:8px;">Chương trình Khách hàng thân thiết</h2>
    <p style="color:#666; margin-bottom:24px;">Theo dõi hạng thành viên, ưu đãi hiện tại, điểm tích lũy và lịch sử giao dịch điểm.</p>

    <% if (error != null && !error.isEmpty()) { %>
        <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
            <%= ValidationUtils.esc(error) %>
        </div>
    <% } %>

    <% if (customer != null) { %>
        <div style="display:grid; grid-template-columns: repeat(4, 1fr); gap:16px; margin-bottom:20px;">
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Hạng hiện tại</div>
                <div style="font-size:22px; font-weight:700; color:#1b4332; margin-top:4px;"><%= ValidationUtils.esc(customer.getLoyaltyTier()) %></div>
                <div style="font-size:12px; color:#2d6a4f; margin-top:4px;">Ưu đãi hiện tại: <strong><%= tierDiscountPct %>%</strong></div>
            </div>
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Hạng dự kiến năm tới</div>
                <div style="font-size:22px; font-weight:700; color:#2d6a4f; margin-top:4px;"><%= ValidationUtils.esc(customer.getNextYearTier() != null ? customer.getNextYearTier() : customer.getLoyaltyTier()) %></div>
            </div>
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Điểm tích lũy</div>
                <div style="font-size:22px; font-weight:700; color:#b45309; margin-top:4px;"><%= nf.format(customer.getLoyaltyPoints()) %> điểm</div>
            </div>
            <div class="card" style="padding:16px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
                <div style="font-size:13px; color:#666;">Chi tiêu năm <%= customer.getSpendingYear() %></div>
                <div style="font-size:20px; font-weight:700; margin-top:4px;"><%= nf.format(customer.getAnnualSpending()) %> ₫</div>
            </div>
        </div>
    <% } %>

    <% if (policy != null) { %>
        <div class="card" style="padding:16px 20px; background:#fbf8f3; border-radius:8px; border:1px solid #e6dfd5; margin-bottom:20px; font-size:13px; line-height:1.6;">
            <strong>Quy tắc tích điểm &amp; ưu đãi hiện hành:</strong>
            Tích <strong>1 điểm</strong> mỗi <strong><%= nf.format(policy.earnVndPerPoint) %>₫</strong> chi tiêu thực tế sau khi thanh toán đủ hóa đơn.
            Quy đổi <strong><%= policy.redeemPoints %> điểm = <%= nf.format(policy.redeemVnd) %>₫</strong> (tối đa <strong><%= Math.round(policy.maxRoomDiscountRate * 100) %>%</strong> tiền phòng).
            Ngưỡng thăng hạng năm tới: Silver &ge; <%= nf.format(policy.silverMinSpending) %>₫ (giảm <%= Math.round(policy.silverDiscountRate * 100) %>%),
            Gold &ge; <%= nf.format(policy.goldMinSpending) %>₫ (giảm <%= Math.round(policy.goldDiscountRate * 100) %>%),
            Platinum &ge; <%= nf.format(policy.platinumMinSpending) %>₫ (giảm <%= Math.round(policy.platinumDiscountRate * 100) %>%).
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
                        <td style="padding:10px; font-weight:600;"><%= ValidationUtils.esc(tx.getTransactionType()) %></td>
                        <td style="padding:10px;"><%= tx.getPointsChange() >= 0 ? ("+" + tx.getPointsChange()) : tx.getPointsChange() %> điểm</td>
                        <td style="padding:10px;"><%= tx.getDescription() != null ? ValidationUtils.esc(tx.getDescription()) : "" %></td>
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
