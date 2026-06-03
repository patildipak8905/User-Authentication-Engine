<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Request Access" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-shield-plus me-2 text-primary"></i>Request Access
        </span>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/docs/my-requests"
               class="btn btn-outline-secondary btn-sm">
                <i class="bi bi-clock-history me-1"></i>My Requests
            </a>
            <a href="${pageContext.request.contextPath}/docs/list"
               class="btn btn-outline-secondary btn-sm">
                <i class="bi bi-arrow-left me-1"></i>Back
            </a>
        </div>
    </div>

    <div class="page-body">
        <div class="row justify-content-center">
            <div class="col-lg-7 col-md-9">

                <%-- Info banner --%>
                <div class="alert mb-4"
                     style="background:#eff6ff;border:1px solid #bfdbfe;
                            border-radius:8px;font-size:13px;color:#1d4ed8;">
                    <i class="bi bi-info-circle me-2"></i>
                    Select the permission you need, explain why, and an admin will
                    review your request. Approved permissions take effect immediately
                    on your next page load — no re-login needed.
                </div>

                <%-- Error message --%>
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger py-2 mb-3">
                        <i class="bi bi-exclamation-triangle me-2"></i>${errorMessage}
                    </div>
                </c:if>

                <div class="card">
                    <div class="card-header">
                        <i class="bi bi-key me-2"></i>New Access Request
                    </div>
                    <div class="card-body">
                        <form method="post"
                              action="${pageContext.request.contextPath}/docs/request-access">

                            <%-- ── Permission selector ─────────────────────── --%>
                            <div class="mb-3">
                                <label class="form-label fw-semibold">
                                    Permission Requested
                                    <span style="color:var(--danger);">*</span>
                                </label>

                                <%-- Visual permission cards — one per permission --%>
                                <div id="permCards"
                                     style="display:flex;flex-direction:column;gap:8px;
                                            margin-bottom:4px;">

                                    <%-- Each card is a styled radio button --%>

                                    <label class="perm-card"
                                           data-perm="VIEW_DOCUMENT">
                                        <input type="radio" name="permission"
                                               value="VIEW_DOCUMENT"
                                               ${requestedPermission == 'VIEW_DOCUMENT' ? 'checked' : ''}
                                               required>
                                        <div class="perm-icon" style="background:#eff6ff;">
                                            <i class="bi bi-eye" style="color:#2563eb;"></i>
                                        </div>
                                        <div class="perm-text">
                                            <strong>VIEW_DOCUMENT</strong>
                                            <span>View and read document details in the portal</span>
                                        </div>
                                    </label>

                                    <label class="perm-card"
                                           data-perm="DOWNLOAD_DOCUMENT">
                                        <input type="radio" name="permission"
                                               value="DOWNLOAD_DOCUMENT"
                                               ${requestedPermission == 'DOWNLOAD_DOCUMENT' ? 'checked' : ''}
                                               required>
                                        <div class="perm-icon" style="background:#f0fdf4;">
                                            <i class="bi bi-cloud-download" style="color:#16a34a;"></i>
                                        </div>
                                        <div class="perm-text">
                                            <strong>DOWNLOAD_DOCUMENT</strong>
                                            <span>Download document files to your device</span>
                                        </div>
                                    </label>

                                    <label class="perm-card"
                                           data-perm="UPLOAD_DOCUMENT">
                                        <input type="radio" name="permission"
                                               value="UPLOAD_DOCUMENT"
                                               ${requestedPermission == 'UPLOAD_DOCUMENT' ? 'checked' : ''}
                                               required>
                                        <div class="perm-icon" style="background:#fdf4ff;">
                                            <i class="bi bi-cloud-upload" style="color:#9333ea;"></i>
                                        </div>
                                        <div class="perm-text">
                                            <strong>UPLOAD_DOCUMENT</strong>
                                            <span>Upload new documents to the portal</span>
                                        </div>
                                    </label>

                                    <label class="perm-card"
                                           data-perm="DELETE_DOCUMENT">
                                        <input type="radio" name="permission"
                                               value="DELETE_DOCUMENT"
                                               ${requestedPermission == 'DELETE_DOCUMENT' ? 'checked' : ''}
                                               required>
                                        <div class="perm-icon" style="background:#fff1f2;">
                                            <i class="bi bi-trash" style="color:#e11d48;"></i>
                                        </div>
                                        <div class="perm-text">
                                            <strong>DELETE_DOCUMENT</strong>
                                            <span>Remove documents from the portal permanently</span>
                                        </div>
                                    </label>

                                    <label class="perm-card"
                                           data-perm="MANAGE_USERS">
                                        <input type="radio" name="permission"
                                               value="MANAGE_USERS"
                                               ${requestedPermission == 'MANAGE_USERS' ? 'checked' : ''}
                                               required>
                                        <div class="perm-icon" style="background:#fefce8;">
                                            <i class="bi bi-people" style="color:#ca8a04;"></i>
                                        </div>
                                        <div class="perm-text">
                                            <strong>MANAGE_USERS</strong>
                                            <span>Create, edit, lock and deactivate user accounts</span>
                                        </div>
                                    </label>

                                    <label class="perm-card"
                                           data-perm="ASSIGN_PERMISSION">
                                        <input type="radio" name="permission"
                                               value="ASSIGN_PERMISSION"
                                               ${requestedPermission == 'ASSIGN_PERMISSION' ? 'checked' : ''}
                                               required>
                                        <div class="perm-icon" style="background:#fff7ed;">
                                            <i class="bi bi-key" style="color:#ea580c;"></i>
                                        </div>
                                        <div class="perm-text">
                                            <strong>ASSIGN_PERMISSION</strong>
                                            <span>Grant or revoke permissions for other users</span>
                                        </div>
                                    </label>

                                    <label class="perm-card"
                                           data-perm="VIEW_LOGS">
                                        <input type="radio" name="permission"
                                               value="VIEW_LOGS"
                                               ${requestedPermission == 'VIEW_LOGS' ? 'checked' : ''}
                                               required>
                                        <div class="perm-icon" style="background:#f0fdf4;">
                                            <i class="bi bi-journal-text" style="color:#059669;"></i>
                                        </div>
                                        <div class="perm-text">
                                            <strong>VIEW_LOGS</strong>
                                            <span>View the system activity and audit log history</span>
                                        </div>
                                    </label>

                                </div>
                                <div class="form-text">
                                    Select the exact permission you need. Be honest —
                                    requesting unnecessary permissions will be rejected.
                                </div>
                            </div>

                            <%-- ── Reason ──────────────────────────────────── --%>
                            <div class="mb-3">
                                <label class="form-label fw-semibold">
                                    Reason
                                    <span style="color:var(--danger);">*</span>
                                </label>
                                <textarea name="reason"
                                          class="form-control"
                                          rows="4"
                                          placeholder="Explain clearly why you need this access.&#10;Example: I am working on Project Apollo and need to download the contract documents assigned to my team."
                                          required
                                          maxlength="500"></textarea>
                                <div class="form-text">
                                    <span id="charCount">0</span>/500 characters.
                                    Be specific — admin uses this to decide.
                                </div>
                            </div>

                            <%-- ── Access Duration ─────────────────────────── --%>
                            <div class="mb-4">
                                <label class="form-label fw-semibold">
                                    Requested Duration
                                </label>
                                <select name="durationDays" class="form-select">
                                    <option value="3">3 days — Short-term / trial</option>
                                    <option value="7" selected>7 days — One week (default)</option>
                                    <option value="14">14 days — Two weeks</option>
                                    <option value="30">30 days — One month</option>
                                    <option value="90">90 days — Three months (long-term)</option>
                                </select>
                                <div class="form-text">
                                    How long do you need this permission?
                                    Admin may adjust this before approving.
                                </div>
                            </div>

                            <%-- ── Submit buttons ──────────────────────────── --%>
                            <div class="d-grid gap-2">
                                <button type="submit" class="btn btn-primary py-2">
                                    <i class="bi bi-send me-2"></i>Submit Access Request
                                </button>
                                <a href="${pageContext.request.contextPath}/docs/list"
                                   class="btn btn-outline-secondary">
                                    Cancel
                                </a>
                            </div>

                        </form>
                    </div>
                </div>

            </div>
        </div>
    </div>
