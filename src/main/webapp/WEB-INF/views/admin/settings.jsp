<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Settings — AXO-G CRM</title>
            <style>
                .tabs {
                    display: flex;
                    gap: 20px;
                    border-bottom: 2px solid #e2e8f0;
                    margin-bottom: 30px;
                }

                .tab {
                    padding: 12px 20px;
                    cursor: pointer;
                    color: #64748b;
                    font-weight: 600;
                    transition: all 0.2s;
                    position: relative;
                }

                .tab-pane {
                    display: none;
                    background: #fff;
                    padding: 30px;
                    border-radius: 12px;
                    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
                }

                .tab.active {
                    color: var(--primary);
                    border-bottom: 3px solid var(--primary);
                    margin-bottom: -2px;
                }

                .tab-pane.active {
                    display: block;
                }

                .settings-grid {
                    display: grid;
                    grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
                    gap: 25px;
                }

                .config-card {
                    border: 1px solid #f1f5f9;
                    padding: 20px;
                    border-radius: 12px;
                    transition: all 0.2s;
                    background: #fff;
                }

                .config-card:hover {
                    border-color: var(--primary-light);
                    background: #f8fafc;
                }

                .config-label {
                    font-weight: 600;
                    color: #334155;
                    margin-bottom: 8px;
                    display: block;
                    font-size: 14px;
                }

                .config-input {
                    width: 100%;
                    padding: 10px 12px;
                    border: 1px solid #cbd5e1;
                    border-radius: 8px;
                    background: #fff;
                    transition: all 0.2s;
                    font-family: inherit;
                }

                .config-input:focus {
                    outline: none;
                    border-color: var(--primary);
                    box-shadow: 0 0 0 3px var(--primary-light);
                }

                .profile-header {
                    display: flex;
                    align-items: center;
                    gap: 20px;
                    margin-bottom: 40px;
                    padding-bottom: 20px;
                    border-bottom: 1px solid #f1f5f9;
                }

                .avatar-lg {
                    width: 70px;
                    height: 70px;
                    background: linear-gradient(135deg, var(--primary), #4f46e5);
                    color: #fff;
                    font-size: 28px;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    border-radius: 50%;
                    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
                    font-weight: 700;
                }

                .section-title {
                    font-size: 15px;
                    font-weight: 700;
                    color: #1e293b;
                    margin-bottom: 20px;
                    display: flex;
                    align-items: center;
                    gap: 10px;
                    text-transform: uppercase;
                    letter-spacing: 0.5px;
                }

                .section-title::before {
                    content: '';
                    width: 4px;
                    height: 16px;
                    background: var(--primary);
                    border-radius: 2px;
                }
            </style>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <h1 style="margin: 0 0 25px 0; font-size: 24px; color: #0f172a;">Settings</h1>

                            <div class="tabs">
                                <div class="tab active" data-target="profile-tab">Account & Profile</div>
                                <div class="tab" data-target="performance-tab">My Performance</div>
                                <div class="tab" data-target="system-tab" id="system-tab-btn" style="display:none">
                                    System Configuration</div>
                            </div>

                            <!-- Profile Tab -->
                            <div id="profile-tab" class="tab-pane active">
                                <div class="profile-header">
                                    <div class="avatar-lg" id="p-avatar">?</div>
                                    <div>
                                        <h2 style="margin:0; font-size: 20px; color: #1e293b;" id="p-display-name">
                                            Loading...</h2>
                                        <p class="muted" style="margin:5px 0 0; font-size: 14px;" id="p-display-role">
                                            Administrative Account</p>
                                    </div>
                                </div>

                                <div style="max-width: 550px;">
                                    <div class="section-title">Personal Information</div>
                                    <div class="form-row">
                                        <label class="config-label">Full Name</label>
                                        <input type="text" id="f-p-name" class="config-input"
                                            placeholder="Your full name">
                                    </div>
                                    <div class="form-row">
                                        <label class="config-label">Email Address</label>
                                        <input type="email" id="f-p-email" class="config-input"
                                            placeholder="email@example.com">
                                    </div>
                                    <div class="form-row">
                                        <label class="config-label">Mobile Number</label>
                                        <input type="text" id="f-p-mobile" class="config-input"
                                            placeholder="10 digit mobile">
                                    </div>


                                </div>
                            </div>

                            <!-- Performance Tab -->
                            <div id="performance-tab" class="tab-pane">
                                <div class="profile-header"
                                    style="justify-content: space-between; flex-wrap: wrap; gap: 15px; margin-bottom: 25px; align-items: flex-start;">
                                    <div>
                                        <h2 style="margin:0; font-size: 20px; color: #1e293b;">My Performance Metrics
                                        </h2>
                                        <p class="muted" style="margin:5px 0 0; font-size: 14px;">Track your own
                                            productivity and achievements.</p>
                                    </div>
                                    <div
                                        style="display: flex; flex-direction: column; align-items: flex-end; gap: 8px;">
                                        <div class="btn-group" id="my-perf-toggle"
                                            style="background: #f1f5f9; padding: 2px; border: 1px solid var(--border); border-radius: 6px; display: inline-flex;">
                                            <button class="btn-group-item active" onclick="loadMyPerformance('month')"
                                                style="padding: 6px 12px; font-size: 12px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Month</button>
                                            <button class="btn-group-item" onclick="loadMyPerformance('week')"
                                                style="padding: 6px 12px; font-size: 12px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Week</button>
                                            <button class="btn-group-item" onclick="loadMyPerformance('day')"
                                                style="padding: 6px 12px; font-size: 12px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Today</button>
                                            <button class="btn-group-item" onclick="loadMyPerformance('custom')"
                                                style="padding: 6px 12px; font-size: 12px; border: none; background: transparent; cursor: pointer; font-weight: 600; border-radius: 4px;">Custom</button>
                                        </div>
                                        <div id="my-custom-range-inputs"
                                            style="display: none; align-items: center; gap: 8px;">
                                            <input type="date" id="my-start-date" class="form-input"
                                                style="height:32px; width:125px; font-size:12px; padding: 4px 8px !important; border: 1px solid #cbd5e1; border-radius: 6px;"
                                                onchange="onMyCustomDateChange()">
                                            <span class="muted" style="font-size:12px">to</span>
                                            <input type="date" id="my-end-date" class="form-input"
                                                style="height:32px; width:125px; font-size:12px; padding: 4px 8px !important; border: 1px solid #cbd5e1; border-radius: 6px;"
                                                onchange="onMyCustomDateChange()">
                                        </div>
                                    </div>
                                </div>

                                <div id="my-perf-loading" class="spin-wrap" style="padding: 20px; display: none;">
                                    <div class="spin"></div>&nbsp; Loading my performance...
                                </div>

                                <div id="my-perf-stats" class="settings-grid"
                                    style="grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px;">
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #4f46e5;"
                                            id="my-p-created">0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Leads Created</div>
                                    </div>
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #d97706;"
                                            id="my-p-updates">0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Status Updates</div>
                                    </div>
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #16a34a;"
                                            id="my-p-assigned">0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Leads Assigned</div>
                                    </div>
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #0284c7;"
                                            id="my-p-reminders-cleared">0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Reminders Cleared</div>
                                    </div>
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #dc2626;"
                                            id="my-p-not-interested">0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Not Interested</div>
                                    </div>
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #7c3aed;"
                                            id="my-p-work-started">0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Work Started</div>
                                    </div>
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #059669;"
                                            id="my-p-site-final">0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Site Final</div>
                                    </div>
                                    <div
                                        style="background: #f8fafc; padding: 24px; border-radius: 12px; border: 1px solid #f1f5f9; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,0.02);">
                                        <div style="font-size: 32px; font-weight: 850; color: #db2777;" id="my-p-total">
                                            0</div>
                                        <div class="muted xsmall"
                                            style="font-weight: 600; text-transform: uppercase; margin-top: 6px; color: var(--text-light); font-size: 11px;">
                                            Total Actions</div>
                                    </div>
                                </div>

                                <div id="my-perf-ranking"
                                    style="margin-top: 24px; padding: 14px 20px; background: rgba(99, 102, 241, 0.05); border-radius: 10px; border: 1px solid rgba(99, 102, 241, 0.1); font-size: 13.5px; font-weight: 500; color: var(--text-muted); display: none; align-items: center; gap: 8px;">
                                    <span>🏆 Contributor Ranking Standing:</span>
                                    <strong style="color: var(--primary);" id="my-p-rank">—</strong>
                                </div>
                            </div>

                            <!-- System Tab -->
                            <div id="system-tab" class="tab-pane">
                                <div class="tbl-head" style="margin-bottom:30px">
                                    <div class="tbl-head-title">System & Integrations</div>
                                    <button class="btn btn-primary" onclick="saveSystem()">Apply Changes</button>
                                </div>

                                <div class="settings-grid" id="system-grid">
                                    <!-- Dynamic content -->
                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var USER = null;

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-settings').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Settings';

                    var todayStr = new Date().toISOString().split('T')[0];
                    document.getElementById('my-start-date').value = todayStr;
                    document.getElementById('my-end-date').value = todayStr;

                    loadMe();
                    loadProfile();

                    // Tab switching
                    document.querySelectorAll('.tab').forEach(function (t) {
                        t.onclick = function () {
                            document.querySelectorAll('.tab, .tab-pane').forEach(el => el.classList.remove('active'));
                            this.classList.add('active');
                            document.getElementById(this.dataset.target).classList.add('active');

                            if (this.dataset.target === 'system-tab') loadSystem();
                            if (this.dataset.target === 'performance-tab') loadMyPerformance('month');
                        };
                    });
                });

                function loadMe() {
                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
                        USER = r.data;
                        document.getElementById('sb-username').textContent = USER.name;
                        document.getElementById('topbar-name').textContent = USER.name;
                        document.getElementById('topbar-role').textContent = USER.role;
                        document.getElementById('topbar-avatar').textContent = USER.name.charAt(0).toUpperCase();

                        if (USER.role === 'SUPER_ADMIN') {
                            document.getElementById('system-tab-btn').style.display = 'block';
                        }
                    }).catch(function () { });
                }

                function loadProfile() {
                    API.get((window.CONTEXT_PATH || '') + '/api/settings/profile').then(r => {
                        var p = r.data;
                        document.getElementById('p-avatar').textContent = p.name.charAt(0).toUpperCase();
                        document.getElementById('p-display-name').textContent = p.name;
                        document.getElementById('p-display-role').textContent = p.role + ' • ' + (p.username);

                        document.getElementById('f-p-name').value = p.name || '';
                        document.getElementById('f-p-email').value = p.email || '';
                        document.getElementById('f-p-mobile').value = p.mobile || '';
                    }).catch(e => Toast.err('Failed to load profile details'));
                }

                function saveProfile() {
                    var btn = document.getElementById('btn-save-profile');
                    var data = {
                        name: document.getElementById('f-p-name').value,
                        email: document.getElementById('f-p-email').value,
                        mobile: document.getElementById('f-p-mobile').value
                    };

                    // Password change not supported

                    btn.disabled = true;
                    btn.textContent = 'Saving...';

                    API.post((window.CONTEXT_PATH || '') + '/api/settings/profile', data).then(r => {
                        Toast.success('Profile updated successfully');
                        // No password fields to clear
                        loadMe();
                        loadProfile();
                    }).catch(e => {
                        Toast.err(e.message || 'Update failed');
                    }).finally(() => {
                        btn.disabled = false;
                        btn.textContent = 'Save Changes';
                    });
                }

                function loadSystem() {
                    var grid = document.getElementById('system-grid');
                    grid.innerHTML = '<div class="spin"></div> Loading system configurations...';

                    API.get((window.CONTEXT_PATH || '') + '/api/settings/system').then(r => {
                        var configs = r.data;
                        var html = '';

                        var meta = {
                            'app_name': { label: 'Application Brand Name', group: 'General' },
                            'support_mobile': { label: 'Support Mobile Number', group: 'General' },
                            'support_email': { label: 'Support Email Address', group: 'General' },
                            'google_maps_key': { label: 'Google Maps API Key', group: 'Integrations' },
                            'google_places_enabled': { label: 'Google Places Autocomplete for Area Suggestions', group: 'Integrations', type: 'select', opts: [['true', '🟢 Enabled'], ['false', '🔴 Disabled']] },
                            'routes_api_enabled': { label: 'Google Routes Road Distance API', group: 'Integrations', type: 'select', opts: [['true', '🟢 Enabled'], ['false', '🔴 Disabled']] },
                            'routes_radius_km': { label: 'Routes API Radius Threshold (km)', group: 'Integrations' },
                            'routes_max_contractors': { label: 'Routes API Max Contractors per Match', group: 'Integrations' },
                            'whatsapp_enabled': { label: 'WhatsApp Automation', group: 'Integrations', type: 'select', opts: [['true', '🟢 Enabled'], ['false', '🔴 Disabled']] },
                            'whatsapp_api_url': { label: 'WhatsApp API Endpoint URL', group: 'Integrations' },
                            'whatsapp_api_key': { label: 'WhatsApp Provider Key/Token', group: 'Integrations' },
                            'whatsapp_company_id': { label: 'WhatsApp Company ID', group: 'Integrations' },
                            'whatsapp_tpl_language': { label: 'WhatsApp Template Language', group: 'Integrations' },
                            'whatsapp_tpl_welcome': { label: 'Welcome Template Name', group: 'Integrations' },
                            'whatsapp_tpl_assigned': { label: 'Assignment Template Name', group: 'Integrations' },
                            'whatsapp_tpl_contractor_assigned': { label: 'Contractor Assignment Template Name', group: 'Integrations' },
                            'whatsapp_tpl_followup': { label: 'Reminder Template Name', group: 'Integrations' },
                            'whatsapp_tpl_longterm': { label: 'Long-Term Template Name', group: 'Integrations' },
                            'whatsapp_tpl_sub_expiry': { label: 'Sub Expiry Template Name', group: 'Integrations' },
                            'whatsapp_tpl_otp': { label: 'OTP Template Name', group: 'Integrations' },

                            'matching_radius_km': { label: 'Search Radius (Kilometers)', group: 'Business Logic' },
                            'enforce_matching_radius': {
                                label: 'Enforce Matching Radius Strictly',
                                group: 'Business Logic',
                                type: 'select',
                                opts: [['false', 'Warn Only (Allow Out-of-Radius Override)'], ['true', 'Strict (Block Out-of-Radius Unless Allowed)']]
                            },
                            'msg_contractor_not_registered': { label: 'App Message: Not Registered (403)', group: 'App Messages' },
                            'msg_contractor_rejected': { label: 'App Message: Rejected Account (403)', group: 'App Messages' },
                            'msg_contractor_deactive': { label: 'App Message: Deactivated / Banned (403)', group: 'App Messages' },
                            'msg_contractor_expired': { label: 'App Message: Package Expired (403)', group: 'App Messages' },
                            'admin_ip_whitelist': { label: 'Admin Login IP Whitelist', group: 'Security' },
                            'excel_download_delay_minutes': { label: 'Excel Download Security Timer (Minutes, Min 30)', group: 'Security' },
                            'excel_alert_whatsapp_mobile': { label: 'Excel Security Alert WhatsApp Numbers (Comma-Separated, Optional)', group: 'Security' },
                            'whatsapp_tpl_excel_alert': { label: 'Excel Security Alert WhatsApp Template Name', group: 'Integrations' }
                        };

                        Object.keys(configs).sort().forEach(key => {
                            var m = meta[key] || { label: key };
                            html += '<div class="config-card">' +
                                '<label class="config-label">' + m.label + '</label>';

                            if (m.type === 'select') {
                                html += '<select class="config-input sys-cfg" data-key="' + key + '">';
                                m.opts.forEach(o => {
                                    html += '<option value="' + o[0] + '" ' + (configs[key] === o[0] ? 'selected' : '') + '>' + o[1] + '</option>';
                                });
                                html += '</select>';
                            } else {
                                html += '<input type="text" class="config-input sys-cfg" data-key="' + key + '" value="' + esc(configs[key]) + '">';
                            }

                            html += '</div>';
                        });
                        grid.innerHTML = html;
                    }).catch(e => {
                        grid.innerHTML = '<div class="err-box">Access Restricted. System settings are only available to Super Admins.</div>';
                    });
                }

                function saveSystem() {
                    var data = {};
                    document.querySelectorAll('.sys-cfg').forEach(el => {
                        data[el.dataset.key] = el.value;
                    });

                    API.post((window.CONTEXT_PATH || '') + '/api/settings/system', data).then(r => {
                        Toast.success('System configuration updated');
                        loadSystem();
                    }).catch(e => Toast.err('Failed to save system configurations'));
                }

                function loadMyPerformance(range) {
                    var lBox = document.getElementById('my-perf-loading');
                    var sBox = document.getElementById('my-perf-stats');
                    var rBox = document.getElementById('my-perf-ranking');
                    var customInputs = document.getElementById('my-custom-range-inputs');

                    lBox.style.display = 'flex';
                    sBox.style.opacity = '0.5';

                    // Toggle active classes inside sub-buttons
                    var buttons = document.querySelectorAll('#my-perf-toggle button');
                    buttons.forEach(function (btn) {
                        btn.classList.remove('active');
                        if (btn.textContent.toLowerCase() === range || (range === 'day' && btn.textContent.toLowerCase() === 'today')) {
                            btn.classList.add('active');
                        }
                    });

                    var url = (window.CONTEXT_PATH || '') + '/api/settings/profile/performance?range=' + range;
                    if (range === 'custom') {
                        customInputs.style.display = 'flex';
                        var start = document.getElementById('my-start-date').value;
                        var end = document.getElementById('my-end-date').value;
                        url += '&startDate=' + start + '&endDate=' + end;
                    } else {
                        customInputs.style.display = 'none';
                    }

                    API.get(url).then(function (r) {
                        var p = r.data;
                        lBox.style.display = 'none';
                        sBox.style.opacity = '1';

                        document.getElementById('my-p-created').textContent = p.leadsCreated || 0;
                        document.getElementById('my-p-updates').textContent = p.statusUpdates || 0;
                        document.getElementById('my-p-assigned').textContent = p.leadsAssigned || 0;
                        document.getElementById('my-p-reminders-cleared').textContent = p.remindersCleared || 0;
                        document.getElementById('my-p-not-interested').textContent = p.notInterestedCount || 0;
                        document.getElementById('my-p-work-started').textContent = (p.workStartedCount != null ? p.workStartedCount : p.siteWorkStartCount) || 0;
                        document.getElementById('my-p-site-final').textContent = p.siteFinalCount || 0;
                        document.getElementById('my-p-total').textContent = p.totalActions || 0;

                        // Optionally load team ranks to find standing
                        API.get((window.CONTEXT_PATH || '') + '/api/settings/profile/performance/standing-helper?range=' + range).then(function (resList) {
                            var list = resList.data || [];
                            var myIdx = list.findIndex(function (item) { return item.username.toLowerCase().trim() === USER.username.toLowerCase().trim(); });

                            if (myIdx > -1) {
                                var rankSuffix = myIdx === 0 ? '🥇 #1 contributor'
                                    : myIdx === 1 ? '🥈 #2 contributor'
                                        : myIdx === 2 ? '🥉 #3 contributor'
                                            : 'Rank #' + (myIdx + 1) + ' in the team';
                                document.getElementById('my-p-rank').textContent = rankSuffix;
                                rBox.style.display = 'flex';
                            } else {
                                rBox.style.display = 'none';
                            }
                        }).catch(function () {
                            rBox.style.display = 'none'; // standing-helper is optional, fail silently
                        });

                    }).catch(function (e) {
                        lBox.style.display = 'none';
                        sBox.style.opacity = '1';
                        Toast.err('Failed to load performance: ' + e.message);
                    });
                }

                function onMyCustomDateChange() {
                    loadMyPerformance('custom');
                }
            </script>
    </body>

    </html>