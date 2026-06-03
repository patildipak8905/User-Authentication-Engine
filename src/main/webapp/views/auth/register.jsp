<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Register" />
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
    <a href="${pageContext.request.contextPath}/auth/login"
       style="font-size:13.5px;color:#2563eb;font-weight:500;text-decoration:none;">
        Already have account? Sign In →
    </a>
</nav>

<div class="auth-page" style="background:#f0f7ff;">
    <div class="auth-card" style="max-width:460px;">
        <div class="auth-logo"><i class="bi bi-person-plus-fill"></i></div>
        <h4 style="font-weight:700;color:#0f172a;margin-bottom:4px;">Create account</h4>
        <p style="color:#64748b;font-size:14px;margin-bottom:24px;">Register to access the secure document portal</p>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger py-2">
                <i class="bi bi-exclamation-triangle me-2"></i>${errorMessage}
            </div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/auth/register" novalidate>
            <div class="mb-3">
                <label class="form-label" style="font-size:13.5px;color:#374151;font-weight:500;">Full name</label>
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-person text-secondary"></i></span>
                    <input type="text" name="fullName" class="form-control border-start-0"
                           placeholder="Your full name"
                           value="${not empty fullNameValue ? fullNameValue : ''}"
                           required autofocus>
                </div>
            </div>
            <div class="mb-3">
                <label class="form-label" style="font-size:13.5px;color:#374151;font-weight:500;">Email address</label>
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-envelope text-secondary"></i></span>
                    <input type="email" name="email" class="form-control border-start-0"
                           placeholder="you@example.com"
                           value="${not empty emailValue ? emailValue : ''}"
                           required>
                </div>
            </div>
            <div class="mb-3">
                <label class="form-label" style="font-size:13.5px;color:#374151;font-weight:500;">Password</label>
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-lock text-secondary"></i></span>
                    <input type="password" name="password" id="pw1"
                           class="form-control border-start-0"
                           placeholder="Min 8 chars, upper, lower, number, symbol"
                           required oninput="checkStrength(this.value)">
                </div>
                <div id="strengthBar" class="mt-1" style="height:3px;border-radius:2px;width:0;transition:all 0.3s;"></div>
                <small id="strengthText" style="font-size:11px;"></small>
            </div>
            <div class="mb-4">
                <label class="form-label" style="font-size:13.5px;color:#374151;font-weight:500;">Confirm password</label>
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-lock-fill text-secondary"></i></span>
                    <input type="password" name="confirmPassword" id="pw2"
                           class="form-control border-start-0"
                           placeholder="Re-enter your password"
                           required oninput="checkMatch()">
                </div>
                <small id="matchText" style="font-size:11px;"></small>
            </div>
            <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                <i class="bi bi-person-check me-2"></i>Create Account
            </button>
        </form>
        <hr style="margin:20px 0;border-color:#e2e8f0;">
        <p class="text-center mb-0" style="font-size:13.5px;color:#64748b;">
            Already have an account?
            <a href="${pageContext.request.contextPath}/auth/login"
               style="color:#2563eb;text-decoration:none;font-weight:500;">Sign in</a>
        </p>
    </div>
</div>
<script>
function checkStrength(pw) {
    var bar = document.getElementById('strengthBar');
    var text = document.getElementById('strengthText');
    var score = 0;
    if (pw.length >= 8) score++;
    if (/[A-Z]/.test(pw)) score++;
    if (/[a-z]/.test(pw)) score++;
    if (/[0-9]/.test(pw)) score++;
    if (/[^A-Za-z0-9]/.test(pw)) score++;
    var colors = ['','#ef4444','#f97316','#eab308','#22c55e','#16a34a'];
    var labels = ['','Weak','Fair','Good','Strong','Very strong'];
    var widths = ['0%','20%','40%','60%','80%','100%'];
    bar.style.width = widths[score]; bar.style.background = colors[score];
    text.textContent = score > 0 ? labels[score] : ''; text.style.color = colors[score];
}
function checkMatch() {
    var pw1 = document.getElementById('pw1').value;
    var pw2 = document.getElementById('pw2').value;
    var text = document.getElementById('matchText');
    if (pw2.length === 0) { text.textContent = ''; return; }
    if (pw1 === pw2) { text.textContent = 'Passwords match'; text.style.color = '#22c55e'; }
    else { text.textContent = 'Passwords do not match'; text.style.color = '#ef4444'; }
}
</script>
<%@ include file="../common/footer.jsp" %>
