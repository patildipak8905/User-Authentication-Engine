<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Upload Document" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>
<div class="main-content">
    <div class="topbar">
        <span class="topbar-title"><i class="bi bi-cloud-upload me-2 text-primary"></i>Upload Document</span>
        <a href="${pageContext.request.contextPath}/docs/list" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back
        </a>
    </div>
    <div class="page-body">
        <div class="row justify-content-center">
            <div class="col-md-7">
                <div class="card">
                    <div class="card-header"><i class="bi bi-file-earmark-plus me-2"></i>New Document</div>
                    <div class="card-body">
                        <c:if test="${not empty errorMessage}">
                            <div class="alert alert-danger py-2 mb-3">
                                <i class="bi bi-exclamation-triangle me-2"></i>${errorMessage}
                            </div>
                        </c:if>
                        <form method="post" action="${pageContext.request.contextPath}/docs/upload" enctype="multipart/form-data">
                            <div class="mb-3">
                                <label class="form-label" style="font-size:13.5px;font-weight:500;">Document Title *</label>
                                <input type="text" name="title" class="form-control"
                                       placeholder="Enter a descriptive title"
                                       value="${not empty titleValue ? titleValue : ''}"
                                       required maxlength="200">
                            </div>
                            <div class="mb-3">
                                <label class="form-label" style="font-size:13.5px;font-weight:500;">Description</label>
                                <textarea name="description" class="form-control" rows="3" placeholder="Optional description..."></textarea>
                            </div>
                            <div class="mb-3">
                                <label class="form-label" style="font-size:13.5px;font-weight:500;">Access Level *</label>
                                <select name="accessLevel" class="form-select" required>
                                    <option value="USER" selected>USER — All logged-in users</option>
                                    <option value="MANAGER">MANAGER — Managers and Admins only</option>
                                    <option value="ADMIN">ADMIN — Admins only</option>
                                    <option value="PUBLIC">PUBLIC — Everyone</option>
                                </select>
                            </div>
                            <div class="mb-4">
                                <label class="form-label" style="font-size:13.5px;font-weight:500;">File *</label>
                                <input type="file" name="file" class="form-control"
                                       accept=".pdf,.doc,.docx,.txt,.xlsx,.pptx"
                                       required onchange="showFileInfo(this)">
                                <div class="form-text">Allowed: PDF, DOC, DOCX, TXT, XLSX, PPTX — Max 10 MB</div>
                                <div id="fileInfo" class="mt-2" style="font-size:12px;color:#2563eb;display:none;"></div>
                            </div>
                            <div class="d-grid gap-2">
                                <button type="submit" class="btn btn-primary py-2">
                                    <i class="bi bi-cloud-upload me-2"></i>Upload Document
                                </button>
                                <a href="${pageContext.request.contextPath}/docs/list" class="btn btn-outline-secondary">Cancel</a>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script>
function showFileInfo(input) {
    var info = document.getElementById('fileInfo');
    if (input.files && input.files[0]) {
        var file = input.files[0];
        var size = (file.size / 1024 / 1024).toFixed(2);
        info.style.display = 'block';
        info.innerHTML = '<i class="bi bi-paperclip me-1"></i>' + file.name + ' (' + size + ' MB)';
    }
}
</script>
<%@ include file="../common/footer.jsp" %>
