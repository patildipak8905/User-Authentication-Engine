<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Request Access" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-key me-2 text-primary"></i>Request Access
        </span>
        <a href="${pageContext.request.contextPath}/docs/list"
           class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back
        </a>
    </div>

    <div class="page-body">
        <div class="row justify-content-center">
            <div class="col-md-6">

                <%-- Info banner explaining what this form does --%>
                <div class="alert mb-4"
                     style="background:#EAE6FF;border:1px solid #C0B6F2;
                            border-radius:8px;font-size:13px;color:#403294;">
                    <i class="bi bi-info-circle me-2"></i>
                    You don't have permission for this action. Fill this form
                    to request access. An admin will review and approve or
                    reject your request. You will see the status in your
                    <strong>My Requests</strong> section.
                </div>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger py-2 mb-3">
                        <i class="bi bi-exclamation-triangle me-2"></i>${errorMessage}
                    </div>
                </c:if>

                <div class="card">
                    <div class="card-header">
                        <i class="bi bi-shield-plus me-2"></i>New Access Request
                    </div>
                    <div class="card-body">
                        <form method="post"
                              action="${pageContext.request.contextPath}/docs/request-access">

                            <%-- Permission being requested --%>
                            <div class="mb-3">
                                <label class="form-label">Permission Requested</label>
                                <select name="permission" class="form-select" required>
                                    <option value="DOWNLOAD_DOCUMENT"
                                        ${requestedPermission == 'DOWNLOAD_DOCUMENT' ? 'selected' : ''}>
                                        DOWNLOAD_DOCUMENT — Download files
                                    </option>
                                    <option value="UPLOAD_DOCUMENT"
                                        ${requestedPermission == 'UPLOAD_DOCUMENT' ? 'selected' : ''}>
                                        UPLOAD_DOCUMENT — Upload new files
                                    </option>
                                    <option value="DELETE_DOCUMENT"
                                        ${requestedPermission == 'DELETE_DOCUMENT' ? 'selected' : ''}>
                                        DELETE_DOCUMENT — Delete files
                                    </option>
                                    <option value="VIEW_DOCUMENT"
                                        ${requestedPermission == 'VIEW_DOCUMENT' ? 'selected' : ''}>
                                        VIEW_DOCUMENT — View document details
                                    </option>
                                </select>
                                <div class="form-text">
                                    Select the action you need access to.
                                </div>
                            </div>

                            <%-- Reason --%>
                            <div class="mb-3">
                                <label class="form-label">Reason <span style="color:var(--danger)">*</span></label>
                                <textarea name="reason" class="form-control" rows="4"
                                          placeholder="Explain why you need this access. Example: I have been assigned to Project X and need to download the contract documents."
                                          required maxlength="500"></textarea>
                                <div class="form-text">Be specific — admin will use this to decide.</div>
                            </div>

                            <%-- Duration --%>
                            <div class="mb-4">
                                <label class="form-label">Access Duration</label>
                                <select name="durationDays" class="form-select">
                                    <option value="3">3 days</option>
                                    <option value="7" selected>7 days</option>
                                    <option value="14">14 days</option>
                                    <option value="30">30 days</option>
                                    <option value="90">90 days (3 months)</option>
                                </select>
                                <div class="form-text">
                                    How long do you need this access?
                                    Admin can change this before approving.
                                </div>
                            </div>

                            <div class="d-grid gap-2">
                                <button type="submit" class="btn btn-primary py-2">
                                    <i class="bi bi-send me-2"></i>Submit Request
                                </button>
                                <a href="${pageContext.request.contextPath}/docs/list"
                                   class="btn btn-outline-secondary">Cancel</a>
                            </div>
                        </form>
                    </div>
                </div>

            </div>
        </div>
    </div>
</div>

<%@ include file="../common/footer.jsp" %>
