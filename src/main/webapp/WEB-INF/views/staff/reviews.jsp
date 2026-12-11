<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Locale, dao.ReviewDAO, model.Review, model.RoomType, utils.AppConstants, utils.ValidationUtils" %>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp" />

<%
    String ctx = request.getContextPath();
    List<Review> reviews = (List<Review>) request.getAttribute("reviews");
    List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
    ReviewDAO.ReviewStats stats = (ReviewDAO.ReviewStats) request.getAttribute("stats");
    boolean isAdmin = Boolean.TRUE.equals(request.getAttribute("isAdmin"));

    String keyword = ValidationUtils.esc((String) request.getAttribute("keyword"));
    Integer selectedRating = (Integer) request.getAttribute("selectedRating");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String selectedReplyFilter = (String) request.getAttribute("selectedReplyFilter");
    Integer selectedRoomTypeId = (Integer) request.getAttribute("selectedRoomTypeId");
    String dateFrom = (String) request.getAttribute("dateFrom");
    String dateTo = (String) request.getAttribute("dateTo");

    String error = (String) request.getAttribute("ERROR");
    String success = (String) request.getAttribute("SUCCESS");
%>

<div class="page-header">
    <div>
        <div class="eyebrow">QUẢN LÝ ĐÁNH GIÁ · B9</div>
        <h2>Đánh giá &amp; Phản hồi khách hàng</h2>
        <p class="page-subtitle">
            Xem, tìm kiếm và phản hồi đánh giá sau lưu trú.
            <%= isAdmin ? "Admin có toàn quyền phản hồi và kiểm duyệt ẩn/hiện đánh giá." : "Staff có quyền xem và phản hồi đánh giá (kiểm duyệt ẩn/hiện chỉ dành cho Admin)." %>
        </p>
    </div>
</div>

<% if (success != null) { %><div class="success"><%= ValidationUtils.esc(success) %></div><% } %>
<% if (error != null) { %><div class="error"><%= ValidationUtils.esc(error) %></div><% } %>

<% if (stats != null) { %>
<div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin-bottom: 18px;">
    <div class="panel" style="margin-bottom: 0; padding: 14px 16px;">
        <div style="font-size: 11px; font-weight: 600; color: var(--text-muted); text-transform: uppercase;">Điểm trung bình (Visible)</div>
        <div style="font-family: var(--font-serif); font-size: 24px; font-weight: 700; color: #B87D08; margin-top: 4px;">
            <%= String.format(Locale.US, "%.1f", stats.getAverageRating()) %> &#9733;
        </div>
    </div>
    <div class="panel" style="margin-bottom: 0; padding: 14px 16px;">
        <div style="font-size: 11px; font-weight: 600; color: var(--text-muted); text-transform: uppercase;">Đang hiển thị</div>
        <div style="font-family: var(--font-serif); font-size: 24px; font-weight: 700; color: var(--success-text); margin-top: 4px;">
            <%= stats.getTotalVisible() %>
        </div>
    </div>
    <div class="panel" style="margin-bottom: 0; padding: 14px 16px;">
        <div style="font-size: 11px; font-weight: 600; color: var(--text-muted); text-transform: uppercase;">Đã ẩn kiểm duyệt</div>
        <div style="font-family: var(--font-serif); font-size: 24px; font-weight: 700; color: var(--danger-text); margin-top: 4px;">
            <%= stats.getTotalHidden() %>
        </div>
    </div>
    <div class="panel" style="margin-bottom: 0; padding: 14px 16px;">
        <div style="font-size: 11px; font-weight: 600; color: var(--text-muted); text-transform: uppercase;">Chưa phản hồi</div>
        <div style="font-family: var(--font-serif); font-size: 24px; font-weight: 700; color: var(--info-text); margin-top: 4px;">
            <%= stats.getUnrepliedCount() %>
        </div>
    </div>
</div>
<% } %>

