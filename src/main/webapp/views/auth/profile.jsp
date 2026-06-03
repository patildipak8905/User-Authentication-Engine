<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Profile" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<style>
.profile-avatar {
    width: 72px; height: 72px;
    background: linear-gradient(135deg, #3b82f6, #6366f1);
    border-radius: 50%;
    display: flex; align-items: center; justify-content: center;
    font-size: 28px; color: #fff; font-weight: 700;
    flex-shrink: 0;
}
.profile-tab-btn {
    padding: 9px 20px;
    border: 1px solid #e2e8f0;
    border-radius: 9px;
    background: #fff;
    font-size: 13.5px;
    color: #64748b;
    cursor: pointer;
    font-weight: 500;
    transition: all 0.15s;
    display: flex; align-items: center; gap: 7px;
}
.profile-tab-btn.active {
    background: #3b82f6;
    border-color: #3b82f6;
    color: #fff;
}
.profile-tab-btn:not(.active):hover {
    border-color: #6366f1;
    color: #6366f1;
}
.form-label-custom {
    font-size: 13px;
    font-weight: 600;
    color: #374151;
    margin-bottom: 6px;
    display: block;
}
.form-control-custom {
    width: 100%;
    padding: 9px 13px;
    border: 1px solid #e2e8f0;
    border-radius: 9px;
    font-size: 13.5px;
    color: #0f172a;
    outline: none;
    transition: border-color 0.15s, box-shadow 0.15s;
    background: #fff;
}
.form-control-custom:focus {
    border-color: #6366f1;
    box-shadow: 0 0 0 3px rgba(99,102,241,0.1);
}
.form-control-custom:disabled {
    background: #f8fafc;
    color: #94a3b8;
}
.strength-bar-wrap {
    height: 4px; background: #e2e8f0; border-radius: 4px; margin-top: 6px;
}
.strength-bar {
    height: 100%; border-radius: 4px;
    transition: width 0.3s, background 0.3s;
}
</style>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-person-circle me-2 text-primary"></i>My Profile
        </span>
    </div>

    <div class="page-body" style="max-width:680px;">

        <!-- Profile header card -->
        <div class="card mb-3" style="border-radius:14px;">
            <div class="card-body" style="padding:24px;">
                <div class="d-flex align-items-center gap-4">
                    <div class="profile-avatar">
                        ${fn:substring(profileUser.fullName, 0, 1)}
                    </div>
                    <div>
                        <h5 style="font-weight:700;color:#0f172a;margin:0 0 4px;">
                            ${profileUser.fullName}
                        </h5>
                        <div style="font-size:13px;color:#64748b;">
                            <i class="bi bi-envelope me-1"></i>${profileUser.email}
                        </div>
                        <div style="margin-top:6px;">
                            <span class="badge
                                <c:choose>
                                    <c:when test="${sessionScope.userRole == 'ADMIN'}">bg-danger</c:when>
                                    <c:when test="${sessionScope.userRole == 'MANAGER'}">bg-warning text-dark</c:when>
                                    <c:otherwise>bg-info</c:otherwise>
                                </c:choose>"
                                style="font-size:11px;">
                                ${sessionScope.userRole}
                            </span>
                            <span class="badge bg-success ms-1" style="font-size:11px;">
                                ${profileUser.status}
                            </span>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Alerts -->
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success alert-dismissible fade show" style="border-radius:10px;">
                <i class="bi bi-check-circle me-2"></i>${successMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" style="border-radius:10px;">
                <i class="bi bi-exclamation-triangle me-2"></i>${errorMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- Tabs -->
        <div class="d-flex gap-2 mb-3">
            <button class="profile-tab-btn ${empty activeTab or activeTab == 'profile' ? 'active' : ''}"
                    onclick="switchTab('profile')">
                <i class="bi bi-person"></i> Profile Info
            </button>
            <button class="profile-tab-btn ${activeTab == 'password' ? 'active' : ''}"
                    onclick="switchTab('password')">
                <i class="bi bi-lock"></i> Change Password
            </button>
        </div>

        <!-- Tab: Profile Info -->
        <div id="tabProfile" class="card" style="border-radius:14px;
             display:${empty activeTab or activeTab == 'profile' ? 'block' : 'none'};">
            <div class="card-body" style="padding:24px;">
                <h6 style="font-weight:700;color:#0f172a;margin-bottom:20px;">
                    <i class="bi bi-pencil-square me-2 text-primary"></i>Edit Profile
                </h6>
                <form method="post" action="${pageContext.request.contextPath}/profile">
                    <input type="hidden" name="action" value="updateProfile">

                    <div class="mb-3">
                        <label class="form-label-custom">Full Name</label>
                        <input type="text"
                               name="fullName"
                               class="form-control-custom"
                               value="${profileUser.fullName}"
                               placeholder="Enter your full name"
                               maxlength="100"
                               required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label-custom">Email Address</label>
                        <input type="email"
                               name="email"
                               class="form-control-custom"
                               value="${profileUser.email}"
                               placeholder="Enter your email"
                               required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label-custom">Role</label>
                        <input type="text"
                               class="form-control-custom"
                               value="${sessionScope.userRole}"
                               disabled>
                        <small style="color:#94a3b8;font-size:11px;">
                            Role is managed by admin
                        </small>
                    </div>

                    <div class="mb-3">
                        <label class="form-label-custom">Member Since</label>
                        <input type="text"
                               class="form-control-custom"
                               value="${profileUser.createdAt}"
                               disabled>
                    </div>

                    <button type="submit" class="btn btn-primary btn-sm" style="padding:8px 20px;">
                        <i class="bi bi-check-lg me-1"></i>Save Changes
                    </button>
                </form>
            </div>
        </div>

        <!-- Tab: Change Password -->
        <div id="tabPassword" class="card" style="border-radius:14px;
             display:${activeTab == 'password' ? 'block' : 'none'};">
            <div class="card-body" style="padding:24px;">
                <h6 style="font-weight:700;color:#0f172a;margin-bottom:20px;">
                    <i class="bi bi-shield-lock me-2 text-primary"></i>Change Password
                </h6>
                <form method="post" action="${pageContext.request.contextPath}/profile">
                    <input type="hidden" name="action" value="changePassword">

                    <div class="mb-3">
                        <label class="form-label-custom">Current Password</label>
                        <div style="position:relative;">
                            <input type="password"
                                   name="currentPassword"
                                   id="currentPassword"
                                   class="form-control-custom"
                                   placeholder="Enter current password"
                                   style="padding-right:40px;"
                                   required>
                            <i class="bi bi-eye-slash" id="toggleCurrent"
                               onclick="togglePwd('currentPassword','toggleCurrent')"
                               style="position:absolute;right:12px;top:50%;transform:translateY(-50%);
                                      cursor:pointer;color:#94a3b8;font-size:15px;"></i>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label-custom">New Password</label>
                        <div style="position:relative;">
                            <input type="password"
                                   name="newPassword"
                                   id="newPassword"
                                   class="form-control-custom"
                                   placeholder="Min 8 chars, upper, lower, digit, symbol"
                                   style="padding-right:40px;"
                                   oninput="checkStrength(this.value)"
                                   required>
                            <i class="bi bi-eye-slash" id="toggleNew"
                               onclick="togglePwd('newPassword','toggleNew')"
                               style="position:absolute;right:12px;top:50%;transform:translateY(-50%);
                                      cursor:pointer;color:#94a3b8;font-size:15px;"></i>
                        </div>
                        <div class="strength-bar-wrap">
                            <div class="strength-bar" id="strengthBar"
                                 style="width:0%;background:#e2e8f0;"></div>
                        </div>
                        <small id="strengthLabel"
                               style="font-size:11px;color:#94a3b8;"></small>
                    </div>

                    <div class="mb-4">
                        <label class="form-label-custom">Confirm New Password</label>
                        <div style="position:relative;">
                            <input type="password"
                                   name="confirmPassword"
                                   id="confirmPassword"
                                   class="form-control-custom"
                                   placeholder="Re-enter new password"
                                   style="padding-right:40px;"
                                   oninput="checkMatch()"
                                   required>
                            <i class="bi bi-eye-slash" id="toggleConfirm"
                               onclick="togglePwd('confirmPassword','toggleConfirm')"
                               style="position:absolute;right:12px;top:50%;transform:translateY(-50%);
                                      cursor:pointer;color:#94a3b8;font-size:15px;"></i>
                        </div>
                        <small id="matchLabel" style="font-size:11px;"></small>
                    </div>

                    <button type="submit" class="btn btn-primary btn-sm" style="padding:8px 20px;">
                        <i class="bi bi-shield-check me-1"></i>Change Password
                    </button>
                </form>
            </div>
        </div>

    </div>
</div>

<script>
function switchTab(tab) {
    document.getElementById('tabProfile').style.display  = tab === 'profile'  ? 'block' : 'none';
    document.getElementById('tabPassword').style.display = tab === 'password' ? 'block' : 'none';
    document.querySelectorAll('.profile-tab-btn').forEach(function(btn, i) {
        btn.classList.toggle('active', (i === 0 && tab === 'profile') || (i === 1 && tab === 'password'));
    });
}

function togglePwd(inputId, iconId) {
    var input = document.getElementById(inputId);
    var icon  = document.getElementById(iconId);
    if (input.type === 'password') {
        input.type = 'text';
        icon.className = icon.className.replace('eye-slash', 'eye');
    } else {
        input.type = 'password';
        icon.className = icon.className.replace('bi-eye', 'bi-eye-slash');
    }
}

function checkStrength(val) {
    var bar   = document.getElementById('strengthBar');
    var label = document.getElementById('strengthLabel');
    var score = 0;
    if (val.length >= 8)                        score++;
    if (/[A-Z]/.test(val))                      score++;
    if (/[a-z]/.test(val))                      score++;
    if (/[0-9]/.test(val))                      score++;
    if (/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(val)) score++;

    var configs = [
        { w:'0%',   bg:'#e2e8f0', txt:'' },
        { w:'20%',  bg:'#ef4444', txt:'Very weak' },
        { w:'40%',  bg:'#f97316', txt:'Weak' },
        { w:'60%',  bg:'#eab308', txt:'Fair' },
        { w:'80%',  bg:'#22c55e', txt:'Strong' },
        { w:'100%', bg:'#16a34a', txt:'Very strong' }
    ];
    var c = configs[score];
    bar.style.width      = c.w;
    bar.style.background = c.bg;
    label.textContent    = c.txt;
    label.style.color    = c.bg;

    checkMatch();
}

function checkMatch() {
    var np = document.getElementById('newPassword').value;
    var cp = document.getElementById('confirmPassword').value;
    var lbl = document.getElementById('matchLabel');
    if (!cp) { lbl.textContent = ''; return; }
    if (np === cp) {
        lbl.textContent = '✓ Passwords match';
        lbl.style.color = '#16a34a';
    } else {
        lbl.textContent = '✗ Passwords do not match';
        lbl.style.color = '#ef4444';
    }
}
</script>

<%@ include file="../common/footer.jsp" %>
