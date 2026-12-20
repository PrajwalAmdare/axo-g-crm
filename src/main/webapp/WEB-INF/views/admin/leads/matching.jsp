<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jsp" %>
    <title>Smart Matching Engine — AXO-G CRM</title>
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
                    <a href="${pageContext.request.contextPath}/admin/leads">Leads</a>
                    <span class="sep">/</span>
                    <span>Smart Matching Engine</span>
                </div>

                <div class="flex-between mb-3" style="align-items: center;">
                    <div style="display: flex; align-items: center; gap: 12px;">
                        <h2 class="page-title" style="margin-bottom: 0;">Smart Matching Engine</h2>
                        <button class="btn btn-outline btn-xs" onclick="loadLeadQueue()" style="height: 28px; padding: 4px 10px; font-size: 11px; margin-bottom: 0;">Refresh</button>
                    </div>
                    <div class="muted small">Real-time ranking algorithm active</div>
                </div>

                <div class="card">
                    <div class="card-body" style="padding: 0">
                        <!-- Compact Filter Panel -->
                        <div class="filter-panel">
                            <!-- Search -->
                            <div class="filter-item" style="flex: 1; min-width: 200px;">
                                <input type="text" id="filter-search" class="form-input" placeholder="Search name, mobile, area..." style="font-size: 13px; height: 34px; padding: 6px 12px; margin-bottom: 0;">
                            </div>
                            
                            <!-- Status Tabs -->
                            <div class="filter-tabs">
                                <button type="button" class="tab-btn active" data-status="ALL" onclick="setStatusTab('ALL')">
                                    All <span class="badge-count" id="count-all">0</span>
                                </button>
                                <button type="button" class="tab-btn" data-status="HOT" onclick="setStatusTab('HOT')">
                                    Hot <span class="badge-count" id="count-hot">0</span>
                                </button>
                                <button type="button" class="tab-btn" data-status="WARM" onclick="setStatusTab('WARM')">
                                    Warm <span class="badge-count" id="count-warm">0</span>
                                </button>
                                <button type="button" class="tab-btn" data-status="INTERESTED" onclick="setStatusTab('INTERESTED')">
                                    Interested <span class="badge-count" id="count-interested">0</span>
                                </button>
                            </div>
                            
                            <!-- State Selector -->
                            <div class="filter-item">
                                <select id="filter-state" class="form-input" onchange="onFilterStateChange()" style="font-size: 12.5px; height: 34px; padding: 4px 8px; width: 140px; cursor: pointer; margin-bottom: 0;">
                                    <option value="">All States</option>
                                </select>
                            </div>
                            
                            <!-- District Selector -->
                            <div class="filter-item">
                                <select id="filter-district" class="form-input" onchange="applyFilters()" style="font-size: 12.5px; height: 34px; padding: 4px 8px; width: 150px; cursor: pointer; margin-bottom: 0;">
                                    <option value="">All Districts</option>
                                </select>
                            </div>
                            
                            <!-- Date Range -->
                            <div class="filter-item" style="font-size: 12px; color: #64748b;">
                                <span>Date:</span>
                                <input type="date" id="filter-date-from" class="form-input" onchange="applyFilters()" style="font-size: 12px; height: 34px; padding: 4px 8px; width: 130px; margin-bottom: 0;">
                                <span>to</span>
                                <input type="date" id="filter-date-to" class="form-input" onchange="applyFilters()" style="font-size: 12px; height: 34px; padding: 4px 8px; width: 130px; margin-bottom: 0;">
                            </div>

                            <!-- Clear Button -->
                            <button type="button" class="btn btn-outline btn-xs" onclick="resetFilters()" style="height: 34px; padding: 6px 10px; font-size: 12px; display: inline-flex; align-items: center; justify-content: center;">Reset</button>
                        </div>

                        <!-- Leads Queue List -->
                        <div id="lead-queue">
                            <div class="spin-wrap"><div class="spin"></div></div>
                        </div>
                        <div class="pagination" id="pg-bar" style="display:none; margin-top: 10px;">
                            <div class="pg-info" id="pg-info" style="font-size: 13px; color: #64748b;"></div>
                            <button class="pg-btn" id="pg-prev" style="padding: 4px 10px;">&#8592;</button>
                            <div id="pg-nums" style="display:flex;gap:4px"></div>
                            <button class="pg-btn" id="pg-next" style="padding: 4px 10px;">&#8594;</button>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </div>

    <!-- Match Results Modal -->
    <div class="modal-bg" id="mod-results">
        <div class="modal" style="width: 98%; max-width: 98%;">
            <div class="modal-hd" style="display: flex; align-items: center; justify-content: space-between; gap: 15px; width: 100%; box-sizing: border-box; flex-wrap: wrap;">
                <div style="display: flex; align-items: center; gap: 12px; flex: 1; flex-wrap: wrap;">
                    <div class="modal-title" style="white-space: nowrap; margin-bottom: 0; font-size: 14px; font-weight: 700;">Ranked Contractor Results</div>
                    <div id="modal-header-details" style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap; flex: 1;"></div>
                </div>
                <div style="display: flex; align-items: center; gap: 8px; margin-left: auto; flex-shrink: 0;">
                    <button type="button" id="btn-match-edit-lead" class="btn btn-outline btn-xs" style="display: none; border-color: #4f46e5; color: #4f46e5; font-weight: 600; background: #eef2ff; padding: 4px 10px; font-size: 11.5px; border-radius: 6px; white-space: nowrap;" onclick="openMatchingEditFromResults()">&#9998; Edit Lead</button>
                    <div class="modal-x" onclick="closeMatchingResultsModal()">&#10005;</div>
                </div>
            </div>
            <div class="modal-bd" id="modal-results-body" style="max-height: 85vh; overflow-y: auto;">
                <!-- Results will be rendered here -->
            </div>
            <div class="modal-ft" style="display:flex; justify-content:space-between; align-items:center; gap:10px;">
                <button type="button" class="btn btn-primary" id="btn-match-next-lead" style="display:none;" onclick="openNextMatchingLead()">Next Lead &#8594;</button>
                <button class="btn btn-outline" onclick="closeMatchingResultsModal()" style="margin-left:auto;">Close</button>
            </div>
        </div>
    </div>

    <!-- Lead Detail Modal -->
    <div class="modal-bg" id="mod-lead-detail">
        <div class="modal" style="max-width: 600px;">
            <div class="modal-hd">
                <div class="modal-title">Lead Details</div>
                <div class="modal-x" onclick="Modal.close('mod-lead-detail')">&#10005;</div>
            </div>
            <div class="modal-bd" style="max-height: 70vh; overflow-y: auto; padding: 15px;">
                <table style="width: 100%; border-collapse: collapse; text-align: left;">
                    <tbody id="lead-detail-body">
                    </tbody>
                </table>
            </div>
            <div class="modal-ft" style="display:flex; justify-content: space-between; align-items:center; gap:10px; flex-wrap:wrap;">
                <div style="display:flex; align-items:center; gap:8px;">
                    <button type="button" id="btn-mod-lead-inline-edit" class="btn btn-primary" style="display:none;" onclick="openMatchingEditFromDetail()">&#9998; Edit Lead</button>
                    <button type="button" id="btn-mod-lead-full" class="btn btn-outline" style="display:none;" onclick="goToMatchingFullDetail()">Open Full Lead Page</button>
            <div class="modal-ft" style="display:flex; justify-content: space-between; align-items:center; gap:10px;">
                <div style="display:flex; gap:8px; align-items:center;">
                    <button type="button" id="btn-mod-lead-edit" class="btn btn-primary" style="display:none;" onclick="openLeadEditFromDetail()">Lead Edit</button>
                    <button type="button" id="btn-mod-lead-full" class="btn btn-outline" style="display:none;" onclick="goToMatchingFullDetail()">Open Full Page</button>
                </div>
                <button class="btn btn-outline" onclick="Modal.close('mod-lead-detail')" style="margin-left:auto;">Close</button>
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

    <!-- Edit Reminder & Note Modal -->
    <div class="modal-bg" id="mod-follow-up" data-static-backdrop="true">
        <div class="modal" style="max-width: 500px;">
            <div class="modal-hd">
                <div class="modal-title">Update Reminder & Note</div>
                <div class="modal-x" onclick="Modal.close('mod-follow-up')">&#10005;</div>
            </div>
            <form id="follow-up-form" onsubmit="saveFollowUp(event)">
                <div class="modal-bd">
                    <input type="hidden" id="edit-lead-id">
                    
                    <div class="form-row mb-2">
                        <label class="form-label">Reminder Date</label>
                        <input type="date" id="edit-follow-date" class="form-input">
                    </div>
                    
                    <div class="form-row mb-2">
                        <label class="form-label">Note</label>
                        <textarea id="edit-follow-note" class="form-input" rows="2" placeholder="Reason..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button type="button" class="btn btn-outline" onclick="Modal.close('mod-follow-up')">Close</button>
                    <button type="submit" class="btn btn-primary">Update Details</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Unified Inline Edit Lead & Status Modal (Smart Matching) -->
    <div class="modal-bg" id="mod-matching-edit-lead" data-static-backdrop="true" style="z-index: 1200;">
        <div class="modal" style="width: 96%; max-width: 980px;">
            <div class="modal-hd" style="display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap;">
                <div style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">
                    <div class="modal-title" style="margin-bottom: 0;">&#9998; Edit Lead &amp; Status</div>
                    <span id="me-last-edit-badge" class="badge" style="background: #e0e7ff; color: #3730a3; font-size: 11px; font-weight: 600; padding: 3px 9px; border-radius: 99px;">Last Edit: &#8212;</span>
                </div>
                <div class="modal-x" onclick="closeMatchingEditModal()">&#10005;</div>
            </div>
            <form id="matching-edit-form" onsubmit="submitMatchingLeadEdit(event)">
                <div class="modal-bd" style="max-height: 76vh; overflow-y: auto; padding: 14px 16px;">
                    <input type="hidden" id="me-lead-id">
                    <input type="hidden" id="me-lat">
                    <input type="hidden" id="me-lng">
                    <input type="hidden" id="me-assign-status">
                    <div id="me-loading-banner" style="display:none; padding: 8px 12px; margin-bottom: 10px; background: #eff6ff; border: 1px solid #bfdbfe; border-radius: 8px; color: #1d4ed8; font-size: 12px; font-weight: 600;">
                        Loading latest lead details...
                    </div>
                    <div class="me-layout">
                        <div class="me-panel">
                            <div class="me-panel-title">&#128203; Lead Details</div>
                            <div class="me-grid-3">
                                <div class="form-row">
                                    <label class="form-label req">Customer Name</label>
                                    <input type="text" id="me-name" class="form-input" required placeholder="Customer full name">
                                </div>
                                <div class="form-row">
                                    <label class="form-label req">Mobile</label>
                                    <input type="text" id="me-mobile" class="form-input" maxlength="10" required placeholder="10-digit mobile">
                                </div>
                                <div class="form-row">
                                    <label class="form-label">Alt Mobile</label>
                                    <input type="text" id="me-alt-mobile" class="form-input" maxlength="15" placeholder="Optional">
                                </div>
                            </div>
                            <div class="me-grid-3">
                                <div class="form-row">
                                    <label class="form-label req">Construction Work</label>
                                    <input type="text" id="me-work" class="form-input" required placeholder="e.g. Residential">
                                </div>
                                <div class="form-row">
                                    <label class="form-label">Budget</label>
                                    <input type="text" id="me-budget" class="form-input" placeholder="e.g. 20 Lakhs">
                                </div>
                                <div class="form-row">
                                    <label class="form-label">Source</label>
                                    <input type="text" id="me-source" class="form-input" placeholder="e.g. Website, Walk-in">
                                </div>
                            </div>
                            <div class="me-grid-3">
                                <div class="form-row">
                                    <label class="form-label req">State</label>
                                    <select id="me-state" class="form-input" required onchange="onMatchingEditStateChange()">
                                        <option value="">Select state</option>
                                    </select>
                                </div>
                                <div class="form-row">
                                    <label class="form-label req">District</label>
                                    <select id="me-district" class="form-input" required>
                                        <option value="">Select district</option>
                                    </select>
                                </div>
                                <div class="form-row">
                                    <label class="form-label req">Pincode</label>
                                    <input type="text" id="me-pincode" class="form-input" maxlength="6" required placeholder="6-digit pincode">
                                </div>
                            </div>
                            <div class="me-grid-2">
                                <div class="form-row" style="margin-bottom: 0;">
                                    <label class="form-label req">Address</label>
                                    <input type="text" id="me-address" class="form-input" required placeholder="Full address, plot/street...">
                                </div>
                                <div class="form-row" style="margin-bottom: 0;">
                                    <label class="form-label">Local Area (Search Map)</label>
                                    <div style="position: relative;">
                                        <input type="text" id="me-area" class="form-input" autocomplete="off" placeholder="Type locality to auto-pin...">
                                        <div id="me-area-suggestions" class="me-suggestions-box"></div>
                                    </div>
                                    <div id="me-coord-badge" style="font-size: 10.5px; color: #64748b; margin-top: 3px;"></div>
                                </div>
                            </div>
                        </div>

                        <div class="me-panel me-panel-status">
                            <div class="me-panel-title">&#9889; Status &amp; Work Tracking</div>
                            <div class="me-grid-2">
                                <div class="form-row">
                                    <label class="form-label req">Lead Status</label>
                                    <select id="me-status" class="form-input" style="font-weight: 600;" required>
                                        <option value="HOT">&#128293; Hot</option>
                                        <option value="WARM">&#127777; Warm</option>
                                        <option value="INTERESTED">&#128077; Interested</option>
                                        <option value="COLD">&#10052; Cold</option>
                                        <option value="PENDING">&#9203; Pending</option>
                                        <option value="POSTPONED">&#9208; Postponed</option>
                                        <option value="NOT_INTERESTED">&#128683; Not Interested</option>
                                        <option value="CANCELLED">&#128683; Cancelled</option>
                                        <option value="WORK_STARTED">&#128119; Work Started</option>
                                        <option value="SITE_FINAL">&#127959; Site Final</option>
                                    </select>
                                </div>
                                <div class="form-row">
                                    <label class="form-label">Follow-up Reminder</label>
                                    <input type="date" id="me-followup" class="form-input">
                                </div>
                            </div>
                            <div class="me-grid-2">
                                <div class="form-row">
                                    <label class="form-label">Work Area (Sq. ft)</label>
                                    <input type="text" id="me-work-area" class="form-input" placeholder="e.g. 1500">
                                </div>
                                <div class="form-row">
                                    <label class="form-label">Work Start Month / Year</label>
                                    <input type="text" id="me-work-date" class="form-input" placeholder="MM/YYYY">
                                </div>
                            </div>
                            <div id="me-existing-note-wrap" style="display:none; margin-bottom: 8px; padding: 7px 9px; background: #fffbeb; border: 1px solid #fde68a; border-radius: 6px; font-size: 11.5px; color: #78350f;">
                                <div style="font-weight: 700; font-size: 10.5px; text-transform: uppercase; letter-spacing: 0.3px; color: #b45309; margin-bottom: 2px;">Current Saved Note</div>
                                <div id="me-existing-note-text" style="white-space: pre-wrap; line-height: 1.35;"></div>
                            </div>
                            <div class="form-row" style="margin-bottom: 0;">
                                <label class="form-label">Add / Update Note</label>
                                <textarea id="me-note" class="form-input" rows="3" placeholder="Enter new note (leave blank to preserve existing note)..."></textarea>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="modal-ft" style="display: flex; justify-content: flex-end; gap: 10px;">
                    <button type="button" class="btn btn-outline" onclick="closeMatchingEditModal()">Cancel</button>
                    <button type="submit" id="btn-me-save" class="btn btn-primary">&#10003; Save Changes</button>
    <!-- Inline Lead Edit Modal (stay on Smart Matching while calling / assigning) -->
    <div class="modal-bg" id="mod-lead-edit" style="z-index: 250;">
        <div class="modal" style="width: 94%; max-width: 820px;">
            <div class="modal-hd" style="padding: 14px 20px;">
                <div>
                    <div class="modal-title" style="font-size: 15px; font-weight: 700;">Lead Edit</div>
                    <div style="font-size: 11px; color: #64748b; margin-top: 2px;">
                        Lead #<span id="me-lead-num">—</span> &bull; <span id="me-last-updated">Ready to edit</span>
                    </div>
                </div>
                <div class="modal-x" onclick="Modal.close('mod-lead-edit')">&#10005;</div>
            </div>
            <form id="matching-lead-edit-form" onsubmit="saveMatchingLeadEdit(event)">
                <div class="modal-bd" style="max-height: 75vh; overflow-y: auto; padding: 16px 20px;">
                    <input type="hidden" id="me-lead-id">
                    <input type="hidden" id="me-lat">
                    <input type="hidden" id="me-lng">

                    <div id="me-dup-warn" style="display:none; margin-bottom:10px; padding:8px 12px; border-radius:8px; background:#fef3c7; border:1px solid #f59e0b; color:#92400e; font-size:12px;"></div>

                    <div class="me-grid-3">
                        <div class="form-row">
                            <label class="form-label req">Customer Name</label>
                            <input type="text" id="me-name" class="form-input" placeholder="Customer name">
                        </div>
                        <div class="form-row">
                            <label class="form-label req">Mobile</label>
                            <input type="text" id="me-mobile" class="form-input" maxlength="10" placeholder="10-digit mobile" onblur="checkMatchingMobileDuplicate()">
                        </div>
                        <div class="form-row">
                            <label class="form-label">Alt Mobile</label>
                            <input type="text" id="me-alt-mobile" class="form-input" maxlength="10" placeholder="Alternative mobile">
                        </div>
                    </div>

                    <div class="me-grid-3">
                        <div class="form-row">
                            <label class="form-label req">Construction Work</label>
                            <input type="text" id="me-work" class="form-input" placeholder="e.g. Residential">
                        </div>
                        <div class="form-row">
                            <label class="form-label">Budget</label>
                            <input type="text" id="me-budget" class="form-input" placeholder="e.g. 20 Lakhs">
                        </div>
                        <div class="form-row">
                            <label class="form-label">Source</label>
                            <input type="text" id="me-source" class="form-input" placeholder="e.g. MANUAL">
                        </div>
                    </div>

                    <div class="me-grid-3">
                        <div class="form-row">
                            <label class="form-label req">State</label>
                            <select id="me-state" class="form-input" onchange="onMatchingEditStateChange()">
                                <option value="">Select state</option>
                            </select>
                        </div>
                        <div class="form-row">
                            <label class="form-label req">District</label>
                            <select id="me-district" class="form-input">
                                <option value="">Select state first</option>
                            </select>
                        </div>
                        <div class="form-row">
                            <label class="form-label">Pincode</label>
                            <input type="text" id="me-pincode" class="form-input" maxlength="6" placeholder="6-digit pincode">
                        </div>
                    </div>

                    <div class="me-grid-2">
                        <div class="form-row">
                            <label class="form-label req">Address</label>
                            <input type="text" id="me-address" class="form-input" placeholder="House/plot no, street...">
                        </div>
                        <div class="form-row">
                            <label class="form-label">Local Area (Search)</label>
                            <div style="position: relative;">
                                <input type="text" id="me-area" class="form-input" placeholder="Search area or locality..." autocomplete="off">
                                <div id="me-area-suggestions" class="suggestions-box"></div>
                            </div>
                            <div id="me-coords-info" style="font-size:10.5px; color:#64748b; margin-top:3px; display:none;"></div>
                        </div>
                    </div>

                    <div style="margin-top: 8px; padding-top: 10px; border-top: 1px dashed #cbd5e1;">
                        <div class="me-grid-4">
                            <div class="form-row">
                                <label class="form-label req">Lead Status</label>
                                <select id="me-status" class="form-input" style="font-weight: 600;">
                                    <option value="HOT">&#128293; Hot</option>
                                    <option value="WARM">&#127777; Warm</option>
                                    <option value="INTERESTED">&#128077; Interested</option>
                                    <option value="COLD">&#10052; Cold</option>
                                    <option value="PENDING">&#9203; Pending</option>
                                    <option value="POSTPONED">&#9208; Postponed</option>
                                    <option value="NOT_INTERESTED">&#128683; Not Interested</option>
                                    <option value="CANCELLED">&#128683; Cancelled</option>
                                    <option value="WORK_STARTED">&#128119; Work Started</option>
                                    <option value="SITE_FINAL">&#127959; Site Final</option>
                                </select>
                            </div>
                            <div class="form-row">
                                <label class="form-label">Follow-up Date</label>
                                <input type="date" id="me-followup" class="form-input">
                            </div>
                            <div class="form-row">
                                <label class="form-label">Work Area (Sq. ft)</label>
                                <input type="text" id="me-work-area" class="form-input" placeholder="e.g. 1500">
                            </div>
                            <div class="form-row">
                                <label class="form-label">Work Month/Year</label>
                                <input type="text" id="me-work-date" class="form-input" placeholder="MM/YYYY">
                            </div>
                        </div>
                        <div class="form-row" style="margin-bottom: 0;">
                            <label class="form-label">Status Note / Remarks</label>
                            <textarea id="me-note" class="form-input" rows="2" placeholder="Enter call remarks, customer requirements, or status note..."></textarea>
                        </div>
                    </div>
                </div>
                <div class="modal-ft" style="display:flex; justify-content: space-between; align-items:center; gap:10px;">
                    <span class="muted xsmall" style="font-size:11px;">Saves directly without leaving Smart Matching</span>
                    <div style="display:flex; gap:8px;">
                        <button type="button" class="btn btn-outline" onclick="Modal.close('mod-lead-edit')">Cancel</button>
                        <button type="submit" id="btn-me-save" class="btn btn-primary">Save Changes</button>
                    </div>
                </div>
            </form>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
    <script>
                // Fallback for API, Toast, Modal if admin.js fails to load
                if (typeof API === 'undefined') {
                    var API = (function () {
                        function token() { return sessionStorage.getItem('crm_token') || ''; }
                        function hdr() { return { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token() }; }
                        function go(url, opts) {
                            var finalUrl = url;
                            if (url.startsWith('/') && window.CONTEXT_PATH && !url.startsWith(window.CONTEXT_PATH + '/')) {
                                if (url !== window.CONTEXT_PATH) finalUrl = window.CONTEXT_PATH + url;
                            }
                            return fetch(finalUrl, opts).then(function (r) {
                                return r.json().then(function (d) {
                                    if (!r.ok || !d.success) throw new Error(d.error || d.message || 'Error');
                                    return d;
                                });
                            });
                        }
                        return {
                            get: function (u) { return go(u, { headers: hdr() }); },
                            post: function (u, b) { return go(u, { method: 'POST', headers: hdr(), body: JSON.stringify(b) }); },
                            put: function (u, b) { return go(u, { method: 'PUT', headers: hdr(), body: JSON.stringify(b) }); },
                            del: function (u) { return go(u, { method: 'DELETE', headers: hdr() }); }
                        };
                    })();
                }
                if (typeof Toast === 'undefined') {
                    var Toast = (function () {
                        var el;
                        function box() {
                            if (!el) { el = document.createElement('div'); el.id = 'toasts'; document.body.appendChild(el); }
                            return el;
                        }
                        function show(msg, cls, ms) {
                            var t = document.createElement('div');
                            t.className = 'toast ' + cls;
                            t.textContent = msg;
                            box().appendChild(t);
                            setTimeout(function () {
                                t.style.transition = 'opacity .3s';
                                t.style.opacity = '0';
                                setTimeout(function () { t.remove(); }, 300);
                            }, ms || 3500);
                        }
                        return {
                            ok: function (m) { show(m, 'toast-ok'); },
                            err: function (m) { show(m, 'toast-err'); },
                            warn: function (m) { show(m, 'toast-warn'); },
                            info: function (m) { show(m, 'toast-info'); }
                        };
                    })();
                }
                if (typeof Modal === 'undefined') {
                    var Modal = {
                        open: function (id) { var el = document.getElementById(id); if (el) el.classList.add('show'); },
                        close: function (id) { var el = document.getElementById(id); if (el) el.classList.remove('show'); }
                    };
                }
                
        function fmtDate(dateStr) {
            if (!dateStr) return '';
            const date = new Date(dateStr);
            const months = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
            return date.getDate() + ' ' + months[date.getMonth()] + ' ' + date.getFullYear();
        }

        let activeLeads = [];
        let pendingFocusLeadId = null;
        let nextMatchingLeadId = null;
        let currentStatusTab = 'ALL';
        let currentViewMode = 'grid'; // 'grid' or 'list'
        let S = { page: 0, size: 20 };
        let restoredFilters = { state: '', district: '' };
        let shouldRestoreScroll = false;
        let selectedDetailLeadId = null;

        function buildMatchingUrl() {
            const p = new URLSearchParams();
            if (S.page > 0) p.set('page', String(S.page + 1));
            if (currentStatusTab && currentStatusTab !== 'ALL') p.set('tab', currentStatusTab);
            const q = (document.getElementById('filter-search')?.value || '').trim();
            if (q) p.set('search', q);
            const st = document.getElementById('filter-state')?.value || restoredFilters.state || '';
            if (st) p.set('state', st);
            const dist = document.getElementById('filter-district')?.value || restoredFilters.district || '';
            if (dist) p.set('district', dist);
            const from = document.getElementById('filter-date-from')?.value || '';
            if (from) p.set('from', from);
            const to = document.getElementById('filter-date-to')?.value || '';
            if (to) p.set('to', to);
            const qs = p.toString();
            return window.location.pathname + (qs ? '?' + qs : '');
        }

        function syncMatchingUrl() {
            const url = buildMatchingUrl();
            try {
                window.history.replaceState(null, '', url);
                sessionStorage.setItem('matching_last_url', window.location.href);
            } catch (e) {}
        }

        function focusMatchingRow(leadId) {
            if (!leadId) return;
            const row = document.getElementById('matching-lead-row-' + leadId);
            if (!row) return;
            row.scrollIntoView({ behavior: 'smooth', block: 'center' });
            row.classList.remove('row-flash');
            void row.offsetWidth;
            row.classList.add('row-flash');
            setTimeout(function () { row.classList.remove('row-flash'); }, 5100);
        }

        function closeMatchingResultsModal() {
            Modal.close('mod-results');
            if (pendingFocusLeadId) {
                const targetId = pendingFocusLeadId;
                pendingFocusLeadId = null;
                setTimeout(function () { focusMatchingRow(targetId); }, 60);
            }
        }

        function openNextMatchingLead() {
            if (!nextMatchingLeadId) return;
            const targetId = nextMatchingLeadId;
            pendingFocusLeadId = targetId;
            focusMatchingRow(targetId);
            runMatching(targetId);
        }

        function highlightReturnedMatchingLead() {
            const lastId = sessionStorage.getItem('matching_last_lead_id');
            if (!lastId) return;
            sessionStorage.removeItem('matching_last_lead_id');
            let targetId = lastId;
            let assignedId = null;
            let prevIds = [];
            try {
                assignedId = sessionStorage.getItem('leads_last_assigned_id');
                const prevRaw = sessionStorage.getItem('matching_last_page_ids');
                sessionStorage.removeItem('matching_last_page_ids');
                if (prevRaw) prevIds = JSON.parse(prevRaw) || [];
            } catch (e) {}
            if (assignedId && String(assignedId) === String(lastId)) {
                sessionStorage.removeItem('leads_last_assigned_id');
                if (typeof resolveNextLeadTargetId === 'function') {
                    const resolved = resolveNextLeadTargetId(prevIds, lastId, activeLeads.map(x => String(x.id)));
                    if (resolved) targetId = resolved;
                }
            }
            const row = document.getElementById('matching-lead-row-' + targetId);
            if (row) {
                row.scrollIntoView({ behavior: 'smooth', block: 'center' });
                row.classList.remove('row-flash');
                void row.offsetWidth;
                row.classList.add('row-flash');
                setTimeout(function () { row.classList.remove('row-flash'); }, 5100);
            }
        }

        window.addEventListener('pageshow', function (e) {
            if (e.persisted && window._matchingPageReady) {
                const tbl = document.querySelector('#lead-queue .tbl-wrap');
                const savedScroll = tbl ? tbl.scrollTop : 0;
                loadLeadQueue(function () {
                    if (tbl) tbl.scrollTop = savedScroll;
                });
            }
        });

        document.addEventListener('DOMContentLoaded', function () {
            document.getElementById('nav-leads-matching').classList.add('active');
            if(document.getElementById('topbar-title')) document.getElementById('topbar-title').textContent = 'Matching Engine';

            // Restore page, status tab, and filters from URL params (or sessionStorage fallback)
            const params = new URLSearchParams(window.location.search);
            const hasUrlState = params.has('page') || params.has('tab') || params.has('status') ||
                params.has('search') || params.has('state') || params.has('district') ||
                params.has('from') || params.has('to');

            if (hasUrlState) {
                const pgParam = parseInt(params.get('page'), 10);
                S.page = (!isNaN(pgParam) && pgParam > 0) ? (pgParam - 1) : 0;
                const tabParam = (params.get('tab') || params.get('status') || 'ALL').toUpperCase();
                if (['ALL', 'HOT', 'WARM', 'INTERESTED'].includes(tabParam)) {
                    currentStatusTab = tabParam;
                }
                if (params.get('search')) document.getElementById('filter-search').value = params.get('search');
                if (params.get('from')) document.getElementById('filter-date-from').value = params.get('from');
                if (params.get('to')) document.getElementById('filter-date-to').value = params.get('to');
                restoredFilters.state = params.get('state') || '';
                restoredFilters.district = params.get('district') || '';
            } else {
                const savedRaw = sessionStorage.getItem('matching_state');
                if (savedRaw) {
                    try {
                        const saved = JSON.parse(savedRaw);
                        if (typeof saved.page === 'number') S.page = saved.page;
                        if (saved.tab) currentStatusTab = saved.tab;
                        if (saved.search) document.getElementById('filter-search').value = saved.search;
                        if (saved.from) document.getElementById('filter-date-from').value = saved.from;
                        if (saved.to) document.getElementById('filter-date-to').value = saved.to;
                        restoredFilters.state = saved.state || '';
                        restoredFilters.district = saved.district || '';
                        shouldRestoreScroll = true;
                    } catch (e) {}
                }
            }
            sessionStorage.removeItem('matching_state');
            if (sessionStorage.getItem('matching_scroll') || sessionStorage.getItem('matching_last_lead_id')) {
                shouldRestoreScroll = true;
            }

            // Activate restored status tab button
            document.querySelectorAll('.filter-tabs .tab-btn').forEach(btn => {
                btn.classList.toggle('active', btn.getAttribute('data-status') === currentStatusTab);
            });
            
            // Fetch states for filter dropdown (will restore state & district once loaded)
            loadStatesForFilter();
            if (typeof initWorkMonthPicker === 'function') {
                initWorkMonthPicker('me-work-date');
            }
            setupMatchingEditAreaAutocomplete();
            
            // Wire up debounced search input
            const searchInput = document.getElementById('filter-search');
            if (searchInput) {
                searchInput.addEventListener('input', debounce(function () {
                    applyFilters();
                }, 250));
            }
            
            loadLeadQueue();
            window._matchingPageReady = true;
        });

        function loadLeadQueue(onDone, opts) {
            opts = opts || {};
            syncMatchingUrl();
            const el = document.getElementById('lead-queue');
            const existingTbl = document.querySelector('#lead-queue .tbl-wrap');
            const prevTblScroll = existingTbl ? existingTbl.scrollTop : 0;
            const prevWinScroll = window.pageYOffset || document.documentElement.scrollTop || 0;
            if (!opts.preserveTable) {
                el.innerHTML = '<div class="spin-wrap"><div class="spin"></div></div>';
            }
            
            let statusQuery = '';
            if (currentStatusTab === 'ALL') statusQuery = 'HOT,WARM,INTERESTED';
            else statusQuery = currentStatusTab;
            
            const q = new URLSearchParams();
            q.append('status', statusQuery);
            q.append('page', S.page);
            q.append('size', S.size);
            
            const query = (document.getElementById('filter-search').value || '').trim();
            if (query) q.append('search', query);
            
            const stateVal = document.getElementById('filter-state').value || restoredFilters.state;
            if (stateVal) q.append('stateName', stateVal);
            
            const districtVal = document.getElementById('filter-district').value || restoredFilters.district;
            if (districtVal) q.append('district', districtVal);
            
            const dateFromVal = document.getElementById('filter-date-from').value;
            if (dateFromVal) q.append('fromDate', dateFromVal);
            
            const dateToVal = document.getElementById('filter-date-to').value;
            if (dateToVal) q.append('toDate', dateToVal);
            
            API.get((window.CONTEXT_PATH || '') + '/api/admin/leads?' + q.toString()).then(r => {
                if (r.data && r.data.totalPages > 0 && S.page >= r.data.totalPages) {
                    S.page = r.data.totalPages - 1;
                    syncMatchingUrl();
                    loadLeadQueue(onDone, opts);
                    return;
                }
                activeLeads = r.data.content || [];
                window.activeLeads = activeLeads;
                renderLeadsList(activeLeads);
                renderPagination(r.data);
                updateTabCounts();

                if (opts.preserveTable) {
                    const newTbl = document.querySelector('#lead-queue .tbl-wrap');
                    if (newTbl) newTbl.scrollTop = prevTblScroll;
                    if (prevWinScroll > 0) window.scrollTo(0, prevWinScroll);
                } else if (shouldRestoreScroll) {
                    const scroll = sessionStorage.getItem('matching_scroll');
                    const winScroll = sessionStorage.getItem('matching_win_scroll');
                    if (scroll || winScroll) {
                        setTimeout(function () {
                            const tblWrap = document.querySelector('#lead-queue .tbl-wrap');
                            if (tblWrap && scroll) tblWrap.scrollTop = parseInt(scroll, 10) || 0;
                            if (winScroll) window.scrollTo(0, parseInt(winScroll, 10) || 0);
                        }, 40);
                    }
                    sessionStorage.removeItem('matching_scroll');
                    sessionStorage.removeItem('matching_win_scroll');
                    shouldRestoreScroll = false;
                }
                highlightReturnedMatchingLead();
                if (typeof onDone === 'function') onDone();
            }).catch(err => {
                el.innerHTML = '<div class="muted text-center" style="padding:20px">Failed to load leads queue: ' + err.message + '</div>';
            });
        }

        function updateTabCounts() {
            API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/counts').then(r => {
                if (r.data) {
                    const allCount = (r.data.HOT || 0) + (r.data.WARM || 0) + (r.data.INTERESTED || 0);
                    const hotCount = r.data.HOT || 0;
                    const warmCount = r.data.WARM || 0;
                    const intCount = r.data.INTERESTED || 0;

                    document.getElementById('count-all').textContent = allCount;
                    document.getElementById('count-hot').textContent = hotCount;
                    document.getElementById('count-warm').textContent = warmCount;
                    document.getElementById('count-interested').textContent = intCount;
                }
            });
        }

        function setStatusTab(status) {
            currentStatusTab = status;
            document.querySelectorAll('.filter-tabs .tab-btn').forEach(btn => {
                if (btn.getAttribute('data-status') === status) {
                    btn.classList.add('active');
                } else {
                    btn.classList.remove('active');
                }
            });
            applyFilters();
        }

        function loadStatesForFilter() {
            API.get((window.CONTEXT_PATH || '') + '/api/location/states').then(r => {
                const sel = document.getElementById('filter-state');
                sel.innerHTML = '<option value="">All States</option>';
                if (r.data) {
                    r.data.forEach(s => {
                        const opt = document.createElement('option');
                        opt.value = s.stateName;
                        opt.textContent = s.stateName;
                        opt.setAttribute('data-id', s.stateId);
                        sel.appendChild(opt);
                    });
                }
                if (restoredFilters.state) {
                    sel.value = restoredFilters.state;
                    const opt = sel.options[sel.selectedIndex];
                    const stateId = opt ? opt.getAttribute('data-id') : null;
                    const targetDist = restoredFilters.district;
                    restoredFilters.state = '';
                    restoredFilters.district = '';
                    if (stateId) {
                        const dSel = document.getElementById('filter-district');
                        API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(dr => {
                            dSel.innerHTML = '<option value="">All Districts</option>';
                            if (dr.data) {
                                dr.data.forEach(d => {
                                    const dOpt = document.createElement('option');
                                    dOpt.value = d.districtName;
                                    dOpt.textContent = d.districtName;
                                    dSel.appendChild(dOpt);
                                });
                            }
                            if (targetDist) dSel.value = targetDist;
                        }).catch(() => {});
                    }
                }
            }).catch(err => {
                console.error("Failed to load states:", err);
            });
        }

        function onFilterStateChange() {
            restoredFilters.state = '';
            restoredFilters.district = '';
            const sel = document.getElementById('filter-state');
            const opt = sel.options[sel.selectedIndex];
            const stateId = opt ? opt.getAttribute('data-id') : null;
            const dSel = document.getElementById('filter-district');

            if (!stateId) {
                dSel.innerHTML = '<option value="">All Districts</option>';
                applyFilters();
                return;
            }

            dSel.innerHTML = '<option value="">Loading...</option>';
            API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(r => {
                dSel.innerHTML = '<option value="">All Districts</option>';
                if (r.data) {
                    r.data.forEach(d => {
                        const opt = document.createElement('option');
                        opt.value = d.districtName;
                        opt.textContent = d.districtName;
                        dSel.appendChild(opt);
                    });
                }
                applyFilters();
            }).catch(err => {
                console.error("Failed to load districts:", err);
                dSel.innerHTML = '<option value="">All Districts</option>';
                applyFilters();
            });
        }

        function applyFilters() {
            S.page = 0;
            loadLeadQueue();
        }

        function renderLeadsList(list) {
            const el = document.getElementById('lead-queue');
            if (activeLeads.length === 0) {
                el.innerHTML = '<div style="padding:40px;text-align:center" class="muted">No pending HOT or WARM leads needing assignment</div>';
                return;
            }
            if (!list || list.length === 0) {
                el.innerHTML = '<div style="padding:40px;text-align:center" class="muted">No matching leads found for the selected filters</div>';
                return;
            }
            
            let html = '<div class="tbl-wrap"><table><thead><tr><th>ID</th><th>Customer</th><th>Location</th><th>Work Details</th><th>Reminder and Contractor</th><th>Status</th><th>Action</th></tr></thead><tbody>';
            
            for (let i = 0; i < list.length; i++) {
                let l = list[i];
                let stCls = 'b-' + (l.status || 'PENDING');
                let stLbl = (typeof statusLabel === 'function') ? statusLabel(l.status || '') : (l.status || '—');
                
                html += '<tr id="matching-lead-row-' + l.id + '">' +
                    '<td><a href="javascript:void(0);" onclick="openLeadDetail(' + l.id + ')" title="View Details" style="font-weight: 500;">#' + l.id + '</a></td>' +
                    '<td>' +
                        '<div class="fw">' + esc(l.customerName) + '</div>' +
                        '<div class="xsmall" style="color: #4b5563; font-weight: 500; margin-top: 2px;">📞 ' + esc(l.mobile || '—') + (l.alternativeMobile ? ' / ' + esc(l.alternativeMobile) : '') + '</div>' +
                        '<div class="muted xsmall" style="margin-top: 1px;">By: ' + esc(l.createdBy || 'System') + ' &middot; Created: ' + fmtDate(l.createdAt) + '</div>' +
                        (l.assignedEmployeeName ? '<div class="muted xsmall" style="color: #6366f1; font-weight: 500; margin-top: 1px;">Agent: ' + esc(l.assignedEmployeeName) + '</div>' : '') +
                    '</td>' +
                    '<td>' +
                        '<div>' + esc(l.district) + (l.pincode ? ' (' + esc(l.pincode) + ')' : '') + (l.state ? ', ' + esc(l.state) : '') + '</div>' +
                        (l.address ? '<div class="muted xsmall lead-address" style="margin-top: 2px;" title="' + esc(l.address) + '">' + esc(l.address) + '</div>' : '') +
                    '</td>' +
                    '<td>' +
                        '<div class="fw">' + esc(l.constructionWork || '—') + '</div>' +
                        '<div class="muted xsmall" style="margin-top: 1px;">' + esc(l.workArea || '—') + ' Sq. ft &middot; ' + esc(l.workDate || '—') + ' &middot; ' + esc(l.budget || '—') + (l.workingPattern ? ' (' + esc(l.workingPattern) + ')' : '') + '</div>' +
                    '</td>' +
                    '<td>' +
                        '<div class="xsmall" style="color: #475569; display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">' +
                            '<span>📅 Sent: <strong>' + (l.lastSentAt ? fmtDT(l.lastSentAt) : '—') + '</strong> (Total: <span class="badge" style="background:#e0e7ff; color:#4338ca; font-size:9.5px; padding:0.5px 4px; border-radius:3px; font-weight:600;">' + (l.totalContractorsSent || 0) + '</span>)</span>' +
                            '<button class="btn btn-outline btn-xs" onclick="openHistoryModal(' + l.id + ', \'' + esc(l.customerName) + '\')" style="padding: 1px 4px !important; height: 18px; font-size: 9.5px !important; line-height: 1; margin-bottom: 0; display: inline-flex; align-items: center; gap: 3px;" title="View Follow-up History"><svg xmlns="http://www.w3.org/2000/svg" width="10" height="10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>History</button>' +
                            (l.followUpDate 
                                ? '<span style="color: #b45309; font-weight: 500; display: inline-flex; align-items: center; gap: 3px;">📅 ' + esc(l.followUpDate) + ' <button class="btn-icon" onclick="openFollowUpModal(' + l.id + ')" style="padding: 1px; color: #64748b; margin-bottom: 0;" title="Edit Reminder"><svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 1 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg></button></span>' 
                                : '<span class="muted" style="display: inline-flex; align-items: center; gap: 3px;">📅 No Reminder <button class="btn-icon" onclick="openFollowUpModal(' + l.id + ')" style="padding: 1px; color: #6366f1; margin-bottom: 0;" title="Add Reminder"><svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M12 8v8"/><path d="M8 12h8"/></svg></button></span>') +
                        '</div>' +
                        (l.lastContractorName && l.lastContractorName !== '—'
                            ? (function () {
                                var mOtherHtml = (l.lastContractorOtherDistrict && typeof renderOtherDistrictTagHtml === 'function')
                                    ? renderOtherDistrictTagHtml({ otherDistrict: true, contractorDistrict: l.lastContractorDistrict })
                                    : '';
                                if (l.lastContractorStatusReason) {
                                    return '<div class="xsmall" style="margin-top: 3px; color: #dc2626; font-weight: 700; display:flex; align-items:center; gap:5px; flex-wrap:wrap;"><span>&#128119; Assigned: ' + esc(l.lastContractorName) + ' [' + esc(l.lastContractorStatusReason) + ']' + (l.lastContractorAction ? ' (' + esc(l.lastContractorAction) + ')' : '') + '</span>' + mOtherHtml + '</div>';
                                }
                                var mAssignedColor = l.lastContractorOtherDistrict ? '#92400e' : '#15803d';
                                return '<div class="muted xsmall" style="margin-top: 3px; color: ' + mAssignedColor + '; font-weight: 500; display:flex; align-items:center; gap:5px; flex-wrap:wrap;"><span>&#128119; Assigned: ' + esc(l.lastContractorName) + (l.lastContractorAction ? ' (' + esc(l.lastContractorAction) + ')' : '') + '</span>' + (l.lastContractorIsNew ? renderNewContractorTagHtml({ isNewContractor: true }) : '') + mOtherHtml + '</div>';
                            })()
                            : '') +
                        (l.note ? '<div class="muted xsmall lead-note" style="margin-top: 3px; padding: 2px 4px;" title="' + esc(l.note) + '">📝 ' + esc(l.note) + '</div>' : '') +
                    '</td>' +
                    '<td><span class="badge ' + stCls + '">' + stLbl + '</span></td>' +
                    '<td>' +
                        '<div style="display:inline-flex; gap:4px; align-items:center; justify-content:center; flex-wrap:nowrap;">' +
                            '<button type="button" class="btn btn-primary btn-xs" onclick="runMatching(' + l.id + ')">' +
                                'Match' +
                            '</button>' +
                            '<button type="button" class="btn btn-outline btn-xs" onclick="openMatchingLeadEdit(' + l.id + ')" title="Edit Lead Details &amp; Status" style="border-color:#cbd5e1; color:#334155;">' +
                                'Edit' +
                            '</button>' +
                        '<div style="display:inline-flex; gap:5px; align-items:center; justify-content:center;">' +
                            '<button type="button" class="btn btn-outline btn-xs" onclick="openLeadEditModal(' + l.id + ')" title="Lead Edit" style="padding: 5px 8px !important;">' +
                                'Edit' +
                            '</button>' +
                            '<button class="btn btn-primary btn-xs" onclick="runMatching(' + l.id + ')">' +
                                'Match' +
                            '</button>' +
                        '</div>' +
                    '</td>' +
                '</tr>';
            }
            
            html += '</tbody></table></div>';
            el.innerHTML = html;
        }

        function formatLastEditDisplay(l) {
            if (!l) return '—';
            var ts = l.updatedAt || l.createdAt;
            if (!ts) return '—';
            return (typeof fmtDT === 'function') ? fmtDT(ts) : fmtDate(ts);
        }

        function renderLeadDetailBody(l) {
            if (!l) return;
            const tbody = document.getElementById('lead-detail-body');
            if (!tbody) return;
            tbody.innerHTML =
                '<tr><td style="padding: 10px 8px; font-weight: 600; width: 35%; border-bottom: 1px solid #e2e8f0; color: #475569;">ID</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0; font-weight: 500;">#' + l.id + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Customer Name</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.customerName) + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Mobile</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.mobile) + (l.alternativeMobile ? ' / ' + esc(l.alternativeMobile) : '') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Status</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + badgeHtml(l.status || '') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Location</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.district) + (l.pincode ? ' - ' + esc(l.pincode) : '') + (l.state ? ', ' + esc(l.state) : '') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Address</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.address || '—') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Construction Work</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.constructionWork || '—') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Work Area</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.workArea || '—') + ' Sq. ft</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Working Pattern</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.workingPattern || '—') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Budget</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.budget || '—') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Work Start Date</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.workDate || '—') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Assigned To (Agent)</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(l.assignedEmployeeName || 'Unassigned') + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Created At</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + fmtDate(l.createdAt) + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Last Edited</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0;">' + esc(formatLastEditDisplay(l)) + '</td></tr>' +
                '<tr><td style="padding: 10px 8px; font-weight: 600; border-bottom: 1px solid #e2e8f0; color: #475569;">Note</td><td style="padding: 10px 8px; border-bottom: 1px solid #e2e8f0; white-space: pre-wrap;">' + esc(l.note || '—') + '</td></tr>';
        }

        function openLeadDetail(id) {
            const l = activeLeads.find(x => x.id === id);
            if (!l) return;

            renderLeadDetailBody(l);
            selectedDetailLeadId = id;
            const inlineEditBtn = document.getElementById('btn-mod-lead-inline-edit');
            if (inlineEditBtn) inlineEditBtn.style.display = 'inline-flex';
            const editBtn = document.getElementById('btn-mod-lead-edit');
            if (editBtn) editBtn.style.display = 'inline-flex';
            const fullBtn = document.getElementById('btn-mod-lead-full');
            if (fullBtn) fullBtn.style.display = 'inline-flex';
            Modal.open('mod-lead-detail');
        }

        function openLeadEditFromDetail() {
            if (!selectedDetailLeadId) return;
            Modal.close('mod-lead-detail');
            openLeadEditModal(selectedDetailLeadId, false);
        }

        function goToMatchingFullDetail() {
            if (!selectedDetailLeadId) return;
            syncMatchingUrl();
            sessionStorage.setItem('matching_state', JSON.stringify({
                page: S.page,
                tab: currentStatusTab,
                search: document.getElementById('filter-search').value || '',
                state: document.getElementById('filter-state').value || '',
                district: document.getElementById('filter-district').value || '',
                from: document.getElementById('filter-date-from').value || '',
                to: document.getElementById('filter-date-to').value || ''
            }));
            sessionStorage.setItem('matching_last_lead_id', String(selectedDetailLeadId));
            sessionStorage.setItem('matching_last_page_ids', JSON.stringify(activeLeads.map(x => String(x.id))));
            const tbl = document.querySelector('#lead-queue .tbl-wrap');
            if (tbl) sessionStorage.setItem('matching_scroll', tbl.scrollTop);
            sessionStorage.setItem('matching_win_scroll', String(window.pageYOffset || document.documentElement.scrollTop || 0));
            const tabTxt = currentStatusTab === 'ALL' ? 'Smart Matching' : ('Smart Matching - ' + currentStatusTab);
            const label = tabTxt + ' (Page ' + (S.page + 1) + ')';
            if (window.LeadNav) {
                LeadNav.saveReturnContext(window.location.href, label);
            } else {
                sessionStorage.setItem('leads_return_url', window.location.href);
                sessionStorage.setItem('leads_return_label', label);
            }
            location.href = (window.CONTEXT_PATH || '') + '/admin/leads/' + selectedDetailLeadId;
        }

        function resetFilters() {
            restoredFilters.state = '';
            restoredFilters.district = '';
            document.getElementById('filter-search').value = '';
            document.getElementById('filter-state').value = '';
            document.getElementById('filter-district').innerHTML = '<option value="">All Districts</option>';
            document.getElementById('filter-date-from').value = '';
            document.getElementById('filter-date-to').value = '';
            S.page = 0;
            loadLeadQueue();
        }
        
        function renderPagination(p) {
            renderSmartPagination(p, function (pg) {
                S.page = pg;
                const tbl = document.querySelector('#lead-queue .tbl-wrap');
                if (tbl) tbl.scrollTop = 0;
                loadLeadQueue();
            }, {
                barId: 'pg-bar',
                infoId: 'pg-info',
                prevId: 'pg-prev',
                nextId: 'pg-next',
                numsId: 'pg-nums'
            });
        }

        let currentLead = null;
        let currentAssignedIds = [];
        let currentAssignments = [];
        let currentMatchingLeadId = null;

        function renderMatchingModalHeader(lead, foundCount) {
            const headerDetails = document.getElementById('modal-header-details');
            if (!headerDetails || !lead) return;
            headerDetails.innerHTML =
                '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-left: 8px; border-left: 1px solid #e2e8f0; padding-left: 8px;">' +
                    '<span style="font-size: 11.5px; color: #64748b; font-weight: 500;">Lead #' + esc(lead.id) + ':</span>' +
                    '<strong style="font-size: 12.5px; color: #0f172a;">' + esc(lead.customerName) + '</strong>' +
                    '<span class="badge b-HOT" style="font-size: 9.5px; font-weight: 600; padding: 1.5px 5px; border-radius: 4px; line-height: 1;">' + esc(lead.district) + '</span>' +
                    badgeHtml(lead.status || '') +
                '</div>' +
                '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; font-size: 10.5px; color: #475569; margin-left: 4px;">' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Mobile">&#128222; <strong>' + esc(lead.mobile || '—') + '</strong></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Work">&#127959;&#65039; <span>' + esc(lead.constructionWork || '—') + '</span></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Area">&#128208; <span>' + esc(lead.workArea ? lead.workArea + ' Sq. ft' : '— Sq. ft') + '</span></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Month">&#128197; <span>' + esc(lead.workDate || '—') + '</span></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Budget">&#128176; <strong>' + esc(lead.budget || '—') + '</strong></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="' + esc(lead.address || '—') + '">&#128205; <span>' + esc(lead.address || '—') + '</span></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #eef2ff; color: #3730a3; padding: 1.5px 6px; border-radius: 4px;" title="Last Edited">&#128338; <span>' + esc(formatLastEditDisplay(lead)) + '</span></span>' +
                '</div>' +
                '<div class="badge b-WARM" id="contractor-count-badge" style="font-weight: 600; padding: 2px 6px; border-radius: 4px; font-size: 10px; line-height: 1; margin-left: 6px;">' + foundCount + ' Found</div>';
        }

        function runMatching(leadId) {
            currentMatchingLeadId = leadId;
            const curIdx = activeLeads.findIndex(x => String(x.id) === String(leadId));
            nextMatchingLeadId = (curIdx >= 0 && curIdx + 1 < activeLeads.length) ? activeLeads[curIdx + 1].id : null;
            const nextBtn = document.getElementById('btn-match-next-lead');
            if (nextBtn) {
                if (nextMatchingLeadId) {
                    nextBtn.style.display = 'inline-flex';
                    nextBtn.textContent = 'Next Lead #' + nextMatchingLeadId + ' \u2192';
                } else {
                    nextBtn.style.display = 'none';
                }
            }
            const editMatchBtn = document.getElementById('btn-match-edit-lead');
            if (editMatchBtn) editMatchBtn.style.display = 'inline-flex';
            const headerDetailsEl = document.getElementById('modal-header-details');
            if (headerDetailsEl) headerDetailsEl.innerHTML = '';
            const body = document.getElementById('modal-results-body');
            body.innerHTML = '<div class="spin-wrap"><div class="spin"></div>&nbsp; Running Algorithms...</div>';
            Modal.open('mod-results');

            Promise.all([
                API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId),
                API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/contractors'),
                API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/assignments')
            ]).then(responses => {
                currentLead = responses[0].data;
                currentContractors = responses[1].data || [];
                const assignments = responses[2].data || [];
                currentAssignments = assignments;
                currentAssignedIds = assignments.filter(a => a.assignmentStatus !== 'RECALLED').map(a => a.contractorId);

                renderMatchingModalHeader(currentLead, currentContractors.length);
                renderMatchModalHeader(currentLead, currentContractors.length);

                if (currentContractors.length === 0) {
                    body.innerHTML = '<div style="padding:60px;text-align:center" class="muted">No matching contractors in ' + esc(currentLead.district || 'this area') + '</div>';
                    return;
                }

            let html = '<div style="display: flex; align-items: center; gap: 10px; margin-bottom: 12px; width: 100%;">' +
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
            }).catch(e => {
                body.innerHTML = '<div class="muted text-center" style="padding:20px">Failed to load: ' + e.message + '</div>';
            });
        }

        function setViewMode(mode) {
            currentViewMode = mode;
            document.querySelectorAll('.view-mode-btn').forEach(btn => {
                if (btn.getAttribute('data-mode') === mode) {
                    btn.classList.add('active');
                } else {
                    btn.classList.remove('active');
                }
            });
            filterContractors();
        }

        function filterContractors() {
            const query = (document.getElementById('contractor-search').value || '').toLowerCase().trim();
            let filtered = currentContractors;
            
            if (query) {
                filtered = currentContractors.filter(c => {
                    if (typeof matchesContractorSearchQuery === 'function') {
                        return matchesContractorSearchQuery(c, query);
                    }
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

        function fmtDateShort(dateStr) {
            if (!dateStr) return '';
            const date = new Date(dateStr);
            const d = date.getDate();
            const m = date.getMonth() + 1;
            const y = date.getFullYear().toString().substr(-2);
            return (d < 10 ? '0' + d : d) + '/' + (m < 10 ? '0' + m : m) + '/' + y;
        }

        function renderContractorGrid(list) {
            const container = document.getElementById('contractors-display-container');
            if (!list || list.length === 0) {
                container.innerHTML = '<div style="padding: 40px; text-align: center;" class="muted">No matching contractors found for current search.</div>';
                return;
            }
            
            let html = '<div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(215px, 1fr)); gap: 8px;">';
            html += list.map((c, i) => {
                let stars = '';
                for (let j = 1; j <= 5; j++) stars += '<span style="color:' + (j <= c.grade ? '#f59e0b' : '#d1d5db') + '; font-size: 11px;">★</span>';
                
                var assignment = currentAssignments.find(function(a) { return a.contractorId === c.id && a.assignmentStatus !== 'RECALLED'; });
                var isSent = !!assignment;
                var inactiveReason = resolveContractorInactiveReason(c, assignment);
                var isUnavailable = (c.contractorAvailable === false) || !!inactiveReason;
                var newTagHtml = renderNewContractorTagHtml(c, assignment);
                var otherDistTagHtml = (typeof renderOtherDistrictTagHtml === 'function') ? renderOtherDistrictTagHtml(c) : '';
                var statusBadge = getMatchAssignmentStatusBadge(assignment, false);
                var assignmentId = assignment ? assignment.id : null;
                
                const origIndex = currentContractors.findIndex(item => item.id === c.id);
                const displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);
                var cardStyle = inactiveReason
                    ? ' style="background:#fef2f2; border-color:#fca5a5;"'
                    : (c.otherDistrict ? ' style="background:#fffbeb; border-color:#fcd34d;"' : '');
                var nameColor = inactiveReason ? '#dc2626' : (c.otherDistrict ? '#92400e' : '');
                var nameWeight = (inactiveReason || c.otherDistrict) ? ' font-weight:700;' : '';
                var titleTxt = formatContractorDisplayText(c.contractorName, inactiveReason);

                return '<div class="contractor-grid-card"' + cardStyle + '>' +
                    '<div class="flex-between" style="align-items: flex-start; width: 100%;">' +
                      '<div style="width: 100%;">' +
                        '<div class="fw" style="font-size: 12.5px; display: flex; align-items: center; gap: 5px; flex-wrap: wrap;">' +
                          '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (inactiveReason ? '#dc2626' : (c.otherDistrict ? '#f59e0b' : (c.packageColor || '#cbd5e1'))) + '; flex-shrink:0;"></span>' +
                          '<span class="contractor-title-text" style="word-break: break-word;' + (nameColor ? (' color:' + nameColor + ';') : '') + nameWeight + '" title="' + esc(titleTxt) + '">' + displayNum + '. ' + esc(c.contractorName || 'Unknown') + (inactiveReason ? ' [' + esc(inactiveReason) + ']' : '') + '</span>' +
                          newTagHtml +
                          otherDistTagHtml +
                          statusBadge +
                        '</div>' +
                        '<div class="muted small" style="font-size: 11px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-top: 1px;" title="' + esc(c.firmName) + '">' + esc(c.firmName || '—') + '</div>' +
                        '<div class="muted small" style="font-size: 10px; color: #64748b; margin-top: 1px;">' + esc(c.packageName || 'Basic') + (c.subscriptionExpiry ? ' &middot; Exp ' + fmtDateShort(c.subscriptionExpiry) : '') + '</div>' +
                        '<div class="small mt-1" style="font-size: 11px; color: #4b5563; padding-top: 4px; border-top: 1px dashed #f1f5f9; margin-top: 4px;">' +
                          'Score: <strong style="color:#4f46e5;">' + (c.matchScore || 0) + '%</strong>' +
                          ' &middot; ' + stars +
                          '<br>' +
                          'Dist: <strong>' + (c.distanceKm != null ? c.distanceKm + ' km' + (c.roadDuration ? ' <span style="color:#059669; font-weight:600;">(' + esc(c.roadDuration) + ')</span>' : '') : '—') + '</strong>' +
                          ' &middot; Sent: <strong>' + (c.totalLeadsSent || 0) + '</strong> (H' + (c.hotLeadsSent || 0) + ' W' + (c.warmLeadsSent || 0) + ' C' + (c.coldLeadsSent || 0) + ' I' + (c.totalInterestedLeads || 0) + ')' +
                          ' &middot; Accepted: <strong>' + (c.totalLeadsAccepted || 0) + '</strong>' +
                        '</div>' +
                      '</div>' +
                    '</div>' +
                    '<div style="margin-top: 6px;">' +
                      renderMatchActionButtons({
                          isSent: isSent,
                          assignmentId: assignmentId,
                          isUnavailable: isUnavailable,
                          inactiveReason: inactiveReason,
                          onSendExpr: 'assign(' + currentLead.id + ', ' + c.id + ')',
                          onUnassignExpr: assignmentId ? ('unassign(' + currentLead.id + ', ' + assignmentId + ')') : null,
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
            
            let html = '<div class="tbl-wrap dense-tbl" style="max-height: calc(85vh - 200px); overflow-y: auto; border: 1px solid #e2e8f0; border-radius: 8px;">' +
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
                
            for (let i = 0; i < list.length; i++) {
                let c = list[i];
                let stars = '';
                for (let j = 1; j <= 5; j++) {
                    stars += '<span style="color:' + (j <= c.grade ? '#f59e0b' : '#d1d5db') + '; font-size:10.5px;">★</span>';
                }
                
                var assignment = currentAssignments.find(function(a) { return a.contractorId === c.id && a.assignmentStatus !== 'RECALLED'; });
                var isSent = !!assignment;
                var inactiveReason = resolveContractorInactiveReason(c, assignment);
                var isUnavailable = (c.contractorAvailable === false) || !!inactiveReason;
                var newTagHtml = renderNewContractorTagHtml(c, assignment);
                var otherDistTagHtml = (typeof renderOtherDistrictTagHtml === 'function') ? renderOtherDistrictTagHtml(c) : '';
                var statusCol = getMatchAssignmentStatusBadge(assignment, true);
                var assignmentId = assignment ? assignment.id : null;
                
                const origIndex = currentContractors.findIndex(item => item.id === c.id);
                const displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);
                
                let rowBg = inactiveReason ? '#fef2f2' : (c.otherDistrict ? '#fffbeb' : (isSent ? 'rgba(239, 246, 255, 0.25)' : '#ffffff'));
                let nameColor = inactiveReason ? '#dc2626' : (c.otherDistrict ? '#92400e' : '#1e293b');
                let nameWeight = (inactiveReason || c.otherDistrict) ? '700' : '600';
                
                html += '<tr style="background:' + rowBg + ';">' +
                    '<td style="padding:6px 8px; font-weight:600; color:#64748b;">' + displayNum + '</td>' +
                    '<td style="padding:6px 8px;">' +
                        '<div style="display:flex; align-items:center; gap:6px; flex-wrap:wrap; font-weight:' + nameWeight + '; color:' + nameColor + ';">' +
                            '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (inactiveReason ? '#dc2626' : (c.otherDistrict ? '#f59e0b' : (c.packageColor || '#cbd5e1'))) + '; flex-shrink:0;"></span>' +
                            '<span>' + esc(c.contractorName || 'Unknown') + (inactiveReason ? ' [' + esc(inactiveReason) + ']' : '') + '</span>' +
                            newTagHtml +
                            otherDistTagHtml +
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
                        (c.distanceKm != null ? c.distanceKm + ' km' + (c.roadDuration ? '<br><span style="font-size:9.5px;color:#059669;font-weight:600;">' + esc(c.roadDuration) + '</span>' : '') : '—') +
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
                            assignmentId: assignmentId,
                            isUnavailable: isUnavailable,
                            inactiveReason: inactiveReason,
                            onSendExpr: 'assign(' + currentLead.id + ', ' + c.id + ')',
                            onUnassignExpr: assignmentId ? ('unassign(' + currentLead.id + ', ' + assignmentId + ')') : null,
                            compact: true
                        }) +
                    '</td>' +
                '</tr>';
            }
            
            html += '</tbody></table></div>';
            container.innerHTML = html;
        }

        function assign(leadId, contractorId) {
            const prevIds = activeLeads.map(x => String(x.id));
            API.post((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/assign', {
                contractorIds: [contractorId],
                note: 'Assigned via Smart Matching Engine'
            })
                .then(() => { 
                    Toast.ok('Lead assigned successfully!'); 
                    loadLeadQueue(function () {
                        const currentIds = activeLeads.map(x => String(x.id));
                        const nextId = (typeof resolveNextLeadTargetId === 'function')
                            ? resolveNextLeadTargetId(prevIds, leadId, currentIds)
                            : null;
                        if (nextId) {
                            pendingFocusLeadId = nextId;
                            focusMatchingRow(nextId);
                        }
                    }, { preserveTable: true }); 
                    runMatching(leadId);
                })
                .catch(e => Toast.err(e.message));
        }

        function unassign(leadId, assignmentId) {
            if (!assignmentId) return;
            if (!confirm('Are you sure you want to unassign this contractor?')) return;
            API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/assignments/' + assignmentId + '/recall', {})
                .then(() => { 
                    Toast.ok('Contractor unassigned successfully!'); 
                    loadLeadQueue(function () {
                        focusMatchingRow(leadId);
                    }, { preserveTable: true }); 
                    runMatching(leadId);
                })
                .catch(e => Toast.err(e.message));
        }

        function formatToDDMMYYYY(d) {
            if (!d) return null;
            var p = d.split('-');
            if (p.length === 3) return p[2] + '/' + p[1] + '/' + p[0];
            return d;
        }

        function openHistoryModal(leadId, customerName) {
            document.getElementById('history-modal-title').textContent = 'Follow-up History — ' + customerName;
            const container = document.getElementById('history-timeline');
            container.innerHTML = '<div class="spin-wrap"><div class="spin"></div>&nbsp; Loading History...</div>';
            Modal.open('mod-history');
            
            API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/history').then(r => {
                const list = r.data || [];
                if (list.length === 0) {
                    container.innerHTML = '<div style="padding: 20px 0; text-align: center;" class="muted">No follow-up history yet.</div>';
                    return;
                }
                
                let html = '';
                list.forEach((h, index) => {
                    let fromStatus = h.fromStatus || 'CREATED';
                    let toStatus = h.toStatus || 'CREATED';
                    let statusLabel = fromStatus === toStatus ? toStatus : fromStatus + ' ➔ ' + toStatus;
                    let note = h.note || 'No notes provided.';
                    let changedBy = h.changedBy || 'System';
                    let changedAtStr = h.changedAt ? fmtDT(h.changedAt) : '—';
                    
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
            }).catch(err => {
                container.innerHTML = '<div style="padding: 20px 0; text-align: center; color: #ef4444;">Failed to load history: ' + err.message + '</div>';
            });
        }

        function toHtmlDateValue(dateStr) {
            if (!dateStr) return '';
            if (Array.isArray(dateStr) && dateStr.length >= 3) {
                var mmArr = String(dateStr[1]).length === 1 ? '0' + dateStr[1] : String(dateStr[1]);
                var ddArr = String(dateStr[2]).length === 1 ? '0' + dateStr[2] : String(dateStr[2]);
                return dateStr[0] + '-' + mmArr + '-' + ddArr;
            }
            if (typeof dateStr === 'string' && dateStr.includes('/')) {
                var parts = dateStr.split('/');
                if (parts.length === 3) {
                    var dd = parts[0].length === 1 ? '0' + parts[0] : parts[0];
                    var mm = parts[1].length === 1 ? '0' + parts[1] : parts[1];
                    return parts[2] + '-' + mm + '-' + dd;
                }
            } else if (typeof dateStr === 'string' && dateStr.includes('-')) {
                var cleanDate = dateStr.trim().slice(0, 10);
                var p = cleanDate.split('-');
                if (p.length === 3 && p[0].length === 4) return cleanDate;
                if (p.length === 3) {
                    var dd2 = p[0].length === 1 ? '0' + p[0] : p[0];
                    var mm2 = p[1].length === 1 ? '0' + p[1] : p[1];
                    return p[2] + '-' + mm2 + '-' + dd2;
                }
            }
            return '';
        }

        function openFollowUpModal(leadId) {
            try {
                console.log("Opening follow-up modal for lead ID:", leadId);
                console.log("Active leads cached count:", activeLeads.length);
                
                const l = activeLeads.find(item => item.id == leadId);
                if (!l) {
                    console.error("Lead not found in activeLeads cache for ID:", leadId);
                    Toast.err("Error: Lead data not found in cache!");
                    return;
                }
                
                document.getElementById('edit-lead-id').value = l.id;
                document.getElementById('edit-follow-note').value = l.note || '';
                document.getElementById('edit-follow-date').value = toHtmlDateValue(l.followUpDate);
                Modal.open('mod-follow-up');
            } catch (err) {
                console.error("Error in openFollowUpModal:", err);
                Toast.err("Error opening modal: " + err.message);
            }
        }

        var followUpSaveInFlight = false;
        function saveFollowUp(e) {
            try {
                e.preventDefault();
                if (followUpSaveInFlight) return;
                const leadId = parseInt(document.getElementById('edit-lead-id').value);
                const l = activeLeads.find(item => item.id == leadId);
                if (!l) {
                    Toast.err("Error: Lead not found in cache!");
                    return;
                }
                
                const followUpDateVal = document.getElementById('edit-follow-date').value; // yyyy-MM-dd
                const noteVal = (document.getElementById('edit-follow-note').value || '').trim();
                followUpSaveInFlight = true;
                
                API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/status', {
                    status: l.status,
                    assignmentStatus: l.assignmentStatus || null,
                    workArea: l.workArea || null,
                    workDate: l.workDate || null,
                    note: noteVal || null,
                    followUpDate: formatToDDMMYYYY(followUpDateVal),
                    clearFollowUpDate: !followUpDateVal
                }).then(() => {
                    Toast.ok('Lead reminder and notes updated successfully!');
                    Modal.close('mod-follow-up');
                    loadLeadQueue(null, { preserveTable: true });
                }).catch(err => {
                    Toast.err('Failed to update: ' + err.message);
                }).finally(() => {
                    followUpSaveInFlight = false;
                });
            } catch (err) {
                followUpSaveInFlight = false;
                console.error("Error in saveFollowUp:", err);
                Toast.err("Error saving details: " + err.message);
            }
        }

        // ============================================================
        // INLINE EDIT LEAD & STATUS DIRECTLY ON SMART MATCHING SCREEN
        // ============================================================
        var matchingEditStatesCache = null;
        var matchingEditInFlight = false;
        var matchingEditHadWorkDate = false;
        var matchingEditAreaBound = false;

        function getMatchingEditStates() {
            if (matchingEditStatesCache) return Promise.resolve(matchingEditStatesCache);
            return API.get((window.CONTEXT_PATH || '') + '/api/location/states').then(function (r) {
                matchingEditStatesCache = r.data || [];
                return matchingEditStatesCache;
            });
        }

        function setMatchingEditCoordDisplay(lat, lng) {
            var badge = document.getElementById('me-coord-badge');
            if (!badge) return;
            if (lat != null && lat !== '' && lng != null && lng !== '') {
                badge.innerHTML = '<span style="color:#059669; font-weight:600;">&#10003; Pinned:</span> ' + Number(lat).toFixed(4) + ', ' + Number(lng).toFixed(4);
            } else {
                badge.textContent = 'No pinned map coordinates';
            }
        }

        function bindMatchingEditAutocomplete() {
            if (matchingEditAreaBound) return;
            var areaInput = document.getElementById('me-area');
            var box = document.getElementById('me-area-suggestions');
            if (!areaInput || !box) return;
            matchingEditAreaBound = true;
            var acTimer;

            areaInput.addEventListener('input', function () {
                var query = (areaInput.value || '').trim();
                clearTimeout(acTimer);
                if (query.length < 2) {
                    box.style.display = 'none';
                    return;
                }
                acTimer = setTimeout(function () {
                    var url = (window.CONTEXT_PATH || '') + '/api/location/places/autocomplete?q=' + encodeURIComponent(query);
                    fetch(url)
                        .then(function (res) { return res.json(); })
                        .then(function (resp) {
                            var data = (resp && resp.data) ? resp.data : (Array.isArray(resp) ? resp : []);
                            box.innerHTML = '';
                            if (!data || !data.length) {
                                box.style.display = 'none';
                                return;
                            }
                            data.forEach(function (item) {
                                var div = document.createElement('div');
                                div.className = 'me-suggestion-item';
                                div.innerHTML = '<div style="font-weight:600; font-size:12px; color:#1e293b;">' + esc(item.mainText || item.description || '') + '</div>' +
                                    (item.secondaryText ? '<div style="font-size:10.5px; color:#64748b;">' + esc(item.secondaryText) + '</div>' : '');
                                div.onclick = function () {
                                    areaInput.value = item.mainText || item.description || '';
                                    box.style.display = 'none';
                                    if (item.placeId && !String(item.placeId).startsWith('osm_')) {
                                        fetch((window.CONTEXT_PATH || '') + '/api/location/places/details?placeId=' + encodeURIComponent(item.placeId))
                                            .then(function (r) { return r.json(); })
                                            .then(function (detResp) {
                                                var det = (detResp && detResp.data) ? detResp.data : detResp;
                                                if (!det) return;
                                                if (det.area && !areaInput.value) areaInput.value = det.area;
                                                if (det.latitude != null && det.longitude != null) {
                                                    document.getElementById('me-lat').value = det.latitude;
                                                    document.getElementById('me-lng').value = det.longitude;
                                                    setMatchingEditCoordDisplay(det.latitude, det.longitude);
                                                }
                                                if (det.pincode) {
                                                    document.getElementById('me-pincode').value = det.pincode;
                                                }
                                                if (det.state) {
                                                    autoSelectMatchingEditStateDistrict(det.state, det.district);
                                                }
                                            }).catch(function () {});
                                    }
                                };
                                box.appendChild(div);
                            });
                            box.style.display = 'block';
                        })
                        .catch(function () { box.style.display = 'none'; });
                }, 350);
            });

            document.addEventListener('click', function (e) {
                if (!areaInput.contains(e.target) && !box.contains(e.target)) {
                    box.style.display = 'none';
                }
            });
        }

        function autoSelectMatchingEditStateDistrict(stateName, districtName) {
            var stateSel = document.getElementById('me-state');
            if (!stateSel || !stateName) return Promise.resolve();
            var targetLower = String(stateName).trim().toLowerCase();
            for (var i = 0; i < stateSel.options.length; i++) {
                if (stateSel.options[i].value.toLowerCase() === targetLower) {
                    stateSel.selectedIndex = i;
                    return onMatchingEditStateChange(districtName);
                }
            }
            return Promise.resolve();
        }

        function onMatchingEditStateChange(preselectDistrict) {
            var stateSel = document.getElementById('me-state');
            var distSel = document.getElementById('me-district');
            if (!stateSel || !distSel) return Promise.resolve();
            var opt = stateSel.options[stateSel.selectedIndex];
            var stateId = opt ? opt.getAttribute('data-id') : '';
            distSel.innerHTML = '<option value="">Select district</option>';
            if (!stateId) {
                if (preselectDistrict && typeof setSelectOptionSafe === 'function') {
                    setSelectOptionSafe(distSel, preselectDistrict);
                }
                return Promise.resolve();
            }
            return API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId)
                .then(function (r) {
                    (r.data || []).forEach(function (d) {
                        var o = document.createElement('option');
                        o.value = d.districtName;
                        o.textContent = d.districtName;
                        distSel.appendChild(o);
                    });
                    if (preselectDistrict) {
                        if (typeof setSelectOptionSafe === 'function') {
                            setSelectOptionSafe(distSel, preselectDistrict);
                        } else {
                            distSel.value = preselectDistrict;
                        }
                    }
                })
                .catch(function () {
                    if (preselectDistrict && typeof setSelectOptionSafe === 'function') {
                        setSelectOptionSafe(distSel, preselectDistrict);
                    }
                });
        }

        function populateMatchingEditForm(l, states) {
            document.getElementById('me-lead-id').value = l.id;
            var badgeEl = document.getElementById('me-last-edit-badge');
            if (badgeEl) badgeEl.textContent = 'Lead #' + l.id + ' \u2022 Last Edit: ' + formatLastEditDisplay(l);

        function renderMatchModalHeader(lead, count) {
            const headerDetails = document.getElementById('modal-header-details');
            if (!headerDetails || !lead) return;
            headerDetails.innerHTML =
                '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-left: 8px; border-left: 1px solid #e2e8f0; padding-left: 8px;">' +
                    '<span style="font-size: 11.5px; color: #64748b; font-weight: 500;">Lead:</span>' +
                    '<strong style="font-size: 12.5px; color: #0f172a;">' + esc(lead.customerName) + '</strong>' +
                    '<span class="badge b-HOT" style="font-size: 9.5px; font-weight: 600; padding: 1.5px 5px; border-radius: 4px; line-height: 1;">' + esc(lead.district) + '</span>' +
                '</div>' +
                '<div style="display: flex; align-items: center; gap: 6px; flex-wrap: wrap; font-size: 10.5px; color: #475569; margin-left: 4px;">' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Mobile">📞 <strong>' + esc(lead.mobile || '—') + '</strong></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Work">🏗️ <span>' + esc(lead.constructionWork || '—') + '</span></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Area">📐 <span>' + esc(lead.workArea ? lead.workArea + ' Sq. ft' : '— Sq. ft') + '</span></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Month">📅 <span>' + esc(lead.workDate || '—') + '</span></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="Budget">💰 <strong>' + esc(lead.budget || '—') + '</strong></span>' +
                    '<span style="display: inline-flex; align-items: center; gap: 3px; background: #f1f5f9; padding: 1.5px 5px; border-radius: 4px;" title="' + esc(lead.address || '—') + '">📍 <span>' + esc(lead.address || '—') + '</span></span>' +
                '</div>' +
                '<div class="badge b-WARM" id="contractor-count-badge" style="font-weight: 600; padding: 2px 6px; border-radius: 4px; font-size: 10px; line-height: 1; margin-left: 6px;">' + count + ' Found</div>' +
                '<button type="button" class="btn btn-outline btn-xs" onclick="openLeadEditModal(' + lead.id + ', true)" style="height: 24px; padding: 2px 8px !important; font-size: 11px !important; margin-bottom: 0; margin-left: 4px; display: inline-flex; align-items: center; gap: 4px;" title="Lead Edit">&#9998; Lead Edit</button>';
        }

        let _matchingEditLead = null;
        let _matchingEditOriginal = null;
        let _matchingEditFromMatch = false;

        function formatToYYYYMMDD(d) {
            if (!d) return '';
            const str = String(d).trim();
            if (str.includes('/')) {
                const p = str.split('/');
                if (p.length === 3) {
                    const dd = p[0].length === 1 ? '0' + p[0] : p[0];
                    const mm = p[1].length === 1 ? '0' + p[1] : p[1];
                    return p[2] + '-' + mm + '-' + dd;
                }
            }
            return str;
        }

        function openLeadEditModal(leadId, fromMatch) {
            _matchingEditFromMatch = !!fromMatch;
            document.getElementById('me-dup-warn').style.display = 'none';
            API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId).then(function (r) {
                const l = r.data;
                if (!l) {
                    Toast.err('Lead not found');
                    return;
                }
                populateMatchingEditModal(l);
                Modal.open('mod-lead-edit');
            }).catch(function (e) {
                Toast.err('Failed to load lead: ' + e.message);
            });
        }

        function populateMatchingEditModal(l) {
            _matchingEditLead = l;
            const followUpYmd = formatToYYYYMMDD(l.followUpDate);
            const normalizedWorkDate = (typeof normalizeWorkDateStr === 'function')
                ? normalizeWorkDateStr(l.workDate || '')
                : (l.workDate || '');

            _matchingEditOriginal = {
                status: l.status || 'HOT',
                followUpVal: followUpYmd,
                note: l.note || ''
            };

            document.getElementById('me-lead-id').value = l.id;
            document.getElementById('me-lead-num').textContent = l.id;
            document.getElementById('me-last-updated').textContent = l.updatedAt ? ('Last edited: ' + fmtDT(l.updatedAt)) : 'Ready to edit';
            document.getElementById('me-name').value = l.customerName || '';
            document.getElementById('me-mobile').value = l.mobile || '';
            document.getElementById('me-alt-mobile').value = l.alternativeMobile || '';
            document.getElementById('me-work').value = l.constructionWork || '';
            document.getElementById('me-budget').value = l.budget || '';
            document.getElementById('me-source').value = l.source || 'MANUAL';
            document.getElementById('me-source').value = l.source || '';
            document.getElementById('me-pincode').value = l.pincode || '';
            document.getElementById('me-address').value = l.address || '';
            document.getElementById('me-area').value = l.area || '';
            document.getElementById('me-lat').value = l.latitude != null ? l.latitude : '';
            document.getElementById('me-lng').value = l.longitude != null ? l.longitude : '';
            document.getElementById('me-assign-status').value = l.assignmentStatus || '';
            setMatchingEditCoordDisplay(l.latitude, l.longitude);

            var statusSel = document.getElementById('me-status');
            if (typeof setSelectOptionSafe === 'function') setSelectOptionSafe(statusSel, l.status || 'HOT');
            else statusSel.value = l.status || 'HOT';

            document.getElementById('me-followup').value = toHtmlDateValue(l.followUpDate);
            document.getElementById('me-work-area').value = l.workArea || '';

            if (typeof initWorkMonthPicker === 'function') initWorkMonthPicker('me-work-date');
            if (typeof setWorkMonthPickerValue === 'function') setWorkMonthPickerValue('me-work-date', l.workDate || '');
            else document.getElementById('me-work-date').value = l.workDate || '';
            matchingEditHadWorkDate = !!(l.workDate && String(l.workDate).trim());

            var noteWrap = document.getElementById('me-existing-note-wrap');
            var noteTxt = document.getElementById('me-existing-note-text');
            if (noteWrap && noteTxt) {
                if (l.note && String(l.note).trim()) {
                    noteTxt.textContent = String(l.note).trim();
                    noteWrap.style.display = 'block';
                } else {
                    noteTxt.textContent = '';
                    noteWrap.style.display = 'none';
                }
            }
            document.getElementById('me-note').value = '';

            var stateSel = document.getElementById('me-state');
            stateSel.innerHTML = '<option value="">Select state</option>';
            (states || []).forEach(function (s) {
                var o = document.createElement('option');
                o.value = s.stateName;
                o.textContent = s.stateName;
                o.setAttribute('data-id', s.stateId);
                stateSel.appendChild(o);
            });
            if (l.state) {
                if (typeof setSelectOptionSafe === 'function') setSelectOptionSafe(stateSel, l.state);
                else stateSel.value = l.state;
            }
            return onMatchingEditStateChange(l.district || '');
        }

        function openMatchingEditFromResults() {
            var id = currentMatchingLeadId || (currentLead && currentLead.id);
            if (!id) {
                Toast.err('No active lead selected.');
                return;
            }
            openMatchingLeadEdit(id);
        }

        function openMatchingEditFromDetail() {
            if (!selectedDetailLeadId) return;
            openMatchingLeadEdit(selectedDetailLeadId);
        }

        function closeMatchingEditModal() {
            var box = document.getElementById('me-area-suggestions');
            if (box) box.style.display = 'none';
            Modal.close('mod-matching-edit-lead');
        }

        function openMatchingLeadEdit(leadId) {
            if (!leadId) return;
            if (typeof initWorkMonthPicker === 'function') initWorkMonthPicker('me-work-date');
            bindMatchingEditAutocomplete();

            var box = document.getElementById('me-area-suggestions');
            if (box) box.style.display = 'none';

            var saveBtn = document.getElementById('btn-me-save');
            var loadingBanner = document.getElementById('me-loading-banner');
            if (saveBtn) {
                saveBtn.disabled = true;
                saveBtn.textContent = 'Loading...';
            }
            if (loadingBanner) loadingBanner.style.display = 'block';

            var cached = (currentLead && String(currentLead.id) === String(leadId))
                ? currentLead
                : activeLeads.find(function (x) { return String(x.id) === String(leadId); });
            if (cached) {
                document.getElementById('me-lead-id').value = cached.id;
                document.getElementById('me-last-edit-badge').textContent = 'Lead #' + cached.id + ' \u2022 Loading latest...';
            } else {
                document.getElementById('me-last-edit-badge').textContent = 'Lead #' + leadId + ' \u2022 Loading...';
            }

            Modal.open('mod-matching-edit-lead');

            Promise.all([
                API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId),
                getMatchingEditStates()
            ]).then(function (responses) {
                var freshLead = responses[0].data;
                var states = responses[1];
                return populateMatchingEditForm(freshLead, states);
            }).catch(function (err) {
                Toast.err('Failed to load lead details: ' + err.message);
                closeMatchingEditModal();
            }).finally(function () {
                if (loadingBanner) loadingBanner.style.display = 'none';
                if (saveBtn) {
                    saveBtn.disabled = false;
                    saveBtn.textContent = '\u2713 Save Changes';
                }
            });
        }

        function submitMatchingLeadEdit(e) {
            if (e) e.preventDefault();
            if (matchingEditInFlight) return;

            var leadId = document.getElementById('me-lead-id').value;
            if (!leadId) {
                Toast.err('Lead ID is missing.');
                return;
            }

            var customerName = (document.getElementById('me-name').value || '').trim();
            var mobile = (document.getElementById('me-mobile').value || '').trim();
            var alternativeMobile = (document.getElementById('me-alt-mobile').value || '').trim();
            var constructionWork = (document.getElementById('me-work').value || '').trim();
            var budget = (document.getElementById('me-budget').value || '').trim();
            var source = (document.getElementById('me-source').value || '').trim() || 'MANUAL';
            var state = (document.getElementById('me-state').value || '').trim();
            var district = (document.getElementById('me-district').value || '').trim();
            var pincode = (document.getElementById('me-pincode').value || '').trim();
            var address = (document.getElementById('me-address').value || '').trim();
            var area = (document.getElementById('me-area').value || '').trim();
            var status = document.getElementById('me-status').value;
            var followUpVal = document.getElementById('me-followup').value || '';
            var workArea = (document.getElementById('me-work-area').value || '').trim();
            var rawWorkDate = (document.getElementById('me-work-date').value || '').trim();
            var workDate = (rawWorkDate && typeof normalizeWorkDateStr === 'function'
                ? normalizeWorkDateStr(rawWorkDate)
                : rawWorkDate);
            var noteVal = (document.getElementById('me-note').value || '').trim();
            var latRaw = document.getElementById('me-lat').value;
            var lngRaw = document.getElementById('me-lng').value;
            var assignStatusVal = document.getElementById('me-assign-status').value || '';

            if (!customerName) { Toast.err('Customer name is required'); return; }
            if (!/^\d{10}$/.test(mobile)) { Toast.err('Please enter a valid 10-digit mobile number'); return; }
            if (!constructionWork) { Toast.err('Construction work is required'); return; }
            if (!state) { Toast.err('State is required'); return; }
            if (!district) { Toast.err('District is required'); return; }
            if (!/^\d{6}$/.test(pincode)) { Toast.err('Please enter a valid 6-digit pincode'); return; }
            if (!address) { Toast.err('Address is required'); return; }
            if (!status) { Toast.err('Lead status is required'); return; }
            if (typeof isWorkMonthPickerHalfSelected === 'function' && isWorkMonthPickerHalfSelected('me-work-date')) {
                Toast.err('Please select both Month and Year for Work Start Date (or clear both).');
                return;
            }

            var canClearWorkDate = (status === 'CANCELLED' || status === 'NOT_INTERESTED' || status === 'WORK_STARTED');
            if (matchingEditHadWorkDate && !workDate && !canClearWorkDate) {
                Toast.err('Work Start Month/Year can only be cleared for Cancelled, Not Interested, or Work Started leads.');
                return;
            }

            var saveBtn = document.getElementById('btn-me-save');
            matchingEditInFlight = true;
            if (saveBtn) {
                saveBtn.disabled = true;
                saveBtn.textContent = 'Saving...';
            }

            var detailsPayload = {
                customerName: customerName,
                mobile: mobile,
                alternativeMobile: alternativeMobile || null,
                constructionWork: constructionWork,
                budget: budget || null,
                source: source,
                state: state,
                district: district,
                pincode: pincode,
                address: address,
                area: area || null,
                latitude: latRaw !== '' ? parseFloat(latRaw) : null,
                longitude: lngRaw !== '' ? parseFloat(lngRaw) : null
            };

            var statusPayload = {
                status: status,
                assignmentStatus: assignStatusVal || null,
                workArea: workArea || null,
                workDate: workDate || null,
                clearWorkDate: matchingEditHadWorkDate && !workDate && canClearWorkDate,
                followUpDate: formatToDDMMYYYY(followUpVal),
                clearFollowUpDate: !followUpVal,
                note: noteVal || null
            };

            API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId, detailsPayload)
                .then(function () {
                    return API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/status', statusPayload);
                })
                .then(function (resp) {
                    var updatedLead = (resp && resp.data) ? resp.data : null;
                    if (updatedLead) {
                        for (var i = 0; i < activeLeads.length; i++) {
                            if (String(activeLeads[i].id) === String(leadId)) {
                                activeLeads[i] = updatedLead;
                                break;
                            }
                        }
                        if (currentLead && String(currentLead.id) === String(leadId)) {
                            currentLead = updatedLead;
                        }
                    }

                    Toast.ok('Lead updated successfully!');
                    closeMatchingEditModal();

                    var detailModal = document.getElementById('mod-lead-detail');
                    if (updatedLead && detailModal && detailModal.classList.contains('show') && String(selectedDetailLeadId) === String(leadId)) {
                        renderLeadDetailBody(updatedLead);
                    }

                    loadLeadQueue(function () {
                        focusMatchingRow(leadId);
                    }, { preserveTable: true });

                    var resultsModal = document.getElementById('mod-results');
                    if (resultsModal && resultsModal.classList.contains('show') && String(currentMatchingLeadId) === String(leadId)) {
                        runMatching(leadId);
                    }
                })
                .catch(function (err) {
                    Toast.err('Failed to save lead: ' + err.message);
                })
                .finally(function () {
                    matchingEditInFlight = false;
                    if (saveBtn) {
                        saveBtn.disabled = false;
                        saveBtn.textContent = '\u2713 Save Changes';
                    }
                });
            updateMatchingEditCoordsInfo(l.latitude, l.longitude);

            if (typeof setSelectOptionSafe === 'function') {
                setSelectOptionSafe(document.getElementById('me-status'), l.status);
            } else {
                document.getElementById('me-status').value = l.status || 'HOT';
            }
            document.getElementById('me-followup').value = followUpYmd;
            document.getElementById('me-work-area').value = l.workArea || '';
            if (typeof setWorkMonthPickerValue === 'function') {
                setWorkMonthPickerValue('me-work-date', normalizedWorkDate);
            } else {
                document.getElementById('me-work-date').value = normalizedWorkDate;
            }
            document.getElementById('me-note').value = l.note || '';

            loadMatchingEditStates(function () {
                if (l.state) {
                    autoSelectMatchingEditStateAndDistrict(l.state, l.district);
                }
            });
        }

        function updateMatchingEditCoordsInfo(lat, lng) {
            const infoEl = document.getElementById('me-coords-info');
            if (!infoEl) return;
            const latNum = parseFloat(lat);
            const lngNum = parseFloat(lng);
            if (!isNaN(latNum) && !isNaN(lngNum)) {
                infoEl.textContent = 'Pinned: ' + latNum.toFixed(5) + ', ' + lngNum.toFixed(5);
                infoEl.style.display = 'block';
            } else {
                infoEl.style.display = 'none';
            }
        }

        function loadMatchingEditStates(callback) {
            API.get((window.CONTEXT_PATH || '') + '/api/location/states').then(function (r) {
                const sel = document.getElementById('me-state');
                sel.innerHTML = '<option value="">Select state</option>';
                (r.data || []).forEach(function (s) {
                    const opt = document.createElement('option');
                    opt.value = s.stateName;
                    opt.textContent = s.stateName;
                    opt.setAttribute('data-id', s.stateId);
                    sel.appendChild(opt);
                });
                if (callback) callback();
            });
        }

        function onMatchingEditStateChange(callback) {
            const sel = document.getElementById('me-state');
            const opt = sel.options[sel.selectedIndex];
            const stateId = opt ? opt.getAttribute('data-id') : null;
            const dSel = document.getElementById('me-district');

            if (!stateId) {
                dSel.innerHTML = '<option value="">Select state first</option>';
                if (callback) callback();
                return;
            }

            dSel.innerHTML = '<option value="">Loading districts...</option>';
            API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(function (r) {
                dSel.innerHTML = '<option value="">Select district</option>';
                (r.data || []).forEach(function (d) {
                    const dOpt = document.createElement('option');
                    dOpt.value = d.districtName;
                    dOpt.textContent = d.districtName;
                    dSel.appendChild(dOpt);
                });
                if (callback) callback();
            });
        }

        function findBestOptionIndex(selectEl, targetName) {
            if (!selectEl || !targetName) return -1;
            const target = targetName.trim().toLowerCase();
            for (let i = 0; i < selectEl.options.length; i++) {
                if (selectEl.options[i].value && selectEl.options[i].text.trim().toLowerCase() === target) {
                    return i;
                }
            }
            for (let i = 0; i < selectEl.options.length; i++) {
                const txt = selectEl.options[i].text.trim().toLowerCase();
                if (selectEl.options[i].value && (txt.indexOf(target) !== -1 || target.indexOf(txt) !== -1)) {
                    return i;
                }
            }
            return -1;
        }

        function selectOrAppendOption(selectEl, targetName) {
            if (!selectEl || !targetName) return;
            const idx = findBestOptionIndex(selectEl, targetName);
            if (idx > -1) {
                selectEl.selectedIndex = idx;
            } else {
                const opt = document.createElement('option');
                opt.value = targetName;
                opt.textContent = targetName;
                selectEl.appendChild(opt);
                selectEl.value = targetName;
            }
        }

        function autoSelectMatchingEditStateAndDistrict(stateName, districtName) {
            const stateSel = document.getElementById('me-state');
            if (!stateName) return;
            selectOrAppendOption(stateSel, stateName);
            onMatchingEditStateChange(function () {
                if (districtName) {
                    const distSel = document.getElementById('me-district');
                    selectOrAppendOption(distSel, districtName);
                }
            });
        }

        function checkMatchingMobileDuplicate() {
            const warnEl = document.getElementById('me-dup-warn');
            const mob = (document.getElementById('me-mobile').value || '').trim();
            const leadId = document.getElementById('me-lead-id').value;
            if (!mob || mob.length !== 10 || !/^\d+$/.test(mob)) {
                warnEl.style.display = 'none';
                return;
            }
            const url = (window.CONTEXT_PATH || '') + '/api/admin/leads/check-mobile?mobile=' + encodeURIComponent(mob)
                + (leadId ? '&excludeId=' + encodeURIComponent(leadId) : '');
            API.get(url).then(function (res) {
                if (res && res.message === 'duplicate' && res.data) {
                    const d = res.data;
                    warnEl.textContent = 'Warning: Mobile ' + d.mobile + ' is already linked to Lead #' + d.id + ' (' + (d.name || '—') + ', ' + (d.district || '—') + ').';
                    warnEl.style.display = 'block';
                } else {
                    warnEl.style.display = 'none';
                }
            }).catch(function () {
                warnEl.style.display = 'none';
            });
        }

        function setupMatchingEditAreaAutocomplete() {
            let debounceTimer;
            const areaInput = document.getElementById('me-area');
            const suggestionsBox = document.getElementById('me-area-suggestions');
            if (!areaInput || !suggestionsBox) return;

            areaInput.addEventListener('input', function () {
                clearTimeout(debounceTimer);
                const query = this.value.trim();
                if (query.length < 2) {
                    suggestionsBox.style.display = 'none';
                    return;
                }

                debounceTimer = setTimeout(function () {
                    const url = (window.CONTEXT_PATH || '') + '/api/location/places/autocomplete?q=' + encodeURIComponent(query);
                    fetch(url)
                        .then(function (res) { return res.json(); })
                        .then(function (response) {
                            const data = (response && response.data) ? response.data : (Array.isArray(response) ? response : []);
                            suggestionsBox.innerHTML = '';
                            if (data && data.length > 0) {
                                data.forEach(function (item) {
                                    const div = document.createElement('div');
                                    div.className = 'suggestion-item';
                                    div.style.display = 'flex';
                                    div.style.alignItems = 'flex-start';
                                    div.style.gap = '8px';

                                    const icon = document.createElement('span');
                                    icon.style.fontSize = '13px';
                                    icon.textContent = '📍';

                                    const textWrap = document.createElement('div');
                                    const mainEl = document.createElement('div');
                                    mainEl.style.fontWeight = '600';
                                    mainEl.style.fontSize = '12.5px';
                                    mainEl.textContent = item.mainText || item.description || '';
                                    textWrap.appendChild(mainEl);

                                    if (item.secondaryText) {
                                        const secEl = document.createElement('div');
                                        secEl.style.fontSize = '11px';
                                        secEl.style.color = '#64748b';
                                        secEl.textContent = item.secondaryText;
                                        textWrap.appendChild(secEl);
                                    }

                                    div.appendChild(icon);
                                    div.appendChild(textWrap);

                                    div.onclick = function () {
                                        areaInput.value = item.mainText || item.description || '';
                                        suggestionsBox.style.display = 'none';

                                        if (item.placeId && !item.placeId.startsWith('osm_')) {
                                            const detailUrl = (window.CONTEXT_PATH || '') + '/api/location/places/details?placeId=' + encodeURIComponent(item.placeId);
                                            fetch(detailUrl)
                                                .then(function (r) { return r.json(); })
                                                .then(function (detResp) {
                                                    const det = detResp.data || detResp;
                                                    if (det) {
                                                        if (det.latitude && det.longitude) {
                                                            document.getElementById('me-lat').value = det.latitude;
                                                            document.getElementById('me-lng').value = det.longitude;
                                                            updateMatchingEditCoordsInfo(det.latitude, det.longitude);
                                                        }
                                                        if (det.pincode) {
                                                            document.getElementById('me-pincode').value = det.pincode;
                                                        }
                                                        if (det.state) {
                                                            autoSelectMatchingEditStateAndDistrict(det.state, det.district);
                                                        }
                                                    }
                                                }).catch(function () {});
                                        }
                                    };
                                    suggestionsBox.appendChild(div);
                                });
                                suggestionsBox.style.display = 'block';
                            } else {
                                suggestionsBox.style.display = 'none';
                            }
                        }).catch(function () {
                            suggestionsBox.style.display = 'none';
                        });
                }, 350);
            });

            document.addEventListener('click', function (e) {
                if (!areaInput.contains(e.target) && !suggestionsBox.contains(e.target)) {
                    suggestionsBox.style.display = 'none';
                }
            });
        }

        function saveMatchingLeadEdit(e) {
            e.preventDefault();
            const leadId = parseInt(document.getElementById('me-lead-id').value, 10);
            if (!leadId) return;

            const name = (document.getElementById('me-name').value || '').trim();
            const mobile = (document.getElementById('me-mobile').value || '').trim();
            const work = (document.getElementById('me-work').value || '').trim();
            const state = document.getElementById('me-state').value;
            const district = document.getElementById('me-district').value;
            const address = (document.getElementById('me-address').value || '').trim();

            if (!name) { Toast.err('Customer name is required'); document.getElementById('me-name').focus(); return; }
            if (!mobile || mobile.length !== 10 || !/^\d+$/.test(mobile)) { Toast.err('Valid 10-digit mobile number is required'); document.getElementById('me-mobile').focus(); return; }
            if (!work) { Toast.err('Construction work type is required'); document.getElementById('me-work').focus(); return; }
            if (!state) { Toast.err('Please select a state'); document.getElementById('me-state').focus(); return; }
            if (!district) { Toast.err('Please select a district'); document.getElementById('me-district').focus(); return; }
            if (!address) { Toast.err('Address is required'); document.getElementById('me-address').focus(); return; }
            if (typeof isWorkMonthPickerHalfSelected === 'function' && isWorkMonthPickerHalfSelected('me-work-date')) {
                Toast.warn('Please select both Work Month and Work Year');
                return;
            }

            const workAreaVal = (document.getElementById('me-work-area').value || '').trim();
            const workDateVal = (document.getElementById('me-work-date').value || '').trim();
            const rawLat = document.getElementById('me-lat').value;
            const rawLng = document.getElementById('me-lng').value;
            const latVal = rawLat != null ? String(rawLat).trim() : '';
            const lngVal = rawLng != null ? String(rawLng).trim() : '';

            const leadPayload = {
                customerName: name,
                mobile: mobile,
                alternativeMobile: (document.getElementById('me-alt-mobile').value || '').trim(),
                constructionWork: work,
                budget: (document.getElementById('me-budget').value || '').trim(),
                state: state,
                district: district,
                pincode: (document.getElementById('me-pincode').value || '').trim(),
                address: address,
                area: (document.getElementById('me-area').value || '').trim(),
                source: (document.getElementById('me-source').value || '').trim() || (_matchingEditLead && _matchingEditLead.source) || 'MANUAL',
                workArea: workAreaVal,
                workDate: workDateVal,
                latitude: latVal || null,
                longitude: lngVal || null
            };

            const statusVal = document.getElementById('me-status').value;
            const followUpVal = document.getElementById('me-followup').value;
            const noteVal = document.getElementById('me-note').value;
            const orig = _matchingEditOriginal || {};
            const statusSectionChanged = (statusVal !== orig.status)
                || (followUpVal !== orig.followUpVal)
                || (noteVal !== orig.note);

            const saveBtn = document.getElementById('btn-me-save');
            if (saveBtn) {
                saveBtn.disabled = true;
                saveBtn.textContent = 'Saving...';
            }

            const baseUrl = (window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId;
            let chain = API.put(baseUrl, leadPayload);
            if (statusSectionChanged) {
                chain = chain.then(function () {
                    return API.put(baseUrl + '/status', {
                        status: statusVal,
                        note: noteVal,
                        followUpDate: formatToDDMMYYYY(followUpVal),
                        clearFollowUpDate: !followUpVal,
                        assignmentStatus: (_matchingEditLead && _matchingEditLead.assignmentStatus) ? _matchingEditLead.assignmentStatus : null,
                        workArea: workAreaVal || null,
                        workDate: workDateVal || null,
                        clearWorkDate: !workDateVal
                    });
                });
            }

            chain.then(function () {
                Toast.ok('Lead updated successfully!');
                Modal.close('mod-lead-edit');
                loadLeadQueue();
                const resultsModal = document.getElementById('mod-results');
                if (_matchingEditFromMatch || (resultsModal && resultsModal.classList.contains('show'))) {
                    runMatching(leadId);
                }
            }).catch(function (err) {
                Toast.err('Failed to update lead: ' + err.message);
            }).finally(function () {
                if (saveBtn) {
                    saveBtn.disabled = false;
                    saveBtn.textContent = 'Save Changes';
                }
            });
        }
    </script>
    <style>
        /* Maximum Page Real-Estate Optimization */
        .page-body {
            padding: 8px 12px !important;
        }
        .card {
            margin-bottom: 0 !important;
        }
        .breadcrumb {
            margin-bottom: 6px !important;
        }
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
        
        /* Premium Compact Filter Panel */
        .filter-panel {
            display: flex;
            align-items: center;
            gap: 10px;
            flex-wrap: wrap;
            padding: 6px 12px;
            background: #f8fafc;
            border-bottom: 1px solid #e2e8f0;
            margin-bottom: 8px;
        }
        
        .filter-item {
            display: flex;
            align-items: center;
            gap: 6px;
        }
        
        /* Sleek Status Tabs */
        .filter-tabs {
            display: inline-flex;
            background: #f1f5f9;
            padding: 3px;
            border-radius: 8px;
            border: 1px solid #e2e8f0;
        }
        
        .tab-btn {
            border: none;
            background: transparent;
            font-size: 12.5px;
            font-weight: 500;
            padding: 5px 12px;
            border-radius: 6px;
            cursor: pointer;
            color: #475569;
            transition: all 0.2s ease;
            display: flex;
            align-items: center;
            gap: 6px;
            margin-bottom: 0;
            line-height: 1;
            height: 28px;
        }
        
        .tab-btn:hover {
            color: #0f172a;
            background: rgba(255, 255, 255, 0.4);
        }
        
        .tab-btn.active {
            background: #ffffff;
            color: #0f172a;
            box-shadow: 0 1px 3px rgba(0,0,0,0.08);
            font-weight: 600;
        }
        
        .tab-btn .badge-count {
            font-size: 10px;
            font-weight: 600;
            padding: 1px 5px;
            border-radius: 4px;
            background: #cbd5e1;
            color: #475569;
            transition: all 0.2s ease;
        }
        
        .tab-btn.active .badge-count {
            background: #3b82f6;
            color: #ffffff;
        }

        /* Optimize table for full visibility with locked sticky header */
        #lead-queue .tbl-wrap {
            max-height: calc(100vh - 180px);
            min-height: 580px;
            overflow-y: auto;
            position: relative;
        }
        #lead-queue .tbl-wrap::-webkit-scrollbar {
            width: 6px;
            height: 6px;
        }
        #lead-queue .tbl-wrap::-webkit-scrollbar-track {
            background: transparent;
        }
        #lead-queue .tbl-wrap::-webkit-scrollbar-thumb {
            background: #cbd5e1;
            border-radius: 3px;
        }
        #lead-queue .tbl-wrap::-webkit-scrollbar-thumb:hover {
            background: #94a3b8;
        }
        #lead-queue .tbl-wrap table {
            width: 100%;
            table-layout: fixed;
            border-collapse: collapse;
        }
        #lead-queue .tbl-wrap th {
            position: sticky;
            top: 0;
            background: #ffffff;
            z-index: 10;
            box-shadow: inset 0 -1.5px 0 #e2e8f0;
        }
        #lead-queue .tbl-wrap th,
        #lead-queue .tbl-wrap td {
            white-space: normal !important;
            word-break: break-word;
            vertical-align: top;
            padding: 5px 8px !important;
            font-size: 12px;
            line-height: 1.25;
        }
        /* Column Width Allocations */
        #lead-queue .tbl-wrap th:nth-child(1),
        #lead-queue .tbl-wrap td:nth-child(1) { width: 55px; } /* ID */
        #lead-queue .tbl-wrap th:nth-child(2),
        #lead-queue .tbl-wrap td:nth-child(2) { width: 22%; } /* Customer */
        #lead-queue .tbl-wrap th:nth-child(3),
        #lead-queue .tbl-wrap td:nth-child(3) { width: 18%; } /* Location */
        #lead-queue .tbl-wrap th:nth-child(4),
        #lead-queue .tbl-wrap td:nth-child(4) { width: 23%; } /* Work Details */
        #lead-queue .tbl-wrap th:nth-child(5),
        #lead-queue .tbl-wrap td:nth-child(5) { width: 23%; } /* Reminder and Contractor */
        #lead-queue .tbl-wrap th:nth-child(6),
        #lead-queue .tbl-wrap td:nth-child(6) { width: 85px; text-align: center; } /* Status */
        #lead-queue .tbl-wrap th:nth-child(7),
        #lead-queue .tbl-wrap td:nth-child(7) { width: 112px; text-align: center; } /* Action */
        #lead-queue .tbl-wrap td:nth-child(4) { width: 22%; } /* Work Details */
        #lead-queue .tbl-wrap th:nth-child(5),
        #lead-queue .tbl-wrap td:nth-child(5) { width: 22%; } /* Reminder and Contractor */
        #lead-queue .tbl-wrap th:nth-child(6),
        #lead-queue .tbl-wrap td:nth-child(6) { width: 85px; text-align: center; } /* Status */
        #lead-queue .tbl-wrap th:nth-child(7),
        #lead-queue .tbl-wrap td:nth-child(7) { width: 120px; text-align: center; } /* Action */

        .me-grid-3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
        .me-grid-2 { display: grid; grid-template-columns: 1.2fr 1fr; gap: 10px; }
        .me-grid-4 { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10px; }
        @media (max-width: 720px) {
            .me-grid-3, .me-grid-2, .me-grid-4 { grid-template-columns: 1fr; }
        }
        .suggestions-box {
            position: absolute;
            top: 100%;
            left: 0;
            right: 0;
            background: #ffffff;
            border: 1px solid var(--border);
            border-radius: 8px;
            z-index: 1000;
            max-height: 190px;
            overflow-y: auto;
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
            display: none;
        }
        .suggestion-item {
            padding: 8px 10px;
            cursor: pointer;
            border-bottom: 1px solid #f1f5f9;
        }
        .suggestion-item:last-child { border-bottom: none; }
        .suggestion-item:hover { background: #f8fafc; }

        /* Centered status and action columns */
        #lead-queue .tbl-wrap td:nth-child(6),
        #lead-queue .tbl-wrap td:nth-child(7) {
            text-align: center;
        }

        /* Styling for address and notes to allow controlled line wrap or clean look */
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

        /* Edit Follow-up Button Styling */
        .btn-edit-follow {
            display: inline-flex;
            align-items: center;
            gap: 3px;
            font-size: 11px;
            color: var(--primary);
            font-weight: 600;
            background: transparent;
            border: none;
            cursor: pointer;
            padding: 2px 6px;
            border-radius: 4px;
            transition: var(--transition-fast);
        }
        .btn-edit-follow:hover {
            background: var(--primary-light);
            color: var(--primary-dark);
        }

        /* Smart Matching Inline Edit Modal Layout */
        .me-layout {
            display: grid;
            grid-template-columns: 1.35fr 1fr;
            gap: 14px;
            align-items: start;
        }
        .me-panel {
            background: #f8fafc;
            border: 1px solid #e2e8f0;
            border-radius: 10px;
            padding: 12px 13px;
        }
        .me-panel .form-row {
            margin-bottom: 8px;
        }
        .me-panel .form-input {
            width: 100%;
            box-sizing: border-box;
        }
        .me-panel-status {
            background: #f8fafc;
            border-color: #dbeafe;
        }
        .me-panel-title {
            font-size: 12.5px;
            font-weight: 700;
            color: #1e293b;
            margin-bottom: 10px;
            padding-bottom: 6px;
            border-bottom: 1px solid #e2e8f0;
        }
        .me-grid-3 {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 8px;
        }
        .me-grid-2 {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 8px;
        }
        .me-suggestions-box {
            display: none;
            position: absolute;
            top: 100%;
            left: 0;
            right: 0;
            background: #ffffff;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            box-shadow: 0 10px 25px rgba(15, 23, 42, 0.14);
            max-height: 200px;
            overflow-y: auto;
            z-index: 1250;
            margin-top: 2px;
        }
        .me-suggestion-item {
            padding: 7px 10px;
            cursor: pointer;
            border-bottom: 1px solid #f1f5f9;
        }
        .me-suggestion-item:hover {
            background: #eef2ff;
        }
        @media (max-width: 820px) {
            .me-layout, .me-grid-3, .me-grid-2 {
                grid-template-columns: 1fr;
            }
        }
    </style>
</body>
</html>