<div class="panel">
    <div class="toolbar">
        <form class="filter-form" action="<%= ctx %>/staff/reviews" method="get">
            <input type="text" name="keyword" value="<%= keyword %>" placeholder="Tên khách, nội dung, mã phiếu, phòng..." style="min-width: 220px;">
            <select name="rating">
                <option value="">Tất cả số sao</option>
                <% for (int s = 5; s >= 1; s--) { %>
                    <option value="<%= s %>" <%= (selectedRating != null && selectedRating == s) ? "selected" : "" %>><%= s %> sao</option>
                <% } %>
            </select>
            <select name="roomTypeId">
                <option value="">Tất cả hạng phòng</option>
                <% if (roomTypes != null) {
                    for (RoomType rt : roomTypes) {
                        boolean sel = selectedRoomTypeId != null && selectedRoomTypeId.intValue() == rt.getRoomTypeId(); %>
                        <option value="<%= rt.getRoomTypeId() %>" <%= sel ? "selected" : "" %>><%= ValidationUtils.esc(rt.getTypeName()) %></option>
                <%  }
                   } %>
            </select>
            <select name="replyFilter">
                <option value="">Tất cả phản hồi</option>
                <option value="unreplied" <%= "unreplied".equals(selectedReplyFilter) ? "selected" : "" %>>Chưa phản hồi</option>
                <option value="replied" <%= "replied".equals(selectedReplyFilter) ? "selected" : "" %>>Đã phản hồi</option>
            </select>
            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="Visible" <%= "Visible".equals(selectedStatus) ? "selected" : "" %>>Visible (Hiển thị)</option>
                <option value="Hidden" <%= "Hidden".equals(selectedStatus) ? "selected" : "" %>>Hidden (Đã ẩn)</option>
            </select>
            <input type="date" name="dateFrom" value="<%= dateFrom %>" title="Từ ngày đánh giá">
            <input type="date" name="dateTo" value="<%= dateTo %>" title="Đến ngày đánh giá">
            <button type="submit" class="btn btn-sm">Lọc</button>
            <a class="btn btn-outline btn-sm" href="<%= ctx %>/staff/reviews">Đặt lại</a>
        </form>
        <div style="font-size: 13px; color: var(--text-muted);">Tổng: <strong><%= reviews != null ? reviews.size() : 0 %></strong> đánh giá</div>
    </div>

    <div class="table-wrap">
        <table class="bt-table">
            <thead>
                <tr>
                    <th>Khách hàng &amp; Lưu trú</th>
                    <th>Số sao &amp; Nội dung</th>
                    <th>Phản hồi khách sạn</th>
                    <th>Kiểm duyệt</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
            <% if (reviews != null && !reviews.isEmpty()) {
                for (Review rv : reviews) {
                    boolean isVisible = AppConstants.REVIEW_VISIBLE.equals(rv.getStatus());
                    boolean hasReply = rv.getStaffReply() != null && !rv.getStaffReply().trim().isEmpty();
            %>
                <tr>
                    <td style="min-width: 170px;">
                        <strong><%= ValidationUtils.esc(rv.getCustomerName()) %></strong>
                        <div style="font-size: 12px; color: var(--text-secondary);">
                            P.<%= ValidationUtils.esc(rv.getRoomNumber()) %> · <%= ValidationUtils.esc(rv.getRoomTypeName()) %>
                        </div>
                        <div style="font-size: 11.5px; color: var(--text-muted);">
                            <%= ValidationUtils.esc(rv.getStayCode()) %> · <%= rv.getCreatedAt() != null ? rv.getCreatedAt().toString().substring(0, 16) : "" %>
                        </div>
                    </td>
                    <td style="min-width: 240px;">
                        <div style="color: #C98A1A; font-weight: 700; margin-bottom: 4px;">
                            <% for (int i = 1; i <= 5; i++) { %><%= i <= rv.getRating() ? "&#9733;" : "&#9734;" %><% } %>
                            <span style="color: var(--text-secondary); font-size: 12px;">(<%= rv.getRating() %>/5)</span>
                        </div>
                        <div style="font-size: 13.5px; line-height: 1.5; color: var(--text-primary);">
                            <%= ValidationUtils.esc(rv.getComment()) %>
                        </div>
                    </td>
                    <td style="min-width: 230px;">
                        <% if (hasReply) { %>
                            <div style="padding: 8px 10px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); font-size: 13px; line-height: 1.45;">
                                <div><%= ValidationUtils.esc(rv.getStaffReply()) %></div>
                                <div style="font-size: 11px; color: var(--text-muted); margin-top: 4px;">
                                    Bởi <%= ValidationUtils.esc(rv.getRepliedByName() != null ? rv.getRepliedByName() : "Nhân viên") %>
                                    <%= rv.getRepliedAt() != null ? (" · " + rv.getRepliedAt().toString().substring(0, 16)) : "" %>
                                </div>
                            </div>
                        <% } else { %>
                            <span class="badge badge-warning">Chưa phản hồi</span>
                        <% } %>
                    </td>
                    <td>
                        <span class='badge <%= isVisible ? "badge-success" : "badge-danger" %>'>
                            <%= ValidationUtils.esc(rv.getStatus()) %>
                        </span>
                    </td>
                    <td style="min-width: 170px;">
                        <div style="display: flex; flex-direction: column; gap: 6px; align-items: flex-start;">
                            <button type="button" class="btn btn-outline btn-sm"
                                    onclick="openReplyModal(this)"
                                    data-id="<%= rv.getReviewId() %>"
                                    data-customer="<%= ValidationUtils.esc(rv.getCustomerName()) %>"
                                    data-stay="<%= ValidationUtils.esc(rv.getStayCode()) %>"
                                    data-comment="<%= ValidationUtils.esc(rv.getComment()) %>"
                                    data-reply="<%= ValidationUtils.esc(rv.getStaffReply()) %>">
                                <%= hasReply ? "Sửa phản hồi" : "Phản hồi" %>
                            </button>

                            <% if (isAdmin) { %>
                                <form action="<%= ctx %>/staff/reviews" method="post" style="display: inline;">
                                    <input type="hidden" name="action" value="moderate">
                                    <input type="hidden" name="reviewId" value="<%= rv.getReviewId() %>">
                                    <input type="hidden" name="newStatus" value="<%= isVisible ? "Hidden" : "Visible" %>">
                                    <button type="submit" class='btn btn-sm <%= isVisible ? "btn-danger" : "" %>'>
                                        <%= isVisible ? "Ẩn đánh giá" : "Hiển thị lại" %>
                                    </button>
                                </form>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <%  }
               } else { %>
                <tr>
                    <td colspan="5" style="text-align: center; color: var(--text-muted); padding: 24px;">
                        Chưa có đánh giá nào phù hợp với tiêu chí tìm kiếm.
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<div id="replyReviewModal" class="bt-modal-backdrop" onclick="if (event.target === this) closeModal('replyReviewModal')">
    <div class="bt-modal">
        <div class="bt-modal-header">
            <h3 id="rmTitle">Phản hồi đánh giá</h3>
            <button type="button" class="bt-modal-close" onclick="closeModal('replyReviewModal')">&times;</button>
        </div>
        <form action="<%= ctx %>/staff/reviews" method="post">
            <input type="hidden" name="action" value="reply">
            <input type="hidden" id="rmReviewId" name="reviewId" value="">
            <div class="bt-modal-body">
                <div style="padding: 10px 12px; background: var(--bg-warm-tint); border-radius: var(--radius-sm); margin-bottom: 14px; font-size: 13px;">
                    <div style="font-weight: 600; margin-bottom: 4px;" id="rmCustomerMeta"></div>
                    <div id="rmCustomerComment" style="color: var(--text-secondary);"></div>
                </div>
                <div class="form-row" style="margin-bottom: 0;">
                    <label for="rmReplyText">Nội dung phản hồi từ khách sạn *</label>
                    <textarea id="rmReplyText" name="staffReply" rows="4" maxlength="2000" required
                              placeholder="Cảm ơn quý khách đã lưu trú tại Aurore Boutique Hotel..."></textarea>
                </div>
            </div>
            <div class="bt-modal-footer">
                <button type="button" class="btn btn-outline btn-sm" onclick="closeModal('replyReviewModal')">Hủy</button>
                <button type="submit" class="btn btn-sm">Lưu phản hồi</button>
            </div>
        </form>
    </div>
</div>

<script>
function openReplyModal(btn) {
    var d = btn.dataset;
    document.getElementById('rmReviewId').value = d.id;
    document.getElementById('rmTitle').textContent = 'Phản hồi đánh giá (' + (d.stay || '') + ')';
    document.getElementById('rmCustomerMeta').textContent = 'Khách hàng: ' + (d.customer || '');
    document.getElementById('rmCustomerComment').textContent = d.comment || '';
    document.getElementById('rmReplyText').value = d.reply || '';
    openModal('replyReviewModal');
}
</script>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp" />
