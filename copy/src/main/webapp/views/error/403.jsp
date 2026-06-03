<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Access Denied" />
<%@ include file="../common/header.jsp" %>
<div style="min-height:100vh;display:flex;align-items:center;justify-content:center;background:#f1f5f9;">
    <div class="text-center" style="max-width:420px;padding:40px;">
        <div style="font-size:80px;color:#ef4444;margin-bottom:16px;"><i class="bi bi-shield-x"></i></div>
        <h2 style="font-weight:700;color:#0f172a;">403 — Access Denied</h2>
        <p style="color:#64748b;margin:12px 0 28px;">
            You do not have permission to access this page.
            <c:if test="${not empty sessionScope.userRole}">Your current role is <strong>${sessionScope.userRole}</strong>.</c:if>
        </p>
        <div class="d-flex gap-2 justify-content-center flex-wrap">
    <a href="${pageContext.request.contextPath}/docs/request-access"
       class="btn btn-primary">
        <i class="bi bi-key me-2"></i>Request Access
    </a>
    <a href="${pageContext.request.contextPath}/" class="btn btn-outline-secondary">
        Go Home
    </a>
</div>
    </div>
</div>
<%@ include file="../common/footer.jsp" %>
