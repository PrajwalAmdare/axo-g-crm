<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Contractors — AXO-G CRM</title>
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
                                <span>Contractors</span>
                            </div>

                            <!-- Stats -->
                            <div class="stats-row" style="grid-template-columns:repeat(4,1fr)">
                                <div class="stat-card">
                                    <div class="stat-icon ic-blue">&#128119;</div>
                                    <div>
                                        <div class="stat-lbl">Total</div>
                                        <div class="stat-val" id="cs-total">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-green">&#10003;</div>
                                    <div>
                                        <div class="stat-lbl">Active</div>
                                        <div class="stat-val" id="cs-active">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-red">&#128683;</div>
                                    <div>
                                        <div class="stat-lbl">Blocked</div>
                                        <div class="stat-val" id="cs-blocked">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-yellow">&#9203;</div>
                                    <div>
                                        <div class="stat-lbl">Expired</div>
                                        <div class="stat-val" id="cs-expired">—</div>
                                    </div>
                                </div>
                            </div>

                            <!-- Filters -->
                            <div class="filters">
                                <div class="search-wrap">
                                    <span class="icon">&#128269;</span>
                                    <input type="text" id="search" placeholder="Search name, mobile, firm...">
                                </div>
                                <select id="f-district" class="f-select">
                                    <option value="">All Districts</option>
                                </select>
                                <select id="f-status" class="f-select">
                                    <option value="">All Status</option>
                                    <option value="ACTIVE">Active</option>
                                    <option value="BLOCKED">Blocked</option>
                                    <option value="DEACTIVATED">Deactivated</option>
                                    <option value="SUBSCRIPTION_EXPIRED">Expired</option>
                                </select>
                                <a href="/admin/contractors/create" class="btn btn-primary">+ Register Contractor</a>
                            </div>

                            <!-- Table -->
                            <div class="tbl-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>#</th>
                                            <th>Contractor</th>
                                            <th>Mobile</th>
                                            <th>District</th>
                                            <th>Grade</th>
                                            <th>Package</th>
                                            <th>Subscription</th>
                                            <th>Leads</th>
                                            <th>Status</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="c-tbody">
                                        <tr>
                                            <td colspan="10" class="spin-wrap">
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

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var S = { page: 0, size: 20, search: '', district: '', status: '' };

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-contractors').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Contractors';
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });
                    loadStats(); loadList(); loadDistricts();
                    bindSearch(); bindFilters(); bindPagination();
                });

                function loadStats() {
                    API.get('/api/admin/contractors/stats').then(function (r) {
                        var d = r.data;
                        setText('cs-total', d.total || 0);
                        setText('cs-active', d.active || 0);
                        setText('cs-blocked', d.blocked || 0);
                        setText('cs-expired', d.expired || 0);
                    });
                }
                function setText(id, v) { var e = document.getElementById(id); if (e) e.textContent = v; }

                function loadList() {
                    var tbody = document.getElementById('c-tbody');
                    tbody.innerHTML = '<tr><td colspan="10" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';
                    var q = '?page=' + S.page + '&size=' + S.size;
                    if (S.search) q += '&search=' + encodeURIComponent(S.search);
                    if (S.district) q += '&district=' + encodeURIComponent(S.district);
                    if (S.status) q += '&status=' + encodeURIComponent(S.status);
                    API.get('/api/admin/contractors' + q).then(function (r) {
                        renderTable(r.data.content);
                        renderPagination(r.data);
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="10" class="empty">' + esc(e.message) + '</td></tr>';
                    });
                }

                function renderTable(list) {
                    var tbody = document.getElementById('c-tbody');
                    if (!list || list.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="10"><div class="empty"><div class="empty-icon">&#128119;</div>No contractors found</div></td></tr>';
                        return;
                    }
                    tbody.innerHTML = list.map(function (c) {
                        // Grade stars
                        var stars = '';
                        for (var i = 1; i <= 5; i++) stars += '<span style="color:' + (i <= c.grade ? '#f59e0b' : '#d1d5db') + '">&#9733;</span>';

                        // Package badge
                        var pkgColor = c.packagePlan === 'PREMIUM' || c.packagePlan === 'FREE_5YEAR'
                            ? 'background:#fef3c7;color:#92400e'
                            : c.packagePlan === 'STANDARD'
                                ? 'background:#dbeafe;color:#1e40af'
                                : 'background:#f1f5f9;color:#475569';
                        var pkgLabel = {
                            BASIC: 'Basic', STANDARD: 'Standard', PREMIUM: 'Premium',
                            FREE_5YEAR: 'Free 5yr', CUSTOM: 'Custom'
                        }[c.packagePlan] || c.packagePlan;

                        // Subscription
                        var subHtml = c.subscriptionExpiry
                            ? '<div style="font-size:12px">'
                            + (c.subscriptionActive
                                ? '<span style="color:#166534">&#10003; Active</span>'
                                : '<span style="color:#991b1b">&#10007; Expired</span>')
                            + ' <span class="muted small">' + c.subscriptionExpiry + '</span></div>'
                            : '<span class="muted small">—</span>';

                        // Status badge
                        var stColor = c.status === 'ACTIVE'
                            ? 'background:#dcfce7;color:#166534'
                            : c.status === 'BLOCKED'
                                ? 'background:#fee2e2;color:#991b1b'
                                : 'background:#f1f5f9;color:#475569';

                        return '<tr class="tr-click" onclick="location.href=\'/admin/contractors/' + c.id + '\'">'
                            + '<td class="muted small">#' + c.id + '</td>'
                            + '<td>'
                            + '  <div class="fw">' + esc(c.contractorName) + '</div>'
                            + '  <div class="muted small">' + esc(c.firmName || '') + '</div>'
                            + '</td>'
                            + '<td>' + esc(c.mobile) + '</td>'
                            + '<td><div>' + esc(c.district) + '</div>'
                            + '  <div class="muted small">' + esc(c.pincode) + '</div></td>'
                            + '<td><div style="font-size:15px;letter-spacing:-1px">' + stars + '</div>'
                            + '  <div class="muted small">Grade ' + c.grade + '</div></td>'
                            + '<td><span class="badge" style="' + pkgColor + '">' + pkgLabel + '</span></td>'
                            + '<td>' + subHtml + '</td>'
                            + '<td class="text-center">'
                            + '  <div class="fw" style="font-size:16px">' + c.totalLeadsSent + '</div>'
                            + '  <div class="muted small">' + c.totalFinals + ' finals</div>'
                            + '</td>'
                            + '<td><span class="badge" style="' + stColor + '">' + c.status + '</span></td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act">'
                            + '    <a href="/admin/contractors/' + c.id + '" class="act-btn act-view">View</a>'
                            + '  </div>'
                            + '</td>'
                            + '</tr>';
                    }).join('');
                }

                function renderPagination(p) {
                    var bar = document.getElementById('pg-bar');
                    if (p.totalElements === 0) { bar.style.display = 'none'; return; }
                    bar.style.display = 'flex';
                    var from = p.number * p.size + 1, to = Math.min(from + p.size - 1, p.totalElements);
                    document.getElementById('pg-info').textContent = 'Showing ' + from + '–' + to + ' of ' + p.totalElements;
                    document.getElementById('pg-prev').disabled = p.first;
                    document.getElementById('pg-next').disabled = p.last;
                    var nums = document.getElementById('pg-nums'); nums.innerHTML = '';
                    var s = Math.max(0, p.number - 2), e = Math.min(p.totalPages - 1, s + 4);
                    for (var i = s; i <= e; i++) {
                        (function (pg) {
                            var b = document.createElement('button');
                            b.className = 'pg-btn' + (pg === p.number ? ' on' : '');
                            b.textContent = pg + 1;
                            b.addEventListener('click', function () { S.page = pg; loadList(); });
                            nums.appendChild(b);
                        })(i);
                    }
                }
                function bindPagination() {
                    document.getElementById('pg-prev').addEventListener('click', function () { if (S.page > 0) { S.page--; loadList(); } });
                    document.getElementById('pg-next').addEventListener('click', function () { S.page++; loadList(); });
                }
                function loadDistricts() {
                    API.get('/api/admin/meta/districts').then(function (r) {
                        var sel = document.getElementById('f-district');
                        r.data.forEach(function (d) { var o = document.createElement('option'); o.value = d; o.textContent = d; sel.appendChild(o); });
                    }).catch(function () { });
                }
                function bindSearch() {
                    document.getElementById('search').addEventListener('input', debounce(function (e) {
                        S.search = e.target.value.trim(); S.page = 0; loadList();
                    }, 400));
                }
                function bindFilters() {
                    document.getElementById('f-district').addEventListener('change', function () { S.district = this.value; S.page = 0; loadList(); });
                    document.getElementById('f-status').addEventListener('change', function () { S.status = this.value; S.page = 0; loadList(); });
                }
            </script>
    </body>

    </html>