</div>

<%-- Styles for the permission card UI --%>
<style>
.perm-card {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 14px;
    border: 1.5px solid #e2e8f0;
    border-radius: 8px;
    cursor: pointer;
    transition: border-color 0.15s, background 0.15s;
    user-select: none;
}
.perm-card:hover {
    border-color: #93c5fd;
    background: #f8faff;
}
.perm-card input[type="radio"] {
    accent-color: #2563eb;
    width: 16px;
    height: 16px;
    flex-shrink: 0;
}
.perm-card.selected {
    border-color: #2563eb;
    background: #eff6ff;
}
.perm-icon {
    width: 38px;
    height: 38px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 17px;
    flex-shrink: 0;
}
.perm-text {
    display: flex;
    flex-direction: column;
    gap: 2px;
}
.perm-text strong {
    font-size: 12px;
    color: #0f172a;
    font-family: monospace;
    letter-spacing: 0.3px;
}
.perm-text span {
    font-size: 11px;
    color: #64748b;
}
</style>

<script>
// Highlight selected card on click
document.querySelectorAll('.perm-card').forEach(card => {
    const radio = card.querySelector('input[type="radio"]');
    if (radio.checked) card.classList.add('selected');
    card.addEventListener('click', () => {
        document.querySelectorAll('.perm-card').forEach(c => c.classList.remove('selected'));
        card.classList.add('selected');
    });
});

// Live character counter for reason textarea
const textarea = document.querySelector('textarea[name="reason"]');
const counter  = document.getElementById('charCount');
if (textarea && counter) {
    textarea.addEventListener('input', () => {
        counter.textContent = textarea.value.length;
        counter.style.color = textarea.value.length > 480 ? '#ef4444' : '#64748b';
    });
}
</script>

<%@ include file="../common/footer.jsp" %>
