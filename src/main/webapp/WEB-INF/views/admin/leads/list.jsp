<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Leads — AXO-G CRM</title>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <!-- Breadcrumb -->
                            <div class="breadcrumb">
                                <a href="/admin/dashboard">Home</a>
                                <span class="sep">/</span>
                                <span>Leads</span>
                            </div>

                            <!-- Status Tabs -->
                            <div class="tabs" id="tabs">
                                <button class="tab on" data-status="">All <span class="cnt"
                                        id="cnt-all">0</span></button>
                                <button class="tab" data-status="URGENT">&#9889; Urgent <span class="cnt"
                                        id="cnt-URGENT">0</span></button>
                                <button class="tab" data-status="MEDIUM">1–2 Months <span class="cnt"
                                        id="cnt-MEDIUM">0</span></button>
                                <button class="tab" data-status="LONG_TERM">3–12 Months <span class="cnt"
                                        id="cnt-LONG_TERM">0</span></button>
                                <button class="tab" data-status="UNASSIGNED">Unassigned <span class="cnt"
                                        id="cnt-UNASSIGNED">0</span></button>
                                <button class="tab" data-status="ASSIGNED">Assigned <span class="cnt"
                                        id="cnt-ASSIGNED">0</span></button>
                                <button class="tab" data-status="POSTPONED">Postponed</button>
                                <button class="tab" data-status="NOT_INTERESTED">Not Interested</button>
                                <button class="tab" data-status="CANCELLED">Cancelled</button>
                            </div>

                            <!-- Filters -->
                            <div class="filters">
                                <div class="search-wrap">
                                    <span class="icon">&#128269;</span>
                                    <input type="text" id="search" placeholder="Search name, mobile, area...">
                                </div>
                                <select id="f-district" class="f-select">
                                    <option value="">All Districts</option>
                                </select>
                                <select id="f-state" class="f-select">
                                    <option value="">All States</option>
                                    <option value="Maharashtra">Maharashtra</option>
                                    <option value="Madhya Pradesh">Madhya Pradesh</option>
                                </select>
                                <a href="/admin/leads/create" class="btn btn-primary">+ New Lead</a>
                            </div>

                            <!-- Table -->
                            <div class="tbl-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>#</th>
                                            <th>Customer</th>
                                            <th>Mobile</th>
                                            <th>District / Pin</th>
                                            <th>Work</th>
                                            <th>Budget</th>
                                            <th>Status</th>
                                            <th>Employee</th>
                                            <th>Created</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="leads-tbody">
                                        <tr>
                                            <td colspan="10" class="spin-wrap">
                                                <div class="spin"></div>&nbsp; Loading...
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>

                                <!-- Pagination -->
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

        <!-- Status Change Modal -->
        <div class="modal-bg" id="mod-status">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">Change Status</div>
                    <div class="modal-x" onclick="Modal.close('mod-status')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <input type="hidden" id="mod-lead-id">
                    <div class="form-row mb-2">
                        <label class="form-label req">New Status</label>
                        <select id="mod-status-val" class="form-input">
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
                        <input type="date" id="mod-followup" class="form-input">
                    </div>
                    <div class="form-row">
                        <label class="form-label">Note</label>
                        <textarea id="mod-note" class="form-input" rows="3"
                            placeholder="Reason for change..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-status')">Cancel</button>
                    <button class="btn btn-primary" onclick="submitStatus()">Update Status</button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                /* ── State ── */
                var S = { page: 0, size: 20, status: '', search: '', district: '', state: '' };

                document.addEventListener('DOMContentLoaded', function () {
                    // Sidebar
                    document.getElementById('nav-leads-toggle').classList.add('open');
                    document.getElementById('sub-leads').classList.add('open');
                    document.getElementById('nav-leads-all').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Leads';

                    // User
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });

                    // URL param
                    var urlStatus = new URLSearchParams(window.location.search).get('status');
                    if (urlStatus) { S.status = urlStatus; setActiveTab(urlStatus); }

                    loadCounts();
                    loadLeads();
                    loadDistricts();
                    bindTabs();
                    bindSearch();
                    bindFilters();
                    bindPagination();
                });

                /* ── Counts ── */
                function loadCounts() {
                    API.get('/api/admin/leads/counts').then(function (r) {
                        var c = r.data;
                        setText('cnt-all', c.all || 0);
                        setText('cnt-URGENT', c.URGENT || 0);
                        setText('cnt-MEDIUM', c.MEDIUM || 0);
                        setText('cnt-LONG_TERM', c.LONG_TERM || 0);
                        setText('cnt-UNASSIGNED', c.UNASSIGNED || 0);
                        setText('cnt-ASSIGNED', c.ASSIGNED || 0);
                    });
                }
                function setText(id, v) { var el = document.getElementById(id); if (el) el.textContent = v; }

                /* ── Leads ── */
                function loadLeads() {
                    var tbody = document.getElementById('leads-tbody');
                    tbody.innerHTML = '<tr><td colspan="10" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';

                    var q = '?page=' + S.page + '&size=' + S.size;
                    if (S.status) q += '&status=' + encodeURIComponent(S.status);
                    if (S.search) q += '&search=' + encodeURIComponent(S.search);
                    if (S.district) q += '&district=' + encodeURIComponent(S.district);
                    if (S.state) q += '&stateName=' + encodeURIComponent(S.state);

                    API.get('/api/admin/leads' + q).then(function (r) {
                        renderTable(r.data.content);
                        renderPagination(r.data);
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="10" class="empty">Failed to load: ' + esc(e.message) + '</td></tr>';
                    });
                }

                function renderTable(leads) {
                    var tbody = document.getElementById('leads-tbody');
                    if (!leads || leads.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="10"><div class="empty"><div class="empty-icon">&#128203;</div>No leads found</div></td></tr>';
                        return;
                    }
                    tbody.innerHTML = leads.map(function (l) {
                        return '<tr class="tr-click ' + rowCls(l.status) + '" onclick="go(\'/admin/leads/' + l.id + '\')">'
                            + '<td class="muted small">#' + l.id + '</td>'
                            + '<td><div class="fw">' + esc(l.customerName) + '</div>'
                            + '  <div class="muted small">' + esc(l.address ? l.address.substring(0, 28) : '') + '</div></td>'
                            + '<td>' + maskMob(l.mobile) + '</td>'
                            + '<td><div>' + esc(l.district || '—') + '</div>'
                            + '  <div class="muted small">' + esc(l.pincode || '') + '</div></td>'
                            + '<td>' + esc(l.constructionWork || '—') + '</td>'
                            + '<td class="muted small">' + esc(l.budget || '—') + '</td>'
                            + '<td>' + badgeHtml(l.status) + '</td>'
                            + '<td class="muted small">' + esc(l.assignedEmployeeName || '—') + '</td>'
                            + '<td class="muted small">' + fmtDate(l.createdAt) + '</td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act">'
                            + '    <a href="/admin/leads/' + l.id + '" class="act-btn act-view">View</a>'
                            + '    <button onclick="openStatus(' + l.id + ',\'' + l.status + '\')" class="act-btn act-status">Status</button>'
                            + '  </div></td>'
                            + '</tr>';
                    }).join('');
                }

                function go(url) { window.location.href = url; }

                /* ── Pagination ── */
                function renderPagination(p) {
                    var bar = document.getElementById('pg-bar');
                    if (p.totalElements === 0) { bar.style.display = 'none'; return; }
                    bar.style.display = 'flex';
                    var from = p.number * p.size + 1;
                    var to = Math.min(from + p.size - 1, p.totalElements);
                    document.getElementById('pg-info').textContent = 'Showing ' + from + '–' + to + ' of ' + p.totalElements;
                    document.getElementById('pg-prev').disabled = p.first;
                    document.getElementById('pg-next').disabled = p.last;
                    var nums = document.getElementById('pg-nums');
                    nums.innerHTML = '';
                    var s = Math.max(0, p.number - 2), e = Math.min(p.totalPages - 1, s + 4);
                    for (var i = s; i <= e; i++) {
                        (function (pg) {
                            var b = document.createElement('button');
                            b.className = 'pg-btn' + (pg === p.number ? ' on' : '');
                            b.textContent = pg + 1;
                            b.addEventListener('click', function () { S.page = pg; loadLeads(); });
                            nums.appendChild(b);
                        })(i);
                    }
                }

                function bindPagination() {
                    document.getElementById('pg-prev').addEventListener('click', function () { if (S.page > 0) { S.page--; loadLeads(); } });
                    document.getElementById('pg-next').addEventListener('click', function () { S.page++; loadLeads(); });
                }

                /* ── Tabs ── */
                function bindTabs() {
                    document.querySelectorAll('.tab').forEach(function (t) {
                        t.addEventListener('click', function () {
                            S.status = t.dataset.status || '';
                            S.page = 0;
                            setActiveTab(S.status);
                            loadLeads();
                        });
                    });
                }
                function setActiveTab(status) {
                    document.querySelectorAll('.tab').forEach(function (t) {
                        t.classList.toggle('on', (t.dataset.status || '') === status);
                    });
                }

                /* ── Search ── */
                function bindSearch() {
                    document.getElementById('search').addEventListener('input', debounce(function (e) {
                        S.search = e.target.value.trim();
                        S.page = 0;
                        loadLeads();
                    }, 400));
                }

                /* ── Filters ── */
                function loadDistricts() {
                    API.get('/api/admin/meta/districts').then(function (r) {
                        var sel = document.getElementById('f-district');
                        r.data.forEach(function (d) {
                            var o = document.createElement('option');
                            o.value = d; o.textContent = d;
                            sel.appendChild(o);
                        });
                    }).catch(function () { });
                }
                function bindFilters() {
                    document.getElementById('f-district').addEventListener('change', function () {
                        S.district = this.value; S.page = 0; loadLeads();
                    });
                    document.getElementById('f-state').addEventListener('change', function () {
                        S.state = this.value; S.page = 0; loadLeads();
                    });
                }

                /* ── Status Modal ── */
                function openStatus(id, current) {
                    document.getElementById('mod-lead-id').value = id;
                    document.getElementById('mod-status-val').value = current;
                    document.getElementById('mod-note').value = '';
                    document.getElementById('mod-followup').value = '';
                    Modal.open('mod-status');
                }
                function submitStatus() {
                    var id = document.getElementById('mod-lead-id').value;
                    API.put('/api/admin/leads/' + id + '/status', {
                        status: document.getElementById('mod-status-val').value,
                        note: document.getElementById('mod-note').value,
                        followUpDate: document.getElementById('mod-followup').value || null
                    }).then(function () {
                        Toast.ok('Status updated');
                        Modal.close('mod-status');
                        loadCounts();
                        loadLeads();
                    }).catch(function (e) { Toast.err(e.message); });
                }
            </script>
    </body>

    </html>