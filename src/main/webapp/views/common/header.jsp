<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${not empty pageTitle ? pageTitle : 'Auth Engine'} | User Authentication Engine</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        :root { --primary: #2563eb; --primary-dark: #1d4ed8; }
        body { background: #f1f5f9; font-family: 'Segoe UI', sans-serif; margin: 0; }
        .sidebar {
            width: 240px; min-height: 100vh; background: #0f172a;
            position: fixed; top: 0; left: 0; z-index: 1000;
            display: flex; flex-direction: column;
        }
        .sidebar-brand { padding: 20px 20px 16px; border-bottom: 1px solid #1e293b; }
        .sidebar-brand h5 { color: #f8fafc; font-size: 15px; font-weight: 600; margin: 0; }
        .sidebar-brand small { color: #64748b; font-size: 11px; }
        .sidebar-nav { padding: 12px 0; flex: 1; }
        .sidebar-section { padding: 12px 16px 4px; font-size: 10px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.08em; color: #475569; }
        .sidebar-link { display: flex; align-items: center; gap: 10px; padding: 9px 20px; color: #94a3b8; text-decoration: none; font-size: 13.5px; transition: all 0.15s; border-left: 3px solid transparent; }
        .sidebar-link:hover { color: #f8fafc; background: #1e293b; }
        .sidebar-link.active { color: #f8fafc; background: #1e293b; border-left-color: #2563eb; }
        .sidebar-link i { font-size: 16px; width: 18px; }
        .main-content { margin-left: 240px; min-height: 100vh; display: flex; flex-direction: column; }
        .topbar { background: #fff; border-bottom: 1px solid #e2e8f0; padding: 12px 28px; display: flex; align-items: center; justify-content: space-between; position: sticky; top: 0; z-index: 100; }
        .topbar-title { font-size: 16px; font-weight: 600; color: #0f172a; }
        .page-body { padding: 28px; flex: 1; }
        .card { border: 1px solid #e2e8f0; border-radius: 10px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); }
        .card-header { background: #fff; border-bottom: 1px solid #e2e8f0; padding: 16px 20px; font-weight: 600; font-size: 14px; color: #0f172a; border-radius: 10px 10px 0 0 !important; }
        .stat-card { background: #fff; border-radius: 10px; border: 1px solid #e2e8f0; padding: 20px; }
        .stat-card .stat-value { font-size: 32px; font-weight: 700; color: #0f172a; line-height: 1; }
        .stat-card .stat-label { font-size: 13px; color: #64748b; margin-top: 4px; }
        .stat-icon { width: 44px; height: 44px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 20px; }
        .table th { font-size: 11px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.05em; color: #64748b; background: #f8fafc; border-bottom: 1px solid #e2e8f0; }
        .table td { font-size: 13.5px; vertical-align: middle; }
        .table-responsive { overflow-x: auto; }
        .audit-log-table { min-width: 1080px; table-layout: fixed; }
        .audit-log-table th:nth-child(1) { width: 18%; }
        .audit-log-table th:nth-child(2) { width: 12%; }
        .audit-log-table th:nth-child(3) { width: 16%; }
        .audit-log-table th:nth-child(4) { width: 10%; }
        .audit-log-table th:nth-child(5) { width: 9%; }
        .audit-log-table th:nth-child(6) { width: 22%; }
        .audit-log-table th:nth-child(7) { width: 13%; }
        .audit-details-cell { color: #475569; font-size: 12px; line-height: 1.4; white-space: normal; overflow-wrap: anywhere; }
        .role-badge { font-size: 11px; font-weight: 600; padding: 3px 10px; border-radius: 20px; }
        .role-admin { background: #dbeafe; color: #1d4ed8; }
        .role-manager { background: #fef3c7; color: #b45309; }
        .role-user { background: #dcfce7; color: #15803d; }
        .btn-primary { background: var(--primary); border-color: var(--primary); }
        .btn-primary:hover { background: var(--primary-dark); border-color: var(--primary-dark); }
        .auth-page { min-height: 100vh; background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 100%); display: flex; align-items: center; justify-content: center; }
        .auth-card { background: #fff; border-radius: 16px; padding: 40px; width: 100%; max-width: 420px; box-shadow: 0 20px 60px rgba(0,0,0,0.3); }
        .auth-logo { width: 48px; height: 48px; background: var(--primary); border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 22px; color: #fff; margin-bottom: 20px; }
        .alert { font-size: 13.5px; border-radius: 8px; }
    </style>
</head>
<body>
