<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Contractors — AXO-G CRM</title>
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
                    grid-template-columns: repeat(5, 1fr);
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
                
                /* Column Widths Allocations for Contractors List (8 Columns) */
                .tbl-wrap th:nth-child(1),
                .tbl-wrap td:nth-child(1) { width: 95px; } /* # ID / Reg Date */
                .tbl-wrap th:nth-child(2),
                .tbl-wrap td:nth-child(2) { width: 23%; }  /* Contractor Details */
                .tbl-wrap th:nth-child(3),
                .tbl-wrap td:nth-child(3) { width: 14%; }  /* Location Details */
                .tbl-wrap th:nth-child(4),
                .tbl-wrap td:nth-child(4) { width: 15%; }  /* Profile & Rating */
                .tbl-wrap th:nth-child(5),
                .tbl-wrap td:nth-child(5) { width: 18%; }  /* Subscription Plan */
                .tbl-wrap th:nth-child(6),
                .tbl-wrap td:nth-child(6) { width: 16%; text-align: center; }  /* Lead Performance */
                .tbl-wrap th:nth-child(7),
                .tbl-wrap td:nth-child(7) { width: 130px; text-align: center; } /* Status */
                .tbl-wrap th:nth-child(8),
                .tbl-wrap td:nth-child(8) { width: 80px; text-align: center; }  /* Actions */
                
                .tbl-wrap td:nth-child(6),
                .tbl-wrap td:nth-child(7),
                .tbl-wrap td:nth-child(8) {
                    text-align: center;
                }
                
                .quick-act {
                    display: flex;
                    gap: 4px;
                    margin-top: 4px;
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
                
                /* Premium interactive status badges */
                .tbl-wrap td .badge.interactive {
                    cursor: pointer;
                    transition: transform 0.15s, filter 0.15s, box-shadow 0.15s;
                    user-select: none;
                }
                .tbl-wrap td .badge.interactive:hover {
                    transform: scale(1.06);
                    filter: brightness(0.92);
                    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.12);
                }

                /* Custom Tab Colors */
                .tab { transition: all 0.2s ease; }
                
                .tab[data-status=""] { color: #4338ca; }
                .tab[data-status=""] .cnt { background: #e0e7ff; color: #4338ca; }
                .tab[data-status=""].on { background: #4338ca; color: white; border-color: #4338ca; }
                .tab[data-status=""].on .cnt { background: white; color: #4338ca; }

                .tab[data-status="PENDING_APPROVAL"] { color: #d97706; }
                .tab[data-status="PENDING_APPROVAL"] .cnt { background: #fef3c7; color: #d97706; }
                .tab[data-status="PENDING_APPROVAL"].on { background: #d97706; color: white; border-color: #d97706; }
                .tab[data-status="PENDING_APPROVAL"].on .cnt { background: white; color: #d97706; }

                .tab[data-status="ACTIVE"] { color: #16a34a; }
                .tab[data-status="ACTIVE"] .cnt { background: #dcfce7; color: #16a34a; }
                .tab[data-status="ACTIVE"].on { background: #16a34a; color: white; border-color: #16a34a; }
                .tab[data-status="ACTIVE"].on .cnt { background: white; color: #16a34a; }

                .tab[data-status="DEACTIVATED"] { color: #e11d48; }
                .tab[data-status="DEACTIVATED"] .cnt { background: #ffe4e6; color: #e11d48; }
                .tab[data-status="DEACTIVATED"].on { background: #e11d48; color: white; border-color: #e11d48; }
                .tab[data-status="DEACTIVATED"].on .cnt { background: white; color: #e11d48; }

                .tab[data-status="NOT_REGISTERED"] { color: #d97706; }
                .tab[data-status="NOT_REGISTERED"] .cnt { background: #fef3c7; color: #d97706; }
                .tab[data-status="NOT_REGISTERED"].on { background: #d97706; color: white; border-color: #d97706; }
                .tab[data-status="NOT_REGISTERED"].on .cnt { background: white; color: #d97706; }

                .tab[data-status="BLOCKED"] { color: #991b1b; }
                .tab[data-status="BLOCKED"] .cnt { background: #fee2e2; color: #991b1b; }
                .tab[data-status="BLOCKED"].on { background: #991b1b; color: white; border-color: #991b1b; }
                .tab[data-status="BLOCKED"].on .cnt { background: white; color: #991b1b; }

                .tab[data-status="SUBSCRIPTION_EXPIRED"] { color: #64748b; }
                .tab[data-status="SUBSCRIPTION_EXPIRED"] .cnt { background: #f1f5f9; color: #64748b; }
                .tab[data-status="SUBSCRIPTION_EXPIRED"].on { background: #64748b; color: white; border-color: #64748b; }
                .tab[data-status="SUBSCRIPTION_EXPIRED"].on .cnt { background: white; color: #64748b; }

                .tab[data-status="LAZY_PROFILE"] { color: #7e22ce; }
                .tab[data-status="LAZY_PROFILE"] .cnt { background: #f3e8ff; color: #7e22ce; }
                .tab[data-status="LAZY_PROFILE"].on { background: #7e22ce; color: white; border-color: #7e22ce; }
                .tab[data-status="LAZY_PROFILE"].on .cnt { background: white; color: #7e22ce; }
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
                                <span>Contractors</span>
                            </div>



                            <!-- Premium Compact Filter Panel -->
                            <div class="filter-panel" style="margin-top: 12px;">
                                <!-- Search Input -->
                                <div class="filter-item" style="flex: 2; min-width: 240px;">
                                    <input type="text" id="search" placeholder="Search name, mobile, firm..." style="width: 100%;">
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
                                
                                <!-- Date Range Picker -->
                                <div class="filter-item" style="font-size: 12px; color: #64748b; gap: 4px;">
                                    <span style="font-weight: 500;">Registered:</span>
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
                                    <button id="btn-export-excel" class="btn btn-outline" onclick="exportContractorsExcel(this)" style="border-color:#16a34a; color:#15803d; background:#f0fdf4;">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" x2="12" y1="15" y2="3"/></svg>
                                        Export Excel
                                    </button>
                                    <button id="btn-export-emails" class="btn btn-outline" onclick="openExportEmailsModal()" style="border-color: #6366f1 !important; color: #6366f1 !important; background: rgba(99, 102, 241, 0.03) !important;">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/><polyline points="22,6 12,13 2,6"/></svg>
                                        Export Emails
                                    </button>
                                    <button class="btn btn-primary" onclick="Modal.open('mod-broadcast')">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M10.3 21a1.94 1.94 0 0 0 3.4 0M4 17h16M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/></svg>
                                        Send Broadcast
                                    </button>
                                </div>
                            </div>

                            <!-- Status Tabs -->
                            <div class="tabs" id="tabs" style="margin-top:12px">
                                <button class="tab" data-status="">All <span class="cnt" id="tab-cnt-total">0</span></button>
                                <button class="tab on" data-status="PENDING_APPROVAL">&#9203; Pending <span class="cnt" id="tab-cnt-pending">0</span></button>
                                <button class="tab" data-status="ACTIVE">&#10003; Approved <span class="cnt" id="tab-cnt-active">0</span></button>
                                <button class="tab" data-status="DEACTIVATED">&#10007; Rejected <span class="cnt" id="tab-cnt-rejected">0</span></button>
                                <button class="tab" data-status="NOT_REGISTERED">&#128683; Not Register <span class="cnt" id="tab-cnt-not-registered">0</span></button>
                                <button class="tab" data-status="BLOCKED">&#128683; Blocked <span class="cnt" id="tab-cnt-blocked">0</span></button>
                                <button class="tab" data-status="SUBSCRIPTION_EXPIRED">&#8987; Expired <span class="cnt" id="tab-cnt-expired">0</span></button>
                                <button class="tab" data-status="UNPAID">&#128179; Unpaid <span class="cnt" id="tab-cnt-unpaid">0</span></button>
                                <button class="tab" data-status="LAZY_PROFILE">&#128564; Lazy <span class="cnt" id="tab-cnt-lazy">0</span></button>
                            </div>

                            <!-- Table -->
                            <div class="tbl-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th># ID / Reg Date</th>
                                            <th>Contractor Details</th>
                                            <th>Location Details</th>
                                            <th>Profile & Rating</th>
                                            <th>Subscription Plan</th>
                                            <th>Lead Performance</th>
                                            <th>Status</th>
                                            <th>Action</th>
                                        </tr>
                                    </thead>
                                    <tbody id="c-tbody">
                                        <tr>
                                            <td colspan="8" class="spin-wrap">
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

        <div class="modal-bg" id="mod-approve">
            <div class="modal" style="width: 800px; max-width: 95%;">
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
                            <option value="">No subscription (Unpaid / Pay Later)</option>
                        </select>
                        <div class="muted xsmall mt-1" id="ap-pkg-info"></div>
                    </div>
                    <div id="ap-pkg-details-row" style="display: grid; grid-template-columns: repeat(5, 1fr); gap: 10px; margin-bottom: 15px;">
                        <div class="form-row">
                            <label class="form-label" style="font-size: 11px;">Base Price</label>
                            <input type="number" id="ap-base-price" class="form-input" min="0" oninput="calcApproveAmount()">
                        </div>
                        <div class="form-row">
                            <label class="form-label" style="font-size: 11px;">Discount</label>
                            <input type="number" id="ap-discount" class="form-input" min="0" oninput="calcApproveAmount()">
                        </div>
                        <div class="form-row">
                            <label class="form-label" style="font-size: 11px;">AXO-G Fees</label>
                            <input type="number" id="ap-axog-fees" class="form-input" readonly style="background: #f8fafc; font-weight: bold; color: #4f46e5;">
                        </div>
                        <div class="form-row">
                            <label class="form-label" style="font-size: 11px;">GST (%)</label>
                            <input type="number" id="ap-gst" class="form-input" min="0" oninput="calcApproveAmount()">
                        </div>
                        <div class="form-row">
                            <label class="form-label" style="font-size: 11px;">Final Amount</label>
                            <input type="number" id="ap-amount" class="form-input" min="0">
                        </div>
                    </div>
 
                    <div id="ap-dates-row" style="display: grid; grid-template-columns: 1fr 1fr; gap: 15px;">
                        <div class="form-row">
                            <label class="form-label">Start Date</label>
                            <input type="date" id="ap-start" class="form-input" onchange="calcExpiryDate()">
                        </div>
                        <div class="form-row">
                            <label class="form-label">Expiry Date</label>
                            <input type="date" id="ap-expiry" class="form-input">
                        </div>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-approve')">Cancel</button>
                    <button class="btn btn-success" id="btn-confirm-approve" onclick="submitApprove()">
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
                    <p class="muted small mb-2">The contractor will be notified of the rejection reason.</p>
                    <div class="form-row">
                        <label class="form-label req">Rejection Reason</label>
                        <textarea id="rj-reason" class="form-input" rows="3" placeholder="Enter rejection reason..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-reject')">Cancel</button>
                    <button class="btn btn-danger" onclick="submitReject()">&#10007; Confirm Reject</button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var CTX = '${pageContext.request.contextPath}';
                var S = { page: 0, size: 20, search: '', state: '', district: '', work: '', status: 'PENDING_APPROVAL', from: '', to: '', hasInterested: false };
                var currentList = [];
                var currentId = null;
                var shouldRestoreScroll = false;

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
                    document.getElementById('nav-contractors').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Contractors';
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
                    
                    // Restore state if available
                    var savedState = sessionStorage.getItem('contractors_state');
                    if (savedState) {
                        try {
                            var parsed = JSON.parse(savedState);
                            S = Object.assign(S, parsed);
                            shouldRestoreScroll = true;
                        } catch (e) {}
                        sessionStorage.removeItem('contractors_state'); // Clear after use
                    } else {
                        try {
                            var urlPage = parseInt(new URLSearchParams(window.location.search).get('page'), 10);
                            if (!isNaN(urlPage) && urlPage >= 1) S.page = urlPage - 1;
                        } catch (e) {}
                    }

                    // Restore UI elements from S
                    document.getElementById('search').value = S.search || '';
                    if (S.work) document.getElementById('f-work').value = S.work;
                    if (S.from) document.getElementById('f-from').value = S.from;
                    if (S.to) document.getElementById('f-to').value = S.to;
                    var fIntEl = document.getElementById('f-interested');
                    if (fIntEl && S.hasInterested) fIntEl.checked = true;
                    // Note: State and District selects are loaded asynchronously, so we handle them in loadStates/loadDistricts

                    loadList();
                    bindSearch(); bindFilters(); bindTabs(); bindCards(); bindPagination();
                });

                window.addEventListener('pageshow', function (event) {
                    if (event.persisted) loadList();
                });

                function loadStats() {
                    API.get('/api/admin/contractors/stats').then(function (r) {
                        var d = r.data;
                        setText('cs-total', d.total || 0);
                        setText('cs-active', d.active || 0);
                        setText('cs-blocked', d.blocked || 0);
                        setText('cs-expired', d.expired || 0);
                        setText('cs-pending', d.pending || 0);
                        
                        setText('tab-cnt-total', d.total || 0);
                        setText('tab-cnt-active', d.active || 0);
                        setText('tab-cnt-blocked', d.blocked || 0);
                        setText('tab-cnt-expired', d.expired || 0);
                        setText('tab-cnt-pending', d.pending || 0);
                        setText('tab-cnt-rejected', d.rejected || 0);
                        setText('tab-cnt-not-registered', d.notRegistered || 0);
                        setText('tab-cnt-unpaid', d.unpaid || 0);
                        setText('tab-cnt-lazy', d.lazyProfile || 0);
                    });
                }
                function setText(id, v) { var e = document.getElementById(id); if (e) e.textContent = v; }

                /* ── Location Filters ── */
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
                            if (S.state) { sel.value = S.state; loadDistricts(sel.options[sel.selectedIndex].dataset.id); }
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
                            loadDistricts(); // Load districts for this state
                        } else if (S.state) {
                            sel.value = S.state;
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
                            if (S.district) sel.value = S.district;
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
                        } else if (S.district) {
                            sel.value = S.district;
                        }
                    }
                }

                function buildContractorFilterQuery(includePaging) {
                    var p = new URLSearchParams();
                    if (includePaging) {
                        p.set('page', String(S.page));
                        p.set('size', String(S.size));
                    }
                    if (S.search) p.set('search', S.search);
                    if (S.state) p.set('stateName', S.state);
                    if (S.district) p.set('district', S.district);
                    if (S.status) p.set('status', S.status);
                    if (S.work) p.set('work', S.work);
                    if (S.from) p.set('fromDate', S.from);
                    if (S.to) p.set('toDate', S.to);
                    if (S.hasInterested) p.set('hasInterested', 'true');
                    var qs = p.toString();
                    return qs ? ('?' + qs) : '';
                }

                function loadList() {
                    var tbody = document.getElementById('c-tbody');
                    tbody.innerHTML = '<tr><td colspan="8" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';
                    var q = buildContractorFilterQuery(true);
                    
                    API.get('/api/admin/contractors' + q).then(function (r) {
                        if (r.data && r.data.totalPages > 0 && S.page >= r.data.totalPages) {
                            S.page = r.data.totalPages - 1;
                            loadList();
                            return;
                        }
                        syncContractorUrl();
                        currentList = r.data.content;
                        renderTable(r.data.content);
                        renderPagination(r.data);
                        
                        // Update tabs UI to match state
                        document.querySelectorAll('.tab').forEach(function (x) {
                            if ((x.dataset.status || '') === S.status) x.classList.add('on');
                            else x.classList.remove('on');
                        });

                        if (shouldRestoreScroll) {
                            var scroll = sessionStorage.getItem('contractors_scroll');
                            if (scroll) {
                                setTimeout(function() {
                                    var tblWrap = document.querySelector('.tbl-wrap');
                                    if (tblWrap) tblWrap.scrollTop = parseInt(scroll);
                                }, 50);
                            }
                            sessionStorage.removeItem('contractors_scroll');
                            shouldRestoreScroll = false;
                        }
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="8" class="empty">' + esc(e.message) + '</td></tr>';
                    });
                }

                function renderTable(list) {
                    var tbody = document.getElementById('c-tbody');
                    if (!list || list.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="8"><div class="empty"><div class="empty-icon">&#128119;</div>No contractors found</div></td></tr>';
                        return;
                    }
                    tbody.innerHTML = list.map(function (c) {
                        var stars = '';
                        for (var i = 1; i <= 5; i++) stars += '<span style="color:' + (i <= c.grade ? '#f59e0b' : '#d1d5db') + '">&#9733;</span>';

                        var pkgColor = c.packagePlan === 'PREMIUM' || c.packagePlan === 'FREE_5YEAR' || c.packagePlan === 'GOLDEN' || c.packagePlan === 'DIMAND' ? 'background:#fef3c7;color:#92400e'
                            : c.packagePlan === 'STANDARD' || c.packagePlan === 'SILVER' || c.packagePlan === 'PLATINUM' ? 'background:#dbeafe;color:#1e40af'
                            : c.packagePlan === 'COPPER' ? 'background:#ffe7d9;color:#b71c1c' : 'background:#f1f5f9;color:#475569';
                        var pkgLabel = { 
                            BASIC: 'Basic', 
                            STANDARD: 'Standard', 
                            PREMIUM: 'Premium', 
                            FREE_5YEAR: 'Free 5yr', 
                            CUSTOM: 'Custom',
                            COPPER: 'Copper Pack',
                            SILVER: 'Silver Pack',
                            GOLDEN: 'Golden Pack',
                            PLATINUM: 'Platinum Pack',
                            DIMAND: 'Dimand Pack'
                        }[c.packagePlan] || c.packagePlan;
                        var pkgDetails = '';
                        if (c.subscriptionActive && c.packageAmount) {
                            pkgDetails = '<div class="muted small" style="margin-top:2px; font-size: 11px;">₹' + c.packageAmount + ' (Disc: ₹' + (c.packageDiscount || 0) + ', GST: ' + (c.packageGst || 0) + '%)</div>';
                        }
                        var pkgHtml = c.subscriptionActive 
                            ? '<span class="badge" style="' + pkgColor + '">' + pkgLabel + '</span>' + pkgDetails
                            : '<span class="muted small">—</span>';

                        var subHtml = c.subscriptionExpiry
                            ? '<div style="font-size:12px; margin-top:4px">' + (c.subscriptionActive ? '<span style="color:#166534; font-weight:600">&#10003; Active</span>' : '<span style="color:#991b1b; font-weight:600">&#10007; Expired</span>')
                            + ' <span class="muted small">' + c.subscriptionExpiry + '</span></div>'
                            : '<div class="muted small" style="margin-top:2px">—</div>';

                        var stColor = c.status === 'ACTIVE' ? 'background:#dcfce7;color:#166534'
                            : (c.status === 'BLOCKED' || c.status === 'DEACTIVATED') ? 'background:#fee2e2;color:#991b1b'
                            : (c.status === 'NOT_REGISTERED') ? 'background:#fef3c7;color:#d97706'
                            : c.status === 'PENDING_APPROVAL' ? 'background:#fef9c3;color:#854d0e'
                            : c.status === 'LAZY_PROFILE' ? 'background:#e0e7ff;color:#4338ca'
                            : 'background:#f1f5f9;color:#475569';
                        
                        var statusHtml = '<span class="badge interactive" style="' + stColor + '" onclick="toggleContractorStatus(' + c.id + ', \'' + c.status + '\', event)" title="Click to toggle status">' + c.status + '</span>';

                        if (c.status === 'PENDING_APPROVAL') {
                            var buttonsHtml = '<div class="quick-act" style="justify-content:center; margin-bottom:6px;">'
                                + '<button class="btn btn-success btn-xs" onclick="quickAction(' + c.id + ',\'approve\',event)" style="font-weight:600; padding:4px 8px!important;">&#10003; Approve</button>'
                                + '<button class="btn btn-danger btn-xs" onclick="quickAction(' + c.id + ',\'reject\',event)" style="font-weight:600; padding:4px 8px!important;">&#10007; Reject</button>'
                                + '<button class="btn btn-xs" onclick="quickAction(' + c.id + ',\'not-register\',event)" style="font-weight:600; padding:4px 8px!important; background:#fef3c7; color:#d97706; border:1px solid #d97706">&#128683; Not Reg</button>'
                                + '</div>';
                            statusHtml = buttonsHtml + statusHtml;
                        } else if (c.status === 'DEACTIVATED' && c.rejectionReason) {
                            statusHtml += '<div style="font-size:11px; margin-top:4px; color:#991b1b; max-width:140px; white-space:normal; line-height:1.2;"><b>Note:</b> ' + (c.rejectionReason || '') + '</div>';
                        } else if (c.status === 'NOT_REGISTERED' && c.rejectionReason) {
                            statusHtml += '<div style="font-size:11px; margin-top:4px; color:#d97706; max-width:140px; white-space:normal; line-height:1.2;"><b>Note:</b> ' + (c.rejectionReason || '') + '</div>';
                        } else if (c.status === 'BLOCKED' && c.blockReason) {
                            statusHtml += '<div style="font-size:11px; margin-top:4px; color:#991b1b; max-width:140px; white-space:normal; line-height:1.2;"><b>Note:</b> ' + (c.blockReason || '') + '</div>';
                        }

                        var actionBtns = '<a href="' + CTX + '/admin/contractors/' + c.id + '" class="btn-icon" title="View Contractor Profile" style="color:var(--primary);">'
                                       + '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>'
                                       + '</a>';

                        return '<tr class="tr-click" onclick="goToDetail(' + c.id + ')">'
                            + '<td class="muted small">'
                            + '  <div>#' + c.id + '</div>'
                            + '  <div style="font-size: 10px; margin-top: 4px;">' + (c.createdAt ? fmtShortDate(c.createdAt) : '—') + '</div>'
                            + '</td>'
                            + '<td>'
                            + '  <div class="fw" style="display:flex;align-items:center;gap:6px;flex-wrap:wrap;"><span>' + esc(c.contractorName) + '</span>' + renderNewContractorTagHtml(c)
                            + ((c.isLazy || c.lazyProfile || c.status === 'LAZY_PROFILE') ? ' <span class="badge" style="background:#fef3c7;color:#92400e;font-size:10px;">(Lazy Profile)</span>' : '')
                            + (c.warningLevel > 0 ? ' <span class="badge" style="background:#fee2e2;color:#b91c1c;font-size:10px;">(Warning ' + c.warningLevel + ')</span>' : '')
                            + (c.leadsOnHold ? ' <span class="badge" style="background:#f1f5f9;color:#475569;font-size:10px;">[Leads On Hold]</span>'
                                : (c.isPaid === false && c.status === 'ACTIVE' ? ' <span class="badge" style="background:#fef2f2;color:#b91c1c;font-size:10px;">[Unpaid]</span>' : ''))
                            + '</div>'
                            + '  <div class="muted small">' + esc(c.firmName || '') + '</div>'
                            + '  <div class="muted small" style="margin-top:2px; display:flex; align-items:center; gap:4px">'
                            + '    <svg xmlns="http://www.w3.org/2000/svg" width="11" height="11" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="color:#64748b"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/></svg>'
                            + '    <span>' + esc(c.mobile) + '</span>'
                            + '  </div>'
                            + '</td>'
                            + '<td>'
                            + '  <div>' + esc(c.district) + '</div>'
                            + '  <div class="muted small">' + (c.state ? esc(c.state) + ' ' : '') + esc(c.pincode) + '</div>'
                            + '</td>'
                            + '<td>'
                            + '  <div style="font-size:15px;letter-spacing:-1px">' + stars + '</div>'
                            + '  <div class="muted small">' + esc(c.displayGrade || ('Grade ' + c.grade)) + '</div>'
                            + (c.workCategories ? '<div class="muted small" style="margin-top:2px; color:var(--primary); font-weight:500">' + esc(c.workCategories) + '</div>' : '')
                            + '</td>'
                            + '<td>'
                            + '  <div>' + pkgHtml + '</div>'
                            + '  ' + subHtml
                            + '</td>'
                            + '<td class="text-center">'
                            + '  <div style="font-size:12px; font-weight:700; color:#1e293b; letter-spacing:-0.3px">A:' + (c.assignedCount || 0) + ' / OK:' + (c.acceptedCount || 0) + ' / Int:' + (c.totalInterestedLeads || 0) + '</div>'
                            + '  <div class="muted small" style="margin-top:2px; display:flex; justify-content:center; gap:6px; font-size:11px">'
                            + '    <span style="color:#ef4444; font-weight:600">H:' + (c.hotLeadsCount || 0) + '</span>'
                            + '    <span style="color:#f59e0b; font-weight:600">W:' + (c.warmLeadsCount || 0) + '</span>'
                            + '    <span style="color:#3b82f6; font-weight:600">C:' + (c.coldLeadsCount || 0) + '</span>'
                            + '  </div>'
                            + '  <div class="muted small" style="border-top:1px solid #f1f5f9; margin-top:4px; padding-top:2px; font-size:11px; font-weight:500; color:#475569">' + (c.totalFinals || 0) + ' finals</div>'
                            + '</td>'
                            + '<td>' + statusHtml + '</td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act" style="justify-content:center; display:flex; gap:6px; align-items:center;">'
                            + actionBtns
                            + '  </div>'
                            + '</td>'
                            + '</tr>';
                    }).join('');
                }

                function syncContractorUrl() {
                    try {
                        var url = new URL(window.location.href);
                        if (S.page > 0) url.searchParams.set('page', String(S.page + 1));
                        else url.searchParams.delete('page');
                        window.history.replaceState(null, '', url.pathname + (url.search ? url.search : ''));
                    } catch (e) {}
                }
                function renderPagination(p) {
                    renderSmartPagination(p, function (pg) {
                        S.page = pg;
                        var tbl = document.querySelector('.tbl-wrap');
                        if (tbl) tbl.scrollTop = 0;
                        loadList();
                    });
                }
                function bindPagination() {
                    // Pagination click and direct page search handlers are managed by renderSmartPagination
                }
                function bindSearch() {
                    document.getElementById('search').addEventListener('input', debounce(function (e) {
                        S.search = e.target.value.trim(); S.page = 0; loadList();
                    }, 400));
                }
                function bindFilters() {
                    document.getElementById('f-state').addEventListener('change', function () {
                        S.state = this.value;
                        S.district = '';
                        S.page = 0;
                        var opt = this.options[this.selectedIndex];
                        loadDistricts(opt.dataset.id);
                        loadList();
                    });
                    document.getElementById('f-district').addEventListener('change', function () {
                        S.district = this.value; S.page = 0; loadList();
                    });
                    document.getElementById('f-work').addEventListener('change', function () {
                        S.work = this.value; S.page = 0; loadList();
                    });
                    document.getElementById('f-from').addEventListener('change', function () {
                        S.from = this.value; S.page = 0; loadList();
                    });
                    document.getElementById('f-to').addEventListener('change', function () {
                        S.to = this.value; S.page = 0; loadList();
                    });
                }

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

                function resetFilters() {
                    S = { page: 0, size: 20, search: '', state: '', district: '', work: '', status: '', from: '', to: '', hasInterested: false };
                    document.getElementById('search').value = '';
                    document.getElementById('f-state').value = '';
                    document.getElementById('f-district').innerHTML = '<option value="">All Districts</option>';
                    document.getElementById('f-work').value = '';
                    document.getElementById('f-from').value = '';
                    document.getElementById('f-to').value = '';

                    
                    document.querySelectorAll('.tab').forEach(function (x) { x.classList.remove('on'); });
                    document.querySelector('.tab[data-status=""]').classList.add('on');
                    loadList();
                }

                function goToDetail(id) {
                    sessionStorage.setItem('contractors_state', JSON.stringify(S));
                    var tbl = document.querySelector('.tbl-wrap');
                    if (tbl) sessionStorage.setItem('contractors_scroll', tbl.scrollTop);
                    location.href = CTX + '/admin/contractors/' + id;
                }

                var availablePackages = [];
                function quickAction(id, act, e) {
                    if (e) e.stopPropagation();
                    currentId = id;
                    if (act === 'approve') openApproveModal();
                    else if (act === 'reject') Modal.open('mod-reject');
                    else if (act === 'not-register') {
                        var reason = prompt('Are you sure you want to mark this contractor as NOT REGISTERED?\nEnter reason:', 'Not interested / Not registered');
                        if (reason === null) return;
                        API.put('/api/admin/contractors/' + id + '/not-register', { reason: reason })
                            .then(function() {
                                Toast.ok('Contractor marked as Not Registered!');
                                loadStats(); loadList();
                            })
                            .catch(function(err) { Toast.err('Failed: ' + err.message); });
                    }
                }

                function openApproveModal() {
                    if (!currentId) return;
                    var c = currentList.find(function(x) { return x.id == currentId; });
                    if (!c) return;
                    
                    // Reset modal
                    document.getElementById('ap-package').innerHTML = '<option value="">No subscription (Unpaid / Pay Later)</option>';
                    document.getElementById('btn-confirm-approve').disabled = false;
                    document.getElementById('ap-pkg-info').textContent = '';
                    document.getElementById('ap-start').value = new Date().toISOString().split('T')[0];
                    document.getElementById('ap-expiry').value = '';
                    document.getElementById('ap-base-price').value = 0;
                    document.getElementById('ap-discount').value = 0;
                    if(document.getElementById('ap-axog-fees')) document.getElementById('ap-axog-fees').value = 0;
                    document.getElementById('ap-gst').value = 0;
                    document.getElementById('ap-amount').value = 0;
                    
                    // Fetch packages for this contractor's location
                    var q = '?state=' + encodeURIComponent(c.state || '') + '&district=' + encodeURIComponent(c.district || '');
                    API.get('/api/admin/packages' + q).then(function (r) {
                        availablePackages = r.data;
                        var sel = document.getElementById('ap-package');
                        availablePackages.forEach(function (p) {
                            var o = document.createElement('option');
                            o.value = p.id;
                            var axogFees = p.price - (p.discount || 0);
                            var totalFees = axogFees + (axogFees * (p.gst || 0) / 100);
                            o.textContent = p.packageName + ' (AXO-G Fees: ₹' + axogFees.toFixed(2) + ' | Total: ₹' + totalFees.toFixed(2) + ')';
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
                    var detailsRow = document.getElementById('ap-pkg-details-row');
                    var info = document.getElementById('ap-pkg-info');
                    
                    if (!id) {
                        info.textContent = '';
                        document.getElementById('btn-confirm-approve').disabled = false;
                        document.getElementById('ap-start').value = new Date().toISOString().split('T')[0];
                        document.getElementById('ap-expiry').value = '';
                        document.getElementById('ap-base-price').value = 0;
                        document.getElementById('ap-discount').value = 0;
                        if(document.getElementById('ap-axog-fees')) document.getElementById('ap-axog-fees').value = 0;
                        document.getElementById('ap-gst').value = 0;
                        document.getElementById('ap-amount').value = 0;
                        return;
                    }
                    
                    document.getElementById('btn-confirm-approve').disabled = false;
                    
                    var p = availablePackages.find(function(x) { return x.id == id; });
                    if (p) {
                        info.textContent = p.description || '';
                        
                        document.getElementById('ap-base-price').value = p.price || 0;
                        document.getElementById('ap-discount').value = p.discount || 0;
                        document.getElementById('ap-gst').value = p.gst || 0;
                        calcApproveAmount();
                        
                        if (p.durationDays) {
                            var start = new Date(document.getElementById('ap-start').value);
                            var end = new Date(start);
                            end.setDate(start.getDate() + p.durationDays);
                            document.getElementById('ap-expiry').value = end.toISOString().split('T')[0];
                        }
                    }
                }
                
                function calcExpiryDate() {
                    var pkgId = document.getElementById('ap-package').value;
                    var startVal = document.getElementById('ap-start').value;
                    if (!startVal) return;
                    
                    var start = new Date(startVal);
                    var end = new Date(start);
                    
                    if (pkgId && typeof availablePackages !== 'undefined') {
                        var p = availablePackages.find(function(x) { return x.id == pkgId; });
                        if (p && p.durationDays) {
                            end.setDate(start.getDate() + p.durationDays);
                            document.getElementById('ap-expiry').value = end.toISOString().split('T')[0];
                            return;
                        }
                    }
                    
                    end.setFullYear(start.getFullYear() + 1);
                    document.getElementById('ap-expiry').value = end.toISOString().split('T')[0];
                }

                function calcApproveAmount() {
                    var base = parseFloat(document.getElementById('ap-base-price').value) || 0;
                    var disc = parseFloat(document.getElementById('ap-discount').value) || 0;
                    var gst = parseFloat(document.getElementById('ap-gst').value) || 0;
                    
                    var discounted = Math.max(0, base - disc);
                    if(document.getElementById('ap-axog-fees')) document.getElementById('ap-axog-fees').value = discounted;
                    var finalAmt = Math.round(discounted + (discounted * gst / 100));
                    document.getElementById('ap-amount').value = finalAmt;
                }

                function submitApprove() {
                    var pkgId = document.getElementById('ap-package').value;
                    
                    if (!pkgId) {
                        API.put('/api/admin/contractors/' + currentId + '/approve', {})
                            .then(function () {
                                Toast.ok('Approved as Unpaid / Pay Later!');
                                Modal.close('mod-approve');
                                loadStats();
                                loadList();
                            })
                            .catch(function (e) {
                                Toast.err(e.message || 'Failed to approve');
                            });
                        return;
                    }
                    
                    var p = availablePackages.find(function (x) { return x.id == pkgId; });
                    var subReq = {
                        packageId: pkgId,
                        plan: p ? p.planType : null,
                        startDate: document.getElementById('ap-start').value,
                        expiryDate: document.getElementById('ap-expiry').value,
                        amount: parseInt(document.getElementById('ap-amount').value) || 0,
                        discount: parseFloat(document.getElementById('ap-discount').value) || 0,
                        gst: parseFloat(document.getElementById('ap-gst').value) || 0
                    };
                    
                    if (!subReq.startDate || !subReq.expiryDate) {
                        Toast.warn('Please select both start and expiry dates');
                        return;
                    }

                    API.put('/api/admin/contractors/' + currentId + '/subscription', subReq)
                        .then(function () {
                            return API.put('/api/admin/contractors/' + currentId + '/approve', {});
                        })
                        .then(function () { 
                            Toast.ok('Approved!'); 
                            Modal.close('mod-approve'); 
                            loadStats(); 
                            loadList(); 
                        })
                        .catch(function (e) { 
                            Toast.err(e.message || 'Failed to approve'); 
                        });
                }

                function submitReject() {
                    var r = document.getElementById('rj-reason').value.trim();
                    if (!r) { Toast.warn('Reason required'); return; }
                    API.put('/api/admin/contractors/' + currentId + '/reject', { reason: r })
                        .then(function () { Toast.ok('Rejected'); Modal.close('mod-reject'); loadStats(); loadList(); })
                        .catch(function (e) { Toast.err(e.message || 'Failed to reject'); });
                }

                function toggleContractorStatus(id, currentStatus, e) {
                    if (e) e.stopPropagation();
                    
                    if (currentStatus === 'ACTIVE') {
                        var reason = prompt('Are you sure you want to DEACTIVATE this contractor?\nEnter reason for deactivation:', 'Deactivated by admin');
                        if (reason === null) return;
                        reason = reason.trim();
                        if (!reason) {
                            Toast.warn('Reason is required to deactivate a contractor');
                            return;
                        }
                        
                        API.put('/api/admin/contractors/' + id + '/reject', { reason: reason })
                            .then(function() {
                                Toast.ok('Contractor deactivated successfully!');
                                loadStats();
                                loadList();
                            })
                            .catch(function(err) {
                                Toast.err('Failed to deactivate: ' + err.message);
                            });
                            
                    } else if (currentStatus === 'NOT_REGISTERED') {
                        var reason = prompt('Are you sure you want to mark this contractor as NOT REGISTERED?\nEnter reason:', 'Not interested / Not registered');
                        if (reason === null) return;
                        
                        API.put('/api/admin/contractors/' + id + '/not-register', { reason: reason })
                            .then(function() {
                                Toast.ok('Contractor marked as Not Registered!');
                                loadStats();
                                loadList();
                            })
                            .catch(function(e) {
                                Toast.err(e.message || 'Failed to mark as not registered');
                            });
                            
                    } else if (currentStatus === 'BLOCKED') {
                        if (!confirm('Are you sure you want to ACTIVATE (Unblock) this contractor?')) return;
                        
                        API.put('/api/admin/contractors/' + id + '/unblock', {})
                            .then(function() {
                                Toast.ok('Contractor activated successfully!');
                                loadStats();
                                loadList();
                            })
                            .catch(function(err) {
                                Toast.err('Failed to activate: ' + err.message);
                            });
                            
                    } else if (currentStatus === 'DEACTIVATED') {
                        if (!confirm('Are you sure you want to ACTIVATE (Approve) this contractor?')) return;
                        
                        API.put('/api/admin/contractors/' + id + '/approve', {})
                            .then(function() {
                                Toast.ok('Contractor activated successfully!');
                                loadStats();
                                loadList();
                            })
                            .catch(function(err) {
                                Toast.err('Failed to activate: ' + err.message);
                            });
                            
                    } else if (currentStatus === 'PENDING_APPROVAL') {
                        currentId = id;
                        openApproveModal();
                    } else if (currentStatus === 'SUBSCRIPTION_EXPIRED') {
                        if (confirm('Would you like to open this contractor\'s profile to renew their plan?')) {
                            location.href = CTX + '/admin/contractors/' + id;
                        }
                    }
                }

                function onBroadcastScopeChange() {
                    var scope = document.getElementById('b-scope').value;
                    var row = document.getElementById('b-districts-row');
                    if (row) row.style.display = (scope === 'DISTRICTS') ? 'block' : 'none';
                    if (scope === 'DISTRICTS') loadBroadcastDistricts();
                }

                function loadBroadcastDistricts() {
                    var sel = document.getElementById('b-state');
                    if (!sel || sel.options.length > 1) return;
                    API.get('/api/location/states').then(function (r) {
                        (r.data || []).forEach(function (s) {
                            var o = document.createElement('option');
                            o.value = s.stateId;
                            o.textContent = s.stateName;
                            sel.appendChild(o);
                        });
                    }).catch(function () {});
                }

                function onBroadcastStateChange() {
                    var stateId = document.getElementById('b-state').value;
                    var box = document.getElementById('b-district-chips');
                    if (!stateId) { box.innerHTML = '<span class="muted xsmall">Select a state first</span>'; return; }
                    box.innerHTML = '<span class="muted xsmall">Loading districts...</span>';
                    API.get('/api/location/districts/' + stateId).then(function (r) {
                        var list = r.data || [];
                        box.innerHTML = list.map(function (d) {
                            return '<label style="display:inline-flex;align-items:center;gap:4px;background:#f8fafc;border:1px solid #e2e8f0;padding:3px 8px;border-radius:6px;font-size:12px;cursor:pointer;">'
                                + '<input type="checkbox" class="b-dist-cb" value="' + esc(d.districtName) + '"> ' + esc(d.districtName)
                                + '</label>';
                        }).join('');
                    }).catch(function () { box.innerHTML = '<span class="muted xsmall">Failed to load districts</span>'; });
                }

                function sendBroadcast(btn) {
                    var name = document.getElementById('b-name').value.trim();
                    var desc = document.getElementById('b-description').value.trim();
                    var scope = document.getElementById('b-scope') ? document.getElementById('b-scope').value : 'ALL';
                    var audience = document.getElementById('b-audience') ? document.getElementById('b-audience').value : 'ALL';
                    var selectedDistricts = [];
                    document.querySelectorAll('.b-dist-cb:checked').forEach(function (cb) {
                        if (cb.value) selectedDistricts.push(cb.value);
                    });

                    if (!name || !desc) {
                        Toast.warn('Both title and message are required');
                        return;
                    }
                    if (scope === 'DISTRICTS' && selectedDistricts.length === 0) {
                        Toast.warn('Please select at least one district for district-scoped broadcast');
                        return;
                    }

                    btn.disabled = true;
                    btn.textContent = 'Sending...';

                    API.post('/api/admin/contractors/notes', {
                        name: name,
                        description: desc,
                        targetScope: scope,
                        targetDistricts: scope === 'DISTRICTS' ? selectedDistricts.join(',') : null,
                        audienceType: audience
                    })
                        .then(function () {
                            Toast.ok('Broadcast message sent!');
                            Modal.close('mod-broadcast');
                            document.getElementById('b-name').value = '';
                            document.getElementById('b-description').value = '';
                        })
                        .catch(function (e) {
                            Toast.err('Failed to send: ' + e.message);
                        })
                        .finally(function() {
                            btn.disabled = false;
                            btn.textContent = 'Send Message';
                        });
                }

                function exportContractorsExcel(btnEl) {
                    var btn = btnEl || document.getElementById('btn-export-excel');
                    var filters = {};
                    if (S.search) filters.search = S.search;
                    if (S.state) filters.stateName = S.state;
                    if (S.district) filters.district = S.district;
                    if (S.status) filters.status = S.status;
                    if (S.work) filters.work = S.work;
                    if (S.from) filters.fromDate = S.from;
                    if (S.to) filters.toDate = S.to;
                    if (S.hasInterested) filters.hasInterested = 'true';
                    ExcelSecurity.submitExportRequest('CONTRACTORS', 'DEFAULT', filters, btn);
                }

                function buildEmailFilterSummaryText() {
                    var parts = [];
                    if (S.status) parts.push('Status: ' + S.status);
                    if (S.state) parts.push('State: ' + S.state);
                    if (S.district) parts.push('District: ' + S.district);
                    if (S.work) parts.push('Category: ' + S.work);
                    if (S.search) parts.push('Search: "' + S.search + '"');
                    if (S.from || S.to) parts.push('Registered: ' + (S.from || '...') + ' to ' + (S.to || '...'));
                    return parts.length > 0 ? parts.join(' • ') : 'No extra filters active — matches All Contractors';
                }

                function openExportEmailsModal() {
                    var summaryEl = document.getElementById('exp-email-filter-summary');
                    if (summaryEl) summaryEl.textContent = buildEmailFilterSummaryText();
                    var allRadio = document.querySelector('input[name="exp-email-scope"][value="all"]');
                    if (allRadio) allRadio.checked = true;
                    var uniqueChk = document.getElementById('exp-email-unique');
                    if (uniqueChk) uniqueChk.checked = true;
                    Modal.open('mod-export-emails');
                }

                function submitExportEmails(btn) {
                    var scopeEl = document.querySelector('input[name="exp-email-scope"]:checked');
                    var scope = scopeEl ? scopeEl.value : 'all';
                    var uniqueEl = document.getElementById('exp-email-unique');
                    var uniqueOnly = uniqueEl ? !!uniqueEl.checked : true;
                    var filters = { uniqueOnly: uniqueOnly ? 'true' : 'false' };
                    if (scope === 'filtered') {
                        if (S.search) filters.search = S.search;
                        if (S.state) filters.stateName = S.state;
                        if (S.district) filters.district = S.district;
                        if (S.status) filters.status = S.status;
                        if (S.work) filters.work = S.work;
                        if (S.from) filters.fromDate = S.from;
                        if (S.to) filters.toDate = S.to;
                        if (S.hasInterested) filters.hasInterested = 'true';
                    }
                    return ExcelSecurity.submitExportRequest('CONTRACTORS', 'EMAILS', filters, btn).then(function () {
                        Modal.close('mod-export-emails');
                    }).catch(function () {});
                }
            </script>

    <!-- Export Contractor Emails Modal -->
    <div class="modal-bg" id="mod-export-emails">
        <div class="modal" style="max-width: 480px;">
            <div class="modal-hd">
                <div class="modal-title" style="display: flex; align-items: center; gap: 8px;">
                    <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#6366f1" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/><polyline points="22,6 12,13 2,6"/></svg>
                    Export Contractor Email List
                </div>
                <div class="modal-x" onclick="Modal.close('mod-export-emails')">&#10005;</div>
            </div>
            <div class="modal-bd" style="padding: 18px 20px;">
                <p class="muted" style="font-size: 13px; margin-top: 0; margin-bottom: 14px;">
                    Download a dedicated Excel sheet containing Contractor Email IDs (blank email entries are automatically skipped).
                </p>

                <div class="form-row mb-3" style="display: flex; flex-direction: column; gap: 8px; margin-bottom: 14px;">
                    <label class="form-label" style="font-weight: 600; font-size: 13px; color: #334155;">Export Scope</label>
                    <div style="display: flex; flex-direction: column; gap: 8px; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 12px;">
                        <label style="display: flex; align-items: flex-start; gap: 8px; cursor: pointer; font-size: 13px; color: #1e293b; margin-bottom: 0;">
                            <input type="radio" name="exp-email-scope" value="all" checked style="margin-top: 3px; cursor: pointer;">
                            <div>
                                <strong style="color: #0f172a;">All Contractors (All Email IDs)</strong>
                                <div class="muted" style="font-size: 11px; margin-top: 2px;">Includes all contractors across every tab regardless of active filters.</div>
                            </div>
                        </label>
                        <label style="display: flex; align-items: flex-start; gap: 8px; cursor: pointer; font-size: 13px; color: #1e293b; margin-top: 4px; border-top: 1px solid #e2e8f0; padding-top: 8px; margin-bottom: 0;">
                            <input type="radio" name="exp-email-scope" value="filtered" style="margin-top: 3px; cursor: pointer;">
                            <div>
                                <strong style="color: #0f172a;">Current Filtered View Only</strong>
                                <div id="exp-email-filter-summary" class="muted" style="font-size: 11px; margin-top: 2px;"></div>
                            </div>
                        </label>
                    </div>
                </div>

                <label style="display: flex; align-items: center; gap: 8px; cursor: pointer; font-size: 13px; color: #1e293b; padding: 8px 10px; background: #eef2ff; border: 1px solid #c7d2fe; border-radius: 8px;">
                    <input type="checkbox" id="exp-email-unique" checked style="cursor: pointer;">
                    <span><strong>Remove duplicate Email IDs</strong> <span class="muted" style="font-size: 11.5px;">(recommended for bulk emailing)</span></span>
                </label>
                <div style="margin-top: 10px; font-size: 11.5px; color: #92400e; background: #fffbeb; border: 1px solid #fde68a; border-radius: 8px; padding: 8px 10px;">
                    &#128274; For data security, email sheet exports follow the 30-minute timer and send a permanent reminder alert to Superadmin.
                </div>
            </div>
            <div class="modal-ft" style="display: flex; justify-content: flex-end; gap: 10px; border-top: 1px solid #e2e8f0; padding: 12px 20px;">
                <button class="btn btn-outline" onclick="Modal.close('mod-export-emails')">Cancel</button>
                <button id="btn-do-export-emails" class="btn btn-primary" onclick="submitExportEmails(this)">
                    Download Email Sheet
                </button>
            </div>
        </div>
    </div>

    <!-- Broadcast Modal -->
    <div class="modal-bg" id="mod-broadcast">
        <div class="modal" style="max-width: 500px;">
            <div class="modal-hd">
                <div class="modal-title">📢 Send Broadcast Message</div>
                <div class="modal-x" onclick="Modal.close('mod-broadcast')">&#10005;</div>
            </div>
            <div class="modal-bd">
                <div class="form-row mb-2">
                    <label class="form-label req">Title / Name</label>
                    <input type="text" id="b-name" class="form-input" placeholder="e.g. New Commission Rates">
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;" class="mb-2">
                    <div class="form-row">
                        <label class="form-label">Audience</label>
                        <select id="b-audience" class="form-input">
                            <option value="ALL">All Contractors</option>
                            <option value="UNPAID">Unpaid / Pay-Later Contractors</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label class="form-label">District Filter</label>
                        <select id="b-scope" class="form-input" onchange="onBroadcastScopeChange()">
                            <option value="ALL">All Districts</option>
                            <option value="DISTRICTS">Specific Districts</option>
                        </select>
                    </div>
                </div>
                <div id="b-districts-row" style="display:none;background:#f8fafc;border:1px solid #e2e8f0;border-radius:8px;padding:10px;" class="mb-2">
                    <div class="form-row mb-2">
                        <label class="form-label small">Select State to Pick Districts</label>
                        <select id="b-state" class="form-input" onchange="onBroadcastStateChange()">
                            <option value="">Select state...</option>
                        </select>
                    </div>
                    <div id="b-district-chips" style="display:flex;flex-wrap:wrap;gap:6px;max-height:130px;overflow-y:auto;">
                        <span class="muted xsmall">Select a state first</span>
                    </div>
                </div>
                <div class="form-row mb-2">
                    <label class="form-label req">Message Description</label>
                    <textarea id="b-description" class="form-input" rows="4" placeholder="Type your message here..."></textarea>
                </div>
            </div>
            <div class="modal-ft">
                <button class="btn btn-outline" onclick="Modal.close('mod-broadcast')">Cancel</button>
                <button class="btn btn-primary" onclick="sendBroadcast(this)">Send Message</button>
            </div>
        </div>
    </div>

    </body>
    </html>