<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Page Not Found" />
<%@ include file="../common/header.jsp" %>
<div style="min-height:100vh;display:flex;align-items:center;justify-content:center;background:#f1f5f9;">
    <div class="text-center" style="max-width:420px;padding:40px;">
        <div style="font-size:80px;color:#94a3b8;margin-bottom:16px;"><i class="bi bi-search"></i></div>
        <h2 style="font-weight:700;color:#0f172a;">404 — Page Not Found</h2>
        <p style="color:#64748b;margin:12px 0 28px;">The page you are looking for does not exist or has been moved.</p>
        <div class="d-flex gap-2 justify-content-center">
            <a href="${pageContext.request.contextPath}/" class="btn btn-primary">
    <i class="bi bi-house me-2"></i>Go Home
</a>
            <a href="javascript:history.back()" class="btn btn-outline-secondary">Go Back</a>
        </div>
    </div>
</div>
<%@ include file="../common/footer.jsp" %>
