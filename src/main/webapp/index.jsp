<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    // If already logged in, redirect to their dashboard
    Object user = session.getAttribute("loggedInUser");
    String role = (String) session.getAttribute("userRole");
    if (user != null && role != null) {
        if ("ADMIN".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/docs/list");
        }
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Auth Engine — Secure Document Access Platform</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', sans-serif; background: #fff; color: #0f172a; }

        /* ── Navbar ── */
        .navbar {
            padding: 16px 40px;
            background: rgba(255,255,255,0.95);
            backdrop-filter: blur(10px);
            border-bottom: 1px solid #e2e8f0;
            position: sticky; top: 0; z-index: 100;
        }
        .navbar-brand {
            display: flex; align-items: center; gap: 10px;
            text-decoration: none;
        }
        .brand-icon {
            width: 36px; height: 36px; background: #2563eb;
            border-radius: 9px; display: flex; align-items: center;
            justify-content: center; color: #fff; font-size: 18px;
        }
        .brand-name { font-size: 17px; font-weight: 700; color: #0f172a; }
        .nav-links { display: flex; align-items: center; gap: 8px; }
        .nav-links a {
            padding: 8px 16px; border-radius: 8px; text-decoration: none;
            font-size: 14px; font-weight: 500; transition: all 0.15s;
        }
        .nav-login { color: #374151; }
        .nav-login:hover { background: #f1f5f9; color: #0f172a; }
        .nav-register {
            background: #2563eb; color: #fff;
        }
        .nav-register:hover { background: #1d4ed8; color: #fff; }

        /* ── Hero ── */
        .hero {
            padding: 100px 40px 80px;
            text-align: center;
            background: linear-gradient(180deg, #f0f7ff 0%, #ffffff 100%);
        }
        .hero-badge {
            display: inline-flex; align-items: center; gap: 6px;
            background: #dbeafe; color: #1d4ed8;
            padding: 6px 14px; border-radius: 20px;
            font-size: 13px; font-weight: 600;
            margin-bottom: 24px;
        }
        .hero h1 {
            font-size: 54px; font-weight: 800; line-height: 1.1;
            color: #0f172a; margin-bottom: 20px; max-width: 700px;
            margin-left: auto; margin-right: auto;
        }
        .hero h1 span { color: #2563eb; }
        .hero p {
            font-size: 18px; color: #64748b; line-height: 1.7;
            max-width: 520px; margin: 0 auto 36px;
        }
        .hero-buttons { display: flex; gap: 12px; justify-content: center; flex-wrap: wrap; }
        .btn-primary-lg {
            background: #2563eb; color: #fff;
            padding: 14px 32px; border-radius: 10px;
            font-size: 15px; font-weight: 600;
            text-decoration: none; border: none;
            transition: all 0.15s; display: inline-flex;
            align-items: center; gap: 8px;
        }
        .btn-primary-lg:hover { background: #1d4ed8; color: #fff; transform: translateY(-1px); }
        .btn-secondary-lg {
            background: #fff; color: #374151;
            padding: 14px 32px; border-radius: 10px;
            font-size: 15px; font-weight: 600;
            text-decoration: none; border: 1.5px solid #e2e8f0;
            transition: all 0.15s; display: inline-flex;
            align-items: center; gap: 8px;
        }
        .btn-secondary-lg:hover { border-color: #2563eb; color: #2563eb; transform: translateY(-1px); }

        /* ── Stats strip ── */
        .stats-strip {
            background: #0f172a; padding: 32px 40px;
            display: flex; justify-content: center;
            gap: 80px; flex-wrap: wrap;
        }
        .stat-item { text-align: center; }
        .stat-item .num { font-size: 32px; font-weight: 800; color: #fff; }
        .stat-item .lbl { font-size: 13px; color: #94a3b8; margin-top: 2px; }

        /* ── Features ── */
        .features { padding: 90px 40px; background: #fff; }
        .section-label {
            font-size: 12px; font-weight: 700; text-transform: uppercase;
            letter-spacing: 0.1em; color: #2563eb; margin-bottom: 10px;
        }
        .section-title {
            font-size: 38px; font-weight: 800; color: #0f172a;
            margin-bottom: 14px; max-width: 520px;
        }
        .section-sub {
            font-size: 16px; color: #64748b; max-width: 480px;
            line-height: 1.7; margin-bottom: 56px;
        }
        .feature-card {
            padding: 28px; border-radius: 14px;
            border: 1px solid #e2e8f0;
            transition: all 0.2s; height: 100%;
        }
        .feature-card:hover {
            border-color: #2563eb;
            box-shadow: 0 8px 30px rgba(37,99,235,0.1);
            transform: translateY(-3px);
        }
        .feature-icon {
            width: 48px; height: 48px; border-radius: 12px;
            display: flex; align-items: center; justify-content: center;
            font-size: 22px; margin-bottom: 16px;
        }
        .feature-card h4 { font-size: 16px; font-weight: 700; color: #0f172a; margin-bottom: 8px; }
        .feature-card p { font-size: 14px; color: #64748b; line-height: 1.6; margin: 0; }

        /* ── How it works ── */
        .how-it-works { padding: 90px 40px; background: #f8fafc; }
        .step-card {
            display: flex; gap: 20px; align-items: flex-start;
            padding: 28px; background: #fff; border-radius: 14px;
            border: 1px solid #e2e8f0; margin-bottom: 16px;
        }
        .step-num {
            width: 40px; height: 40px; background: #2563eb;
            border-radius: 10px; display: flex; align-items: center;
            justify-content: center; color: #fff; font-weight: 800;
            font-size: 16px; flex-shrink: 0;
        }
        .step-card h5 { font-size: 15px; font-weight: 700; color: #0f172a; margin-bottom: 6px; }
        .step-card p { font-size: 13.5px; color: #64748b; margin: 0; line-height: 1.6; }

        /* ── Roles section ── */
        .roles-section { padding: 90px 40px; background: #fff; }
        .role-card {
            border-radius: 14px; padding: 32px; height: 100%;
            border: 1px solid #e2e8f0;
        }
        .role-card.admin { border-top: 4px solid #2563eb; }
        .role-card.manager { border-top: 4px solid #7c3aed; }
        .role-card.user { border-top: 4px solid #059669; }
        .role-badge-pill {
            display: inline-block; padding: 4px 12px;
            border-radius: 20px; font-size: 11px; font-weight: 700;
            text-transform: uppercase; letter-spacing: 0.05em;
            margin-bottom: 16px;
        }
        .admin .role-badge-pill { background: #dbeafe; color: #1d4ed8; }
        .manager .role-badge-pill { background: #ede9fe; color: #6d28d9; }
        .user .role-badge-pill { background: #d1fae5; color: #065f46; }
        .role-card h4 { font-size: 18px; font-weight: 700; color: #0f172a; margin-bottom: 12px; }
        .perm-list { list-style: none; padding: 0; margin: 0; }
        .perm-list li {
            display: flex; align-items: center; gap: 8px;
            font-size: 13.5px; color: #374151; padding: 5px 0;
            border-bottom: 1px solid #f1f5f9;
        }
        .perm-list li:last-child { border: none; }
        .perm-list li i { color: #2563eb; font-size: 14px; }

        /* ── CTA Section ── */
        .cta-section {
            padding: 90px 40px; text-align: center;
            background: linear-gradient(135deg, #0f172a 0%, #1e3a8a 100%);
        }
        .cta-section h2 { font-size: 40px; font-weight: 800; color: #fff; margin-bottom: 16px; }
        .cta-section p { font-size: 17px; color: #94a3b8; margin-bottom: 36px; }

        /* ── Footer ── */
        .footer {
            background: #0f172a; padding: 24px 40px;
            border-top: 1px solid #1e293b;
            display: flex; justify-content: space-between;
            align-items: center; flex-wrap: wrap; gap: 12px;
        }
        .footer p { font-size: 13px; color: #64748b; margin: 0; }
        .footer-links { display: flex; gap: 20px; }
        .footer-links a { font-size: 13px; color: #64748b; text-decoration: none; }
        .footer-links a:hover { color: #fff; }

        /* ── Security badges ── */
        .security-bar {
            padding: 20px 40px; background: #f8fafc;
            border-top: 1px solid #e2e8f0;
            display: flex; justify-content: center;
            gap: 40px; flex-wrap: wrap;
        }
        .security-item {
            display: flex; align-items: center; gap: 8px;
            font-size: 13px; color: #64748b; font-weight: 500;
        }
        .security-item i { color: #2563eb; font-size: 16px; }
    </style>
</head>
<body>

<!-- Navbar -->
<nav class="navbar">
    <div style="max-width:1200px;margin:0 auto;width:100%;display:flex;justify-content:space-between;align-items:center;">
        <a href="#" class="navbar-brand">
            <div class="brand-icon"><i class="bi bi-shield-lock-fill"></i></div>
            <span class="brand-name">Auth Engine</span>
        </a>
        <div class="nav-links">
            <a href="#features" class="nav-login">Features</a>
            <a href="#how-it-works" class="nav-login">How it works</a>
            <a href="#roles" class="nav-login">Roles</a>
            <a href="${pageContext.request.contextPath}/auth/login" class="nav-login">Sign In</a>
            <a href="${pageContext.request.contextPath}/auth/register" class="nav-register">
                Get Started
            </a>
        </div>
    </div>
</nav>

<!-- Hero Section -->
<section class="hero">
    <div class="hero-badge">
        <i class="bi bi-shield-check"></i> Enterprise-Grade Security
    </div>
    <h1>Secure Access.<br>Full Control.<br><span>Zero Compromise.</span></h1>
    <p>
        A complete User Authentication Engine with role-based access,
        permission control, session security, and real-time activity tracking —
        built for modern document portals.
    </p>
    <div class="hero-buttons">
        <a href="${pageContext.request.contextPath}/auth/register" class="btn-primary-lg">
            <i class="bi bi-person-plus"></i> Create Free Account
        </a>
        <a href="${pageContext.request.contextPath}/auth/login" class="btn-secondary-lg">
            <i class="bi bi-box-arrow-in-right"></i> Sign In
        </a>
    </div>
</section>

<!-- Stats Strip -->
<div class="stats-strip">
    <div class="stat-item">
        <div class="num">3</div>
        <div class="lbl">Access Roles</div>
    </div>
    <div class="stat-item">
        <div class="num">7</div>
        <div class="lbl">Permission Types</div>
    </div>
    <div class="stat-item">
        <div class="num">100%</div>
        <div class="lbl">Server-Side Protection</div>
    </div>
    <div class="stat-item">
        <div class="num">BCrypt</div>
        <div class="lbl">Password Security</div>
    </div>
    <div class="stat-item">
        <div class="num">Real-Time</div>
        <div class="lbl">Audit Logging</div>
    </div>
</div>

<!-- Features Section -->
<section class="features" id="features">
    <div style="max-width:1100px;margin:0 auto;">
        <div class="section-label">Core Features</div>
        <div class="section-title">Everything your portal needs to stay secure</div>
        <div class="section-sub">
            Built from the ground up with pure Java Servlet, JDBC, and JSP —
            no magic frameworks, just solid engineering.
        </div>

        <div class="row g-4">
            <div class="col-md-4">
                <div class="feature-card">
                    <div class="feature-icon" style="background:#dbeafe;">
                        <i class="bi bi-person-check-fill text-primary"></i>
                    </div>
                    <h4>Role-Based Access Control</h4>
                    <p>Three distinct roles — Admin, Manager, and User — each with different levels of access to pages, documents, and actions.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="feature-card">
                    <div class="feature-icon" style="background:#ede9fe;">
                        <i class="bi bi-key-fill" style="color:#7c3aed;"></i>
                    </div>
                    <h4>Granular Permission Control</h4>
                    <p>Assign individual permissions per user — view, download, upload, delete documents, manage users, and more.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="feature-card">
                    <div class="feature-icon" style="background:#d1fae5;">
                        <i class="bi bi-shield-lock-fill" style="color:#059669;"></i>
                    </div>
                    <h4>Session Management</h4>
                    <p>Secure HttpSession with automatic timeout, session fixation protection, and forced logout on account lock.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="feature-card">
                    <div class="feature-icon" style="background:#fef3c7;">
                        <i class="bi bi-journal-text" style="color:#b45309;"></i>
                    </div>
                    <h4>Activity Audit Logs</h4>
                    <p>Every login, logout, file view, download, and permission change is recorded with timestamp and IP address.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="feature-card">
                    <div class="feature-icon" style="background:#fee2e2;">
                        <i class="bi bi-lock-fill" style="color:#dc2626;"></i>
                    </div>
                    <h4>Brute-Force Protection</h4>
                    <p>Automatic account lockout after 5 failed login attempts. Accounts remain locked for 15 minutes before auto-unlock.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="feature-card">
                    <div class="feature-icon" style="background:#e0f2fe;">
                        <i class="bi bi-funnel-fill" style="color:#0284c7;"></i>
                    </div>
                    <h4>URL Filter Protection</h4>
                    <p>Three-layer Servlet filter chain protects every URL. No authenticated page is ever accessible without valid session and role.</p>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- How It Works -->
<section class="how-it-works" id="how-it-works">
    <div style="max-width:1100px;margin:0 auto;">
        <div class="row align-items-center g-5">
            <div class="col-md-5">
                <div class="section-label">How It Works</div>
                <div class="section-title">The engine makes every access decision</div>
                <p style="font-size:15px;color:#64748b;line-height:1.7;">
                    Before any user reaches a page, the engine runs a full
                    security check across five conditions. Every request is
                    evaluated — not just login.
                </p>
            </div>
            <div class="col-md-7">
                <div class="step-card">
                    <div class="step-num">1</div>
                    <div>
                        <h5>Are you logged in?</h5>
                        <p>The Authentication Filter checks for a valid session. No session means instant redirect to login — no exceptions.</p>
                    </div>
                </div>
                <div class="step-card">
                    <div class="step-num">2</div>
                    <div>
                        <h5>Is your account active?</h5>
                        <p>Locked or deactivated accounts are forced out even if a session exists. Account status is checked on every request.</p>
                    </div>
                </div>
                <div class="step-card">
                    <div class="step-num">3</div>
                    <div>
                        <h5>Does your role allow this URL?</h5>
                        <p>The Authorization Filter maps your role against the requested URL. Admin pages block non-admins server-side.</p>
                    </div>
                </div>
                <div class="step-card">
                    <div class="step-num">4</div>
                    <div>
                        <h5>Do you have the permission?</h5>
                        <p>Even with the right role, specific actions like download or delete require explicit permission grants from the admin.</p>
                    </div>
                </div>
                <div class="step-card">
                    <div class="step-num">5</div>
                    <div>
                        <h5>Everything is logged</h5>
                        <p>The Audit Filter records key actions automatically. Every access decision leaves a traceable record.</p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- Roles Section -->
<section class="roles-section" id="roles">
    <div style="max-width:1100px;margin:0 auto;">
        <div class="text-center mb-5">
            <div class="section-label">Access Roles</div>
            <div class="section-title" style="margin:0 auto;">Three roles, clear boundaries</div>
        </div>
        <div class="row g-4">
            <div class="col-md-4">
                <div class="role-card admin">
                    <span class="role-badge-pill">Admin</span>
                    <h4>Full System Control</h4>
                    <ul class="perm-list">
                        <li><i class="bi bi-check2"></i> Manage all users</li>
                        <li><i class="bi bi-check2"></i> Assign roles and permissions</li>
                        <li><i class="bi bi-check2"></i> Lock and unlock accounts</li>
                        <li><i class="bi bi-check2"></i> View all activity logs</li>
                        <li><i class="bi bi-check2"></i> Access all documents</li>
                        <li><i class="bi bi-check2"></i> Upload and delete files</li>
                    </ul>
                </div>
            </div>
            <div class="col-md-4">
                <div class="role-card manager">
                    <span class="role-badge-pill">Manager</span>
                    <h4>Document Management</h4>
                    <ul class="perm-list">
                        <li><i class="bi bi-check2"></i> Upload new documents</li>
                        <li><i class="bi bi-check2"></i> View all user documents</li>
                        <li><i class="bi bi-check2"></i> Download permitted files</li>
                        <li><i class="bi bi-check2"></i> Manage document access levels</li>
                        <li><i class="bi bi-x text-danger"></i> Cannot manage users</li>
                        <li><i class="bi bi-x text-danger"></i> Cannot view audit logs</li>
                    </ul>
                </div>
            </div>
            <div class="col-md-4">
                <div class="role-card user">
                    <span class="role-badge-pill">User</span>
                    <h4>Basic Document Access</h4>
                    <ul class="perm-list">
                        <li><i class="bi bi-check2"></i> View permitted documents</li>
                        <li><i class="bi bi-check2"></i> Download if permitted</li>
                        <li><i class="bi bi-x text-danger"></i> Cannot upload files</li>
                        <li><i class="bi bi-x text-danger"></i> Cannot manage users</li>
                        <li><i class="bi bi-x text-danger"></i> Cannot view logs</li>
                        <li><i class="bi bi-x text-danger"></i> Cannot access admin panel</li>
                    </ul>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- CTA Section -->
<section class="cta-section">
    <div style="max-width:600px;margin:0 auto;">
        <h2>Ready to secure your documents?</h2>
        <p>Create your account in seconds. No setup required.</p>
        <div class="hero-buttons">
            <a href="${pageContext.request.contextPath}/auth/register" class="btn-primary-lg">
                <i class="bi bi-person-plus"></i> Create Free Account
            </a>
            <a href="${pageContext.request.contextPath}/auth/login"
               style="padding:14px 32px;border-radius:10px;font-size:15px;font-weight:600;
                      color:#94a3b8;text-decoration:none;border:1.5px solid #334155;
                      display:inline-flex;align-items:center;gap:8px;transition:all 0.15s;"
               onmouseover="this.style.borderColor='#fff';this.style.color='#fff'"
               onmouseout="this.style.borderColor='#334155';this.style.color='#94a3b8'">
                <i class="bi bi-box-arrow-in-right"></i> Sign In
            </a>
        </div>
    </div>
</section>

<!-- Security Bar -->
<div class="security-bar">
    <div class="security-item">
        <i class="bi bi-shield-check"></i> BCrypt Password Hashing
    </div>
    <div class="security-item">
        <i class="bi bi-lock"></i> Server-Side Session Control
    </div>
    <div class="security-item">
        <i class="bi bi-funnel"></i> Three-Layer Filter Chain
    </div>
    <div class="security-item">
        <i class="bi bi-journal-check"></i> Full Audit Logging
    </div>
    <div class="security-item">
        <i class="bi bi-person-slash"></i> Brute-Force Lockout
    </div>
</div>

<!-- Footer -->
<footer class="footer">
    <p>Built with Java Servlet · JDBC · JSP · MySQL — No Frameworks</p>
    <div class="footer-links">
        <a href="${pageContext.request.contextPath}/auth/login">Sign In</a>
        <a href="${pageContext.request.contextPath}/auth/register">Register</a>
    </div>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    // Smooth scroll for nav links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function(e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) target.scrollIntoView({ behavior: 'smooth' });
        });
    });
</script>
</body>
</html>
