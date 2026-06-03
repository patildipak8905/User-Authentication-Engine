<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Activity Logs" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-journal-text me-2 text-primary"></i>Activity Logs
            <c:if test="${not empty filterUser}"> — ${filterUser.fullName}</c:if>
        </span>
        <c:if test="${not empty filterUser}">
            <a href="${pageContext.request.contextPath}/admin/logs"
               class="btn btn-outline-secondary btn-sm">
                <i class="bi bi-x me-1"></i>Clear Filter
            </a>
        </c:if>
    </div>

    <div class="page-body">
        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span><i class="bi bi-list-ul me-2"></i>All Events</span>
                <span class="badge bg-secondary">${logs.size()} record(s)</span>
            </div>
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${not empty logs}">
                        <div class="table-responsive">
                        <table class="table table-hover mb-0 audit-log-table">
                            <thead>
                                <tr>
                                    <th class="ps-4">User</th>
                                    <th>Action</th>
                                    <th>Resource</th>
                                    <th>IP Address</th>
                                    <th>Status</th>
                                    <th>Details</th>
                                    <th>Time</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="log" items="${logs}">
                                    <tr>
                                        <td class="ps-4">
                                            <c:choose>
                                                <c:when test="${not empty log.userEmail}">
                                                    <div style="font-size:13px;font-weight:500;color:#0f172a;">
                                                        ${not empty log.userFullName ? log.userFullName : log.userEmail}
                                                    </div>
                                                    <div style="font-size:11px;color:#94a3b8;">
                                                        ${not empty log.userFullName ? log.userEmail : ''}
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <span style="font-size:13px;color:#94a3b8;
                                                                 font-style:italic;">Anonymous</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Feature 8 — colored action badge per action type --%>
                                        <td>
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
                                                <c:when test="${log.action == 'LOGIN_FAILED'}">
                                                    <span class="badge"
                                                          style="background:#fee2e2;color:#dc2626;font-size:10px;">
                                                        LOGIN FAILED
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
                                                <c:when test="${log.action == 'USER_LOCKED'}">
                                                    <span class="badge"
                                                          style="background:#fee2e2;color:#dc2626;font-size:10px;">
                                                        LOCKED
                                                    </span>
                                                </c:when>
                                                <c:when test="${log.action == 'USER_UNLOCKED'}">
                                                    <span class="badge"
                                                          style="background:#dcfce7;color:#15803d;font-size:10px;">
                                                        UNLOCKED
                                                    </span>
                                                </c:when>
                                                <c:when test="${log.action == 'REGISTER'}">
                                                    <span class="badge"
                                                          style="background:#e0f2fe;color:#0284c7;font-size:10px;">
                                                        REGISTER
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

                                        <td style="font-size:12px;color:#64748b;max-width:140px;
                                                   overflow:hidden;text-overflow:ellipsis;
                                                   white-space:nowrap;">
                                            ${log.resource}
                                        </td>
                                        <td style="font-size:12px;color:#64748b;">
                                            ${log.ipAddress}
                                        </td>
                                        <td>
                                            <span class="badge bg-${log.statusBadgeClass}"
                                                  style="font-size:10px;">
                                                ${log.status}
                                            </span>
                                        </td>
                                        <td class="audit-details-cell" title="${log.details}">
                                            <c:choose>
                                                <c:when test="${not empty log.details}">
                                                    ${log.details}
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted fst-italic">No details</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="font-size:11px;color:#64748b;white-space:nowrap;">
                                            ${log.formattedTime}
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center py-5 text-muted">
                            <i class="bi bi-journal"
                               style="font-size:40px;color:#cbd5e1;"></i>
                            <p class="mt-3">No activity logs found.</p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<%@ include file="../common/footer.jsp" %>
