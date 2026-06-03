<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="View Document" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>
<div class="main-content">
    <div class="topbar">
        <span class="topbar-title"><i class="bi bi-file-earmark-text me-2 text-primary"></i>Document Details</span>
        <a href="${pageContext.request.contextPath}/docs/list" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back
        </a>
    </div>
    <div class="page-body">
        <c:choose>
            <c:when test="${not empty document}">
                <div class="row g-4">
                    <div class="col-md-8">
                        <div class="card">
                            <div class="card-header"><i class="bi bi-info-circle me-2"></i>Document Information</div>
                            <div class="card-body">
                                <h5 style="font-weight:700;color:#0f172a;">${document.title}</h5>
                                <p class="text-muted" style="font-size:13.5px;">
                                    ${not empty document.description ? document.description : 'No description provided.'}
                                </p>
                                <hr style="border-color:#e2e8f0;">
                                <div class="row g-3">
                                    <div class="col-6">
                                        <div style="font-size:11px;font-weight:600;text-transform:uppercase;color:#94a3b8;margin-bottom:4px;">File Name</div>
                                        <div style="font-size:13.5px;color:#374151;">${document.fileName}</div>
                                    </div>
                                    <div class="col-6">
                                        <div style="font-size:11px;font-weight:600;text-transform:uppercase;color:#94a3b8;margin-bottom:4px;">File Size</div>
                                        <div style="font-size:13.5px;color:#374151;">${document.readableFileSize}</div>
                                    </div>
                                    <div class="col-6">
                                        <div style="font-size:11px;font-weight:600;text-transform:uppercase;color:#94a3b8;margin-bottom:4px;">File Type</div>
                                        <div style="font-size:13.5px;color:#374151;">${document.fileExtension}</div>
                                    </div>
                                    <div class="col-6">
                                        <div style="font-size:11px;font-weight:600;text-transform:uppercase;color:#94a3b8;margin-bottom:4px;">Access Level</div>
                                        <span class="badge
                                            <c:choose>
                                                <c:when test="${document.accessLevel=='PUBLIC'}">bg-success</c:when>
                                                <c:when test="${document.accessLevel=='USER'}">bg-info</c:when>
                                                <c:when test="${document.accessLevel=='MANAGER'}">bg-warning text-dark</c:when>
                                                <c:otherwise>bg-danger</c:otherwise>
                                            </c:choose>">
                                            ${document.accessLevel}
                                        </span>
                                    </div>
                                    <div class="col-6">
                                        <div style="font-size:11px;font-weight:600;text-transform:uppercase;color:#94a3b8;margin-bottom:4px;">Uploaded By</div>
                                        <div style="font-size:13.5px;color:#374151;">${document.uploadedByName}</div>
                                    </div>
                                    <div class="col-6">
                                        <div style="font-size:11px;font-weight:600;text-transform:uppercase;color:#94a3b8;margin-bottom:4px;">Upload Date</div>
                                        <div style="font-size:13.5px;color:#374151;">${document.uploadedAt}</div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card">
                            <div class="card-header"><i class="bi bi-lightning me-2"></i>Actions</div>
                            <div class="card-body d-grid gap-2">
                                <c:if test="${sessionScope.userRole == 'ADMIN' or sessionScope.loggedInUser.hasPermission('DOWNLOAD_DOCUMENT')}">
                                    <a href="${pageContext.request.contextPath}/docs/download?id=${document.id}"
                                       class="btn btn-success">
                                        <i class="bi bi-download me-2"></i>Download File
                                    </a>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/docs/list" class="btn btn-outline-secondary">
                                    <i class="bi bi-arrow-left me-2"></i>Back to List
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-danger">Document not found or access denied.</div>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<%@ include file="../common/footer.jsp" %>
