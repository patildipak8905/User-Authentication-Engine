<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Access Requests" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-inbox me-2 text-primary"></i>Access Requests
            <c:if test="${pendingCount > 0}">
                <span class="badge bg-danger ms-2" style="font-size:11px;">
                    ${pendingCount} pending
                </span>
            </c:if>
        </span>
        <span style="font-size:12px;color:#64748b;">
            Review and approve or reject user permission requests
        </span>
    </div>

    <div class="page-body">

        <c:if test="${not empty param.success}">
            <div class="alert alert-success alert-dismissible fade show mb-3">
                <i class="bi bi-check-circle me-2"></i>${param.success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="alert alert-danger alert-dismissible fade show mb-3">
                <i class="bi bi-exclamation-triangle me-2"></i>${param.error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span><i class="bi bi-list-ul me-2"></i>All Requests</span>
                <span class="badge bg-secondary">${accessRequests.size()} total</span>
            </div>
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${not empty accessRequests}">
                        <table class="table table-hover mb-0">
                            <thead>
                                <tr>
                                    <th class="ps-4">User</th>
                                    <th>Permission</th>
                                    <th>Reason</th>
                                    <th>Duration</th>
                                    <th>Status</th>
                                    <th>Submitted</th>
                                    <th class="text-center">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="req" items="${accessRequests}">
                                    <tr>
                                        <td class="ps-4">
                                            <div style="font-size:13px;font-weight:500;color:#0f172a;">
                                                ${req.userFullName}
                                            </div>
                                            <div style="font-size:11px;color:#94a3b8;">
                                                ${req.userEmail}
                                            </div>
                                        </td>

                                        <%-- Permission badge --%>
                                        <td>
                                            <span class="badge bg-dark"
                                                  style="font-size:10px;font-family:monospace;">
                                                ${req.permissionName}
                                            </span>
                                        </td>

                                        <%-- Reason text --%>
                                        <td style="font-size:12px;color:#374151;
                                                   max-width:200px;white-space:normal;">
                                            ${req.reason}
                                        </td>

                                        <%-- Duration --%>
                                        <td style="font-size:12px;color:#64748b;white-space:nowrap;">
                                            ${req.durationDays} days
                                        </td>

                                        <%-- Status --%>
                                        <td>
                                            <c:choose>
                                                <c:when test="${req.status == 'PENDING'}">
                                                    <span class="badge bg-warning text-dark"
                                                          style="font-size:10px;">PENDING</span>
                                                </c:when>
                                                <c:when test="${req.status == 'APPROVED'}">
                                                    <span class="badge bg-success"
                                                          style="font-size:10px;">APPROVED</span>
                                                    <c:if test="${not empty req.reviewerName}">
                                                        <div style="font-size:10px;color:#94a3b8;margin-top:2px;">
                                                            by ${req.reviewerName}
                                                        </div>
                                                    </c:if>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-danger"
                                                          style="font-size:10px;">REJECTED</span>
                                                    <c:if test="${not empty req.reviewerName}">
                                                        <div style="font-size:10px;color:#94a3b8;margin-top:2px;">
                                                            by ${req.reviewerName}
                                                        </div>
                                                    </c:if>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <%-- Submitted date --%>
                                        <td style="font-size:11px;color:#64748b;white-space:nowrap;">
                                            ${req.formattedRequestedAt}
                                        </td>

                                        <%-- Action buttons --%>
                                        <td class="text-center" style="white-space:nowrap;">
                                            <c:choose>

                                                <%-- PENDING: approve or reject --%>
                                                <c:when test="${req.status == 'PENDING'}">

                                                    <%-- Approve button --%>
                                                    <form method="post"
                                                          action="${pageContext.request.contextPath}/admin/requests"
                                                          style="display:inline;">
                                                        <input type="hidden" name="action"     value="approve">
                                                        <input type="hidden" name="id"         value="${req.id}">
                                                        <input type="hidden" name="reviewNote" value="Approved">
                                                        <button type="submit"
                                                                class="btn btn-sm btn-success me-1"
                                                                title="Approve and grant permission"
                                                                onclick="return confirm('Approve and grant [${req.permissionName}] to ${req.userFullName}?')">
                                                            <i class="bi bi-check2"></i> Approve
                                                        </button>
                                                    </form>

                                                    <%-- Reject button — opens modal --%>
                                                    <button type="button"
                                                            class="btn btn-sm btn-outline-danger"
                                                            title="Reject request"
                                                            onclick="openReject(${req.id}, '${req.userFullName}')">
                                                        <i class="bi bi-x"></i> Reject
                                                    </button>
                                                </c:when>

                                                <%-- APPROVED: allow admin to revoke --%>
                                                <c:when test="${req.status == 'APPROVED'}">
                                                    <form method="post"
                                                          action="${pageContext.request.contextPath}/admin/requests"
                                                          style="display:inline;">
                                                        <input type="hidden" name="action" value="revoke">
                                                        <input type="hidden" name="id"     value="${req.id}">
                                                        <button type="submit"
                                                                class="btn btn-sm btn-outline-warning"
                                                                title="Revoke this permission"
                                                                onclick="return confirm('Revoke [${req.permissionName}] from ${req.userFullName}? This will immediately remove their access.')">
                                                            <i class="bi bi-shield-x"></i> Revoke
                                                        </button>
                                                    </form>
                                                </c:when>

                                                <%-- REJECTED: show reviewed time --%>
                                                <c:otherwise>
                                                    <span style="font-size:11px;color:#94a3b8;">
                                                        ${req.formattedReviewedAt}
                                                    </span>
                                                </c:otherwise>

                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center py-5 text-muted">
                            <i class="bi bi-inbox" style="font-size:40px;color:#cbd5e1;"></i>
                            <p class="mt-3 mb-0">No access requests yet.</p>
                            <p style="font-size:12px;color:#94a3b8;">
                                They will appear here when users submit permission requests.
                            </p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

    </div>
</div>

<%-- Reject modal --%>
<div class="modal fade" id="rejectModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered" style="max-width:420px;">
        <div class="modal-content" style="border-radius:10px;">
            <div class="modal-header"
                 style="border-bottom:1px solid #e2e8f0;padding:14px 20px;">
                <h6 class="modal-title fw-bold">
                    <i class="bi bi-x-circle text-danger me-2"></i>Reject Request
                </h6>
                <button type="button" class="btn-close"
                        data-bs-dismiss="modal"></button>
            </div>
            <form method="post"
                  action="${pageContext.request.contextPath}/admin/requests"
                  id="rejectForm">
                <div class="modal-body" style="padding:20px;">
                    <input type="hidden" name="action" value="reject">
                    <input type="hidden" name="id"     id="rejectId">
                    <p style="font-size:13px;color:#374151;margin-bottom:12px;">
                        Rejecting request from
                        <strong id="rejectUserName"></strong>.
                        Optionally explain why — the user will see this note.
                    </p>
                    <label class="form-label">Reason for rejection (optional)</label>
                    <textarea name="reviewNote"
                              class="form-control"
                              rows="3"
                              placeholder="e.g. Not required for your current role."
                              maxlength="300"></textarea>
                </div>
                <div class="modal-footer" style="padding:12px 20px;">
                    <button type="button"
                            class="btn btn-outline-secondary btn-sm"
                            data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-danger btn-sm">
                        <i class="bi bi-x me-1"></i>Reject Request
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function openReject(id, name) {
    document.getElementById('rejectId').value              = id;
    document.getElementById('rejectUserName').textContent  = name;
    new bootstrap.Modal(document.getElementById('rejectModal')).show();
}
</script>

<%@ include file="../common/footer.jsp" %>
