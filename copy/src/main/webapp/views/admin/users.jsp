<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage Users" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>

<div class="main-content">
    <div class="topbar">
        <span class="topbar-title"><i class="bi bi-people me-2 text-primary"></i>Manage Users</span>
    </div>
    <div class="page-body">
        <c:if test="${not empty param.success}">
            <div class="alert alert-success alert-dismissible fade show">
                <i class="bi bi-check-circle me-2"></i>${param.success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="alert alert-danger alert-dismissible fade show">
                <i class="bi bi-exclamation-triangle me-2"></i>${param.error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- Search & Filter Bar -->
        <div style="display:flex;gap:10px;flex-wrap:wrap;margin-bottom:16px;align-items:center;">
            <div style="position:relative;flex:1;min-width:200px;">
                <i class="bi bi-search" style="position:absolute;left:11px;top:50%;transform:translateY(-50%);color:#94a3b8;pointer-events:none;"></i>
                <input type="text" id="userSearch"
                       placeholder="Search by name or email…"
                       oninput="filterUsers()"
                       style="width:100%;padding:8px 12px 8px 34px;border:1px solid #e2e8f0;
                              border-radius:9px;font-size:13.5px;outline:none;color:#0f172a;
                              transition:border-color .15s,box-shadow .15s;"
                       onfocus="this.style.borderColor='#6366f1';this.style.boxShadow='0 0 0 3px rgba(99,102,241,0.1)'"
                       onblur="this.style.borderColor='#e2e8f0';this.style.boxShadow='none'">
            </div>
            <select id="roleFilter" onchange="filterUsers()"
                    style="padding:8px 12px;border:1px solid #e2e8f0;border-radius:9px;
                           font-size:13px;color:#374151;outline:none;cursor:pointer;background:#fff;">
                <option value="">All Roles</option>
                <option value="ADMIN">Admin</option>
                <option value="MANAGER">Manager</option>
                <option value="USER">User</option>
            </select>
            <select id="statusFilter" onchange="filterUsers()"
                    style="padding:8px 12px;border:1px solid #e2e8f0;border-radius:9px;
                           font-size:13px;color:#374151;outline:none;cursor:pointer;background:#fff;">
                <option value="">All Statuses</option>
                <option value="ACTIVE">Active</option>
                <option value="LOCKED">Locked</option>
                <option value="INACTIVE">Inactive</option>
            </select>
            <button onclick="clearFilters()"
                    style="padding:8px 14px;border:1px solid #e2e8f0;border-radius:9px;
                           font-size:13px;color:#64748b;background:#fff;cursor:pointer;
                           transition:all .15s;"
                    onmouseover="this.style.borderColor='#6366f1';this.style.color='#6366f1'"
                    onmouseout="this.style.borderColor='#e2e8f0';this.style.color='#64748b'">
                <i class="bi bi-x-circle me-1"></i>Clear
            </button>
        </div>

        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span><i class="bi bi-people me-2"></i>All Users</span>
                <span class="badge bg-secondary" id="userCount">${users.size()} user(s)</span>
            </div>
            <div class="card-body p-0">
                <table class="table table-hover mb-0" id="usersTable">
                    <thead>
                        <tr>
                            <th class="ps-4">User</th>
                            <th>Role</th>
                            <th>Status</th>
                            <th>Failed Attempts</th>
                            <th>Last Login</th>
                            <th>Joined</th>
                            <th class="text-center">Actions</th>
                        </tr>
                    </thead>
                    <tbody id="usersBody">
                        <c:forEach var="user" items="${users}">
                            <tr data-name="${user.fullName}"
                                data-email="${user.email}"
                                data-role="${user.primaryRole}"
                                data-status="${user.status}">
                                <td class="ps-4">
                                    <div style="font-size:13.5px;font-weight:500;color:#0f172a;">${user.fullName}</div>
                                    <div style="font-size:11px;color:#94a3b8;">${user.email}</div>
                                </td>
                                <td>
                                    <span class="role-badge
                                        <c:choose>
                                            <c:when test="${user.primaryRole=='ADMIN'}">role-admin</c:when>
                                            <c:when test="${user.primaryRole=='MANAGER'}">role-manager</c:when>
                                            <c:otherwise>role-user</c:otherwise>
                                        </c:choose>">
                                        ${user.primaryRole}
                                    </span>
                                </td>
                                <td>
                                    <span class="badge
                                        <c:choose>
                                            <c:when test="${user.status=='ACTIVE'}">bg-success</c:when>
                                            <c:when test="${user.status=='LOCKED'}">bg-danger</c:when>
                                            <c:when test="${user.status=='INACTIVE'}">bg-secondary</c:when>
                                            <c:otherwise>bg-warning text-dark</c:otherwise>
                                        </c:choose>" style="font-size:11px;">
                                        ${user.status}
                                    </span>
                                </td>
                                <td style="font-size:13px;color:#64748b;">${user.failedAttempts} / 5</td>
                                <td style="font-size:12px;color:#64748b;">${not empty user.lastLogin ? user.lastLogin : 'Never'}</td>
                                <td style="font-size:12px;color:#64748b;">${user.createdAt}</td>
                                <td class="text-center">
                                    <div class="d-flex gap-1 justify-content-center">
                                        <a href="${pageContext.request.contextPath}/admin/permissions?userId=${user.id}"
                                           class="btn btn-sm btn-outline-primary" title="Edit Permissions">
                                            <i class="bi bi-key"></i>
                                        </a>
                                        <a href="${pageContext.request.contextPath}/admin/logs?userId=${user.id}"
                                           class="btn btn-sm btn-outline-secondary" title="View Logs">
                                            <i class="bi bi-journal"></i>
                                        </a>
                                        <c:choose>
                                            <c:when test="${user.status == 'LOCKED' or user.status == 'INACTIVE'}">
                                                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline;">
                                                    <input type="hidden" name="userId" value="${user.id}">
                                                    <input type="hidden" name="action" value="unlock">
                                                    <button type="submit" class="btn btn-sm btn-outline-success" title="Unlock">
                                                        <i class="bi bi-unlock"></i>
                                                    </button>
                                                </form>
                                            </c:when>
                                            <c:otherwise>
                                                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline;">
                                                    <input type="hidden" name="userId" value="${user.id}">
                                                    <input type="hidden" name="action" value="lock">
                                                    <button type="submit" class="btn btn-sm btn-outline-danger" title="Lock"
                                                            onclick="return confirm('Lock this user?')">
                                                        <i class="bi bi-lock"></i>
                                                    </button>
                                                </form>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <!-- No results row -->
                <div id="noUsersMsg" style="display:none;text-align:center;padding:40px 24px;">
                    <i class="bi bi-search" style="font-size:36px;color:#cbd5e1;"></i>
                    <p class="mt-2 text-muted" style="font-size:14px;">No users match your search.</p>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
function filterUsers() {
    var search = document.getElementById('userSearch').value.toLowerCase().trim();
    var role   = document.getElementById('roleFilter').value.toUpperCase();
    var status = document.getElementById('statusFilter').value.toUpperCase();

    var rows    = document.querySelectorAll('#usersBody tr');
    var visible = 0;

    rows.forEach(function(row) {
        var name    = (row.dataset.name   || '').toLowerCase();
        var email   = (row.dataset.email  || '').toLowerCase();
        var rowRole = (row.dataset.role   || '').toUpperCase();
        var rowStat = (row.dataset.status || '').toUpperCase();

        var matchSearch = !search || name.includes(search) || email.includes(search);
        var matchRole   = !role   || rowRole === role;
        var matchStatus = !status || rowStat === status;

        var show = matchSearch && matchRole && matchStatus;
        row.style.display = show ? '' : 'none';
        if (show) visible++;
    });

    document.getElementById('userCount').textContent = visible + ' user(s)';
    document.getElementById('noUsersMsg').style.display = visible === 0 ? 'block' : 'none';
}

function clearFilters() {
    document.getElementById('userSearch').value  = '';
    document.getElementById('roleFilter').value  = '';
    document.getElementById('statusFilter').value = '';
    filterUsers();
}
</script>

<%@ include file="../common/footer.jsp" %>