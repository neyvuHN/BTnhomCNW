<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Review, model.Stay, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/customer-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Stay> eligibleStays = (List<Stay>) request.getAttribute("eligibleStays");
    List<Review> myReviews = (List<Review>) request.getAttribute("myReviews");
    Integer preselectedStayId = (Integer) request.getAttribute("preselectedStayId");
    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
    String prevComment = ValidationUtils.esc(request.getParameter("comment"));
    String prevRating = request.getParameter("rating");
    int selectedStars = 5;
    if (prevRating != null) {
        try {
            int parsed = Integer.parseInt(prevRating);
            if (parsed >= 1 && parsed <= 5) selectedStars = parsed;
        } catch (Exception ignored) {}
    }
%>

<div class="page-header">
    <div>
        <div class="eyebrow">ĐÁNH GIÁ DỊCH VỤ · B9</div>
        <h2>Đánh giá sau lưu trú</h2>
        <p class="page-subtitle">Mỗi lượt lưu trú đã hoàn tất (CheckedOut) được đánh giá một lần. Xem lại nhận xét và phản hồi từ Aurore Boutique Hotel.</p>
    </div>
    <a class="btn btn-outline" href="<%= ctx %>/customer/bookings">Đơn đặt phòng của tôi</a>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<div class="split-detail-grid" style="grid-template-columns: minmax(320px, 1fr) minmax(360px, 1.35fr); align-items: start;">
    <div class="panel">
        <div class="eyebrow">GỬI ĐÁNH GIÁ MỚI</div>
        <h3 style="margin-bottom: 12px;">Lượt lưu trú chờ đánh giá</h3>

        <% if (eligibleStays != null && !eligibleStays.isEmpty()) { %>
            <form action="<%= ctx %>/customer/reviews" method="post">
                <input type="hidden" name="action" value="create">

                <div class="form-row">
                    <label for="rvStaySelect">Chọn phiếu lưu trú đã hoàn tất *</label>
                    <select id="rvStaySelect" name="stayId" required>
                        <% for (Stay st : eligibleStays) {
                            boolean sel = (preselectedStayId != null && preselectedStayId.intValue() == st.getStayId())
                                    || (preselectedStayId == null && eligibleStays.get(0).getStayId() == st.getStayId());
                            String checkInStr = st.getActualCheckIn() != null ? st.getActualCheckIn().toString().substring(0, 10) : "";
                            String checkOutStr = st.getActualCheckOut() != null ? st.getActualCheckOut().toString().substring(0, 10) : String.valueOf(st.getExpectedCheckOut());
                        %>
                            <option value="<%= st.getStayId() %>" <%= sel ? "selected" : "" %>>
                                <%= ValidationUtils.esc(st.getStayCode()) %> · P.<%= ValidationUtils.esc(st.getRoomNumber()) %> (<%= ValidationUtils.esc(st.getRoomTypeName()) %>) · <%= checkInStr %> &rarr; <%= checkOutStr %>
                            </option>
                        <% } %>
                    </select>
                </div>

                <div class="form-row">
                    <label>Mức độ hài lòng (Số sao) *</label>
                    <div id="starPicker" style="display: flex; gap: 8px; flex-wrap: wrap;">
                        <% for (int s = 5; s >= 1; s--) { %>
                            <label style='display: inline-flex; align-items: center; gap: 5px; padding: 6px 11px; border: 1px solid var(--border-subtle); border-radius: var(--radius-sm); cursor: pointer; background: <%= selectedStars == s ? "var(--bg-warm-tint)" : "var(--bg-surface)" %>;'>
                                <input type="radio" name="rating" value="<%= s %>" <%= selectedStars == s ? "checked" : "" %> style="margin: 0;">
                                <span style="color: #C98A1A; font-weight: 700;"><%= s %> &#9733;</span>
                            </label>
                        <% } %>
                    </div>
                </div>

                <div class="form-row">
                    <label for="rvComment">Nhận xét trải nghiệm của bạn *</label>
                    <textarea id="rvComment" name="comment" rows="4" maxlength="2000" required
                              placeholder="Chia sẻ cảm nhận về phòng nghỉ, vệ sinh, thái độ phục vụ và tiện nghi..."><%= prevComment %></textarea>
                </div>

                <button type="submit" class="btn" style="width: 100%;">Gửi đánh giá</button>
            </form>
        <% } else { %>
            <div style="padding: 16px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); font-size: 13.5px; color: var(--text-secondary); line-height: 1.6;">
                Bạn hiện không có lượt lưu trú đã hoàn tất (<strong>CheckedOut</strong>) nào chưa đánh giá.
                Sau khi làm thủ tục trả phòng, phiếu lưu trú sẽ xuất hiện tại đây để bạn gửi nhận xét.
            </div>
        <% } %>
    </div>

    <div class="panel">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px;">
            <div>
                <div class="eyebrow">LỊCH SỬ ĐÁNH GIÁ</div>
                <h3 style="margin: 0;">Đánh giá của tôi (<%= myReviews != null ? myReviews.size() : 0 %>)</h3>
            </div>
        </div>

        <% if (myReviews != null && !myReviews.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 14px;">
            <% for (Review rv : myReviews) {
                boolean isVisible = AppConstants.REVIEW_VISIBLE.equals(rv.getStatus());
            %>
                <div style="border: 1px solid var(--border-subtle); border-radius: var(--radius-md); padding: 14px 16px; background: var(--bg-surface);">
                    <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; flex-wrap: wrap;">
                        <div>
                            <strong style="font-size: 14.5px;"><%= ValidationUtils.esc(rv.getRoomTypeName()) %> · Phòng <%= ValidationUtils.esc(rv.getRoomNumber()) %></strong>
                            <div style="font-size: 12px; color: var(--text-muted); margin-top: 2px;">
                                Phiếu <%= ValidationUtils.esc(rv.getStayCode()) %> · Gửi lúc <%= rv.getCreatedAt() != null ? rv.getCreatedAt().toString().substring(0, 16) : "" %>
                            </div>
                        </div>
                        <div style="display: flex; gap: 6px; align-items: center;">
                            <span style="color: #C98A1A; font-weight: 700; font-size: 14px;">
                                <% for (int i = 1; i <= 5; i++) { %><%= i <= rv.getRating() ? "&#9733;" : "&#9734;" %><% } %>
                                (<%= rv.getRating() %>/5)
                            </span>
                            <span class='badge <%= isVisible ? "badge-success" : "badge-danger" %>'>
                                <%= isVisible ? "Đang hiển thị" : "Đã ẩn kiểm duyệt" %>
                            </span>
                        </div>
                    </div>

                    <p style="margin: 10px 0 0; font-size: 14px; color: var(--text-primary); line-height: 1.55;">
                        <%= ValidationUtils.esc(rv.getComment()) %>
                    </p>

                    <% if (rv.getStaffReply() != null && !rv.getStaffReply().trim().isEmpty()) { %>
                        <div style="margin-top: 12px; padding: 10px 12px; background: var(--bg-warm-tint); border-left: 3px solid var(--accent-primary); border-radius: var(--radius-sm);">
                            <div style="font-size: 12px; font-weight: 600; color: var(--accent-primary); margin-bottom: 4px;">
                                Phản hồi từ Aurore Hotel
                                <%= rv.getRepliedByName() != null ? ("(" + ValidationUtils.esc(rv.getRepliedByName()) + ")") : "" %>
                                <%= rv.getRepliedAt() != null ? (" · " + rv.getRepliedAt().toString().substring(0, 16)) : "" %>
                            </div>
                            <div style="font-size: 13.5px; color: var(--text-secondary); line-height: 1.5;">
                                <%= ValidationUtils.esc(rv.getStaffReply()) %>
                            </div>
                        </div>
                    <% } else { %>
                        <div style="margin-top: 10px; font-size: 12px; color: var(--text-muted); font-style: italic;">
                            Khách sạn chưa phản hồi đánh giá này.
                        </div>
                    <% } %>
                </div>
            <% } %>
            </div>
        <% } else { %>
            <div style="padding: 24px; text-align: center; color: var(--text-muted);">
                Bạn chưa gửi đánh giá nào.
            </div>
        <% } %>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/customer-footer.jsp" />
