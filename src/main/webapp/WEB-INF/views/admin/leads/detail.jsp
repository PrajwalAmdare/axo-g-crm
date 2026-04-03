<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Lead Detail — AXO-G CRM</title>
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
                                <a href="/admin/leads">Leads</a>
                                <span class="sep">/</span>
                                <span id="bc-id">—</span>
                            </div>

                            <!-- Loading -->
                            <div id="loading" class="spin-wrap">
                                <div class="spin"></div>&nbsp; Loading lead...
                            </div>

                            <!-- Content -->
                            <div id="content" style="display:none">
                                <div class="detail-grid">

                                    <!-- LEFT COLUMN -->
                                    <div style="display:flex;flex-direction:column;gap:20px">

                                        <!-- Info card -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div>
                                                    <div class="card-title" id="d-name">—</div>
                                                    <div style="margin-top:6px" id="d-badge"></div>
                                                </div>
                                                <div style="display:flex;gap:8px">
                                                    <button class="btn btn-outline btn-sm"
                                                        onclick="toggleStatusPanel()">
                                                        Change Status
                                                    </button>
                                                    <button class="btn btn-primary btn-sm"
                                                        onclick="scrollToContractors()">
                                                        Assign Contractor
                                                    </button>
                                                </div>
                                            </div>
                                            <div class="card-body" style="padding-top:8px">
                                                <div class="info-list" id="info-list"></div>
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

                                    </div><!-- /left -->

                                    <!-- RIGHT COLUMN -->
                                    <div style="display:flex;flex-direction:column;gap:20px">

                                        <!-- Status change panel (hidden by default) -->
                                        <div class="card" id="status-panel" style="display:none">
                                            <div class="card-head">
                                                <div class="card-title">Change Status</div>
                                                <div class="modal-x" onclick="toggleStatusPanel()">&#10005;</div>
                                            </div>
                                            <div class="card-body">
                                                <div class="form-row mb-2">
                                                    <label class="form-label req">New Status</label>
                                                    <select id="sp-status" class="form-input">
                                                        <option value="URGENT">&#9889; Urgent</option>
                                                        <option value="MEDIUM">1–2 Months</option>
                                                        <option value="LONG_TERM">3–12 Months</option>
                                                        <option value="UNASSIGNED">Unassigned</option>
                                                        <option value="ASSIGNED">Assigned</option>
                                                        <option value="POSTPONED">Postponed</option>
                                                        <option value="NOT_INTERESTED">Not Interested</option>
                                                        <option value="CANCELLED">Cancelled</option>
                                                    </select>
                                                </div>
                                                <div class="form-row mb-2">
                                                    <label class="form-label">Follow-up Date</label>
                                                    <input type="date" id="sp-followup" class="form-input">
                                                </div>
                                                <div class="form-row mb-2">
                                                    <label class="form-label">Note</label>
                                                    <textarea id="sp-note" class="form-input" rows="2"
                                                        placeholder="Reason..."></textarea>
                                                </div>
                                                <button class="btn btn-primary" style="width:100%"
                                                    onclick="submitStatusChange()">
                                                    Update Status
                                                </button>
                                            </div>
                                        </div>

                                        <!-- Matched contractors -->
                                        <div class="card" id="contractors-card">
                                            <div class="card-head">
                                                <div class="card-title">Matched Contractors</div>
                                                <button class="btn btn-outline btn-sm" onclick="loadContractors()">
                                                    Refresh
                                                </button>
                                            </div>
                                            <div class="card-body" id="contractors-body">
                                                <div class="spin-wrap">
                                                    <div class="spin"></div>
                                                </div>
                                            </div>
                                        </div>

                                    </div><!-- /right -->

                                </div><!-- /detail-grid -->
                            </div><!-- /content -->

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
                    document.getElementById('nav-leads-toggle').classList.add('open');
                    document.getElementById('sub-leads').classList.add('open');
                    document.getElementById('nav-leads-all').classList.add('active');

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
                        loadContractors();
                        document.getElementById('loading').style.display = 'none';
                        document.getElementById('content').style.display = 'block';
                    }).catch(function (e) {
                        document.getElementById('loading').innerHTML =
                            '<div class="muted">Failed to load lead: ' + esc(e.message) + '</div>';
                    });
                }

                function renderLead(l) {
                    document.getElementById('bc-id').textContent = 'Lead #' + l.id;
                    document.getElementById('topbar-title').textContent = 'Lead #' + l.id;
                    document.getElementById('d-name').textContent = l.customerName;
                    document.getElementById('d-badge').innerHTML = badgeHtml(l.status);
                    document.getElementById('sp-status').value = l.status;

                    var rows = [
                        ['Mobile', l.mobile || '—'],
                        ['Alt Mobile', l.alternativeMobile || '—'],
                        ['Construction', l.constructionWork || '—'],
                        ['Budget', l.budget || '—'],
                        ['District', (l.district || '—') + (l.pincode ? ' – ' + l.pincode : '')],
                        ['State', l.state || '—'],
                        ['Address', l.address || '—'],
                        ['Follow-up', l.followUpDate || '—'],
                        ['Assigned To', l.assignedEmployeeName || 'Not assigned'],
                        ['Source', l.source || 'Manual'],
                        ['Note', l.note || '—'],
                        ['Created', fmtDT(l.createdAt)],
                        ['Created By', l.createdBy || '—']
                    ];

                    document.getElementById('info-list').innerHTML = rows.map(function (r) {
                        return '<div class="info-item">'
                            + '<div class="info-key">' + esc(r[0]) + '</div>'
                            + '<div class="info-val">' + esc(r[1]) + '</div>'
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
                        tl.innerHTML = items.map(function (h) {
                            return '<div class="tl-item">'
                                + '<div class="tl-dot"></div>'
                                + '<div class="tl-text">Changed to ' + badgeHtml(h.toStatus) + '</div>'
                                + '<div class="tl-meta">'
                                + (h.note ? esc(h.note) + ' &middot; ' : '')
                                + esc(h.changedBy || '') + ' &middot; ' + fmtDT(h.changedAt)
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
                            return '<div style="padding:12px 0;border-bottom:1px solid #f1f5f9">'
                                + '<div class="flex-between">'
                                + '  <div>'
                                + '    <div class="fw">' + (i + 1) + '. ' + esc(c.name) + '</div>'
                                + '    <div class="muted small">' + esc(c.firmName || '') + '</div>'
                                + '    <div class="small mt-1">'
                                + '      Grade: <strong style="color:' + gc + '">' + (c.grade || 0) + '</strong>'
                                + '      &nbsp;&middot;&nbsp; '
                                + '      &#128205; ' + (c.distanceKm ? c.distanceKm + ' km' : 'Same area')
                                + '      &nbsp;&middot;&nbsp; '
                                + '      &#128176; ' + esc(c.packageName || 'Basic')
                                + '    </div>'
                                + '  </div>'
                                + '  <button class="act-btn act-assign" onclick="assignContractor(' + c.id + ')">'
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
                        .then(function () { Toast.ok('Lead sent to contractor!'); loadLead(); })
                        .catch(function (e) { Toast.err(e.message); });
                }

                function toggleStatusPanel() {
                    var p = document.getElementById('status-panel');
                    p.style.display = p.style.display === 'none' ? 'block' : 'none';
                }

                function submitStatusChange() {
                    API.put('/api/admin/leads/' + LEAD_ID + '/status', {
                        status: document.getElementById('sp-status').value,
                        note: document.getElementById('sp-note').value,
                        followUpDate: document.getElementById('sp-followup').value || null
                    }).then(function () {
                        Toast.ok('Status updated!');
                        toggleStatusPanel();
                        loadLead();
                    }).catch(function (e) { Toast.err(e.message); });
                }

                function scrollToContractors() {
                    document.getElementById('contractors-card').scrollIntoView({ behavior: 'smooth' });
                }
            </script>
    </body>

    </html>