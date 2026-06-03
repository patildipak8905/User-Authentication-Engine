<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Requests" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-send me-2 text-primary"></i>My Access Requests
        </span>
        <a href="${pageContext.request.contextPath}/docs/request-access"
           class="btn btn-primary btn-sm">
            <i class="bi bi-plus me-1"></i> New Request
        </a>
    </div>

    <div class="page-body">

        <%-- Success / Error flash messages --%>
        <c:if test="${not empty param.success}">
            <div class="alert alert-success alert-dismissible fade show mb-3">
                <i class="bi bi-check-circle me-2"></i>${param.success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show mb-3">
                <i class="bi bi-exclamation-triangle me-2"></i>${errorMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <%-- Summary stats row --%>
        <c:if test="${not empty myRequests}">
            <div class="row g-3 mb-4">

                <div class="col-md-4">
                    <div class="card" style="border-left:4px solid #f59e0b;">
                        <div class="card-body d-flex align-items-center gap-3 py-3">
                            <div style="width:40px;height:40px;background:#fef3c7;border-radius:10px;
                                        display:flex;align-items:center;justify-content:center;">
                                <i class="bi bi-hourglass-split" style="color:#d97706;font-size:18px;"></i>
                            </div>
                            <div>
                                <div style="font-size:22px;font-weight:700;color:#0f172a;">
                                    ${pendingCount}
                                </div>
                                <div style="font-size:12px;color:#64748b;">Pending Review</div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card" style="border-left:4px solid #22c55e;">
                        <div class="card-body d-flex align-items-center gap-3 py-3">
                            <div style="width:40px;height:40px;background:#dcfce7;border-radius:10px;
                                        display:flex;align-items:center;justify-content:center;">
                                <i class="bi bi-check-circle" style="color:#16a34a;font-size:18px;"></i>
                            </div>
                            <div>
                                <div style="font-size:22px;font-weight:700;color:#0f172a;">
                                    ${approvedCount}
                                </div>
                                <div style="font-size:12px;color:#64748b;">Approved</div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card" style="border-left:4px solid #ef4444;">
                        <div class="card-body d-flex align-items-center gap-3 py-3">
                            <div style="width:40px;height:40px;background:#fee2e2;border-radius:10px;
                                        display:flex;align-items:center;justify-content:center;">
                                <i class="bi bi-x-circle" style="color:#dc2626;font-size:18px;"></i>
                            </div>
                            <div>
                                <div style="font-size:22px;font-weight:700;color:#0f172a;">
                                    ${rejectedCount}
                                </div>
                                <div style="font-size:12px;color:#64748b;">Rejected</div>
                            </div>
                        </div>
                    </div>
                </div>

            </div>
        </c:if>

        <%-- Requests table --%>
        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span><i class="bi bi-list-ul me-2"></i>All My Requests</span>
                <span class="badge bg-secondary">${myRequests.size()} total</span>
            </div>
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${not empty myRequests}">
                        <table class="table table-hover mb-0">
                            <thead>
                                <tr>
                                    <th class="ps-4">Permission</th>
                                    <th>Reason</th>
                                    <th>Duration</th>
                                    <th>Status</th>
                                    <th>Admin Note</th>
                                    <th>Submitted</th>
                                    <th>Reviewed</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="req" items="${myRequests}">
                                    <tr>
                                        <%-- Permission name badge --%>
                                        <td class="ps-4">
                                            <span class="badge bg-dark"
                                                  style="font-size:10px;font-family:monospace;
                                                         letter-spacing:0.3px;">
                                                ${req.permissionName}
                                            </span>
                                            <div style="font-size:10px;color:#94a3b8;margin-top:3px;">
                                                <c:choose>
                                                    <c:when test="${req.permissionName == 'VIEW_DOCUMENT'}">View document details</c:when>
                                                    <c:when test="${req.permissionName == 'DOWNLOAD_DOCUMENT'}">Download files</c:when>
                                                    <c:when test="${req.permissionName == 'UPLOAD_DOCUMENT'}">Upload new files</c:when>
                                                    <c:when test="${req.permissionName == 'DELETE_DOCUMENT'}">Delete files</c:when>
                                                    <c:when test="${req.permissionName == 'MANAGE_USERS'}">Manage user accounts</c:when>
                                                    <c:when test="${req.permissionName == 'ASSIGN_PERMISSION'}">Assign permissions</c:when>
                                                    <c:when test="${req.permissionName == 'VIEW_LOGS'}">View audit logs</c:when>
                                                </c:choose>
                                            </div>
                                        </td>

                                        <%-- Reason --%>
                                        <td style="font-size:12px;color:#374151;
                                                   max-width:200px;white-space:normal;">
                                            ${req.reason}
                                        </td>

                                        <%-- Duration --%>
                                        <td style="font-size:12px;color:#64748b;white-space:nowrap;">
                                            ${req.durationDays} days
                                        </td>

                                        <%-- Status badge --%>
                                        <td>
                                            <c:choose>
                                                <c:when test="${req.status == 'PENDING'}">
                                                    <span class="badge bg-warning text-dark"
                                                          style="font-size:10px;">
                                                        <i class="bi bi-hourglass-split me-1"></i>PENDING
                                                    </span>
                                                    <div style="font-size:10px;color:#94a3b8;margin-top:2px;">
                                                        Awaiting admin review
                                                    </div>
                                                </c:when>
                                                <c:when test="${req.status == 'APPROVED'}">
                                                    <span class="badge bg-success"
                                                          style="font-size:10px;">
                                                        <i class="bi bi-check-circle me-1"></i>APPROVED
                                                    </span>
                                                    <c:if test="${not empty req.reviewerName}">
                                                        <div style="font-size:10px;color:#94a3b8;margin-top:2px;">
                                                            by ${req.reviewerName}
                                                        </div>
                                                    </c:if>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-danger"
                                                          style="font-size:10px;">
                                                        <i class="bi bi-x-circle me-1"></i>REJECTED
                                                    </span>
                                                    <c:if test="${not empty req.reviewerName}">
                                                        <div style="font-size:10px;color:#94a3b8;margin-top:2px;">
                                                            by ${req.reviewerName}
                                                        </div>
                                                    </c:if>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Admin review note --%>
                                        <td style="font-size:12px;color:#64748b;
                                                   max-width:160px;white-space:normal;">
                                            <c:choose>
                                                <c:when test="${not empty req.reviewNote}">
                                                    ${req.reviewNote}
                                                </c:when>
                                                <c:otherwise>
                                                    <span style="color:#cbd5e1;font-style:italic;">—</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Submitted at --%>
                                        <td style="font-size:11px;color:#64748b;white-space:nowrap;">
                                            ${req.formattedRequestedAt}
                                        </td>

                                        <%-- Reviewed at --%>
                                        <td style="font-size:11px;color:#64748b;white-space:nowrap;">
                                            <c:choose>
                                                <c:when test="${not empty req.reviewedAt}">
                                                    ${req.formattedReviewedAt}
                                                </c:when>
                                                <c:otherwise>
                                                    <span style="color:#cbd5e1;font-style:italic;">Not yet</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:when>
                    <c:otherwise>
                        <%-- Empty state --%>
                        <div class="text-center py-5">
                            <i class="bi bi-send" style="font-size:48px;color:#cbd5e1;"></i>
                            <p class="mt-3 mb-1"
                               style="font-size:15px;font-weight:500;color:#374151;">
                                No requests submitted yet
                            </p>
                            <p style="font-size:13px;color:#94a3b8;margin-bottom:20px;">
                                If you need access to a document action, submit a request
                                and an admin will review it.
                            </p>
                            <a href="${pageContext.request.contextPath}/docs/request-access"
                               class="btn btn-primary btn-sm">
                                <i class="bi bi-plus me-1"></i>Submit First Request
                            </a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <%-- Info box about how it works --%>
        <div class="mt-4"
             style="background:#f0f9ff;border:1px solid #bae6fd;border-radius:8px;
                    padding:14px 18px;font-size:13px;color:#0369a1;">
            <i class="bi bi-info-circle me-2"></i>
            <strong>How Access Requests Work:</strong>
            Submit a request with the permission you need and a reason.
            An admin will review it and either <strong>approve</strong> (granting the permission immediately)
            or <strong>reject</strong> it with an explanatory note.
            Approved permissions take effect on your next page load — no re-login required.
        </div>

    </div>
</div>

<%@ include file="../common/footer.jsp" %>
