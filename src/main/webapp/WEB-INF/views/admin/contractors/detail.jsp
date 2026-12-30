<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
        <title>Contractor Detail — AXO-G CRM</title>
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
        
            .btn-xs {
                padding: 6px 10px !important;
                font-size: 11px !important;
            }
        
            .badge.btn-xs {
                padding: 4px 8px !important;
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
        
            /* Neon Glow Avatar Panel */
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
        
            /* Stars rating */
            .star-rating {
                font-size: 20px;
                letter-spacing: -1px;
                margin-bottom: 20px;
                display: inline-flex;
                justify-content: center;
                gap: 2px;
            }
        
            .star-rating span {
                transition: transform 0.2s;
            }
        
            .star-rating span:hover {
                transform: scale(1.2);
            }
        
            /* HSL Badge Rows */
            .badge-row {
                display: flex;
                flex-wrap: wrap;
                gap: 6px;
                justify-content: center;
                margin-bottom: 24px;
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
        
            /* Quick Stats Interactive Grid */
            .stats-grid {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: 12px;
            }
        
            .stat-box {
                background: var(--bg);
                padding: 16px 12px;
                border-radius: var(--radius);
                text-align: left;
                border: 1px solid var(--border-light);
                display: flex;
                align-items: center;
                gap: 10px;
                transition: transform 0.2s, background-color 0.2s, border-color 0.2s;
            }
        
            .stat-box:hover {
                transform: translateY(-2px);
                background-color: var(--card-bg);
                border-color: var(--primary-glow);
            }
        
            .stat-icon-wrap {
                width: 32px;
                height: 32px;
                border-radius: 8px;
                background: var(--primary-light);
                color: var(--primary);
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
            }
        
            .stat-label {
                font-size: 10px;
                font-weight: 600;
                text-transform: uppercase;
                letter-spacing: 0.02em;
                color: var(--text-light);
                margin-bottom: 2px;
            }
        
            .stat-value {
                font-size: 13px;
                font-weight: 750;
                color: var(--text);
            }
        
            /* Dark telemetry dashboard */
            .telemetry-badge {
                background: rgba(16, 185, 129, 0.15) !important;
                color: #10b981 !important;
                border: 1px solid rgba(16, 185, 129, 0.3) !important;
                font-size: 10px !important;
                font-weight: 700 !important;
                text-transform: uppercase !important;
                letter-spacing: 0.05em !important;
                padding: 4px 8px !important;
                border-radius: 6px !important;
            }

            .telemetry-contractor-pill {
                display: inline-flex;
                align-items: center;
                gap: 6px;
                background: rgba(255, 255, 255, 0.12);
                color: #ffffff;
                border: 1px solid rgba(255, 255, 255, 0.25);
                padding: 4px 12px;
                border-radius: 999px;
                font-size: 13px;
                font-weight: 700;
                letter-spacing: 0.01em;
            }

            .telemetry-contractor-meta {
                font-size: 11.5px;
                font-weight: 500;
                color: rgba(255, 255, 255, 0.72);
            }
        
            .telemetry-grid {
                display: grid;
                grid-template-columns: 140px 1fr;
                gap: 28px;
                align-items: center;
            }
        
            .telemetry-main-metric {
                text-align: center;
                padding-right: 28px;
                border-right: 1px solid rgba(255, 255, 255, 0.08);
            }
        
            .telemetry-ratio-value {
                font-size: 46px;
                font-weight: 850;
                line-height: 1.1;
                letter-spacing: -2px;
                background: linear-gradient(135deg, #ffffff, #c7d2fe);
                -webkit-background-clip: text;
                background-clip: text;
                -webkit-text-fill-color: transparent;
            }
        
            .telemetry-ratio-label {
                font-size: 9px;
                color: rgba(255, 255, 255, 0.4);
                margin-top: 6px;
                text-transform: uppercase;
                letter-spacing: 0.05em;
                font-weight: 700;
            }
        
            .telemetry-sub-metrics {
                display: flex;
                flex-direction: column;
                gap: 16px;
            }
        
            .telemetry-stats-row {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: 12px;
            }
        
            .telemetry-stat-box {
                background: rgba(255, 255, 255, 0.03);
                padding: 12px 14px;
                border-radius: var(--radius);
                border: 1px solid rgba(255, 255, 255, 0.06);
                display: flex;
                align-items: center;
                gap: 12px;
                transition: background 0.2s, border-color 0.2s;
            }
        
            .telemetry-stat-box:hover {
                background: rgba(255, 255, 255, 0.05);
                border-color: rgba(255, 255, 255, 0.1);
            }
        
            .telemetry-stat-icon {
                width: 32px;
                height: 32px;
                border-radius: 8px;
                background: rgba(255, 255, 255, 0.04);
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
            }
        
            .telemetry-stat-icon.text-primary {
                color: #818cf8;
            }
        
            .telemetry-stat-icon.text-success {
                color: #34d399;
            }
        
            .telemetry-stat-number {
                font-size: 18px;
                font-weight: 750;
                color: #ffffff;
                line-height: 1.2;
            }
        
            .telemetry-stat-number.text-success {
                color: #34d399;
            }
        
            .telemetry-stat-label {
                font-size: 9px;
                color: rgba(255, 255, 255, 0.4);
                text-transform: uppercase;
                letter-spacing: 0.05em;
                font-weight: 600;
            }
        
            .telemetry-categories-grid {
                display: grid;
                grid-template-columns: 1fr 1fr 1fr 1fr;
                gap: 10px;
            }
        
            .telemetry-cat-box {
                padding: 8px 10px;
                border-radius: 10px;
                text-align: center;
                border: 1px solid transparent;
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
            }
        
            .telemetry-cat-box.hot {
                background: rgba(239, 68, 68, 0.06);
                border-color: rgba(239, 68, 68, 0.15);
            }
        
            .telemetry-cat-box.warm {
                background: rgba(234, 179, 8, 0.06);
                border-color: rgba(234, 179, 8, 0.15);
            }
        
            .telemetry-cat-box.cold {
                background: rgba(59, 130, 246, 0.06);
                border-color: rgba(59, 130, 246, 0.15);
            }
        
            .telemetry-cat-box.interested {
                background: rgba(168, 85, 247, 0.06);
                border-color: rgba(168, 85, 247, 0.15);
            }
        
            .telemetry-cat-label {
                font-size: 9px;
                color: rgba(255, 255, 255, 0.4);
                text-transform: uppercase;
                letter-spacing: 0.05em;
                font-weight: 600;
                margin-bottom: 2px;
            }
        
            .telemetry-cat-num {
                font-size: 14px;
                font-weight: 750;
            }
        
            .telemetry-cat-box.hot .telemetry-cat-num {
                color: #f87171;
            }
        
            .telemetry-cat-box.warm .telemetry-cat-num {
                color: #facc15;
            }
        
            .telemetry-cat-box.cold .telemetry-cat-num {
                color: #60a5fa;
            }
            
            .telemetry-cat-box.interested .telemetry-cat-num {
                color: #c084fc;
            }
        
            /* Business profile categories */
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
        
            .info-category-list {
                display: flex;
                flex-direction: column;
                gap: 16px;
            }
        
            .premium-info-item {
                display: flex;
                align-items: flex-start;
                gap: 8px;
            }
        
            .info-icon-wrapper {
                width: 26px;
                height: 26px;
                border-radius: 6px;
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
                margin-bottom: 1px;
            }
        
            .info-meta-value {
                font-size: 12.5px;
                font-weight: 600;
                color: var(--text);
                word-break: break-word;
            }
        
            /* Elegant document thumbnails */
            .doc-thumb-card {
                cursor: pointer;
                width: 130px;
                border: 1px solid var(--border);
                border-radius: var(--radius);
                overflow: hidden;
                transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1), box-shadow 0.3s, border-color 0.3s;
                background: var(--card-bg);
                box-shadow: var(--shadow-sm);
                position: relative;
            }
        
            .doc-thumb-card:hover {
                transform: translateY(-5px) scale(1.02);
                border-color: var(--primary-glow);
                box-shadow: var(--shadow-md);
            }
        
            .doc-thumb-card img {
                width: 100%;
                height: 90px;
                object-fit: cover;
                background: var(--border-light);
                transition: transform 0.5s ease;
            }
        
            .doc-thumb-card:hover img {
                transform: scale(1.1);
            }
        
            .doc-thumb-label {
                padding: 8px;
                font-size: 10px;
                font-weight: 700;
                text-align: center;
                background: var(--card-bg);
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
                border-top: 1px solid var(--border-light);
                color: var(--text);
                text-transform: uppercase;
                letter-spacing: 0.02em;
            }
        
            /* Custom Tables Refinement */
            .tbl-wrap {
                max-height: 400px;
                overflow-y: auto;
                overflow-x: auto;
                width: 100%;
                border: 1px solid var(--border-light);
                border-radius: var(--radius-sm);
            }
        
            .tbl-wrap::-webkit-scrollbar {
                width: 6px;
                height: 6px;
            }
        
            .tbl-wrap::-webkit-scrollbar-track {
                background: transparent;
            }
        
            .tbl-wrap::-webkit-scrollbar-thumb {
                background: var(--text-light);
                border-radius: 3px;
            }
        
            .tbl-wrap::-webkit-scrollbar-thumb:hover {
                background: var(--text-muted);
            }
        
            table {
                width: 100%;
                border-collapse: collapse;
                text-align: left;
            }
        
            table th {
                position: sticky;
                top: 0;
                background: #f8fafc;
                color: var(--text-muted);
                font-weight: 700;
                font-size: 11px;
                text-transform: uppercase;
                letter-spacing: 0.05em;
                padding: 12px 16px;
                border-bottom: 1px solid var(--border-light);
                z-index: 10;
            }
        
            table td {
                padding: 12px 16px;
                border-bottom: 1px solid var(--border-light);
                font-size: 13px;
                color: var(--text);
                vertical-align: middle;
            }
        
            table tbody tr {
                transition: background-color 0.2s;
            }
        
            table tbody tr:hover {
                background-color: #f8fafc;
            }
        
            /* Button styles */
            .review-btn-row {
                display: grid;
                grid-template-columns: 1fr 1fr 1fr;
                gap: 10px;
                margin-top: 10px;
            }
        
            .profile-actions-wrapper {
                margin-top: 20px;
                padding-top: 16px;
                border-top: 1px solid var(--border-light);
            }
        
            /* Autocomplete suggestions box styles */
            .suggestions-wrap {
                position: relative;
                width: 100%;
            }
        
            .suggestions-box {
                position: absolute;
                top: 100%;
                left: 0;
                width: 100%;
                max-height: 200px;
                overflow-y: auto;
                background: #ffffff;
                border: 1px solid var(--border);
                border-radius: var(--radius-sm);
                box-shadow: var(--shadow-lg);
                z-index: 1050;
                margin-top: 4px;
                display: none;
                box-sizing: border-box;
            }
        
            .suggestion-item {
                padding: 10px 14px;
                font-size: 13px;
                color: var(--text);
                cursor: pointer;
                transition: background 0.15s, color 0.15s;
                border-bottom: 1px solid var(--border-light);
                text-align: left;
            }
        
            .suggestion-item:hover {
                background: var(--primary-light);
                color: var(--primary);
            }
        
            .suggestion-item:last-child {
                border-bottom: none;
            }
        
            /* Contractor Profile Unified Grid */
            #contractor-profile-details {
                display: grid;
                grid-template-columns: repeat(3, 1fr);
                gap: 12px 28px;
                padding: 6px 0;
            }
        
            @media (max-width: 1024px) {
                #contractor-profile-details {
                    grid-template-columns: repeat(2, 1fr) !important;
                    gap: 16px 24px !important;
                }
        
                #contractor-profile-details .premium-info-item[style*="span 3"] {
                    grid-column: span 2 !important;
                }
            }
        
            @media (max-width: 768px) {
                #contractor-profile-details {
                    grid-template-columns: 1fr !important;
                    gap: 16px 0 !important;
                }
        
                #contractor-profile-details .premium-info-item {
                    grid-column: span 1 !important;
                }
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
                                <a href="javascript:void(0)" onclick="if(document.referrer.includes('/admin/contractors')){ history.back(); } else { location.href='${pageContext.request.contextPath}/admin/contractors'; }">Contractors</a>
                                <span class="sep">/</span>
                                <span id="bc-name">—</span>
                            </div>

                            <div id="loading" class="spin-wrap">
                                <div class="spin"></div>&nbsp; Loading...
                            </div>
                            <div id="content" style="display:none">
                                <div class="detail-dashboard">
                                    
                                    <!-- Mobile Tabs Navigation -->
                                    <div class="mobile-tabs-nav">
                                        <div class="mobile-tab-btn active" data-target="tab-profile">Profile</div>
                                        <div class="mobile-tab-btn" data-target="tab-main">Details</div>
                                    </div>
                                    <!-- LEFT: Side Column -->
                                    <div class="side-column mobile-tab-pane active" id="tab-profile">
                                        <!-- Identity Card -->
                                        <div class="card" style="text-align: center; padding: 20px 16px; position: relative; overflow: hidden;">
                                            <div
                                                style="position: absolute; top: -50px; left: -50px; width: 150px; height: 150px; background: var(--primary-glow); filter: blur(50px); border-radius: 50%; opacity: 0.5;">
                                            </div>
                                            
                                            <!-- Review Row (PENDING_APPROVAL) -->
                                            <div id="review-row" class="review-btn-row" style="display:none; position: relative; z-index: 10; margin-bottom: 16px;">
                                                <button class="btn btn-danger btn-sm" onclick="Modal.open('mod-reject')">&#10007; Reject</button>
                                                <button class="btn btn-warning btn-sm" onclick="Modal.open('mod-not-register')">&#10006; Not Register</button>
                                                <button class="btn btn-success btn-sm" onclick="openApproveModal()">&#10003; Approve</button>
                                            </div>
                                            <!-- Activate Row (DEACTIVATED / Rejected profiles) -->
                                            <div id="deactivated-row" style="display:none; position: relative; z-index: 10; margin-bottom: 16px; text-align:center;">
                                                <button class="btn btn-success btn-sm" onclick="openApproveModal()" style="width: 100%; justify-content: center;">&#10003; Approve / Activate Profile</button>
                                            </div>
                                            
                                            <div class="profile-avatar-wrapper">
                                                <div class="profile-avatar-glow"></div>
                                                <div class="profile-avatar" id="d-avatar">—</div>
                                            </div>
                                            
                                            <div id="d-plan-expiry" style="font-size: 11px; font-weight: 700; margin-bottom: 12px; text-transform: uppercase; letter-spacing: 0.05em; display: none; padding: 4px 10px; border-radius: 6px;">
                                                Expires: <span></span>
                                            </div>

                                            <h2 id="d-name"
                                                style="margin: 0 0 4px; font-weight: 800; font-size: 1.4rem; letter-spacing: -0.02em; color: var(--text);">—</h2>
                                            <div id="d-firm" class="muted small"
                                                style="font-weight: 500; margin-bottom: 12px; display: flex; align-items: center; justify-content: center; gap: 5px; color: var(--text-muted);">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                                    stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                    <rect width="16" height="16" x="4" y="4" rx="2" />
                                                    <path d="M9 22v-4h6v4" />
                                                    <path d="M8 4v.01" />
                                                    <path d="M16 4v.01" />
                                                    <path d="M12 4v.01" />
                                                    <path d="M12 20v.01" />
                                                </svg>
                                                <span></span>
                                            </div>
                                            <div id="d-grade-stars" class="star-rating"></div>
                                            
                                            <div class="badge-row" id="d-badges"></div>
                                            
                                            <!-- Profile Actions Wrapper -->
                                            <div class="profile-actions-wrapper">
                                                <!-- Action Row (Approved contractors) -->
                                                <div id="action-row" style="display: none;">
                                                    <div style="display: flex; gap: 8px; justify-content: center; flex-wrap: wrap;">
                                                        <button class="btn btn-danger btn-sm" id="btn-block-toggle" onclick="openBlockModal()">&#128683;
                                                            Block</button>
                                                        <button class="btn btn-warning btn-sm" id="btn-lazy-toggle" onclick="markLazyProfile()">Lazy
                                                            Profile</button>
                                                        <button class="btn btn-outline btn-sm" id="btn-warning-toggle" style="border-color:#f59e0b;color:#b45309;" onclick="openWarningModal()">&#9888;
                                                            Warning</button>
                                                        <button class="btn btn-outline btn-sm" id="btn-leads-hold-toggle" style="border-color:#64748b;color:#334155;" onclick="toggleLeadsHold()">Hold Leads</button>
                                                        <button class="btn btn-outline btn-sm" onclick="openEditModal()">Edit Grade/Plan</button>
                                                    </div>
                                                </div>
                                            
                                                <!-- Review Row (Moved to top) -->
                                            </div>
                                            </div>
                                            
                                            <!-- Quick Stats Card -->
                                            <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Quick Stats</div>
                                                </div>
                                                <div class="card-body" style="padding: 0;">
                                                    <div class="stats-grid">
                                                        <div class="stat-box">
                                                            <div class="stat-icon-wrap">
                                                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                                    stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                                    <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z" />
                                                                    <circle cx="12" cy="10" r="3" />
                                                                </svg>
                                                            </div>
                                                        <div>
                                                            <div class="stat-label">Pincode</div>
                                                            <div class="stat-value" id="s-pin">—</div>
                                                            </div>
                                                            </div>
                                                    <div class="stat-box">
                                                        <div class="stat-icon-wrap">
                                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                                stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                                <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                                                                <circle cx="9" cy="7" r="4" />
                                                                <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
                                                                <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                                            </svg>
                                                        </div>
                                                        <div>
                                                            <div class="stat-label">Experience</div>
                                                            <div class="stat-value" id="s-exp">—</div>
                                                        </div>
                                                        </div>
                                                        </div>
                                            </div>
                                            </div>
                                            </div>

                                    <!-- RIGHT: Main Column -->
                                    <div class="main-column mobile-tab-pane" id="tab-main">
                                        <!-- Business Profile Card -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Business Profile</div>
                                                <button class="btn btn-outline btn-xs" onclick="openContractorInfoModal()">Edit Info</button>
                                                </div>
                                            <div class="card-body" style="padding: 0;">
                                                <div id="contractor-profile-details"></div>
                                                <div style="margin-top: 30px; border-top: 1px solid var(--border-light); padding-top: 20px;">
                                                    <div class="info-category-title" style="margin-bottom: 16px; border: none;">
                                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none"
                                                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                            <path d="M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z" />
                                                            <path d="M14 2v4a2 2 0 0 0 2 2h4" />
                                                        </svg>
                                                        Uploaded Documents
                                                    </div>
                                                    <div id="info-docs" style="display: flex; gap: 20px; flex-wrap: wrap;"></div>
                                                </div>
                                                </div>
                                                </div>
                                                </div>
                                    </div>
                                </div>
                                <div style="margin-top: 24px; display: flex; flex-direction: column; gap: 24px;">

                                        <!-- Lead Assignment History Card -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Lead Assignment History <span id="lead-history-counts" class="badge badge-gray" style="margin-left:8px; font-size:11px; vertical-align:middle;"></span></div>
                                                <div style="display: flex; gap: 15px; align-items: center; flex-wrap: wrap;">
                                                    <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 12px; color: var(--text-2); cursor: pointer; font-weight: 600; margin-bottom: 0; user-select: none;">
                                                        <input type="checkbox" id="interested-only-filter" onchange="filterLeads()" style="cursor: pointer; width: 14px; height: 14px; margin: 0;"> Interested
                                                    </label>
                                                    <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 12px; color: var(--text-2); cursor: pointer; font-weight: 600; margin-bottom: 0; user-select: none;">
                                                        <input type="checkbox" id="accepted-only-filter" onchange="filterLeads()" style="cursor: pointer; width: 14px; height: 14px; margin: 0;"> Accepted
                                                    </label>
                                                    <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 12px; color: var(--text-2); cursor: pointer; font-weight: 600; margin-bottom: 0; user-select: none;">
                                                        <input type="checkbox" id="finalized-only-filter" onchange="filterLeads()" style="cursor: pointer; width: 14px; height: 14px; margin: 0;"> Only Finalized (Site Final)
                                                    </label>
                                                    <input type="text" id="lead-search" class="form-input" placeholder="Search leads..."
                                                        style="width: 200px; padding: 6px 12px; font-size: 12px; height: 32px;" oninput="filterLeads()">
                                                </div>
                                            </div>
                                            <div class="card-body" style="padding:0">
                                                <div id="lead-list" class="tbl-wrap" style="border:none; border-radius: 0;">
                                                    <div class="p-4 text-center muted" style="padding: 24px;">Loading leads...</div>
                                                </div>
                                            </div>
                                            </div>
                                            
                                            <!-- Matching Engine Performance (Dark telemetry board) -->
                                            <div class="card"
                                                style="background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%) !important; color: white; border: none; box-shadow: var(--shadow-lg); position: relative;">
                                            <div
                                                style="position: absolute; top: -10px; right: -10px; width: 100px; height: 100px; background: rgba(16, 185, 129, 0.15); filter: blur(30px); border-radius: 50%; pointer-events: none;">
                                            </div>
                                            <div class="card-head" style="border-bottom-color: rgba(255,255,255,0.08); padding-bottom: 12px; margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px;">
                                                <div class="card-title" style="color: white; display: flex; align-items: center; gap: 10px; flex-wrap: wrap;">
                                                    <span style="display: inline-flex; align-items: center; gap: 8px;">
                                                        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none"
                                                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                                                            style="color: #10b981;">
                                                            <path d="m12 14 4-4" />
                                                            <path d="M3.34 19a10 10 0 1 1 17.32 0" />
                                                        </svg>
                                                        Matching Engine Performance
                                                    </span>
                                                    <span class="telemetry-contractor-pill">
                                                        <svg xmlns="http://www.w3.org/2000/svg" width="13" height="13" viewBox="0 0 24 24" fill="none"
                                                            stroke="#10b981" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                                                            <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2" />
                                                            <circle cx="12" cy="7" r="4" />
                                                        </svg>
                                                        <span id="p-contractor-name">—</span>
                                                    </span>
                                                    <span id="p-contractor-meta" class="telemetry-contractor-meta" style="display: none;"></span>
                                                </div>
                                                <div class="badge telemetry-badge">Live Telemetry</div>
                                                </div>
                                                <div class="card-body" style="padding: 0;">
                                                    <div class="telemetry-grid">
                                                        <div class="telemetry-main-metric">
                                                            <div id="p-ratio" class="telemetry-ratio-value">0%</div>
                                                            <div class="telemetry-ratio-label">Success Ratio</div>
                                                        </div>
                                                        <div class="telemetry-sub-metrics">
                                                            <div class="telemetry-stats-row">
                                                                <div class="telemetry-stat-box">
                                                                    <div class="telemetry-stat-icon text-primary">
                                                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                                            <path d="M12 22c5.523 0 10-4.477 10-10S17.523 2 12 2 2 6.477 2 12s4.477 10 10 10z" />
                                                                            <path d="m9 12 2 2 4-4" />
                                                                        </svg>
                                                                    </div>
                                                                    <div>
                                                                        <div id="p-assigned" class="telemetry-stat-number">0</div>
                                                                        <div class="telemetry-stat-label">Total Assigned</div>
                                                                    </div>
                                                                    </div>
                                                                    <div class="telemetry-stat-box">
                                                                        <div class="telemetry-stat-icon text-success">
                                                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                                                stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                                                <rect width="18" height="18" x="3" y="3" rx="2" />
                                                                                <path d="m9 12 2 2 4-4" />
                                                                            </svg>
                                                                        </div>
                                                                        <div>
                                                                            <div id="p-accepted" class="telemetry-stat-number text-success">0</div>
                                                                            <div class="telemetry-stat-label">Total Accepted</div>
                                                                        </div>
                                                                    </div>
                                                                    <div class="telemetry-stat-box">
                                                                        <div class="telemetry-stat-icon text-danger">
                                                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                                                stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                                                <rect width="18" height="18" x="3" y="3" rx="2" />
                                                                                <path d="M15 9l-6 6" />
                                                                                <path d="M9 9l6 6" />
                                                                            </svg>
                                                                        </div>
                                                                        <div>
                                                                            <div id="p-not-accepted" class="telemetry-stat-number text-danger">0</div>
                                                                            <div class="telemetry-stat-label">Not Accepted</div>
                                                                        </div>
                                                                    </div>
                                                                    </div>
                                                                    <div class="telemetry-categories-grid">
                                                                        <div class="telemetry-cat-box hot">
                                                                            <div class="telemetry-cat-label">Hot</div>
                                                                            <div id="p-hot" class="telemetry-cat-num">0</div>
                                                                        </div>
                                                                        <div class="telemetry-cat-box warm">
                                                                            <div class="telemetry-cat-label">Warm</div>
                                                                            <div id="p-warm" class="telemetry-cat-num">0</div>
                                                                        </div>
                                                                        <div class="telemetry-cat-box cold">
                                                                            <div class="telemetry-cat-label">Cold</div>
                                                                            <div id="p-cold" class="telemetry-cat-num">0</div>
                                                                        </div>
                                                                        <div class="telemetry-cat-box interested">
                                                                            <div class="telemetry-cat-label">Interested</div>
                                                                            <div id="p-interested" class="telemetry-cat-num">0</div>
                                                                        </div>
                                                                    </div>
                                                                    </div>
                                                                    </div>
                                                                    </div>
                                                                    </div>

                                        <!-- Subscription History Card -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Subscription History</div>
                                                </div>
                                            <div class="card-body" style="padding:0">
                                                <div id="sub-list" class="tbl-wrap" style="border:none; border-radius: 0;">
                                                    <div class="p-4 text-center muted" style="padding: 24px;">Loading subscriptions...</div>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Profile Edit Requests & Snapshot History -->
                                        <div class="card" style="margin-top: 20px;">
                                            <div class="card-head" style="display:flex;justify-content:space-between;align-items:center;">
                                                <div class="card-title">Profile Edit Requests &amp; History</div>
                                                <a id="pe-view-all-link" href="${pageContext.request.contextPath}/admin/contractors/profile-edits" class="btn btn-outline btn-xs">Open Review Queue</a>
                                            </div>
                                            <div class="card-body" style="padding: 12px;">
                                                <div id="pe-req-list" class="mb-3">
                                                    <div class="muted small">Loading edit requests...</div>
                                                </div>
                                                <div class="section-label" style="margin-top:8px;">Snapshot History</div>
                                                <div id="pe-hist-list">
                                                    <div class="muted small">Loading snapshot history...</div>
                                                </div>
                                            </div>
                                        </div>
                                        </div>
                                        </div><!-- /content -->
                        </div>
                </div>
        </div>

        <!-- Block Modal -->
        <div class="modal-bg" id="mod-block">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title" id="block-title">Block Contractor</div>
                    <div class="modal-x" onclick="Modal.close('mod-block')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div class="form-row">
                        <label class="form-label req" id="block-label">Reason for blocking</label>
                        <textarea id="block-reason" class="form-input" rows="3" placeholder="Enter reason..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-block')">Cancel</button>
                    <button class="btn btn-danger" id="block-confirm-btn" onclick="submitBlock()">Block</button>
                </div>
            </div>
            </div>
            
            <!-- Approve Modal -->
            <div class="modal-bg" id="mod-approve">
                <div class="modal" style="width: 800px; max-width: 95%;">
                    <div class="modal-hd">
                        <div class="modal-title">&#10003; Approve Registration</div>
                        <div class="modal-x" onclick="Modal.close('mod-approve')">&#10005;</div>
                    </div>
                    <div class="modal-bd">
                        <p class="muted mb-3">
                            Approving will activate this contractor's account. Select an initial subscription package below
                            (optional).
                        </p>
            
                        <div class="form-row mb-3">
                            <label class="form-label">Subscription Package</label>
                            <select id="ap-package" class="form-input" onchange="onPackageChange()">
                                <option value="">No subscription (Contractor will pay later)</option>
                            </select>
                            <div class="muted xsmall mt-1" id="ap-pkg-info"></div>
                        </div>
            
                        <div id="ap-pkg-details-row"
                            style="display: grid; grid-template-columns: repeat(5, 1fr); gap: 10px; margin-bottom: 15px;">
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
                                        <input type="date" id="ap-start" class="form-input" onchange="calcApproveExpiryDate()">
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

        <!-- Not Register Modal -->
        <div class="modal-bg" id="mod-not-register">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">&#10006; Mark Not Registered</div>
                    <div class="modal-x" onclick="Modal.close('mod-not-register')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <p class="muted small mb-2">The contractor will be marked as not registered.</p>
                    <div class="form-row">
                        <label class="form-label req">Reason</label>
                        <textarea id="nr-reason" class="form-input" rows="3" placeholder="Enter reason for not registering..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-not-register')">Cancel</button>
                    <button class="btn btn-warning" onclick="submitNotRegister()">&#10006; Confirm</button>
                </div>
            </div>
        </div>

        <!-- Chat Modal -->
        <div class="modal-bg" id="mod-chat">
            <div class="modal" style="max-width: 600px;">
                <div class="modal-hd">
                    <div class="modal-title">Chat with Contractor (Lead #<span id="chat-lead-id"></span>)</div>
                    <div class="modal-x" onclick="Modal.close('mod-chat')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div id="chat-info-header" style="background: #f8fafc; border: 1px solid var(--border); border-radius: 6px; padding: 8px 12px; margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center; font-size: 12px;">
                        <div style="line-height: 1.4; flex: 1;">
                            <div style="margin-bottom: 4px;">
                                <strong style="color: var(--primary); width: 70px; display: inline-block;">Contractor:</strong> 
                                <span id="chat-contractor-name" style="font-weight: 500;">...</span> 
                                <span class="muted" style="margin: 0 4px;">|</span>
                                <span id="chat-contractor-area" class="muted">...</span>
                            </div>
                            <div>
                                <strong style="color: var(--primary); width: 70px; display: inline-block;">Customer:</strong> 
                                <span id="chat-customer-name" style="font-weight: 500;">...</span>
                                <span class="muted" style="margin: 0 4px;">|</span>
                                <span id="chat-customer-area" class="muted">...</span>
                            </div>
                        </div>
                        <div style="display: flex; flex-direction: column; gap: 4px; margin-left: 12px;">
                            <a id="chat-lead-details-btn" href="#" class="btn btn-xs btn-outline" style="text-decoration: none; padding: 2px 8px; font-size: 11px; text-align: center;">Lead Details</a>
                            <a id="chat-contractor-details-btn" href="#" class="btn btn-xs btn-outline" style="text-decoration: none; padding: 2px 8px; font-size: 11px; text-align: center;">Contractor Details</a>
                        </div>
                    </div>
                    <div id="chat-messages"
                        style="height: 300px; overflow-y: auto; padding: 15px; background: #f8fafc; border-radius: 8px; margin-bottom: 15px; display: flex; flex-direction: column; gap: 10px;">
                        <div class="text-center muted">Loading messages...</div>
                    </div>
                    <div style="display: flex; gap: 10px;">
                        <input type="text" id="chat-input" class="form-input" placeholder="Type a message..." style="flex: 1;"
                            onkeypress="if(event.key==='Enter') sendChatMessage()">
                        <button class="btn btn-primary" onclick="sendChatMessage()">Send</button>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- Warning Level Modal -->
        <div class="modal-bg" id="mod-warning">
            <div class="modal" style="max-width: 440px;">
                <div class="modal-hd">
                    <div class="modal-title">&#9888; Set Contractor Warning Level</div>
                    <div class="modal-x" onclick="Modal.close('mod-warning')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div class="form-row mb-2">
                        <label class="form-label req">Warning Level (0–3)</label>
                        <select id="wr-level" class="form-input">
                            <option value="0">0 — Clear Warning (Normal)</option>
                            <option value="1">1 — Warning 1 (Caution)</option>
                            <option value="2">2 — Warning 2 (Strict)</option>
                            <option value="3">3 — Warning 3 (Final Notice)</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label class="form-label">Reason / Note</label>
                        <textarea id="wr-reason" class="form-input" rows="2" placeholder="Optional reason for warning..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-warning')">Cancel</button>
                    <button class="btn btn-warning" onclick="submitWarning()">Save Warning</button>
                </div>
            </div>
        </div>

        <!-- Edit Modal -->
        <div class="modal-bg" id="mod-edit">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">Edit Grade & Plan</div>
                    <div class="modal-x" onclick="Modal.close('mod-edit')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div class="form-row">
                        <label class="form-label req">Grade (0-5)</label>
                        <select id="ed-grade" class="form-input">
                            <option value="0">0 Stars</option>
                            <option value="1">1 Star</option>
                            <option value="2">2 Stars</option>
                            <option value="3">3 Stars</option>
                            <option value="4">4 Stars</option>
                            <option value="5">5 Stars</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label class="form-label">App Letter Grade (Optional)</label>
                        <select id="ed-grade-label" class="form-input">
                            <option value="">Auto / Stars Only</option>
                            <option value="A">A</option>
                            <option value="B">B</option>
                            <option value="C+">C+</option>
                            <option value="C++">C++</option>
                            <option value="C+++">C+++</option>
                            <option value="D">D</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label class="form-label req">Package Plan (District Wise)</label>
                        <select id="ed-package" class="form-input" onchange="onEditPackageChange(true)">
                            <option value="">Fetch plans...</option>
                        </select>
                    </div>
                    <div id="ed-pkg-details-row" style="display: none; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 15px;">
                        <div class="form-row">
                            <label class="form-label">Base Price (₹)</label>
                            <input type="number" id="ed-base-price" class="form-input" min="0" oninput="calcEditAmount()">
                        </div>
                        <div class="form-row">
                            <label class="form-label">Discount (₹)</label>
                            <input type="number" id="ed-discount" class="form-input" min="0" oninput="calcEditAmount()">
                        </div>
                        <div class="form-row">
                            <label class="form-label">GST (%)</label>
                            <input type="number" id="ed-gst" class="form-input" min="0" oninput="calcEditAmount()">
                            </div>
                            <div class="form-row">
                                <label class="form-label">Final Amount (₹)</label>
                                <input type="number" id="ed-amount" class="form-input" min="0">
                            </div>
                            </div>
                            <div id="ed-dates-row" style="display: none; grid-template-columns: 1fr 1fr 1fr; gap: 10px; margin-top: 15px;">
                                <div class="form-row">
                                    <label class="form-label">Assign Date</label>
                                    <input type="date" id="ed-assign" class="form-input" readonly>
                                </div>
                                <div class="form-row">
                                    <label class="form-label">Start Date</label>
                                    <input type="date" id="ed-start" class="form-input" onchange="calcEditExpiryDate()">
                                </div>
                                <div class="form-row">
                                    <label class="form-label">Expiry Date</label>
                                    <input type="date" id="ed-expiry" class="form-input">
                                </div>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-edit')">Cancel</button>
                    <button class="btn btn-primary" id="btn-save-edit" onclick="submitEdit()">Save Changes</button>
                    </div>
                    </div>
                    </div>
                    <!-- Edit Contractor Info Modal -->
                    <div class="modal-bg" id="mod-contractor-info" data-static-backdrop="true">
                        <div class="modal" style="max-width: 700px;">
                            <div class="modal-hd">
                                <div class="modal-title">Edit Contractor Information</div>
                                <div class="modal-x" onclick="Modal.close('mod-contractor-info')">&#10005;</div>
                            </div>
                            <div class="modal-bd" style="max-height: 70vh; overflow-y: auto;">
                                 <div class="form-grid"
                                    style="display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin-bottom: 15px;">
                                    <!-- ── Primary Info ── -->
                                    <div class="form-row">
                                        <label class="form-label req">Contractor Name</label>
                                        <input type="text" id="ec-name" class="form-input" placeholder="Full name">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Firm Name</label>
                                        <input type="text" id="ec-firm" class="form-input" placeholder="Firm name">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label req">Mobile Number</label>
                                        <input type="tel" id="ec-mobile" class="form-input" maxlength="10" placeholder="10-digit mobile">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Alternative Mobile</label>
                                        <input type="tel" id="ec-altmobile" class="form-input" maxlength="10" placeholder="Optional">
                                    </div>
                                    <!-- ── Addresses ── -->
                                    <div class="form-row" style="grid-column: 1 / -1;">
                                        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
                                            <label class="form-label" style="margin-bottom: 0;">Home Address</label>
                                        </div>
                                        <div class="suggestions-wrap">
                                            <textarea id="ec-home" class="form-input" rows="2"
                                                placeholder="Enter home address..."></textarea>
                                            <div class="suggestions-box" id="ec-home-suggestions"></div>
                                        </div>
                                    </div>
                                    <div class="form-row" style="grid-column: 1 / -1;">
                                        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
                                            <label class="form-label" style="margin-bottom: 0;">Office Address</label>
                                        </div>
                                        <div class="suggestions-wrap">
                                            <textarea id="ec-office" class="form-input" rows="2"
                                                placeholder="Enter office address..."></textarea>
                                            <div class="suggestions-box" id="ec-office-suggestions"></div>
                                        </div>
                                    </div>
                                    <!-- ── Location ── -->
                                    <div class="form-row">
                                        <label class="form-label req">Pincode</label>
                                        <input type="text" id="ec-pin" class="form-input" maxlength="6" placeholder="6-digit">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label req">Local Area / Location</label>
                                        <div class="suggestions-wrap">
                                            <input type="text" id="ec-area" class="form-input" placeholder="e.g. Sadar">
                                            <div class="suggestions-box" id="ec-area-suggestions"></div>
                                        </div>
                                    </div>
                                    <input type="hidden" id="ec-lat">
                                    <input type="hidden" id="ec-lng">
                                    <div class="form-row">
                                        <label class="form-label req">State</label>
                                        <select id="ec-state" class="form-input">
                                            <option value="">Select State</option>
                                        </select>
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label req">District</label>
                                        <select id="ec-district" class="form-input">
                                            <option value="">Select District</option>
                                        </select>
                                    </div>
                                    <div class="form-row" style="grid-column: 1 / -1;">
                                        <label class="form-label">Service Districts <span style="font-weight:400;color:var(--text-3);">(max 2, admin only)</span></label>
                                        <div id="ec-sd-picker" style="display:flex;flex-wrap:wrap;gap:6px;min-height:38px;border:1px solid var(--border);border-radius:var(--radius-sm);padding:6px 8px;background:var(--input-bg);cursor:pointer;" onclick="openEcSdDropdown()"></div>
                                        <div id="ec-sd-dropdown" style="display:none;position:absolute;z-index:9999;background:var(--card-bg);border:1px solid var(--border);border-radius:var(--radius-sm);box-shadow:var(--shadow-md);max-height:200px;overflow-y:auto;min-width:220px;padding:4px 0;"></div>
                                        <div class="form-hint">Districts where contractor also works (excluding primary district)</div>
                                    </div>
                                    <!-- ── Other Info ── -->
                                    <div class="form-row">
                                        <label class="form-label">Email</label>
                                        <input type="email" id="ec-email" class="form-input" placeholder="Optional">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">GST Number</label>
                                        <input type="text" id="ec-gst" class="form-input" placeholder="Optional">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Experience (Years)</label>
                                        <input type="number" id="ec-exp" class="form-input" min="0" placeholder="0">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Work Categories</label>
                                        <input type="text" id="ec-cats" class="form-input" placeholder="Civil, Structural, Interior">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Working Pattern</label>
                                        <select id="ec-pattern" class="form-input">
                                            <option value="">Select Working Pattern</option>
                                            <option value="Labour Rate">Labour Rate</option>
                                            <option value="With Material">With Material</option>
                                            <option value="Both">Both (Material + Labour)</option>
                                        </select>
                                    </div>
                                    <div class="form-row" style="grid-column: 1 / -1;">
                                        <label class="form-label">Service Pincodes</label>
                                        <input type="text" id="ec-spins" class="form-input" placeholder="e.g. 440001, 440002">
                                    </div>
                                    <div class="form-row" style="grid-column: 1 / -1;">
                                        <label class="form-label">Landmark</label>
                                        <input type="text" id="ec-landmark" class="form-input" placeholder="e.g. Near Temple">
                                    </div>
                                    <!-- ── Documents ── -->
                                    <div class="form-row" style="grid-column: 1 / -1;">
                                        <label class="form-label"
                                            style="font-weight:700; border-bottom: 1.5px dashed var(--border); padding-bottom: 6px; margin-top: 10px; margin-bottom: 10px;">Update
                                            Documents (Optional)</label>
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Profile Image</label>
                                        <input type="file" id="ec-profile" class="form-input" accept="image/*">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Aadhar Card (Front)</label>
                                        <input type="file" id="ec-aadhar" class="form-input" accept="image/*,.pdf">
                                    </div>
                                    <div class="form-row">
                                        <label class="form-label">Aadhar Card (Back)</label>
                                        <input type="file" id="ec-aadhar-back" class="form-input" accept="image/*,.pdf">
                                    </div>
                                    <div class="form-row" style="grid-column: 1 / -1;">
                                        <label class="form-label">Electricity Bill</label>
                                        <input type="file" id="ec-bill" class="form-input" accept="image/*,.pdf">
                                    </div>
                                </div>

                            </div>
                            <div class="modal-ft">
                                <button class="btn btn-outline" onclick="Modal.close('mod-contractor-info')">Cancel</button>
                                <button class="btn btn-primary" id="btn-save-contractor-info" onclick="submitContractorInfoEdit()">Save Changes</button>
                            </div>
                        </div>
                    </div>
                    
                    <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
                        <script>
                            var CTX = '${pageContext.request.contextPath}';
                            var C_ID = (function () {
                                var p = window.location.pathname.split('/').filter(function (x) { return x.length > 0; });
                                return parseInt(p[p.length - 1]);
                            })();
                            var currentContractor = null;
                            var leadHistoryList = [];

                            document.addEventListener('DOMContentLoaded', function () {
                                document.getElementById('nav-contractors').classList.add('active');
                                API.get('/api/auth/me').then(function (r) {
                                    var u = r.data;
                                    document.getElementById('sb-username').textContent = u.name;
                                    document.getElementById('topbar-name').textContent = u.name;
                                    document.getElementById('topbar-role').textContent = u.role;
                                    document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                                });
                                loadContractor();

                                // Bind event listeners for auto-geocoding
                                var ecOffice = document.getElementById('ec-office');
                                var ecHome = document.getElementById('ec-home');
                                var ecLandmark = document.getElementById('ec-landmark');
                                var ecPin = document.getElementById('ec-pin');
                                var ecDistrict = document.getElementById('ec-district');
                                var ecState = document.getElementById('ec-state');
                                var ecLat = document.getElementById('ec-lat');
                                var ecLng = document.getElementById('ec-lng');

                                if (ecOffice) ecOffice.addEventListener('blur', autoGeocodeFromAddress);
                                if (ecHome) ecHome.addEventListener('blur', autoGeocodeFromAddress);
                                if (ecLandmark) ecLandmark.addEventListener('blur', autoGeocodeFromAddress);
                                if (ecPin) ecPin.addEventListener('blur', autoGeocodeFromAddress);
                                if (ecState) ecState.addEventListener('change', function () {
                                    onStateChange();
                                    autoGeocodeFromAddress();
                                });
                                if (ecDistrict) ecDistrict.addEventListener('change', autoGeocodeFromAddress);

                                if (ecLat) ecLat.addEventListener('input', function () { isManualCoords = true; });
                                if (ecLng) ecLng.addEventListener('input', function () { isManualCoords = true; });

                                setupAddressAutocomplete('ec-home', 'ec-home-suggestions', 'home');
                                setupAddressAutocomplete('ec-office', 'ec-office-suggestions', 'office');
                                setupAreaSuggestions('ec-area', 'ec-area-suggestions', 'ec-pin');

                                loadStatesList();
                            });

                            function loadContractor() {
                                API.get('/api/admin/contractors/' + C_ID).then(function (r) {
                                    currentContractor = r.data;
                                    render(r.data);
                                    loadLeadHistory();
                                    loadSubHistory();
                                    loadProfileEditHistory();
                                    document.getElementById('loading').style.display = 'none';
                                    document.getElementById('content').style.display = 'block';
                                    document.getElementById('topbar-title').textContent = r.data.contractorName;
                                    document.getElementById('bc-name').textContent = r.data.contractorName;
                                }).catch(function (e) {
                                    document.getElementById('loading').innerHTML = '<div class="muted" style="padding: 20px; text-align: center;">' + esc(e.message) + '</div>';
                                });
                            }

                            function render(c) {
                                var newTagHtml = renderNewContractorTagHtml(c);
                                var isLazyProfile = Boolean(c.isLazy || c.lazyProfile || c.status === 'LAZY_PROFILE');
                                var warnLvl = c.warningLevel ? Number(c.warningLevel) : 0;
                                var extraNameTags = (newTagHtml ? ' ' + newTagHtml : '')
                                    + (isLazyProfile ? ' <span class="badge" style="background:#fef3c7;color:#92400e;border:1px solid #fcd34d;font-size:11px;vertical-align:middle;">(Lazy Profile)</span>' : '')
                                    + (warnLvl > 0 ? ' <span class="badge" style="background:#fee2e2;color:#b91c1c;border:1px solid #fca5a5;font-size:11px;vertical-align:middle;">(Warning ' + warnLvl + ')</span>' : '')
                                    + (c.leadsOnHold ? ' <span class="badge" style="background:#f1f5f9;color:#475569;border:1px solid #cbd5e1;font-size:11px;vertical-align:middle;">[Leads On Hold]</span>'
                                        : (c.isPaid === false && c.status === 'ACTIVE' ? ' <span class="badge" style="background:#fef2f2;color:#b91c1c;border:1px solid #fca5a5;font-size:11px;vertical-align:middle;">[Unpaid]</span>' : ''));
                                document.getElementById('d-name').innerHTML = esc(c.contractorName || '—') + extraNameTags;
                                document.getElementById('d-firm').querySelector('span').textContent = c.firmName || 'Independent';

                                var avatarEl = document.getElementById('d-avatar');
                                if (c.profileImage) {
                                    avatarEl.innerHTML = '<img src="' + CTX + '/uploads/contractors/' + c.profileImage + '" style="width:100%; height:100%; object-fit:cover; border-radius:inherit;">';
                                } else {
                                    avatarEl.innerHTML = '<span>' + (c.contractorName || 'U').charAt(0).toUpperCase() + '</span>';
                                }
                                
                                if (c.subscriptionExpiry) {
                                    document.getElementById('d-plan-expiry').style.display = 'inline-block';
                                    var expDate = new Date(c.subscriptionExpiry);
                                    var formattedDate = expDate.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
                                    document.getElementById('d-plan-expiry').querySelector('span').textContent = formattedDate;
                                    
                                    var now = new Date();
                                    if (expDate < now) {
                                        document.getElementById('d-plan-expiry').style.color = '#ef4444';
                                        document.getElementById('d-plan-expiry').style.background = 'rgba(239, 68, 68, 0.08)';
                                    } else {
                                        document.getElementById('d-plan-expiry').style.color = '#10b981';
                                        document.getElementById('d-plan-expiry').style.background = 'rgba(16, 185, 129, 0.08)';
                                    }
                                } else {
                                    document.getElementById('d-plan-expiry').style.display = 'none';
                                }
                                document.getElementById('s-pin').textContent = c.pincode || '—';
                                document.getElementById('s-exp').textContent = c.experienceYears ? c.experienceYears + ' Yrs' : '—';

                                var stars = '';
                                for (var i = 1; i <= 5; i++) {
                                    stars += '<span style="color:' + (i <= c.grade ? '#f59e0b' : '#d1d5db') + '">&#9733;</span>';
                                }
                                if (c.gradeLabel) {
                                    stars += ' <span class="badge" style="background:#eef2ff;color:#4338ca;border:1px solid #c7d2fe;font-size:11px;margin-left:6px;">Grade: ' + esc(c.gradeLabel) + '</span>';
                                }
                                document.getElementById('d-grade-stars').innerHTML = stars;

                                var stColor = c.status === 'ACTIVE'
                                    ? 'background:rgba(16, 185, 129, 0.08);color:#10b981;border:1px solid rgba(16, 185, 129, 0.2)'
                                    : c.status === 'BLOCKED'
                                        ? 'background:rgba(239, 68, 68, 0.08);color:#ef4444;border:1px solid rgba(239, 68, 68, 0.2)'
                                        : c.status === 'PENDING_APPROVAL'
                                            ? 'background:rgba(245, 158, 11, 0.08);color:#f59e0b;border:1px solid rgba(245, 158, 11, 0.2)'
                                            : c.status === 'LAZY_PROFILE'
                                                ? 'background:rgba(234, 179, 8, 0.08);color:#eab308;border:1px solid rgba(234, 179, 8, 0.2)'
                                                : c.status === 'NOT_REGISTERED'
                                                    ? 'background:rgba(100, 116, 139, 0.08);color:#64748b;border:1px solid rgba(100, 116, 139, 0.2)'
                                                    : 'background:#f1f5f9;color:#475569;border:1px solid var(--border)';

                                var statusLabel = c.status === 'ACTIVE' ? 'Account: Active'
                                    : c.status === 'BLOCKED' ? 'Account: Blocked'
                                        : c.status === 'PENDING_APPROVAL' ? 'Account: Pending'
                                            : c.status === 'LAZY_PROFILE' ? 'Account: Lazy Profile'
                                                : c.status === 'NOT_REGISTERED' ? 'Account: Not Registered'
                                                    : c.status;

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
                                }[c.packagePlan] || c.packagePlan || 'None';
                                var pkgColor = c.packagePlan === 'PREMIUM' || c.packagePlan === 'FREE_5YEAR' || c.packagePlan === 'GOLDEN' || c.packagePlan === 'DIMAND'
                                    ? 'background:rgba(245, 158, 11, 0.08);color:#f59e0b;border:1px solid rgba(245, 158, 11, 0.2)'
                                    : c.packagePlan === 'STANDARD' || c.packagePlan === 'SILVER' || c.packagePlan === 'PLATINUM'
                                        ? 'background:var(--primary-light);color:var(--primary);border:1px solid rgba(99, 102, 241, 0.2)'
                                        : 'background:rgba(100, 116, 139, 0.08);color:#64748b;border:1px solid rgba(100, 116, 139, 0.2)';

                                var subLabel = c.subscriptionActive ? 'Subscription: Active' : 'Subscription: Expired';
                                var subColor = c.subscriptionActive
                                    ? 'background:rgba(16, 185, 129, 0.08);color:#10b981;border:1px solid rgba(16, 185, 129, 0.2)'
                                    : 'background:rgba(239, 68, 68, 0.08);color:#ef4444;border:1px solid rgba(239, 68, 68, 0.2)';

                                document.getElementById('d-badges').innerHTML =
                                    '<span class="badge" style="' + stColor + '">' + statusLabel + '</span>'
                                    + '<span class="badge" style="' + pkgColor + '">Plan: ' + pkgLabel + '</span>'
                                    + '<span class="badge" style="' + subColor + '">' + subLabel + '</span>';

                                var profileFields = [
                                    { label: 'Name', value: c.contractorName || '—', span: 1 },
                                    { label: 'Company Name', value: c.firmName || '—', span: 1 },
                                    { label: 'GST Number', value: c.gstNumber || '—', span: 1 },
                                    { label: 'Mobile', value: c.mobile || '—', span: 1 },
                                    { label: 'WhatsApp', value: c.altMobile || '—', span: 1 },
                                    { label: 'Home Address', value: c.homeAddress || '—', span: 3 },
                                    { label: 'Office Address', value: c.officeAddress || '—', span: 3 },
                                    { label: 'Local Area / Location', value: c.area || '—', span: 1 },
                                    { label: 'Landmark', value: c.landmark || '—', span: 1 },
                                    { label: 'District', value: c.district || '—', span: 1 },
                                    { label: 'Service Districts', value: (c.serviceDistricts && c.serviceDistricts.trim()) ? c.serviceDistricts.split(',').map(function(d){return d.trim();}).filter(function(d){return d;}).join(' • ') : '—', span: 3 },
                                    { label: 'Pin Code', value: c.pincode || '—', span: 1 },
                                    { label: 'State', value: c.state || '—', span: 1 },
                                    { label: 'Work Type', value: c.workCategories || '—', span: 3 },
                                    { label: 'Working Pattern', value: c.workingPattern || '—', span: 1 },
                                    { label: 'Email', value: c.email || '—', span: 1 },
                                    { label: 'Experience', value: c.experienceYears ? c.experienceYears + ' Years' : '0 Years', span: 1 },
                                    { label: 'Subscription Start', value: c.subscriptionStart || '—', span: 1 },
                                    { label: 'Subscription Expiry', value: c.subscriptionExpiry || '—', span: 1 }
                                ];

                                document.getElementById('contractor-profile-details').innerHTML = profileFields.map(rowHtml).join('');

                                var docsHtml = '';
                                if (c.aadharImage) docsHtml += renderDocThumb('Aadhar (Front)', c.aadharImage);
                                if (c.aadharBackImage) docsHtml += renderDocThumb('Aadhar (Back)', c.aadharBackImage);
                                if (c.electricBillImage) docsHtml += renderDocThumb('Electricity Bill', c.electricBillImage);
                                if (c.profileImage) docsHtml += renderDocThumb('Profile Photo', c.profileImage);

                                if (!docsHtml) docsHtml = '<div class="muted small" style="padding: 10px;">No documents uploaded</div>';
                                document.getElementById('info-docs').innerHTML = docsHtml;

                                document.getElementById('review-row').style.display = c.status === 'PENDING_APPROVAL' ? 'grid' : 'none';
                                document.getElementById('deactivated-row').style.display = (c.status !== 'ACTIVE' && c.status !== 'PENDING_APPROVAL') ? 'block' : 'none';
                                document.getElementById('action-row').style.display = (c.status === 'ACTIVE' || c.status === 'BLOCKED' || c.status === 'LAZY_PROFILE' || c.status === 'SUBSCRIPTION_EXPIRED') ? 'block' : 'none';

                                if (c.status !== 'PENDING_APPROVAL') {
                                    var bb = document.getElementById('btn-block-toggle');
                                    var lb = document.getElementById('btn-lazy-toggle');

                                    if (c.status === 'BLOCKED') {
                                        bb.innerHTML = '&#10003; Unblock';
                                        bb.className = 'btn btn-success btn-sm';
                                    } else {
                                        bb.innerHTML = '&#128683; Block';
                                        bb.className = 'btn btn-danger btn-sm';
                                    }

                                    if (lb) {
                                        if (isLazyProfile) {
                                            lb.innerHTML = 'Remove Lazy Profile';
                                            lb.className = 'btn btn-outline btn-sm';
                                        } else {
                                            lb.innerHTML = 'Lazy Profile';
                                            lb.className = 'btn btn-warning btn-sm';
                                        }
                                    }
                                    var wb = document.getElementById('btn-warning-toggle');
                                    if (wb) {
                                        wb.innerHTML = warnLvl > 0 ? ('&#9888; Warning (' + warnLvl + ')') : '&#9888; Warning';
                                    }
                                    var hb = document.getElementById('btn-leads-hold-toggle');
                                    if (hb) {
                                        hb.textContent = c.leadsOnHold ? 'Release Leads' : 'Hold Leads';
                                        hb.style.borderColor = c.leadsOnHold ? '#16a34a' : '#64748b';
                                        hb.style.color = c.leadsOnHold ? '#15803d' : '#334155';
                                    }
                                }

                                var hot = c.hotLeadsCount != null ? c.hotLeadsCount : (c.hotLeadsSent || 0);
                                var warm = c.warmLeadsCount != null ? c.warmLeadsCount : (c.warmLeadsSent || 0);
                                var cold = c.coldLeadsCount != null ? c.coldLeadsCount : (c.coldLeadsSent || 0);
                                var assigned = c.assignedCount != null ? c.assignedCount : (c.totalLeadsSent || 0);
                                var accepted = c.acceptedCount != null ? c.acceptedCount : (c.totalLeadsAccepted || 0);
                                var interested = c.totalInterestedLeads || 0;
                                var notAccepted = Math.max(0, assigned - accepted);

                                var pNameEl = document.getElementById('p-contractor-name');
                                if (pNameEl) {
                                    pNameEl.textContent = c.contractorName || '—';
                                }
                                var pMetaEl = document.getElementById('p-contractor-meta');
                                if (pMetaEl) {
                                    var metaParts = [];
                                    if (c.firmName) metaParts.push(c.firmName);
                                    if (c.mobile) metaParts.push(c.mobile);
                                    pMetaEl.textContent = metaParts.join(' \u2022 ');
                                    pMetaEl.style.display = metaParts.length ? 'inline-flex' : 'none';
                                }

                                document.getElementById('p-assigned').textContent = assigned;
                                document.getElementById('p-accepted').textContent = accepted;
                                document.getElementById('p-not-accepted').textContent = notAccepted;
                                document.getElementById('p-hot').textContent = hot;
                                document.getElementById('p-warm').textContent = warm;
                                document.getElementById('p-cold').textContent = cold;
                                document.getElementById('p-interested').textContent = interested;
                                var ratio = assigned > 0 ? Math.round((accepted / assigned) * 100) : 0;
                                document.getElementById('p-ratio').textContent = ratio + '%';
                            }

                            function getFieldIcon(key) {
                                var icons = {
                                    'Name': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>',
                                    'Company Name': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="16" height="16" x="4" y="4" rx="2"/><path d="M9 22v-4h6v4"/><path d="M8 4v.01"/><path d="M16 4v.01"/><path d="M12 4v.01"/><path d="M12 20v.01"/></svg>',
                                    'GST Number': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="20" height="14" x="2" y="5" rx="2"/><line x1="2" x2="22" y1="10" y2="10"/></svg>',
                                    'Mobile': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="14" height="20" x="5" y="2" rx="2" ry="2"/><path d="M12 18h.01"/></svg>',
                                    'WhatsApp': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"/></svg>',
                                    'Home Address': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>',
                                    'Office Address': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="8" height="18" x="3" y="3" rx="2"/><rect width="8" height="10" x="13" y="11" rx="2"/><path d="M3 14h8"/><path d="M8 3v18"/></svg>',
                                    'Local Area / Location': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3h18v18H3z"/><path d="M21 3 3 21"/></svg>',
                                    'Service Districts': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M2 12h20"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>',
                                    'Landmark': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z"/><line x1="4" x2="4" y1="22" y2="15"/></svg>',
                                    'District': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/></svg>',
                                    'Pin Code': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/></svg>',
                                    'State': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2a10 10 0 0 1 10 10c0 5.523-4.477 10-10 10S2 17.523 2 12A10 10 0 0 1 12 2z"/></svg>',
                                    'Work Type': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/></svg>',
                                    'Working Pattern': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 2 7 12 12 22 7 12 2"/><polygon points="2 17 12 22 22 17"/><polygon points="2 12 12 17 22 12"/></svg>',
                                    'Email': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="20" height="16" x="2" y="4" rx="2"/><path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/></svg>',
                                    'Experience': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>',
                                    'Registered On': '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="18" x="3" y="4" rx="2" ry="2"/><line x1="16" x2="16" y1="2" y2="6"/><line x1="8" x2="8" y1="2" y2="6"/><line x1="3" x2="21" y1="10" y2="10"/></svg>'
                                };
                                return icons[key] || '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4"/><path d="M12 8h.01"/></svg>';
                            }

                            function rowHtml(r) {
                                var key = r.label;
                                var val = esc(String(r.value));
                                var spanStyle = r.span === 3 ? ' style="grid-column: span 3;"' : '';
                                return '<div class="premium-info-item"' + spanStyle + '>' +
                                    '<div class="info-icon-wrapper">' + getFieldIcon(key) + '</div>' +
                                    '<div class="info-content">' +
                                    '<div class="info-meta-label">' + esc(key) + '</div>' +
                                    '<div class="info-meta-value" title="' + val + '">' + val + '</div>' +
                                    '</div>' +
                                    '</div>';
                            }

                            function renderDocThumb(label, fileName) {
                                var path = CTX + '/uploads/contractors/' + fileName;
                                return '<div class="doc-thumb-card" style="display: block; text-decoration: none;">'
                                    + '<a href="' + path + '" target="_blank" title="View ' + esc(label) + '" style="display: block; overflow: hidden;">'
                                    + '<img src="' + path + '" alt="' + esc(label) + '">'
                                    + '</a>'
                                    + '<div class="doc-thumb-label" style="display: flex; justify-content: space-between; align-items: center; padding: 4px 8px; color: var(--text);">'
                                    + '<span>' + esc(label) + '</span>'
                                    + '<a href="' + path + '" download="' + fileName + '" title="Download" style="color: var(--primary); padding: 4px; border-radius: 4px; background: rgba(0,0,0,0.05); display: flex; align-items: center;"><svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path><polyline points="7 10 12 15 17 10"></polyline><line x1="12" y1="15" x2="12" y2="3"></line></svg></a>'
                                    + '</div>'
                                    + '</div>';
                            }

                            function loadLeadHistory() {
                                API.get('/api/admin/contractors/' + C_ID + '/assignments').then(function (r) {
                                    leadHistoryList = r.data || [];
                                    var countsEl = document.getElementById('lead-history-counts');
                                    if (countsEl) {
                                        var activeCnt = leadHistoryList.filter(function (a) {
                                            return a.assignmentStatus === 'SEND' || a.assignmentStatus === 'SENT' || a.assignmentStatus === 'ACCEPTED';
                                        }).length;
                                        var inactiveCnt = leadHistoryList.length - activeCnt;
                                        countsEl.textContent = 'Active: ' + activeCnt + (inactiveCnt > 0 ? (' \u00b7 Recalled/Expired: ' + inactiveCnt) : '');
                                    }
                                    renderLeadHistory(leadHistoryList);
                                });
                            }

                            function renderLeadHistory(list) {
                                var el = document.getElementById('lead-list');
                                if (!list || list.length === 0) { el.innerHTML = '<div class="p-4 text-center muted" style="padding: 24px;">No leads assigned</div>'; return; }

                                var tableHtml = '<table>' +
                                    '<thead>' +
                                    '<tr>' +
                                    '<th style="width: 50px; text-align: center;">Rank</th>' +
                                    '<th style="width: 80px;">Lead ID</th>' +
                                    '<th>Customer Name</th>' +
                                    '<th style="width: 110px;">Assigned Date</th>' +
                                    '<th style="width: 160px;">Contractor Update</th>' +
                                    '<th style="width: 80px; text-align: center;">Action</th>' +
                                    '<th style="width: 110px;">Status</th>' +
                                    '</tr>' +
                                    '</thead>' +
                                    '<tbody>' +
                                    list.map(function (l) {
                                        var canChat = l.assignmentStatus === 'ACCEPTED';
                                        var btn = canChat
                                            ? '<button class="btn btn-xs btn-primary" onclick="openChat(' + l.id + ', ' + l.leadId + ')">Chat</button>'
                                            : '<button class="btn btn-xs btn-outline" style="opacity: 0.5;" onclick="openChat(' + l.id + ', ' + l.leadId + ')">Chat</button>';

                                        if (!l.isInterested && l.assignmentStatus === 'ACCEPTED') {
                                            btn += ' <button class="btn btn-xs btn-outline" style="margin-left: 4px; border-color: #a855f7; color: #a855f7;" onclick="markAsInterested(' + l.leadId + ', ' + C_ID + ')">Interested</button>';
                                        }
                                        if (l.assignmentStatus === 'ACCEPTED' || l.assignmentStatus === 'SEND' || l.assignmentStatus === 'SENT') {
                                            var isFinalizedRow = l.contractorAction === 'SITE_FINAL';
                                            btn += ' <button class="btn btn-xs ' + (isFinalizedRow ? 'btn-success' : 'btn-outline') + '" style="margin-left: 4px;' + (isFinalizedRow ? '' : 'border-color:#10b981;color:#059669;') + '" onclick="toggleSiteFinal(' + l.id + ', ' + (!isFinalizedRow) + ')">' + (isFinalizedRow ? 'Unmark Final' : 'Site Final') + '</button>';
                                        }

                                        var stStyle = l.assignmentStatus === 'ACCEPTED' ? 'background:rgba(16, 185, 129, 0.08);color:#10b981;border:1px solid rgba(16, 185, 129, 0.2)'
                                            : (l.assignmentStatus === 'REJECTED' || l.assignmentStatus === 'EXPIRED') ? 'background:rgba(239, 68, 68, 0.08);color:#ef4444;border:1px solid rgba(239, 68, 68, 0.2)'
                                                : 'background:var(--border-light);color:var(--text-muted);border:1px solid var(--border)';

                                        var dateStr = l.createdAt ? l.createdAt.substring(0, 10) : '';

                                        var isRanked = l.priority === 1;
                                        var arrowBtnStyle = isRanked
                                            ? 'background: var(--primary); color: #fff; border: 1px solid var(--primary); font-weight: 900;'
                                            : 'background: transparent; color: var(--text-light); border: 1px solid var(--border);';

                                        var arrowBtn = '<button class="btn btn-xs" style="padding: 4px 6px !important; border-radius: 4px; display: inline-flex; align-items: center; justify-content: center; cursor: pointer; ' + arrowBtnStyle + '" onclick="toggleLeadPriority(' + l.id + ', ' + (l.priority || 0) + ')" title="Rank to Top">' +
                                            '<svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round"><path d="m18 15-6-6-6 6"/></svg>' +
                                            '</button>';

                                        var updateHtml = '—';
                                        if (l.contractorAction) {
                                            if (l.contractorAction === 'SITE_FINAL') {
                                                updateHtml = '<span class="badge" style="background: rgba(16, 185, 129, 0.08); color: #10b981; border: 1px solid rgba(16, 185, 129, 0.2); font-size: 10px; font-weight: 600; padding: 2px 6px; line-height: 1;">SITE_FINAL</span>';
                                            } else {
                                                updateHtml = '<strong style="color: #4f46e5; font-size: 11.5px;">' + esc(l.contractorAction) + '</strong>';
                                            }
                                            if (l.contractorNote) {
                                                updateHtml += '<div class="muted xsmall text-truncate" style="max-width: 150px; margin-top: 2px;" title="' + esc(l.contractorNote) + '">' + esc(l.contractorNote) + '</div>';
                                            }
                                        }

                                        var customerNameHtml = '<span class="fw-semibold">' + esc(l.customerName || '') + '</span>';
                                        if (l.isInterested) {
                                            var adminName = l.interestedMarkedByAdmin ? ' (' + esc(l.interestedMarkedByAdmin) + ')' : '';
                                            customerNameHtml += '<div style="margin-top: 4px;"><span class="badge" style="background: rgba(168, 85, 247, 0.08); color: #a855f7; border: 1px solid rgba(168, 85, 247, 0.2); font-size: 9px; padding: 2px 6px;">AXOG' + adminName + '</span></div>';
                                        }

                                        return '<tr>' +
                                            '<td style="text-align: center;">' + arrowBtn + '</td>' +
                                            '<td><a href="' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.leadId + '" class="fw-semibold text-primary" style="text-decoration:none;">#' + (l.leadId || '') + '</a></td>' +
                                            '<td>' + customerNameHtml + '</td>' +
                                            '<td><span class="text-muted">' + dateStr + '</span></td>' +
                                            '<td>' + updateHtml + '</td>' +
                                            '<td style="text-align: center;">' + btn + '</td>' +
                                            '<td><span class="badge" style="font-size: 11px; ' + stStyle + '">' + esc(l.assignmentStatus || '') + '</span></td>' +
                                            '</tr>';
                                    }).join('') +
                                    '</tbody>' +
                                    '</table>';

                                el.innerHTML = tableHtml;
                            }

                            function filterLeads() {
                                var query = document.getElementById('lead-search').value.toLowerCase();
                                var showOnlyFinalized = document.getElementById('finalized-only-filter').checked;
                                var showOnlyInterested = document.getElementById('interested-only-filter').checked;
                                var showOnlyAccepted = document.getElementById('accepted-only-filter').checked;
                                var filtered = leadHistoryList.filter(function (l) {
                                    if (showOnlyFinalized && l.contractorAction !== 'SITE_FINAL') {
                                        return false;
                                    }
                                    if (showOnlyInterested && !l.isInterested) {
                                        return false;
                                    }
                                    if (showOnlyAccepted && l.assignmentStatus !== 'ACCEPTED') {
                                        return false;
                                    }
                                    return (l.leadId && String(l.leadId).includes(query)) ||
                                        (l.customerName && l.customerName.toLowerCase().includes(query)) ||
                                        (l.assignmentStatus && l.assignmentStatus.toLowerCase().includes(query));
                                });
                                renderLeadHistory(filtered);
                            }

                            function toggleLeadPriority(assignmentId, currentPriority) {
                                var newPriority = currentPriority === 1 ? 0 : 1;
                                API.put('/api/admin/leads/assignments/' + assignmentId + '/priority', { priority: newPriority })
                                    .then(function () {
                                        Toast.ok('Priority rank updated!');
                                        loadLeadHistory();
                                    })
                                    .catch(function (e) {
                                        Toast.err(e.message);
                                    });
                            }

                            function markAsInterested(leadId, contractorId) {
                                if (!confirm('Are you sure you want to mark this lead as interested on behalf of the contractor?')) return;
                                API.post('/api/admin/leads/' + leadId + '/mark-interested?contractorId=' + contractorId, {})
                                    .then(function (r) {
                                        Toast.ok('Marked as interested!');
                                        loadLeadHistory();
                                        loadContractor();
                                    })
                                    .catch(function (e) {
                                        Toast.err(e.message || 'Failed to mark as interested');
                                    });
                            }

                            var currentChatAssignmentId = null;
                            var currentChatLeadId = null;
                            var chatPollInterval = null;

                            function openChat(assignmentId, leadId) {
                                currentChatAssignmentId = assignmentId;
                                currentChatLeadId = leadId;
                                document.getElementById('chat-lead-id').textContent = leadId;
                                
                                document.getElementById('chat-contractor-name').textContent = 'Loading...';
                                document.getElementById('chat-customer-name').textContent = 'Loading...';
                                
                                API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId).then(function(res) {
                                    var lead = res.data;
                                    var cName = (currentContractor && currentContractor.contractorName) ? currentContractor.contractorName : 'Contractor';
                                    var cMobile = (currentContractor && currentContractor.mobile) ? currentContractor.mobile : '';
                                    var cArea = (currentContractor && currentContractor.area) ? currentContractor.area : 'N/A';
                                    
                                    document.getElementById('chat-contractor-name').textContent = cName + (cMobile ? ' (' + cMobile + ')' : '');
                                    document.getElementById('chat-contractor-area').textContent = cArea;
                                    
                                    var leadArea = lead.area || lead.district || lead.address || 'N/A';
                                    
                                    document.getElementById('chat-customer-name').textContent = (lead.customerName || 'Unknown') + (lead.mobile ? ' (' + lead.mobile + ')' : '');
                                    document.getElementById('chat-customer-area').textContent = leadArea;
                                    document.getElementById('chat-lead-details-btn').href = (window.CONTEXT_PATH || '') + '/admin/leads/' + leadId;
                                    var contractorId = (currentContractor && currentContractor.id) ? currentContractor.id : C_ID;
                                    document.getElementById('chat-contractor-details-btn').href = (window.CONTEXT_PATH || '') + '/admin/contractors/' + contractorId;
                                }).catch(function() {
                                    document.getElementById('chat-customer-name').textContent = 'Error loading details';
                                });

                                Modal.open('mod-chat');
                                loadChatMessages(assignmentId, false);

                                // Clear any existing poll
                                if (chatPollInterval) {
                                    clearInterval(chatPollInterval);
                                }

                                // Start automatic polling every 3 seconds for new messages
                                chatPollInterval = setInterval(function () {
                                    var modal = document.getElementById('mod-chat');
                                    // Self-cleaning if modal is closed or hidden
                                    if (!modal || !modal.classList.contains('show')) {
                                        clearInterval(chatPollInterval);
                                        chatPollInterval = null;
                                        currentChatAssignmentId = null;
                                        currentChatLeadId = null;
                                        return;
                                    }
                                    if (currentChatAssignmentId) {
                                        loadChatMessages(currentChatAssignmentId, true);
                                    }
                                }, 3000);
                            }

                            function loadChatMessages(assignmentId, silent) {
                                var el = document.getElementById('chat-messages');
                                if (!silent) {
                                    el.innerHTML = '<div class="text-center muted">Loading messages...</div>';
                                }
                                API.get('/api/admin/leads/assignments/' + assignmentId + '/messages').then(function (r) {
                                    var list = r.data || [];
                                    if (list.length === 0) {
                                        el.innerHTML = '<div class="text-center muted">No messages yet. Start communication!</div>';
                                        el.removeAttribute('data-last-message-id');
                                        return;
                                    }

                                    // Optimize to avoid page flicker / DOM updates if no new messages exist
                                    var lastMessageIdAttr = el.getAttribute('data-last-message-id');
                                    var currentLastMessageId = list[list.length - 1].id;

                                    if (silent && lastMessageIdAttr && String(currentLastMessageId) === lastMessageIdAttr) {
                                        return; // No new messages
                                    }

                                    el.setAttribute('data-last-message-id', currentLastMessageId);

                                    // Check if the user is already scrolled to near bottom to decide if we should auto-scroll
                                    var isAtBottom = el.scrollHeight - el.clientHeight <= el.scrollTop + 60;

                                    el.innerHTML = list.map(function (m) {
                                        var isAdmin = m.senderType === 'ADMIN';
                                        var align = isAdmin ? 'flex-end' : 'flex-start';
                                        var bg = isAdmin ? '#2563eb' : '#e2e8f0';
                                        var color = isAdmin ? '#ffffff' : '#1e293b';
                                        var radius = isAdmin ? '8px 8px 0 8px' : '8px 8px 8px 0';

                                        var status = m.status || 'SENT';
                                        var ticks = '';
                                        if (isAdmin) {
                                            if (status === 'SENT') ticks = ' <span style="color: #e2e8f0;">&#10003;</span>';
                                            else if (status === 'DELIVERED') ticks = ' <span style="color: #e2e8f0;">&#10003;&#10003;</span>';
                                            else if (status === 'READ') ticks = ' <span style="color: #93c5fd;">&#10003;&#10003;</span>';
                                        }
                                        var timestampStr = (typeof fmtChatDT === 'function')
                                            ? fmtChatDT(m.createdAt)
                                            : (typeof fmtDT === 'function' ? fmtDT(m.createdAt) : (m.createdAt || ''));

                                        return '<div style="align-self: ' + align + '; background: ' + bg + '; color: ' + color + '; padding: 8px 12px; border-radius: ' + radius + '; max-width: 80%; word-break: break-word;">'
                                            + '<div>' + esc(m.message) + '</div>'
                                            + '<div style="font-size: 10px; opacity: 0.82; display: flex; align-items: center; justify-content: flex-end; gap: 4px; margin-top: 4px; white-space: nowrap;"><span>' + esc(timestampStr) + '</span>' + ticks + '</div>'
                                            + '</div>';
                                    }).join('');

                                    // Only auto-scroll on initial load or if the user is already at the bottom
                                    if (!silent || isAtBottom) {
                                        el.scrollTop = el.scrollHeight;
                                    }
                                });
                            }

                            function sendChatMessage() {
                                var input = document.getElementById('chat-input');
                                var msg = input.value.trim();
                                if (!msg || !currentChatAssignmentId) return;

                                API.post('/api/admin/leads/assignments/' + currentChatAssignmentId + '/messages', { message: msg }).then(function () {
                                    input.value = '';
                                    // Force a refresh & scroll to bottom after sending a message
                                    loadChatMessages(currentChatAssignmentId, true);
                                    setTimeout(function () {
                                        var el = document.getElementById('chat-messages');
                                        if (el) el.scrollTop = el.scrollHeight;
                                    }, 50);
                                }).catch(function (err) {
                                    console.error('Failed to send message:', err);
                                    alert('Failed to send message. Please check console.');
                                });
                            }

                            function loadSubHistory() {
                                API.get('/api/admin/contractors/' + C_ID + '/subscriptions').then(function (r) {
                                    var list = r.data;
                                    var el = document.getElementById('sub-list');
                                    if (!list || list.length === 0) { el.innerHTML = '<div class="p-4 text-center muted" style="padding: 24px;">No subscription records</div>'; return; }

                                    var tableHtml = '<table>' +
                                        '<thead>' +
                                        '<tr>' +
                                        '<th>Plan</th>' +
                                        '<th style="width: 100px;">Discount</th>' +
                                        '<th style="width: 80px;">GST</th>' +
                                        '<th style="width: 120px;">Amount Paid</th>' +
                                        '<th style="width: 120px;">Start Date</th>' +
                                        '<th style="width: 120px;">Expiry Date</th>' +
                                        '<th style="width: 150px;">Assigned By</th>' +
                                        '</tr>' +
                                        '</thead>' +
                                        '<tbody>' +
                                        list.map(function (s) {
                                            var planStyle = s.plan === 'PREMIUM' || s.plan === 'FREE_5YEAR' || s.plan === 'GOLDEN' || s.plan === 'DIMAND'
                                                ? 'background:rgba(245, 158, 11, 0.08);color:#f59e0b;border:1px solid rgba(245, 158, 11, 0.2)'
                                                : s.plan === 'STANDARD' || s.plan === 'SILVER' || s.plan === 'PLATINUM'
                                                    ? 'background:var(--primary-light);color:var(--primary);border:1px solid rgba(99, 102, 241, 0.2)'
                                                    : 'background:rgba(100, 116, 139, 0.08);color:#64748b;border:1px solid rgba(100, 116, 139, 0.2)';

                                            return '<tr>' +
                                                '<td><span class="badge" style="' + planStyle + '">' + esc(s.plan || '') + '</span></td>' +
                                                '<td><span class="text-muted">₹' + (s.discount || 0) + '</span></td>' +
                                                '<td><span class="text-muted">' + (s.gst || 0) + '%</span></td>' +
                                                '<td><span class="fw-semibold">₹' + s.amount + '</span></td>' +
                                                '<td><span class="text-muted">' + (s.startDate || '') + '</span></td>' +
                                                '<td><span class="text-muted">' + (s.expiry || '') + '</span></td>' +
                                                '<td><span class="fw-semibold">' + esc(s.createdBy || '') + '</span></td>' +
                                                '</tr>';
                                        }).join('') +
                                        '</tbody>' +
                                        '</table>';

                                    el.innerHTML = tableHtml;
                                });
                            }

                            var availablePackages = [];
                            function openApproveModal() {
                                if (!currentContractor) return;

                                // Reset modal
                                document.getElementById('ap-package').innerHTML = '<option value="">No subscription (Contractor will pay later)</option>';
                                document.getElementById('ap-pkg-info').textContent = '';
                                document.getElementById('ap-start').value = new Date().toISOString().split('T')[0];
                                document.getElementById('ap-expiry').value = '';
                                document.getElementById('ap-base-price').value = 0;
                                document.getElementById('ap-discount').value = 0;
                                if(document.getElementById('ap-axog-fees')) document.getElementById('ap-axog-fees').value = 0;
                                document.getElementById('ap-gst').value = 0;
                                document.getElementById('ap-amount').value = 0;

                                getPackages(currentContractor.state, currentContractor.district, function (packages) {
                                    availablePackages = packages;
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
                                });
                            }

                            function onPackageChange() {
                                var id = document.getElementById('ap-package').value;
                                var row = document.getElementById('ap-dates-row');
                                var detailsRow = document.getElementById('ap-pkg-details-row');
                                var info = document.getElementById('ap-pkg-info');

                                if (!id) {
                                    info.textContent = '';
                                    document.getElementById('ap-start').value = new Date().toISOString().split('T')[0];
                                    document.getElementById('ap-expiry').value = '';
                                    document.getElementById('ap-base-price').value = 0;
                                    document.getElementById('ap-discount').value = 0;
                                    if(document.getElementById('ap-axog-fees')) document.getElementById('ap-axog-fees').value = 0;
                                    document.getElementById('ap-gst').value = 0;
                                    document.getElementById('ap-amount').value = 0;
                                    return;
                                }

                                var p = availablePackages.find(function (x) { return x.id == id; });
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

                            function calcApproveExpiryDate() {
                                var pkgId = document.getElementById('ap-package').value;
                                var startVal = document.getElementById('ap-start').value;
                                if (!startVal) return;
                                
                                var start = new Date(startVal);
                                var end = new Date(start);
                                
                                if (pkgId && typeof availablePackages !== 'undefined') {
                                    var p = availablePackages.find(function (x) { return x.id == pkgId; });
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
                                    API.put('/api/admin/contractors/' + C_ID + '/approve', {})
                                        .then(function () {
                                            Toast.ok('Approved as Unpaid / Pay Later!');
                                            Modal.close('mod-approve');
                                            loadContractor();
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

                                API.put('/api/admin/contractors/' + C_ID + '/subscription', subReq)
                                    .then(function () {
                                        return API.put('/api/admin/contractors/' + C_ID + '/approve', {});
                                    })
                                    .then(function () { 
                                        Toast.ok('Approved!'); 
                                        Modal.close('mod-approve'); 
                                        loadContractor(); 
                                    })
                                    .catch(function (e) { 
                                        Toast.err(e.message || 'Failed to approve'); 
                                    });
                            }

                            function submitReject() {
                                var r = document.getElementById('rj-reason').value.trim();
                                if (!r) { Toast.warn('Reason required'); return; }
                                API.put('/api/admin/contractors/' + C_ID + '/reject', { reason: r })
                                    .then(function () { Toast.ok('Rejected'); Modal.close('mod-reject'); loadContractor(); })
                                    .catch(function (e) { Toast.err(e.message); });
                            }

                            function submitNotRegister() {
                                var r = document.getElementById('nr-reason').value.trim();
                                if (!r) { Toast.warn('Reason required'); return; }
                                API.put('/api/admin/contractors/' + C_ID + '/not-register', { reason: r })
                                    .then(function () { Toast.ok('Marked Not Registered'); Modal.close('mod-not-register'); loadContractor(); })
                                    .catch(function (e) { Toast.err(e.message); });
                            }

                            function openBlockModal() {
                                if (currentContractor.status === 'BLOCKED') {
                                    API.put('/api/admin/contractors/' + C_ID + '/unblock', {}).then(function () { Toast.ok('Unblocked'); loadContractor(); });
                                    return;
                                }
                                Modal.open('mod-block');
                            }
                            function submitBlock() {
                                var r = document.getElementById('block-reason').value.trim();
                                if (!r) return;
                                API.put('/api/admin/contractors/' + C_ID + '/block', { reason: r }).then(function () { Modal.close('mod-block'); loadContractor(); });
                            }

                            function markLazyProfile() {
                                if (!currentContractor) return;
                                var currentlyLazy = Boolean(currentContractor.isLazy || currentContractor.lazyProfile || currentContractor.status === 'LAZY_PROFILE');
                                API.put('/api/admin/contractors/' + C_ID + '/lazy', { isLazy: !currentlyLazy })
                                    .then(function () {
                                        Toast.ok(currentlyLazy ? 'Removed Lazy Profile' : 'Marked as Lazy Profile');
                                        loadContractor();
                                    })
                                    .catch(function (e) { Toast.err(e.message || 'Failed to update Lazy Profile'); });
                            }

                            function openWarningModal() {
                                if (!currentContractor) return;
                                document.getElementById('wr-level').value = String(currentContractor.warningLevel || 0);
                                document.getElementById('wr-reason').value = '';
                                Modal.open('mod-warning');
                            }

                            function submitWarning() {
                                var lvl = parseInt(document.getElementById('wr-level').value, 10) || 0;
                                var reason = (document.getElementById('wr-reason').value || '').trim();
                                API.put('/api/admin/contractors/' + C_ID + '/warning', { warningLevel: lvl, reason: reason })
                                    .then(function () {
                                        Toast.ok(lvl > 0 ? ('Warning level ' + lvl + ' set') : 'Warning cleared');
                                        Modal.close('mod-warning');
                                        loadContractor();
                                    })
                                    .catch(function (e) { Toast.err(e.message || 'Failed to update warning'); });
                            }

                            function toggleLeadsHold() {
                                if (!currentContractor) return;
                                var nextHold = !Boolean(currentContractor.leadsOnHold);
                                var msg = nextHold ? 'Put leads on hold for this contractor?' : 'Release leads hold for this contractor?';
                                if (!confirm(msg)) return;
                                API.put('/api/admin/contractors/' + C_ID + '/leads-hold', { leadsOnHold: nextHold })
                                    .then(function () {
                                        Toast.ok(nextHold ? 'Leads put on hold' : 'Leads hold released');
                                        loadContractor();
                                    })
                                    .catch(function (e) { Toast.err(e.message || 'Failed to update leads hold'); });
                            }

                            function toggleSiteFinal(assignmentId, siteFinal) {
                                var msg = siteFinal ? 'Mark this assignment as Site Final (Admin)?' : 'Remove Site Final status from this assignment?';
                                if (!confirm(msg)) return;
                                API.put('/api/admin/contractors/assignments/' + assignmentId + '/site-final', { siteFinal: siteFinal })
                                    .then(function () {
                                        Toast.ok(siteFinal ? 'Marked Site Final!' : 'Site Final removed');
                                        loadLeadHistory();
                                        loadContractor();
                                    })
                                    .catch(function (e) { Toast.err(e.message || 'Failed to update Site Final'); });
                            }

                            function loadProfileEditHistory() {
                                var link = document.getElementById('pe-view-all-link');
                                if (link) link.href = CTX + '/admin/contractors/profile-edits?contractorId=' + C_ID;
                                var reqBox = document.getElementById('pe-req-list');
                                var histBox = document.getElementById('pe-hist-list');
                                API.get('/api/admin/profile-edits?contractorId=' + C_ID + '&page=0&size=10').then(function (r) {
                                    var rows = (r.data && r.data.content) ? r.data.content : [];
                                    if (!rows.length) {
                                        reqBox.innerHTML = '<div class="muted small">No profile edit requests submitted.</div>';
                                    } else {
                                        reqBox.innerHTML = rows.map(function (req) {
                                            var badgeBg = req.status === 'APPROVED' ? '#dcfce7;color:#166534'
                                                : (req.status === 'REJECTED' ? '#fee2e2;color:#991b1b' : '#fef3c7;color:#92400e');
                                            var btns = req.status === 'PENDING'
                                                ? ' <button class="btn btn-success btn-xs" onclick="quickApproveProfileEdit(' + req.id + ')">Approve</button>'
                                                + ' <button class="btn btn-danger btn-xs" onclick="quickRejectProfileEdit(' + req.id + ')">Reject</button>'
                                                : '';
                                            return '<div style="border:1px solid #e2e8f0;border-radius:8px;padding:8px 10px;margin-bottom:6px;display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">'
                                                + '<div><strong>Req #' + req.id + '</strong> <span class="badge" style="background:' + badgeBg + ';">' + esc(req.status) + '</span>'
                                                + ' <span class="muted xsmall">' + fmtDT(req.createdAt) + '</span>'
                                                + (req.rejectionReason ? '<div class="xsmall" style="color:#b91c1c;">Reason: ' + esc(req.rejectionReason) + '</div>' : '') + '</div>'
                                                + '<div>' + btns + ' <a class="btn btn-outline btn-xs" href="' + CTX + '/admin/contractors/profile-edits?contractorId=' + C_ID + '&status=' + esc(req.status) + '">Diff</a></div>'
                                                + '</div>';
                                        }).join('');
                                    }
                                }).catch(function () {
                                    reqBox.innerHTML = '<div class="muted small">Failed to load edit requests</div>';
                                });

                                API.get('/api/admin/profile-edits/history/' + C_ID).then(function (r) {
                                    var list = r.data || [];
                                    if (!list.length) {
                                        histBox.innerHTML = '<div class="muted small">No saved profile snapshots yet.</div>';
                                    } else {
                                        histBox.innerHTML = list.slice(0, 5).map(function (h) {
                                            return '<div style="border:1px solid #f1f5f9;background:#f8fafc;border-radius:6px;padding:6px 10px;margin-bottom:5px;font-size:12px;">'
                                                + '<strong>Snapshot #' + h.id + '</strong> &middot; ' + esc(h.changedBy || 'System')
                                                + ' <span class="muted xsmall">(' + fmtDT(h.createdAt) + ')</span>'
                                                + '</div>';
                                        }).join('');
                                    }
                                }).catch(function () {
                                    histBox.innerHTML = '<div class="muted small">Failed to load snapshot history</div>';
                                });
                            }

                            function quickApproveProfileEdit(id) {
                                if (!confirm('Approve profile edit #' + id + '?')) return;
                                API.post('/api/admin/profile-edits/' + id + '/approve', {}).then(function () {
                                    Toast.ok('Profile edit approved!');
                                    loadContractor();
                                }).catch(function (e) { Toast.err(e.message || 'Approve failed'); });
                            }

                            function quickRejectProfileEdit(id) {
                                var reason = prompt('Enter rejection reason:');
                                if (!reason || !reason.trim()) return;
                                API.post('/api/admin/profile-edits/' + id + '/reject', { reason: reason.trim() }).then(function () {
                                    Toast.ok('Profile edit rejected');
                                    loadProfileEditHistory();
                                }).catch(function (e) { Toast.err(e.message || 'Reject failed'); });
                            }

                            function onEditPackageChange(isUserAction) {
                                var pkgVal = document.getElementById('ed-package').value;
                                var datesRow = document.getElementById('ed-dates-row');
                                var detailsRow = document.getElementById('ed-pkg-details-row');

                                if (!pkgVal) {
                                    if (currentContractor && (currentContractor.packagePlan || currentContractor.subscriptionExpiry)) {
                                        datesRow.style.display = 'grid';
                                        detailsRow.style.display = 'grid';
                                    } else {
                                        datesRow.style.display = 'none';
                                        detailsRow.style.display = 'none';
                                    }
                                    return;
                                }

                                datesRow.style.display = 'grid';
                                detailsRow.style.display = 'grid';

                                var todayStr = new Date().toISOString().split('T')[0];
                                document.getElementById('ed-assign').value = todayStr;

                                if (isUserAction) {
                                    var startDateStr = (document.getElementById('ed-start').value || '').trim() || todayStr;
                                    if (currentContractor && currentContractor.subscriptionActive && currentContractor.subscriptionExpiry && !document.getElementById('ed-start').value) {
                                        startDateStr = currentContractor.subscriptionExpiry;
                                    }

                                    document.getElementById('ed-start').value = startDateStr;

                                    var p = (typeof availablePackages !== 'undefined' && availablePackages)
                                        ? availablePackages.find(function (x) { return x.id == pkgVal; })
                                        : null;
                                    var expiryDate = startDateStr;

                                    if (pkgVal === 'FREE_5YEAR_MANUAL') {
                                        var d = new Date(startDateStr);
                                        d.setFullYear(d.getFullYear() + 5);
                                        expiryDate = d.toISOString().split('T')[0];

                                        document.getElementById('ed-base-price').value = 0;
                                        document.getElementById('ed-discount').value = 0;
                                        document.getElementById('ed-gst').value = 0;
                                        document.getElementById('ed-amount').value = 0;
                                    } else if (p) {
                                        document.getElementById('ed-base-price').value = p.price || 0;
                                        document.getElementById('ed-discount').value = p.discount || 0;
                                        document.getElementById('ed-gst').value = p.gst || 0;
                                        calcEditAmount();

                                        if (p.durationDays) {
                                            var d = new Date(startDateStr);
                                            d.setDate(d.getDate() + p.durationDays);
                                            expiryDate = d.toISOString().split('T')[0];
                                        }
                                    }

                                    document.getElementById('ed-expiry').value = expiryDate;
                                }
                            }

                            function calcEditExpiryDate() {
                                var pkgVal = document.getElementById('ed-package').value;
                                var startVal = document.getElementById('ed-start').value;
                                if (!startVal) return;
                                
                                var start = new Date(startVal);
                                var end = new Date(start);

                                if (pkgVal === 'FREE_5YEAR_MANUAL') {
                                    end.setFullYear(start.getFullYear() + 5);
                                    document.getElementById('ed-expiry').value = end.toISOString().split('T')[0];
                                    return;
                                }

                                if (pkgVal && typeof availablePackages !== 'undefined' && availablePackages) {
                                    var p = availablePackages.find(function (x) { return x.id == pkgVal; });
                                    if (p && p.durationDays) {
                                        end.setDate(start.getDate() + p.durationDays);
                                        document.getElementById('ed-expiry').value = end.toISOString().split('T')[0];
                                        return;
                                    }
                                }

                                end.setFullYear(start.getFullYear() + 1);
                                document.getElementById('ed-expiry').value = end.toISOString().split('T')[0];
                            }

                            function calcEditAmount() {
                                var base = parseFloat(document.getElementById('ed-base-price').value) || 0;
                                var disc = parseFloat(document.getElementById('ed-discount').value) || 0;
                                var gst = parseFloat(document.getElementById('ed-gst').value) || 0;

                                var discounted = Math.max(0, base - disc);
                                var finalAmt = Math.round(discounted + (discounted * gst / 100));
                                document.getElementById('ed-amount').value = finalAmt;
                            }

                            var editModalInFlight = false;
                            function openEditModal() {
                                if (!currentContractor) return;
                                var currGrade = (currentContractor.grade != null && currentContractor.grade !== '') ? Number(currentContractor.grade) : 0;
                                document.getElementById('ed-grade').value = String(isNaN(currGrade) ? 0 : currGrade);
                                var gLblEl = document.getElementById('ed-grade-label');
                                if (gLblEl) gLblEl.value = currentContractor.gradeLabel || '';

                                var sel = document.getElementById('ed-package');
                                sel.innerHTML = '<option value="">Fetching packages...</option>';

                                getPackages(currentContractor.state || '', currentContractor.district || '', function (packages) {
                                    availablePackages = packages || [];
                                    sel.innerHTML = '<option value="">Select Package</option>';

                                    var oFree = document.createElement('option');
                                    oFree.value = 'FREE_5YEAR_MANUAL';
                                    oFree.textContent = 'Free 5yr (3 works complete)';
                                    sel.appendChild(oFree);

                                    availablePackages.forEach(function (p) {
                                        var o = document.createElement('option');
                                        o.value = p.id;
                                        var axogFees = p.price - (p.discount || 0);
                                        var totalFees = axogFees + (axogFees * (p.gst || 0) / 100);
                                        o.textContent = p.packageName + ' (AXO-G Fees: ₹' + axogFees.toFixed(2) + ' | Total: ₹' + totalFees.toFixed(2) + ')';
                                        sel.appendChild(o);
                                    });

                                    var datesRow = document.getElementById('ed-dates-row');
                                    var detailsRow = document.getElementById('ed-pkg-details-row');
                                    var hasExistingPlan = !!(currentContractor.packagePlan || currentContractor.subscriptionExpiry || currentContractor.subscriptionStart);
                                    datesRow.style.display = hasExistingPlan ? 'grid' : 'none';
                                    detailsRow.style.display = hasExistingPlan ? 'grid' : 'none';

                                    var todayStr = new Date().toISOString().split('T')[0];
                                    document.getElementById('ed-assign').value = todayStr;
                                    document.getElementById('ed-start').value = currentContractor.subscriptionStart || '';
                                    document.getElementById('ed-expiry').value = currentContractor.subscriptionExpiry || '';

                                    var matchedPkg = null;
                                    if (currentContractor.packageId) {
                                        matchedPkg = availablePackages.find(function (x) { return x.id == currentContractor.packageId; });
                                    }
                                    if (!matchedPkg && currentContractor.packagePlan && currentContractor.packagePlan !== 'FREE_5YEAR') {
                                        matchedPkg = availablePackages.find(function (x) { return x.planType === currentContractor.packagePlan; });
                                    }

                                    if (matchedPkg) {
                                        sel.value = matchedPkg.id;
                                        document.getElementById('ed-base-price').value = matchedPkg.price != null ? matchedPkg.price : (currentContractor.packageAmount || 0);
                                        document.getElementById('ed-discount').value = currentContractor.packageDiscount != null ? currentContractor.packageDiscount : (matchedPkg.discount || 0);
                                        document.getElementById('ed-gst').value = currentContractor.packageGst != null ? currentContractor.packageGst : (matchedPkg.gst || 0);
                                        document.getElementById('ed-amount').value = currentContractor.packageAmount != null ? currentContractor.packageAmount : (matchedPkg.price || 0);
                                    } else if (currentContractor.packagePlan === 'FREE_5YEAR') {
                                        sel.value = 'FREE_5YEAR_MANUAL';
                                        document.getElementById('ed-base-price').value = 0;
                                        document.getElementById('ed-discount').value = currentContractor.packageDiscount != null ? currentContractor.packageDiscount : 0;
                                        document.getElementById('ed-gst').value = currentContractor.packageGst != null ? currentContractor.packageGst : 0;
                                        document.getElementById('ed-amount').value = currentContractor.packageAmount != null ? currentContractor.packageAmount : 0;
                                    } else if (currentContractor.packagePlan) {
                                        var oExisting = document.createElement('option');
                                        oExisting.value = '__EXISTING__';
                                        oExisting.textContent = (currentContractor.packageName || currentContractor.packagePlan) + ' (Current)';
                                        sel.appendChild(oExisting);
                                        sel.value = '__EXISTING__';
                                        document.getElementById('ed-base-price').value = currentContractor.packageAmount != null ? currentContractor.packageAmount : 0;
                                        document.getElementById('ed-discount').value = currentContractor.packageDiscount != null ? currentContractor.packageDiscount : 0;
                                        document.getElementById('ed-gst').value = currentContractor.packageGst != null ? currentContractor.packageGst : 0;
                                        document.getElementById('ed-amount').value = currentContractor.packageAmount != null ? currentContractor.packageAmount : 0;
                                    } else {
                                        sel.value = '';
                                        document.getElementById('ed-base-price').value = 0;
                                        document.getElementById('ed-discount').value = currentContractor.packageDiscount != null ? currentContractor.packageDiscount : 0;
                                        document.getElementById('ed-gst').value = currentContractor.packageGst != null ? currentContractor.packageGst : 0;
                                        document.getElementById('ed-amount').value = currentContractor.packageAmount != null ? currentContractor.packageAmount : 0;
                                    }

                                    window._origEditState = {
                                        grade: isNaN(currGrade) ? 0 : currGrade,
                                        gradeLabel: currentContractor.gradeLabel || '',
                                        pkgVal: sel.value || '',
                                        amount: parseInt(document.getElementById('ed-amount').value, 10) || 0,
                                        discount: parseFloat(document.getElementById('ed-discount').value) || 0,
                                        gst: parseFloat(document.getElementById('ed-gst').value) || 0,
                                        start: document.getElementById('ed-start').value || '',
                                        expiry: document.getElementById('ed-expiry').value || ''
                                    };

                                    Modal.open('mod-edit');
                                });
                            }

                            function submitEdit() {
                                if (editModalInFlight) return;

                                var gradeRaw = document.getElementById('ed-grade').value;
                                var parsedGrade = parseInt(gradeRaw, 10);
                                var gradeLabelEl = document.getElementById('ed-grade-label');
                                var gradeLabelVal = gradeLabelEl ? (gradeLabelEl.value || '').trim() : '';
                                var origGrade = (window._origEditState && window._origEditState.grade != null)
                                    ? window._origEditState.grade
                                    : (currentContractor.grade != null ? Number(currentContractor.grade) : 0);
                                var origGradeLabel = (window._origEditState && window._origEditState.gradeLabel != null)
                                    ? window._origEditState.gradeLabel
                                    : (currentContractor.gradeLabel || '');
                                var gradeChanged = (!isNaN(parsedGrade) && parsedGrade !== origGrade) || (gradeLabelVal !== origGradeLabel);

                                var pkgVal = document.getElementById('ed-package').value || '';
                                var amountVal = parseInt(document.getElementById('ed-amount').value, 10) || 0;
                                var discountVal = parseFloat(document.getElementById('ed-discount').value) || 0;
                                var gstVal = parseFloat(document.getElementById('ed-gst').value) || 0;

                                var origAmount = (window._origEditState ? window._origEditState.amount : (currentContractor.packageAmount || 0));
                                var origDiscount = (window._origEditState ? window._origEditState.discount : (currentContractor.packageDiscount || 0));
                                var origGst = (window._origEditState ? window._origEditState.gst : (currentContractor.packageGst || 0));

                                var planDetailsChanged = (origAmount !== amountVal) || (origDiscount !== discountVal) || (origGst !== gstVal);

                                var inputStart = document.getElementById('ed-start').value || '';
                                var inputExpiry = document.getElementById('ed-expiry').value || '';
                                var origStart = (window._origEditState ? window._origEditState.start : (currentContractor.subscriptionStart || ''));
                                var origExpiry = (window._origEditState ? window._origEditState.expiry : (currentContractor.subscriptionExpiry || ''));

                                var datesChanged = (inputStart !== origStart) || (inputExpiry !== origExpiry);

                                var pkgId = null;
                                var plan = currentContractor.packagePlan || null;

                                var p = (typeof availablePackages !== 'undefined' && availablePackages)
                                    ? availablePackages.find(function (x) { return x.id == pkgVal; })
                                    : null;

                                if (pkgVal === 'FREE_5YEAR_MANUAL') {
                                    plan = 'FREE_5YEAR';
                                    pkgId = null;
                                } else if (pkgVal === '__EXISTING__') {
                                    pkgId = currentContractor.packageId || null;
                                    plan = currentContractor.packagePlan || null;
                                } else if (p) {
                                    pkgId = p.id;
                                    plan = p.planType;
                                } else if (currentContractor.packageId) {
                                    pkgId = currentContractor.packageId;
                                }

                                var origPkgVal = window._origEditState ? window._origEditState.pkgVal : '';
                                var planChanged = (pkgVal !== origPkgVal);

                                if (!gradeChanged && !planChanged && !planDetailsChanged && !datesChanged) {
                                    Modal.close('mod-edit');
                                    return;
                                }

                                var subChanged = datesChanged || planChanged || planDetailsChanged;
                                if (subChanged) {
                                    if (!inputStart || !inputExpiry) {
                                        Toast.warn('Please provide valid Start and Expiry dates');
                                        return;
                                    }
                                    if (inputExpiry < inputStart) {
                                        Toast.warn('Expiry date cannot be earlier than start date');
                                        return;
                                    }
                                    if (!plan) {
                                        Toast.warn('Please select a package plan first.');
                                        return;
                                    }
                                }

                                var promises = [];

                                if (gradeChanged) {
                                    promises.push(API.put('/api/admin/contractors/' + C_ID + '/grade', {
                                        grade: parsedGrade,
                                        gradeLabel: gradeLabelVal || null,
                                        reason: 'Admin update'
                                    }));
                                }

                                if (subChanged) {
                                    var body = {
                                        plan: plan,
                                        amount: amountVal,
                                        discount: discountVal,
                                        gst: gstVal,
                                        startDate: inputStart,
                                        expiryDate: inputExpiry,
                                        paymentReference: 'Admin update',
                                        packageId: pkgId || null
                                    };
                                    promises.push(API.put('/api/admin/contractors/' + C_ID + '/subscription', body));
                                }

                                editModalInFlight = true;
                                var saveBtn = document.getElementById('btn-save-edit');
                                if (saveBtn) {
                                    saveBtn.disabled = true;
                                    saveBtn.textContent = 'Saving...';
                                }

                                Promise.all(promises).then(function () {
                                    Toast.ok('Profile updated successfully!');
                                    Modal.close('mod-edit');
                                    loadContractor();
                                    if (typeof loadSubHistory === 'function') {
                                        loadSubHistory();
                                    }
                                }).catch(function (e) {
                                    Toast.err(e.message || 'Failed to update profile');
                                }).finally(function () {
                                    editModalInFlight = false;
                                    if (saveBtn) {
                                        saveBtn.disabled = false;
                                        saveBtn.textContent = 'Save Changes';
                                    }
                                });
                            }

                            function getPackages(state, district, callback) {
                                API.get('/api/admin/packages?state=' + encodeURIComponent(state) + '&district=' + encodeURIComponent(district))
                                    .then(function (r) { callback(r.data || []); })
                                    .catch(function () { callback([]); });
                            }

                            var _ecLocationSyncInProgress = false;
                            function openContractorInfoModal() {
                                if (!currentContractor) return;
                                isManualCoords = false;
                                document.getElementById('ec-name').value = currentContractor.contractorName || '';
                                document.getElementById('ec-firm').value = currentContractor.firmName || '';
                                document.getElementById('ec-mobile').value = currentContractor.mobile || '';
                                document.getElementById('ec-altmobile').value = currentContractor.altMobile || '';
                                document.getElementById('ec-email').value = currentContractor.email || '';
                                document.getElementById('ec-gst').value = currentContractor.gstNumber || '';
                                document.getElementById('ec-exp').value = (currentContractor.experienceYears != null) ? currentContractor.experienceYears : '';
                                document.getElementById('ec-cats').value = currentContractor.workCategories || '';
                                setSelectOptionSafe(document.getElementById('ec-pattern'), currentContractor.workingPattern || '');
                                document.getElementById('ec-pin').value = currentContractor.pincode || '';
                                document.getElementById('ec-area').value = currentContractor.area || '';
                                // Set immediate state/district fallback before async lookup finishes so quick Save never blanks them
                                if (currentContractor.state) {
                                    setSelectOptionSafe(document.getElementById('ec-state'), currentContractor.state);
                                }
                                if (currentContractor.district) {
                                    setSelectOptionSafe(document.getElementById('ec-district'), currentContractor.district);
                                }
                                setSelectedStateAndDistrict(currentContractor.state || '', currentContractor.district || '');
                                document.getElementById('ec-lat').value = currentContractor.latitude != null ? currentContractor.latitude : '';
                                document.getElementById('ec-lng').value = currentContractor.longitude != null ? currentContractor.longitude : '';
                                document.getElementById('ec-spins').value = currentContractor.servicePincodes || '';
                                // Populate service districts chip-picker
                                var sdVal = currentContractor.serviceDistricts || '';
                                window._ecSelectedSd = sdVal ? sdVal.split(',').map(function(x){return x.trim();}).filter(function(x){return x;}) : [];
                                renderEcSdChips();
                                document.getElementById('ec-landmark').value = currentContractor.landmark || '';
                                document.getElementById('ec-home').value = currentContractor.homeAddress || '';
                                document.getElementById('ec-office').value = currentContractor.officeAddress || '';

                                var profileInput = document.getElementById('ec-profile');
                                var aadharInput = document.getElementById('ec-aadhar');
                                var aadharBackInput = document.getElementById('ec-aadhar-back');
                                var billInput = document.getElementById('ec-bill');
                                if (profileInput) profileInput.value = '';
                                if (aadharInput) aadharInput.value = '';
                                if (aadharBackInput) aadharBackInput.value = '';
                                if (billInput) billInput.value = '';

                                Modal.open('mod-contractor-info');
                            }

                            var isManualCoords = false;

                            function autoGeocodeFromAddress() {
                                if (isManualCoords) return;

                                var office = document.getElementById('ec-office').value.trim();
                                var home = document.getElementById('ec-home').value.trim();
                                var landmark = document.getElementById('ec-landmark').value.trim();
                                var district = document.getElementById('ec-district').value.trim();
                                var state = document.getElementById('ec-state').value.trim();
                                var pincode = document.getElementById('ec-pin').value.trim();

                                // Preserve existing GPS coordinates if neither address nor location changed
                                var hasExistingCoords = !!(document.getElementById('ec-lat').value && document.getElementById('ec-lng').value);
                                if (hasExistingCoords && currentContractor) {
                                    var sameAddr = (office === (currentContractor.officeAddress || '').trim())
                                        && (home === (currentContractor.homeAddress || '').trim())
                                        && (landmark === (currentContractor.landmark || '').trim())
                                        && (district === (currentContractor.district || '').trim())
                                        && (state === (currentContractor.state || '').trim())
                                        && (pincode === (currentContractor.pincode || '').trim());
                                    if (sameAddr) {
                                        return;
                                    }
                                }

                                var mainAddr = '';
                                if (office) {
                                    mainAddr = office;
                                } else if (home) {
                                    mainAddr = home;
                                } else {
                                    return; // Both addresses are blank, do nothing
                                }

                                // Level 1: Full address (most specific)
                                var parts1 = [];
                                if (mainAddr) parts1.push(mainAddr);
                                if (landmark && !mainAddr.toLowerCase().includes(landmark.toLowerCase())) parts1.push(landmark);
                                if (district && !mainAddr.toLowerCase().includes(district.toLowerCase())) parts1.push(district);
                                if (state && !mainAddr.toLowerCase().includes(state.toLowerCase())) parts1.push(state);
                                if (pincode && !mainAddr.includes(pincode)) parts1.push(pincode);
                                var q1 = parts1.join(', ');

                                // Level 2: Landmark + Area/District + State + Pincode
                                var parts2 = [];
                                if (landmark) parts2.push(landmark);
                                if (district) parts2.push(district);
                                if (state) parts2.push(state);
                                if (pincode) parts2.push(pincode);
                                var q2 = parts2.join(', ');

                                // Level 3: Pincode + District + State (fallback)
                                var parts3 = [];
                                if (pincode) parts3.push(pincode);
                                if (district) parts3.push(district);
                                if (state) parts3.push(state);
                                var q3 = parts3.join(', ');

                                var queries = [];
                                if (q1) queries.push(q1);
                                if (q2 && q2 !== q1) queries.push(q2);
                                if (q3 && q3 !== q2 && q3 !== q1) queries.push(q3);

                                function tryGeocode(index) {
                                    if (index >= queries.length) {
                                        console.warn('Auto-geocoding: All queries failed.');
                                        return;
                                    }
                                    var q = queries[index];

                                    API.get('/api/public/geocode?q=' + encodeURIComponent(q))
                                        .then(function (r) {
                                            var coords = r.data;
                                            if (coords && coords.lat && coords.lng) {
                                                document.getElementById('ec-lat').value = coords.lat;
                                                document.getElementById('ec-lng').value = coords.lng;
                                                console.log('Auto-geocoding success for query: "' + q + '"');
                                            } else {
                                                tryGeocode(index + 1);
                                            }
                                        })
                                        .catch(function () {
                                            tryGeocode(index + 1);
                                        });
                                }

                                tryGeocode(0);
                            }



                            var allStates = [];
                            function loadStatesList(callback) {
                                API.get('/api/location/states')
                                    .then(function (r) {
                                        allStates = r.data || [];
                                        var sel = document.getElementById('ec-state');
                                        sel.innerHTML = '<option value="">Select State</option>';
                                        allStates.forEach(function (s) {
                                            var o = document.createElement('option');
                                            o.value = s.stateName;
                                            o.textContent = s.stateName;
                                            o.dataset.id = s.stateId;
                                            sel.appendChild(o);
                                        });
                                        if (callback) callback();
                                    })
                                    .catch(function (e) {
                                        console.error('Failed to load states:', e);
                                        if (callback) callback();
                                    });
                            }

                            function onStateChange(callback) {
                                var stateSel = document.getElementById('ec-state');
                                var distSel = document.getElementById('ec-district');
                                distSel.innerHTML = '<option value="">Select District</option>';

                                var selectedOption = stateSel.options[stateSel.selectedIndex];
                                var stateId = selectedOption ? selectedOption.dataset.id : null;

                                if (!stateId) {
                                    var stateName = stateSel.value;
                                    if (stateName) {
                                        var matchingState = allStates.find(function (s) {
                                            return s.stateName.toLowerCase() === stateName.toLowerCase();
                                        });
                                        if (matchingState) {
                                            stateId = matchingState.stateId;
                                        }
                                    }
                                }

                                if (!stateId) {
                                    if (callback) callback();
                                    return;
                                }

                                API.get('/api/location/districts/' + stateId)
                                    .then(function (r) {
                                        var districts = r.data || [];
                                        districts.forEach(function (d) {
                                            var o = document.createElement('option');
                                            o.value = d.districtName;
                                            o.textContent = d.districtName;
                                            distSel.appendChild(o);
                                        });
                                        if (callback) callback();
                                    })
                                    .catch(function (e) {
                                        console.error('Failed to load districts:', e);
                                        if (callback) callback();
                                    });
                            }

                            function setSelectedStateAndDistrict(stateName, districtName) {
                                var applySelection = function () {
                                    var stateSel = document.getElementById('ec-state');
                                    var foundState = false;
                                    for (var i = 0; i < stateSel.options.length; i++) {
                                        var opt = stateSel.options[i];
                                        if (opt.value && stateName && opt.value.toLowerCase().trim() === stateName.toLowerCase().trim()) {
                                            stateSel.selectedIndex = i;
                                            foundState = true;
                                            break;
                                        }
                                    }

                                    if (!foundState && stateName) {
                                        var o = document.createElement('option');
                                        o.value = stateName;
                                        o.textContent = stateName;
                                        stateSel.appendChild(o);
                                        stateSel.value = stateName;
                                    }

                                    var distSelPrev = document.getElementById('ec-district');
                                    var fallbackDist = districtName || (distSelPrev ? distSelPrev.value : '');
                                    _ecLocationSyncInProgress = true;
                                    onStateChange(function () {
                                        _ecLocationSyncInProgress = false;
                                        if (fallbackDist) {
                                            var distSel = document.getElementById('ec-district');
                                            var cleanTarget = fallbackDist.replace(/\s+(division|urban|rural|tahsil|tehsil|taluka|district)$/i, '').trim().toLowerCase();
                                            var foundDist = false;
                                            for (var j = 0; j < distSel.options.length; j++) {
                                                var opt = distSel.options[j];
                                                if (opt.value && opt.value.toLowerCase().trim() === cleanTarget) {
                                                    distSel.selectedIndex = j;
                                                    foundDist = true;
                                                    break;
                                                }
                                            }
                                            if (!foundDist) {
                                                for (var k = 0; k < distSel.options.length; k++) {
                                                    var optVal = (distSel.options[k].value || '').toLowerCase().trim();
                                                    if (optVal && (optVal.includes(cleanTarget) || cleanTarget.includes(optVal))) {
                                                        distSel.selectedIndex = k;
                                                        foundDist = true;
                                                        break;
                                                    }
                                                }
                                            }
                                            if (!foundDist && fallbackDist) {
                                                var o = document.createElement('option');
                                                o.value = fallbackDist;
                                                o.textContent = fallbackDist;
                                                distSel.appendChild(o);
                                                distSel.value = fallbackDist;
                                            }
                                        }
                                    });
                                };

                                if (allStates && allStates.length > 0) {
                                    applySelection();
                                } else {
                                    loadStatesList(applySelection);
                                }
                            }

                            function setupAddressAutocomplete(inputId, suggestionsId, fieldType) {
                                var debounceTimer;
                                var addressInput = document.getElementById(inputId);
                                var suggestionsBox = document.getElementById(suggestionsId);

                                addressInput.addEventListener('input', function () {
                                    clearTimeout(debounceTimer);
                                    var query = this.value.trim();

                                    // Clear coordinates only if both addresses become empty (do not wipe GPS on minor typos)
                                    var hVal = (document.getElementById('ec-home').value || '').trim();
                                    var oVal = (document.getElementById('ec-office').value || '').trim();
                                    if (!hVal && !oVal) {
                                        document.getElementById('ec-lat').value = '';
                                        document.getElementById('ec-lng').value = '';
                                    }

                                    if (query.length < 3) {
                                        suggestionsBox.style.display = 'none';
                                        return;
                                    }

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
                                                        addressInput.value = item.description || item.mainText || '';
                                                        suggestionsBox.style.display = 'none';

                                                        if (item.placeId && !item.placeId.startsWith('osm_')) {
                                                            var detailUrl = (window.CONTEXT_PATH || '') + '/api/location/places/details?placeId=' + encodeURIComponent(item.placeId);
                                                            fetch(detailUrl)
                                                                .then(function (r) { return r.json(); })
                                                                .then(function (detResp) {
                                                                    var det = detResp.data || detResp;
                                                                    if (det) {
                                                                        if (det.formattedAddress) {
                                                                            addressInput.value = det.formattedAddress;
                                                                        }
                                                                        var office = document.getElementById('ec-office').value.trim();
                                                                        if (fieldType === 'office' || (fieldType === 'home' && !office)) {
                                                                            if (det.latitude) document.getElementById('ec-lat').value = det.latitude;
                                                                            if (det.longitude) document.getElementById('ec-lng').value = det.longitude;
                                                                        }
                                                                        if (det.pincode) {
                                                                            document.getElementById('ec-pin').value = det.pincode;
                                                                        }
                                                                        if (det.state) {
                                                                            setSelectedStateAndDistrict(det.state, det.district);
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
                                        })
                                        .catch(function (err) {
                                            console.error('Address suggestions error:', err);
                                            suggestionsBox.style.display = 'none';
                                        });
                                }, 350);
                                });

                                document.addEventListener('click', function (e) {
                                    if (!addressInput.contains(e.target) && !suggestionsBox.contains(e.target)) {
                                        suggestionsBox.style.display = 'none';
                                    }
                                });
                            }

                            function setupAreaSuggestions(inputId, suggestionsId, pinInputId) {
                                var debounceTimer;
                                var areaInput = document.getElementById(inputId);
                                var suggestionsBox = document.getElementById(suggestionsId);

                                areaInput.addEventListener('input', function () {
                                    clearTimeout(debounceTimer);
                                    var query = this.value.trim();

                                    if (query.length < 2) {
                                        suggestionsBox.style.display = 'none';
                                        return;
                                    }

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
                                                                            if (det.latitude && det.longitude) {
                                                                                var latEl = document.getElementById('ec-lat');
                                                                                var lngEl = document.getElementById('ec-lng');
                                                                                if (latEl) latEl.value = det.latitude;
                                                                                if (lngEl) lngEl.value = det.longitude;
                                                                            }
                                                                            if (det.pincode && pinInputId) {
                                                                                var pinEl = document.getElementById(pinInputId);
                                                                                if (pinEl) pinEl.value = det.pincode;
                                                                            }
                                                                            if (det.state) {
                                                                                setSelectedStateAndDistrict(det.state, det.district);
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
                                            })
                                            .catch(function (err) {
                                                console.error('Area suggestions error:', err);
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

                            function isEnglishOnly(str) {
                                if (!str) return true;
                                return /^[\x00-\x7F]*$/.test(str);
                            }

                            var contractorInfoInFlight = false;
                            function submitContractorInfoEdit() {
                                if (contractorInfoInFlight) return;
                                var expRaw = (document.getElementById('ec-exp').value || '').trim();
                                var payload = {
                                    contractorName: document.getElementById('ec-name').value.trim(),
                                    firmName: document.getElementById('ec-firm').value.trim(),
                                    mobile: document.getElementById('ec-mobile').value.trim(),
                                    altMobile: document.getElementById('ec-altmobile').value.trim(),
                                    email: document.getElementById('ec-email').value.trim(),
                                    gstNumber: document.getElementById('ec-gst').value.trim(),
                                    experienceYears: expRaw !== '' ? (parseInt(expRaw, 10) || 0) : null,
                                    workCategories: document.getElementById('ec-cats').value.trim(),
                                    workingPattern: document.getElementById('ec-pattern').value,
                                    pincode: document.getElementById('ec-pin').value.trim(),
                                    state: document.getElementById('ec-state').value.trim(),
                                    district: document.getElementById('ec-district').value.trim(),
                                    area: document.getElementById('ec-area').value.trim(),
                                    latitude: document.getElementById('ec-lat').value ? parseFloat(document.getElementById('ec-lat').value) : null,
                                    longitude: document.getElementById('ec-lng').value ? parseFloat(document.getElementById('ec-lng').value) : null,
                                    servicePincodes: document.getElementById('ec-spins').value.trim(),
                                    serviceDistricts: (window._ecSelectedSd || []).join(','),
                                    landmark: document.getElementById('ec-landmark').value.trim(),
                                    homeAddress: document.getElementById('ec-home').value.trim(),
                                    officeAddress: document.getElementById('ec-office').value.trim()
                                };

                                if (!payload.contractorName) { return Toast.err('Contractor Name is required'); }
                                if (!payload.mobile || payload.mobile.length !== 10) { return Toast.err('Valid 10-digit Mobile is required'); }
                                if (!payload.pincode || payload.pincode.length !== 6) { return Toast.err('Valid 6-digit Pincode is required'); }
                                if (!payload.state) { return Toast.err('State is required'); }
                                if (!payload.district) { return Toast.err('District is required'); }
                                if (!payload.area) { return Toast.err('Area is required'); }

                                var allTexts = [
                                    payload.contractorName, payload.firmName, payload.workCategories,
                                    payload.area, payload.servicePincodes, payload.serviceDistricts,
                                    payload.landmark, payload.homeAddress, payload.officeAddress
                                ];
                                for (var i = 0; i < allTexts.length; i++) {
                                    if (!isEnglishOnly(allTexts[i])) {
                                        return Toast.err('Please enter all information in English only. Marathi/other languages are not allowed.');
                                    }
                                }

                                // Automatically resolve coordinates on submission if they are missing
                                if (payload.latitude === null || payload.longitude === null) {
                                    var addrToGeocode = payload.officeAddress || payload.homeAddress;
                                    if (addrToGeocode) {
                                        var parts = [addrToGeocode];
                                        var lowerAddr = addrToGeocode.toLowerCase();
                                        if (payload.landmark && lowerAddr.indexOf(payload.landmark.toLowerCase()) === -1) parts.push(payload.landmark);
                                        if (payload.district && lowerAddr.indexOf(payload.district.toLowerCase()) === -1) parts.push(payload.district);
                                        if (payload.state && lowerAddr.indexOf(payload.state.toLowerCase()) === -1) parts.push(payload.state);
                                        if (payload.pincode && lowerAddr.indexOf(payload.pincode.toLowerCase()) === -1) parts.push(payload.pincode);
                                        var q = parts.join(', ');

                                        API.get('/api/public/geocode?q=' + encodeURIComponent(q))
                                            .then(function (r) {
                                                var coords = r.data;
                                                if (coords && coords.lat && coords.lng) {
                                                    payload.latitude = coords.lat;
                                                    payload.longitude = coords.lng;
                                                }
                                                saveContractorPayload(payload);
                                            })
                                            .catch(function () {
                                                saveContractorPayload(payload);
                                            });
                                        return;
                                    }
                                }

                                saveContractorPayload(payload);
                            }

                            function uploadContractorDocuments(callback) {
                                var profileInput = document.getElementById('ec-profile');
                                var aadharInput = document.getElementById('ec-aadhar');
                                var aadharBackInput = document.getElementById('ec-aadhar-back');
                                var billInput = document.getElementById('ec-bill');

                                var hasFiles = (profileInput && profileInput.files && profileInput.files.length > 0) ||
                                    (aadharInput && aadharInput.files && aadharInput.files.length > 0) ||
                                    (aadharBackInput && aadharBackInput.files && aadharBackInput.files.length > 0) ||
                                    (billInput && billInput.files && billInput.files.length > 0);

                                if (!hasFiles) {
                                    callback();
                                    return;
                                }

                                var formData = new FormData();
                                if (profileInput && profileInput.files && profileInput.files.length > 0) {
                                    formData.append('profileImage', profileInput.files[0]);
                                }
                                if (aadharInput && aadharInput.files && aadharInput.files.length > 0) {
                                    formData.append('aadharImage', aadharInput.files[0]);
                                }
                                if (aadharBackInput && aadharBackInput.files && aadharBackInput.files.length > 0) {
                                    formData.append('aadharBackImage', aadharBackInput.files[0]);
                                }
                                if (billInput && billInput.files && billInput.files.length > 0) {
                                    formData.append('electricBillImage', billInput.files[0]);
                                }

                                var token = sessionStorage.getItem('crm_token') || '';
                                var headers = {
                                    'Authorization': 'Bearer ' + token
                                };

                                fetch(CTX + '/api/admin/contractors/' + C_ID + '/documents', {
                                    method: 'POST',
                                    headers: headers,
                                    body: formData
                                })
                                    .then(function (res) {
                                        return res.json().then(function (data) {
                                            if (!res.ok || !data.success) {
                                                throw new Error(data.error || data.message || 'Failed to upload documents');
                                            }
                                            return data;
                                        });
                                    })
                                    .then(function () {
                                        callback();
                                    })
                                    .catch(function (e) {
                                        Toast.err('Document upload failed: ' + e.message);
                                    });
                            }

                            function saveContractorPayload(payload) {
                                contractorInfoInFlight = true;
                                var saveBtn = document.getElementById('btn-save-contractor-info');
                                if (saveBtn) {
                                    saveBtn.disabled = true;
                                    saveBtn.textContent = 'Saving...';
                                }
                                API.put('/api/admin/contractors/' + C_ID, payload)
                                    .then(function () {
                                        uploadContractorDocuments(function () {
                                            Toast.ok('Contractor information updated successfully!');
                                            Modal.close('mod-contractor-info');
                                            setTimeout(function () { location.reload(); }, 800);
                                        });
                                    })
                                    .catch(function (e) { Toast.err(e.message); })
                                    .finally(function () {
                                        contractorInfoInFlight = false;
                                        if (saveBtn) {
                                            saveBtn.disabled = false;
                                            saveBtn.textContent = 'Save Changes';
                                        }
                                    });
                            }

                            // ── Service Districts Chip-Picker for Edit Modal (max 2) ────────────
                            window._ecSelectedSd = [];

                            function renderEcSdChips() {
                                var picker = document.getElementById('ec-sd-picker');
                                if (!picker) return;
                                picker.innerHTML = '';
                                if (!_ecSelectedSd || _ecSelectedSd.length === 0) {
                                    picker.innerHTML = '<span style="color:var(--text-3);font-size:13px;">Click to add service districts...</span>';
                                    return;
                                }
                                _ecSelectedSd.forEach(function(d) {
                                    var chip = document.createElement('span');
                                    chip.style.cssText = 'display:inline-flex;align-items:center;gap:4px;background:var(--primary);color:#fff;padding:3px 10px;border-radius:999px;font-size:12px;font-weight:600;';
                                    chip.innerHTML = d + ' <span onclick="removeEcSd(\'' + d + '\')" style="cursor:pointer;font-size:14px;line-height:1;">&#10005;</span>';
                                    picker.appendChild(chip);
                                });
                            }

                            function removeEcSd(d) {
                                _ecSelectedSd = _ecSelectedSd.filter(function(x) { return x !== d; });
                                renderEcSdChips();
                            }

                            function openEcSdDropdown() {
                                if (_ecSelectedSd && _ecSelectedSd.length >= 2) { return; }
                                var dd = document.getElementById('ec-sd-dropdown');
                                var picker = document.getElementById('ec-sd-picker');
                                if (!dd || !picker) return;
                                dd.innerHTML = '';
                                
                                var _ecAllDistricts = [];
                                var distSel = document.getElementById('ec-district');
                                if (distSel) {
                                    for (var i = 0; i < distSel.options.length; i++) {
                                        var val = distSel.options[i].value;
                                        if (val) _ecAllDistricts.push(val);
                                    }
                                }

                                var primaryDistrict = document.getElementById('ec-district').value.trim();
                                var available = _ecAllDistricts.filter(function(d) {
                                    return d !== primaryDistrict && (_ecSelectedSd || []).indexOf(d) === -1;
                                });
                                if (available.length === 0) {
                                    dd.innerHTML = '<div style="padding:8px 12px;color:var(--text-3);font-size:13px;">No more districts available</div>';
                                } else {
                                    available.forEach(function(d) {
                                        var item = document.createElement('div');
                                        item.textContent = d;
                                        item.style.cssText = 'padding:8px 14px;cursor:pointer;font-size:13px;';
                                        item.onmouseover = function() { item.style.background = 'var(--hover-bg)'; };
                                        item.onmouseout = function() { item.style.background = ''; };
                                        item.onclick = function(e) {
                                            e.stopPropagation();
                                            if (!_ecSelectedSd) _ecSelectedSd = [];
                                            if (_ecSelectedSd.length < 2) { _ecSelectedSd.push(d); }
                                            renderEcSdChips();
                                            dd.style.display = 'none';
                                        };
                                        dd.appendChild(item);
                                    });
                                }
                                var rect = picker.getBoundingClientRect();
                                dd.style.left = rect.left + 'px';
                                dd.style.top = (rect.bottom + window.scrollY) + 'px';
                                dd.style.width = rect.width + 'px';
                                dd.style.display = 'block';
                                document.addEventListener('click', function hideDd(ev) {
                                    if (!dd.contains(ev.target) && ev.target !== picker) {
                                        dd.style.display = 'none';
                                        document.removeEventListener('click', hideDd);
                                    }
                                });
                            }

                            // Automatically open chat if specified in URL
                            document.addEventListener('DOMContentLoaded', function() {
                                var urlParams = new URLSearchParams(window.location.search);
                                var chatAssignmentId = urlParams.get('openChatAssignmentId');
                                var chatLeadId = urlParams.get('openChatLeadId');
                                if (chatAssignmentId && chatLeadId) {
                                    // Slight delay to ensure modals are initialized
                                    setTimeout(function() {
                                        openChat(chatAssignmentId, chatLeadId);
                                    }, 500);
                                }
                            });
                        </script>
    </body>
    </html>