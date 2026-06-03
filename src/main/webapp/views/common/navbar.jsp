<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    String currentUri = request.getRequestURI();
    String role = (String) session.getAttribute("userRole");
    if (role == null) role = "";

    // Pending request count — only queried for ADMIN
    int pendingCount = 0;
    if ("ADMIN".equals(role)) {
        try {
            com.authengine.dao.impl.AccessRequestDAOImpl reqDao =
                new com.authengine.dao.impl.AccessRequestDAOImpl();
            pendingCount = reqDao.countPending();
        } catch (Exception ex) {
            pendingCount = 0;
        }
    }

    // My Requests count — pending requests for the current user (non-admin)
    int myPendingCount = 0;
    if (!"ADMIN".equals(role)) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            try {
                com.authengine.dao.impl.AccessRequestDAOImpl reqDao =
                    new com.authengine.dao.impl.AccessRequestDAOImpl();
                java.util.List<com.authengine.model.AccessRequest> myReqs =
                    reqDao.findByUserId(userId);
                for (com.authengine.model.AccessRequest r : myReqs) {
                    if ("PENDING".equals(r.getStatus())) myPendingCount++;
                }
            } catch (Exception ex) {
                myPendingCount = 0;
            }
        }
    }
%>
<div class="sidebar">
    <div class="sidebar-brand">
        <div style="display:flex;align-items:center;gap:10px;">
            <div style="width:32px;height:32px;background:#2563eb;border-radius:8px;
                        display:flex;align-items:center;justify-content:center;
                        color:#fff;font-size:16px;">
                <i class="bi bi-shield-lock-fill"></i>
            </div>
            <div>
                <h5>Auth Engine</h5>
                <small>Secure Document Portal</small>
            </div>
        </div>
    </div>

    <nav class="sidebar-nav">

        <%-- ── Documents section — visible to all roles ────── --%>
        <div class="sidebar-section">Documents</div>

        <a href="${pageContext.request.contextPath}/docs/list"
           class="sidebar-link <%= currentUri.contains("/docs/list") ? "active" : "" %>">
            <i class="bi bi-files"></i> All Documents
        </a>

        <c:if test="${sessionScope.userRole == 'ADMIN' or sessionScope.userRole == 'MANAGER'}">
            <a href="${pageContext.request.contextPath}/docs/upload"
               class="sidebar-link <%= currentUri.contains("/docs/upload") ? "active" : "" %>">
                <i class="bi bi-cloud-upload"></i> Upload Document
            </a>
        </c:if>

        <%-- ── My Requests — visible to all users, not just admin ──── --%>
        <div class="sidebar-section" style="margin-top:8px;">Access</div>

        <a href="${pageContext.request.contextPath}/docs/request-access"
           class="sidebar-link <%= currentUri.contains("/docs/request-access") ? "active" : "" %>">
            <i class="bi bi-shield-plus"></i> Request Access
        </a>

        <a href="${pageContext.request.contextPath}/docs/my-requests"
           class="sidebar-link <%= currentUri.contains("/docs/my-requests") ? "active" : "" %>"
           style="justify-content:flex-start;">
            <i class="bi bi-send"></i>
            <span style="flex:1;">My Requests</span>
            <% if (myPendingCount > 0) { %>
                <span style="background:#f59e0b;color:#fff;font-size:10px;
                             font-weight:700;padding:1px 7px;border-radius:10px;
                             line-height:16px;"><%= myPendingCount %></span>
            <% } %>
        </a>

        <%-- ── Admin section ────────────────────────────────── --%>
        <c:if test="${sessionScope.userRole == 'ADMIN'}">
            <div class="sidebar-section" style="margin-top:8px;">Admin</div>

            <a href="${pageContext.request.contextPath}/admin/dashboard"
               class="sidebar-link <%= currentUri.contains("/admin/dashboard") ? "active" : "" %>">
                <i class="bi bi-speedometer2"></i> Dashboard
            </a>

            <a href="${pageContext.request.contextPath}/admin/users"
               class="sidebar-link <%= currentUri.contains("/admin/users") ? "active" : "" %>">
                <i class="bi bi-people"></i> Manage Users
            </a>

            <a href="${pageContext.request.contextPath}/admin/permissions"
               class="sidebar-link <%= currentUri.contains("/admin/permissions") ? "active" : "" %>">
                <i class="bi bi-key"></i> Permissions
            </a>

            <%-- Access Requests with live pending badge --%>
            <a href="${pageContext.request.contextPath}/admin/requests"
               class="sidebar-link <%= currentUri.contains("/admin/requests") ? "active" : "" %>"
               style="justify-content:flex-start;">
                <i class="bi bi-inbox"></i>
                <span style="flex:1;">Access Requests</span>
                <% if (pendingCount > 0) { %>
                    <span style="background:#ef4444;color:#fff;font-size:10px;
                                 font-weight:700;padding:1px 7px;border-radius:10px;
                                 line-height:16px;"><%= pendingCount %></span>
                <% } %>
            </a>

            <a href="${pageContext.request.contextPath}/admin/logs"
               class="sidebar-link <%= currentUri.contains("/admin/logs") ? "active" : "" %>">
                <i class="bi bi-journal-text"></i> Activity Logs
            </a>
        </c:if>

    </nav>

    <%-- Footer: user info + last login + logout --%>
    <div style="padding:16px;border-top:1px solid #1e293b;">
        <div style="display:flex;align-items:center;gap:10px;margin-bottom:4px;">
            <div style="width:36px;height:36px;background:#1e293b;border-radius:50%;
                        display:flex;align-items:center;justify-content:center;
                        color:#94a3b8;font-size:16px;flex-shrink:0;">
                <i class="bi bi-person-fill"></i>
            </div>
            <div style="overflow:hidden;flex:1;min-width:0;">
                <div style="color:#f8fafc;font-size:13px;font-weight:500;
                            white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
                    ${sessionScope.userName}
                </div>
                <div style="color:#64748b;font-size:11px;">${sessionScope.userRole}</div>
            </div>
        </div>

        <c:if test="${not empty sessionScope.lastLogin}">
            <div style="font-size:10px;color:#475569;padding:4px 0 8px 46px;
                        white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
                Last login: ${sessionScope.lastLogin}
            </div>
        </c:if>

        <a href="${pageContext.request.contextPath}/profile"
           class="sidebar-link"
           style="padding:7px 12px;border-radius:8px;color:#94a3b8;margin-bottom:2px;">
            <i class="bi bi-person-gear"></i> My Profile
        </a>
        <a href="${pageContext.request.contextPath}/auth/logout"
           class="sidebar-link"
           style="padding:7px 12px;border-radius:8px;color:#ef4444;">
            <i class="bi bi-box-arrow-right"></i> Logout
        </a>
    </div>
</div>
