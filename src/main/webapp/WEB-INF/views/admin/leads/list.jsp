<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <style>
                /* Premium compact page body & breadcrumb overrides */
                .page-body {
                    padding: 12px 24px !important;
                }
                
                .breadcrumb {
                    margin-bottom: 10px !important;
                }

                .stat-card.clickable {
                    cursor: pointer;
                    transition: transform 0.2s, box-shadow 0.2s;
                }
            
                .stat-card.clickable:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 10px 20px rgba(0, 0, 0, 0.05);
                }
            
                .stats-row {
                    display: grid;
                    grid-template-columns: repeat(6, 1fr);
                    gap: 10px;
                    margin-bottom: 12px;
                }
                
                .stat-card {
                    padding: 6px 12px !important;
                    border-radius: 8px !important;
                    gap: 8px !important;
                    min-height: 48px;
                }
                
                .stat-val {
                    font-size: 1.1rem !important;
                    font-weight: 600 !important;
                    margin: 2px 0 0 0 !important;
                    line-height: 1;
                }
                
                .stat-lbl {
                    font-size: 10.5px !important;
                    color: #64748b;
                    line-height: 1;
                    margin-bottom: 2px;
                }
                
                .stat-icon {
                    width: 28px !important;
                    height: 28px !important;
                    border-radius: 6px !important;
                    font-size: 13px !important;
                }
            
                @media (max-width: 1024px) {
                    .stats-row {
                        grid-template-columns: repeat(3, 1fr);
                    }
                }
            
                @media (max-width: 640px) {
                    .stats-row {
                        grid-template-columns: repeat(2, 1fr);
                    }
                }

                /* Compact Status Tabs */
                .tabs {
                    margin-bottom: 12px !important;
                    gap: 6px !important;
                }
                
                .tab {
                    padding: 6px 14px !important;
                    font-size: 12.5px !important;
                    transition: all 0.2s ease;
                }
                
                /* Custom Tab Colors */
                .tab[data-status=""] { color: #4338ca; }
                .tab[data-status=""] .cnt { background: #e0e7ff; color: #4338ca; }
                .tab[data-status=""].on { background: #4338ca; color: white; border-color: #4338ca; }
                .tab[data-status=""].on .cnt { background: white; color: #4338ca; }

                .tab[data-status="HOT"] { color: #b91c1c; }
                .tab[data-status="HOT"] .cnt { background: #fee2e2; color: #b91c1c; }
                .tab[data-status="HOT"].on { background: #b91c1c; color: white; border-color: #b91c1c; }
                .tab[data-status="HOT"].on .cnt { background: white; color: #b91c1c; }

                .tab[data-status="WARM"] { color: #c2410c; }
                .tab[data-status="WARM"] .cnt { background: #ffedd5; color: #c2410c; }
                .tab[data-status="WARM"].on { background: #ea580c; color: white; border-color: #ea580c; }
                .tab[data-status="WARM"].on .cnt { background: white; color: #ea580c; }

                .tab[data-status="INTERESTED"] { color: #d97706; }
                .tab[data-status="INTERESTED"] .cnt { background: #fef3c7; color: #d97706; }
                .tab[data-status="INTERESTED"].on { background: #f59e0b; color: white; border-color: #f59e0b; }
                .tab[data-status="INTERESTED"].on .cnt { background: white; color: #f59e0b; }

                .tab[data-status="COLD"] { color: #0369a1; }
                .tab[data-status="COLD"] .cnt { background: #e0f2fe; color: #0369a1; }
                .tab[data-status="COLD"].on { background: #0284c7; color: white; border-color: #0284c7; }
                .tab[data-status="COLD"].on .cnt { background: white; color: #0284c7; }

                .tab[data-status="NOT_INTERESTED"] { color: #475569; }
                .tab[data-status="NOT_INTERESTED"] .cnt { background: #f1f5f9; color: #475569; }
                .tab[data-status="NOT_INTERESTED"].on { background: #64748b; color: white; border-color: #64748b; }
                .tab[data-status="NOT_INTERESTED"].on .cnt { background: white; color: #64748b; }

                .tab[data-status="UNASSIGNED"] { color: #b45309; }
                .tab[data-status="UNASSIGNED"] .cnt { background: #fef3c7; color: #b45309; }
                .tab[data-status="UNASSIGNED"].on { background: #d97706; color: white; border-color: #d97706; }
                .tab[data-status="UNASSIGNED"].on .cnt { background: white; color: #d97706; }

                .tab[data-assign-status="SENT"] { color: #15803d; }
                .tab[data-assign-status="SENT"] .cnt { background: #dcfce7; color: #15803d; }
                .tab[data-assign-status="SENT"].on { background: #16a34a; color: white; border-color: #16a34a; }
                .tab[data-assign-status="SENT"].on .cnt { background: white; color: #16a34a; }

                .tab[data-status="CANCELLED"] { color: #be123c; }
                .tab[data-status="CANCELLED"] .cnt { background: #ffe4e6; color: #be123c; }
                .tab[data-status="CANCELLED"].on { background: #e11d48; color: white; border-color: #e11d48; }
                .tab[data-status="CANCELLED"].on .cnt { background: white; color: #e11d48; }

                .tab[data-status="SITE_FINAL"] { color: #0f766e; }
                .tab[data-status="SITE_FINAL"] .cnt { background: #ccfbf1; color: #0f766e; }
                .tab[data-status="SITE_FINAL"].on { background: #0f766e; color: white; border-color: #0f766e; }
                .tab[data-status="SITE_FINAL"].on .cnt { background: white; color: #0f766e; }

                /* Premium Compact Filter Panel styling */
                .filter-panel {
                    display: flex;
                    align-items: center;
                    gap: 10px;
                    flex-wrap: wrap;
                    background: #ffffff;
                    border: 1px solid #e2e8f0;
                    border-radius: 12px;
                    padding: 6px 12px;
                    margin-bottom: 12px;
                }
                
                .filter-item {
                    display: flex;
                    align-items: center;
                    gap: 6px;
                }
                
                .filter-panel input, .filter-panel select {
                    height: 34px;
                    padding: 6px 12px;
                    border: 1px solid #e2e8f0;
                    border-radius: 8px;
                    font-size: 13px;
                    color: #334155;
                    background-color: #ffffff;
                    outline: none;
                    transition: border-color 0.2s, box-shadow 0.2s;
                    box-sizing: border-box;
                    margin-bottom: 0 !important;
                }
                .filter-panel input:focus, .filter-panel select:focus {
                    border-color: #6366f1;
                    box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.1);
                }
                
                /* Premium Action Buttons inside Filter Panel */
                .filter-panel .btn {
                    height: 34px !important;
                    padding: 0 14px !important;
                    font-size: 12.5px !important;
                    font-weight: 600 !important;
                    border-radius: 8px !important;
                    display: inline-flex !important;
                    align-items: center !important;
                    justify-content: center !important;
                    gap: 6px !important;
                    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1) !important;
                    margin-bottom: 0 !important;
                    border: 1.5px solid !important;
                    text-decoration: none !important;
                    cursor: pointer !important;
                    box-sizing: border-box !important;
                }
                .filter-panel .btn-outline {
                    background: #ffffff !important;
                    border-color: #cbd5e1 !important;
                    color: #475569 !important;
                }
                .filter-panel .btn-outline:hover {
                    background: #f8fafc !important;
                    border-color: #94a3b8 !important;
                    color: #1e293b !important;
                }
                .filter-panel .btn-primary {
                    background: var(--primary) !important;
                    border-color: var(--primary) !important;
                    color: #ffffff !important;
                    box-shadow: 0 4px 10px rgba(99, 102, 241, 0.2) !important;
                }
                .filter-panel .btn-primary:hover {
                    background: var(--primary-hover) !important;
                    border-color: var(--primary-hover) !important;
                    box-shadow: 0 6px 14px rgba(99, 102, 241, 0.3) !important;
                    transform: translateY(-1px);
                }
                .filter-panel .btn-matching {
                    color: var(--primary) !important;
                    border-color: var(--primary) !important;
                    background: rgba(99, 102, 241, 0.03) !important;
                }
                .filter-panel .btn-matching:hover {
                    background: rgba(99, 102, 241, 0.08) !important;
                    border-color: var(--primary) !important;
                    box-shadow: 0 4px 10px rgba(99, 102, 241, 0.15) !important;
                    transform: translateY(-1px);
                }
                .filter-panel .btn svg {
                    display: block;
                    flex-shrink: 0;
                    margin-right: 0;
                }
                
                
                /* Locked Sticky Table Header styling with Expanded Space */
                .tbl-wrap {
                    max-height: calc(100vh - 265px);
                    min-height: 600px;
                    overflow-y: auto;
                    position: relative;
                    border: 1px solid #e2e8f0;
                    border-radius: 8px;
                }
                .tbl-wrap::-webkit-scrollbar {
                    width: 6px;
                    height: 6px;
                }
                .tbl-wrap::-webkit-scrollbar-track {
                    background: transparent;
                }
                .tbl-wrap::-webkit-scrollbar-thumb {
                    background: #cbd5e1;
                    border-radius: 3px;
                }
                .tbl-wrap::-webkit-scrollbar-thumb:hover {
                    background: #94a3b8;
                }
                .tbl-wrap table {
                    width: 100%;
                    table-layout: fixed;
                    border-collapse: collapse;
                }
                .tbl-wrap th {
                    position: sticky;
                    top: 0;
                    background: #ffffff;
                    z-index: 10;
                    box-shadow: inset 0 -1.5px 0 #e2e8f0;
                    padding: 5px 8px !important;
                }
                .tbl-wrap th,
                .tbl-wrap td {
                    white-space: normal !important;
                    word-break: break-word;
                    vertical-align: top;
                    padding: 5px 8px !important;
                    font-size: 12px;
                    line-height: 1.25;
                }
                
                /* Column Widths Allocations */
                .tbl-wrap th:nth-child(1),
                .tbl-wrap td:nth-child(1) { width: 40px; text-align: center; } /* Checkbox */
                .tbl-wrap th:nth-child(2),
                .tbl-wrap td:nth-child(2) { width: 75px; } /* Sr. No. / Creat Date */
                .tbl-wrap th:nth-child(3),
                .tbl-wrap td:nth-child(3) { width: 22%; }  /* Customer */
                .tbl-wrap th:nth-child(4),
                .tbl-wrap td:nth-child(4) { width: 18%; }  /* Location Details */
                .tbl-wrap th:nth-child(5),
                .tbl-wrap td:nth-child(5) { width: 24%; }  /* Work Details */
                .tbl-wrap th:nth-child(6),
                .tbl-wrap td:nth-child(6) { width: 24%; }  /* Follow-ups & Assignments */
                .tbl-wrap th:nth-child(7),
                .tbl-wrap td:nth-child(7) { width: 95px; text-align: center; } /* Lead Status */
                .tbl-wrap th:nth-child(8),
                .tbl-wrap td:nth-child(8) { width: 80px; text-align: center; } /* Actions */
                
                .tbl-wrap td:nth-child(7),
                .tbl-wrap td:nth-child(8) {
                    text-align: center;
                }
                
                /* Matching contractors styles */
                .badge.btn-xs { padding: 4px 8px !important; }
                .btn-xs { padding: 6px 10px !important; font-size: 11px !important; }

                /* View Toggle Mode Buttons */
                .view-mode-btn {
                    border: none;
                    background: transparent;
                    display: inline-flex;
                    align-items: center;
                    gap: 5px;
                    padding: 4px 10px;
                    border-radius: 6px;
                    cursor: pointer;
                    color: #64748b;
                    transition: all 0.15s ease;
                    height: 28px;
                    margin-bottom: 0;
                }
                .view-mode-btn:hover {
                    color: #1e293b;
                    background: rgba(241, 245, 249, 0.5);
                }
                .view-mode-btn.active {
                    background: #ffffff;
                    color: #4f46e5;
                    box-shadow: 0 1px 3px rgba(0,0,0,0.08);
                }
                
                /* Grid card optimizations */
                .contractor-grid-card {
                    padding: 8px 10px;
                    border: 1px solid #e2e8f0;
                    border-radius: 8px;
                    background: #ffffff;
                    display: flex;
                    flex-direction: column;
                    justify-content: space-between;
                    box-shadow: 0 1px 2px rgba(0,0,0,0.02);
                    transition: all 0.2s ease;
                }
                .contractor-grid-card:hover {
                    border-color: #cbd5e1;
                    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -1px rgba(0, 0, 0, 0.03);
                    transform: translateY(-1px);
                }
                .contractor-title-text {
                    color: #1e293b;
                    font-weight: 600;
                }
                
                /* High density list view styling */
                .dense-tbl table {
                    width: 100%;
                    border-collapse: collapse;
                }
                .dense-tbl th {
                    font-size: 11.5px;
                    font-weight: 600;
                    color: #475569;
                    text-transform: uppercase;
                    letter-spacing: 0.03em;
                    background: #f8fafc;
                    border-bottom: 1px solid #e2e8f0;
                    padding: 6px 8px !important;
                }
                .dense-tbl td {
                    padding: 6px 8px !important;
                    vertical-align: middle !important;
                    border-bottom: 1px solid #f1f5f9;
                }
                .dense-tbl tbody tr {
                    transition: background-color 0.15s ease;
                }
                .dense-tbl tbody tr:hover {
                    background-color: #f8fafc !important;
                }

                .lead-address {
                    margin-top: 4px;
                    color: #64748b;
                    font-style: italic;
                    max-height: 4.2em;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    display: -webkit-box;
                    -webkit-line-clamp: 3;
                    line-clamp: 3;
                    -webkit-box-orient: vertical;
                }
                .lead-note {
                    margin-top: 4px;
                    color: #475569;
                    background: rgba(241, 245, 249, 0.5);
                    padding: 4px 6px;
                    border-radius: 4px;
                    border-left: 2px solid #94a3b8;
                    max-height: 4.2em;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    display: -webkit-box;
                    -webkit-line-clamp: 3;
                    line-clamp: 3;
                    -webkit-box-orient: vertical;
                }
            </style>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <!-- Breadcrumb -->
                            <div class="breadcrumb">
                                <a href="${pageContext.request.contextPath}/admin/dashboard">Home</a>
                                <span class="sep">/</span>
                                <span>Leads</span>
                            </div>



                            <!-- Status Tabs -->
                            <div class="tabs" id="tabs">
                                <button class="tab on" data-status="">All <span class="cnt" id="cnt-all">0</span></button>
                                <button class="tab" data-assign-status="SENT">Assigned <span class="cnt" id="cnt-ASSIGNED_TOTAL">0</span></button>
                                <button class="tab" data-status="UNASSIGNED">Unassigned <span class="cnt" id="cnt-UNASSIGNED">0</span></button>
                                <button class="tab" data-status="COLD">Cold <span class="cnt" id="cnt-COLD">0</span></button>
                                <button class="tab" data-status="WARM">Warm <span class="cnt" id="cnt-WARM">0</span></button>
                                <button class="tab" data-status="HOT">Hot <span class="cnt" id="cnt-HOT">0</span></button>
                                <button class="tab" data-status="NOT_INTERESTED">Not Interested <span class="cnt"
                                        id="cnt-NOT_INTERESTED">0</span></button>
                                <button class="tab" data-status="WORK_STARTED">Work Started <span class="cnt" id="cnt-WORK_STARTED">0</span></button>
                                <button class="tab" data-status="CANCELLED">Cancelled <span class="cnt" id="cnt-CANCELLED">0</span></button>
                                <button class="tab" data-status="INTERESTED">Interested <span class="cnt" id="cnt-INTERESTED">0</span></button>
                                <button class="tab" data-status="SITE_FINAL">Site Final <span class="cnt" id="cnt-SITE_FINAL">0</span></button>
                            </div>

                            <!-- Premium Compact Filter Panel -->
                            <div class="filter-panel">
                                <!-- Search Input -->
                                <div class="filter-item" style="flex: 2; min-width: 240px;">
                                    <input type="text" id="search" placeholder="Search name, mobile, local area..." style="width: 100%;">
                                </div>
                                
                                <!-- State Selector -->
                                <div class="filter-item">
                                    <select id="f-state" style="width: 130px; cursor: pointer;">
                                        <option value="">All States</option>
                                    </select>
                                </div>
                                
                                <!-- District Selector -->
                                <div class="filter-item">
                                    <select id="f-district" style="width: 140px; cursor: pointer;">
                                        <option value="">All Districts</option>
                                    </select>
                                </div>
                                
                                <!-- Category Selector -->
                                <div class="filter-item">
                                    <select id="f-work" style="width: 140px; cursor: pointer;">
                                        <option value="">All Categories</option>
                                        <option value="Civil">Civil</option>
                                        <option value="Structural">Structural</option>
                                        <option value="Interior">Interior</option>
                                        <option value="Renovation">Renovation</option>
                                    </select>
                                </div>

                                <!-- Admin / Employee Filter (SUPER_ADMIN only) -->
                                <div class="filter-item" id="admin-filter-wrap" style="display:none;">
                                    <select id="f-admin" style="width: 150px; cursor: pointer;">
                                        <option value="">All Admins</option>
                                    </select>
                                </div>
                                <!-- Date Range Picker -->
                                <div class="filter-item" style="font-size: 12px; color: #64748b; gap: 4px;">
                                    <span style="font-weight: 500;">Date:</span>
                                    <input type="date" id="f-from" style="width: 125px; font-size: 12px;">
                                    <span>to</span>
                                    <input type="date" id="f-to" style="width: 125px; font-size: 12px;">
                                </div>
                                    
                                <!-- Action Buttons -->
                                <div class="filter-item" style="margin-left: auto; gap: 6px;">
                                    <button class="btn btn-outline" onclick="resetFilters()">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8"/><path d="M21 3v5h-5"/><path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16"/><path d="M3 21v-5h5"/></svg>
                                        Reset
                                    </button>
                                    <a href="${pageContext.request.contextPath}/admin/leads/matching" class="btn btn-matching">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="6"/><circle cx="12" cy="12" r="2"/></svg>
                                        Smart Matching
                                    </a>
                                    <button id="btn-export-excel" class="btn btn-outline" onclick="openExportModal()" style="display: none !important; border-color: #10b981 !important; color: #10b981 !important; background: rgba(16, 185, 129, 0.02) !important;">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"/><line x1="9" y1="9" x2="15" y2="9"/><line x1="9" y1="13" x2="15" y2="13"/><line x1="9" y1="17" x2="15" y2="17"/></svg>
                                        Export to Excel
                                    </button>
                                    <button id="btn-delete-selected" class="btn btn-outline" style="display: none; border-color: #ef4444; color: #ef4444;" onclick="deleteSelected()">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                                        Delete Selected
                                    </button>
                                    <a href="${pageContext.request.contextPath}/admin/leads/create" class="btn btn-primary">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                                        New Lead
                                    </a>
                                </div>
                            </div>

                            <!-- Table -->
                            <div class="tbl-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th id="th-chk-all" style="width: 30px; text-align: center;"></th>
                                            <th>Sr. No. / Creat Date</th>
                                            <th>Customer</th>
                                            <th>Location Details</th>
                                            <th>Work Details</th>
                                            <th>Reminders & Assignments</th>
                                            <th>Lead Status</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="leads-tbody">
                                        <tr>
                                            <td colspan="8" class="spin-wrap">
                                                <div class="spin"></div>&nbsp; Loading...
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>

                            <!-- Pagination -->
                            <div class="pagination" id="pg-bar" style="display:none; margin-top: 10px;">
                                <div class="pg-info" id="pg-info"></div>
                                <button class="pg-btn" id="pg-prev">&#8592;</button>
                                <div id="pg-nums" style="display:flex;gap:4px"></div>
                                <button class="pg-btn" id="pg-next">&#8594;</button>
                            </div>

                        </div>
                </div>
        </div>

        <!-- Status Change Modal -->
        <div class="modal-bg" id="mod-status" data-static-backdrop="true">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">Change Status</div>
                    <div class="modal-x" onclick="Modal.close('mod-status')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <input type="hidden" id="mod-lead-id">
                    <div class="form-row mb-2">
                        <label class="form-label req">New Status</label>
                        <select id="mod-status-val" class="form-input">
                            <option value="HOT">&#128293; Hot</option>
                            <option value="WARM">&#127777; Warm</option>
                            <option value="INTERESTED">&#128077; Interested</option>
                            <option value="COLD">&#10052; Cold</option>
                            <option value="PENDING">&#9203; Pending</option>
                            <option value="POSTPONED">&#9208; Postponed</option>
                            <option value="NOT_INTERESTED">Not Interested</option>
                            <option value="CANCELLED">Cancelled</option>
                            <option value="WORK_STARTED">Work Started</option>
                            <option value="SITE_FINAL">Site Final</option>
                        </select>
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label">Reminder Date</label>
                        <input type="date" id="mod-followup" class="form-input">
                    </div>
                    <div class="form-row">
                        <label class="form-label">Note</label>
                        <textarea id="mod-note" class="form-input" rows="3"
                            placeholder="Reason for change..."></textarea>
                    </div>
                </div>
                <div class="modal-ft" style="display:flex; justify-content:space-between; align-items:center; gap:8px;">
                    <button type="button" class="btn btn-outline" onclick="openUnifiedEditFromStatus()" style="border-color:#c7d2fe; color:#4338ca; background:#eef2ff;">Edit Lead &amp; Status</button>
                    <div style="display:flex; gap:8px; margin-left:auto;">
                        <button class="btn btn-outline" onclick="Modal.close('mod-status')">Cancel</button>
                        <button class="btn btn-primary" onclick="submitStatus()">Update Status</button>
                    </div>
                </div>
            </div>
        </div>

        <!-- Contractors Modal -->
        <div class="modal-bg" id="mod-contractors">
            <div class="modal" style="width: 98%; max-width: 98%;">
                <div class="modal-hd" style="display: flex; align-items: center; justify-content: space-between; gap: 15px; width: 100%; box-sizing: border-box; flex-wrap: wrap;">
                    <div style="display: flex; align-items: center; gap: 12px; flex: 1; flex-wrap: wrap;">
                        <div class="modal-title" style="white-space: nowrap; margin-bottom: 0; font-size: 14px; font-weight: 700;">Ranked Contractor Results</div>
                        <div id="modal-header-details" style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap; flex: 1;"></div>
                    </div>
                    <div class="modal-x" onclick="closeContractorsModal()" style="margin-left: auto;">&#10005;</div>
                </div>
                <div class="modal-bd" id="contractors-body" style="max-height: 85vh; overflow-y: auto;">
                    <!-- Contractor list will be rendered here -->
                </div>
                <div class="modal-ft" style="display:flex; justify-content:space-between; align-items:center; gap:10px;">
                    <button type="button" class="btn btn-primary" id="btn-list-next-lead" style="display:none;" onclick="openNextListMatchingLead()">Next Lead &#8594;</button>
                    <button class="btn btn-outline" onclick="closeContractorsModal()" style="margin-left:auto;">Close</button>
                </div>
            </div>
        </div>

        <!-- Follow-up History Modal -->
        <div class="modal-bg" id="mod-history">
            <div class="modal" style="max-width: 600px;">
                <div class="modal-hd">
                    <div class="modal-title" id="history-modal-title">Follow-up History</div>
                    <div class="modal-x" onclick="Modal.close('mod-history')">&#10005;</div>
                </div>
                <div class="modal-bd" style="max-height: 70vh; overflow-y: auto; padding: 15px;">
                    <div id="history-timeline" style="position: relative; padding-left: 20px; border-left: 2px solid #e2e8f0; margin-left: 10px;">
                        <!-- Timeline items will be rendered here dynamically -->
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-history')">Close</button>
                </div>
            </div>
        </div>

        <!-- Export Options Modal -->
        <div class="modal-bg" id="mod-export">
            <div class="modal" style="max-width: 500px;">
                <div class="modal-hd">
                    <div class="modal-title" style="display: flex; align-items: center; gap: 8px;">
                        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"/><line x1="9" y1="9" x2="15" y2="9"/><line x1="9" y1="13" x2="15" y2="13"/><line x1="9" y1="17" x2="15" y2="17"/></svg>
                        Export to Excel Options
                    </div>
                    <div class="modal-x" onclick="Modal.close('mod-export')">&#10005;</div>
                </div>
                <div class="modal-bd" style="padding: 20px;">
                    <p class="muted" style="font-size: 13px; margin-top: 0; margin-bottom: 16px;">Configure your export filters and data columns before generating the file.</p>
                    
                    <div class="form-row mb-3" style="display: flex; flex-direction: column; gap: 6px; margin-bottom: 15px;">
                        <label class="form-label" style="font-weight: 600; font-size: 13px; color: #334155;">Status Filter</label>
                        <select id="exp-status" class="form-input" style="width: 100%; height: 38px; border-radius: 8px; border: 1px solid #cbd5e1; padding: 0 10px; box-sizing: border-box;">
                            <option value="">All Statuses</option>
                            <option value="HOT">🔥 Hot</option>
                            <option value="WARM">🌡️ Warm</option>
                            <option value="INTERESTED">👍 Interested</option>
                            <option value="COLD">❄️ Cold</option>
                            <option value="PENDING">⏳ Pending</option>
                            <option value="POSTPONED">⏸ Postponed</option>
                            <option value="UNASSIGNED">❌ Unassigned</option>
                            <option value="NOT_INTERESTED">Not Interested</option>
                            <option value="CANCELLED">Cancelled</option>
                            <option value="WORK_STARTED">Work Started</option>
                            <option value="SITE_FINAL">Site Final</option>
                        </select>
                    </div>

                    <div class="form-row mb-3" style="display: flex; flex-direction: column; gap: 6px; margin-bottom: 15px;">
                        <label class="form-label" style="font-weight: 600; font-size: 13px; color: #334155;">State Filter</label>
                        <select id="exp-state" class="form-input" style="width: 100%; height: 38px; border-radius: 8px; border: 1px solid #cbd5e1; padding: 0 10px; box-sizing: border-box; cursor: pointer;">
                            <option value="">All States</option>
                        </select>
                    </div>

                    <div class="form-row mb-3" style="display: flex; flex-direction: column; gap: 6px; margin-bottom: 15px;">
                        <label class="form-label" style="font-weight: 600; font-size: 13px; color: #334155;">District Filter</label>
                        <select id="exp-district" class="form-input" style="width: 100%; height: 38px; border-radius: 8px; border: 1px solid #cbd5e1; padding: 0 10px; box-sizing: border-box; cursor: pointer;">
                            <option value="">All Districts</option>
                        </select>
                    </div>

                    <div class="form-row mb-3" id="exp-admin-wrap" style="display: none; flex-direction: column; gap: 6px; margin-bottom: 15px;">
                        <label class="form-label" style="font-weight: 600; font-size: 13px; color: #334155;">Admin Filter</label>
                        <select id="exp-admin" class="form-input" style="width: 100%; height: 38px; border-radius: 8px; border: 1px solid #cbd5e1; padding: 0 10px; box-sizing: border-box; cursor: pointer;">
                            <option value="">All Admins</option>
                        </select>
                    </div>

                    <div class="form-row mb-3" style="display: flex; flex-direction: column; gap: 6px; margin-bottom: 15px;">
                        <label class="form-label" style="font-weight: 600; font-size: 13px; color: #334155;">Date Range</label>
                        <div style="display: flex; align-items: center; gap: 8px;">
                            <input type="date" id="exp-from" class="form-input" style="width: 48%; height: 38px; border-radius: 8px; border: 1px solid #cbd5e1; padding: 0 10px; font-size: 13px; box-sizing: border-box;">
                            <span class="muted">to</span>
                            <input type="date" id="exp-to" class="form-input" style="width: 48%; height: 38px; border-radius: 8px; border: 1px solid #cbd5e1; padding: 0 10px; font-size: 13px; box-sizing: border-box;">
                        </div>
                    </div>

                    <div class="form-row mb-3" style="display: flex; flex-direction: column; gap: 6px; margin-bottom: 15px;">
                        <label class="form-label" style="font-weight: 600; font-size: 13px; color: #334155;">Data Columns</label>
                        <div style="display: flex; flex-direction: column; gap: 8px; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 12px; box-sizing: border-box;">
                            <label style="display: flex; align-items: flex-start; gap: 8px; cursor: pointer; font-size: 13px; color: #1e293b; margin-bottom: 0;">
                                <input type="radio" name="exp-density" value="imp" checked style="margin-top: 3px; cursor: pointer;">
                                <div>
                                    <strong style="color: #0f172a;">Only Important Data (Recommended)</strong>
                                    <div class="muted" style="font-size: 11px; margin-top: 2px;">Export Lead ID, Created Date, Name, Mobile numbers, State, District, Construction Work, Budget, Status. Clean & clutter-free.</div>
                                </div>
                            </label>
                            <label style="display: flex; align-items: flex-start; gap: 8px; cursor: pointer; font-size: 13px; color: #1e293b; margin-top: 6px; border-top: 1px solid #e2e8f0; padding-top: 8px; margin-bottom: 0;">
                                <input type="radio" name="exp-density" value="all" style="margin-top: 3px; cursor: pointer;">
                                <div>
                                    <strong style="color: #0f172a;">Full Details</strong>
                                    <div class="muted" style="font-size: 11px; margin-top: 2px;">Export all available columns, including address, notes, pincode, assigned employee, contractor sending log details.</div>
                                </div>
                            </label>
                        </div>
                    </div>
                </div>
                <div class="modal-ft" style="display: flex; justify-content: flex-end; gap: 10px; border-top: 1px solid #e2e8f0; padding: 12px 20px;">
                    <button class="btn btn-outline" onclick="Modal.close('mod-export')" style="height: 38px !important; border-radius: 8px !important;">Cancel</button>
                    <button id="btn-do-export" class="btn btn-primary" onclick="submitExport()" style="height: 38px !important; border-radius: 8px !important; background: #10b981 !important; border-color: #10b981 !important; box-shadow: 0 4px 10px rgba(16, 185, 129, 0.2) !important;">
                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 4px;"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
                        Download Excel
                    </button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                    /* ── State ── */
                var S = { 
                    page: 0, 
                    size: 20, 
                    status: '', 
                    assignStatus: '',
                    search: '', 
                    district: '', 
                    state: '', 
                    work: '', 
                    empId: '', 
                    from: '', 
                    to: '' 
                };
                var shouldRestoreScroll = false;
                var lastLoadedLeads = [];
                var pendingFocusLeadId = null;
                var nextListMatchingLeadId = null;

                function buildLeadsUrl() {
                    var p = new URLSearchParams();
                    if (S.page > 0) p.set('page', String(S.page + 1));
                    if (S.status) p.set('status', S.status);
                    if (S.assignStatus) p.set('assignStatus', S.assignStatus);
                    if (S.search) p.set('search', S.search);
                    if (S.state) p.set('state', S.state);
                    if (S.district) p.set('district', S.district);
                    if (S.work) p.set('work', S.work);
                    if (S.empId) p.set('empId', S.empId);
                    if (S.from) p.set('from', S.from);
                    if (S.to) p.set('to', S.to);
                    var qs = p.toString();
                    return window.location.pathname + (qs ? '?' + qs : '');
                }

                function syncLeadsUrl() {
                    var url = buildLeadsUrl();
                    try {
                        window.history.replaceState(null, '', url);
                        sessionStorage.setItem('leads_last_url', window.location.href);
                    } catch (e) {}
                }

                function getCurrentTabLabel() {
                    var activeTab = document.querySelector('.tabs .tab.on');
                    if (activeTab) {
                        var txt = activeTab.textContent.replace(/\d+/g, '').trim();
                        if (txt && txt.toLowerCase() !== 'all') return txt + ' Leads';
                    }
                    return 'All Leads';
                }

                function focusLeadRow(leadId) {
                    if (!leadId) return;
                    var row = document.getElementById('lead-row-' + leadId);
                    if (!row) return;
                    row.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    row.classList.remove('row-flash');
                    void row.offsetWidth;
                    row.classList.add('row-flash');
                    setTimeout(function () { row.classList.remove('row-flash'); }, 5100);
                }

                function closeContractorsModal() {
                    Modal.close('mod-contractors');
                    if (pendingFocusLeadId) {
                        var targetId = pendingFocusLeadId;
                        pendingFocusLeadId = null;
                        setTimeout(function () { focusLeadRow(targetId); }, 60);
                    }
                }

                function openNextListMatchingLead() {
                    if (!nextListMatchingLeadId) return;
                    var targetId = nextListMatchingLeadId;
                    pendingFocusLeadId = targetId;
                    focusLeadRow(targetId);
                    runMatching(targetId);
                }

                function highlightReturnedLead() {
                    var lastId = sessionStorage.getItem('leads_last_lead_id');
                    if (!lastId) return;
                    sessionStorage.removeItem('leads_last_lead_id');
                    var targetId = lastId;
                    var assignedId = null;
                    var prevIds = [];
                    try {
                        assignedId = sessionStorage.getItem('leads_last_assigned_id');
                        var prevRaw = sessionStorage.getItem('leads_last_page_ids');
                        sessionStorage.removeItem('leads_last_page_ids');
                        if (prevRaw) prevIds = JSON.parse(prevRaw) || [];
                    } catch (e) {}
                    if (assignedId && String(assignedId) === String(lastId)) {
                        sessionStorage.removeItem('leads_last_assigned_id');
                        if (typeof resolveNextLeadTargetId === 'function') {
                            var resolved = resolveNextLeadTargetId(prevIds, lastId, lastLoadedLeads.map(function (l) { return String(l.id); }));
                            if (resolved) targetId = resolved;
                        }
                    }
                    var row = document.getElementById('lead-row-' + targetId);
                    if (row) {
                        if ((assignedId && String(assignedId) === String(lastId)) || !sessionStorage.getItem('leads_win_scroll')) {
                            row.scrollIntoView({ behavior: 'smooth', block: 'center' });
                        }
                        row.classList.remove('row-flash');
                        void row.offsetWidth;
                        row.classList.add('row-flash');
                        setTimeout(function () { row.classList.remove('row-flash'); }, 5100);
                    }
                }

                window.addEventListener('pageshow', function (e) {
                    if (e.persisted && window._leadsPageReady) {
                        var tbl = document.querySelector('.tbl-wrap');
                        var savedScroll = tbl ? tbl.scrollTop : 0;
                        loadCounts();
                        loadLeads(function () {
                            if (tbl) tbl.scrollTop = savedScroll;
                        });
                    }
                });

                document.addEventListener('DOMContentLoaded', function () {
                    // Sidebar
                    document.getElementById('nav-leads-all').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Leads';

                    // Restore filter & page state from URL query params first (preserves Back button & refresh), then sessionStorage fallback
                    var params = new URLSearchParams(window.location.search);
                    var hasUrlState = params.has('page') || params.has('status') || params.has('assignStatus') ||
                        params.has('search') || params.has('state') || params.has('district') ||
                        params.has('work') || params.has('empId') || params.has('from') || params.has('to');

                    if (hasUrlState) {
                        var pgParam = parseInt(params.get('page'), 10);
                        S.page = (!isNaN(pgParam) && pgParam > 0) ? (pgParam - 1) : 0;
                        S.status = params.get('status') || '';
                        S.assignStatus = params.get('assignStatus') || '';
                        S.search = params.get('search') || '';
                        S.state = params.get('state') || '';
                        S.district = params.get('district') || '';
                        S.work = params.get('work') || '';
                        S.empId = params.get('empId') || '';
                        S.from = params.get('from') || '';
                        S.to = params.get('to') || '';
                    } else {
                        var savedState = sessionStorage.getItem('leads_state');
                        if (savedState) {
                            try {
                                var parsed = JSON.parse(savedState);
                                S = Object.assign(S, parsed);
                                shouldRestoreScroll = true;
                            } catch (e) { }
                        }
                    }
                    sessionStorage.removeItem('leads_state');
                    if (sessionStorage.getItem('leads_scroll') || sessionStorage.getItem('leads_last_lead_id')) {
                        shouldRestoreScroll = true;
                    }

                    document.getElementById('search').value = S.search || '';
                    if (S.work) document.getElementById('f-work').value = S.work;
                    if (S.from) document.getElementById('f-from').value = S.from;
                    if (S.to) document.getElementById('f-to').value = S.to;
                    // Restore active tab from state
                    setActiveTabByValue(S.status, S.assignStatus);

                    // User
                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
                        var u = r.data;
                        window.currentUser = u; // Store for filters
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();

                        if (u.role === 'SUPER_ADMIN') {
                            var exportBtn = document.getElementById('btn-export-excel');
                            if (exportBtn) {
                                exportBtn.style.setProperty('display', 'inline-flex', 'important');
                            }
                            var thChkAll = document.getElementById('th-chk-all');
                            if (thChkAll) {
                                thChkAll.innerHTML = '<input type="checkbox" id="chk-all" onchange="toggleAll(this)">';
                            }
                            // Show admin filter and load employees
                            var adminWrap = document.getElementById('admin-filter-wrap');
                            if (adminWrap) adminWrap.style.display = '';
                            loadAdmins();
                        }

                        loadStates();
                        loadCounts();
                        loadLeads();
                        window._leadsPageReady = true;
                    });

                    bindTabs();
                    bindSearch();
                    bindFilters();
                    bindPagination();
                    bindCards();
                });


                /* ── Counts ── */
                function loadCounts() {
                    var q = S.empId ? ('?assignedTo=' + encodeURIComponent(S.empId)) : '';
                    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/counts' + q).then(function (r) {
                        var c = r.data;
                        setText('cnt-all', c.all || 0);
                        setText('cnt-HOT', c.HOT || 0);
                        setText('cnt-WARM', c.WARM || 0);
                        setText('cnt-INTERESTED', c.INTERESTED || 0);
                        setText('cnt-COLD', c.COLD || 0);
                        setText('cnt-UNASSIGNED', c.UNASSIGNED || 0);
                        setText('cnt-ASSIGNED_TOTAL', c.ASSIGNED_TOTAL || 0);
                        setText('cnt-P', c.POSTPONED || 0);
                        setText('cnt-CANCELLED', c.CANCELLED || 0);
                        setText('cnt-NOT_INTERESTED', c.NOT_INTERESTED || 0);
                        setText('cnt-WORK_STARTED', c.WORK_STARTED || 0);
                        setText('cnt-SITE_FINAL', c.SITE_FINAL || 0);

                       
                    });
                }
                function setText(id, v) { var el = document.getElementById(id); if (el) el.textContent = v; }

                /* ── Leads ── */
                function loadLeads(onDone, opts) {
                    opts = opts || {};
                    syncLeadsUrl();
                    var tbody = document.getElementById('leads-tbody');
                    var existingTbl = document.querySelector('.tbl-wrap');
                    var prevTblScroll = existingTbl ? existingTbl.scrollTop : 0;
                    var prevWinScroll = window.pageYOffset || document.documentElement.scrollTop || 0;
                    if (!opts.preserveTable) {
                        // Skeleton loader
                        tbody.innerHTML = Array(5).fill(0).map(function () {
                            return '<tr><td colspan="8" style="padding: 12px 24px"><div class="skeleton sk-row"></div></td></tr>';
                        }).join('');
                    }

                    var q = '?page=' + S.page + '&size=' + S.size;
                    if (S.status) q += '&status=' + encodeURIComponent(S.status);
                    if (S.assignStatus) q += '&assignStatus=' + encodeURIComponent(S.assignStatus);
                    if (S.search) q += '&search=' + encodeURIComponent(S.search);
                    if (S.district) q += '&district=' + encodeURIComponent(S.district);
                    if (S.state) q += '&stateName=' + encodeURIComponent(S.state);
                    if (S.work) q += '&work=' + encodeURIComponent(S.work);
                    if (S.empId) q += '&assignedTo=' + S.empId;
                    if (S.from) q += '&fromDate=' + S.from;
                    if (S.to) q += '&toDate=' + S.to;

                    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads' + q).then(function (r) {
                        if (r.data && r.data.totalPages > 0 && S.page >= r.data.totalPages) {
                            S.page = r.data.totalPages - 1;
                            syncLeadsUrl();
                            loadLeads(onDone, opts);
                            return;
                        }
                        renderTable(r.data.content);
                        renderPagination(r.data);
                        
                        if (opts.preserveTable) {
                            var tblAfter = document.querySelector('.tbl-wrap');
                            if (tblAfter && prevTblScroll > 0) tblAfter.scrollTop = prevTblScroll;
                            if (prevWinScroll > 0) window.scrollTo(0, prevWinScroll);
                        } else if (shouldRestoreScroll) {
                            var scroll = sessionStorage.getItem('leads_scroll');
                            var winScroll = sessionStorage.getItem('leads_win_scroll');
                            if (scroll || winScroll) {
                                setTimeout(function() {
                                    var tblWrap = document.querySelector('.tbl-wrap');
                                    if (tblWrap && scroll) tblWrap.scrollTop = parseInt(scroll, 10) || 0;
                                    if (winScroll) window.scrollTo(0, parseInt(winScroll, 10) || 0);
                                }, 50);
                            }
                            sessionStorage.removeItem('leads_scroll');
                            sessionStorage.removeItem('leads_win_scroll');
                            shouldRestoreScroll = false;
                        }
                        highlightReturnedLead();
                        if (typeof onDone === 'function') onDone();
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="8" class="empty">Failed to load: ' + esc(e.message) + '</td></tr>';
                    });
                }

                function renderTable(leads) {
                    lastLoadedLeads = leads || [];
                    window.lastLoadedLeads = lastLoadedLeads;
                    var tbody = document.getElementById('leads-tbody');
                    if (!leads || leads.length === 0) {
                        var emptyMsg = 'No leads found';
                        var emptySubMsg = '';
                        if (S.empId) {
                            var adminSel = document.getElementById('f-admin');
                            var adminName = adminSel ? adminSel.options[adminSel.selectedIndex].text : 'selected admin';
                            emptyMsg = 'No leads found for <strong>' + esc(adminName) + '</strong>';
                            emptySubMsg = '<div style="margin-top:6px; font-size:12px; color:#94a3b8;">This admin has no assigned leads matching your current filters.</div>';
                        }
                        tbody.innerHTML = '<tr><td colspan="8"><div class="empty" style="padding: 32px 0;">'
                            + '<svg xmlns="http://www.w3.org/2000/svg" width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="margin-bottom:10px; display:block; margin-left:auto; margin-right:auto;"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>'
                            + emptyMsg + emptySubMsg
                            + '</div></td></tr>';
                        return;
                    }

                    tbody.innerHTML = leads.map(function (l) {
                        var initials = (l.customerName || 'U').split(' ').map(function (n) { return n[0] }).join('').toUpperCase().substring(0, 2);
                        var empName = l.assignedEmployeeName || '—';
                        return '<tr id="lead-row-' + l.id + '" class="tr-click" onclick="goToDetail(' + l.id + ')">'
                            + (window.currentUser && window.currentUser.role === 'SUPER_ADMIN' ? '<td style="text-align: center;" onclick="event.stopPropagation();"><input type="checkbox" class="chk-lead" value="' + l.id + '" onchange="updateDeleteBtn()"></td>' : '<td></td>')
                            + '<td>'
                            + '  <div class="muted small">#' + l.id + '</div>'
                            + '  <div class="muted small" style="font-size: 10px; margin-top: 4px;">' + fmtShortDate(l.createdAt) + '</div>'
                            + (l.source && l.source !== 'MANUAL' ? '  <div class="badge" style="background:#f1f5f9; color:#475569; font-size:9.5px; padding:1px 4px; border-radius:3px; margin-top:4px; display:inline-block; font-weight:500;">' + esc(l.source) + '</div>' : '')
                            + '</td>'
                            + '<td><div style="display:flex; align-items:center; gap:12px">'
                            + '  <div class="initials-circle">' + initials + '</div>'
                            + '  <div>'
                            + '    <div class="fw">' + esc(l.customerName) + '</div>'
                            + '    <div class="muted small" style="margin-top: 2px;">📞 ' + maskMob(l.mobile) + (l.alternativeMobile ? ' / ' + maskMob(l.alternativeMobile) : '') + '</div>'
                            + '    <div class="muted small" style="font-size:10px; margin-top: 2px;">By: ' + esc(l.createdBy || 'System') + '</div>'
                            + (l.assignedEmployeeName ? '    <div class="muted small" style="color:#6366f1; font-weight:500; font-size:10px; margin-top: 2px;">Agent: ' + esc(l.assignedEmployeeName) + '</div>' : '')
                            + '  </div>'
                            + '</div></td>'
                            + '<td>'
                            + '  <div>' + esc(l.district || '—') + (l.state ? ', ' + esc(l.state) : '') + '</div>'
                            + '  <div class="muted small">PIN: ' + esc(l.pincode || '—') + '</div>'
                            + (l.address ? '  <div class="muted small" style="font-size:10px; text-overflow:ellipsis; overflow:hidden; white-space:nowrap; max-width:160px; display:block; margin-top:2px;" title="' + esc(l.address) + '">📍 ' + esc(l.address) + '</div>' : '')
                            + '</td>'
                            + '<td>'
                            + '  <div class="fw">' + esc(l.constructionWork || '—') + '</div>'
                            + '  <div class="muted small" style="margin-top: 2px;">Area: ' + esc(l.workArea || '—') + ' Sq. ft | Date: ' + esc(l.workDate || '—') + '</div>'
                            + '  <div class="muted small" style="margin-top: 2px;">Budget: <strong>' + esc(l.budget || '—') + '</strong>' + (l.workingPattern ? ' | ' + esc(l.workingPattern) : '') + '</div>'
                            + '</td>'
                            + '<td>'
                            + '  <div class="muted small" style="font-size: 11px; display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">'
                            + '    <span>📅 Sent: <strong>' + (l.lastSentAt ? fmtDT(l.lastSentAt) : '—') + '</strong> (Total: <span class="badge" style="background:#e0e7ff; color:#4338ca; font-size:9.5px; padding:0.5px 4px; border-radius:3px; font-weight:600;">' + (l.totalContractorsSent || 0) + '</span>)</span>'
                            + '    <button class="btn btn-outline btn-xs" onclick="openHistoryModal(' + l.id + ', \'' + esc(l.customerName) + '\')" style="padding: 1px 4px !important; height: 18px; font-size: 9.5px !important; line-height: 1; margin-bottom: 0; display: inline-flex; align-items: center; gap: 3px;" title="View Follow-up History"><svg xmlns="http://www.w3.org/2000/svg" width="10" height="10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>History</button>'
                            + (l.followUpDate ? '    <span style="color:#b45309; font-weight:500;">📅 ' + esc(l.followUpDate) + '</span>' : '    <span class="muted">📅 No Reminder</span>')
                            + '  </div>'
                            + (l.lastContractorName && l.lastContractorName !== '—'
                                ? (l.lastContractorStatusReason
                                    ? '  <div class="xsmall" style="margin-top: 3px; color: #dc2626; font-weight: 700; font-size: 11px;">👷 Assigned: ' + esc(l.lastContractorName) + ' [' + esc(l.lastContractorStatusReason) + ']' + (l.lastContractorAction ? ' (' + esc(l.lastContractorAction) + ')' : '') + '</div>'
                                    : '  <div class="muted xsmall" style="margin-top: 3px; color: #15803d; font-weight: 500; font-size: 11px; display:flex; align-items:center; gap:5px; flex-wrap:wrap;"><span>👷 Assigned: ' + esc(l.lastContractorName) + (l.lastContractorAction ? ' (' + esc(l.lastContractorAction) + ')' : '') + '</span>' + (l.lastContractorIsNew ? renderNewContractorTagHtml({ isNewContractor: true }) : '') + '</div>')
                                : '')
                            + (l.finalizedContractorName && l.finalizedContractorName !== '—'
                                ? '  <div style="margin-top: 4px; display: inline-flex; align-items: center; gap: 4px; background: ' + (l.finalizedContractorStatusReason ? '#fef2f2' : 'rgba(16, 185, 129, 0.08)') + '; color: ' + (l.finalizedContractorStatusReason ? '#dc2626' : '#10b981') + '; border: 1px solid ' + (l.finalizedContractorStatusReason ? '#fca5a5' : 'rgba(16, 185, 129, 0.2)') + '; border-radius: 6px; padding: 2px 8px; font-size: 11px; font-weight: ' + (l.finalizedContractorStatusReason ? '700' : '600') + '; width: fit-content;">'
                                  + '<svg xmlns="http://www.w3.org/2000/svg" width="10" height="10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="margin-right:2px;"><circle cx="12" cy="8" r="6"/><path d="M15.477 12.89 17 22l-5-3-5 3 1.523-9.11"/></svg>'
                                  + 'Finalized By: ' + esc(l.finalizedContractorName) + (l.finalizedContractorStatusReason ? ' [' + esc(l.finalizedContractorStatusReason) + ']' : '')
                                  + (!l.finalizedContractorStatusReason && l.finalizedContractorIsNew ? ' ' + renderNewContractorTagHtml({ isNewContractor: true }) : '')
                                  + '</div>'
                                : '')
                            + (l.note ? '  <div class="muted small lead-note" style="margin-top: 4px; padding: 4px 6px;" title="' + esc(l.note) + '">📝 ' + esc(l.note) + '</div>' : '')
                            + '</td>'
                            + '<td>' + badgeHtml(l.status) + '</td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act">'
                            + '    <button onclick="openStatus(' + l.id + ',\'' + l.status + '\')" class="btn-icon" title="Change Status">'
                            + '      <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"/><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"/></svg>'
                            + '    </button>'
                            + '    <button onclick="runMatching(' + l.id + ')" class="btn-icon" title="Match Contractors" style="color:var(--primary); margin-left: 6px;">'
                            + '      <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="6"/><circle cx="12" cy="12" r="2"/></svg>'
                            + '    </button>'
                            + (window.currentUser && window.currentUser.role === 'SUPER_ADMIN' ? '    <button onclick="deleteLead(' + l.id + ', event)" class="btn-icon" title="Delete Lead" style="color:#ef4444; margin-left: 6px;"><svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"></polyline><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path></svg></button>' : '')
                            + '  </div></td>'
                            + '</tr>';
                    }).join('');
                }

                function goToDetail(id) {
                    syncLeadsUrl();
                    sessionStorage.setItem('leads_state', JSON.stringify(S));
                    sessionStorage.setItem('leads_last_lead_id', String(id));
                    sessionStorage.setItem('leads_last_page_ids', JSON.stringify(lastLoadedLeads.map(function (l) { return String(l.id); })));
                    var tbl = document.querySelector('.tbl-wrap');
                    if (tbl) sessionStorage.setItem('leads_scroll', tbl.scrollTop);
                    sessionStorage.setItem('leads_win_scroll', String(window.pageYOffset || document.documentElement.scrollTop || 0));
                    var label = getCurrentTabLabel() + ' (Page ' + (S.page + 1) + ')';
                    if (window.LeadNav) {
                        LeadNav.saveReturnContext(window.location.href, label);
                    } else {
                        sessionStorage.setItem('leads_return_url', window.location.href);
                        sessionStorage.setItem('leads_return_label', label);
                    }
                    location.href = (window.CONTEXT_PATH || '') + '/admin/leads/' + id;
                }

                /* ── Pagination ── */
                function renderPagination(p) {
                    renderSmartPagination(p, function (pg) {
                        S.page = pg;
                        var tblWrap = document.querySelector('.tbl-wrap');
                        if (tblWrap) tblWrap.scrollTop = 0;
                        loadLeads();
                    }, {
                        barId: 'pg-bar',
                        infoId: 'pg-info',
                        prevId: 'pg-prev',
                        nextId: 'pg-next',
                        numsId: 'pg-nums'
                    });
                }

                function bindPagination() {
                    // Handled dynamically by renderSmartPagination (prev/next + direct page jump)
                }

                /* ── Tabs ── */
                function bindTabs() {
                    document.querySelectorAll('.tab').forEach(function (t) {
                        t.addEventListener('click', function () {
                            S.status = t.dataset.status || '';
                            S.assignStatus = t.dataset.assignStatus || '';
                            S.page = 0;
                            setActiveTab(t);
                            loadLeads();
                        });
                    });
                }
                    function setActiveTab(tab) {
                        var tabEl = (typeof tab === 'string') ? document.querySelector('[data-status="' + tab + '"]') : tab;
                        document.querySelectorAll('.tab').forEach(function (t) {
                            t.classList.toggle('on', t === tabEl);
                        });
                    }
                    function setActiveTabByValue(status, assignStatus) {
                    document.querySelectorAll('.tab').forEach(function (t) {
                        var match = false;
                        if (assignStatus) match = t.dataset.assignStatus === assignStatus;
                        else match = (t.dataset.status || '') === status;
                        t.classList.toggle('on', match);
                    });
                            }
                            function bindCards() {
                                document.querySelectorAll('.stat-card.clickable').forEach(function (c) {
                                    c.addEventListener('click', function () {
                                        S.status = c.dataset.status || '';
                                        S.assignStatus = c.dataset.assignStatus || '';
                                        S.page = 0;
                                        setActiveTabByValue(S.status, S.assignStatus);
                                        loadLeads();
                                    });
                    });
                }

                /* ── Search ── */
                function bindSearch() {
                    document.getElementById('search').addEventListener('input', debounce(function (e) {
                        S.search = e.target.value.trim();
                        S.page = 0;
                        loadLeads();
                    }, 400));
                }

                /* ── Filters ── */
                    window._empMap = {}; // empId -> employee data

                    function loadAdmins() {
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/employees?size=200&isActive=true').then(function (r) {
                            var list = (r.data && r.data.content) ? r.data.content : [];
                            var sel = document.getElementById('f-admin');
                            list.forEach(function (emp) {
                                window._empMap[emp.id] = emp; // store for later use
                                var o = document.createElement('option');
                                o.value = emp.id;
                                o.textContent = emp.name + (emp.role ? ' (' + emp.role.replace('_', ' ') + ')' : '');
                                sel.appendChild(o);
                            });
                            // Restore saved empId
                            if (S.empId) {
                                sel.value = S.empId;
                                var emp = window._empMap[S.empId];
                                if (emp && !S.state) {
                                    var districts = emp.districtList || [];
                                    var isAll = districts.length === 1 && districts[0] === 'ALL';
                                    if (!isAll && districts.length > 0) {
                                        var dSel = document.getElementById('f-district');
                                        dSel.innerHTML = '<option value="">All Districts (' + districts.length + ' assigned)</option>';
                                        districts.forEach(function (d) {
                                            var o = document.createElement('option');
                                            o.value = d; o.textContent = d;
                                            dSel.appendChild(o);
                                        });
                                        if (S.district) dSel.value = S.district;
                                    }
                                }
                            }
                        });
                    }

                function loadStates() {
                    var u = window.currentUser;
                    var sel = document.getElementById('f-state');
                    if (u.role === 'SUPER_ADMIN') {
                        API.get((window.CONTEXT_PATH || '') + '/api/location/states').then(function (r) {
                            r.data.forEach(function (s) {
                                var o = document.createElement('option');
                                o.value = s.stateName; o.textContent = s.stateName;
                                o.dataset.id = s.stateId;
                                sel.appendChild(o);
                            });
                            // Restore saved state and district after states are loaded
                            if (S.state) {
                                sel.value = S.state;
                                var opt = sel.options[sel.selectedIndex];
                                if (opt && opt.dataset.id) {
                                    loadDistricts(opt.dataset.id, function () {
                                        if (S.district) {
                                            document.getElementById('f-district').value = S.district;
                                        }
                                    });
                                }
                            }
                        });
                    } else {
                        var states = u.stateList || [];
                        states.forEach(function (s) {
                            var o = document.createElement('option');
                            o.value = s; o.textContent = s;
                            sel.appendChild(o);
                        });
                        if (states.length === 1) {
                            sel.value = states[0]; S.state = states[0];
                            sel.disabled = true; sel.style.background = '#f1f5f9';
                            loadDistricts(null, function () {
                                if (S.district) {
                                    document.getElementById('f-district').value = S.district;
                                }
                            });
                        } else if (S.state) {
                            // Restore saved state for non-admin users
                            sel.value = S.state;
                            loadDistricts(null, function () {
                                if (S.district) {
                                    document.getElementById('f-district').value = S.district;
                                }
                            });
                        }
                    }
                }

                    function loadDistricts(stateId, callback) {
                    var u = window.currentUser;
                    var sel = document.getElementById('f-district');
                    sel.innerHTML = '<option value="">All Districts</option>';

                    if (u.role === 'SUPER_ADMIN') {
                        if (!stateId) { if (callback) callback(); return; }
                        API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(function (r) {
                            r.data.forEach(function (d) {
                                var o = document.createElement('option');
                                o.value = d.districtName; o.textContent = d.districtName;
                                sel.appendChild(o);
                            });
                            if (callback) callback();
                        });
                    } else {
                        var districts = u.districtList || [];
                        districts.forEach(function (d) {
                            var o = document.createElement('option');
                            o.value = d; o.textContent = d;
                            sel.appendChild(o);
                        });
                        if (districts.length === 1) {
                            sel.value = districts[0]; S.district = districts[0];
                            sel.disabled = true; sel.style.background = '#f1f5f9';
                        }
                        if (callback) callback();
                    }
                }



                function bindFilters() {
                    document.getElementById('f-state').addEventListener('change', function () {
                        S.state = this.value; 
                        S.district = '';
                        S.page = 0; 
                        var opt = this.options[this.selectedIndex];
                        loadDistricts(opt.dataset.id);
                        loadLeads();
                    });
                    document.getElementById('f-district').addEventListener('change', function () {
                        S.district = this.value; S.page = 0; loadLeads();
                    });
                    document.getElementById('f-work').addEventListener('change', function () {
                        S.work = this.value; S.page = 0; loadLeads();
                    });

                    document.getElementById('f-from').addEventListener('change', function () {
                        S.from = this.value; S.page = 0; loadLeads();
                    });
                    document.getElementById('f-to').addEventListener('change', function () {
                        S.to = this.value; S.page = 0; loadLeads();
                    });
                    var adminSel = document.getElementById('f-admin');
                    if (adminSel) {
                        adminSel.addEventListener('change', function () {
                            S.empId = this.value;
                            S.page = 0;
                            // Clear manual state/district — backend filters by admin territory automatically
                            S.state = '';
                            S.district = '';

                            var stateSel = document.getElementById('f-state');
                            var distSel = document.getElementById('f-district');

                            if (!S.empId) {
                                // Admin cleared → restore full state/district dropdowns
                                stateSel.value = '';
                                loadStates();
                                loadCounts();
                                loadLeads();
                                return;
                            }

                            var emp = window._empMap[S.empId];
                            if (!emp) { loadCounts(); loadLeads(); return; }

                            var states = emp.stateList || [];
                            var districts = emp.districtList || [];
                            var isAll = (states.length === 1 && states[0] === 'ALL') ||
                                (districts.length === 1 && districts[0] === 'ALL');

                            // Always reset manual state selection
                            stateSel.value = '';

                            if (isAll) {
                                // Employee covers all areas — just reload
                                distSel.innerHTML = '<option value="">All Districts</option>';
                            } else {
                                // Populate district dropdown with admin's districts for optional refinement
                                distSel.innerHTML = '<option value="">All Districts (' + districts.length + ' assigned)</option>';
                                districts.forEach(function (d) {
                                    var o = document.createElement('option');
                                    o.value = d; o.textContent = d;
                                    distSel.appendChild(o);
                                });
                            }

                            loadCounts();
                            loadLeads();
                        });
                    }
                }


                function resetFilters() {
                    S = { page: 0, size: 20, status: '', assignStatus: '', search: '', district: '', state: '', work: '', empId: '', from: '', to: '' };
                    document.getElementById('search').value = '';
                    document.getElementById('f-state').value = '';
                    document.getElementById('f-district').innerHTML = '<option value="">All Districts</option>';
                    document.getElementById('f-work').value = '';
                    var adminSel = document.getElementById('f-admin');
                    if (adminSel) adminSel.value = '';
                    document.getElementById('f-from').value = '';
                    document.getElementById('f-to').value = '';
                    setActiveTab('');
                    loadCounts();
                    loadLeads();
                }

                /* ── Status Modal ── */
                function openStatus(id, current) {
                    document.getElementById('mod-lead-id').value = id;
                    setSelectOptionSafe(document.getElementById('mod-status-val'), current);
                    document.getElementById('mod-note').value = '';
                    document.getElementById('mod-followup').value = '';
                    Modal.open('mod-status');
                }
                function formatToDDMMYYYY(d) {
                    if (!d) return null;
                    var p = d.split('-');
                    if (p.length === 3) return p[2] + '/' + p[1] + '/' + p[0];
                    return d;
                }

                function openUnifiedEditFromStatus() {
                    var id = document.getElementById('mod-lead-id').value;
                    if (!id) return;
                    Modal.close('mod-status');
                    syncLeadsUrl();
                    sessionStorage.setItem('leads_state', JSON.stringify(S));
                    sessionStorage.setItem('leads_last_lead_id', String(id));
                    sessionStorage.setItem('leads_last_page_ids', JSON.stringify(lastLoadedLeads.map(function (l) { return String(l.id); })));
                    var tbl = document.querySelector('.tbl-wrap');
                    if (tbl) sessionStorage.setItem('leads_scroll', tbl.scrollTop);
                    sessionStorage.setItem('leads_win_scroll', String(window.pageYOffset || document.documentElement.scrollTop || 0));
                    var label = getCurrentTabLabel() + ' (Page ' + (S.page + 1) + ')';
                    if (window.LeadNav) {
                        LeadNav.saveReturnContext(window.location.href, label);
                    }
                    location.href = (window.CONTEXT_PATH || '') + '/admin/leads/' + id + '?openEdit=true';
                }

                function submitStatus() {
                    var id = document.getElementById('mod-lead-id').value;
                    API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + id + '/status', {
                        status: document.getElementById('mod-status-val').value,
                        note: document.getElementById('mod-note').value,
                        followUpDate: formatToDDMMYYYY(document.getElementById('mod-followup').value),
                        clearFollowUpDate: !document.getElementById('mod-followup').value
                    }).then(function () {
                        Toast.ok('Status updated');
                        Modal.close('mod-status');
                        loadCounts();
                        loadLeads(null, { preserveTable: true });
                    }).catch(function (e) { Toast.err(e.message); });
                }

                /* ── Follow-up History Modal JS ── */
                function openHistoryModal(leadId, customerName) {
                    document.getElementById('history-modal-title').textContent = 'Follow-up History — ' + customerName;
                    const container = document.getElementById('history-timeline');
                    container.innerHTML = '<div class="spin-wrap"><div class="spin"></div>&nbsp; Loading History...</div>';
                    Modal.open('mod-history');
                    
                    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/history').then(function (r) {
                        var list = r.data || [];
                        if (list.length === 0) {
                            container.innerHTML = '<div style="padding: 20px 0; text-align: center;" class="muted">No follow-up history yet.</div>';
                            return;
                        }
                        
                        var html = '';
                        list.forEach(function (h) {
                            var fromStatus = h.fromStatus || 'CREATED';
                            var toStatus = h.toStatus || 'CREATED';
                            var statusLabel = fromStatus === toStatus ? toStatus : fromStatus + ' ➔ ' + toStatus;
                            var note = h.note || 'No notes provided.';
                            var changedBy = h.changedBy || 'System';
                            var changedAtStr = h.changedAt ? fmtDT(h.changedAt) : '—';
                            
                            html += '<div style="position: relative; margin-bottom: 20px;">' +
                                // Timeline Dot
                                '<div style="position: absolute; left: -26px; top: 4px; width: 10px; height: 10px; border-radius: 50%; background: #4f46e5; border: 2px solid #ffffff; box-shadow: 0 0 0 2px #e2e8f0;"></div>' +
                                // Content card
                                '<div style="background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 10px 12px; box-shadow: 0 1px 2px rgba(0,0,0,0.01);">' +
                                    '<div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px;">' +
                                        '<span class="badge" style="background: #e0e7ff; color: #4338ca; font-size: 10px; font-weight: 600; padding: 2px 6px; border-radius: 4px;">' + statusLabel + '</span>' +
                                        '<span class="muted" style="font-size: 10.5px;">' + changedAtStr + '</span>' +
                                    '</div>' +
                                    '<div class="lead-note" style="font-size: 11.5px; color: #334155; margin-top: 6px; font-style: normal; max-height: none; display: block; background: #ffffff; border: 1px solid #f1f5f9; padding: 6px 8px; border-radius: 4px; line-height: 1.35; white-space: pre-wrap;">' + esc(note) + '</div>' +
                                    '<div style="font-size: 10px; color: #94a3b8; text-align: right; margin-top: 4px;">Updated by: <strong>' + esc(changedBy) + '</strong></div>' +
                                '</div>' +
                            '</div>';
                        });
                        container.innerHTML = html;
                    }).catch(function (err) {
                        container.innerHTML = '<div style="padding: 20px 0; text-align: center; color: #ef4444;">Failed to load history: ' + err.message + '</div>';
                    });
                }

                /* ── Matching Contractors Popup ── */
                var activeLeadId = null;
                var currentLead = null;
                var currentContractors = [];
                var assignedContractorIds = [];
                var currentAssignments = [];
                var currentViewMode = 'grid';

                function fmtShortDate(dateStr) {
                    if (!dateStr) return '—';
                    var d = new Date(dateStr);
                    if (isNaN(d.getTime())) return dateStr;
                    var day = ('0' + d.getDate()).slice(-2);
                    var month = ('0' + (d.getMonth() + 1)).slice(-2);
                    var year = d.getFullYear();
                    return day + '/' + month + '/' + year;
                }

                function fmtDate(dateStr) {
                    if (!dateStr) return '';
                    var date = new Date(dateStr);
                    var months = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
                    return date.getDate() + ' ' + months[date.getMonth()] + ' ' + date.getFullYear();
                }

                function fmtDateShort(dateStr) {
                    if (!dateStr) return '';
                    const date = new Date(dateStr);
                    const d = date.getDate();
                    const m = date.getMonth() + 1;
                    const y = date.getFullYear().toString().substr(-2);
                    return (d < 10 ? '0' + d : d) + '/' + (m < 10 ? '0' + m : m) + '/' + y;
                }

                function runMatching(leadId) {
                    activeLeadId = leadId;
                    var curIdx = lastLoadedLeads.findIndex(function (l) { return String(l.id) === String(leadId); });
                    nextListMatchingLeadId = (curIdx >= 0 && curIdx + 1 < lastLoadedLeads.length) ? lastLoadedLeads[curIdx + 1].id : null;
                    var nextBtn = document.getElementById('btn-list-next-lead');
                    if (nextBtn) {
                        if (nextListMatchingLeadId) {
                            nextBtn.style.display = 'inline-flex';
                            nextBtn.textContent = 'Next Lead #' + nextListMatchingLeadId + ' \u2192';
                        } else {
                            nextBtn.style.display = 'none';
                        }
                    }
                    var body = document.getElementById('contractors-body');
                    body.innerHTML = '<div class="spin-wrap"><div class="spin"></div>&nbsp; Running Algorithms...</div>';
                    Modal.open('mod-contractors');

                    Promise.all([
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId),
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/contractors'),
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/assignments')
                    ]).then(function (responses) {
                        currentLead = responses[0].data;
                        currentContractors = responses[1].data || [];
                        var assignments = responses[2].data || [];
                        currentAssignments = assignments;
                        assignedContractorIds = assignments
                            .filter(function(a) { return a.assignmentStatus !== 'RECALLED'; })
                            .map(function(a) { return a.contractorId; });

                        if (currentContractors.length === 0) {
                            body.innerHTML = '<div style="padding:60px;text-align:center" class="muted">No matching contractors in ' + esc(currentLead.district || 'this area') + '</div>';
                            return;
                        }

                        // Render details into modal header beside title
                        const headerDetails = document.getElementById('modal-header-details');
                        if (headerDetails) {
                            headerDetails.innerHTML = 
                                // Lead Main Info
                                '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-left: 8px; border-left: 1px solid #e2e8f0; padding-left: 8px;">' +
                                    '<span style="font-size: 11.5px; color: #64748b; font-weight: 500;">Lead:</span>' +
                                    '<strong style="font-size: 12.5px; color: #0f172a;">' + esc(currentLead.customerName) + '</strong>' +
                                    '<span class="badge b-HOT" style="font-size: 9.5px; font-weight: 600; padding: 1.5px 5px; border-radius: 4px; line-height: 1;">' + esc(currentLead.district) + '</span>' +
                                '</div>' +
                                
                                // Compact Metadata Tags
                                '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; font-size: 10.5px; color: #475569; margin-left: 4px;">' +
                                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Mobile">📞 <strong>' + esc(currentLead.mobile || '—') + '</strong></span>' +
                                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Work">🏗️ <span>' + esc(currentLead.constructionWork || '—') + '</span></span>' +
                                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Area">📐 <span>' + esc(currentLead.workArea ? currentLead.workArea + ' Sq. ft' : '— Sq. ft') + '</span></span>' +
                                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Month">📅 <span>' + esc(currentLead.workDate || '—') + '</span></span>' +
                                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Budget">💰 <strong>' + esc(currentLead.budget || '—') + '</strong></span>' +
                                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="' + esc(currentLead.address || '—') + '">📍 <span>' + esc(currentLead.address || '—') + '</span></span>' +
                                '</div>' +
                                
                                // Count Badge
                                '<div class="badge b-WARM" id="contractor-count-badge" style="font-weight: 600; padding: 2px 6px; border-radius: 4px; font-size: 10px; line-height: 1; margin-left: 6px;">' + currentContractors.length + ' Found</div>';
                        }

                        var html = '<div style="display: flex; align-items: center; gap: 10px; margin-bottom: 12px; width: 100%;">' +
                            '<div style="flex: 1; position: relative;">' +
                                '<input type="text" id="contractor-search" placeholder="Search contractor name, firm, package, score..." oninput="filterContractors()" ' +
                                       'style="width: 100%; height: 34px; padding: 6px 12px 6px 32px; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 12.5px; outline: none; transition: border-color 0.2s; box-sizing: border-box;">' +
                                '<svg style="position: absolute; left: 10px; top: 9px; color: #94a3b8;" xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>' +
                            '</div>' +
                            '<div style="display: flex; align-items: center; background: #f1f5f9; padding: 2px; border-radius: 8px; border: 1px solid #e2e8f0; height: 34px; box-sizing: border-box; flex-shrink: 0;">' +
                                '<button class="view-mode-btn ' + (currentViewMode === 'grid' ? 'active' : '') + '" data-mode="grid" onclick="setViewMode(\'grid\')" title="Compact Grid View">' +
                                    '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="display:block; margin:0;"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>' +
                                    '<span style="font-size:11px; font-weight:600;">Grid</span>' +
                                '</button>' +
                                '<button class="view-mode-btn ' + (currentViewMode === 'list' ? 'active' : '') + '" data-mode="list" onclick="setViewMode(\'list\')" title="Dense List View">' +
                                    '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="display:block; margin:0;"><line x1="8" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="8" y1="18" x2="21" y2="18"/><line x1="3" y1="6" x2="3.01" y2="6"/><line x1="3" y1="12" x2="3.01" y2="12"/><line x1="3" y1="18" x2="3.01" y2="18"/></svg>' +
                                    '<span style="font-size:11px; font-weight:600;">List</span>' +
                                '</button>' +
                            '</div>' +
                        '</div>' +
                        '<div id="contractors-display-container"></div>';

                        body.innerHTML = html;
                        filterContractors();
                    }).catch(function (e) {
                        body.innerHTML = '<div class="muted text-center" style="padding:20px">Failed to load: ' + esc(e.message) + '</div>';
                    });
                }

                function setViewMode(mode) {
                    currentViewMode = mode;
                    document.querySelectorAll('.view-mode-btn').forEach(function (btn) {
                        if (btn.getAttribute('data-mode') === mode) {
                            btn.classList.add('active');
                        } else {
                            btn.classList.remove('active');
                        }
                    });
                    filterContractors();
                }

                function filterContractors() {
                    var query = (document.getElementById('contractor-search').value || '').toLowerCase().trim();
                    var filtered = currentContractors;
                    
                    if (query) {
                        filtered = currentContractors.filter(function (c) {
                            return (c.contractorName && c.contractorName.toLowerCase().includes(query)) ||
                                   (c.firmName && c.firmName.toLowerCase().includes(query)) ||
                                   (c.packageName && c.packageName.toLowerCase().includes(query)) ||
                                   (c.matchScore && c.matchScore.toString().includes(query)) ||
                                   (c.grade && c.grade.toString().includes(query));
                        });
                        document.getElementById('contractor-count-badge').textContent = filtered.length + ' / ' + currentContractors.length + ' Filtered';
                    } else {
                        document.getElementById('contractor-count-badge').textContent = currentContractors.length + ' Found';
                    }
                    
                    renderContractorResults(filtered);
                }

                function renderContractorResults(list) {
                    if (currentViewMode === 'grid') {
                        renderContractorGrid(list);
                    } else {
                        renderContractorList(list);
                    }
                }

                function renderContractorGrid(list) {
                    const container = document.getElementById('contractors-display-container');
                    if (!list || list.length === 0) {
                        container.innerHTML = '<div style="padding: 40px; text-align: center;" class="muted">No matching contractors found for current search.</div>';
                        return;
                    }
                    
                    var html = '<div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(215px, 1fr)); gap: 8px;">';
                    html += list.map(function (c, i) {
                        var stars = '';
                        for (var j = 1; j <= 5; j++) {
                            stars += '<span style="color:' + (j <= c.grade ? '#f59e0b' : '#d1d5db') + '; font-size: 11px;">★</span>';
                        }
                        
                        var assignment = currentAssignments.find(function(a) { return a.contractorId === c.id && a.assignmentStatus !== 'RECALLED'; });
                        var isSent = !!assignment || assignedContractorIds.includes(c.id);
                        var inactiveReason = resolveContractorInactiveReason(c, assignment);
                        var isUnavailable = (c.contractorAvailable === false) || !!inactiveReason;
                        var newTagHtml = renderNewContractorTagHtml(c, assignment);
                        var statusBadge = getMatchAssignmentStatusBadge(assignment, false);
                        
                        var origIndex = currentContractors.findIndex(function(item) { return item.id === c.id; });
                        var displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);
                        var cardStyle = inactiveReason ? ' style="background:#fef2f2; border-color:#fca5a5;"' : '';
                        var nameColor = inactiveReason ? '#dc2626' : '#1e293b';
                        var nameWeight = inactiveReason ? '700' : '600';
                        var titleTxt = formatContractorDisplayText(c.contractorName, inactiveReason);

                        return '<div class="contractor-grid-card"' + cardStyle + '>' +
                            '<div class="flex-between" style="align-items: flex-start; width: 100%;">' +
                              '<div style="width: 100%;">' +
                                '<div class="fw" style="font-size: 12.5px; display: flex; align-items: center; gap: 5px; flex-wrap: wrap;">' +
                                  '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (inactiveReason ? '#dc2626' : (c.packageColor || '#cbd5e1')) + '; flex-shrink:0;"></span>' +
                                  '<span class="contractor-title-text" style="word-break: break-word; color:' + nameColor + '; font-weight:' + nameWeight + ';" title="' + esc(titleTxt) + '">' + displayNum + '. ' + esc(c.contractorName || 'Unknown') + (inactiveReason ? ' [' + esc(inactiveReason) + ']' : '') + '</span>' +
                                  newTagHtml +
                                  statusBadge +
                                '</div>' +
                                '<div class="muted small" style="font-size: 11px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-top: 1px;" title="' + esc(c.firmName) + '">' + esc(c.firmName || '—') + '</div>' +
                                '<div class="muted small" style="font-size: 10px; color: #64748b; margin-top: 1px;">' + esc(c.packageName || 'Basic') + (c.subscriptionExpiry ? ' &middot; Exp ' + fmtDateShort(c.subscriptionExpiry) : '') + '</div>' +
                                '<div class="small mt-1" style="font-size: 11px; color: #4b5563; padding-top: 4px; border-top: 1px dashed #f1f5f9; margin-top: 4px;">' +
                                  'Score: <strong style="color:#4f46e5;">' + (c.matchScore || 0) + '%</strong>' +
                                  ' &middot; ' + stars +
                                  '<br>' +
                                  'Dist: <strong>' + (c.distanceKm != null ? c.distanceKm + ' km' : '—') + '</strong>' +
                            ' &middot; Sent: <strong>' + (c.totalLeadsSent || 0) + '</strong> (H' + (c.hotLeadsSent || 0) + ' W' + (c.warmLeadsSent || 0) + ' C' + (c.coldLeadsSent || 0) + ' I' + (c.totalInterestedLeads || 0) + ')' +
                                  ' &middot; Accepted: <strong>' + (c.totalLeadsAccepted || 0) + '</strong>' +
                                '</div>' +
                              '</div>' +
                            '</div>' +
                            '<div style="margin-top: 6px;">' +
                              renderMatchActionButtons({
                                  isSent: isSent,
                                  assignmentId: assignment ? assignment.id : null,
                                  isUnavailable: isUnavailable,
                                  inactiveReason: inactiveReason,
                                  onSendExpr: 'assignContractor(' + c.id + ')',
                                  onUnassignExpr: assignment && assignment.id ? ('unassignContractor(' + assignment.id + ')') : null,
                                  compact: false
                              }) +
                            '</div>' +
                        '</div>';
                    }).join('');
                    html += '</div>';
                    container.innerHTML = html;
                }

                function renderContractorList(list) {
                    const container = document.getElementById('contractors-display-container');
                    if (!list || list.length === 0) {
                        container.innerHTML = '<div style="padding: 40px; text-align: center;" class="muted">No matching contractors found for current search.</div>';
                        return;
                    }
                    
                    var html = '<div class="tbl-wrap dense-tbl" style="max-height: calc(85vh - 200px); overflow-y: auto; border: 1px solid #e2e8f0; border-radius: 8px;">' +
                        '<table style="width:100%; border-collapse:collapse; font-size:12px;">' +
                        '<thead>' +
                            '<tr style="background:#f8fafc; border-bottom:1px solid #e2e8f0; position:sticky; top:0; z-index:5; box-shadow: inset 0 -1px 0 #e2e8f0;">' +
                                '<th style="padding:6px 8px; text-align:left; width:35px;">#</th>' +
                                '<th style="padding:6px 8px; text-align:left;">Contractor & Firm</th>' +
                                '<th style="padding:6px 8px; text-align:left; width:100px;">Package</th>' +
                                '<th style="padding:6px 8px; text-align:center; width:90px;">Match Score</th>' +
                                '<th style="padding:6px 8px; text-align:center; width:90px;">Rating</th>' +
                                '<th style="padding:6px 8px; text-align:center; width:80px;">Distance</th>' +
                                '<th style="padding:6px 8px; text-align:center; width:65px;">Leads</th>' +
                                '<th style="padding:6px 8px; text-align:center; width:75px;">Status</th>' +
                                '<th style="padding:6px 8px; text-align:center; width:85px;">Action</th>' +
                            '</tr>' +
                        '</thead>' +
                        '<tbody>';
                        
                    for (var i = 0; i < list.length; i++) {
                        var c = list[i];
                        var stars = '';
                        for (var j = 1; j <= 5; j++) {
                            stars += '<span style="color:' + (j <= c.grade ? '#f59e0b' : '#d1d5db') + '; font-size:10.5px;">★</span>';
                        }
                        
                        var assignment = currentAssignments.find(function(a) { return a.contractorId === c.id && a.assignmentStatus !== 'RECALLED'; });
                        var isSent = !!assignment || assignedContractorIds.includes(c.id);
                        var inactiveReason = resolveContractorInactiveReason(c, assignment);
                        var isUnavailable = (c.contractorAvailable === false) || !!inactiveReason;
                        var newTagHtml = renderNewContractorTagHtml(c, assignment);
                        var statusCol = getMatchAssignmentStatusBadge(assignment, true);
                        
                        var origIndex = currentContractors.findIndex(function(item) { return item.id === c.id; });
                        var displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);
                        
                        var rowBg = inactiveReason ? '#fef2f2' : (isSent ? 'rgba(239, 246, 255, 0.25)' : '#ffffff');
                        var nameColor = inactiveReason ? '#dc2626' : '#1e293b';
                        var nameWeight = inactiveReason ? '700' : '600';
                        
                        html += '<tr style="background:' + rowBg + ';">' +
                            '<td style="padding:6px 8px; font-weight:600; color:#64748b;">' + displayNum + '</td>' +
                            '<td style="padding:6px 8px;">' +
                                '<div style="display:flex; align-items:center; gap:6px; flex-wrap:wrap; font-weight:' + nameWeight + '; color:' + nameColor + ';">' +
                                    '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (inactiveReason ? '#dc2626' : (c.packageColor || '#cbd5e1')) + '; flex-shrink:0;"></span>' +
                                    '<span>' + esc(c.contractorName || 'Unknown') + (inactiveReason ? ' [' + esc(inactiveReason) + ']' : '') + '</span>' +
                                    newTagHtml +
                                '</div>' +
                                (c.firmName ? '<div class="muted" style="font-size:10.5px; padding-left:13px; color:#64748b;">' + esc(c.firmName) + '</div>' : '') +
                            '</td>' +
                            '<td style="padding:6px 8px;">' +
                                '<div style="font-weight:500; color:#475569;">' + esc(c.packageName || 'Basic') + '</div>' +
                                (c.subscriptionExpiry ? '<div class="muted" style="font-size:9.5px; color:#94a3b8;">Exp: ' + fmtDateShort(c.subscriptionExpiry) + '</div>' : '') +
                            '</td>' +
                            '<td style="padding:6px 8px; text-align:center; font-weight:700; color:#4f46e5; font-size:12.5px;">' +
                                (c.matchScore || 0) + '%' +
                            '</td>' +
                            '<td style="padding:6px 8px; text-align:center; white-space:nowrap;">' +
                                stars +
                            '</td>' +
                            '<td style="padding:6px 8px; text-align:center; font-weight:500; color:#334155;">' +
                                (c.distanceKm != null ? c.distanceKm + ' km' : '—') +
                            '</td>' +
                            '<td style="padding:6px 8px; text-align:center; font-weight:500; color:#64748b; font-size:11px; white-space:nowrap;">' +
                            (c.totalLeadsSent || 0) + ' (H' + (c.hotLeadsSent || 0) + ' W' + (c.warmLeadsSent || 0) + ' C' + (c.coldLeadsSent || 0) + ' I' + (c.totalInterestedLeads || 0) + ')<br>Acc: ' + (c.totalLeadsAccepted || 0) +
                            '</td>' +
                            '<td style="padding:6px 8px; text-align:center;">' +
                                statusCol +
                            '</td>' +
                            '<td style="padding:6px 8px; text-align:center;">' +
                                renderMatchActionButtons({
                                    isSent: isSent,
                                    assignmentId: assignment ? assignment.id : null,
                                    isUnavailable: isUnavailable,
                                    inactiveReason: inactiveReason,
                                    onSendExpr: 'assignContractor(' + c.id + ')',
                                    onUnassignExpr: assignment && assignment.id ? ('unassignContractor(' + assignment.id + ')') : null,
                                    compact: true
                                }) +
                            '</td>' +
                        '</tr>';
                    }
                    
                    html += '</tbody></table></div>';
                    container.innerHTML = html;
                }

                function unassignContractor(assignmentId) {
                    if (!assignmentId) return;
                    if (!confirm('Are you sure you want to unassign this contractor?')) return;
                    API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/assignments/' + assignmentId + '/recall', {})
                        .then(function () {
                            Toast.ok('Contractor unassigned successfully!');
                            loadCounts();
                            loadLeads(function () {
                                focusLeadRow(activeLeadId);
                            }, { preserveTable: true });
                            runMatching(activeLeadId);
                        })
                        .catch(function (e) { Toast.err(e.message || 'Failed to unassign contractor'); });
                }

                function assignContractor(cid) {
                    var assignedId = activeLeadId;
                    var prevIds = lastLoadedLeads.map(function (l) { return String(l.id); });
                    API.post((window.CONTEXT_PATH || '') + '/api/admin/leads/' + activeLeadId + '/assign', { 
                        contractorIds: [cid],
                        note: 'Assigned via Leads List'
                    })
                        .then(function () { 
                            Toast.ok('Lead assigned successfully!'); 
                            API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + activeLeadId + '/assignments')
                                .then(function (r) {
                                    var assignments = r.data || [];
                                    currentAssignments = assignments;
                                    assignedContractorIds = assignments
                                        .filter(function(a) { return a.assignmentStatus !== 'RECALLED'; })
                                        .map(function(a) { return a.contractorId; });
                                    runMatching(activeLeadId);
                                    loadCounts();
                                    loadLeads(function () {
                                        var currentIds = lastLoadedLeads.map(function (l) { return String(l.id); });
                                        var nextId = (typeof resolveNextLeadTargetId === 'function')
                                            ? resolveNextLeadTargetId(prevIds, assignedId, currentIds)
                                            : null;
                                        if (nextId) {
                                            pendingFocusLeadId = nextId;
                                            focusLeadRow(nextId);
                                        }
                                    }, { preserveTable: true });
                                });
                        })
                        .catch(function (e) { Toast.err(e.message); });
                }

                /* ── Export to Excel Functionality ── */
                function openExportModal() {
                    if (!window.currentUser || window.currentUser.role !== 'SUPER_ADMIN') {
                        Toast.err('Permission denied: Super Admin access required.');
                        return;
                    }
                    // Manually copy states dropdown options from active dashboard selector f-state
                    var fState = document.getElementById('f-state');
                    var expState = document.getElementById('exp-state');
                    expState.innerHTML = '';
                    for (var i = 0; i < fState.options.length; i++) {
                        var opt = document.createElement('option');
                        opt.value = fState.options[i].value;
                        opt.textContent = fState.options[i].textContent;
                        if (fState.options[i].dataset.id) {
                            opt.dataset.id = fState.options[i].dataset.id;
                        }
                        expState.appendChild(opt);
                    }
                    expState.value = S.state || '';
                    expState.disabled = fState.disabled;
                    if (fState.style.background) expState.style.background = fState.style.background;

                    // Manually copy districts dropdown options from active dashboard selector f-district
                    var fDistrict = document.getElementById('f-district');
                    var expDistrict = document.getElementById('exp-district');
                    expDistrict.innerHTML = '';
                    for (var j = 0; j < fDistrict.options.length; j++) {
                        var opt = document.createElement('option');
                        opt.value = fDistrict.options[j].value;
                        opt.textContent = fDistrict.options[j].textContent;
                        expDistrict.appendChild(opt);
                    }
                    expDistrict.value = S.district || '';
                    expDistrict.disabled = fDistrict.disabled;
                    if (fDistrict.style.background) expDistrict.style.background = fDistrict.style.background;

                    var fAdminWrap = document.getElementById('admin-filter-wrap');
                    if (fAdminWrap && fAdminWrap.style.display !== 'none') {
                        var expAdminWrap = document.getElementById('exp-admin-wrap');
                        var fAdmin = document.getElementById('f-admin');
                        var expAdmin = document.getElementById('exp-admin');
                        if (expAdminWrap && fAdmin && expAdmin) {
                            expAdminWrap.style.display = 'flex';
                            expAdmin.innerHTML = '';
                            for (var k = 0; k < fAdmin.options.length; k++) {
                                var opt = document.createElement('option');
                                opt.value = fAdmin.options[k].value;
                                opt.textContent = fAdmin.options[k].textContent;
                                expAdmin.appendChild(opt);
                            }
                            expAdmin.value = S.empId || '';
                        }
                    }

                    // Pre-fill active dashboard filters into the modal fields
                    document.getElementById('exp-status').value = S.status || '';
                    document.getElementById('exp-from').value = S.from || '';
                    document.getElementById('exp-to').value = S.to || '';
                    Modal.open('mod-export');
                }

                // Add state select listener inside export modal to fetch district list
                document.addEventListener('DOMContentLoaded', function() {
                    var expState = document.getElementById('exp-state');
                    if (expState) {
                        expState.addEventListener('change', function () {
                            var stateVal = this.value;
                            var opt = this.options[this.selectedIndex];
                            var stateId = opt ? opt.dataset.id : '';
                            
                            var sel = document.getElementById('exp-district');
                            sel.innerHTML = '<option value="">All Districts</option>';
                            
                            var u = window.currentUser || {};
                            if (u.role === 'SUPER_ADMIN') {
                                if (!stateId) return;
                                API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(function (r) {
                                    r.data.forEach(function (d) {
                                        var o = document.createElement('option');
                                        o.value = d.districtName; o.textContent = d.districtName;
                                        sel.appendChild(o);
                                    });
                                });
                            } else {
                                var districts = u.districtList || [];
                                districts.forEach(function (d) {
                                    var o = document.createElement('option');
                                    o.value = d; o.textContent = d;
                                    sel.appendChild(o);
                                });
                            }
                        });
                    }
                });

                function submitExport() {
                    if (!window.currentUser || window.currentUser.role !== 'SUPER_ADMIN') {
                        Toast.err('Permission denied: Super Admin access required.');
                        return;
                    }
                    var btn = document.getElementById('btn-do-export');
                    var oldBtnHtml = btn.innerHTML;
                    btn.disabled = true;
                    btn.innerHTML = '<div class="spin" style="width:14px; height:14px; display:inline-block; border-color:#ffffff; border-top-color:transparent;"></div> Generating...';

                    // Construct query with pagination bypassed (get up to 100,000 matches)
                    var q = '?page=0&size=100000';
                    
                    var statusVal = document.getElementById('exp-status').value;
                    if (statusVal) q += '&status=' + encodeURIComponent(statusVal);
                    else if (S.assignStatus) q += '&assignStatus=' + encodeURIComponent(S.assignStatus);

                    var fromVal = document.getElementById('exp-from').value;
                    if (fromVal) q += '&fromDate=' + fromVal;

                    var toVal = document.getElementById('exp-to').value;
                    if (toVal) q += '&toDate=' + toVal;

                    var stateVal = document.getElementById('exp-state').value;
                    if (stateVal) q += '&stateName=' + encodeURIComponent(stateVal);

                    var districtVal = document.getElementById('exp-district').value;
                    if (districtVal) q += '&district=' + encodeURIComponent(districtVal);

                    // Remaining filters from active dashboard state
                    if (S.search) q += '&search=' + encodeURIComponent(S.search);
                    var expAdminWrap = document.getElementById('exp-admin-wrap');
                    var expAdmin = document.getElementById('exp-admin');
                    if (expAdminWrap && expAdminWrap.style.display !== 'none' && expAdmin && expAdmin.value) {
                        q += '&assignedTo=' + encodeURIComponent(expAdmin.value);
                    } else if (S.empId) {
                        q += '&assignedTo=' + encodeURIComponent(S.empId);
                    }
                    if (S.work) q += '&work=' + encodeURIComponent(S.work);

                    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads' + q)
                        .then(function (res) {
                            var leads = res.data.content || [];
                            if (leads.length === 0) {
                                Toast.err('No leads found for selected filters');
                                btn.disabled = false;
                                btn.innerHTML = oldBtnHtml;
                                return;
                            }

                            var density = document.querySelector('input[name="exp-density"]:checked').value;
                            var headers = [];
                            var dataRows = [];

                            if (density === 'imp') {
                                headers = [
                                    'Lead ID',
                                    'Created Date',
                                    'Customer Name',
                                    'Primary Mobile',
                                    'Alternative Mobile',
                                    'State',
                                    'District',
                                    'Construction Work',
                                    'Budget',
                                    'Lead Status'
                                ];
                                dataRows = leads.map(function (l) {
                                    return [
                                        l.id,
                                        fmtShortDate(l.createdAt),
                                        l.customerName || '—',
                                        l.mobile || '—',
                                        l.alternativeMobile || '—',
                                        l.state || '—',
                                        l.district || '—',
                                        l.constructionWork || '—',
                                        l.budget || '—',
                                        l.status || '—'
                                    ];
                                });
                            } else {
                                headers = [
                                    'Lead ID',
                                    'Created Date',
                                    'Customer Name',
                                    'Primary Mobile',
                                    'Alternative Mobile',
                                    'Lead Source',
                                    'State',
                                    'District',
                                    'Pincode',
                                    'Full Address',
                                    'Construction Work',
                                    'Work Area (Sq. ft)',
                                    'Work Date',
                                    'Budget',
                                    'Assigned Agent',
                                    'Total Contractors Sent',
                                    'Last Contractor Sent',
                                    'Last Sent At',
                                    'Lead Status',
                                    'Reminder Date',
                                    'Note / Remarks'
                                ];
                                dataRows = leads.map(function (l) {
                                    return [
                                        l.id,
                                        fmtShortDate(l.createdAt),
                                        l.customerName || '—',
                                        l.mobile || '—',
                                        l.alternativeMobile || '—',
                                        l.source || '—',
                                        l.state || '—',
                                        l.district || '—',
                                        l.pincode || '—',
                                        l.address || '—',
                                        l.constructionWork || '—',
                                        l.workArea || '—',
                                        l.workDate || '—',
                                        l.budget || '—',
                                        l.assignedEmployeeName || '—',
                                        l.totalContractorsSent || 0,
                                        l.lastContractorName || '—',
                                        l.lastSentAt ? fmtShortDate(l.lastSentAt) : '—',
                                        l.status || '—',
                                        l.followUpDate || '—',
                                        l.note || '—'
                                    ];
                                });
                            }

                            var filename = 'Leads_Export_' + new Date().toISOString().slice(0, 10) + '.xlsx';

                            loadSheetJS(function (sheetJSLoaded) {
                                if (sheetJSLoaded) {
                                    try {
                                        var wb = XLSX.utils.book_new();
                                        var wsData = [headers].concat(dataRows);
                                        var ws = XLSX.utils.aoa_to_sheet(wsData);
                                        
                                        var wscols = headers.map(function (h, idx) {
                                            var maxLen = h.length;
                                            wsData.forEach(function (row) {
                                                var val = String(row[idx] || '');
                                                if (val.length > maxLen) maxLen = val.length;
                                            });
                                            return { wch: Math.min(Math.max(maxLen + 2, 10), 50) };
                                        });
                                        ws['!cols'] = wscols;

                                        XLSX.utils.book_append_sheet(wb, ws, 'Leads');
                                        XLSX.writeFile(wb, filename);
                                        
                                        Toast.ok('Excel download started!');
                                        Modal.close('mod-export');
                                    } catch (err) {
                                        console.error('SheetJS generation failed, falling back to CSV', err);
                                        downloadCSVFallback(headers, dataRows);
                                    }
                                } else {
                                    downloadCSVFallback(headers, dataRows);
                                }
                                
                                btn.disabled = false;
                                btn.innerHTML = oldBtnHtml;
                            });
                        })
                        .catch(function (e) {
                            Toast.err('Export failed: ' + e.message);
                            btn.disabled = false;
                            btn.innerHTML = oldBtnHtml;
                        });
                }

                function loadSheetJS(callback) {
                    if (typeof XLSX !== 'undefined') {
                        callback(true);
                        return;
                    }
                    var script = document.createElement('script');
                    script.src = 'https://cdn.jsdelivr.net/npm/xlsx@0.18.5/dist/xlsx.full.min.js';
                    script.type = 'text/javascript';
                    script.onload = function () {
                        callback(true);
                    };
                    script.onerror = function () {
                        console.warn('Failed to load SheetJS from CDN, falling back to CSV.');
                        callback(false);
                    };
                    document.head.appendChild(script);
                }

                function downloadCSVFallback(headers, dataRows) {
                    var csvContent = "\uFEFF";
                    
                    function escCSV(val) {
                        if (val === null || val === undefined) return '""';
                        var str = String(val).replace(/"/g, '""');
                        if (str.search(/("|,|\n)/g) >= 0) return '"' + str + '"';
                        return str;
                    }
                    
                    csvContent += headers.map(escCSV).join(",") + "\n";
                    
                    dataRows.forEach(function (row) {
                        csvContent += row.map(escCSV).join(",") + "\n";
                    });
                    
                    var blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
                    var filename = 'Leads_Export_' + new Date().toISOString().slice(0, 10) + '.csv';
                    
                    if (navigator.msSaveBlob) {
                        navigator.msSaveBlob(blob, filename);
                    } else {
                        var link = document.createElement("a");
                        if (link.download !== undefined) {
                            var url = URL.createObjectURL(blob);
                            link.setAttribute("href", url);
                            link.setAttribute("download", filename);
                            link.style.visibility = 'hidden';
                            document.body.appendChild(link);
                            link.click();
                            document.body.removeChild(link);
                        }
                    }
                    Toast.ok('CSV download started (offline fallback)!');
                    Modal.close('mod-export');
                }

                function toggleAll(source) {
                    var checkboxes = document.querySelectorAll('.chk-lead');
                    for (var i = 0; i < checkboxes.length; i++) {
                        checkboxes[i].checked = source.checked;
                    }
                    updateDeleteBtn();
                }

                function updateDeleteBtn() {
                    var btn = document.getElementById('btn-delete-selected');
                    if (!btn) return;
                    var checked = document.querySelectorAll('.chk-lead:checked').length;
                    if (checked > 0) {
                        btn.style.display = 'inline-flex';
                        btn.innerHTML = '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg> Delete Selected (' + checked + ')';
                    } else {
                        btn.style.display = 'none';
                        document.getElementById('chk-all').checked = false;
                    }
                }

                function deleteSelected() {
                    var checkboxes = document.querySelectorAll('.chk-lead:checked');
                    var ids = [];
                    for (var i = 0; i < checkboxes.length; i++) {
                        ids.push(checkboxes[i].value);
                    }
                    if (ids.length === 0) return;
                    if (confirm('Are you sure you want to delete ' + ids.length + ' selected lead(s)? This action cannot be undone.')) {
                        API.del((window.CONTEXT_PATH || '') + '/api/admin/leads/bulk?ids=' + ids.join(',')).then(function (r) {
                            Toast.ok(r.message || 'Leads deleted');
                            document.getElementById('chk-all').checked = false;
                            updateDeleteBtn();
                            loadLeads();
                        }).catch(function (e) {
                            Toast.err('Failed to delete leads: ' + e.message);
                        });
                    }
                }

                function deleteLead(id, ev) {
                    if (ev) ev.stopPropagation();
                    if (confirm('Are you sure you want to delete this lead?')) {
                        API.del((window.CONTEXT_PATH || '') + '/api/admin/leads/' + id).then(function (r) {
                            Toast.ok(r.message || 'Lead deleted');
                            loadLeads();
                        }).catch(function (e) {
                            Toast.err('Failed to delete lead: ' + e.message);
                        });
                    }
                }
            </script>
    </body>

    </html>