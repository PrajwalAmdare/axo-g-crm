<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Contractor Registrations — AXO-G CRM</title>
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
                    grid-template-columns: repeat(4, 1fr);
                    gap: 12px;
                    margin-bottom: 12px;
                }
                
                .stat-card {
                    padding: 10px 16px !important;
                    border-radius: 12px !important;
                    gap: 12px !important;
                }
                
                .stat-val {
                    font-size: 1.4rem !important;
                    margin: 4px 0 !important;
                }
                
                .stat-lbl {
                    font-size: 11px !important;
                }
                
                .stat-icon {
                    width: 36px !important;
                    height: 36px !important;
                    border-radius: 8px !important;
                    font-size: 16px !important;
                }
            
                @media (max-width: 768px) {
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
                }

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
                    padding: 10px 12px !important;
                }
                .tbl-wrap th,
                .tbl-wrap td {
                    white-space: normal !important;
                    word-break: break-word;
                    vertical-align: middle;
                    padding: 8px 12px !important;
                    font-size: 12.5px;
                    line-height: 1.35;
                }
                
                /* Column Widths Allocations for Contractor Registrations List (Exactly 7 Columns) */
                .tbl-wrap th:nth-child(1), .tbl-wrap td:nth-child(1) { width: 95px; } /* # ID / Reg Date */
                .tbl-wrap th:nth-child(2), .tbl-wrap td:nth-child(2) { width: 24%; }  /* Contractor Details */
                .tbl-wrap th:nth-child(3), .tbl-wrap td:nth-child(3) { width: 16%; }  /* Location Details */
                .tbl-wrap th:nth-child(4), .tbl-wrap td:nth-child(4) { width: 22%; }  /* Experience & Categories */
                .tbl-wrap th:nth-child(5), .tbl-wrap td:nth-child(5) { width: 15%; text-align: center; } /* Status */
                .tbl-wrap th:nth-child(6), .tbl-wrap td:nth-child(6) { width: 15%; text-align: center; } /* Reviewed By */
                .tbl-wrap th:nth-child(7), .tbl-wrap td:nth-child(7) { width: 80px; text-align: center; }  /* Actions */

                .tbl-wrap td:nth-child(5),
                .tbl-wrap td:nth-child(6),
                .tbl-wrap td:nth-child(7) {
                    text-align: center;
                }

                .quick-act {
                    display: flex;
                    gap: 4px;
                    margin-top: 4px;
                    justify-content: center;
                }
                .btn-xs {
                    padding: 3px 6px !important;
                    font-size: 10px !important;
                    border-radius: 3px !important;
                }
                .btn-icon {
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    width: 28px;
                    height: 28px;
                    border-radius: 6px;
                    border: 1px solid #cbd5e1;
                    background: #ffffff;
                    cursor: pointer;
                    transition: all 0.2s;
                    text-decoration: none;
                }
                .btn-icon:hover {
                    background: #f8fafc;
                    border-color: #94a3b8;
                    transform: scale(1.05);
                }

                .reg-badge-PENDING {
                    background: #fef9c3;
                    color: #854d0e;
                }

                .reg-badge-APPROVED {
                    background: #dcfce7;
                    color: #166534;
                }

                .reg-badge-REJECTED {
                    background: #fee2e2;
                    color: #991b1b;
                }

                .reg-badge-INCOMPLETE {
                    background: #f1f5f9;
                    color: #475569;
                }

                .detail-panel {
                    position: fixed;
                    top: 0;
                    right: 0;
                    width: 480px;
                    height: 100vh;
                    background: #fff;
                    box-shadow: -4px 0 24px rgba(0, 0, 0, .12);
                    z-index: 200;
                    display: flex;
                    flex-direction: column;
                    transform: translateX(100%);
                    transition: transform .25s ease;
                }

                .detail-panel.open {
                    transform: none;
                }

                .panel-overlay {
                    position: fixed;
                    inset: 0;
                    background: rgba(0, 0, 0, .3);
                    z-index: 199;
                    display: none;
                }

                .panel-overlay.open {
                    display: block;
                }

                .panel-head {
                    padding: 18px 20px;
                    border-bottom: 1px solid var(--border);
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    flex-shrink: 0;
                }

                .panel-body {
                    flex: 1;
                    overflow-y: auto;
                    padding: 20px;
                }

                .panel-foot {
                    padding: 16px 20px;
                    border-top: 1px solid var(--border);
                    display: flex;
                    gap: 10px;
                    flex-shrink: 0;
                }

                .info-section-title {
                    font-size: 11px;
                    font-weight: 700;
                    text-transform: uppercase;
                    letter-spacing: .07em;
                    color: var(--text-3);
                    margin: 16px 0 10px;
                    padding-top: 8px;
                    border-top: 1px solid var(--border);
                }

                .info-section-title:first-child {
                    border-top: none;
                    margin-top: 0;
                }

                .doc-grid {
                    display: grid;
                    grid-template-columns: 1fr 1fr;
                    gap: 12px;
                    margin-top: 10px;
                }

                .doc-item {
                    border: 1px solid var(--border);
                    border-radius: 8px;
                    overflow: hidden;
                    cursor: pointer;
                    transition: border .15s;
                }

                .doc-item:hover {
                    border-color: var(--primary);
                }

                .doc-img {
                    width: 100%;
                    height: 100px;
                    object-fit: cover;
                    background: #f1f5f9;
                }

                .doc-lbl {
                    font-size: 10px;
                    font-weight: 600;
                    padding: 4px 8px;
                    background: #f8fafc;
                    text-align: center;
                    white-space: nowrap;
                    overflow: hidden;
                    text-overflow: ellipsis;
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
                                <span>Contractor Registrations</span>
                            </div>

                            <!-- Stats -->
                            <div class="stats-row" style="grid-template-columns:repeat(4,1fr);margin-bottom:12px">
                                <div class="stat-card clickable" data-status="">
                                    <div class="stat-icon ic-blue">&#128203;</div>
                                    <div>
                                        <div class="stat-lbl">Total</div>
                                        <div class="stat-val" id="rs-total">—</div>
                                    </div>
                                </div>
                                <div class="stat-card clickable" data-status="PENDING">
                                    <div class="stat-icon ic-yellow">&#9203;</div>
                                    <div>
                                        <div class="stat-lbl">Pending Review</div>
                                        <div class="stat-val" id="rs-pending">—</div>
                                    </div>
                                </div>
                                <div class="stat-card clickable" data-status="APPROVED">
                                    <div class="stat-icon ic-green">&#10003;</div>
                                    <div>
                                        <div class="stat-lbl">Approved</div>
                                        <div class="stat-val" id="rs-approved">—</div>
                                    </div>
                                </div>
                                <div class="stat-card clickable" data-status="REJECTED">
                                    <div class="stat-icon ic-red">&#10007;</div>
                                    <div>
                                        <div class="stat-lbl">Rejected</div>
                                        <div class="stat-val" id="rs-rejected">—</div>
                                    </div>
                                </div>
                            </div>

                            <!-- Premium Compact Filter Panel -->
                            <div class="filter-panel" style="margin-top: 12px;">
                                <!-- Search Input -->
                                <div class="filter-item" style="flex: 2; min-width: 200px;">
                                    <input type="text" id="reg-search" placeholder="Search name, mobile..." style="width: 100%;">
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
                                
                                <!-- Sort By Selector -->
                                <div class="filter-item">
                                    <select id="f-sort" style="width: 200px; cursor: pointer;">
                                        <option value="createdAt,desc">Newest First</option>
                                        <option value="createdAt,asc">Oldest First</option>
                                        <option value="experienceYears,desc">Experience (High to Low)</option>
                                        <option value="experienceYears,asc">Experience (Low to High)</option>
                                        <option value="contractorName,asc">Name (A-Z)</option>
                                    </select>
                                </div>
                                    
                                <!-- Action Buttons -->
                                <div class="filter-item" style="margin-left: auto; gap: 6px;">
                                    <button class="btn btn-outline" onclick="resetFilters()">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8"/><path d="M21 3v5h-5"/><path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16"/><path d="M3 21v-5h5"/></svg>
                                        Reset
                                    </button>
                                </div>
                            </div>

                            <!-- Status Tabs -->
                            <div class="tabs" id="tabs" style="margin-top:12px">
                                <button class="tab" data-status="">All <span class="cnt" id="tab-cnt-total">0</span></button>
                                <button class="tab on" data-status="PENDING">&#9203; Pending <span class="cnt" id="tab-cnt-pending">0</span></button>
                                <button class="tab" data-status="APPROVED">&#10003; Approved <span class="cnt" id="tab-cnt-approved">0</span></button>
                                <button class="tab" data-status="REJECTED">&#10007; Rejected <span class="cnt" id="tab-cnt-rejected">0</span></button>
                            </div>

                            <!-- Table -->
                            <div class="tbl-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th># ID / Reg Date</th>
                                            <th>Contractor Details</th>
                                            <th>Location Details</th>
                                            <th>Experience & Categories</th>
                                            <th>Status</th>
                                            <th>Reviewed By</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="reg-tbody">
                                        <tr>
                                            <td colspan="7" class="spin-wrap">
                                                <div class="spin"></div>&nbsp; Loading...
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                                <div class="pagination" id="pg-bar" style="display:none">
                                    <div class="pg-info" id="pg-info"></div>
                                    <button class="pg-btn" id="pg-prev">&#8592;</button>
                                    <div id="pg-nums" style="display:flex;gap:4px"></div>
                                    <button class="pg-btn" id="pg-next">&#8594;</button>
                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <!-- Detail Panel Overlay -->
        <div class="panel-overlay" id="panel-overlay" onclick="if(!window.isTrueBackdropClick || isTrueBackdropClick(event, this)) closePanel()"></div>

        <!-- Image Preview Popup -->
        <div id="image-preview-popup" style="display:none; position:fixed; top:50%; left:50%; transform:translate(-50%, -50%); z-index:1000; background:#fff; padding:10px; border-radius:8px; box-shadow:0 10px 25px rgba(0,0,0,0.3); max-width:80%; max-height:80%; pointer-events:none;">
            <img id="preview-img" src="" style="max-width:100%; max-height:100%; object-fit:contain;">
        </div>

        <!-- Detail Slide Panel -->
        <div class="detail-panel" id="detail-panel">
            <div class="panel-head">
                <div style="flex: 1;">
                    <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                        <div>
                            <div style="font-size:16px;font-weight:700" id="panel-name">—</div>
                            <div style="margin-top:5px" id="panel-badges"></div>
                        </div>
                        <button class="modal-x" onclick="closePanel()" style="margin-left: 10px;">&#10005;</button>
                    </div>
                    <div id="panel-actions" style="display: none; gap: 8px; margin-top: 15px;">
                        <button class="btn btn-success btn-sm" id="btn-approve" onclick="openApproveModal()">
                            &#10003; Approve
                        </button>
                        <button class="btn btn-danger btn-sm" id="btn-reject" onclick="openRejectModal()">
                            &#10007; Reject
                        </button>
                        <a href="#" class="btn btn-outline btn-sm" id="panel-edit-link" style="text-decoration: none; display: inline-flex; align-items: center; gap: 5px;">
                            &#9998; Edit Details
                        </a>
                    </div>
                </div>
            </div>

            <div class="panel-body" id="panel-body">
                <div class="spin-wrap">
                    <div class="spin"></div>
                </div>
            </div>

        </div>

        <!-- Approve Modal -->
        <div class="modal-bg" id="mod-approve">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">&#10003; Approve Registration</div>
                    <div class="modal-x" onclick="Modal.close('mod-approve')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <p class="muted mb-3">
                        Approving will activate this contractor's account. Select an initial subscription package below (optional).
                    </p>
                    
                    <div class="form-row mb-3">
                        <label class="form-label">Subscription Package</label>
                        <select id="ap-package" class="form-input" onchange="onPackageChange()">
                            <option value="">No subscription (Contractor will pay later)</option>
                        </select>
                        <div class="muted xsmall mt-1" id="ap-pkg-info"></div>
                    </div>

                    <div id="ap-dates-row" style="display: none; grid-template-columns: 1fr 1fr; gap: 15px;">
                        <div class="form-row">
                            <label class="form-label">Start Date</label>
                            <input type="date" id="ap-start" class="form-input">
                        </div>
                        <div class="form-row">
                            <label class="form-label">Expiry Date</label>
                            <input type="date" id="ap-expiry" class="form-input">
                        </div>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-approve')">Cancel</button>
                    <button class="btn btn-success" onclick="submitApprove()">
                        &#10003; Confirm Approve
                    </button>
                </div>
            </div>
        </div>

        <!-- Reject Modal -->
        <div class="modal-bg" id="mod-reject">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">&#10007; Reject Registration</div>
                    <div class="modal-x" onclick="Modal.close('mod-reject')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <p class="muted small mb-2">
                        The contractor will be notified of the rejection reason.
                    </p>
                    <div class="form-row mb-2">
                        <label class="form-label req">Rejection Reason</label>
                        <select id="rj-preset" class="form-input" onchange="onPresetReason()">
                            <option value="">Select a reason...</option>
                            <option value="Incomplete profile information">Incomplete profile information</option>
                            <option value="Invalid GST number provided">Invalid GST number provided</option>
                            <option value="Service area does not match current coverage">Service area not in coverage
                            </option>
                            <option value="Duplicate registration detected">Duplicate registration</option>
                            <option value="Unable to verify contractor details">Unable to verify details</option>
                            <option value="custom">Other (type below)</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label class="form-label req">Full Reason</label>
                        <textarea id="rj-reason" class="form-input" rows="3"
                            placeholder="Enter rejection reason..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-reject')">Cancel</button>
                    <button class="btn btn-danger" onclick="submitReject()">
                        &#10007; Confirm Reject
                    </button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var S = { page: 0, size: 20, status: 'PENDING', search: '', state: '', district: '', sortBy: 'createdAt', sortDir: 'desc' };
                var currentReg = null;
                var currentList = [];

                function fmtShortDate(dateStr) {
                    if (!dateStr) return '—';
                    var d = new Date(dateStr);
                    if (isNaN(d.getTime())) return dateStr;
                    var day = ('0' + d.getDate()).slice(-2);
                    var month = ('0' + (d.getMonth() + 1)).slice(-2);
                    var year = d.getFullYear();
                    return day + '/' + month + '/' + year;
                }

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('topbar-title').textContent = 'Contractor Registrations';

                    // User
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        window.currentUser = u;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                        loadStates();
                    });

                    loadStats();
                    loadList();
                    bindTabs();
                    bindFilters();
                    bindPagination();
                    bindCards();
                });

                /* ── Stats ── */
                function loadStats() {
                    API.get('/api/admin/registrations/stats').then(function (r) {
                        var d = r.data;
                        setText('rs-total', d.total || 0);
                        setText('rs-pending', d.pending || 0);
                        setText('rs-approved', d.approved || 0);
                        setText('rs-rejected', d.rejected || 0);
                        setText('tab-cnt-total', d.total || 0);
                        setText('tab-cnt-pending', d.pending || 0);
                        setText('tab-cnt-approved', d.approved || 0);
                        setText('tab-cnt-rejected', d.rejected || 0);
                    });
                }
                function setText(id, v) { var e = document.getElementById(id); if (e) e.textContent = v; }

                /* ── Load List ── */
                function loadList() {
                    var tbody = document.getElementById('reg-tbody');
                    tbody.innerHTML = '<tr><td colspan="7" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';
                    var q = '?page=' + S.page + '&size=' + S.size;
                    if (S.status) q += '&status=' + encodeURIComponent(S.status);
                    if (S.search) q += '&search=' + encodeURIComponent(S.search);
                    if (S.district) q += '&district=' + encodeURIComponent(S.district);
                    if (S.state) q += '&stateName=' + encodeURIComponent(S.state);
                    if (S.sortBy) q += '&sortBy=' + encodeURIComponent(S.sortBy);
                    if (S.sortDir) q += '&sortDir=' + encodeURIComponent(S.sortDir);
                    
                    API.get('/api/admin/registrations' + q).then(function (r) {
                        currentList = r.data.content;
                        renderTable(r.data.content);
                        renderPagination(r.data);
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="7" class="empty">' + esc(e.message) + '</td></tr>';
                    });
                }

                function renderTable(list) {
                    var tbody = document.getElementById('reg-tbody');
                    if (!list || list.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="7"><div class="empty">'
                            + '<div class="empty-icon">&#128119;</div>No registrations found</div></td></tr>';
                        return;
                    }
                    tbody.innerHTML = list.map(function (r) {
                        var rs = (r.registrationStatus && r.registrationStatus.name) ? r.registrationStatus.name : String(r.registrationStatus);
                        console.log("Row #" + r.id + " Status: " + rs);
                        
                        var badge = '<span class="badge reg-badge-' + rs + '">' + rs + '</span>';
                        
                        if (rs && rs.toUpperCase() === 'PENDING') {
                            badge += '<div class="quick-act">'
                                + '<button class="btn btn-success btn-xs" onclick="quickAction(' + r.id + ',\'approve\',event)">&#10003; Approve</button>'
                                + '<button class="btn btn-danger btn-xs" onclick="quickAction(' + r.id + ',\'reject\',event)">&#10007; Reject</button>'
                                + '</div>';
                        }

                        return '<tr class="tr-click" onclick="openPanel(' + r.id + ',event)">'
                            + '<td class="muted small">'
                            + '  <div>#' + r.id + '</div>'
                            + '  <div style="font-size: 10px; margin-top: 4px;">' + (r.createdAt ? fmtShortDate(r.createdAt) : '—') + '</div>'
                            + '</td>'
                            + '<td>'
                            + '  <div class="fw">' + esc(r.contractorName) + '</div>'
                            + '  <div class="muted small">' + esc(r.firmName || '') + '</div>'
                            + '  <div class="muted small" style="margin-top:2px; display:flex; align-items:center; gap:4px">'
                            + '    <svg xmlns="http://www.w3.org/2000/svg" width="11" height="11" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="color:#64748b"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/></svg>'
                            + '    <span>' + esc(r.mobile) + '</span>'
                            + '  </div>'
                            + '</td>'
                            + '<td>'
                            + '  <div>' + esc(r.district || '—') + '</div>'
                            + '  <div class="muted small">' + (r.state ? esc(r.state) + ' ' : '') + esc(r.pincode || '') + '</div>'
                            + '</td>'
                            + '<td>'
                            + '  <div style="font-weight: 500;">' + (r.experienceYears ? r.experienceYears + ' yrs experience' : '—') + '</div>'
                            + '  <div class="muted small" style="margin-top:2px; color:var(--primary); font-weight:500">' + esc(r.workCategories || '—') + '</div>'
                            + '</td>'
                            + '<td>' + badge + '</td>'
                            + '<td>'
                            + '  <div>' + esc(r.reviewedBy || '—') + '</div>'
                            + '  <div class="muted small" style="font-size: 10px; margin-top: 4px;">' + (r.reviewedAt ? fmtShortDate(r.reviewedAt) : '—') + '</div>'
                            + '</td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act" style="justify-content:center;">'
                            + '    <button class="btn-icon" title="Review / View Registration" onclick="openPanel(' + r.id + ',event)" style="color:var(--primary);">'
                            + '      <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>'
                            + '    </button>'
                            + '  </div>'
                            + '</td>'
                            + '</tr>';
                    }).join('');
                }

                function quickAction(id, act, e) {
                    if (e) e.stopPropagation();
                    currentReg = currentList.find(function(x) { return x.id === id; });
                    if (!currentReg) return;
                    if (act === 'approve') openApproveModal();
                    else openRejectModal();
                }

                /* ── Pagination ── */
                function renderPagination(p) {
                    var bar = document.getElementById('pg-bar');
                    if (p.totalElements === 0) { bar.style.display = 'none'; return; }
                    bar.style.display = 'flex';
                    var from = p.number * p.size + 1, to = Math.min(from + p.size - 1, p.totalElements);
                    document.getElementById('pg-info').textContent = 'Showing ' + from + '–' + to + ' of ' + p.totalElements;
                    document.getElementById('pg-prev').disabled = p.first;
                    document.getElementById('pg-next').disabled = p.last;
                    var nums = document.getElementById('pg-nums'); nums.innerHTML = '';
                    var s = Math.max(0, p.number - 2), e = Math.min(p.totalPages - 1, s + 4);
                    for (var i = s; i <= e; i++) {
                        (function (pg) {
                            var b = document.createElement('button');
                            b.className = 'pg-btn' + (pg === p.number ? ' on' : '');
                            b.textContent = pg + 1;
                            b.addEventListener('click', function () { S.page = pg; loadList(); });
                            nums.appendChild(b);
                        })(i);
                    }
                }
                function bindPagination() {
                    document.getElementById('pg-prev').addEventListener('click', function () { if (S.page > 0) { S.page--; loadList(); } });
                    document.getElementById('pg-next').addEventListener('click', function () { S.page++; loadList(); });
                }

                /* ── Filters ── */
                function loadStates() {
                    var u = window.currentUser;
                    var sel = document.getElementById('f-state');
                    if (u.role === 'SUPER_ADMIN') {
                        API.get('/api/location/states').then(function (r) {
                            r.data.forEach(function (s) {
                                var o = document.createElement('option');
                                o.value = s.stateName; o.textContent = s.stateName;
                                o.dataset.id = s.stateId;
                                sel.appendChild(o);
                            });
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
                            loadDistricts();
                        }
                    }
                }

                function loadDistricts(stateId) {
                    var u = window.currentUser;
                    var sel = document.getElementById('f-district');
                    sel.innerHTML = '<option value="">All Districts</option>';

                    if (u.role === 'SUPER_ADMIN') {
                        if (!stateId) return;
                        API.get('/api/location/districts/' + stateId).then(function (r) {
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
                        if (districts.length === 1) {
                            sel.value = districts[0]; S.district = districts[0];
                            sel.disabled = true; sel.style.background = '#f1f5f9';
                        }
                    }
                }

                function bindFilters() {
                    document.getElementById('reg-search').addEventListener('input', debounce(function (e) {
                        S.search = e.target.value.trim(); S.page = 0; loadList();
                    }, 400));
                    document.getElementById('f-state').addEventListener('change', function () {
                        S.state = this.value; S.district = ''; S.page = 0;
                        var opt = this.options[this.selectedIndex];
                        loadDistricts(opt.dataset.id);
                        loadList();
                    });
                    document.getElementById('f-district').addEventListener('change', function () {
                        S.district = this.value; S.page = 0; loadList();
                    });
                    document.getElementById('f-sort').addEventListener('change', function () {
                        var parts = this.value.split(',');
                        S.sortBy = parts[0];
                        S.sortDir = parts[1];
                        S.page = 0;
                        loadList();
                    });
                }

                function resetFilters() {
                    S = { page: 0, size: 20, status: 'PENDING', search: '', state: '', district: '', sortBy: 'createdAt', sortDir: 'desc' };
                    document.getElementById('reg-search').value = '';
                    document.getElementById('f-state').value = '';
                    document.getElementById('f-district').innerHTML = '<option value="">All Districts</option>';
                    document.getElementById('f-sort').value = 'createdAt,desc';
                    document.querySelectorAll('.tab').forEach(function (x) { x.classList.remove('on'); });
                    document.querySelector('.tab[data-status="PENDING"]').classList.add('on');
                    loadList();
                }

                /* ── Tabs & Stats Cards Centralized Switching ── */
                function switchTab(status) {
                    S.status = status; S.page = 0;
                    document.querySelectorAll('.tab').forEach(function (x) {
                        if ((x.dataset.status || '') === status) x.classList.add('on');
                        else x.classList.remove('on');
                    });
                    loadList();
                }

                function bindTabs() {
                    document.querySelectorAll('.tab').forEach(function (t) {
                        t.addEventListener('click', function () {
                            switchTab(t.dataset.status || '');
                        });
                    });
                }

                function bindCards() {
                    document.querySelectorAll('.stat-card.clickable').forEach(function (c) {
                        c.addEventListener('click', function () {
                            switchTab(c.dataset.status || '');
                        });
                    });
                }

                /* ── Slide Panel ── */
                function openPanel(id, event) {
                    if (event) event.stopPropagation();
                    document.getElementById('panel-overlay').classList.add('open');
                    document.getElementById('detail-panel').classList.add('open');
                    document.getElementById('panel-body').innerHTML = '<div class="spin-wrap"><div class="spin"></div></div>';
                    document.getElementById('panel-name').textContent = 'Loading...';
                    document.getElementById('panel-badges').innerHTML = '';

                    API.get('/api/admin/registrations/' + id).then(function (r) {
                        currentReg = r.data;
                        renderPanel(r.data);
                    }).catch(function (e) {
                        document.getElementById('panel-body').innerHTML = '<div class="muted">' + esc(e.message) + '</div>';
                    });
                }

                function closePanel() {
                    document.getElementById('panel-overlay').classList.remove('open');
                    document.getElementById('detail-panel').classList.remove('open');
                    currentReg = null;
                }

                function renderPanel(reg) {
                    document.getElementById('panel-name').textContent = reg.contractorName;

                    var rs = (reg.registrationStatus && reg.registrationStatus.name) ? reg.registrationStatus.name : String(reg.registrationStatus);
                    var badges = '<span class="badge reg-badge-' + rs + '">' + rs + '</span>';
                    if (reg.mobileVerified)
                        badges += ' <span class="badge" style="background:#d1fae5;color:#065f46">&#10003; OTP Verified</span>';
                    document.getElementById('panel-badges').innerHTML = badges;

                    // Show/hide action buttons and setup edit link
                    var actions = document.getElementById('panel-actions');
                    actions.style.display = 'flex';
                    document.getElementById('btn-reject').style.display = (rs && rs.toUpperCase() === 'PENDING') ? 'inline-block' : 'none';
                    document.getElementById('btn-approve').style.display = (rs && rs.toUpperCase() === 'PENDING') ? 'inline-block' : 'none';
                    document.getElementById('panel-edit-link').href = CTX + '/admin/contractors/' + reg.id;

                    // Build info rows
                    var sections = [
                        {
                            title: 'Personal Details',
                            rows: [
                                ['Full Name', reg.contractorName],
                                ['Firm Name', reg.firmName || '—'],
                                ['Mobile', reg.mobile],
                                ['Alt Mobile', reg.altMobile || '—'],
                                ['Email', reg.email || '—'],
                                ['GST Number', reg.gstNumber || '—']
                            ]
                        },
                        {
                            title: 'Location & Coverage',
                            rows: [
                                ['Pincode', reg.pincode],
                                ['District', reg.district],
                                ['State', reg.state],
                                ['Landmark', reg.landmark || '—'],
                                ['Home Address', reg.homeAddress || '—'],
                                ['Office Address', reg.officeAddress || '—'],
                                ['Service Pincodes', reg.servicePincodes || '—'],
                                ['Service Districts', reg.serviceDistricts || '—']
                            ]
                        },
                        {
                            title: 'Professional',
                            rows: [
                                ['Work Categories', reg.workCategories || '—'],
                                ['Experience', reg.experienceYears ? reg.experienceYears + ' years' : '—'],
                                ['Working Pattern', reg.workingPattern || '—']
                            ]
                        },
                        {
                            title: 'Review Info',
                            rows: [
                                ['Registration Status', rs],
                                ['Reviewed By', reg.reviewedBy || 'Pending'],
                                ['Reviewed At', reg.reviewedAt ? fmtDT(reg.reviewedAt) : '—'],
                                ['Submitted At', fmtDT(reg.createdAt)]
                            ].concat(reg.rejectionReason
                                ? [['Rejection Reason', reg.rejectionReason]]
                                : [])
                        }
                    ];

                    var html = '';
                    sections.forEach(function (sec) {
                        html += '<div class="info-section-title">' + esc(sec.title) + '</div>';
                        sec.rows.forEach(function (row) {
                            html += '<div class="info-item">'
                                + '<div class="info-key">' + esc(row[0]) + '</div>'
                                + '<div class="info-val">' + esc(String(row[1])) + '</div>'
                                + '</div>';
                        });
                    });

                    // Documents Section
                    html += '<div class="info-section-title">Documents</div>';
                    html += '<div class="doc-grid">';
                    html += renderDoc('Profile Photo', reg.profileImage);
                    html += renderDoc('Aadhar (Front)', reg.aadharImage);
                    html += renderDoc('Aadhar (Back)', reg.aadharBackImage);
                    html += renderDoc('Electricity Bill', reg.electricBillImage);
                    html += '</div>';

                    document.getElementById('panel-body').innerHTML = html;
                }

                function renderDoc(label, fileName) {
                    if (!fileName) return '<div class="muted small">No ' + label + '</div>';
                    var path = CTX + '/uploads/contractors/' + fileName;
                    return '<div class="doc-item" onclick="window.open(\'' + path + '\', \'_blank\')" onmouseover="showPreview(\'' + path + '\')" onmouseout="hidePreview()">'
                        + '<img src="' + path + '" class="doc-img" onerror="this.src=\'https://via.placeholder.com/150?text=No+Image\'">'
                        + '<div class="doc-lbl">' + esc(label) + '</div>'
                        + '</div>';
                }

                function showPreview(src) {
                    var popup = document.getElementById('image-preview-popup');
                    var img = document.getElementById('preview-img');
                    img.src = src;
                    popup.style.display = 'block';
                }
                function hidePreview() {
                    document.getElementById('image-preview-popup').style.display = 'none';
                }

                /* ── Submit Approve ── */
                function submitApprove() {
                    if (!currentReg) return;
                    
                    var body = { action: 'APPROVED' };
                    var pkgId = document.getElementById('ap-package').value;
                    
                    if (pkgId) {
                        body.packageId = pkgId;
                        body.subscriptionStart = document.getElementById('ap-start').value;
                        body.subscriptionExpiry = document.getElementById('ap-expiry').value;
                        
                        if (!body.subscriptionStart || !body.subscriptionExpiry) {
                            Toast.warn('Please select both start and expiry dates');
                            return;
                        }
                    }

                    API.put('/api/admin/registrations/' + currentReg.id + '/review', body).then(function () {
                        Toast.ok('Contractor approved successfully!');
                        Modal.close('mod-approve');
                        closePanel();
                        loadStats();
                        loadList();
                    }).catch(function (e) { Toast.err(e.message); });
                }

                /* ── Preset Reason ── */
                function onPresetReason() {
                    var v = document.getElementById('rj-preset').value;
                    if (v && v !== 'custom')
                        document.getElementById('rj-reason').value = v;
                }

                /* ── Submit Reject ── */
                function submitReject() {
                    if (!currentReg) return;
                    var reason = document.getElementById('rj-reason').value.trim();
                    if (!reason) { Toast.warn('Rejection reason is required'); return; }
                    API.put('/api/admin/registrations/' + currentReg.id + '/review', {
                        action: 'REJECTED',
                        reason: reason
                    }).then(function () {
                        Toast.ok('Registration rejected');
                        Modal.close('mod-reject');
                        closePanel();
                        loadStats();
                        loadList();
                    }).catch(function (e) { Toast.err(e.message); });
                }

                var availablePackages = [];
                function openApproveModal() {
                    if (!currentReg) return;
                    
                    // Reset modal
                    document.getElementById('ap-package').innerHTML = '<option value="">No subscription (Contractor will pay later)</option>';
                    document.getElementById('ap-pkg-info').textContent = '';
                    document.getElementById('ap-dates-row').style.display = 'none';
                    document.getElementById('ap-start').value = new Date().toISOString().split('T')[0];
                    document.getElementById('ap-expiry').value = '';
                    
                    // Fetch packages for this contractor's location
                    var q = '?state=' + encodeURIComponent(currentReg.state) + '&district=' + encodeURIComponent(currentReg.district);
                    API.get('/api/admin/packages' + q).then(function (r) {
                        availablePackages = r.data;
                        var sel = document.getElementById('ap-package');
                        availablePackages.forEach(function (p) {
                            var o = document.createElement('option');
                            o.value = p.id;
                            o.textContent = p.packageName + ' (₹' + p.price + ')';
                            sel.appendChild(o);
                        });
                        Modal.open('mod-approve');
                    }).catch(function(e) {
                        Toast.err('Failed to load packages: ' + e.message);
                        Modal.open('mod-approve');
                    });
                }

                function onPackageChange() {
                    var id = document.getElementById('ap-package').value;
                    var row = document.getElementById('ap-dates-row');
                    var info = document.getElementById('ap-pkg-info');
                    
                    if (!id) {
                        row.style.display = 'none';
                        info.textContent = '';
                        return;
                    }
                    
                    var p = availablePackages.find(function(x) { return x.id == id; });
                    if (p) {
                        row.style.display = 'grid';
                        info.textContent = 'Plan: ' + p.planType + ' | Validity: ' + (p.durationDays || 0) + ' days';
                        
                        // Calculate expiry if validity is set
                        if (p.durationDays) {
                            var start = new Date(document.getElementById('ap-start').value);
                            var expiry = new Date(start);
                            expiry.setDate(start.getDate() + p.durationDays);
                            document.getElementById('ap-expiry').value = expiry.toISOString().split('T')[0];
                        }
                    }
                }

                function openRejectModal() { Modal.open('mod-reject'); }
            </script>
    </body>

    </html>