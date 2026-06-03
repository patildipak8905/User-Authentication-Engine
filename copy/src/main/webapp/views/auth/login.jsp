<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Login" />
<%@ include file="../common/header.jsp" %>

<!-- Navbar -->
<nav style="padding:14px 40px;background:#fff;border-bottom:1px solid #e2e8f0;
            display:flex;align-items:center;justify-content:space-between;">
    <a href="${pageContext.request.contextPath}/"
       style="display:flex;align-items:center;gap:10px;text-decoration:none;">
       <div style="width:32px;height:32px;background:#2563eb;border-radius:8px;
                   display:flex;align-items:center;justify-content:center;
                    color:#fff;font-size:16px;">
            <i class="bi bi-shield-lock-fill"></i>
        </div>
        <span style="font-size:16px;font-weight:700;color:#0f172a;">Auth Engine</span>
    </a>
    <a href="${pageContext.request.contextPath}/auth/register"
       style="font-size:13.5px;color:#2563eb;font-weight:500;text-decoration:none;">
        No account? Register here →
    </a>
</nav>

<div style="min-height:100vh;background:#f0f7ff;display:flex;align-items:center;justify-content:center;padding:40px 20px;">    <div class="auth-card">
        <div class="auth-logo"><i class="bi bi-shield-lock-fill"></i></div>
        <h4 style="font-weight:700;color:#0f172a;margin-bottom:4px;">Welcome back</h4>
        <p style="color:#64748b;font-size:14px;margin-bottom:24px;">Sign in to the Auth Engine portal</p>
        <c:if test="${not empty param.success}">
            <div class="alert alert-success py-2">
                <i class="bi bi-check-circle me-2"></i>${param.success}
            </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger py-2">
                <i class="bi bi-exclamation-triangle me-2"></i>${errorMessage}
            </div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/auth/login" novalidate>
            <div class="mb-3">
                <label class="form-label" style="font-size:13.5px;color:#374151;font-weight:500;">Email address</label>
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0">
                        <i class="bi bi-envelope text-secondary"></i>
                    </span>
                    <input type="email" name="email" class="form-control border-start-0"
                           placeholder="you@example.com"
                           value="${not empty emailValue ? emailValue : ''}"
                           required autofocus>
                </div>
            </div>
            <div class="mb-4">
                <label class="form-label" style="font-size:13.5px;color:#374151;font-weight:500;">Password</label>
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0">
                        <i class="bi bi-lock text-secondary"></i>
                    </span>
                    <input type="password" name="password" id="passwordField"
                           class="form-control border-start-0 border-end-0"
                           placeholder="Enter your password" required>
                    <span class="input-group-text bg-light border-start-0"
                          style="cursor:pointer;" onclick="togglePassword()">
                        <i class="bi bi-eye" id="eyeIcon"></i>
                    </span>
                </div>
            </div>
            <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                <i class="bi bi-box-arrow-in-right me-2"></i>Sign In
            </button>
        </form>
        <hr style="margin:20px 0;border-color:#e2e8f0;">
        <p class="text-center mb-0" style="font-size:13.5px;color:#64748b;">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/auth/register"
               style="color:#2563eb;text-decoration:none;font-weight:500;">Register here</a>
        </p>
        <div class="mt-3 p-3" style="background:#f8fafc;border-radius:8px;border:1px solid #e2e8f0;">
            <p class="mb-1" style="font-size:11px;font-weight:600;color:#64748b;text-transform:uppercase;">Demo Credentials</p>
            <p class="mb-1" style="font-size:12px;color:#374151;"><strong>Admin:</strong> admin@authengine.com / Admin@1234</p>
            <p class="mb-0" style="font-size:12px;color:#374151;"><strong>User:</strong> user@authengine.com / User@1234</p>
        </div>
    </div>
</div>
<script>
function togglePassword() {
    var f = document.getElementById('passwordField');
    var i = document.getElementById('eyeIcon');
    if (f.type === 'password') { f.type = 'text'; i.className = 'bi bi-eye-slash'; }
    else { f.type = 'password'; i.className = 'bi bi-eye'; }
}
</script>
<%@ include file="../common/footer.jsp" %>
