<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.Room, model.RoomMaintenanceLog" %>
<%
    request.setAttribute("pageTitle", "Vệ sinh & Bảo trì phòng");
    List<Room> cleaningRooms = (List<Room>) request.getAttribute("cleaningRooms");
    List<Room> reportableRooms = (List<Room>) request.getAttribute("reportableRooms");
    List<RoomMaintenanceLog> logs = (List<RoomMaintenanceLog>) request.getAttribute("logs");
    String taskType = request.getAttribute("taskType") != null ? (String) request.getAttribute("taskType") : "all";
    String status = request.getAttribute("status") != null ? (String) request.getAttribute("status") : "all";
    String msg = request.getParameter("msg");
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="/WEB-INF/views/common/admin-header.jsp"/>

<div class="admin-page-header" style="margin-bottom:20px;">
    <h2 style="margin:0;">Vệ sinh & Bảo trì phòng (Housekeeping)</h2>
    <p style="margin:4px 0 0; color:#666;">Tiếp nhận phòng Cleaning → Available, ghi nhận sự cố Maintenance và theo dõi lịch sử bảo trì.</p>
</div>

<% if (msg != null && !msg.isEmpty()) { %>
    <div style="padding:12px 16px; background:#e8f5e9; color:#2e7d32; border-radius:6px; margin-bottom:16px;">
        <%= "cleaned".equals(msg) ? "Đã hoàn tất vệ sinh, phòng đã chuyển sang Available."
            : ("reported".equals(msg) ? "Đã ghi nhận sự cố, phòng chuyển sang Maintenance."
            : ("started".equals(msg) ? "Đã tiếp nhận công việc và chuyển sang trạng thái InProgress."
            : ("completed".equals(msg) ? "Đã hoàn tất bảo trì, phòng chuyển sang Available." : ""))) %>
    </div>
<% } %>
<% if (error != null && !error.isEmpty()) { %>
    <div style="padding:12px 16px; background:#ffebee; color:#c62828; border-radius:6px; margin-bottom:16px;">
        <%= error %>
    </div>
<% } %>

