<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Edit Permissions" />
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/navbar.jsp" %>
<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">
            <i class="bi bi-key me-2 text-primary"></i>Edit Permissions — ${targetUser.fullName}
        </span>
        <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back
        </a>
    </div>
    <div class="page-body">
        <div class="row justify-content-center">
            <div class="col-md-7">
                <c:if test="${not empty param.error}">
                    <div class="alert alert-danger mb-3">
                        <i class="bi bi-exclamation-triangle me-2"></i>${param.error}
                    </div>
                </c:if>
                <div class="card mb-3">
                    <div class="card-body d-flex align-items-center gap-3">
                        <div style="width:46px;height:46px;background:#dbeafe;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:20px;color:#2563eb;">
                            <i class="bi bi-person-fill"></i>
                        </div>
                        <div>
                            <div style="font-weight:600;color:#0f172a;">${targetUser.fullName}</div>
                            <div style="font-size:12px;color:#64748b;">
                                ${targetUser.email} &nbsp;&middot;&nbsp;
                                <span class="role-badge
                                    <c:choose>
                                        <c:when test="${targetUser.primaryRole=='ADMIN'}">role-admin</c:when>
                                        <c:when test="${targetUser.primaryRole=='MANAGER'}">role-manager</c:when>
                                        <c:otherwise>role-user</c:otherwise>
                                    </c:choose>">
                                    ${targetUser.primaryRole}
                                </span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header"><i class="bi bi-shield-check me-2"></i>Assign Role and Permissions</div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/admin/permissions">
                            <input type="hidden" name="userId" value="${targetUser.id}">
                            <div class="mb-4">
                                <label class="form-label" style="font-size:13.5px;font-weight:500;">Role</label>
                                <select name="roleId" class="form-select">
                                    <c:forEach var="role" items="${allRoles}">
                                        <option value="${role.id}"
                                            <c:if test="${role.roleName == targetUser.primaryRole}">selected</c:if>>
                                            ${role.roleName} — ${role.description}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="mb-4">
                                <label class="form-label" style="font-size:13.5px;font-weight:500;">Permissions</label>
                                <div class="row g-2">
                                    <c:forEach var="perm" items="${allPermissions}">
                                        <div class="col-6">
                                            <div class="form-check p-3" style="background:#f8fafc;border-radius:8px;border:1px solid #e2e8f0;">
                                                <input class="form-check-input" type="checkbox"
                                                       name="permissions" value="${perm.id}"
                                                       id="perm_${perm.id}"
                                                    <c:if test="${targetUser.hasPermission(perm.permissionName)}">checked</c:if>>
                                                <label class="form-check-label" for="perm_${perm.id}"
                                                       style="font-size:12.5px;font-weight:500;cursor:pointer;">
                                                    ${perm.permissionName}
                                                    <div style="font-size:11px;color:#94a3b8;font-weight:400;">${perm.description}</div>
                                                </label>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                            <div class="d-grid gap-2">
                                <button type="submit" class="btn btn-primary py-2">
                                    <i class="bi bi-check-circle me-2"></i>Save Permissions
                                </button>
                                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary">Cancel</a>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<%@ include file="../common/footer.jsp" %>
