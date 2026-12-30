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
                    gap: 14px;
                    padding: 4px 0;
                    flex-wrap: wrap;
                }
            
                .lead-avatar {
                    width: 46px;
                    height: 46px;
                    border-radius: 12px;
                    background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
                    color: white;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    font-weight: 800;
                    font-size: 19px;
                    box-shadow: 0 6px 12px rgba(99, 102, 241, 0.2);
                    border: 2px solid #fff;
                }
            
                .lead-header-info {
                    flex: 1;
                    min-width: 200px;
                }
            
                .lead-name {
                    font-size: 20px;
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
                    margin: 12px 0;
                }
            
                .info-grid {
                    display: grid;
                    grid-template-columns: repeat(auto-fill, minmax(185px, 1fr));
                    gap: 10px;
                }
            
                .info-card-item {
                    background: rgba(255, 255, 255, 0.5);
                    border: 1px solid rgba(0, 0, 0, 0.04);
                    border-radius: 10px;
                    padding: 10px 12px;
                    transition: all 0.2s ease;
                }

                .detail-grid-2col {
                    display: grid;
                    grid-template-columns: minmax(0, 1.65fr) minmax(0, 1fr);
                    gap: 18px;
                    align-items: start;
                }
                .detail-grid-2col > .card {
                    min-width: 0;
                    max-width: 100%;
                    overflow: hidden;
                    transform: none !important;
                }
                .detail-grid-2col > .card:hover {
                    transform: none !important;
                }
                #assignment-list {
                    width: 100%;
                    max-width: 100%;
                    overflow-x: auto;
                    overflow-y: visible;
                    -webkit-overflow-scrolling: touch;
                }
                #assignment-list table.modern-table {
                    width: 100%;
                    min-width: 640px;
                    table-layout: auto;
                }
                #assignment-list table.modern-table th {
                    padding: 11px 10px;
                    font-size: 10.5px;
                    white-space: nowrap;
                }
                #assignment-list table.modern-table td {
                    padding: 10px 10px;
                    font-size: 12.5px;
                    vertical-align: middle;
                }
                .detail-grid-2col .timeline-content {
                    word-break: break-word;
                    overflow-wrap: anywhere;
                }
                @media (max-width: 1240px) {
                    .detail-grid-2col {
                        grid-template-columns: minmax(0, 1fr) !important;
                    }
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

                /* ── Unified Lead Edit & Status Popup Modal Styles (Compact Single-View, Zero-Scroll) ── */
                .modal-unified-dialog {
                    width: 1260px !important;
                    max-width: 97vw !important;
                    max-height: 97vh !important;
                    border-radius: 12px !important;
                    overflow: hidden;
                    box-shadow: 0 25px 50px -12px rgba(15, 23, 42, 0.35) !important;
                }

                .modal-unified-dialog .modal-hd {
                    padding: 6px 14px !important;
                    background: #ffffff;
                    border-bottom: 1px solid #e2e8f0;
                }

                .modal-unified-dialog .modal-bd {
                    padding: 8px 14px !important;
                    max-height: calc(97vh - 76px);
                    overflow-y: auto;
                }

                .unified-form-grid {
                    display: grid;
                    grid-template-columns: 1.45fr 1fr;
                    gap: 12px;
                    align-items: stretch;
                }

                @media (max-width: 760px) {
                    .unified-form-grid {
                        grid-template-columns: 1fr;
                        gap: 10px;
                    }
                }

                .modal-unified-dialog .form-row {
                    margin-bottom: 3px !important;
                }

                .modal-unified-dialog .form-label {
                    font-size: 10.5px !important;
                    font-weight: 600 !important;
                    color: #475569 !important;
                    margin-bottom: 1px !important;
                    display: block;
                    line-height: 1.15;
                }

                .modal-unified-dialog .form-label.req::after {
                    content: " *";
                    color: #ef4444;
                }

                .modal-unified-dialog .form-input {
                    height: 28px !important;
                    padding: 2px 7px !important;
                    font-size: 12px !important;
                    border-radius: 6px !important;
                    border: 1px solid #cbd5e1 !important;
                    box-sizing: border-box;
                    width: 100%;
                    transition: all 0.15s ease;
                }

                .modal-unified-dialog select.form-input {
                    padding-top: 1px !important;
                    padding-bottom: 1px !important;
                }

                .modal-unified-dialog .form-input:focus {
                    border-color: #6366f1 !important;
                    box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.15) !important;
                    outline: none;
                }

                .modal-unified-dialog textarea.form-input {
                    height: 40px !important;
                    min-height: 40px !important;
                    resize: vertical;
                    line-height: 1.3;
                }

                .fields-3col-compact {
                    display: grid;
                    grid-template-columns: repeat(3, minmax(0, 1fr));
                    gap: 6px;
                }

                .fields-2col-compact {
                    display: grid;
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                    gap: 6px;
                }

                @media (max-width: 600px) {
                    .fields-3col-compact, .fields-2col-compact {
                        grid-template-columns: 1fr !important;
                    }
                }

                .section-box-header {
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    padding-bottom: 4px !important;
                    border-bottom: 1.5px solid #e2e8f0;
                    margin-bottom: 4px !important;
                    gap: 6px;
                    flex-wrap: wrap;
                }

                .section-box-title {
                    display: flex;
                    align-items: center;
                    gap: 6px;
                    font-size: 13px;
                    font-weight: 700;
                    color: #1e293b;
                }

                .status-mgmt-box {
                    background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
                    border: 1px solid #e2e8f0;
                    border-radius: 10px;
                    padding: 8px 12px !important;
                    display: flex;
                    flex-direction: column;
                    gap: 4px !important;
                    height: 100%;
                    box-sizing: border-box;
                }

                .btn-action-save {
                    border: 1.5px solid #6366f1 !important;
                    color: #4338ca !important;
                    background: #eef2ff !important;
                    font-weight: 700 !important;
                    padding: 5px 12px !important;
                    font-size: 12px !important;
                    border-radius: 7px !important;
                    display: inline-flex !important;
                    align-items: center !important;
                    gap: 5px !important;
                    cursor: pointer;
                    white-space: nowrap;
                    transition: all 0.15s ease;
                }
                .btn-action-save:hover {
                    background: #e0e7ff !important;
                    border-color: #4f46e5 !important;
                    transform: translateY(-1px);
                    box-shadow: 0 3px 8px rgba(99, 102, 241, 0.18);
                }

                .btn-action-status {
                    background: linear-gradient(135deg, #059669 0%, #10b981 100%) !important;
                    border: none !important;
                    color: #ffffff !important;
                    font-weight: 700 !important;
                    padding: 5px 13px !important;
                    font-size: 12px !important;
                    border-radius: 7px !important;
                    display: inline-flex !important;
                    align-items: center !important;
                    gap: 5px !important;
                    cursor: pointer;
                    white-space: nowrap;
                    box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25) !important;
                    transition: all 0.15s ease;
                }
                .btn-action-status:hover {
                    background: linear-gradient(135deg, #047857 0%, #059669 100%) !important;
                    transform: translateY(-1px);
                    box-shadow: 0 4px 12px rgba(16, 185, 129, 0.32) !important;
                }

                .modal-unified-dialog #edit-map {
                    width: 100%;
                    height: 76px !important;
                    border-radius: 8px;
                    background: #f1f5f9;
                    transition: height 0.2s ease;
                }
                .modal-unified-dialog.map-expanded #edit-map {
                    height: 165px !important;
                }

                .btn-close-lead {
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    width: 34px;
                    height: 34px;
                    border-radius: 9px;
                    border: 1.5px solid #fca5a5;
                    background: #fef2f2;
                    color: #dc2626;
                    font-size: 16px;
                    font-weight: 700;
                    line-height: 1;
                    cursor: pointer;
                    box-shadow: 0 2px 6px rgba(220, 38, 38, 0.12);
                    transition: all 0.15s ease;
                    flex-shrink: 0;
                }
                .btn-close-lead:hover {
                    background: #dc2626;
                    border-color: #dc2626;
                    color: #ffffff;
                    transform: scale(1.05);
                }
                html.in-iframe .btn-close-lead {
                    display: none !important;
                }
            </style>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <div class="smart-back-bar">
                                <button type="button" id="btn-smart-back" onclick="smartBack(event)" class="btn-smart-back">
                                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M19 12H5"/><polyline points="12 19 5 12 12 5"/></svg>
                                    <span id="smart-back-label">Back to Leads</span>
                                </button>
                                <div style="display: flex; align-items: center; gap: 12px; margin-left: auto;">
                                    <div class="breadcrumb" style="margin-bottom: 0 !important;">
                                        <a href="${pageContext.request.contextPath}/admin/dashboard">Home</a>
                                        <span class="sep">/</span>
                                        <a id="bc-leads-link" href="${pageContext.request.contextPath}/admin/leads" onclick="smartBack(event)">Leads</a>
                                        <span class="sep">/</span>
                                        <span id="bc-id">—</span>
                                    </div>
                                    <button type="button" id="btn-close-lead" onclick="closeLeadView(event)" class="btn-close-lead" title="Close Lead View" aria-label="Close Lead View">
                                        &#10005;
                                    </button>
                                </div>
                            </div>

                            <!-- Loading -->
                            <div id="loading" class="spin-wrap">
                                <div class="spin"></div>&nbsp; Loading lead...
                            </div>
                            
                            <!-- Content -->
                            <div id="content" style="display:none">

                                <!-- Info card -->
                                <div class="card lead-profile-card" style="margin-bottom: 16px;">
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
                                                <button class="btn btn-outline btn-sm" id="btn-open-edit-status" onclick="openEditModal()" title="Edit Lead &amp; Update Status" style="border-color: #c7d2fe; color: #4338ca; background: #eef2ff;">
                                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                        <path d="M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z"></path>
                                                    </svg>
                                                    Edit &amp; Status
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
                                
                                <div class="detail-grid detail-grid-2col">
                                 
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

                <!-- Unified Edit Lead & Change Status Popup Modal -->
                <div class="modal-bg" id="mod-unified-lead" data-static-backdrop="true">
                    <div class="modal modal-unified-dialog">
                        <div class="modal-hd">
                            <div style="display: flex; align-items: center; gap: 10px;">
                                <div style="width: 30px; height: 30px; border-radius: 8px; background: linear-gradient(135deg, #4f46e5 0%, #06b6d4 100%); display: flex; align-items: center; justify-content: center; color: white; font-size: 15px; box-shadow: 0 2px 6px rgba(79, 70, 229, 0.25);">
                                    ⚡
                                </div>
                                <div>
                                    <div class="modal-title" style="font-size: 14.5px; font-weight: 700; color: var(--slate-900); line-height: 1.2;">
                                        Edit Lead &amp; Update Status
                                    </div>
                                    <div style="font-size: 11px; color: #64748b; margin-top: 1px;">
                                        Lead #<span id="unified-lead-num">—</span> • <span id="unified-lead-time">Ready to edit</span>
                                    </div>
                                </div>
                            </div>
                            <div class="modal-x" onclick="Modal.close('mod-unified-lead')" title="Close">&#10005;</div>
                        </div>

                        <div class="modal-bd">
                            <div class="unified-form-grid">
                                
                                <!-- Left Column: Edit Lead Details (Compact 3-column rows) -->
                                <div class="unified-col" id="section-lead-details" style="display: flex; flex-direction: column; gap: 4px;">
                                    <div class="section-box-header">
                                        <div class="section-box-title">
                                            <span>📋</span> Edit Lead Information
                                        </div>
                                    </div>

                                    <!-- Row 1: Name, Mobile, Alt Mobile (3-col) -->
                                    <div class="fields-3col-compact">
                                        <div class="form-row">
                                            <label class="form-label req">Customer Name</label>
                                            <input type="text" id="el-name" class="form-input" placeholder="Customer name">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Mobile</label>
                                            <input type="text" id="el-mobile" class="form-input" placeholder="10-digit mobile" onblur="checkMobileDuplicate()">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Alt Mobile</label>
                                            <input type="text" id="el-alt-mobile" class="form-input" placeholder="Alternative mobile">
                                        </div>
                                    </div>

                                    <!-- Row 2: Construction Work, Budget, Source (3-col) -->
                                    <div class="fields-3col-compact">
                                        <div class="form-row">
                                            <label class="form-label req">Construction Work</label>
                                            <input type="text" id="el-work" class="form-input" placeholder="e.g. Residential">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Budget</label>
                                            <input type="text" id="el-budget" class="form-input" placeholder="e.g. 20 Lakhs">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Source</label>
                                            <input type="text" id="el-source" class="form-input" placeholder="e.g. Website, Walk-in">
                                        </div>
                                    </div>

                                    <!-- Row 3: State, District, Pincode (3-col) -->
                                    <div class="fields-3col-compact">
                                        <div class="form-row">
                                            <label class="form-label req">State</label>
                                            <select id="el-state" class="form-input" onchange="onEditStateChange()">
                                                <option value="">Select state</option>
                                            </select>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">District</label>
                                            <select id="el-district" class="form-input">
                                                <option value="">Select state first</option>
                                            </select>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Pincode</label>
                                            <input type="text" id="el-pincode" class="form-input" placeholder="6-digit pincode">
                                        </div>
                                    </div>

                                    <!-- Row 4: Address (55%) & Local Area (45%) -->
                                    <div style="display: grid; grid-template-columns: 1.25fr 1fr; gap: 8px;">
                                        <div class="form-row">
                                            <label class="form-label req">Address</label>
                                            <input type="text" id="el-address" class="form-input" placeholder="Full address, house/plot no, street...">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Local Area (Search Map)</label>
                                            <div style="position: relative;">
                                                <input type="text" id="el-area" class="form-input" placeholder="Search area or locality...">
                                                <div id="el-area-suggestions" class="suggestions-box"></div>
                                            </div>
                                        </div>
                                    </div>

                                    <!-- Row 5: Coordinates & Compact Map -->
                                    <div class="form-row" style="margin-bottom: 0 !important;">
                                        <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 2px; gap: 8px;">
                                            <div id="el-loc-display" class="loc-info" style="display:none; margin-top: 0;">
                                                <span style="color: #10b981; font-weight: 700; font-size: 11px;">✓ Pinned:</span>
                                                <span style="font-size: 10.5px;"><b>Lat:</b> <span id="el-v-lat"></span>, <b>Lng:</b> <span id="el-v-lng"></span></span>
                                                <input type="hidden" id="el-lat">
                                                <input type="hidden" id="el-lng">
                                            </div>
                                            <div style="margin-left: auto; display: flex; align-items: center; gap: 8px;">
                                                <span style="font-size: 10px; color: #94a3b8;">Drag pin to adjust location</span>
                                                <button type="button" id="btn-toggle-edit-map" onclick="toggleUnifiedMapSize()" style="border: 1px solid #cbd5e1; background: #ffffff; color: #475569; border-radius: 5px; font-size: 10px; font-weight: 600; padding: 1px 6px; cursor: pointer;">Expand Map</button>
                                            </div>
                                        </div>
                                        <div class="map-card" style="margin-top: 0; border-radius: 8px;">
                                            <div id="edit-map"></div>
                                        </div>
                                    </div>
                                </div>

                                <!-- Right Column: Status & Follow-Up Management (Compact 2-column rows) -->
                                <div class="unified-col" id="section-status-mgmt">
                                    <div class="status-mgmt-box">
                                        <div class="section-box-header" style="border-bottom-color: #e2e8f0;">
                                            <div class="section-box-title">
                                                <span>⚡</span> Change Lead Status
                                            </div>
                                        </div>

                                        <!-- Row 1: Lead Status & Follow-up Date -->
                                        <div class="fields-2col-compact">
                                            <div class="form-row">
                                                <label class="form-label req">Lead Status</label>
                                                <select id="sp-status" class="form-input" style="font-weight: 600;">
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
                                                <input type="date" id="sp-followup" class="form-input">
                                            </div>
                                        </div>

                                        <!-- Row 2: Assignment Status & Work Area -->
                                        <div class="fields-2col-compact">
                                            <div class="form-row">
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
                                            <div class="form-row">
                                                <label class="form-label">Work Area (Sq. ft)</label>
                                                <input type="text" id="sp-work-area" class="form-input" placeholder="e.g. 1500">
                                            </div>
                                        </div>

                                        <!-- Row 3: Work Month/Year & Quick tip -->
                                        <div class="fields-2col-compact">
                                            <div class="form-row">
                                                <label class="form-label">Work Month/Year</label>
                                                <input type="text" id="sp-work-date" class="form-input" placeholder="e.g. MM/YYYY">
                                            </div>
                                            <div class="form-row" style="display: flex; flex-direction: column; justify-content: flex-end;">
                                                <div style="font-size: 11px; color: #64748b; line-height: 1.35; padding: 4px 6px; background: rgba(255, 255, 255, 0.7); border-radius: 6px; border: 1px dashed #cbd5e1;">
                                                    💡 Appends to History automatically.
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Row 4: Status Note -->
                                        <div class="form-row" style="margin-bottom: 0 !important;">
                                            <label class="form-label">Status Note / Remarks</label>
                                            <div id="sp-existing-note-wrap" style="display:none; font-size:11px; color:#475569; background:#f8fafc; border:1px solid #e2e8f0; border-radius:6px; padding:4px 8px; margin-bottom:4px; line-height:1.35;">
                                                <strong>Current Note:</strong> <span id="sp-existing-note-text"></span>
                                            </div>
                                            <textarea id="sp-note" class="form-input" rows="2" placeholder="Enter reason, progress notes, customer feedback..."></textarea>
                                        </div>
                                    </div>
                                </div>

                            </div>
                        </div>

                        <!-- Modal Footer with Single Save & Close Buttons -->
                        <div class="modal-ft" style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 8px; background: #f8fafc; border-top: 1px solid #e2e8f0; padding: 7px 14px; border-bottom-left-radius: 12px; border-bottom-right-radius: 12px;">
                            <div style="font-size: 11px; color: #64748b; display: flex; align-items: center; gap: 6px;">
                                <span>🔒 Edit details &amp; status side-by-side without scrolling</span>
                            </div>
                            <div style="display: flex; align-items: center; gap: 8px;">
                                <button type="button" class="btn btn-outline" style="padding: 5px 14px; font-size: 12px;" onclick="Modal.close('mod-unified-lead')">Close</button>
                                <button type="button" class="btn btn-primary" id="btn-unified-save" onclick="submitUnifiedSave()" style="padding: 6px 18px; font-size: 12.5px; font-weight: 700; display: inline-flex; align-items: center; gap: 6px;">
                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z"></path><polyline points="17 21 17 13 7 13 7 21"></polyline><polyline points="7 3 7 8 15 8"></polyline></svg>
                                    Save
                                </button>
                            </div>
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
                    initSmartBackButton();
                    if (typeof initWorkMonthPicker === 'function') {
                        initWorkMonthPicker('sp-work-date');
                    }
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

                function getSmartReturnInfo() {
                    var ctx = window.CONTEXT_PATH || '';
                    var defaultUrl = ctx + '/admin/leads';
                    var url = '';
                    var usedSavedUrl = false;
                    var savedReturn = sessionStorage.getItem('leads_return_url') || '';

                    try {
                        var params = new URLSearchParams(window.location.search);
                        var rParam = params.get('returnUrl');
                        if (rParam && (rParam.indexOf('/') === 0 || rParam.indexOf(window.location.origin) === 0)) {
                            url = rParam;
                        }
                    } catch (e) {}

                    if (!url && document.referrer) {
                        try {
                            var ref = new URL(document.referrer);
                            var isSameOrigin = ref.origin === window.location.origin;
                            var isDetailPage = /\/admin\/(leads|contractors|employees)\/\d+\/?$/.test(ref.pathname);
                            var isCreatePage = /\/admin\/leads\/create\/?$/.test(ref.pathname);
                            if (isSameOrigin && ref.pathname.indexOf('/admin/') !== -1 && !isDetailPage && !isCreatePage) {
                                if (savedReturn) {
                                    try {
                                        var savedObj = new URL(savedReturn, window.location.origin);
                                        if (savedObj.pathname === ref.pathname && !ref.search && savedObj.search) {
                                            url = savedObj.href;
                                            usedSavedUrl = true;
                                        }
                                    } catch (e2) {}
                                }
                                if (!url) {
                                    url = ref.href;
                                    sessionStorage.setItem('leads_return_url', url);
                                    if (savedReturn === url) usedSavedUrl = true;
                                }
                            }
                        } catch (e) {}
                    }

                    if (!url && savedReturn) {
                        url = savedReturn;
                        usedSavedUrl = true;
                    }
                    if (!url) {
                        url = sessionStorage.getItem('leads_last_url') || defaultUrl;
                    }

                    var label = usedSavedUrl ? (sessionStorage.getItem('leads_return_label') || '') : '';
                    if (!label) {
                        try {
                            var uObj = new URL(url, window.location.origin);
                            var p = uObj.pathname;
                            var sp = uObj.searchParams;
                            var pg = parseInt(sp.get('page'), 10);
                            var pgSuffix = (!isNaN(pg) && pg > 0) ? (' (Page ' + pg + ')') : '';
                            if (p.indexOf('/admin/leads/matching') !== -1) {
                                var tab = sp.get('tab');
                                label = (tab && tab !== 'ALL' ? ('Smart Matching - ' + tab) : 'Smart Matching') + pgSuffix;
                            } else if (p.indexOf('/admin/leads/follow-ups') !== -1) {
                                label = 'Reminders';
                            } else if (p.indexOf('/admin/leads/work-tracking') !== -1) {
                                label = 'Work Tracking';
                            } else if (p.indexOf('/admin/dashboard') !== -1) {
                                label = 'Dashboard';
                            } else {
                                var st = sp.get('status');
                                var ast = sp.get('assignStatus');
                                if (ast === 'SENT') label = 'Assigned Leads' + pgSuffix;
                                else if (st) label = st.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, function(ch) { return ch.toUpperCase(); }) + ' Leads' + pgSuffix;
                                else label = 'All Leads' + pgSuffix;
                            }
                        } catch (e) {
                            label = 'Leads';
                        }
                    }

                    return { url: url, label: 'Back to ' + label };
                }

                function initSmartBackButton() {
                    var btn = document.getElementById('btn-smart-back');
                    var lbl = document.getElementById('smart-back-label');
                    var bcLink = document.getElementById('bc-leads-link');

                    if (window.self !== window.top && window.parent && window.parent.DetailPopup) {
                        if (lbl) lbl.textContent = 'Back to List';
                        return;
                    }

                    var info = getSmartReturnInfo();
                    if (lbl) lbl.textContent = info.label;
                    if (bcLink && info.url) bcLink.href = info.url;
                    if (btn && info.url) btn.title = info.label;
                }

                function smartBack(e) {
                    if (e) e.preventDefault();
                    if (window.self !== window.top && window.parent && window.parent.DetailPopup) {
                        window.parent.DetailPopup.close();
                        return;
                    }
                    var info = getSmartReturnInfo();
                    window.location.href = info.url;
                }

                function closeLeadView(e) {
                    if (e) e.preventDefault();
                    if (window.self !== window.top && window.parent && window.parent.DetailPopup) {
                        window.parent.DetailPopup.close();
                        return;
                    }
                    var hasExplicitReturn = false;
                    try {
                        var sp = new URLSearchParams(window.location.search);
                        hasExplicitReturn = !!sp.get('returnUrl');
                    } catch (err) {}
                    if (!hasExplicitReturn && !document.referrer && !sessionStorage.getItem('leads_return_url') && window.opener && window.history.length <= 1) {
                        window.close();
                        return;
                    }
                    smartBack(e);
                }

                var lastLoadedHistoryItems = null;

                function loadLead() {
                    // Fetch lead, history, and assignments in parallel to eliminate request waterfall
                    var leadPromise = API.get('/api/admin/leads/' + LEAD_ID);
                    loadHistory();
                    loadAssignments();

                    leadPromise.then(function (r) {
                        currentLead = r.data;
                        renderLead(r.data);
                        if (lastLoadedHistoryItems) {
                            renderHistoryItems(lastLoadedHistoryItems);
                        }
                        document.getElementById('loading').style.display = 'none';
                        document.getElementById('content').style.display = 'block';
                        try {
                            if (new URLSearchParams(window.location.search).get('openEdit') === 'true') {
                                setTimeout(function () { openEditModal(); }, 50);
                            }
                        } catch (e) {}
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
                                    + '<thead><tr><th style="width: 46px; text-align: center;">Rank</th><th style="width: 72px;">Assign ID</th><th style="min-width: 130px;">Contractor Name</th><th style="width: 98px;">Assigned Date</th><th style="min-width: 120px;">Contractor Update</th><th style="min-width: 120px; text-align: center;">Action</th><th style="width: 88px;">Status</th></tr></thead>'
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

                                        var isSiteFinalRow = a.contractorAction === 'SITE_FINAL';
                                        var siteFinalBtn = (a.assignmentStatus === 'ACCEPTED' || a.assignmentStatus === 'SENT' || a.assignmentStatus === 'SEND')
                                            ? '<button class="btn btn-xs ' + (isSiteFinalRow ? 'btn-success' : 'btn-outline') + '" style="' + (isSiteFinalRow ? '' : 'border-color:#10b981;color:#059669;') + '" onclick="toggleAssignmentSiteFinal(' + a.id + ', ' + (!isSiteFinalRow) + ')">' + (isSiteFinalRow ? 'Unmark Final' : 'Site Final') + '</button>'
                                            : '';

                                        var actionHtml = '<div style="display:flex; align-items:center; justify-content:center; gap:6px; flex-wrap:wrap;">' + chatBtn + siteFinalBtn + recallBtn + '</div>';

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

                                        var inactiveReason = resolveContractorInactiveReason(a);
                                        var newTagHtml = renderNewContractorTagHtml(a);
                                        var otherDistTagHtml = (typeof renderOtherDistrictTagHtml === 'function') ? renderOtherDistrictTagHtml(a) : '';
                                        var rowStyle = inactiveReason
                                            ? ' style="background:#fef2f2;"'
                                            : (a.otherDistrict ? ' style="background:#fffbeb;"' : '');
                                        var contractorCellHtml = inactiveReason
                                            ? '<a href="' + (window.CONTEXT_PATH || '') + '/admin/contractors/' + a.contractorId + '" style="text-decoration:none; color:#dc2626; font-weight:700;">' + esc(a.contractorName || '???') + ' <span style="font-weight:700;">[' + esc(inactiveReason) + ']</span></a>' + (otherDistTagHtml ? ' ' + otherDistTagHtml : '')
                                            : '<a href="' + (window.CONTEXT_PATH || '') + '/admin/contractors/' + a.contractorId + '" style="text-decoration:none; color:inherit;" class="fw-semibold text-primary">' + esc(a.contractorName || '???') + '</a>' + (newTagHtml ? ' ' + newTagHtml : '') + (otherDistTagHtml ? ' ' + otherDistTagHtml : '');

                                        return '<tr' + rowStyle + '>'
                                            + '<td style="text-align: center;">' + arrowBtn + '</td>'
                                            + '<td><span class="muted small">#' + a.id + '</span></td>'
                                            + '<td class="fw">' + contractorCellHtml + '</td>'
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

                    function toggleAssignmentSiteFinal(assignmentId, siteFinal) {
                        var msg = siteFinal ? 'Mark this assignment as Site Final (Admin)?' : 'Remove Site Final from this assignment?';
                        if (!confirm(msg)) return;
                        API.put('/api/admin/contractors/assignments/' + assignmentId + '/site-final', { siteFinal: siteFinal })
                            .then(function () {
                                Toast.ok(siteFinal ? 'Marked Site Final!' : 'Site Final removed');
                                loadLead();
                            })
                            .catch(function (e) {
                                Toast.err(e.message || 'Failed to update Site Final');
                            });
                    }

                function renderLead(l) {
                    document.getElementById('bc-id').textContent = 'Lead #' + l.id;
                    document.getElementById('topbar-title').textContent = 'Lead #' + l.id;
                    document.getElementById('d-name').textContent = l.customerName;
                    document.getElementById('d-avatar').textContent = l.customerName ? l.customerName.charAt(0).toUpperCase() : 'L';
                    document.getElementById('d-id-badge').textContent = 'Lead #' + l.id;
                    document.getElementById('d-badge').innerHTML = badgeHtml(l.status);
                    setSelectOptionSafe(document.getElementById('sp-status'), l.status);

                    function formatPhoneHtml(num) {
                        if (!num) return esc('—');
                        var clean = String(num).trim();
                        if (!clean || clean === '—' || clean.indexOf('*') !== -1) return esc(clean || '—');
                        return '<a href="tel:' + esc(clean) + '" style="color:#4f46e5; text-decoration:none; font-weight:600; display:inline-flex; align-items:center; gap:6px;" title="Call ' + esc(clean) + '">' + esc(clean) + ' <span style="font-size:11px; background:#eef2ff; padding:1px 6px; border-radius:4px;">Call</span></a>';
                    }

                    var items = [
                        { label: 'Mobile', val: formatPhoneHtml(l.mobile), isHtml: true, icon: '📱' },
                        { label: 'Alternative Mobile', val: formatPhoneHtml(l.alternativeMobile), isHtml: true, icon: '📞' },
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
                        {
                            label: 'Finalized Contractor',
                            val: (l.finalizedContractorName && l.finalizedContractorName !== '—')
                                ? (l.finalizedContractorStatusReason
                                    ? '<span style="color:#dc2626;font-weight:700;">' + esc(l.finalizedContractorName) + ' [' + esc(l.finalizedContractorStatusReason) + ']</span>'
                                    : (esc(l.finalizedContractorName) + (l.finalizedContractorIsNew ? ' ' + renderNewContractorTagHtml({ isNewContractor: true }) : '')))
                                : 'Not Finalized yet',
                            isHtml: true,
                            icon: '🏆'
                        },
                        { label: 'Distance', val: l.distanceKm != null ? (l.distanceKm + ' km') : '—', icon: '📏' }
                    ];

                    document.getElementById('info-list').innerHTML = items.map(function (item) {
                        var valHtml = item.isHtml ? item.val : esc(item.val || '—');
                        return '<div class="info-card-item">'
                            + '  <div class="info-card-label">' + item.icon + ' ' + esc(item.label) + '</div>'
                            + '  <div class="info-card-value">' + valHtml + '</div>'
                            + '</div>';
                    }).join('');

                    populateUnifiedForm(l);
                }

                function renderHistoryItems(items) {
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
                }

                function loadHistory() {
                    API.get('/api/admin/leads/' + LEAD_ID + '/history').then(function (r) {
                        lastLoadedHistoryItems = r.data || [];
                        renderHistoryItems(lastLoadedHistoryItems);
                    }).catch(function () {
                        var tl = document.getElementById('timeline');
                        if (tl) tl.innerHTML = '<div class="muted small">Failed to load history</div>';
                    });
                }

                /* ── Matching Contractors Popup ── */
                var matchActiveLeadId = null;
                var matchCurrentLead = null;
                var matchCurrentContractors = [];
                var matchAssignedContractorIds = [];
                var matchAssignments = [];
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
                        matchAssignments = assignments;
                        matchAssignedContractorIds = assignments
                            .filter(function(a) { return a.assignmentStatus !== 'RECALLED'; })
                            .map(function(a) { return a.contractorId; });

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
                            if (typeof matchesContractorSearchQuery === 'function') {
                                return matchesContractorSearchQuery(c, query);
                            }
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
                        var assignment = matchAssignments.find(function(a) { return a.contractorId === c.id && a.assignmentStatus !== 'RECALLED'; });
                        var isSent = !!assignment || matchAssignedContractorIds.includes(c.id);
                        var inactiveReason = resolveContractorInactiveReason(c, assignment);
                        var isUnavailable = (c.contractorAvailable === false) || !!inactiveReason;
                        var newTagHtml = renderNewContractorTagHtml(c, assignment);
                        var otherDistTagHtml = (typeof renderOtherDistrictTagHtml === 'function') ? renderOtherDistrictTagHtml(c) : '';
                        var outOfRadiusTag = c.outOfRadius
                            ? '<span class="badge" style="background:#fff7ed;color:#c2410c;border:1px solid #fdba74;font-size:9px;padding:1px 5px;border-radius:4px;" title="Beyond ' + (c.serviceRadiusKm || 100) + ' km radius">Out of Radius</span>'
                            : '';
                        var lazyTagHtml = (c.isLazy || c.lazyProfile || c.contractorStatus === 'LAZY_PROFILE')
                            ? '<span class="badge" style="background:#fef3c7;color:#92400e;border:1px solid #fcd34d;font-size:9px;padding:1px 5px;border-radius:4px;">Lazy Profile</span>'
                            : '';
                        var statusBadge = getMatchAssignmentStatusBadge(assignment, false);
                        var origIndex = matchCurrentContractors.findIndex(function(item) { return item.id === c.id; });
                        var displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);
                        var cardStyle = inactiveReason
                            ? ' style="background:#fef2f2; border-color:#fca5a5;"'
                            : (c.otherDistrict ? ' style="background:#fffbeb; border-color:#fcd34d;"' : '');
                        var nameColor = inactiveReason ? '#dc2626' : (c.otherDistrict ? '#92400e' : '#1e293b');
                        var nameWeight = (inactiveReason || c.otherDistrict) ? '700' : '600';
                        var titleTxt = formatContractorDisplayText(c.contractorName, inactiveReason);

                        return '<div class="match-grid-card"' + cardStyle + '>'
                            + '<div class="flex-between" style="align-items: flex-start; width: 100%;">'
                              + '<div style="width: 100%;">'
                                + '<div class="fw" style="font-size: 12.5px; display: flex; align-items: center; gap: 5px; flex-wrap: wrap;">'
                                  + '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (inactiveReason ? '#dc2626' : (c.otherDistrict ? '#f59e0b' : (c.packageColor || '#cbd5e1'))) + '; flex-shrink:0;"></span>'
                                  + '<span style="word-break: break-word; color:' + nameColor + '; font-weight:' + nameWeight + ';" title="' + esc(titleTxt) + '">' + displayNum + '. ' + esc(c.contractorName || 'Unknown') + (inactiveReason ? ' [' + esc(inactiveReason) + ']' : '') + '</span>'
                                  + newTagHtml
                                  + otherDistTagHtml
                                  + outOfRadiusTag
                                  + lazyTagHtml
                                  + statusBadge
                                + '</div>'
                                + '<div class="muted small" style="font-size: 11px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-top: 1px;" title="' + esc(c.firmName) + '">' + esc(c.firmName || '—') + '</div>'
                                + '<div class="muted small" style="font-size: 10px; color: #64748b; margin-top: 1px;">' + esc(c.packageName || 'Basic') + (c.subscriptionExpiry ? ' &middot; Exp ' + fmtDateShort(c.subscriptionExpiry) : '') + '</div>'
                                + '<div class="small mt-1" style="font-size: 11px; color: #4b5563; padding-top: 4px; border-top: 1px dashed #f1f5f9; margin-top: 4px;">'
                                  + 'Score: <strong style="color:#4f46e5;">' + (c.matchScore || 0) + '%</strong>'
                                  + ' &middot; ' + stars
                                  + '<br>'
                                  + 'Dist: <strong>' + (c.distanceKm != null ? c.distanceKm + ' km' : '—') + '</strong>'
                                  + ' &middot; Sent: <strong>' + (c.totalLeadsSent || 0) + '</strong> (H' + (c.hotLeadsSent || 0) + ' W' + (c.warmLeadsSent || 0) + ' C' + (c.coldLeadsSent || 0) + ' I' + (c.totalInterestedLeads || 0) + ')'
                                  + ' &middot; Accepted: <strong>' + (c.totalLeadsAccepted || 0) + '</strong>'
                                + '</div>'
                              + '</div>'
                            + '</div>'
                            + '<div style="margin-top: 6px;">'
                              + renderMatchActionButtons({
                                  isSent: isSent,
                                  assignmentId: assignment ? assignment.id : null,
                                  isUnavailable: isUnavailable,
                                  inactiveReason: inactiveReason,
                                  onSendExpr: 'assignContractor(' + c.id + ')',
                                  onUnassignExpr: assignment && assignment.id ? ('unassignFromMatchModal(' + assignment.id + ')') : null,
                                  compact: false
                              })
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
                        var assignment = matchAssignments.find(function(a) { return a.contractorId === c.id && a.assignmentStatus !== 'RECALLED'; });
                        var isSent = !!assignment || matchAssignedContractorIds.includes(c.id);
                        var inactiveReason = resolveContractorInactiveReason(c, assignment);
                        var isUnavailable = (c.contractorAvailable === false) || !!inactiveReason;
                        var newTagHtml = renderNewContractorTagHtml(c, assignment);
                        var otherDistTagHtml = (typeof renderOtherDistrictTagHtml === 'function') ? renderOtherDistrictTagHtml(c) : '';
                        var outOfRadiusTag = c.outOfRadius
                            ? '<span class="badge" style="background:#fff7ed;color:#c2410c;border:1px solid #fdba74;font-size:9px;padding:1px 5px;border-radius:4px;" title="Beyond ' + (c.serviceRadiusKm || 100) + ' km radius">Out of Radius</span>'
                            : '';
                        var lazyTagHtml = (c.isLazy || c.lazyProfile || c.contractorStatus === 'LAZY_PROFILE')
                            ? '<span class="badge" style="background:#fef3c7;color:#92400e;border:1px solid #fcd34d;font-size:9px;padding:1px 5px;border-radius:4px;">Lazy Profile</span>'
                            : '';
                        var statusCol = getMatchAssignmentStatusBadge(assignment, true);
                        var origIndex = matchCurrentContractors.findIndex(function(item) { return item.id === c.id; });
                        var displayNum = origIndex !== -1 ? (origIndex + 1) : (i + 1);
                        var rowBg = inactiveReason ? '#fef2f2' : (c.otherDistrict ? '#fffbeb' : (isSent ? 'rgba(239, 246, 255, 0.25)' : '#ffffff'));
                        var nameColor = inactiveReason ? '#dc2626' : (c.otherDistrict ? '#92400e' : '#1e293b');
                        var nameWeight = (inactiveReason || c.otherDistrict) ? '700' : '600';

                        html += '<tr style="background:' + rowBg + ';">'
                            + '<td style="padding:6px 8px; font-weight:600; color:#64748b;">' + displayNum + '</td>'
                            + '<td style="padding:6px 8px;">'
                                + '<div style="display:flex; align-items:center; gap:6px; flex-wrap:wrap; font-weight:' + nameWeight + '; color:' + nameColor + ';">'
                                    + '<span style="display:inline-block; width:7px; height:7px; border-radius:50%; background:' + (inactiveReason ? '#dc2626' : (c.otherDistrict ? '#f59e0b' : (c.packageColor || '#cbd5e1'))) + '; flex-shrink:0;"></span>'
                                    + '<span>' + esc(c.contractorName || 'Unknown') + (inactiveReason ? ' [' + esc(inactiveReason) + ']' : '') + '</span>'
                                    + newTagHtml
                                    + otherDistTagHtml
                                    + outOfRadiusTag
                                    + lazyTagHtml
                                + '</div>'
                                + (c.firmName ? '<div class="muted" style="font-size:10.5px; padding-left:13px; color:#64748b;">' + esc(c.firmName) + '</div>' : '')
                            + '</td>'
                            + '<td style="padding:6px 8px;">'
                                + '<div style="font-weight:500; color:#475569;">' + esc(c.packageName || 'Basic') + '</div>'
                                + (c.subscriptionExpiry ? '<div class="muted" style="font-size:9.5px; color:#94a3b8;">Exp: ' + fmtDateShort(c.subscriptionExpiry) + '</div>' : '')
                            + '</td>'
                            + '<td style="padding:6px 8px; text-align:center; font-weight:700; color:#4f46e5; font-size:12.5px;">' + (c.matchScore || 0) + '%</td>'
                            + '<td style="padding:6px 8px; text-align:center; white-space:nowrap;">' + stars + '</td>'
                            + '<td style="padding:6px 8px; text-align:center; font-weight:500; color:#334155;">' + (c.distanceKm != null ? c.distanceKm + ' km' : '—') + '</td>'
                            + '<td style="padding:6px 8px; text-align:center; font-weight:500; color:#64748b; font-size:11px; white-space:nowrap;">' + (c.totalLeadsSent || 0) + ' (H' + (c.hotLeadsSent || 0) + ' W' + (c.warmLeadsSent || 0) + ' C' + (c.coldLeadsSent || 0) + ' I' + (c.totalInterestedLeads || 0) + ')<br>Acc: ' + (c.totalLeadsAccepted || 0) + '</td>'
                            + '<td style="padding:6px 8px; text-align:center;">'
                                + statusCol
                            + '</td>'
                            + '<td style="padding:6px 8px; text-align:center;">'
                                + renderMatchActionButtons({
                                    isSent: isSent,
                                    assignmentId: assignment ? assignment.id : null,
                                    isUnavailable: isUnavailable,
                                    inactiveReason: inactiveReason,
                                    onSendExpr: 'assignContractor(' + c.id + ')',
                                    onUnassignExpr: assignment && assignment.id ? ('unassignFromMatchModal(' + assignment.id + ')') : null,
                                    compact: true
                                })
                            + '</td>'
                        + '</tr>';
                    }

                    html += '</tbody></table></div>';
                    container.innerHTML = html;
                }

                function unassignFromMatchModal(assignmentId) {
                    if (!assignmentId) return;
                    if (!confirm('Recall this assignment? Lead will return to Unassigned.')) return;
                    API.put('/api/admin/leads/assignments/' + assignmentId + '/recall', {})
                        .then(function () {
                            Toast.ok('Assignment recalled');
                            loadAssignments();
                            runMatching(matchActiveLeadId || LEAD_ID);
                        })
                        .catch(function (e) { Toast.err(e.message || 'Failed to recall assignment'); });
                }

                function assignContractor(cid) {
                    var mc = (matchCurrentContractors || []).find(function (x) { return x.id === cid; });
                    var allowOut = !!(mc && mc.outOfRadius);
                    if (allowOut) {
                        var radTxt = (mc.serviceRadiusKm || 100) + ' km';
                        var distTxt = mc.distanceKm != null ? (mc.distanceKm + ' km') : 'beyond radius';
                        if (!confirm((mc.contractorName || 'Contractor') + ' is Out of Radius (' + distTxt + ' > ' + radTxt + '). Assign anyway?')) return;
                    }
                    API.post('/api/admin/leads/' + LEAD_ID + '/assign', {
                        contractorIds: [cid],
                        note: 'Assigned via Lead Detail',
                        allowOutOfRadius: allowOut
                    })
                    .then(function () {
                        Toast.ok('Lead assigned successfully!');
                        try { sessionStorage.setItem('leads_last_assigned_id', String(LEAD_ID)); } catch (e) {}
                        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + LEAD_ID + '/assignments')
                            .then(function (r) {
                                var assignments = r.data || [];
                                matchAssignments = assignments;
                                matchAssignedContractorIds = assignments
                                    .filter(function(a) { return a.assignmentStatus !== 'RECALLED'; })
                                    .map(function(a) { return a.contractorId; });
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

                    function formatToDDMMYYYY(d) {
                        if (!d) return null;
                        var p = d.split('-');
                        if (p.length === 3) return p[2] + '/' + p[1] + '/' + p[0];
                        return d;
                    }

                    function populateUnifiedForm(l) {
                        if (!l) return;
                        document.getElementById('el-name').value = l.customerName || '';
                        document.getElementById('el-mobile').value = l.mobile || '';
                        document.getElementById('el-alt-mobile').value = l.alternativeMobile || '';
                        document.getElementById('el-work').value = l.constructionWork || '';
                        document.getElementById('el-budget').value = l.budget || '';
                        document.getElementById('el-pincode').value = l.pincode || '';
                        document.getElementById('el-address').value = l.address || '';
                        document.getElementById('el-area').value = l.area || '';
                        document.getElementById('el-source').value = l.source || '';
                        document.getElementById('el-lat').value = l.latitude || '';
                        document.getElementById('el-lng').value = l.longitude || '';

                        if (l.latitude && l.longitude) {
                            var latVal = parseFloat(l.latitude);
                            var lngVal = parseFloat(l.longitude);
                            if (!isNaN(latVal) && !isNaN(lngVal)) {
                                document.getElementById('el-v-lat').textContent = latVal.toFixed(6);
                                document.getElementById('el-v-lng').textContent = lngVal.toFixed(6);
                                document.getElementById('el-loc-display').style.display = 'flex';
                            }
                        } else {
                            document.getElementById('el-loc-display').style.display = 'none';
                        }

                        setSelectOptionSafe(document.getElementById('sp-status'), l.status);
                        document.getElementById('sp-followup').value = formatToYYYYMMDD(l.followUpDate);
                        document.getElementById('sp-assign-status').value = l.assignmentStatus || '';
                        document.getElementById('sp-work-area').value = l.workArea || '';
                        if (typeof setWorkMonthPickerValue === 'function') {
                            setWorkMonthPickerValue('sp-work-date', l.workDate || '');
                        } else {
                            document.getElementById('sp-work-date').value = l.workDate || '';
                        }
                        document.getElementById('sp-note').value = '';
                        var notePreviewWrap = document.getElementById('sp-existing-note-wrap');
                        var notePreviewTxt = document.getElementById('sp-existing-note-text');
                        if (notePreviewWrap && notePreviewTxt) {
                            if (l.note && String(l.note).trim()) {
                                notePreviewTxt.textContent = String(l.note).trim();
                                notePreviewWrap.style.display = 'block';
                            } else {
                                notePreviewTxt.textContent = '';
                                notePreviewWrap.style.display = 'none';
                            }
                        }

                        var numEl = document.getElementById('unified-lead-num');
                        if (numEl) numEl.textContent = l.id;
                        var timeEl = document.getElementById('unified-lead-time');
                        if (timeEl && l.updatedAt) timeEl.textContent = 'Last updated: ' + fmtDT(l.updatedAt);

                        loadEditStates(function () {
                            if (l.state) {
                                autoSelectEditStateAndDistrict(l.state, l.district);
                            }
                        });

                        setTimeout(function () {
                            initEditMap();
                            if (editMap) {
                                editMap.invalidateSize();
                                if (l.latitude && l.longitude) {
                                    var latVal = parseFloat(l.latitude);
                                    var lngVal = parseFloat(l.longitude);
                                    if (!isNaN(latVal) && !isNaN(lngVal)) {
                                        var pos = [latVal, lngVal];
                                        editMap.setView(pos, 15);
                                        if (editMarker) editMarker.setLatLng(pos);
                                        updateEditCoords(latVal, lngVal);
                                    }
                                }
                            }
                            setupEditAreaAutocomplete();
                        }, 280);
                    }

                    function openEditModal(target) {
                        if (!currentLead) return;
                        var dlg = document.querySelector('#mod-unified-lead .modal-unified-dialog');
                        if (dlg) dlg.classList.remove('map-expanded');
                        var mapBtn = document.getElementById('btn-toggle-edit-map');
                        if (mapBtn) mapBtn.textContent = 'Expand Map';
                        populateUnifiedForm(currentLead);
                        Modal.open('mod-unified-lead');
                        var modalBd = document.querySelector('#mod-unified-lead .modal-bd');
                        if (modalBd) modalBd.scrollTop = 0;
                        setTimeout(function () {
                            if (editMap) editMap.invalidateSize();
                            if (target === 'status') {
                                var sel = document.getElementById('sp-status');
                                if (sel) {
                                    try { sel.focus({ preventScroll: true }); } catch (e) { sel.focus(); }
                                }
                            } else {
                                var nameInp = document.getElementById('el-name');
                                if (nameInp) {
                                    try { nameInp.focus({ preventScroll: true }); } catch (e) { nameInp.focus(); }
                                }
                            }
                        }, 280);
                    }

                    function toggleUnifiedMapSize() {
                        var dlg = document.querySelector('#mod-unified-lead .modal-unified-dialog');
                        var btn = document.getElementById('btn-toggle-edit-map');
                        if (!dlg) return;
                        var expanded = dlg.classList.toggle('map-expanded');
                        if (btn) btn.textContent = expanded ? 'Collapse Map' : 'Expand Map';
                        setTimeout(function () { if (editMap) editMap.invalidateSize(); }, 220);
                    }

                    function toggleStatusPanel() {
                        openEditModal('status');
                    }

                    var unifiedSaveInFlight = false;
                    var SAVE_BTN_DEFAULT_HTML = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z"></path><polyline points="17 21 17 13 7 13 7 21"></polyline><polyline points="7 3 7 8 15 8"></polyline></svg> Save';

                    function submitUnifiedSave() {
                        if (unifiedSaveInFlight) return;

                        var name = (document.getElementById('el-name').value || '').trim();
                        var mobile = (document.getElementById('el-mobile').value || '').trim();
                        var work = (document.getElementById('el-work').value || '').trim();
                        var state = document.getElementById('el-state').value;
                        var district = document.getElementById('el-district').value;
                        var address = (document.getElementById('el-address').value || '').trim();
                        var status = document.getElementById('sp-status').value;

                        if (!name) {
                            Toast.err('Customer name is required');
                            document.getElementById('el-name').focus();
                            return;
                        }
                        if (!mobile || mobile.length !== 10 || !/^\d+$/.test(mobile)) {
                            Toast.err('Valid 10-digit mobile number is required');
                            document.getElementById('el-mobile').focus();
                            return;
                        }
                        if (!work) {
                            Toast.err('Construction work type is required');
                            document.getElementById('el-work').focus();
                            return;
                        }
                        if (!state) {
                            Toast.err('Please select a state');
                            document.getElementById('el-state').focus();
                            return;
                        }
                        if (!district) {
                            Toast.err('Please select a district');
                            document.getElementById('el-district').focus();
                            return;
                        }
                        if (!address) {
                            Toast.err('Address is required');
                            document.getElementById('el-address').focus();
                            return;
                        }
                        if (!status) {
                            Toast.err('Please select a status');
                            document.getElementById('sp-status').focus();
                            return;
                        }
                        if (typeof isWorkMonthPickerHalfSelected === 'function' && isWorkMonthPickerHalfSelected('sp-work-date')) {
                            Toast.warn('Please select both Work Month and Work Year');
                            return;
                        }

                        var noteVal = (document.getElementById('sp-note').value || '').trim();
                        var followUpRaw = document.getElementById('sp-followup').value || '';
                        var assignStatusVal = document.getElementById('sp-assign-status').value || null;
                        var workAreaVal = (document.getElementById('sp-work-area').value || '').trim() || null;
                        var rawWorkDateVal = (document.getElementById('sp-work-date').value || '').trim();
                        var workDateVal = (rawWorkDateVal && typeof normalizeWorkDateStr === 'function'
                            ? normalizeWorkDateStr(rawWorkDateVal)
                            : rawWorkDateVal) || null;

                        var reqData = {
                            customerName: name,
                            mobile: mobile,
                            alternativeMobile: (document.getElementById('el-alt-mobile').value || '').trim(),
                            constructionWork: work,
                            budget: (document.getElementById('el-budget').value || '').trim(),
                            state: state,
                            district: district,
                            pincode: (document.getElementById('el-pincode').value || '').trim(),
                            address: address,
                            area: (document.getElementById('el-area').value || '').trim(),
                            source: (document.getElementById('el-source').value || '').trim(),
                            latitude: document.getElementById('el-lat').value || null,
                            longitude: document.getElementById('el-lng').value || null
                        };

                        var origStatus = (currentLead && currentLead.status) ? currentLead.status : '';
                        var origFollowUp = (currentLead && currentLead.followUpDate) ? formatToYYYYMMDD(currentLead.followUpDate) : '';
                        var origAssignStatus = (currentLead && currentLead.assignmentStatus) ? currentLead.assignmentStatus : '';
                        var origWorkArea = (currentLead && currentLead.workArea) ? String(currentLead.workArea).trim() : '';
                        var origWorkDate = (currentLead && currentLead.workDate) ? String(currentLead.workDate).trim() : '';

                        var hasStatusChanges = !!noteVal
                            || status !== origStatus
                            || followUpRaw !== origFollowUp
                            || (assignStatusVal || '') !== origAssignStatus
                            || (workAreaVal || '') !== origWorkArea
                            || (workDateVal || '') !== origWorkDate;

                        var statusData = {
                            status: status,
                            note: noteVal || null,
                            followUpDate: formatToDDMMYYYY(followUpRaw),
                            clearFollowUpDate: !followUpRaw,
                            assignmentStatus: assignStatusVal,
                            workArea: workAreaVal,
                            workDate: workDateVal
                        };

                        unifiedSaveInFlight = true;
                        var saveBtn = document.getElementById('btn-unified-save');
                        if (saveBtn) {
                            saveBtn.disabled = true;
                            saveBtn.innerHTML = 'Saving...';
                        }

                        var opPromise = API.put('/api/admin/leads/' + LEAD_ID, reqData).then(function () {
                            if (hasStatusChanges) {
                                return API.put('/api/admin/leads/' + LEAD_ID + '/status', statusData);
                            }
                        });

                        opPromise.then(function () {
                            Toast.ok('Lead details & status saved successfully!');
                            var timeEl = document.getElementById('unified-lead-time');
                            if (timeEl) timeEl.textContent = 'Saved just now';
                            Modal.close('mod-unified-lead');
                            loadLead();
                        }).catch(function (e) {
                            Toast.err((e && e.message) ? e.message : 'Failed to save changes');
                        }).finally(function () {
                            unifiedSaveInFlight = false;
                            if (saveBtn) {
                                saveBtn.disabled = false;
                                saveBtn.innerHTML = SAVE_BTN_DEFAULT_HTML;
                            }
                        });
                    }

                    function submitStatusChange() {
                        submitUnifiedSave();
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

                    // Close on true backdrop click only (ignore text-selection drag across edges)
                    document.getElementById('dup-modal-overlay').addEventListener('click', function(e) {
                        if (typeof isTrueBackdropClick === 'function' && isTrueBackdropClick(e, this)) dismissDupModal();
                    });

                    function submitEdit() {
                        submitUnifiedSave();
                    }

                    // Map Logic for On-Page Edit
                    var editMap, editMarker;

                    function initEditMap() {
                        var mapContainer = document.getElementById('edit-map');
                        if (!mapContainer) return;

                        if (editMap) {
                            editMap.invalidateSize();
                            return;
                        }
                        var defaultPos = [21.1458, 79.0882]; // Nagpur
                        if (currentLead && currentLead.latitude && currentLead.longitude) {
                            var lt = parseFloat(currentLead.latitude);
                            var lg = parseFloat(currentLead.longitude);
                            if (!isNaN(lt) && !isNaN(lg)) defaultPos = [lt, lg];
                        }
                        editMap = L.map('edit-map').setView(defaultPos, 13);
                        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                            attribution: '&copy; OpenStreetMap contributors'
                        }).addTo(editMap);

                        editMarker = L.marker(defaultPos, { draggable: true }).addTo(editMap);

                        editMarker.on('dragend', function (event) {
                            var pos = editMarker.getLatLng();
                            updateEditCoords(pos.lat, pos.lng);
                            reverseGeocodeEdit(pos.lat, pos.lng);
                        });

                        editMap.on('click', function(e) {
                            var pos = e.latlng;
                            editMarker.setLatLng(pos);
                            updateEditCoords(pos.lat, pos.lng);
                            reverseGeocodeEdit(pos.lat, pos.lng);
                        });

                        window.addEventListener('resize', function() {
                            if (editMap) editMap.invalidateSize();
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
                        var url = (window.CONTEXT_PATH || '') + '/api/location/places/reverse-geocode?lat=' + lat + '&lng=' + lng;
                        fetch(url)
                            .then(function (res) { return res.json(); })
                            .then(function (response) {
                                var item = (response && response.data) ? response.data : response;
                                if (item && (item.area || item.state || item.pincode)) {
                                    if (item.pincode) document.getElementById('el-pincode').value = item.pincode;
                                    if (item.area) document.getElementById('el-area').value = item.area;
                                    if (item.state) {
                                        autoSelectEditStateAndDistrict(item.state, item.district);
                                    }
                                    return;
                                }
                                fallbackOsmReverseEdit(lat, lng);
                            })
                            .catch(function (err) {
                                fallbackOsmReverseEdit(lat, lng);
                            });
                    }

                    function fallbackOsmReverseEdit(lat, lng) {
                        var url = 'https://nominatim.openstreetmap.org/reverse?format=json&lat=' + lat + '&lon=' + lng + '&addressdetails=1';
                        fetch(url).then(function (res) { return res.json(); }).then(function (item) {
                            if (item && item.address) {
                                if (item.address.postcode) document.getElementById('el-pincode').value = item.address.postcode;
                                var areaName = item.address.suburb || item.address.neighbourhood || item.address.city_district || item.address.locality || item.address.village || item.address.town || item.display_name || "";
                                if (areaName) document.getElementById('el-area').value = areaName;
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
                            if (query.length < 2) { suggestionsBox.style.display = 'none'; return; }

                            debounceTimer = setTimeout(function () {
                                var url = (window.CONTEXT_PATH || '') + '/api/location/places/autocomplete?q=' + encodeURIComponent(query);
                                fetch(url)
                                    .then(function (res) { return res.json(); })
                                    .then(function (response) {
                                        var data = (response && response.data) ? response.data : (Array.isArray(response) ? response : []);
                                        suggestionsBox.innerHTML = '';
                                        if (data && data.length > 0) {
                                            data.forEach(function (item) {
                                                var div = document.createElement('div');
                                                div.className = 'suggestion-item';
                                                div.style.padding = '8px 12px';
                                                div.style.cursor = 'pointer';
                                                div.style.borderBottom = '1px solid #f1f5f9';
                                                div.style.display = 'flex';
                                                div.style.alignItems = 'flex-start';
                                                div.style.gap = '8px';

                                                var icon = document.createElement('span');
                                                icon.style.fontSize = '14px';
                                                icon.style.marginTop = '1px';
                                                icon.textContent = '📍';

                                                var textWrap = document.createElement('div');
                                                var mainEl = document.createElement('div');
                                                mainEl.style.fontWeight = '600';
                                                mainEl.style.fontSize = '13px';
                                                mainEl.style.color = '#1e293b';
                                                mainEl.textContent = item.mainText || item.description || '';
                                                textWrap.appendChild(mainEl);

                                                if (item.secondaryText) {
                                                    var secEl = document.createElement('div');
                                                    secEl.style.fontSize = '11px';
                                                    secEl.style.color = '#64748b';
                                                    secEl.textContent = item.secondaryText;
                                                    textWrap.appendChild(secEl);
                                                }

                                                div.appendChild(icon);
                                                div.appendChild(textWrap);

                                                div.onclick = function () {
                                                    // Set Local Area from Google suggestion
                                                    var areaName = item.mainText || item.description || '';
                                                    areaInput.value = areaName;
                                                    suggestionsBox.style.display = 'none';

                                                    if (item.placeId && !item.placeId.startsWith('osm_')) {
                                                        var detailUrl = (window.CONTEXT_PATH || '') + '/api/location/places/details?placeId=' + encodeURIComponent(item.placeId);
                                                        fetch(detailUrl)
                                                            .then(function (r) { return r.json(); })
                                                            .then(function (detResp) {
                                                                var det = detResp.data || detResp;
                                                                if (det) {
                                                                    if (det.area && !areaInput.value) {
                                                                        areaInput.value = det.area;
                                                                    }
                                                                    if (det.latitude && det.longitude) {
                                                                        var lat = parseFloat(det.latitude);
                                                                        var lng = parseFloat(det.longitude);
                                                                        var newPos = [lat, lng];
                                                                        if (window.editMap) editMap.setView(newPos, 16);
                                                                        if (window.editMarker) editMarker.setLatLng(newPos);
                                                                        updateEditCoords(lat, lng);
                                                                    }
                                                                    if (det.pincode) {
                                                                        var pinEl = document.getElementById('el-pincode');
                                                                        if (pinEl) pinEl.value = det.pincode;
                                                                    }
                                                                    if (det.state) {
                                                                        autoSelectEditStateAndDistrict(det.state, det.district);
                                                                    }
                                                                }
                                                            })
                                                            .catch(function (err) {
                                                                console.error('Error fetching Google place details:', err);
                                                            });
                                                    }
                                                };
                                                suggestionsBox.appendChild(div);
                                            });
                                            suggestionsBox.style.display = 'block';
                                        } else {
                                            suggestionsBox.style.display = 'none';
                                        }
                                    }).catch(function (e) { console.error('Suggestions error:', e); suggestionsBox.style.display = 'none'; });
                            }, 350);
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
                                    window.location.href = getSmartReturnInfo().url;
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