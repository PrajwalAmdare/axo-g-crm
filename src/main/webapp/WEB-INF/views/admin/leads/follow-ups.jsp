<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Reminders — AXO-G CRM</title>
            <style>
                .page-body {
                    padding: 12px 24px !important;
                }
                .tbl-wrap table {
                    width: 100%;
                }
                .tbl-wrap th {
                    background: var(--border-light);
                    color: var(--text-muted);
                    font-weight: 700;
                    font-size: 11.5px;
                    text-transform: uppercase;
                    letter-spacing: 0.02em;
                    padding: 8px 10px !important;
                    text-align: left;
                    position: sticky;
                    top: 0;
                    z-index: 10;
                    white-space: nowrap;
                }

                .tbl-wrap td {
                    padding: 8px 10px !important;
                    border-bottom: 1px solid var(--border-light);
                    font-size: 12.5px;
                    color: var(--text);
                    vertical-align: top;
                    white-space: normal;
                    word-break: break-word;
                }

                .tbl-wrap tr:hover td {
                    background: var(--bg-hover, #f8fafc);
                }

                /* Overdue card accent */
                .card-overdue {
                    border-left: 4px solid #ef4444 !important;
                }
                .card-overdue .card-head {
                    background: rgba(239, 68, 68, 0.04);
                }
                .overdue-date-chip {
                    display: inline-block;
                    background: rgba(239, 68, 68, 0.1);
                    color: #dc2626;
                    border-radius: 6px;
                    padding: 2px 7px;
                    font-size: 11px;
                    font-weight: 700;
                }
            </style>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <div class="flex-between mb-4">
                                <div>
                                    <h1 class="h2">Reminders</h1>
                                    <p class="muted">Manage your scheduled reminders for today and other dates.</p>
                                </div>
                                <div style="display:flex;gap:12px;align-items:center">
                                    <label class="form-label mb-0" id="admin-select-label" style="display:none;">Admin:</label>
                                    <select id="admin-select" class="form-input" style="width:200px; display:none;"></select>
                                    
                                    <label class="form-label mb-0">Select Date:</label>
                                    <input type="date" id="followup-date" class="form-input" style="width:180px">
                                </div>
                            </div>

                            <!-- ── OVERDUE REMINDERS ── -->
                            <div class="card card-overdue mb-4" id="overdue-card" style="display:none; margin-bottom:24px;">
                                <div class="card-head" onclick="toggleOverdue()" style="cursor:pointer;" title="Click to view/hide overdue reminders">
                                    <div class="card-title" style="color:#dc2626; display:flex; align-items:center; gap:8px;">
                                        &#9888; Overdue Reminders
                                        <span id="overdue-toggle-icon" style="font-size:12px; transition:transform 0.2s; transform:rotate(-90deg);">&#9660;</span>
                                    </div>
                                    <div class="badge" id="overdue-count-badge" style="background:rgba(239,68,68,0.12);color:#dc2626;">0</div>
                                </div>
                                <div class="card-body" id="overdue-body" style="padding:0; display:none;">
                                    <div class="tbl-wrap">
                                        <table>
                                            <thead>
                                                <tr>
                                                    <th>#</th>
                                                    <th>Customer</th>
                                                    <th>Status</th>
                                                    <th>Construction Work</th>
                                                    <th>State &amp; District</th>
                                                    <th>Follow-up Date</th>
                                                    <th>Last Note</th>
                                                    <th>Action</th>
                                                </tr>
                                            </thead>
                                            <tbody id="overdue-tbody">
                                                <tr><td colspan="8" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </div>

                            <!-- Reminders table -->
                            <div class="card">
                                <div class="card-head">
                                    <div class="card-title" id="table-title">Scheduled for Today</div>
                                    <div class="badge badge-primary" id="count-badge">0</div>
                                </div>
                                <div class="card-body" style="padding:0">
                                    <div class="tbl-wrap">
                                        <table>
                                            <thead>
                                                <tr>
                                                    <th>#</th>
                                                    <th>Customer</th>
                                                    <th>Status</th>
                                                    <th>Construction Work</th>
                                                    <th>State &amp; District</th>
                                                    <th>Last Note</th>
                                                    <th>Action</th>
                                                </tr>
                                            </thead>
                                            <tbody id="followup-tbody">
                                                <tr>
                                                    <td colspan="7" class="spin-wrap">
                                                        <div class="spin"></div>&nbsp; Loading reminders...
                                                    </td>
                                                </tr>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </div>

                        </div><!-- /page-body -->
                </div><!-- /shell-main -->
        </div><!-- /shell -->

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                let currentAdminId = null;

                function refreshFollowUps() {
                    var dateStr = document.getElementById('followup-date').value;
                    var p = dateStr.split('-');
                    var formatted = p.length === 3 ? p[2] + '/' + p[1] + '/' + p[0] : dateStr;
                    loadFollowUps(formatted, currentAdminId);
                    loadOverdueFollowUps(currentAdminId);
                }

                function formatToDDMMYYYY(d) {
                    if (!d) return '';
                    var p = d.split('-');
                    if (p.length === 3) return p[2] + '/' + p[1] + '/' + p[0];
                    return d;
                }

                function openLeadFromFollowUp(id) {
                    if (window.LeadNav) LeadNav.saveReturnContext(window.location.href, 'Reminders');
                    location.href = (window.CONTEXT_PATH || '') + '/admin/leads/' + id;
                }

                document.addEventListener('DOMContentLoaded', function () {
                    // Mark sidebar active
                    document.getElementById('nav-followups').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Reminders';

                    // Default to current date (or restored date from URL)
                    var urlParams = new URLSearchParams(window.location.search);
                    var now = new Date();
                    var todayStr = now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0') + '-' + String(now.getDate()).padStart(2, '0');
                    var initialDate = urlParams.get('date') || todayStr;
                    if (urlParams.get('adminId')) currentAdminId = urlParams.get('adminId');
                    var datePicker = document.getElementById('followup-date');
                    datePicker.value = initialDate;
                    if (initialDate !== todayStr) {
                        document.getElementById('table-title').textContent = 'Scheduled for ' + formatToDDMMYYYY(initialDate);
                    }

                    function syncFollowUpUrl() {
                        try {
                            var sp = new URLSearchParams();
                            var dv = document.getElementById('followup-date').value;
                            if (dv && dv !== todayStr) sp.set('date', dv);
                            if (currentAdminId) sp.set('adminId', currentAdminId);
                            var qs = sp.toString();
                            window.history.replaceState(null, '', window.location.pathname + (qs ? '?' + qs : ''));
                        } catch (e) {}
                    }

                    // Load admins
                    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/admins').then(function(r) {
                        var admins = r.data;
                        if (admins && admins.length > 1) {
                            admins.unshift({ id: '', name: "All Leads (All Admins)" });
                            var select = document.getElementById('admin-select');
                            select.innerHTML = admins.map(function(a) {
                                return '<option value="' + (a.id || '') + '">' + esc(a.name) + '</option>';
                            }).join('');
                            if (currentAdminId) select.value = currentAdminId;
                            select.style.display = 'block';
                            document.getElementById('admin-select-label').style.display = 'block';
                            
                            select.addEventListener('change', function() {
                                currentAdminId = this.value || null;
                                syncFollowUpUrl();
                                refreshFollowUps();
                            });
                        }
                        
                        loadFollowUps(formatToDDMMYYYY(initialDate), currentAdminId);
                        loadOverdueFollowUps(currentAdminId);
                    }).catch(function() {
                        loadFollowUps(formatToDDMMYYYY(initialDate), currentAdminId);
                        loadOverdueFollowUps(currentAdminId);
                    });

                    datePicker.addEventListener('change', function() {
                        var val = this.value; // YYYY-MM-DD
                        var title = (val === todayStr) ? 'Scheduled for Today' : 'Scheduled for ' + formatToDDMMYYYY(val);
                        document.getElementById('table-title').textContent = title;
                        syncFollowUpUrl();
                        loadFollowUps(formatToDDMMYYYY(val), currentAdminId);
                    });

                    // Load user info
                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });
                });

                function loadOverdueFollowUps(adminId) {
                    var card = document.getElementById('overdue-card');
                    var tbody = document.getElementById('overdue-tbody');
                    tbody.innerHTML = '<tr><td colspan="8" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';
                    card.style.display = 'block';

                    var url = (window.CONTEXT_PATH || '') + '/api/admin/leads/follow-ups/overdue';
                    if (adminId) url += '?adminId=' + adminId;

                    API.get(url).then(function (r) {
                        var rows = r.data;
                        document.getElementById('overdue-count-badge').textContent = rows.length;

                        if (!rows || rows.length === 0) {
                            card.style.display = 'none';
                            return;
                        }

                        card.style.display = 'block';
                        tbody.innerHTML = rows.map(function (l) {
                            var dueDateStr = l.followUpDate ? formatOverdueDate(l.followUpDate) : '—';
                            return '<tr class="tr-click" onclick="location.href=\'' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '\'">'
                                + '<td class="muted small">#' + l.id + '</td>'
                                + '<td><div class="fw">' + esc(l.customerName) + '</div>'
                                + '  <div class="muted small">' + maskMob(l.mobile) + '</div></td>'
                                + '<td>' + badgeHtml(l.status) + '</td>'
                                + '<td>' + esc(l.constructionWork || '—') + '</td>'
                                + '<td>' + (esc(l.state) ? esc(l.state) + ' - ' : '') + esc(l.district || '—') + '</td>'
                                + '<td><span class="overdue-date-chip">' + dueDateStr + '</span></td>'
                                + '<td class="muted small" style="max-width:200px">' + esc(l.note || '—') + '</td>'
                                + '<td onclick="event.stopPropagation()">'
                                + '  <div class="act">'
                                + '    <a href="' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '" class="act-btn act-view">Update</a>'
                                + '    <button onclick="dismissFollowUp(' + l.id + ', \'' + l.status + '\')" style="background:none;border:none;cursor:pointer;color:#dc2626;display:flex;align-items:center;" title="Dismiss Reminder"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6"/><path d="m9 9 6 6"/></svg></button>'
                                + '  </div>'
                                + '</td></tr>';
                        }).join('');
                    }).catch(function () {
                        card.style.display = 'none';
                    });
                }

                function toggleOverdue() {
                    var body = document.getElementById('overdue-body');
                    var icon = document.getElementById('overdue-toggle-icon');
                    if (body.style.display === 'none') {
                        body.style.display = 'block';
                        icon.style.transform = 'rotate(0deg)';
                    } else {
                        body.style.display = 'none';
                        icon.style.transform = 'rotate(-90deg)';
                    }
                }

                function formatOverdueDate(dateArr) {
                    // dateArr may be [YYYY, MM, DD] array or a string
                    if (Array.isArray(dateArr) && dateArr.length >= 3) {
                        return String(dateArr[2]).padStart(2,'0') + '/' + String(dateArr[1]).padStart(2,'0') + '/' + dateArr[0];
                    }
                    if (typeof dateArr === 'string') {
                        var p = dateArr.split('-');
                        if (p.length === 3) return p[2] + '/' + p[1] + '/' + p[0];
                    }
                    return String(dateArr);
                }

                function loadFollowUps(date, adminId) {
                    var tbody = document.getElementById('followup-tbody');
                    tbody.innerHTML = '<tr><td colspan="7" class="spin-wrap"><div class="spin"></div>&nbsp; Loading reminders...</td></tr>';

                    var url = (window.CONTEXT_PATH || '') + '/api/admin/leads/follow-ups?date=' + date;
                    if (adminId) url += '&adminId=' + adminId;

                    API.get(url).then(function (r) {
                        var rows = r.data;
                        document.getElementById('count-badge').textContent = rows.length;
                        
                        if (!rows || rows.length === 0) {
                            tbody.innerHTML = '<tr><td colspan="7" class="empty"><div class="empty-icon">&#128227;</div>No reminders scheduled for this date</td></tr>';
                            return;
                        }

                        tbody.innerHTML = rows.map(function (l) {
                            return '<tr class="tr-click" onclick="location.href=\'' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '\'">'
                                + '<td class="muted small">#' + l.id + '</td>'
                                + '<td><div class="fw">' + esc(l.customerName) + '</div>'
                                + '  <div class="muted small">' + maskMob(l.mobile) + '</div></td>'
                                + '<td>' + badgeHtml(l.status) + '</td>'
                                + '<td>' + esc(l.constructionWork || '—') + '</td>'
                                + '<td>' + (esc(l.state) ? esc(l.state) + ' - ' : '') + esc(l.district || '—') + '</td>'
                                + '<td class="muted small" style="max-width:200px">' + esc(l.note || '—') + '</td>'
                                + '<td onclick="event.stopPropagation()">'
                                + '  <div class="act">'
                                + '    <a href="' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '" class="act-btn act-view">Update</a>'
                                + '    <button onclick="dismissFollowUp(' + l.id + ', \'' + l.status + '\')" style="background:none;border:none;cursor:pointer;color:#dc2626;display:flex;align-items:center;" title="Dismiss Reminder"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6"/><path d="m9 9 6 6"/></svg></button>'
                                + '  </div>'
                                + '</td></tr>';
                        }).join('');
                    }).catch(function () { 
                        Toast.err('Failed to load reminders'); 
                        tbody.innerHTML = '<tr><td colspan="7" class="empty">Error loading data</td></tr>';
                    });
                }

                var dismissInFlight = {};
                function dismissFollowUp(leadId, status) {
                    if (dismissInFlight[leadId]) return;
                    if (!confirm('Are you sure you want to dismiss this reminder?')) return;
                    dismissInFlight[leadId] = true;

                    API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/status', {
                        status: status,
                        clearFollowUpDate: true
                    }).then(function() {
                        Toast.ok('Reminder dismissed successfully');
                        var dateStr = document.getElementById('followup-date').value;
                        var p = dateStr.split('-');
                        var formatted = p.length === 3 ? p[2] + '/' + p[1] + '/' + p[0] : dateStr;
                        loadFollowUps(formatted, currentAdminId);
                        loadOverdueFollowUps(currentAdminId);
                    }).catch(function(err) {
                        Toast.err('Failed to dismiss reminder: ' + err.message);
                    }).finally(function() {
                        delete dismissInFlight[leadId];
                    });
                }
            </script>
    </body>

    </html>
