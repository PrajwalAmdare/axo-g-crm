<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Lead Detail — AXO-G CRM</title>
            <!-- Leaflet Maps (Free Alternative to Google Maps) -->
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            
            <style>
                .map-card {
                    border: 1px solid var(--border);
                    border-radius: var(--radius-sm);
                    overflow: hidden;
                    margin-top: 10px;
                }
            
                #edit-map {
                    width: 100%;
                    height: 260px;
                    background: #f1f5f9;
                }
            
                .loc-info {
                    font-size: 11px;
                    color: var(--text-3);
                    display: flex;
                    align-items: center;
                    gap: 5px;
                    margin-top: 4px;
                }
            
                .loc-info b {
                    color: var(--text-2);
                }
            
                .suggestions-box {
                    position: absolute;
                    top: 100%;
                    left: 0;
                    right: 0;
                    background: white;
                    border: 1px solid var(--border);
                    border-radius: var(--radius-sm);
                    z-index: 1000;
                    max-height: 200px;
                    overflow-y: auto;
                    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
                    display: none;
                }
            
                .suggestion-item {
                    padding: 10px;
                    cursor: pointer;
                    border-bottom: 1px solid #eee;
                    font-size: 13px;
                    line-height: 1.4;
                }
            
                .suggestion-item:last-child {
                    border-bottom: none;
                }
            
                .suggestion-item:hover {
                    background: #f1f5f9;
                }
            
                /* Lead Details Enhancements */
                .lead-profile-card {
                    border-radius: 20px !important;
                    background: var(--glass) !important;
                    border: 1px solid var(--glass-border) !important;
                }
            
                .lead-header {
                    display: flex;
                    align-items: center;
                    gap: 20px;
                    padding: 10px 0;
                    flex-wrap: wrap;
                }
            
                .lead-avatar {
                    width: 60px;
                    height: 60px;
                    border-radius: 16px;
                    background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
                    color: white;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    font-weight: 800;
                    font-size: 24px;
                    box-shadow: 0 8px 16px rgba(99, 102, 241, 0.2);
                    border: 2px solid #fff;
                }
            
                .lead-header-info {
                    flex: 1;
                    min-width: 200px;
                }
            
                .lead-name {
                    font-size: 24px;
                    font-weight: 800;
                    color: var(--slate-900);
                    letter-spacing: -0.03em;
                    margin: 0;
                }
            
                .lead-badges {
                    display: flex;
                    align-items: center;
                    gap: 10px;
                    margin-top: 8px;
                }
            
                .lead-id-badge {
                    background: rgba(99, 102, 241, 0.1);
                    color: #4f46e5;
                    font-weight: 700;
                    font-size: 11px;
                    padding: 4px 10px;
                    border-radius: 6px;
                    text-transform: uppercase;
                }
            
                .lead-actions {
                    display: flex;
                    gap: 10px;
                }
            
                .lead-actions .btn {
                    display: flex;
                    align-items: center;
                    gap: 8px;
                    font-weight: 600;
                    padding: 10px 16px;
                    border-radius: 10px;
                }
            
                .lead-divider {
                    border: 0;
                    height: 1px;
                    background: rgba(0, 0, 0, 0.06);
                    margin: 24px 0;
                }
            
                .info-grid {
                    display: grid;
                    grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
                    gap: 16px;
                }
            
                .info-card-item {
                    background: rgba(255, 255, 255, 0.5);
                    border: 1px solid rgba(0, 0, 0, 0.04);
                    border-radius: 12px;
                    padding: 14px;
                    transition: all 0.2s ease;
                }
            
                .info-card-item:hover {
                    transform: translateY(-2px);
                    background: rgba(255, 255, 255, 0.9);
                    border-color: rgba(99, 102, 241, 0.2);
                    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);
                }
            
                .info-card-label {
                    font-size: 11px;
                    font-weight: 700;
                    color: #64748b;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                    margin-bottom: 6px;
                }
            
                .info-card-value {
                    font-size: 14px;
                    font-weight: 600;
                    color: var(--slate-900);
                }
            
                .lead-note-box {
                    margin-top: 24px;
                    background: linear-gradient(135deg, #fffbeb, #fef3c7);
                    border: 1px solid #fde68a;
                    border-radius: 14px;
                    padding: 18px;
                }
            
                .note-title {
                    font-size: 12px;
                    font-weight: 700;
                    color: #92400e;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                    margin-bottom: 6px;
                }
            
                .note-content {
                    font-size: 13.5px;
                    font-weight: 500;
                    color: #78350f;
                    line-height: 1.5;
                }
            
                /* History Card Timeline Cleanups */
                .timeline {
                    padding-left: 0;
                }
            
                .timeline::before {
                    display: none !important;
                    /* Disable old line style */
                }
            
                /* Contractors Card List */
                .contractor-item {
                    padding: 16px;
                    border-radius: 14px;
                    background: rgba(255, 255, 255, 0.4);
                    border: 1px solid rgba(0, 0, 0, 0.03);
                    margin-bottom: 12px;
                    transition: all 0.2s ease;
                }
            
                .contractor-item:hover {
                    transform: translateY(-2px);
                    background: rgba(255, 255, 255, 0.85);
                    border-color: rgba(99, 102, 241, 0.2);
                    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.03);
                }
            
                .contractor-info {
                    display: flex;
                    flex-direction: column;
                    gap: 4px;
                }
            
                .contractor-item .btn {
                    padding: 8px 14px;
                    border-radius: 8px;
                    font-weight: 600;
                }
            
                /* Table Enhancements */
                .table-card {
                    overflow: hidden;
                }
            
                table.modern-table {
                    width: 100%;
                    border-collapse: collapse;
                }
            
                table.modern-table th {
                    background: rgba(255, 255, 255, 0.4);
                    padding: 14px 18px;
                    font-size: 11px;
                    font-weight: 700;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                    color: #64748b;
                    border-bottom: 1px solid rgba(0, 0, 0, 0.06);
                }
            
                table.modern-table td {
                    padding: 14px 18px;
                    border-bottom: 1px solid rgba(0, 0, 0, 0.03);
                    font-size: 13.5px;
                }
            
                table.modern-table tr:last-child td {
                    border-bottom: none;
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
                                <a href="/admin/dashboard">Home</a>
                                <span class="sep">/</span>
                                <a href="javascript:void(0)" onclick="if(document.referrer.includes('/admin/leads')){ history.back(); } else { location.href='${pageContext.request.contextPath}/admin/leads'; }">Leads</a>
                                <span class="sep">/</span>
                                <span id="bc-id">—</span>
                            </div>

                            <!-- Loading -->
                            <div id="loading" class="spin-wrap">
                                <div class="spin"></div>&nbsp; Loading lead...
                            </div>
                            
                            <!-- Content -->
                            <div id="content" style="display:none">

                                <!-- Info card -->
                                <div class="card lead-profile-card" style="margin-bottom: 24px;">
                                    <div class="card-body">
                                        <!-- Header section -->
                                        <div class="lead-header">
                                            <div class="lead-avatar" id="d-avatar">—</div>
                                            <div class="lead-header-info">
                                                <h2 class="lead-name" id="d-name">—</h2>
                                                <div class="lead-badges">
                                                    <span class="lead-id-badge" id="d-id-badge">Lead #—</span>
                                                    <div id="d-badge"></div>
                                                </div>
                                            </div>
                                            <div class="lead-actions">
                                                <button class="btn btn-outline btn-sm" onclick="openEditModal()">
                                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                        <path d="M12 20h9"></path>
                                                        <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path>
                                                    </svg>
                                                    Edit Lead
                                                </button>
                                                <button class="btn btn-outline btn-sm" onclick="toggleStatusPanel()">
                                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                        <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                                                        <path d="M18.5 2.5a2.121 2.121 0 1 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                                                    </svg>
                                                    Change Status
                                                </button>
                                                <button class="btn btn-primary btn-sm" onclick="openContractorsModal()">
                                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                        <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"></path>
                                                        <circle cx="9" cy="7" r="4"></circle>
                                                        <line x1="19" y1="8" x2="19" y2="14"></line>
                                                        <line x1="22" y1="11" x2="16" y2="11"></line>
                                                    </svg>
                                                    Assign Contractor
                                                </button>
                                                <button class="btn btn-outline btn-sm" style="color: #dc2626; border-color: #fca5a5; background: #fef2f2;"
                                                    onclick="deleteLead()">
                                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                        <polyline points="3 6 5 6 21 6"></polyline>
                                                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                                                    </svg>
                                                    Delete
                                                </button>
                                            </div>
                                            </div>
                                        <hr class="lead-divider">
                                        
                                        <!-- Grid Details -->
                                        <div class="info-grid" id="info-list"></div>
                                        
                                        <!-- Note box if exists -->
                                        <div id="lead-note-box" class="lead-note-box" style="display:none">
                                            <div class="note-title">📋 Lead Note / Remarks</div>
                                            <div class="note-content" id="lead-note-text">—</div>
                                        </div>
                                        </div>
                                </div>
                                
                                <!-- Mobile Tabs Navigation -->
                                <div class="mobile-tabs-nav" style="margin-top: 24px;">
                                    <div class="mobile-tab-btn active" data-target="tab-left">Assignments</div>
                                    <div class="mobile-tab-btn" data-target="tab-right">Status History</div>
                                </div>
                                
                                <div class="detail-grid">
                                
                                    <!-- LEFT COLUMN -->
                                    <div class="mobile-tab-pane active" id="tab-left" style="display:flex;flex-direction:column;gap:20px">
                                        <!-- Assignment History Panel -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Assignment History</div>
                                                <button class="btn btn-outline btn-sm" onclick="loadAssignments()">
                                                    Refresh
                                                </button>
                                            </div>
                                            <div class="card-body" id="assignment-list" style="padding:0">
                                                <div class="spin-wrap">
                                                    <div class="spin"></div>
                                                </div>
                                            </div>
                                        </div>
                                    </div><!-- /left -->
                                
                                    <!-- RIGHT COLUMN -->
                                    <div class="mobile-tab-pane" id="tab-right" style="display:flex;flex-direction:column;gap:20px">

                                        <!-- History card -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Status History</div>
                                            </div>
                                            <div class="card-body">
                                                <div class="timeline" id="timeline">
                                                    <div class="muted small">Loading...</div>
                                                </div>
                                            </div>
                                        </div>

                                    </div><!-- /right -->

                                </div><!-- /detail-grid -->
                                </div><!-- /content -->

                        </div>
                </div>
                </div>
                
                <!-- Contractors Modal -->
                <div class="modal-bg" id="mod-contractors">
                    <div class="modal" style="width: 90%; max-width: 650px;">
                        <div class="modal-hd">
                            <div class="modal-title"
                                style="display: flex; align-items: center; justify-content: space-between; width: 100%;">
                                <span>Matched Contractors</span>
                                <button class="btn btn-outline btn-sm" onclick="loadContractors()"
                                    style="margin-left: auto; margin-right: 15px; padding: 6px 12px;">
                                    Refresh
                                </button>
                            </div>
                            <div class="modal-x" onclick="Modal.close('mod-contractors')">&#10005;</div>
                        </div>
                        <div class="modal-bd" id="contractors-body" style="max-height: 60vh; overflow-y: auto; padding: 20px;">
                            <div class="spin-wrap">
                                <div class="spin"></div>
                            </div>
                        </div>
                        <div class="modal-ft">
                            <button class="btn btn-outline" onclick="Modal.close('mod-contractors')">Close</button>
                        </div>
                    </div>
                </div>
                
                <!-- Status Change Modal -->
                <div class="modal-bg" id="mod-status">
                    <div class="modal" style="width: 90%; max-width: 500px;">
                        <div class="modal-hd">
                            <div class="modal-title">Change Status</div>
                            <div class="modal-x" onclick="Modal.close('mod-status')">&#10005;</div>
                        </div>
                        <div class="modal-bd" style="padding: 20px;">
                            <div class="form-row mb-2">
                                <label class="form-label req">New Status</label>
                                <select id="sp-status" class="form-input">
                                    <option value="HOT">&#128293; Hot</option>
                                    <option value="WARM">&#127777; Warm</option>
                                    <option value="COLD">&#10052; Cold</option>
                                    <option value="NOT_INTERESTED">&#128683; Not Interested</option>
                                    <option value="CANCELLED">&#128683; Cancelled</option>
                                    <option value="WORK_STARTED">&#128119; Work Started</option>
                                    <option value="SITE_FINAL">&#127959; Site Final</option>
                        </select>
                        </div>
                        <div class="form-row mb-2">
                            <label class="form-label">Follow-up Date</label>
                            <input type="date" id="sp-followup" class="form-input">
                        </div>
                        <div class="form-row mb-2">
                        <label class="form-label">Assignment Status</label>
                        <select id="sp-assign-status" class="form-input">
                            <option value="">— Select Status —</option>
                            <option value="SEND">SEND</option>
                            <option value="SENT">SENT</option>
                            <option value="UNASSIGNED">UNASSIGNED</option>
                            <option value="ACCEPTED">ACCEPTED</option>
                            <option value="EXPIRED">EXPIRED</option>
                            <option value="RECALLED">RECALLED</option>
                        </select>
                        </div>
                        <div class="form-row mb-2">
                            <label class="form-label">Work Area (Sq. ft)</label>
                            <input type="text" id="sp-work-area" class="form-input" placeholder="e.g. 1500">
                        </div>
                        <div class="form-row mb-2">
                            <label class="form-label">Work Month/Year</label>
                            <input type="text" id="sp-work-date" class="form-input" placeholder="e.g. MM/YYYY">
                        </div>
                        <div class="form-row mb-2">
                        <label class="form-label">Note</label>
                        <textarea id="sp-note" class="form-input" rows="3" placeholder="Reason..."></textarea>
                        </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-status')">Cancel</button>
                    <button class="btn btn-primary" onclick="submitStatusChange()">Update Status</button>
                </div>
                </div>
                </div>

        <!-- Edit Lead Modal -->
        <div class="modal-bg" id="mod-edit">
            <div class="modal" style="width: 90%; max-width: 600px;">
                <div class="modal-hd">
                    <div class="modal-title">Edit Lead Details</div>
                    <div class="modal-x" onclick="Modal.close('mod-edit')">&#10005;</div>
                </div>
                <div class="modal-bd" style="padding: 20px; max-height: 70vh; overflow-y: auto;">
                    <div class="form-row mb-2">
                        <label class="form-label req">Customer Name</label>
                        <input type="text" id="el-name" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label req">Mobile</label>
                        <input type="text" id="el-mobile" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label">Alternative Mobile</label>
                        <input type="text" id="el-alt-mobile" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label req">Construction Work</label>
                        <input type="text" id="el-work" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label">Budget</label>
                        <input type="text" id="el-budget" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label req">State</label>
                        <select id="el-state" class="form-input" onchange="onEditStateChange()">
                            <option value="">Select state</option>
                        </select>
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label req">District</label>
                        <select id="el-district" class="form-input">
                            <option value="">Select state first</option>
                        </select>
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label">Pincode</label>
                        <input type="text" id="el-pincode" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label">Address</label>
                        <input type="text" id="el-address" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label">Area (Location)</label>
                        <div style="position: relative;">
                            <input type="text" id="el-area" class="form-input" placeholder="Start typing locality or area...">
                            <div id="el-area-suggestions" class="suggestions-box"></div>
                        </div>
                        </div>
                    <div class="form-row mb-2" style="grid-column: 1 / -1;">
                        <div id="el-loc-display" class="loc-info" style="display:none">
                            <span>Verified:</span>
                            <b>Lat:</b> <span id="el-v-lat"></span>,
                            <b>Lng:</b> <span id="el-v-lng"></span>
                            <input type="hidden" id="el-lat">
                            <input type="hidden" id="el-lng">
                        </div>
                        <div class="map-card">
                            <div id="edit-map"></div>
                        </div>
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label">Source</label>
                        <input type="text" id="el-source" class="form-input">
                    </div>
                    </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-edit')">Cancel</button>
                    <button class="btn btn-primary" onclick="submitEdit()">Save Changes</button>
                </div>
                </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var LEAD_ID = (function () {
                    var parts = window.location.pathname.split('/');
                    return parseInt(parts[parts.length - 1]);
                })();
                var currentLead = null;

                document.addEventListener('DOMContentLoaded', function () {
                    var navLeadsToggle = document.getElementById('nav-leads-toggle');
                    if (navLeadsToggle) navLeadsToggle.classList.add('open');
                    var subLeads = document.getElementById('sub-leads');
                    if (subLeads) subLeads.classList.add('open');
                    var navLeadsAll = document.getElementById('nav-leads-all');
                    if (navLeadsAll) navLeadsAll.classList.add('active');

                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });

                    loadLead();
                });

                function loadLead() {
                    API.get('/api/admin/leads/' + LEAD_ID).then(function (r) {
                        currentLead = r.data;
                        renderLead(r.data);
                        loadHistory();
                        loadAssignments();
                        document.getElementById('loading').style.display = 'none';
                        document.getElementById('content').style.display = 'block';
                    }).catch(function (e) {
                        document.getElementById('loading').innerHTML =
                            '<div class="muted">Failed to load lead: ' + esc(e.message) + '</div>';
                    });
                }

                    function loadAssignments() {

                        var el = document.getElementById('assignment-list');
                        el.innerHTML = '<div class="spin-wrap"><div class="spin"></div></div>';

                        API.get('/api/admin/leads/' + LEAD_ID + '/assignments')
                            .then(function (r) {

                                var list = r.data;

                                if (!list || list.length === 0) {
                                    el.innerHTML =
                                        '<div class="empty"><div class="empty-icon">&#128228;</div>Not assigned yet</div>';
                                    return;
                                }

                                var stMap = {
                                    SENT: 'background:#dbeafe;color:#1e40af',
                                    ACCEPTED: 'background:#dcfce7;color:#166534',
                                    EXPIRED: 'background:#f1f5f9;color:#475569',
                                    RECALLED: 'background:#e2e8f0;color:#334155'
                                };

                                el.innerHTML =
                                    '<table class="modern-table">'
                                    + '<thead><tr><th>#</th><th>Contractor</th><th>Status</th>'
                                    + '<th>Action</th><th>Note</th><th>Expires</th><th>Recall</th></tr></thead>'
                                    + '<tbody>'
                                    + list.map(function (a) {

                                        var stStyle = stMap[a.status] || 'background:#f1f5f9;color:#475569';

                                        var recallBtn = a.status === 'SENT'
                                            ? '<button class="act-btn act-status" onclick="recallAssignment(' + a.id + ')">Recall</button>'
                                            : '—';

                                        return '<tr>'
                                            + '<td class="muted small">#' + a.id + '</td>'
                                            + '<td class="fw"><a href="' + (window.CONTEXT_PATH || '') + '/admin/contractors/' + a.contractorId + '" style="text-decoration:none; color:inherit;">' + esc(a.contractorName || '???') + '</a></td>'
                                            + '<td><span class="badge" style="' + stStyle + '">' + a.status + '</span></td>'
                                            + '<td class="muted small">' + esc(a.contractorAction || '—') + '</td>'
                                            + '<td class="muted small">' + esc(a.contractorNote || '—') + '</td>'
                                            + '<td class="muted small">' + (a.expiresAt ? fmtDT(a.expiresAt) : '—') + '</td>'
                                            + '<td>' + recallBtn + '</td>'
                                            + '</tr>';

                                    }).join('')
                                    + '</tbody></table>';
                            })
                            .catch(function () {
                                el.innerHTML = '<div class="muted">Failed to load assignments</div>';
                            });
                    }

                    function recallAssignment(id) {

                        if (!confirm('Recall this assignment? Lead will return to Unassigned.')) return;

                        API.put('/api/admin/leads/assignments/' + id + '/recall', {})
                            .then(function () {
                                Toast.ok('Assignment recalled');

                                loadAssignments();
                                setTimeout(function() { location.reload(); }, 800);
                            })
                            .catch(function (e) {
                                Toast.err(e.message);
                            });
                    }

                function renderLead(l) {
                    document.getElementById('bc-id').textContent = 'Lead #' + l.id;
                    document.getElementById('topbar-title').textContent = 'Lead #' + l.id;
                    document.getElementById('d-name').textContent = l.customerName;
                    document.getElementById('d-avatar').textContent = l.customerName ? l.customerName.charAt(0).toUpperCase() : 'L';
                    document.getElementById('d-id-badge').textContent = 'Lead #' + l.id;
                    document.getElementById('d-badge').innerHTML = badgeHtml(l.status);
                    document.getElementById('sp-status').value = l.status;

                    var items = [
                        { label: 'Mobile', val: l.mobile, icon: '📱' },
                        { label: 'Alternative Mobile', val: l.alternativeMobile, icon: '📞' },
                        { label: 'Construction Work', val: l.constructionWork, icon: '🏗️' },
                        { label: 'Budget', val: l.budget, icon: '💰' },
                        { label: 'District & Pin', val: (l.district || '') + (l.pincode ? ' – ' + l.pincode : ''), icon: '📍' },
                        { label: 'State', val: l.state, icon: '🗺️' },
                        { label: 'Address', val: l.address, icon: '🏠' },
                        { label: 'Area', val: l.area, icon: '📍' },
                        { label: 'Follow-up Date', val: l.followUpDate, icon: '📅' },
                        { label: 'Assigned To', val: l.assignedEmployeeName || 'Not assigned', icon: '👤' },
                        { label: 'Source', val: l.source || 'Manual', icon: '📢' },
                        { label: 'Assignment Status', val: l.assignmentStatus, icon: '📋' },
                        { label: 'Work Area (Sq. ft)', val: l.workArea, icon: '📐' },
                        { label: 'Work Month/Year', val: l.workDate, icon: '📅' },
                        { label: 'Created By', val: l.createdBy, icon: '✍️' },
                        { label: 'Created At', val: fmtDT(l.createdAt), icon: '🕒' },
                        { label: 'Updated At', val: fmtDT(l.updatedAt), icon: '🔄' },
                        { label: 'Finalized Contractor', val: (l.finalizedContractorName && l.finalizedContractorName !== '—') ? l.finalizedContractorName : 'Not Finalized yet', icon: '🏆' }
                    ];

                    document.getElementById('info-list').innerHTML = items.map(function (item) {
                        return '<div class="info-card-item">'
                            + '  <div class="info-card-label">' + item.icon + ' ' + esc(item.label) + '</div>'
                            + '  <div class="info-card-value">' + esc(item.val || '—') + '</div>'
                            + '</div>';
                    }).join('');
                }

                function loadHistory() {
                    API.get('/api/admin/leads/' + LEAD_ID + '/history').then(function (r) {
                        var items = r.data;
                        var tl = document.getElementById('timeline');
                        if (!items || items.length === 0) {
                            tl.innerHTML = '<div class="muted small">No history yet</div>';
                            return;
                        }
                        tl.innerHTML = items.map(function (h, i) {
                            var showFollowup = (i === 0 && currentLead && currentLead.followUpDate);
                            return '<div class="timeline-item">'
                                + '<div class="timeline-dot"></div>'
                                + '<div class="timeline-date">' + fmtDT(h.changedAt) + ' &middot; ' + esc(h.changedBy || '') + '</div>'
                                + '<div class="timeline-content">'
                                + '  <strong>Changed to ' + badgeHtml(h.toStatus) + '</strong>'
                                + (showFollowup ? '<div class="small mt-1"><span style="color: #6366f1; font-weight: 600;">📅 Follow-up: ' + esc(currentLead.followUpDate) + '</span></div>' : '')
                                + (h.note ? '<div class="muted small mt-1">📝 ' + esc(h.note) + '</div>' : '')
                                + '</div>'
                                + '</div>';
                        }).join('');
                    });
                }

                function loadContractors() {
                    var body = document.getElementById('contractors-body');
                    body.innerHTML = '<div class="spin-wrap"><div class="spin"></div></div>';
                    API.get('/api/admin/leads/' + LEAD_ID + '/contractors').then(function (r) {
                        var list = r.data;
                        if (!list || list.length === 0) {
                            body.innerHTML = '<div class="empty"><div class="empty-icon">&#128119;</div>No contractors found nearby</div>';
                            return;
                        }
                        body.innerHTML = list.slice(0, 10).map(function (c, i) {
                            var gc = c.grade >= 4 ? '#166534' : c.grade >= 2 ? '#1d4ed8' : '#475569';
                            return '<div class="contractor-item">'
                                + '<div class="flex-between">'
                                + '  <div class="contractor-info">'
                                + '    <div class="fw" style="font-size:14.5px">' + (i + 1) + '. ' + esc(c.name) + '</div>'
                                + '    <div class="muted small" style="margin-top:2px">' + esc(c.firmName || '') + '</div>'
                                + '    <div class="small mt-1" style="color:#64748b">'
                                + '      Grade: <strong style="color:' + gc + '">' + (c.grade || 0) + '</strong>'
                                + '      &nbsp;&middot;&nbsp; '
                                + '      &#128205; ' + (c.distanceKm ? c.distanceKm + ' km' : 'Same area')
                                + '      &nbsp;&middot;&nbsp; '
                                + '      &#128176; ' + esc(c.packageName || 'Basic')
                                + '    </div>'
                                + '  </div>'
                                + '  <button class="btn btn-primary btn-sm" onclick="assignContractor(' + c.id + ')">'
                                + '    Send Lead'
                                + '  </button>'
                                + '</div></div>';
                        }).join('');
                    }).catch(function () {
                        body.innerHTML = '<div class="muted text-center" style="padding:20px">Failed to load</div>';
                    });
                }



                function assignContractor(cid) {
                    if (!confirm('Send this lead to the selected contractor?')) return;
                    API.post('/api/admin/leads/' + LEAD_ID + '/assign', { contractorIds: [cid] })
                        .then(function () { 
                            Toast.ok('Lead sent to contractor!'); 
                            setTimeout(function() { location.reload(); }, 800);
                        })
                        .catch(function (e) { Toast.err(e.message); });
                }

                    function formatToYYYYMMDD(d) {
                        if (!d) return '';
                        var p = d.split('/');
                        if (p.length === 3) return p[2] + '-' + p[1] + '-' + p[0];
                        return d;
                    }

                function toggleStatusPanel() {
                            if (currentLead) {
                                document.getElementById('sp-status').value = currentLead.status || '';
                                document.getElementById('sp-followup').value = formatToYYYYMMDD(currentLead.followUpDate);
                                document.getElementById('sp-assign-status').value = currentLead.assignmentStatus || '';
                                document.getElementById('sp-work-area').value = currentLead.workArea || '';
                                document.getElementById('sp-work-date').value = currentLead.workDate || '';
                                document.getElementById('sp-note').value = '';
                            }
                            Modal.open('mod-status');
                        }

                        function formatToDDMMYYYY(d) {
                            if (!d) return null;
                            var p = d.split('-');
                            if (p.length === 3) return p[2] + '/' + p[1] + '/' + p[0];
                            return d;
                }

                function submitStatusChange() {
                    API.put('/api/admin/leads/' + LEAD_ID + '/status', {
                        status: document.getElementById('sp-status').value,
                        note: document.getElementById('sp-note').value,
                        followUpDate: formatToDDMMYYYY(document.getElementById('sp-followup').value),
                        assignmentStatus: document.getElementById('sp-assign-status').value || null,
                        workArea: document.getElementById('sp-work-area').value || null,
                        workDate: document.getElementById('sp-work-date').value || null
                    }).then(function () {
                        Toast.ok('Status updated!');
                        Modal.close('mod-status');
                        setTimeout(function() { location.reload(); }, 800);
                    }).catch(function (e) { Toast.err(e.message); });
                }

                    function openContractorsModal() {
                        var body = document.getElementById('contractors-body');
                        body.innerHTML = '<div class="spin-wrap"><div class="spin"></div></div>';
                        Modal.open('mod-contractors');
                        loadContractors();
                    }

                    function openEditModal() {
                        if (!currentLead) return;
                        document.getElementById('el-name').value = currentLead.customerName || '';
                        document.getElementById('el-mobile').value = currentLead.mobile || '';
                        document.getElementById('el-alt-mobile').value = currentLead.alternativeMobile || '';
                        document.getElementById('el-work').value = currentLead.constructionWork || '';
                        document.getElementById('el-budget').value = currentLead.budget || '';
                        document.getElementById('el-pincode').value = currentLead.pincode || '';
                        document.getElementById('el-address').value = currentLead.address || '';
                        document.getElementById('el-area').value = currentLead.area || '';
                        document.getElementById('el-source').value = currentLead.source || '';

                        document.getElementById('el-lat').value = currentLead.latitude || '';
                        document.getElementById('el-lng').value = currentLead.longitude || '';

                        loadEditStates(function () {
                            if (currentLead.state) {
                                autoSelectEditStateAndDistrict(currentLead.state, currentLead.district);
                            }
                        });

                        Modal.open('mod-edit');

                        setTimeout(function () {
                            initEditMap();
                            if (currentLead.latitude && currentLead.longitude) {
                                var pos = [currentLead.latitude, currentLead.longitude];
                                editMap.setView(pos, 16);
                                editMarker.setLatLng(pos);
                                updateEditCoords(currentLead.latitude, currentLead.longitude);
                            }
                            setupEditAreaAutocomplete();
                        }, 300);
                    }

                    function submitEdit() {
                        var reqData = {
                            customerName: document.getElementById('el-name').value,
                            mobile: document.getElementById('el-mobile').value,
                            alternativeMobile: document.getElementById('el-alt-mobile').value,
                            constructionWork: document.getElementById('el-work').value,
                            budget: document.getElementById('el-budget').value,
                            state: document.getElementById('el-state').value,
                            district: document.getElementById('el-district').value,
                            pincode: document.getElementById('el-pincode').value,
                            address: document.getElementById('el-address').value,
                            area: document.getElementById('el-area').value,
                            source: document.getElementById('el-source').value,
                            latitude: document.getElementById('el-lat').value || null,
                            longitude: document.getElementById('el-lng').value || null
                        };

                        API.put('/api/admin/leads/' + LEAD_ID, reqData)
                            .then(function (r) {
                                Toast.ok('Lead details updated successfully!');
                                Modal.close('mod-edit');
                                setTimeout(function () { location.reload(); }, 800);
                            })
                            .catch(function (e) {
                                Toast.err(e.message || 'Failed to update lead');
                            });
                    }

                    // Map Logic for Edit Modal
                    var editMap, editMarker;

                    function initEditMap() {
                        if (editMap) {
                            editMap.invalidateSize();
                            return;
                        }
                        var defaultPos = [21.1458, 79.0882]; // Nagpur
                        editMap = L.map('edit-map').setView(defaultPos, 12);
                        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                            attribution: '&copy; OpenStreetMap contributors'
                        }).addTo(editMap);

                        editMarker = L.marker(defaultPos, { draggable: true }).addTo(editMap);

                        editMarker.on('dragend', function (event) {
                            var pos = editMarker.getLatLng();
                            updateEditCoords(pos.lat, pos.lng);
                            reverseGeocodeEdit(pos.lat, pos.lng);
                        });
                    }

                    function updateEditCoords(lat, lng) {
                        document.getElementById('el-lat').value = lat;
                        document.getElementById('el-lng').value = lng;
                        document.getElementById('el-v-lat').textContent = lat.toFixed(6);
                        document.getElementById('el-v-lng').textContent = lng.toFixed(6);
                        document.getElementById('el-loc-display').style.display = 'flex';
                    }

                    function reverseGeocodeEdit(lat, lng) {
                        var url = 'https://nominatim.openstreetmap.org/reverse?format=json&lat=' + lat + '&lon=' + lng + '&addressdetails=1';
                        fetch(url).then(function (res) { return res.json(); }).then(function (item) {
                            if (item && item.address) {
                                if (item.address.postcode) document.getElementById('el-pincode').value = item.address.postcode;
                                var areaName = item.address.suburb || item.address.neighbourhood || item.address.city_district || item.address.locality || item.address.village || item.address.town || item.display_name || "";
                                document.getElementById('el-area').value = areaName;
                                var state = item.address.state || "";
                                var dist = item.address.state_district || item.address.district || item.address.city || item.address.county || "";
                                if (state) {
                                    autoSelectEditStateAndDistrict(state, dist);
                                }
                            }
                        }).catch(console.error);
                    }

                    function loadEditStates(callback) {
                        API.get((window.CONTEXT_PATH || '') + '/api/location/states').then(function (r) {
                            var sel = document.getElementById('el-state');
                            sel.innerHTML = '<option value="">Select state</option>';
                            r.data.forEach(function (s) {
                                var opt = document.createElement('option');
                                opt.value = s.stateName;
                                opt.textContent = s.stateName;
                                opt.setAttribute('data-id', s.stateId);
                                sel.appendChild(opt);
                            });
                            if (callback) callback();
                        });
                    }

                    function onEditStateChange(callback) {
                        var sel = document.getElementById('el-state');
                        var opt = sel.options[sel.selectedIndex];
                        var stateId = opt ? opt.getAttribute('data-id') : null;
                        var dSel = document.getElementById('el-district');

                        if (!stateId) {
                            dSel.innerHTML = '<option value="">Select state first</option>';
                            if (callback) callback();
                            return;
                        }

                        dSel.innerHTML = '<option value="">Loading districts...</option>';
                        API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(function (r) {
                            dSel.innerHTML = '<option value="">Select district</option>';
                            r.data.forEach(function (d) {
                                var opt = document.createElement('option');
                                opt.value = d.districtName;
                                opt.textContent = d.districtName;
                                dSel.appendChild(opt);
                            });
                            if (callback) callback();
                        });
                    }

                    function autoSelectEditStateAndDistrict(stateName, districtName) {
                        if (!stateName) return;
                        var stateSelect = document.getElementById('el-state');
                        for (var i = 0; i < stateSelect.options.length; i++) {
                            var optionText = stateSelect.options[i].text.toLowerCase();
                            if (optionText === stateName.toLowerCase() || optionText.indexOf(stateName.toLowerCase()) !== -1 || stateName.toLowerCase().indexOf(optionText) !== -1) {
                                stateSelect.selectedIndex = i;
                                onEditStateChange(function () {
                                    if (districtName) {
                                        var districtSelect = document.getElementById('el-district');
                                        for (var j = 0; j < districtSelect.options.length; j++) {
                                            var optText = districtSelect.options[j].text.toLowerCase();
                                            if (optText === districtName.toLowerCase() || optText.indexOf(districtName.toLowerCase()) !== -1 || districtName.toLowerCase().indexOf(optText) !== -1) {
                                                districtSelect.selectedIndex = j;
                                                break;
                                            }
                                        }
                                    }
                                });
                                break;
                            }
                        }
                    }

                    function setupEditAreaAutocomplete() {
                        var debounceTimer;
                        var areaInput = document.getElementById('el-area');
                        var suggestionsBox = document.getElementById('el-area-suggestions');

                        areaInput.addEventListener('input', function () {
                            clearTimeout(debounceTimer);
                            var query = this.value.trim();
                            if (query.length < 3) { suggestionsBox.style.display = 'none'; return; }

                            debounceTimer = setTimeout(function () {
                                var url = 'https://nominatim.openstreetmap.org/search?format=json&q=' + encodeURIComponent(query) + '&addressdetails=1&countrycodes=in&limit=5';
                                fetch(url).then(function (res) { return res.json(); }).then(function (data) {
                                    suggestionsBox.innerHTML = '';
                                    if (data && data.length > 0) {
                                        data.forEach(function (item) {
                                            var div = document.createElement('div');
                                            div.className = 'suggestion-item';
                                            div.textContent = item.display_name;
                                            div.onclick = function () {
                                                var areaName = item.address.suburb || item.address.neighbourhood || item.address.city_district || item.address.locality || item.address.village || item.address.town || item.display_name || "";
                                                areaInput.value = areaName;
                                                suggestionsBox.style.display = 'none';

                                                var lat = parseFloat(item.lat);
                                                var lng = parseFloat(item.lon);
                                                var newPos = [lat, lng];
                                                editMap.setView(newPos, 16);
                                                editMarker.setLatLng(newPos);
                                                updateEditCoords(lat, lng);

                                                if (item.address) {
                                                    if (item.address.postcode) document.getElementById('el-pincode').value = item.address.postcode;
                                                    var state = item.address.state || "";
                                                    var dist = item.address.state_district || item.address.district || item.address.city || item.address.county || "";
                                                    if (state) {
                                                        autoSelectEditStateAndDistrict(state, dist);
                                                    }
                                                }
                                            };
                                            suggestionsBox.appendChild(div);
                                        });
                                        suggestionsBox.style.display = 'block';
                                    } else {
                                        suggestionsBox.style.display = 'none';
                                    }
                                }).catch(function (e) { console.error(e); suggestionsBox.style.display = 'none'; });
                            }, 500);
                        });

                        document.addEventListener('click', function (e) {
                            if (!areaInput.contains(e.target) && !suggestionsBox.contains(e.target)) {
                                suggestionsBox.style.display = 'none';
                            }
                        });
                    }

                    function deleteLead() {
                        if (!confirm('Are you SURE you want to permanently delete this lead? This action cannot be undone.')) return;

                        API.del('/api/admin/leads/' + LEAD_ID)
                            .then(function (r) {
                                Toast.ok('Lead deleted successfully!');
                                setTimeout(function () {
                                    window.location.href = (window.CONTEXT_PATH || '') + '/admin/leads';
                                }, 1000);
                            })
                            .catch(function (e) {
                                Toast.err(e.message || 'Failed to delete lead');
                            });
                }

            </script>
    </body>

    </html>