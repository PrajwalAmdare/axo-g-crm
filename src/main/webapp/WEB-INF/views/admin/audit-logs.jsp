<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Audit Logs — AXO-G CRM</title>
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
                                <span>Audit Logs</span>
                            </div>

                            <!-- Stat cards -->
                            <div class="stats-row" style="grid-template-columns:repeat(5,1fr);margin-bottom:24px">
                                <div class="stat-card">
                                    <div class="stat-icon ic-blue">&#128203;</div>
                                    <div>
                                        <div class="stat-lbl">Total Events</div>
                                        <div class="stat-val" id="st-total">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-yellow">&#11088;</div>
                                    <div>
                                        <div class="stat-lbl">Grade Changes</div>
                                        <div class="stat-val" id="st-grade">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-red">&#128683;</div>
                                    <div>
                                        <div class="stat-lbl">Block Events</div>
                                        <div class="stat-val" id="st-block">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-green">&#127942;</div>
                                    <div>
                                        <div class="stat-lbl">Memberships</div>
                                        <div class="stat-val" id="st-member">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-purple">&#128176;</div>
                                    <div>
                                        <div class="stat-lbl">Payments</div>
                                        <div class="stat-val" id="st-pay">—</div>
                                    </div>
                                </div>
                            </div>

                            <!-- Filters -->
                            <div class="filters">
                                <div class="search-wrap">
                                    <span class="icon">&#128269;</span>
                                    <input type="text" id="f-by" placeholder="Search by employee username...">
                                </div>
                                <select id="f-action" class="f-select">
                                    <option value="">All Actions</option>
                                    <option value="GRADE_CHANGE">Grade Change</option>
                                    <option value="BLOCK">Block</option>
                                    <option value="UNBLOCK">Unblock</option>
                                    <option value="FREE_MEMBERSHIP_GRANTED">5yr Membership</option>
                                    <option value="FREE_MEMBERSHIP_AUTO">Auto Membership</option>
                                    <option value="SUBSCRIPTION_ACTIVATED">Subscription</option>
                                    <option value="PAYMENT_SUCCESS">Payment</option>
                                    <option value="SITE_FINAL">Site Final</option>
                                    <option value="CONTRACTOR_REGISTERED">Registration</option>
                                    <option value="EXCEL_EXPORT_REQUESTED">Excel Export Requested</option>
                                    <option value="EXCEL_EXPORT_DOWNLOADED">Excel Export Downloaded</option>
                                    <option value="EXCEL_EXPORT_REJECTED">Excel Export Blocked</option>
                                </select>
                                <select id="f-entity" class="f-select">
                                    <option value="">All Types</option>
                                    <option value="CONTRACTOR">Contractor</option>
                                    <option value="LEAD">Lead</option>
                                    <option value="EMPLOYEE">Employee</option>
                                    <option value="EXCEL_EXPORT">Excel Export</option>
                                </select>
                                <input type="date" id="f-from" class="f-select" title="From date">
                                <input type="date" id="f-to" class="f-select" title="To date">
                                <button class="btn btn-outline btn-sm" onclick="clearFilters()">
                                    Clear
                                </button>
                            </div>

                            <!-- Table -->
                            <div class="tbl-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>#</th>
                                            <th>Action</th>
                                            <th>Entity</th>
                                            <th>Entity / Name</th>
                                            <th>Old Value</th>
                                            <th>New Value</th>
                                            <th>Note</th>
                                            <th>Performed By</th>
                                            <th>Date &amp; Time</th>
                                        </tr>
                                    </thead>
                                    <tbody id="log-tbody">
                                        <tr>
                                            <td colspan="9" class="spin-wrap">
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

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var S = { page: 0, size: 30, action: '', entityType: '', performedBy: '', from: '', to: '' };

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-audit').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Audit Logs';

                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });

                    loadStats();
                    loadLogs();
                    bindFilters();
                    bindPagination();
                });

                /* ── Stats ── */
                function loadStats() {
                    API.get('/api/admin/audit-logs/stats').then(function (r) {
                        var d = r.data;
                        setText('st-total', d.total || 0);
                        setText('st-grade', d.GRADE_CHANGE || 0);
                        setText('st-block', (d.BLOCK || 0) + (d.UNBLOCK || 0));
                        setText('st-member', (d.FREE_MEMBERSHIP_GRANTED || 0) + (d.FREE_MEMBERSHIP_AUTO || 0));
                        setText('st-pay', d.PAYMENT_SUCCESS || 0);
                    }).catch(function () { });
                }
                function setText(id, v) { var e = document.getElementById(id); if (e) e.textContent = v; }

                /* ── Load Logs ── */
                function loadLogs() {
                    var tbody = document.getElementById('log-tbody');
                    tbody.innerHTML = '<tr><td colspan="9" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';

                    var q = '?page=' + S.page + '&size=' + S.size;
                    if (S.action) q += '&action=' + encodeURIComponent(S.action);
                    if (S.entityType) q += '&entityType=' + encodeURIComponent(S.entityType);
                    if (S.performedBy) q += '&performedBy=' + encodeURIComponent(S.performedBy);
                    if (S.from) q += '&from=' + S.from;
                    if (S.to) q += '&to=' + S.to;

                    API.get('/api/admin/audit-logs' + q).then(function (r) {
                        renderTable(r.data.content);
                        renderPagination(r.data);
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="9" class="empty">' + esc(e.message) + '</td></tr>';
                    });
                }

                /* ── Action badge colors ── */
                var ACTION_STYLES = {
                    GRADE_CHANGE: 'background:#fef9c3;color:#854d0e',
                    BLOCK: 'background:#fee2e2;color:#991b1b',
                    UNBLOCK: 'background:#dcfce7;color:#166534',
                    FREE_MEMBERSHIP_GRANTED: 'background:#ede9fe;color:#5b21b6',
                    FREE_MEMBERSHIP_AUTO: 'background:#ede9fe;color:#5b21b6',
                    SUBSCRIPTION_ACTIVATED: 'background:#dbeafe;color:#1e40af',
                    PAYMENT_SUCCESS: 'background:#d1fae5;color:#065f46',
                    SITE_FINAL: 'background:#bbf7d0;color:#14532d',
                    CONTRACTOR_REGISTERED: 'background:#f0fdf4;color:#166534',
                    STATUS_CHANGE: 'background:#f1f5f9;color:#475569',
                    EXCEL_EXPORT_REQUESTED: 'background:#fef3c7;color:#92400e',
                    EXCEL_EXPORT_DOWNLOADED: 'background:#dbeafe;color:#1e40af',
                    EXCEL_EXPORT_REJECTED: 'background:#fee2e2;color:#991b1b'
                };

                function renderTable(list) {
                    var tbody = document.getElementById('log-tbody');
                    if (!list || list.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="9"><div class="empty">'
                            + '<div class="empty-icon">&#128269;</div>No audit events found</div></td></tr>';
                        return;
                    }
                    tbody.innerHTML = list.map(function (a) {
                        var style = ACTION_STYLES[a.action] || 'background:#f1f5f9;color:#475569';
                        var oldVal = a.oldValue
                            ? '<span class="muted small" style="text-decoration:line-through">' + esc(a.oldValue) + '</span>'
                            : '<span class="muted small">—</span>';
                        var newVal = a.newValue
                            ? '<span class="fw" style="color:var(--primary)">' + esc(a.newValue) + '</span>'
                            : '<span class="muted small">—</span>';
                        var entityUrl = a.entityType === 'CONTRACTOR'
                            ? ((window.CONTEXT_PATH || '') + '/admin/contractors/' + a.entityId)
                            : (a.entityType === 'EMPLOYEE'
                                ? ((window.CONTEXT_PATH || '') + '/admin/employees/' + a.entityId)
                                : (a.entityType === 'EXCEL_EXPORT'
                                    ? ((window.CONTEXT_PATH || '') + '/admin/excel-security')
                                    : ((window.CONTEXT_PATH || '') + '/admin/leads/' + a.entityId)));
                        var displayEntityName = a.entityName
                            || (a.entityType === 'CONTRACTOR' ? a.contractorName : (a.entityType === 'EMPLOYEE' ? a.adminName : ''));
                        var entityHtml = '<a href="' + entityUrl + '" style="color:var(--primary);font-weight:600">#' + a.entityId + '</a>'
                            + (displayEntityName
                                ? '<div style="font-size:12px;font-weight:600;color:#0f172a;margin-top:2px">' + esc(displayEntityName) + '</div>'
                                : '');
                        var performedByHtml = a.performedByName && a.performedByName !== a.performedBy
                            ? '<div style="display:inline-flex;flex-direction:column;gap:2px;">'
                                + '<span style="background:#f1f5f9;border-radius:4px;padding:2px 8px;font-size:12px;font-weight:600;color:#0f172a">' + esc(a.performedByName) + '</span>'
                                + '<span class="muted" style="font-size:10.5px;padding-left:2px">' + esc(a.performedBy) + '</span>'
                              + '</div>'
                            : '<span style="background:#f1f5f9;border-radius:4px;padding:2px 8px;font-size:12px;font-weight:600">' + esc(a.performedBy) + '</span>';
                        return '<tr>'
                            + '<td class="muted small">#' + a.id + '</td>'
                            + '<td><span class="badge" style="' + style + '">' + esc(a.action.replace(/_/g, ' ')) + '</span></td>'
                            + '<td class="muted small">' + esc(a.entityType) + '</td>'
                            + '<td>' + entityHtml + '</td>'
                            + '<td>' + oldVal + '</td>'
                            + '<td>' + newVal + '</td>'
                            + '<td class="muted small" style="max-width:200px;word-break:break-word">'
                            + esc(a.note || '—') + '</td>'
                            + '<td>' + performedByHtml + '</td>'
                            + '<td class="muted small">' + fmtDT(a.createdAt) + '</td>'
                            + '</tr>';
                    }).join('');
                }

                /* ── Pagination ── */
                function renderPagination(p) {
                    var bar = document.getElementById('pg-bar');
                    if (p.totalElements === 0) { bar.style.display = 'none'; return; }
                    bar.style.display = 'flex';
                    var from = p.number * p.size + 1, to = Math.min(from + p.size - 1, p.totalElements);
                    document.getElementById('pg-info').textContent =
                        'Showing ' + from + '–' + to + ' of ' + p.totalElements + ' events';
                    document.getElementById('pg-prev').disabled = p.first;
                    document.getElementById('pg-next').disabled = p.last;
                    var nums = document.getElementById('pg-nums'); nums.innerHTML = '';
                    var s = Math.max(0, p.number - 2), e = Math.min(p.totalPages - 1, s + 4);
                    for (var i = s; i <= e; i++) {
                        (function (pg) {
                            var b = document.createElement('button');
                            b.className = 'pg-btn' + (pg === p.number ? ' on' : '');
                            b.textContent = pg + 1;
                            b.addEventListener('click', function () { S.page = pg; loadLogs(); });
                            nums.appendChild(b);
                        })(i);
                    }
                }
                function bindPagination() {
                    document.getElementById('pg-prev').addEventListener('click', function () {
                        if (S.page > 0) { S.page--; loadLogs(); }
                    });
                    document.getElementById('pg-next').addEventListener('click', function () {
                        S.page++; loadLogs();
                    });
                }

                /* ── Filters ── */
                function bindFilters() {
                    document.getElementById('f-by').addEventListener('input', debounce(function (e) {
                        S.performedBy = e.target.value.trim(); S.page = 0; loadLogs();
                    }, 400));
                    document.getElementById('f-action').addEventListener('change', function () {
                        S.action = this.value; S.page = 0; loadLogs();
                    });
                    document.getElementById('f-entity').addEventListener('change', function () {
                        S.entityType = this.value; S.page = 0; loadLogs();
                    });
                    document.getElementById('f-from').addEventListener('change', function () {
                        S.from = this.value; S.page = 0; loadLogs();
                    });
                    document.getElementById('f-to').addEventListener('change', function () {
                        S.to = this.value; S.page = 0; loadLogs();
                    });
                }
                function clearFilters() {
                    S = { page: 0, size: 30, action: '', entityType: '', performedBy: '', from: '', to: '' };
                    document.getElementById('f-by').value = '';
                    document.getElementById('f-action').value = '';
                    document.getElementById('f-entity').value = '';
                    document.getElementById('f-from').value = '';
                    document.getElementById('f-to').value = '';
                    loadLogs();
                    Toast.info('Filters cleared');
                }
            </script>
    </body>

    </html>