<div style="display:grid; grid-template-columns: 360px 1fr; gap:24px; align-items:start;">
    <div style="display:flex; flex-direction:column; gap:20px;">
        <!-- Phòng chờ dọn (Cleaning) -->
        <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
            <h3 style="margin-top:0;">Phòng cần vệ sinh (Cleaning)</h3>
            <% if (cleaningRooms != null && !cleaningRooms.isEmpty()) {
                   for (Room r : cleaningRooms) { %>
                <form method="post" action="<%= ctx %>/staff/housekeeping"
                      style="display:flex; justify-content:space-between; align-items:center; padding:8px 0; border-bottom:1px solid #f0f0f0;">
                    <input type="hidden" name="action" value="clean"/>
                    <input type="hidden" name="roomId" value="<%= r.getRoomId() %>"/>
                    <div>
                        <strong>Phòng <%= r.getRoomNumber() %></strong>
                        <div style="font-size:12px; color:#666;"><%= r.getRoomTypeName() %> - Tầng <%= r.getFloor() %></div>
                    </div>
                    <button type="submit" class="btn btn-sm btn-success">Hoàn tất dọn</button>
                </form>
            <%     }
               } else { %>
                <p style="color:#888; margin:0;">Không có phòng nào đang chờ vệ sinh.</p>
            <% } %>
        </div>

        <!-- Báo cáo sự cố bảo trì -->
        <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
            <h3 style="margin-top:0;">Ghi nhận sự cố (Maintenance)</h3>
            <form method="post" action="<%= ctx %>/staff/housekeeping">
                <input type="hidden" name="action" value="report"/>
                <div class="form-group" style="margin-bottom:12px;">
                    <label>Chọn phòng *</label>
                    <select name="roomId" class="form-control" required>
                        <option value="">-- Chọn phòng --</option>
                        <% if (reportableRooms != null) {
                               for (Room r : reportableRooms) { %>
                            <option value="<%= r.getRoomId() %>">
                                Phòng <%= r.getRoomNumber() %> (<%= r.getStatus() %>)
                            </option>
                        <%     }
                           } %>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:12px;">
                    <label>Mô tả sự cố *</label>
                    <textarea name="issueDescription" class="form-control" rows="3" required
                              placeholder="VD: Hỏng điều hòa, rò rỉ nước..."></textarea>
                </div>
                <div class="form-group" style="margin-bottom:12px;">
                    <label>Ghi chú</label>
                    <input type="text" name="notes" class="form-control" placeholder="Ghi chú thêm..."/>
                </div>
                <button type="submit" class="btn btn-warning" style="width:100%;">Chuyển sang Bảo trì</button>
            </form>
        </div>
    </div>

    <!-- Lịch sử vệ sinh & bảo trì -->
    <div class="card" style="padding:20px; background:#fff; border-radius:8px; box-shadow:0 2px 8px rgba(0,0,0,0.06);">
        <form method="get" action="<%= ctx %>/staff/housekeeping" style="display:flex; gap:10px; margin-bottom:16px;">
            <select name="taskType" class="form-control" style="width:180px;">
                <option value="all" <%= "all".equals(taskType) ? "selected" : "" %>>Tất cả loại</option>
                <option value="Cleaning" <%= "Cleaning".equals(taskType) ? "selected" : "" %>>Cleaning</option>
                <option value="Maintenance" <%= "Maintenance".equals(taskType) ? "selected" : "" %>>Maintenance</option>
            </select>
            <select name="status" class="form-control" style="width:180px;">
                <option value="all" <%= "all".equals(status) ? "selected" : "" %>>Tất cả trạng thái</option>
                <option value="Pending" <%= "Pending".equals(status) ? "selected" : "" %>>Pending</option>
                <option value="InProgress" <%= "InProgress".equals(status) ? "selected" : "" %>>InProgress</option>
                <option value="Completed" <%= "Completed".equals(status) ? "selected" : "" %>>Completed</option>
            </select>
            <button type="submit" class="btn btn-primary">Lọc</button>
        </form>

        <table class="table" style="width:100%; border-collapse:collapse;">
            <thead>
                <tr style="border-bottom:2px solid #eee; text-align:left;">
                    <th style="padding:10px;">Phòng</th>
                    <th style="padding:10px;">Loại</th>
                    <th style="padding:10px;">Mô tả</th>
                    <th style="padding:10px;">Trạng thái</th>
                    <th style="padding:10px; text-align:right;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (logs != null && !logs.isEmpty()) {
                       for (RoomMaintenanceLog log : logs) { %>
                    <tr style="border-bottom:1px solid #f0f0f0;">
                        <td style="padding:10px; font-weight:600;">Phòng <%= log.getRoomNumber() %></td>
                        <td style="padding:10px;"><%= log.getTaskType() %></td>
                        <td style="padding:10px;">
                            <div><%= log.getIssueDescription() != null ? log.getIssueDescription() : "" %></div>
                            <small style="color:#777;"><%= log.getNotes() != null ? log.getNotes() : "" %></small>
                        </td>
                        <td style="padding:10px;">
                            <span class='badge <%= "Completed".equals(log.getStatus()) ? "badge-success" : "badge-warning" %>'>
                                <%= log.getStatus() %>
                            </span>
                        </td>
                        <td style="padding:10px; text-align:right; white-space:nowrap;">
                            <% if ("Pending".equals(log.getStatus())) { %>
                                <form method="post" action="<%= ctx %>/staff/housekeeping" style="display:inline;">
                                    <input type="hidden" name="action" value="start"/>
                                    <input type="hidden" name="logId" value="<%= log.getLogId() %>"/>
                                    <button type="submit" class="btn btn-sm btn-secondary">Nhận việc</button>
                                </form>
                            <% } %>
                            <% if (!"Completed".equals(log.getStatus())) { %>
                                <form method="post" action="<%= ctx %>/staff/housekeeping" style="display:inline;">
                                    <input type="hidden" name="action" value="complete"/>
                                    <input type="hidden" name="logId" value="<%= log.getLogId() %>"/>
                                    <button type="submit" class="btn btn-sm btn-success">Hoàn tất</button>
                                </form>
                            <% } %>
                        </td>
                    </tr>
                <%     }
                   } else { %>
                    <tr>
                        <td colspan="5" style="padding:24px; text-align:center; color:#888;">
                            Chưa có lịch sử vệ sinh / bảo trì.
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/admin-footer.jsp"/>
