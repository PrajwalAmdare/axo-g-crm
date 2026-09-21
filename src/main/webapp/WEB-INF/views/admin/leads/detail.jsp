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

                /* Matching Popup View Toggle */
                .match-view-btn {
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
                .match-view-btn:hover {
                    color: #1e293b;
                    background: rgba(241, 245, 249, 0.5);
                }
                .match-view-btn.active {
                    background: #ffffff;
                    color: #4f46e5;
                    box-shadow: 0 1px 3px rgba(0,0,0,0.08);
                }

                /* Matching Popup Grid Card */
                .match-grid-card {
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
                .match-grid-card:hover {
                    border-color: #cbd5e1;
                    box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05), 0 2px 4px -1px rgba(0,0,0,0.03);
                    transform: translateY(-1px);
                }

                /* Matching Popup Dense Table */
                .match-dense-tbl table { width: 100%; border-collapse: collapse; }
                .match-dense-tbl th {
                    font-size: 11.5px; font-weight: 600; color: #475569;
                    text-transform: uppercase; letter-spacing: 0.03em;
                    background: #f8fafc; border-bottom: 1px solid #e2e8f0;
                    padding: 6px 8px !important;
                }
                .match-dense-tbl td { padding: 6px 8px !important; vertical-align: middle !important; border-bottom: 1px solid #f1f5f9; }
                .match-dense-tbl tbody tr { transition: background-color 0.15s ease; }
                .match-dense-tbl tbody tr:hover { background-color: #f8fafc !important; }

                .btn-xs { padding: 6px 10px !important; font-size: 11px !important; }
                .badge.btn-xs { padding: 4px 8px !important; }

                /* ── Duplicate-mobile modal ── */
                #dup-modal-overlay {
                    display: none; position: fixed; inset: 0;
                    background: rgba(0,0,0,.45); z-index: 9000;
                    align-items: center; justify-content: center;
                }
                #dup-modal-overlay.open { display: flex; }
                #dup-modal {
                    background: #fff; border-radius: 12px; padding: 28px 32px;
                    max-width: 420px; width: 90%; box-shadow: 0 20px 60px rgba(0,0,0,.25);
                    animation: dupSlideIn .18s ease;
                    position: fixed;
                    top: 50%; left: 50%;
                    transform: translate(-50%, -50%);
                    z-index: 9001;
                }
                @keyframes dupSlideIn {
                    from { transform: translateY(-16px); opacity: 0; }
                    to   { transform: translateY(0);     opacity: 1; }
                }
                #dup-modal .dup-icon { font-size: 36px; margin-bottom: 10px; }
                #dup-modal h3 { margin: 0 0 6px; font-size: 16px; color: #1e293b; }
                #dup-modal p  { margin: 0 0 18px; font-size: 13px; color: #64748b; line-height: 1.55; }
                #dup-modal .dup-lead-card {
                    background: #f8fafc; border: 1px solid #e2e8f0;
                    border-radius: 8px; padding: 12px 14px; margin-bottom: 18px;
                    font-size: 13px; color: #334155;
                }
                #dup-modal .dup-lead-card strong { font-size: 14px; color: #0f172a; }
                #dup-modal .dup-lead-card .dup-meta { color: #64748b; font-size: 12px; margin-top: 3px; }
                #dup-modal .dup-actions { display: flex; gap: 10px; flex-wrap: wrap; }
                #dup-modal .dup-actions .btn-view-lead {
                    flex: 1; padding: 9px 14px; background: #6366f1; color: #fff;
                    border: none; border-radius: 7px; cursor: pointer; font-size: 13px;
                    font-weight: 600; text-decoration: none; display: flex;
                    align-items: center; justify-content: center; gap: 5px;
                }
                #dup-modal .dup-actions .btn-view-lead:hover { background: #4f46e5; }
                #dup-modal .dup-actions .btn-continue {
                    flex: 1; padding: 9px 14px; background: #fff; color: #475569;
                    border: 1px solid #cbd5e1; border-radius: 7px; cursor: pointer;
                    font-size: 13px; font-weight: 500;
                }
                #dup-modal .dup-actions .btn-continue:hover { background: #f1f5f9; }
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
                                <a href="${pageContext.request.contextPath}/admin/leads">Leads</a>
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
                                
                                <div class="detail-grid" style="display: flex; flex-direction: column; gap: 24px;">
                                 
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
 
                                 </div><!-- /detail-grid -->
                                </div><!-- /content -->

                        </div>
                </div>
                </div>
                
                <!-- Contractors Matching Modal -->
                <div class="modal-bg" id="mod-contractors">
                    <div class="modal" style="width: 98%; max-width: 98%;">
                        <div class="modal-hd" style="display: flex; align-items: center; justify-content: space-between; gap: 15px; width: 100%; box-sizing: border-box; flex-wrap: wrap;">
                            <div style="display: flex; align-items: center; gap: 12px; flex: 1; flex-wrap: wrap;">
                                <div class="modal-title" style="white-space: nowrap; margin-bottom: 0; font-size: 14px; font-weight: 700;">Ranked Contractor Results</div>
                                <div id="modal-header-details" style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap; flex: 1;"></div>
                            </div>
                            <div class="modal-x" onclick="Modal.close('mod-contractors')" style="margin-left: auto;">&#10005;</div>
                        </div>
                        <div class="modal-bd" id="contractors-body" style="max-height: 85vh; overflow-y: auto;">
                            <!-- Contractor list will be rendered here -->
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
                                    <option value="INTERESTED">&#128077; Interested</option>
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
                        <input type="text" id="el-mobile" class="form-input" onblur="checkMobileDuplicate()">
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
                        <label class="form-label">Local Area / Location</label>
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

                                el.innerHTML =
                                    '<table class="modern-table">'
                                    + '<thead><tr><th style="width: 50px; text-align: center;">Rank</th><th style="width: 80px;">Assign ID</th><th>Contractor Name</th><th style="width: 110px;">Assigned Date</th><th style="width: 160px;">Contractor Update</th><th style="width: 110px; text-align: center;">Action</th><th style="width: 110px;">Status</th></tr></thead>'
                                    + '<tbody>'
                                    + list.map(function (a) {

                                        var isRanked = a.priority === 1;
                                        var arrowBtnStyle = isRanked
                                            ? 'background: var(--primary); color: #fff; border: 1px solid var(--primary); font-weight: 900;'
                                            : 'background: transparent; color: var(--text-light); border: 1px solid var(--border);';

                                        var arrowBtn = '<button class="btn btn-xs" style="padding: 4px 6px !important; border-radius: 4px; display: inline-flex; align-items: center; justify-content: center; cursor: pointer; ' + arrowBtnStyle + '" onclick="toggleAssignmentPriority(' + a.id + ', ' + (a.priority || 0) + ')" title="Rank to Top">' +
                                            '<svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round"><path d="m18 15-6-6-6 6"/></svg>' +
                                            '</button>';

                                        var dateStr = a.createdAt ? a.createdAt.substring(0, 10) : '—';

                                        var updateHtml = '—';
                                        if (a.contractorAction) {
                                            if (a.contractorAction === 'SITE_FINAL') {
                                                updateHtml = '<span class="badge" style="background: rgba(16, 185, 129, 0.08); color: #10b981; border: 1px solid rgba(16, 185, 129, 0.2); font-size: 10px; font-weight: 600; padding: 2px 6px; line-height: 1;">SITE_FINAL</span>';
                                            } else {
                                                updateHtml = '<strong style="color: #4f46e5; font-size: 11.5px;">' + esc(a.contractorAction) + '</strong>';
                                            }
                                            if (a.contractorNote) {
                                                updateHtml += '<div class="muted xsmall text-truncate" style="max-width: 150px; margin-top: 2px;" title="' + esc(a.contractorNote) + '">' + esc(a.contractorNote) + '</div>';
                                            }
                                        }

                                        var chatUrl = (window.CONTEXT_PATH || '') + '/admin/contractors/' + a.contractorId + '?openChatAssignmentId=' + a.id + '&openChatLeadId=' + LEAD_ID;
                                        var chatBtn = a.assignmentStatus === 'ACCEPTED'
                                            ? '<a href="' + chatUrl + '" class="btn btn-xs btn-primary" style="text-decoration:none; display:inline-flex; align-items:center; justify-content:center;">Chat</a>'
                                            : '<a href="' + chatUrl + '" class="btn btn-xs btn-outline" style="text-decoration:none; display:inline-flex; align-items:center; justify-content:center; opacity: 0.5;">Chat</a>';

                                        var recallBtn = a.assignmentStatus === 'SENT'
                                            ? '<button class="btn btn-xs btn-outline" style="color: #ef4444; border-color: #fca5a5; margin-left: 4px;" onclick="recallAssignment(' + a.id + ')">Recall</button>'
                                            : '';

                                        var actionHtml = '<div style="display:flex; align-items:center; justify-content:center; gap:6px;">' + chatBtn + recallBtn + '</div>';

                                        var statusText = a.assignmentStatus || '';
                                        var stStyle = 'background:var(--border-light);color:var(--text-muted);border:1px solid var(--border)';

                                        if (a.assignmentStatus === 'ACCEPTED') {
                                            statusText = 'Accepted';
                                            stStyle = 'background:rgba(16, 185, 129, 0.08);color:#10b981;border:1px solid rgba(16, 185, 129, 0.2)';
                                        } else if (a.assignmentStatus === 'SENT' || a.assignmentStatus === 'SEND') {
                                            statusText = 'Sent';
                                            stStyle = 'background:rgba(245, 158, 11, 0.08);color:#d97706;border:1px solid rgba(245, 158, 11, 0.2)';
                                        } else if (a.assignmentStatus === 'EXPIRED') {
                                            statusText = 'Expired';
                                            stStyle = 'background:rgba(100, 116, 139, 0.08);color:#64748b;border:1px solid rgba(100, 116, 139, 0.2)';
                                        } else if (a.assignmentStatus === 'RECALLED') {
                                            if (a.contractorAction === 'UNASSIGNED') {
                                                statusText = 'Rejected';
                                                stStyle = 'background:rgba(239, 68, 68, 0.08);color:#ef4444;border:1px solid rgba(239, 68, 68, 0.2)';
                                            } else {
                                                statusText = 'Recalled';
                                                stStyle = 'background:rgba(100, 116, 139, 0.08);color:#64748b;border:1px solid rgba(100, 116, 139, 0.2)';
                                            }
                                        }

                                        return '<tr>'
                                            + '<td style="text-align: center;">' + arrowBtn + '</td>'
                                            + '<td><span class="muted small">#' + a.id + '</span></td>'
                                            + '<td class="fw"><a href="' + (window.CONTEXT_PATH || '') + '/admin/contractors/' + a.contractorId + '" style="text-decoration:none; color:inherit;" class="fw-semibold text-primary">' + esc(a.contractorName || '???') + '</a></td>'
                                            + '<td><span class="text-muted">' + dateStr + '</span></td>'
                                            + '<td>' + updateHtml + '</td>'
                                            + '<td style="text-align: center;">' + actionHtml + '</td>'
                                            + '<td><span class="badge" style="font-size: 11px; ' + stStyle + '">' + statusText + '</span></td>'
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

                    function toggleAssignmentPriority(assignmentId, currentPriority) {
                        var newPriority = currentPriority === 1 ? 0 : 1;
                        API.put('/api/admin/leads/assignments/' + assignmentId + '/priority', { priority: newPriority })
                            .then(function () {
                                Toast.ok('Priority rank updated!');
                                loadAssignments();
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
                        { label: 'Local Area / Location', val: l.area, icon: '📍' },
                        { label: 'Follow-up Date', val: l.followUpDate, icon: '📅' },
                        { label: 'Assigned To', val: l.assignedEmployeeName || 'Not assigned', icon: '👤' },
                        { label: 'Source', val: l.source || 'Manual', icon: '📢' },
                        { 
                            label: 'Assignment Status', 
                            val: l.assignmentStatus === 'ACCEPTED' 
                                ? '<span class="badge" style="background:#dcfce7;color:#166534;font-size:11px;font-weight:600;">Accepted</span>' 
                                : '<span class="badge" style="background:#f1f5f9;color:#475569;font-size:11px;font-weight:600;">Not Accepted</span>', 
                            isHtml: true,
                            icon: '📋' 
                        },
                        { label: 'Work Area (Sq. ft)', val: l.workArea, icon: '📐' },
                        { label: 'Work Month/Year', val: l.workDate, icon: '📅' },
                        { label: 'Created By', val: l.createdBy, icon: '✍️' },
                        { label: 'Created At', val: fmtDT(l.createdAt), icon: '🕒' },
                        { label: 'Updated At', val: fmtDT(l.updatedAt), icon: '🔄' },
                        { label: 'Finalized Contractor', val: (l.finalizedContractorName && l.finalizedContractorName !== '—') ? l.finalizedContractorName : 'Not Finalized yet', icon: '🏆' }
                    ];

                    document.getElementById('info-list').innerHTML = items.map(function (item) {
                        var valHtml = item.isHtml ? item.val : esc(item.val || '—');
                        return '<div class="info-card-item">'
                            + '  <div class="info-card-label">' + item.icon + ' ' + esc(item.label) + '</div>'
                            + '  <div class="info-card-value">' + valHtml + '</div>'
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

                /* ── Matching Contractors Popup ── */
                var matchActiveLeadId = null;
                var matchCurrentLead = null;
                var matchCurrentContractors = [];
                var matchAssignedContractorIds = [];
                var matchViewMode = 'grid';

                function fmtDateShort(dateStr) {
                    if (!dateStr) return '';
                    const date = new Date(dateStr);
                    const d = date.getDate();
                    const m = date.getMonth() + 1;
                    const y = date.getFullYear().toString().substr(-2);
                    return (d < 10 ? '0' + d : d) + '/' + (m < 10 ? '0' + m : m) + '/' + y;
                }

                function openContractorsModal() {
                    runMatching(LEAD_ID);
                }

                function runMatching(leadId) {
                    matchActiveLeadId = leadId;
                    var body = document.getElementById('contractors-body');
                    body.innerHTML = '<div class="spin-wrap"><div class="spin"></div>&nbsp; Running Algorithms...</div>';
                    Modal.open('mod-contractors');

                    Promise.all([
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId),
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/contractors'),
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/assignments')
                    ]).then(function (responses) {
                        matchCurrentLead = responses[0].data;
                        matchCurrentContractors = responses[1].data || [];
                        var assignments = responses[2].data || [];
                        matchAssignedContractorIds = assignments.map(function(a) { return a.contractorId; });

                        if (matchCurrentContractors.length === 0) {
                            body.innerHTML = '<div style="padding:60px;text-align:center" class="muted">No matching contractors in ' + esc(matchCurrentLead.district || 'this area') + '</div>';
                            return;
                        }

                        const headerDetails = document.getElementById('modal-header-details');
                        if (headerDetails) {
                            headerDetails.innerHTML =
                                '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-left: 8px; border-left: 1px solid #e2e8f0; padding-left: 8px;">'
                                    + '<span style="font-size: 11.5px; color: #64748b; font-weight: 500;">Lead:</span>'
                                    + '<strong style="font-size: 12.5px; color: #0f172a;">' + esc(matchCurrentLead.customerName) + '</strong>'
                                    + '<span class="badge b-HOT" style="font-size: 9.5px; font-weight: 600; padding: 1.5px 5px; border-radius: 4px; line-height: 1;">' + esc(matchCurrentLead.district) + '</span>'
                                + '</div>'
                                + '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; font-size: 10.5px; color: #475569; margin-left: 4px;">'
                                    + '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Mobile">📞 <strong>' + esc(matchCurrentLead.mobile || '—') + '</strong></span>'
                                    + '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Work">🏗️ <span>' + esc(matchCurrentLead.constructionWork || '—') + '</span></span>'
                                    + '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Area">📐 <span>' + esc(matchCurrentLead.workArea ? matchCurrentLead.workArea + ' Sq. ft' : '— Sq. ft') + '</span></span>'
                                    + '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Budget">💰 <strong>' + esc(matchCurrentLead.budget || '—') + '</strong></span>'
                                + '</div>'
                                + '<div class="badge b-WARM" id="contractor-count-badge" style="font-weight: 600; padding: 2px 6px; border-radius: 4px; font-size: 10px; line-height: 1; margin-left: 6px;">' + matchCurrentContractors.length + ' Found</div>';
                        }

                        var html = '<div style="display: flex; align-items: center; gap: 10px; margin-bottom: 12px; width: 100%;">'
                            + '<div style="flex: 1; position: relative;">'
                                + '<input type="text" id="contractor-search" placeholder="Search contractor name, firm, package, score..." oninput="matchFilterContractors()" '
                                       + 'style="width: 100%; height: 34px; padding: 6px 12px 6px 32px; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 12.5px; outline: none; transition: border-color 0.2s; box-sizing: border-box;">'
                                + '<svg style="position: absolute; left: 10px; top: 9px; color: #94a3b8;" xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>'
                            + '</div>'
                            + '<div style="display: flex; align-items: center; background: #f1f5f9; padding: 2px; border-radius: 8px; border: 1px solid #e2e8f0; height: 34px; box-sizing: border-box; flex-shrink: 0;">'
                                + '<button class="match-view-btn ' + (matchViewMode === 'grid' ? 'active' : '') + '" data-mode="grid" onclick="matchSetViewMode(\'grid\')" title="Compact Grid View">'
                                    + '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="display:block; margin:0;"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>'
                                    + '<span style="font-size:11px; font-weight:600;">Grid</span>'
                                + '</button>'
                                + '<button class="match-view-btn ' + (matchViewMode === 'list' ? 'active' : '') + '" data-mode="list" onclick="matchSetViewMode(\'list\')" title="Dense List View">'
                                    + '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="display:block; margin:0;"><line x1="8" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="8" y1="18" x2="21" y2="18"/><line x1="3" y1="6" x2="3.01" y2="6"/><line x1="3" y1="12" x2="3.01" y2="12"/><line x1="3" y1="18" x2="3.01" y2="18"/></svg>'
                                    + '<span style="font-size:11px; font-weight:600;">List</span>'
                                + '</button>'
                            + '</div>'
                        + '</div>'
                        + '<div id="contractors-display-container"></div>';

                        body.innerHTML = html;
                        matchFilterContractors();
                    }).catch(function (e) {
                        body.innerHTML = '<div class="muted text-center" style="padding:20px">Failed to load: ' + esc(e.message) + '</div>';
                    });
                }

                function matchSetViewMode(mode) {
                    matchViewMode = mode;
                    document.querySelectorAll('.match-view-btn').forEach(function (btn) {
                        if (btn.getAttribute('data-mode') === mode) {
                            btn.classList.add('active');
                        } else {
                            btn.classList.remove('active');
                        }
                    });
                    matchFilterContractors();
                }

                function matchFilterContractors() {
                    var searchEl = document.getElementById('contractor-search');
                    var query = searchEl ? (searchEl.value || '').toLowerCase().trim() : '';
                    var filtered = matchCurrentContractors;

                    if (query) {
                        filtered = matchCurrentContractors.filter(function (c) {
                            return (c.contractorName && c.contractorName.toLowerCase().includes(query)) ||
                                   (c.firmName && c.firmName.toLowerCase().includes(query)) ||
                                   (c.packageName && c.packageName.toLowerCase().includes(query)) ||
                                   (c.matchScore && c.matchScore.toString().includes(query)) ||
                                   (c.grade && c.grade.toString().includes(query));
                        });
                        var badge = document.getElementById('contractor-count-badge');
                        if (badge) badge.textContent = filtered.length + ' / ' + matchCurrentContractors.length + ' Filtered';
                    } else {
                        var badge = document.getElementById('contractor-count-badge');
                        if (badge) badge.textContent = matchCurrentContractors.length + ' Found';
                    }

                    matchRenderResults(filtered);
                }

                function matchRenderResults(list) {
                    if (matchViewMode === 'grid') {
                        matchRenderGrid(list);
                    } else {
                        matchRenderList(list);
                    }
                }

                function matchRenderGrid(list) {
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
                        var isSent = matchAssignedContractorIds.includes(c.id);
                        var btnText = isSent ? 'Send Again' : 'Send';
                        var btnClass = isSent ? 'btn btn-outline btn-xs' : 'btn btn-primary btn-xs';
                        var origIndex = matchCurrentContractors.findIndex(function(item) { return item.id === c.id; });
                        var displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);

                        return '<div class="match-grid-card">'
                            + '<div class="flex-between" style="align-items: flex-start; width: 100%;">'
                              + '<div style="width: 100%;">'
                                + '<div class="fw" style="font-size: 12.5px; display: flex; align-items: center; gap: 5px; flex-wrap: wrap;">'
                                  + '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (c.packageColor || '#cbd5e1') + '; flex-shrink:0;"></span>'
                                  + '<span style="word-break: break-word; color:#1e293b; font-weight:600;" title="' + esc(c.contractorName) + '">' + displayNum + '. ' + esc(c.contractorName || 'Unknown') + '</span>'
                                  + (isSent ? '<span class="badge" style="background:#fee2e2;color:#991b1b;font-size:9.5px;padding:1px 4px;margin-left:auto;flex-shrink:0; line-height: 1;">Sent</span>' : '')
                                + '</div>'
                                + '<div class="muted small" style="font-size: 11px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-top: 1px;" title="' + esc(c.firmName) + '">' + esc(c.firmName || '—') + '</div>'
                                + '<div class="muted small" style="font-size: 10px; color: #64748b; margin-top: 1px;">' + esc(c.packageName || 'Basic') + (c.subscriptionExpiry ? ' &middot; Exp ' + fmtDateShort(c.subscriptionExpiry) : '') + '</div>'
                                + '<div class="small mt-1" style="font-size: 11px; color: #4b5563; padding-top: 4px; border-top: 1px dashed #f1f5f9; margin-top: 4px;">'
                                  + 'Score: <strong style="color:#4f46e5;">' + (c.matchScore || 0) + '%</strong>'
                                  + ' &middot; ' + stars
                                  + '<br>'
                                  + 'Dist: <strong>' + (c.distanceKm ? c.distanceKm + ' km' : '0 km') + '</strong>'
                                  + ' &middot; Sent: <strong>' + (c.totalLeadsSent || 0) + '</strong> (H' + (c.hotLeadsSent || 0) + ' W' + (c.warmLeadsSent || 0) + ' C' + (c.coldLeadsSent || 0) + ' I' + (c.totalInterestedLeads || 0) + ')'
                                  + ' &middot; Accepted: <strong>' + (c.totalLeadsAccepted || 0) + '</strong>'
                                + '</div>'
                              + '</div>'
                            + '</div>'
                            + '<div style="margin-top: 6px;">'
                              + '<button onclick="assignContractor(' + c.id + ')" class="' + btnClass + '" style="padding: 3px 8px; font-size: 10.5px; width: 100%; justify-content: center; height: 26px; line-height: 1;">' + btnText + '</button>'
                            + '</div>'
                        + '</div>';
                    }).join('');
                    html += '</div>';
                    container.innerHTML = html;
                }

                function matchRenderList(list) {
                    const container = document.getElementById('contractors-display-container');
                    if (!list || list.length === 0) {
                        container.innerHTML = '<div style="padding: 40px; text-align: center;" class="muted">No matching contractors found for current search.</div>';
                        return;
                    }

                    var html = '<div class="match-dense-tbl" style="max-height: calc(85vh - 200px); overflow-y: auto; border: 1px solid #e2e8f0; border-radius: 8px;">'
                        + '<table style="width:100%; border-collapse:collapse; font-size:12px;">'
                        + '<thead>'
                            + '<tr style="background:#f8fafc; border-bottom:1px solid #e2e8f0; position:sticky; top:0; z-index:5; box-shadow: inset 0 -1px 0 #e2e8f0;">'
                                + '<th style="padding:6px 8px; text-align:left; width:35px;">#</th>'
                                + '<th style="padding:6px 8px; text-align:left;">Contractor &amp; Firm</th>'
                                + '<th style="padding:6px 8px; text-align:left; width:100px;">Package</th>'
                                + '<th style="padding:6px 8px; text-align:center; width:90px;">Match Score</th>'
                                + '<th style="padding:6px 8px; text-align:center; width:90px;">Rating</th>'
                                + '<th style="padding:6px 8px; text-align:center; width:80px;">Distance</th>'
                                + '<th style="padding:6px 8px; text-align:center; width:65px;">Leads</th>'
                                + '<th style="padding:6px 8px; text-align:center; width:75px;">Status</th>'
                                + '<th style="padding:6px 8px; text-align:center; width:85px;">Action</th>'
                            + '</tr>'
                        + '</thead>'
                        + '<tbody>';

                    for (var i = 0; i < list.length; i++) {
                        var c = list[i];
                        var stars = '';
                        for (var j = 1; j <= 5; j++) {
                            stars += '<span style="color:' + (j <= c.grade ? '#f59e0b' : '#d1d5db') + '; font-size:10.5px;">★</span>';
                        }
                        var isSent = matchAssignedContractorIds.includes(c.id);
                        var btnText = isSent ? 'Send Again' : 'Send';
                        var btnClass = isSent ? 'btn btn-outline btn-xs' : 'btn btn-primary btn-xs';
                        var origIndex = matchCurrentContractors.findIndex(function(item) { return item.id === c.id; });
                        var displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);
                        var rowBg = isSent ? 'rgba(239, 246, 255, 0.25)' : '#ffffff';

                        html += '<tr style="background:' + rowBg + ';">'
                            + '<td style="padding:6px 8px; font-weight:600; color:#64748b;">' + displayNum + '</td>'
                            + '<td style="padding:6px 8px;">'
                                + '<div style="display:flex; align-items:center; gap:6px; font-weight:600; color:#1e293b;">'
                                    + '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (c.packageColor || '#cbd5e1') + '; flex-shrink:0;"></span>'
                                    + '<span>' + esc(c.contractorName || 'Unknown') + '</span>'
                                + '</div>'
                                + (c.firmName ? '<div class="muted" style="font-size:10.5px; padding-left:13px; color:#64748b;">' + esc(c.firmName) + '</div>' : '')
                            + '</td>'
                            + '<td style="padding:6px 8px;">'
                                + '<div style="font-weight:500; color:#475569;">' + esc(c.packageName || 'Basic') + '</div>'
                                + (c.subscriptionExpiry ? '<div class="muted" style="font-size:9.5px; color:#94a3b8;">Exp: ' + fmtDateShort(c.subscriptionExpiry) + '</div>' : '')
                            + '</td>'
                            + '<td style="padding:6px 8px; text-align:center; font-weight:700; color:#4f46e5; font-size:12.5px;">' + (c.matchScore || 0) + '%</td>'
                            + '<td style="padding:6px 8px; text-align:center; white-space:nowrap;">' + stars + '</td>'
                            + '<td style="padding:6px 8px; text-align:center; font-weight:500; color:#334155;">' + (c.distanceKm ? c.distanceKm + ' km' : '0 km') + '</td>'
                            + '<td style="padding:6px 8px; text-align:center; font-weight:500; color:#64748b; font-size:11px; white-space:nowrap;">' + (c.totalLeadsSent || 0) + ' (H' + (c.hotLeadsSent || 0) + ' W' + (c.warmLeadsSent || 0) + ' C' + (c.coldLeadsSent || 0) + ' I' + (c.totalInterestedLeads || 0) + ')<br>Acc: ' + (c.totalLeadsAccepted || 0) + '</td>'
                            + '<td style="padding:6px 8px; text-align:center;">'
                                + (isSent ? '<span class="badge" style="background:#fee2e2; color:#991b1b; font-size:9px; padding:1px 4px; border-radius:4px; line-height: 1;">Sent</span>' : '<span class="badge" style="background:#f1f5f9; color:#64748b; font-size:9px; padding:1px 4px; border-radius:4px; line-height: 1;">Pending</span>')
                            + '</td>'
                            + '<td style="padding:6px 8px; text-align:center;">'
                                + '<button onclick="assignContractor(' + c.id + ')" class="' + btnClass + '" style="padding: 2px 6px; font-size: 10px; width: 100%; height: 22px; justify-content: center; line-height: 1; margin-bottom:0;">' + btnText + '</button>'
                            + '</td>'
                        + '</tr>';
                    }

                    html += '</tbody></table></div>';
                    container.innerHTML = html;
                }

                function assignContractor(cid) {
                    API.post('/api/admin/leads/' + LEAD_ID + '/assign', {
                        contractorIds: [cid],
                        note: 'Assigned via Lead Detail'
                    })
                    .then(function () {
                        Toast.ok('Lead assigned successfully!');
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + LEAD_ID + '/assignments')
                            .then(function (r) {
                                var assignments = r.data || [];
                                matchAssignedContractorIds = assignments.map(function(a) { return a.contractorId; });
                                matchFilterContractors();
                                loadAssignments();
                            });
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
                        clearFollowUpDate: !document.getElementById('sp-followup').value,
                        assignmentStatus: document.getElementById('sp-assign-status').value || null,
                        workArea: document.getElementById('sp-work-area').value || null,
                        workDate: document.getElementById('sp-work-date').value || null
                    }).then(function () {
                        Toast.ok('Status updated!');
                        Modal.close('mod-status');
                        setTimeout(function() { location.reload(); }, 800);
                    }).catch(function (e) { Toast.err(e.message); });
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

                    // ── Duplicate-mobile popup helpers ──
                    function checkMobileDuplicate() {
                        var mob = (document.getElementById('el-mobile').value || '').trim();
                        var excludeId = (typeof LEAD_ID !== 'undefined') ? LEAD_ID : null;
                        if (!mob || mob.length !== 10 || !/^\d+$/.test(mob)) return;
                        var url = (window.CONTEXT_PATH || '') + '/api/admin/leads/check-mobile?mobile=' + encodeURIComponent(mob)
                            + (excludeId ? '&excludeId=' + excludeId : '');
                        fetch(url, { credentials: 'same-origin' })
                            .then(function(res) { return res.json(); })
                            .then(function(res) {
                                if (res && res.message === 'duplicate' && res.data) {
                                    var d = res.data;
                                    document.getElementById('dup-lead-name').textContent = d.name || '\u2014';
                                    document.getElementById('dup-lead-meta').textContent =
                                        'District: ' + (d.district || '\u2014') + '  |  Status: ' + (d.status || '\u2014') + '  |  Mobile: ' + d.mobile;
                                    document.getElementById('dup-view-btn').href =
                                        (window.CONTEXT_PATH || '') + '/admin/leads/' + d.id;
                                    document.getElementById('dup-modal-overlay').classList.add('open');
                                }
                            }).catch(function() {});
                    }

                    function dismissDupModal() {
                        document.getElementById('dup-modal-overlay').classList.remove('open');
                    }

                    // Close on backdrop click
                    document.getElementById('dup-modal-overlay').addEventListener('click', function(e) {
                        if (e.target === this) dismissDupModal();
                    });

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

        <!-- Duplicate Mobile Warning Modal (top-level for correct fixed positioning) -->
        <div id="dup-modal-overlay">
            <div id="dup-modal">
                <div class="dup-icon">&#9888;&#65039;</div>
                <h3>Mobile Number Already Registered</h3>
                <p>This mobile number is already linked to another lead. View that lead or continue updating this one.</p>
                <div class="dup-lead-card">
                    <strong id="dup-lead-name">&mdash;</strong>
                    <div class="dup-meta" id="dup-lead-meta">&mdash;</div>
                </div>
                <div class="dup-actions">
                    <a id="dup-view-btn" href="#" target="_blank" class="btn-view-lead">&#128065; View Existing Lead</a>
                    <button class="btn-continue" onclick="dismissDupModal()">Continue Anyway</button>
                </div>
            </div>
        </div>
    </body>

    </html>