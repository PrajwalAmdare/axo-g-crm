<div class="sidebar-overlay" id="sidebarOverlay"></div>
<aside class="sidebar">

    <div class="sb-logo" style="display: flex; justify-content: center; align-items: center; height: 84px; padding: 2px; background: #ffffff; border-radius: 8px; margin: 15px 15px 10px 15px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);">
        <img src="${pageContext.request.contextPath}/static/images/logo.png" alt="Logo" style="width: 100%; height: 100%; object-fit: contain;">
    </div>

    <div class="sb-section">Main</div>

    <a href="${pageContext.request.contextPath}/admin/dashboard" class="sb-item" id="nav-dashboard" data-title="Dashboard">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <rect width="7" height="9" x="3" y="3" rx="1" />
            <rect width="7" height="5" x="14" y="3" rx="1" />
            <rect width="7" height="9" x="14" y="12" rx="1" />
            <rect width="7" height="5" x="3" y="16" rx="1" />
        </svg>
        Dashboard
    </a>

    <a href="${pageContext.request.contextPath}/admin/leads/create" class="sb-item" id="nav-leads-new" data-title="New Lead">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <circle cx="12" cy="12" r="10" />
            <line x1="12" y1="8" x2="12" y2="16" />
            <line x1="8" y1="12" x2="16" y2="12" />
        </svg>
        New Lead
    </a>
    <a href="${pageContext.request.contextPath}/admin/leads" class="sb-item" id="nav-leads-all" data-title="All Leads" onclick="if(window.LeadNav){LeadNav.clearLeadListState();}else{sessionStorage.removeItem('leads_state');sessionStorage.removeItem('leads_scroll');}">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <path d="M2 11h20" />
            <path d="M2 17h20" />
            <path d="M2 5h20" />
        </svg>
        All Leads
    </a>
    <a href="${pageContext.request.contextPath}/admin/leads/matching" class="sb-item" id="nav-leads-matching" data-title="Smart Matching" onclick="if(window.LeadNav){LeadNav.clearMatchingState();}">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <circle cx="12" cy="12" r="10" />
            <circle cx="12" cy="12" r="6" />
            <circle cx="12" cy="12" r="2" />
        </svg>
        Smart Matching <span class="badge" style="background:#fff3e0;color:#e65100;margin-left:auto;display:none"
            id="sb-matching-count">0</span>
    </a>
    <a href="${pageContext.request.contextPath}/admin/leads/follow-ups" class="sb-item" id="nav-followups" data-title="Reminders">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <circle cx="12" cy="12" r="10" />
            <polyline points="12 6 12 12 16 14" />
        </svg>
        Reminders
        <span class="badge" style="background:#fef3c7;color:#92400e;margin-left:auto" id="sb-reminders-count">0</span>
    </a>
    <a href="${pageContext.request.contextPath}/admin/leads/work-tracking" class="sb-item" id="nav-worktracking" data-title="Work Tracking">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <rect x="2" y="6" width="20" height="8" rx="1" />
            <path d="M17 14v7" />
            <path d="M7 14v7" />
            <path d="M17 3v3" />
            <path d="M7 3v3" />
            <path d="M10 14 2.3 6.3" />
            <path d="m14 14 7.7-7.7" />
            <path d="m8 6 8 8" />
        </svg>
        Work Tracking
        <span class="badge" style="background:#dcfce7;color:#166534;margin-left:auto;display:none"
            id="sb-worktracking-count">0</span>
    </a>


    <div class="sb-section">Management</div>

<a href="${pageContext.request.contextPath}/admin/contractors" class="sb-item" id="nav-contractors" data-title="Contractors" onclick="sessionStorage.removeItem('contractors_state'); sessionStorage.removeItem('contractors_scroll');">
    <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
        stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
        <path
            d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z" />
    </svg>
    Contractors
    <span class="badge" style="background:#fee2e2;color:#991b1b;margin-left:auto;display:none" id="sb-pending-contractors-count">0</span>
</a>
<a href="${pageContext.request.contextPath}/admin/contractors/profile-edits" class="sb-item" id="nav-profile-edits" data-title="Profile Edits">
    <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
        <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
        <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
    </svg>
    Profile Edits
</a>
    <a href="${pageContext.request.contextPath}/admin/employees" class="sb-item" id="nav-employees" data-title="Employees">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
            <circle cx="9" cy="7" r="4" />
            <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
            <path d="M16 3.13a4 4 0 0 1 0 7.75" />
        </svg>
        Employees
    </a>
    <a href="${pageContext.request.contextPath}/admin/employees/performance" class="sb-item" id="nav-employees-perf" data-title="Performance">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <line x1="18" y1="20" x2="18" y2="10" />
            <line x1="12" y1="20" x2="12" y2="4" />
            <line x1="6" y1="20" x2="6" y2="14" />
        </svg>
        Performance
    </a>
    <a href="${pageContext.request.contextPath}/admin/packages" class="sb-item" id="nav-packages" data-title="Packages">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <rect width="20" height="14" x="2" y="5" rx="2" />
            <line x1="2" y1="10" x2="22" y2="10" />
        </svg>
        Packages
    </a>

    <div class="sb-section">Admin</div>

    <a href="${pageContext.request.contextPath}/admin/excel-security" class="sb-item" id="nav-excel-security" data-title="Excel Security">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
            <rect x="9" y="10" width="6" height="5" rx="1" />
            <path d="M10 10V8a2 2 0 1 1 4 0v2" />
        </svg>
        Excel Security
        <span class="badge" style="background:#fee2e2;color:#991b1b;margin-left:auto;display:none" id="sb-excel-sec-badge">0</span>
    </a>
    <a href="${pageContext.request.contextPath}/admin/audit-logs" class="sb-item" id="nav-audit" data-title="Audit Logs">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <circle cx="11" cy="11" r="8" />
            <line x1="21" y1="21" x2="16.65" y2="16.65" />
        </svg>
        Audit Logs
    </a>
    <a href="${pageContext.request.contextPath}/admin/settings" class="sb-item" id="nav-settings" data-title="Settings">
        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
            stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="sb-icon">
            <path
                d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z" />
            <circle cx="12" cy="12" r="3" />
        </svg>
        Settings
    </a>

    <div class="sb-footer">
        Logged in as<br>
        <strong id="sb-username">—</strong>
    </div>

</aside>