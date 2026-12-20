<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
        <title>Employee Detail — AXO-G CRM</title>
        <style>
            @import url('https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700;800&display=swap');

            :root {
                --primary: #6366f1;
                --primary-hover: #4f46e5;
                --primary-light: rgba(99, 102, 241, 0.08);
                --primary-glow: rgba(99, 102, 241, 0.15);
                --success: #10b981;
                --success-hover: #059669;
                --success-light: rgba(16, 185, 129, 0.08);
                --danger: #ef4444;
                --danger-hover: #dc2626;
                --danger-light: rgba(239, 68, 68, 0.08);
                --warning: #f59e0b;
                --warning-hover: #d97706;
                --warning-light: rgba(245, 158, 11, 0.08);
                --info: #3b82f6;
                --info-hover: #2563eb;
                --info-light: rgba(59, 130, 246, 0.08);
                --text: #0f172a;
                --text-muted: #64748b;
                --text-light: #94a3b8;
                --bg: #f8fafc;
                --card-bg: #ffffff;
                --border: #e2e8f0;
                --border-light: #f1f5f9;
                --shadow-sm: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
                --shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -2px rgba(0, 0, 0, 0.05);
                --shadow-md: 0 10px 15px -3px rgba(99, 102, 241, 0.05), 0 4px 6px -4px rgba(99, 102, 241, 0.05);
                --shadow-lg: 0 20px 25px -5px rgba(0, 0, 0, 0.05), 0 8px 10px -6px rgba(0, 0, 0, 0.05);
                --radius: 12px;
                --radius-sm: 8px;
                --radius-lg: 16px;
                --font: 'Outfit', -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            }

            body {
                font-family: var(--font) !important;
                background-color: var(--bg) !important;
                color: var(--text) !important;
            }

            .card {
                background: var(--card-bg) !important;
                border: 1px solid var(--border-light) !important;
                border-radius: var(--radius) !important;
                box-shadow: var(--shadow-md) !important;
                padding: 24px !important;
                margin-bottom: 0 !important;
                position: relative;
                overflow: hidden;
                transition: transform 0.2s, box-shadow 0.2s;
            }

            .card-head {
                border-bottom: 1px solid var(--border-light) !important;
                padding-bottom: 16px !important;
                margin-bottom: 20px !important;
                display: flex;
                justify-content: space-between;
                align-items: center;
            }

            .card-title {
                font-weight: 700 !important;
                font-size: 16px !important;
                color: var(--text) !important;
                letter-spacing: -0.01em;
            }

            .badge {
                font-size: 11px !important;
                font-weight: 600 !important;
                padding: 6px 12px !important;
                border-radius: 8px !important;
                display: inline-flex;
                align-items: center;
                gap: 4px;
            }

            /* Detail Dashboard Layout */
            .detail-dashboard {
                display: grid;
                grid-template-columns: 320px minmax(0, 1fr);
                gap: 24px;
                align-items: start;
                max-width: 1250px;
                margin: 0 auto;
            }

            .main-column {
                display: flex;
                flex-direction: column;
                gap: 24px;
            }

            .side-column {
                display: flex;
                flex-direction: column;
                gap: 24px;
            }

            /* Profile Identity styling */
            .profile-avatar-wrapper {
                position: relative;
                width: 110px;
                height: 110px;
                margin: 0 auto 18px;
            }

            .profile-avatar-glow {
                position: absolute;
                top: 0;
                left: 0;
                right: 0;
                bottom: 0;
                background: linear-gradient(135deg, var(--primary), #818cf8);
                filter: blur(8px);
                border-radius: 28px;
                opacity: 0.4;
                z-index: 1;
            }

            .profile-avatar {
                position: relative;
                width: 100%;
                height: 100%;
                font-size: 38px;
                border-radius: 28px;
                box-shadow: var(--shadow-lg);
                background: linear-gradient(135deg, var(--primary), #818cf8);
                border: 4px solid #fff;
                display: flex;
                align-items: center;
                justify-content: center;
                color: white;
                font-weight: 800;
                z-index: 2;
                overflow: hidden;
            }

            /* Premium Form Elements */
            .form-input {
                border: 1.5px solid var(--border) !important;
                border-radius: var(--radius-sm) !important;
                padding: 10px 14px !important;
                font-family: var(--font) !important;
                font-size: 13px !important;
                color: var(--text) !important;
                background: var(--card-bg) !important;
                transition: border-color 0.2s, box-shadow 0.2s !important;
                outline: none !important;
                width: 100%;
                box-sizing: border-box;
            }

            .form-input:focus {
                border-color: var(--primary) !important;
                box-shadow: 0 0 0 3.5px rgba(99, 102, 241, 0.15) !important;
            }

            /* System Account Properties styles */
            .premium-info-item {
                display: flex;
                align-items: flex-start;
                gap: 12px;
            }

            .info-icon-wrapper {
                width: 32px;
                height: 32px;
                border-radius: 8px;
                background: var(--border-light);
                color: var(--primary);
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
                transition: background 0.2s, color 0.2s;
            }

            .premium-info-item:hover .info-icon-wrapper {
                background: var(--primary-light);
                color: var(--primary-hover);
            }

            .info-content {
                flex: 1;
            }

            .info-meta-label {
                font-size: 10px;
                font-weight: 600;
                text-transform: uppercase;
                letter-spacing: 0.02em;
                color: var(--text-light);
                margin-bottom: 2px;
            }

            .info-meta-value {
                font-size: 13px;
                font-weight: 650;
                color: var(--text);
                word-break: break-word;
            }

            /* Regional Operations Selector Console */
            .territory-console {
                display: grid;
                grid-template-columns: 260px minmax(0, 1fr);
                gap: 28px;
            }

            .console-sidebar {
                border-right: 1px solid var(--border-light);
                padding-right: 28px;
            }

            .info-category-title {
                font-size: 11px;
                font-weight: 700;
                text-transform: uppercase;
                letter-spacing: 0.05em;
                color: var(--text-muted);
                margin-bottom: 16px;
                border-bottom: 1.5px dashed var(--border);
                padding-bottom: 8px;
                display: flex;
                align-items: center;
                gap: 6px;
            }

            .district-list-container {
                background: var(--bg);
                border-radius: var(--radius);
                padding: 12px;
                max-height: 250px;
                overflow-y: auto;
                border: 1.5px solid var(--border);
                transition: border-color 0.2s;
            }

            .district-list-container::-webkit-scrollbar {
                width: 5px;
            }
            .district-list-container::-webkit-scrollbar-thumb {
                background: var(--text-light);
                border-radius: 3px;
            }

            .district-list-container:focus-within {
                border-color: var(--primary);
            }

            .district-checkbox-row {
                margin-bottom: 8px;
                display: flex;
                align-items: center;
                gap: 10px;
                padding: 6px 8px;
                border-radius: var(--radius-sm);
                transition: background-color 0.15s;
            }

            .district-checkbox-row:hover {
                background-color: var(--border-light);
            }

            .district-checkbox-row input[type="checkbox"] {
                width: 15px;
                height: 15px;
                accent-color: var(--primary);
                cursor: pointer;
            }

            .district-checkbox-row label {
                cursor: pointer;
                font-size: 13px;
                font-weight: 500;
                color: var(--text);
                user-select: none;
            }

            /* Premium HSL capsules */
            .badge-row {
                display: flex;
                flex-wrap: wrap;
                gap: 8px;
            }

            .chip {
                display: inline-flex;
                align-items: center;
                gap: 6px;
                padding: 6px 12px;
                font-size: 12px;
                font-weight: 600;
                border-radius: 20px;
                transition: all 0.2s ease;
            }

            .chip.state-chip {
                background: rgba(16, 185, 129, 0.06);
                color: #10b981;
                border: 1px solid rgba(16, 185, 129, 0.2);
            }

            .chip.state-chip:hover {
                background: rgba(16, 185, 129, 0.1);
                border-color: rgba(16, 185, 129, 0.4);
            }

            .chip.district-chip {
                background: rgba(59, 130, 246, 0.06);
                color: #3b82f6;
                border: 1px solid rgba(59, 130, 246, 0.2);
            }

            .chip.district-chip:hover {
                background: rgba(59, 130, 246, 0.1);
                border-color: rgba(59, 130, 246, 0.4);
            }

            .chip-close-btn {
                cursor: pointer;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                width: 14px;
                height: 14px;
                border-radius: 50%;
                font-size: 11px;
                line-height: 1;
                opacity: 0.6;
                transition: transform 0.2s ease, opacity 0.2s ease;
            }

            .chip:hover .chip-close-btn {
                opacity: 1;
                transform: rotate(90deg);
            }
        </style>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">
                            <div class="breadcrumb">
                                <a href="${pageContext.request.contextPath}/admin/dashboard">Home</a>
                                <span class="sep">/</span>
                                <a href="${pageContext.request.contextPath}/admin/employees">Employees</a>
                                <span class="sep">/</span>
                                <span id="bc-name">—</span>
                            </div>

                            <div id="loading" class="spin-wrap">
                                <div class="spin"></div>&nbsp; Loading...
                            </div>

                            <div id="content" style="display:none">
                                <div class="detail-dashboard">
                                     
                                     <!-- LEFT: Side Column -->
                                     <div class="side-column">
                                         <!-- Identity Card -->
                                         <div class="card" style="text-align: center; padding: 32px 24px; position: relative; overflow: hidden;">
                                             <div style="position: absolute; top: -50px; left: -50px; width: 150px; height: 150px; background: var(--primary-glow); filter: blur(50px); border-radius: 50%; opacity: 0.5;"></div>
                                             
                                             <div class="profile-avatar-wrapper">
                                                 <div class="profile-avatar-glow"></div>
                                                 <div class="profile-avatar" id="d-avatar">—</div>
                                             </div>

                                             <h2 id="d-name-sidebar" style="margin: 0 0 4px; font-weight: 800; font-size: 1.4rem; letter-spacing: -0.02em; color: var(--text);">—</h2>
                                             <div id="d-role-label" class="muted small" style="font-weight: 600; margin-bottom: 12px; text-transform: uppercase; letter-spacing: 0.5px; color: var(--text-light);">Employee</div>
                                             <div id="d-badges" style="display: flex; justify-content: center; gap: 8px; margin-bottom: 24px;"></div>
                                             
                                             <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px; border-top: 1px solid var(--border-light); padding-top: 20px;">
                                                 <div style="background: var(--bg); padding: 12px; border-radius: var(--radius); text-align: center; border: 1px solid var(--border-light); display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px;">
                                                     <div id="s-states-count" style="font-size: 22px; font-weight: 850; color: var(--primary); line-height: 1;">0</div>
                                                     <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; letter-spacing: 0.05em; color: var(--text-light); font-size: 9px;">States</div>
                                                 </div>
                                                 <div style="background: var(--bg); padding: 12px; border-radius: var(--radius); text-align: center; border: 1px solid var(--border-light); display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px;">
                                                     <div id="s-dists-count" style="font-size: 22px; font-weight: 850; color: var(--primary); line-height: 1;">0</div>
                                                     <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; letter-spacing: 0.05em; color: var(--text-light); font-size: 9px;">Districts</div>
                                                 </div>
                                             </div>
                                         </div>

                                         <!-- System Account Card -->
                                         <div class="card">
                                             <div class="card-head"><div class="card-title">System Account</div></div>
                                             <div class="card-body" style="padding: 0;">
                                                 <div id="account-info" class="info-category-list"></div>
                                             </div>
                                         </div>
                                     </div>

                                     <!-- RIGHT: Main Column -->
                                     <div class="main-column">
                                         
                                         <!-- Profile Settings -->
                                         <div class="card">
                                             <div class="card-head">
                                                 <div class="card-title">Profile Settings</div>
                                                 <div id="d-status-badge"></div>
                                             </div>
                                             <div class="card-body" style="padding: 0;">
                                                 <div class="form-alert err" id="edit-err" style="display:none; margin-bottom: 20px;"></div>
                                                 
                                                 <div class="form-grid g3" style="margin-bottom: 20px;">
                                                     <div class="form-row">
                                                         <label class="form-label req">Full Name</label>
                                                         <input type="text" id="e-name" class="form-input" placeholder="Enter name">
                                                     </div>
                                                     <div class="form-row">
                                                         <label class="form-label req">Mobile</label>
                                                         <input type="tel" id="e-mobile" class="form-input" maxlength="10" placeholder="10-digit mobile">
                                                     </div>
                                                     <div class="form-row">
                                                         <label class="form-label">Email</label>
                                                         <input type="email" id="e-email" class="form-input" placeholder="Optional">
                                                     </div>
                                                 </div>

                                                 <div class="form-grid g2">
                                                     <div class="form-row">
                                                         <label class="form-label">Access Role</label>
                                                         <select id="e-role" class="form-input">
                                                             <option value="EMPLOYEE">Employee (Standard)</option>
                                                             <option value="ADMIN">Admin (Regional)</option>
                                                             <option value="SUPER_ADMIN">Super Admin (System)</option>
                                                         </select>
                                                     </div>
                                                     <div class="form-row">
                                                         <label class="form-label">Security Credentials</label>
                                                         <input type="password" id="e-password" class="form-input" placeholder="Enter new password to change">
                                                     </div>
                                                 </div>

                                                 <div style="margin-top: 24px; padding-top: 20px; border-top: 1px solid var(--border-light); text-align: right;">
                                                     <button class="btn btn-primary" onclick="saveEdit()" style="padding: 10px 32px;">Update Profile</button>
                                                 </div>
                                             </div>
                                         </div>

                                         <!-- Employee Performance Tracking Card -->
                                         <div class="card" id="perf-card-section" style="display: none;">
                                             <div class="card-head" style="margin-bottom: 12px !important; flex-wrap: wrap; gap: 10px;">
                                                 <div class="card-title">Employee Performance Metrics</div>
                                                 <div style="display: flex; flex-direction: column; align-items: flex-end; gap: 8px;">
                                                     <div class="btn-group" id="emp-perf-toggle" style="background: #f1f5f9; padding: 2px; border: 1px solid var(--border); border-radius: 6px; display: inline-flex;">
                                                         <button class="btn-group-item active" onclick="loadEmpPerformance('month')" style="padding: 4px 10px; font-size: 11px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Month</button>
                                                         <button class="btn-group-item" onclick="loadEmpPerformance('week')" style="padding: 4px 10px; font-size: 11px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Week</button>
                                                         <button class="btn-group-item" onclick="loadEmpPerformance('day')" style="padding: 4px 10px; font-size: 11px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Today</button>
                                                         <button class="btn-group-item" onclick="loadEmpPerformance('custom')" style="padding: 4px 10px; font-size: 11px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Custom</button>
                                                     </div>
                                                     <div id="emp-custom-range-inputs" style="display: none; align-items: center; gap: 8px;">
                                                         <input type="date" id="emp-start-date" class="form-input" style="height:30px; width:115px; font-size:11px; padding: 4px 8px !important;" onchange="onEmpCustomDateChange()">
                                                         <span class="muted" style="font-size:11px">to</span>
                                                         <input type="date" id="emp-end-date" class="form-input" style="height:30px; width:115px; font-size:11px; padding: 4px 8px !important;" onchange="onEmpCustomDateChange()">
                                                     </div>
                                                 </div>
                                             </div>
                                             <div class="card-body" style="padding: 0;">
                                                 <div id="perf-loading" class="spin-wrap" style="padding: 12px; display: none;">
                                                     <div class="spin"></div>&nbsp; Loading performance...
                                                 </div>
                                                 <div id="perf-stats" class="form-grid g4" style="margin-top: 10px; display: grid; grid-template-columns: repeat(auto-fit, minmax(135px, 1fr)); gap: 12px;">
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #4f46e5;" id="p-created">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Leads Created</div>
                                                     </div>
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #d97706;" id="p-updates">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Status Updates</div>
                                                     </div>
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #16a34a;" id="p-assigned">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Leads Assigned</div>
                                                     </div>
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #0284c7;" id="p-reminders-cleared">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Reminders Cleared</div>
                                                     </div>
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #dc2626;" id="p-not-interested">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Not Interested</div>
                                                     </div>
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #7c3aed;" id="p-work-started">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Work Started</div>
                                                     </div>
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #059669;" id="p-site-final">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Site Final</div>
                                                     </div>
                                                     <div style="background: #f8fafc; padding: 14px; border-radius: 10px; border: 1px solid var(--border-light); text-align: center;">
                                                         <div style="font-size: 20px; font-weight: 800; color: #db2777;" id="p-total">0</div>
                                                         <div class="muted xsmall" style="font-weight: 600; text-transform: uppercase; margin-top: 4px; color: var(--text-light); font-size: 9px;">Total Actions</div>
                                                     </div>
                                                 </div>
                                                 <div id="perf-ranking" style="margin-top: 14px; padding: 10px 14px; background: rgba(99, 102, 241, 0.05); border-radius: 8px; border: 1px solid rgba(99, 102, 241, 0.1); font-size: 12.5px; font-weight: 500; color: var(--text-muted); display: none; align-items: center; gap: 8px;">
                                                     <span>🏆 Team Performance Standing:</span>
                                                     <strong style="color: var(--primary);" id="p-rank">—</strong>
                                                 </div>
                                             </div>
                                         </div>

                                         <!-- Territory Access Management Console -->
                                         <div class="card">
                                             <div class="card-head">
                                                 <div class="card-title">Regional Operations</div>
                                                 <div class="badge" style="background: var(--primary-light); color: var(--primary); border: none;">Access Control</div>
                                             </div>
                                             <div class="card-body" style="padding: 0;">
                                                 <div class="territory-console">
                                                     
                                                     <!-- Left: Selector -->
                                                     <div class="console-sidebar">
                                                         <div class="info-category-title">
                                                             <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
                                                             Selection Panel
                                                         </div>
                                                         <div class="form-row mb-3">
                                                             <label class="form-label small">State Access</label>
                                                             <select id="d-states-dd" class="form-input" onchange="loadDistrictsForState()" style="font-size: 13px;">
                                                                 <option value="">Select State...</option>
                                                             </select>
                                                         </div>
                                                         <div class="form-row">
                                                             <label class="form-label small">Districts in State</label>
                                                             <div id="district-container" class="district-list-container">
                                                                 <div class="muted xsmall text-center" style="margin-top: 20px;">Pick a state</div>
                                                             </div>
                                                         </div>
                                                     </div>

                                                     <!-- Right: Active Chips -->
                                                     <div>
                                                         <div class="info-category-title">
                                                             <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="18" x="3" y="3" rx="2" ry="2"/><line x1="9" x2="9" y1="3" y2="21"/><line x1="15" x2="15" y1="3" y2="21"/><line x1="3" x2="21" y1="9" y2="9"/><line x1="3" x2="21" y1="15" y2="15"/></svg>
                                                             Assigned Territories
                                                         </div>
                                                         
                                                         <div class="mb-3">
                                                             <div class="muted xsmall mb-2" style="font-weight: 700; text-transform: uppercase; letter-spacing: 0.05em; font-size: 10px; color: var(--text-light);">States</div>
                                                             <div id="state-chips" class="badge-row"></div>
                                                         </div>

                                                         <div class="mb-3" style="margin-top: 20px;">
                                                             <div class="muted xsmall mb-2" style="font-weight: 700; text-transform: uppercase; letter-spacing: 0.05em; font-size: 10px; color: var(--text-light);">Districts</div>
                                                             <div id="district-chips" class="badge-row"></div>
                                                         </div>

                                                         <div style="margin-top: 32px; padding-top: 20px; border-top: 1px solid var(--border-light);">
                                                             <button class="btn btn-outline" style="width: 100%; border-style: dashed; background: transparent; color: var(--primary); display: flex; align-items: center; justify-content: center; gap: 8px; font-weight: 600;" onclick="saveDistricts()">
                                                                 <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z"/><polyline points="17 21 17 13 7 13 7 21"/><polyline points="7 3 7 8 15 8"/></svg>
                                                                 Commit Access Changes
                                                             </button>
                                                         </div>
                                                     </div>
                                                 </div>
                                             </div>
                                         </div>

                                     </div>
                                 </div>
                             </div>

                             <input type="hidden" id="d-districts">
                             <input type="hidden" id="d-states">

                         </div>
                 </div>
         </div>

         <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var CTX = '${pageContext.request.contextPath}';
                var EMP_ID = (function () { var p = window.location.pathname.split('/'); return parseInt(p[p.length - 1]); })();
                var currentEmp = null;
                var SELECTED_DISTRICTS = new Set();
                var SELECTED_STATES = new Set();

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-employees').classList.add('active');
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });
                    loadEmployee();

                    // Load states dropdown
                    API.get('/api/location/states').then(function(r) {
                        var dd = document.getElementById('d-states-dd');
                        r.data.forEach(function(s) {
                            var opt = document.createElement('option');
                            opt.value = s.stateId;
                            opt.textContent = s.stateName;
                            dd.appendChild(opt);
                        });
                    });
                });

                function loadEmployee() {
                    API.get('/api/admin/employees/' + EMP_ID).then(function (r) {
                        currentEmp = r.data;
                        renderEmployee(r.data);
                        document.getElementById('loading').style.display = 'none';
                        document.getElementById('content').style.display = 'block';
                        document.getElementById('topbar-title').textContent = r.data.name;

                        // Check if Super Admin and trigger performance loading
                        API.get('/api/auth/me').then(function(au) {
                            if (au.data.role === 'SUPER_ADMIN') {
                                var todayStr = new Date().toISOString().split('T')[0];
                                document.getElementById('emp-start-date').value = todayStr;
                                document.getElementById('emp-end-date').value = todayStr;
                                document.getElementById('perf-card-section').style.display = 'block';
                                loadEmpPerformance('month');
                            }
                        });
                    }).catch(function (e) {
                        document.getElementById('loading').innerHTML = '<div class="muted" style="padding: 20px; text-align: center;">' + esc(e.message) + '</div>';
                    });
                }

                function getEmployeeFieldIcon(key) {
                    var icons = {
                        'Username': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>',
                        'Account ID': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="18" x="3" y="3" rx="2"/><path d="M21 9H3"/><path d="M21 15H3"/><path d="M12 3v18"/></svg>',
                        'Created On': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="18" x="3" y="4" rx="2" ry="2"/><line x1="16" x2="16" y1="2" y2="6"/><line x1="8" x2="8" y1="2" y2="6"/><line x1="3" x2="21" y1="10" y2="10"/></svg>',
                        'Managed By': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>'
                    };
                    return icons[key] || '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4"/><path d="M12 8h.01"/></svg>';
                }

                function renderEmployee(emp) {
                    document.getElementById('bc-name').textContent = emp.name;
                    document.getElementById('d-name-sidebar').textContent = emp.name;
                    document.getElementById('d-avatar').textContent = emp.name.charAt(0).toUpperCase();
 
                    // Role badge
                    var rColor = emp.role === 'SUPER_ADMIN' 
                        ? 'background:rgba(124, 58, 237, 0.08);color:#7c3aed;border:1px solid rgba(124, 58, 237, 0.2)'
                        : emp.role === 'ADMIN' 
                        ? 'background:var(--primary-light);color:var(--primary);border:1px solid var(--primary-glow)'
                        : 'background:#f1f5f9;color:#475569;border:1px solid var(--border)';
                    document.getElementById('d-badges').innerHTML =
                        '<span class="badge" style="' + rColor + '">' + emp.role + '</span>';
 
                    // Active badge
                    document.getElementById('d-status-badge').innerHTML = emp.isActive
                        ? '<span class="badge" style="background:rgba(16, 185, 129, 0.08);color:#10b981;border:1px solid rgba(16, 185, 129, 0.2)">Active Account</span>'
                        : '<span class="badge" style="background:rgba(239, 68, 68, 0.08);color:#ef4444;border:1px solid rgba(239, 68, 68, 0.2)">Inactive</span>';
 
                    // Populate form
                    document.getElementById('e-name').value = emp.name;
                    document.getElementById('e-mobile').value = emp.mobile;
                    document.getElementById('e-email').value = emp.email || '';
                    document.getElementById('e-role').value = emp.role;
 
                    // Territorial stats
                    document.getElementById('s-states-count').textContent = (emp.stateList || []).length;
                    document.getElementById('s-dists-count').textContent = (emp.districtList || []).length;
 
                    // Initialize selections
                    SELECTED_DISTRICTS = new Set(emp.districtList || []);
                    SELECTED_STATES = new Set(emp.stateList || []);
                    updateSummary();
 
                    // Account info (System Account Sidebar Card)
                    var infoItems = [
                        ['Username', emp.username],
                        ['Account ID', '#' + emp.id],
                        ['Created On', fmtDT(emp.createdAt)],
                        ['Managed By', emp.createdBy || 'System']
                    ];
                    document.getElementById('account-info').innerHTML = infoItems.map(function (r) {
                        var key = r[0];
                        var val = esc(String(r[1]));
                        return '<div class="premium-info-item" style="margin-bottom: 16px;">' +
                                   '<div class="info-icon-wrapper">' + getEmployeeFieldIcon(key) + '</div>' +
                                   '<div class="info-content">' +
                                       '<div class="info-meta-label">' + esc(key) + '</div>' +
                                       '<div class="info-meta-value">' + val + '</div>' +
                                   '</div>' +
                               '</div>';
                    }).join('');
                }

                function loadDistrictsForState() {
                    var stateId = document.getElementById('d-states-dd').value;
                    var stateName = document.getElementById('d-states-dd').options[document.getElementById('d-states-dd').selectedIndex].text;
                    var container = document.getElementById('district-container');
                    
                    if (!stateId) {
                        container.innerHTML = '<div class="muted xsmall text-center" style="margin-top:20px">Pick a state</div>';
                        return;
                    }

                    // Add state to selected states
                    if (stateId && stateName !== 'Select State...') {
                        SELECTED_STATES.add(stateName);
                        updateSummary();
                    }

                    container.innerHTML = '<div class="spin-wrap" style="padding: 20px 0;"><div class="spin"></div></div>';
                    
                    API.get('/api/location/districts/' + stateId).then(function(r) {
                        var list = r.data;
                        if (!list || list.length === 0) {
                            container.innerHTML = '<div class="muted xsmall text-center" style="margin-top:20px">No districts</div>';
                            return;
                        }
                        
                        container.innerHTML = list.map(function(d) {
                            var checked = SELECTED_DISTRICTS.has(d.districtName) ? 'checked' : '';
                            return '<div class="district-checkbox-row">' +
                                   '  <input type="checkbox" id="dist-' + d.id + '" value="' + d.districtName + '" ' + checked + ' onchange="toggleDistrict(\'' + d.districtName + '\', this.checked)">' +
                                   '  <label for="dist-' + d.id + '">' + esc(d.districtName) + '</label>' +
                                   '</div>';
                        }).join('');
                    });
                }

                function toggleDistrict(name, checked) {
                    if (checked) SELECTED_DISTRICTS.add(name);
                    else SELECTED_DISTRICTS.delete(name);
                    updateSummary();
                }

                function updateSummary() {
                    var summaryD = document.getElementById('district-chips');
                    var summaryS = document.getElementById('state-chips');
                    var dists = Array.from(SELECTED_DISTRICTS);
                    var states = Array.from(SELECTED_STATES);
                    
                    document.getElementById('d-districts').value = dists.join(', ');
                    document.getElementById('d-states').value = states.join(', ');

                    if (states.length === 0) {
                        summaryS.innerHTML = '<span class="muted xsmall" style="padding: 4px 0; display: inline-block;">No states assigned</span>';
                    } else {
                        summaryS.innerHTML = states.map(function(s) {
                            return '<span class="chip state-chip">' + 
                                   esc(s) + ' <span class="chip-close-btn" onclick="removeState(\''+s+'\')">&times;</span></span>';
                        }).join('');
                    }

                    if (dists.length === 0) {
                        summaryD.innerHTML = '<span class="muted xsmall" style="padding: 4px 0; display: inline-block;">No districts assigned</span>';
                    } else {
                        summaryD.innerHTML = dists.map(function(d) {
                            return '<span class="chip district-chip">' + 
                                   esc(d) + ' <span class="chip-close-btn" onclick="removeDistrict(\''+d+'\')">&times;</span></span>';
                        }).join('');
                    }
                }

                function removeDistrict(name) {
                    SELECTED_DISTRICTS.delete(name);
                    var cb = document.querySelector('input[type="checkbox"][value="' + name + '"]');
                    if (cb) cb.checked = false;
                    updateSummary();
                }

                function removeState(name) {
                    SELECTED_STATES.delete(name);
                    updateSummary();
                }

                function saveEdit() {
                    var payload = {
                        name: document.getElementById('e-name').value.trim(),
                        mobile: document.getElementById('e-mobile').value.trim(),
                        email: document.getElementById('e-email').value.trim(),
                        role: document.getElementById('e-role').value,
                        newPassword: document.getElementById('e-password').value.trim() || undefined
                    };
                    var errBox = document.getElementById('edit-err');
                    errBox.style.display = 'none';
 
                    API.put('/api/admin/employees/' + EMP_ID, payload).then(function () {
                        Toast.ok('Profile updated successfully');
                        setTimeout(function() { location.reload(); }, 800);
                    }).catch(function (e) {
                        errBox.textContent = e.message; errBox.style.display = 'flex';
                    });
                }

                function saveDistricts() {
                    var raw = document.getElementById('d-districts').value;
                    var districts = raw.trim()
                        ? raw.split(',').map(function (s) { return s.trim(); }).filter(Boolean)
                        : [];
                    var rawS = document.getElementById('d-states').value;
                    var states = rawS.trim()
                        ? rawS.split(',').map(function (s) { return s.trim(); }).filter(Boolean)
                        : [];

                    API.put('/api/admin/employees/' + EMP_ID + '/districts', { districts: districts, states: states })
                        .then(function () {
                            Toast.ok('Territory access updated');
                            setTimeout(function() { location.reload(); }, 800);
                        }).catch(function (e) { Toast.err(e.message); });
                }

                function loadEmpPerformance(range) {
                    var lBox = document.getElementById('perf-loading');
                    var sBox = document.getElementById('perf-stats');
                    var rBox = document.getElementById('perf-ranking');
                    var customInputs = document.getElementById('emp-custom-range-inputs');
                    
                    lBox.style.display = 'flex';
                    sBox.style.opacity = '0.5';
                    
                    // Toggle active classes inside sub-buttons
                    var buttons = document.querySelectorAll('#emp-perf-toggle button');
                    buttons.forEach(function(btn) {
                        btn.classList.remove('active');
                        if (btn.textContent.toLowerCase() === range || (range === 'day' && btn.textContent.toLowerCase() === 'today')) {
                            btn.classList.add('active');
                        }
                    });

                    var url = '/api/admin/employees/performance?range=' + range;
                    if (range === 'custom') {
                        customInputs.style.display = 'flex';
                        var start = document.getElementById('emp-start-date').value;
                        var end = document.getElementById('emp-end-date').value;
                        url += '&startDate=' + start + '&endDate=' + end;
                    } else {
                        customInputs.style.display = 'none';
                    }

                    API.get(url).then(function(r) {
                        var list = r.data || [];
                        var empStat = list.find(function(item) { return item.id === EMP_ID; });
                        var rankIdx = list.findIndex(function(item) { return item.id === EMP_ID; });
                        
                        lBox.style.display = 'none';
                        sBox.style.opacity = '1';
                        
                        if (empStat) {
                            document.getElementById('p-created').textContent = empStat.leadsCreated || 0;
                            document.getElementById('p-updates').textContent = empStat.statusUpdates || 0;
                            document.getElementById('p-assigned').textContent = empStat.leadsAssigned || 0;
                            document.getElementById('p-reminders-cleared').textContent = empStat.remindersCleared || 0;
                            document.getElementById('p-not-interested').textContent = empStat.notInterestedCount || 0;
                            document.getElementById('p-work-started').textContent = (empStat.workStartedCount != null ? empStat.workStartedCount : empStat.siteWorkStartCount) || 0;
                            document.getElementById('p-site-final').textContent = empStat.siteFinalCount || 0;
                            document.getElementById('p-total').textContent = empStat.totalActions || 0;
                            
                            var rankSuffix = rankIdx === 0 ? '🥇 #1 contributor' 
                                           : rankIdx === 1 ? '🥈 #2 contributor'
                                           : rankIdx === 2 ? '🥉 #3 contributor'
                                           : 'Rank #' + (rankIdx + 1) + ' in the team';
                            document.getElementById('p-rank').textContent = rankSuffix;
                            rBox.style.display = 'flex';
                        } else {
                            document.getElementById('p-created').textContent = 0;
                            document.getElementById('p-updates').textContent = 0;
                            document.getElementById('p-assigned').textContent = 0;
                            document.getElementById('p-reminders-cleared').textContent = 0;
                            document.getElementById('p-not-interested').textContent = 0;
                            document.getElementById('p-work-started').textContent = 0;
                            document.getElementById('p-site-final').textContent = 0;
                            document.getElementById('p-total').textContent = 0;
                            document.getElementById('p-rank').textContent = 'No actions recorded';
                            rBox.style.display = 'none';
                        }
                    }).catch(function(e) {
                        lBox.style.display = 'none';
                        sBox.style.opacity = '1';
                        Toast.err('Failed to load performance metrics: ' + e.message);
                    });
                }

                function onEmpCustomDateChange() {
                    loadEmpPerformance('custom');
                }
            </script>
    </body>

    </html>