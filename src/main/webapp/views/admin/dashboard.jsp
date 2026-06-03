<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-speedometer2 me-2 text-primary"></i>Admin Dashboard
        </span>
        <span style="font-size:12px;color:#64748b;">
            Welcome back, <strong>${sessionScope.userName}</strong>
        </span>
    </div>

    <div class="page-body">

        <%-- ── 4 Stat Cards ── --%>
        <div class="row g-3 mb-4">

            <div class="col-md-3">
                <div class="stat-card">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-value">${stats.totalUsers}</div>
                            <div class="stat-label">Total Users</div>
                        </div>
                        <div class="stat-icon" style="background:#dbeafe;">
                            <i class="bi bi-people-fill text-primary"></i>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-md-3">
                <div class="stat-card">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-value">${stats.totalDocuments}</div>
                            <div class="stat-label">Total Documents</div>
                        </div>
                        <div class="stat-icon" style="background:#dcfce7;">
                            <i class="bi bi-files text-success"></i>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-md-3">
                <div class="stat-card">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-value">${stats.totalLogs}</div>
                            <div class="stat-label">Activity Logs</div>
                        </div>
                        <div class="stat-icon" style="background:#fef3c7;">
                            <i class="bi bi-journal-text" style="color:#b45309;"></i>
                        </div>
                    </div>
                </div>
            </div>

            <%-- 4th card — Pending Requests --%>
            <div class="col-md-3">
                <div class="stat-card" style="border-left: 3px solid
                    ${stats.pendingRequests > 0 ? '#ef4444' : '#e2e8f0'};">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-value"
                                 style="color:${stats.pendingRequests > 0 ? '#ef4444' : '#0f172a'};">
                                ${stats.pendingRequests}
                            </div>
                            <div class="stat-label">Pending Requests</div>
                            <c:if test="${stats.pendingRequests > 0}">
                                <a href="${pageContext.request.contextPath}/admin/requests"
                                   style="font-size:11px;color:#ef4444;text-decoration:none;
                                          font-weight:500;">
                                    Review now →
                                </a>
                            </c:if>
                        </div>
                        <div class="stat-icon"
                             style="background:${stats.pendingRequests > 0 ? '#fee2e2' : '#f1f5f9'};">
                            <i class="bi bi-inbox"
                               style="color:${stats.pendingRequests > 0 ? '#ef4444' : '#94a3b8'};"></i>
                        </div>
                    </div>
                </div>
            </div>

        </div>

        <div class="row g-3">

            <%-- ── Pending requests inbox panel ── --%>
            <div class="col-md-5">
                <div class="card h-100">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span>
                            <i class="bi bi-inbox me-2"></i>Access Requests
                            <c:if test="${stats.pendingRequests > 0}">
                                <span class="badge bg-danger ms-1"
                                      style="font-size:10px;">
                                    ${stats.pendingRequests} pending
                                </span>
                            </c:if>
                        </span>
                        <a href="${pageContext.request.contextPath}/admin/requests"
                           class="btn btn-sm btn-outline-primary">View All</a>
                    </div>
                    <div class="card-body p-0">
                        <c:choose>
                            <c:when test="${not empty pendingList}">
                                <c:forEach var="req" items="${pendingList}" end="4">
                                    <div style="padding:12px 16px;border-bottom:1px solid #f1f5f9;
                                                display:flex;align-items:flex-start;gap:10px;">
                                        <div style="width:8px;height:8px;background:#f59e0b;
                                                    border-radius:50%;margin-top:5px;flex-shrink:0;"></div>
                                        <div style="flex:1;min-width:0;">
                                            <div style="font-size:13px;font-weight:500;color:#0f172a;">
                                                ${req.userFullName}
                                            </div>
                                            <div style="font-size:11px;color:#64748b;margin-top:1px;">
                                                Wants: <strong>${req.permissionName}</strong>
                                                &nbsp;·&nbsp;${req.durationDays} days
                                            </div>
                                            <div style="font-size:11px;color:#94a3b8;margin-top:2px;
                                                        white-space:nowrap;overflow:hidden;
                                                        text-overflow:ellipsis;">
                                                ${req.reason}
                                            </div>
                                        </div>
                                        <%-- Quick approve from dashboard --%>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/admin/requests"
                                              style="flex-shrink:0;">
                                            <input type="hidden" name="action"     value="approve">
                                            <input type="hidden" name="id"         value="${req.id}">
                                            <input type="hidden" name="reviewNote" value="Approved from dashboard">
                                            <button type="submit"
                                                    class="btn btn-sm btn-success"
                                                    style="font-size:11px;padding:3px 8px;"
                                                    onclick="return confirm('Approve this request?')">
                                                <i class="bi bi-check2"></i>
                                            </button>
                                        </form>
                                    </div>
                                </c:forEach>
                                <c:if test="${pendingList.size() > 5}">
                                    <div style="padding:10px 16px;font-size:12px;color:#64748b;
                                                text-align:center;">
                                        <a href="${pageContext.request.contextPath}/admin/requests">
                                            + ${pendingList.size() - 5} more pending requests
                                        </a>
                                    </div>
                                </c:if>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-4 text-muted" style="font-size:13px;">
                                    <i class="bi bi-check-circle"
                                       style="font-size:28px;color:#86efac;display:block;
                                              margin-bottom:8px;"></i>
                                    No pending requests
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <%-- ── Recent Activity ── --%>
            <div class="col-md-7">
                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-activity me-2"></i>Recent Activity</span>
                        <a href="${pageContext.request.contextPath}/admin/logs"
                           class="btn btn-sm btn-outline-primary">View All</a>
                    </div>
                    <div class="card-body p-0">
                        <c:choose>
                            <c:when test="${not empty recentLogs}">
                                <table class="table table-hover mb-0">
                                    <thead>
                                        <tr>
                                            <th class="ps-3">User</th>
                                            <th>Action</th>
                                            <th>Status</th>
                                            <th>Time</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="log" items="${recentLogs}">
                                            <tr>
                                                <td class="ps-3">
                                                    <c:choose>
                                                        <c:when test="${not empty log.userEmail}">
                                                            <div style="font-size:13px;font-weight:500;">
                                                                ${not empty log.userFullName ? log.userFullName : log.userEmail}
                                                            </div>
                                                            <div style="font-size:11px;color:#94a3b8;">
                                                                ${log.ipAddress}
                                                            </div>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span style="font-size:13px;color:#94a3b8;
                                                                         font-style:italic;">Anonymous</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <%-- Feature 8: colored action badges --%>
                                                    <c:choose>
                                                        <c:when test="${log.action == 'LOGIN'}">
                                                            <span class="badge"
                                                                  style="background:#dbeafe;color:#1d4ed8;font-size:10px;">
                                                                LOGIN
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${log.action == 'LOGOUT'}">
                                                            <span class="badge"
                                                                  style="background:#f1f5f9;color:#64748b;font-size:10px;">
                                                                LOGOUT
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${log.action == 'DOWNLOAD_DOCUMENT'}">
                                                            <span class="badge"
                                                                  style="background:#ede9fe;color:#6d28d9;font-size:10px;">
                                                                DOWNLOAD
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${log.action == 'UPLOAD_DOCUMENT'}">
                                                            <span class="badge"
                                                                  style="background:#dcfce7;color:#15803d;font-size:10px;">
                                                                UPLOAD
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${log.action == 'DELETE_DOCUMENT'}">
                                                            <span class="badge"
                                                                  style="background:#fee2e2;color:#dc2626;font-size:10px;">
                                                                DELETE
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${log.action == 'VIEW_DOCUMENT'}">
                                                            <span class="badge"
                                                                  style="background:#e0f2fe;color:#0284c7;font-size:10px;">
                                                                VIEW
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${log.action == 'PERMISSION_CHANGE'}">
                                                            <span class="badge"
                                                                  style="background:#fef3c7;color:#b45309;font-size:10px;">
                                                                PERMISSION
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge bg-secondary"
                                                                  style="font-size:10px;">
                                                                ${log.action}
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <span class="badge bg-${log.statusBadgeClass}"
                                                          style="font-size:10px;">
                                                        ${log.status}
                                                    </span>
                                                </td>
                                                <td style="font-size:11px;color:#64748b;
                                                           white-space:nowrap;">
                                                    ${log.formattedTime}
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-4 text-muted"
                                     style="font-size:13px;">No activity logs yet.</div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

        </div>
    </div>
</div>

<%@ include file="../common/footer.jsp" %>
