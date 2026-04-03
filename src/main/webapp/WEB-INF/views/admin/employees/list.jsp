<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Employees — AXO-G CRM</title>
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
                                <span>Employees</span>
                            </div>

                            <!-- Stats row -->
                            <div class="stats-row" style="grid-template-columns:repeat(4,1fr)">
                                <div class="stat-card">
                                    <div class="stat-icon ic-blue">&#128101;</div>
                                    <div>
                                        <div class="stat-lbl">Total</div>
                                        <div class="stat-val" id="es-total">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-green">&#10003;</div>
                                    <div>
                                        <div class="stat-lbl">Active</div>
                                        <div class="stat-val" id="es-active">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-yellow">&#128274;</div>
                                    <div>
                                        <div class="stat-lbl">Inactive</div>
                                        <div class="stat-val" id="es-inactive">—</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-purple">&#128100;</div>
                                    <div>
                                        <div class="stat-lbl">Admins</div>
                                        <div class="stat-val" id="es-admins">—</div>
                                    </div>
                                </div>
                            </div>

                            <!-- Filters -->
                            <div class="filters">
                                <div class="search-wrap">
                                    <span class="icon">&#128269;</span>
                                    <input type="text" id="search" placeholder="Search name, username, mobile...">
                                </div>
                                <select id="f-role" class="f-select">
                                    <option value="">All Roles</option>
                                    <option value="SUPER_ADMIN">Super Admin</option>
                                    <option value="ADMIN">Admin</option>
                                    <option value="EMPLOYEE">Employee</option>
                                </select>
                                <select id="f-active" class="f-select">
                                    <option value="">All Status</option>
                                    <option value="true">Active</option>
                                    <option value="false">Inactive</option>
                                </select>
                                <a href="/admin/employees/create" class="btn btn-primary">+ New Employee</a>
                            </div>

                            <!-- Table -->
                            <div class="tbl-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>#</th>
                                            <th>Name</th>
                                            <th>Username</th>
                                            <th>Mobile</th>
                                            <th>Role</th>
                                            <th>Districts</th>
                                            <th>Status</th>
                                            <th>Created</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="emp-tbody">
                                        <tr>
                                            <td colspan="9" class="spin-wrap">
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

        <!-- Toggle Active Modal -->
        <div class="modal-bg" id="mod-toggle">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title" id="mt-title">Confirm</div>
                    <div class="modal-x" onclick="Modal.close('mod-toggle')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <p id="mt-msg" style="color:var(--text-2);line-height:1.6"></p>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-toggle')">Cancel</button>
                    <button class="btn btn-danger" id="mt-confirm-btn">Confirm</button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var S = { page: 0, size: 20, search: '', role: '', isActive: '' };

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-employees').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Employees';

                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });

                    loadStats();
                    loadEmployees();
                    bindSearch();
                    bindFilters();
                    bindPagination();
                });

                function loadStats() {
                    API.get('/api/admin/employees/stats').then(function (r) {
                        var d = r.data;
                        setText('es-total', d.total || 0);
                        setText('es-active', d.active || 0);
                        setText('es-inactive', d.inactive || 0);
                        setText('es-admins', d.admins || 0);
                    });
                }
                function setText(id, v) { var el = document.getElementById(id); if (el) el.textContent = v; }

                function loadEmployees() {
                    var tbody = document.getElementById('emp-tbody');
                    tbody.innerHTML = '<tr><td colspan="9" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';

                    var q = '?page=' + S.page + '&size=' + S.size;
                    if (S.search) q += '&search=' + encodeURIComponent(S.search);
                    if (S.role) q += '&role=' + encodeURIComponent(S.role);
                    if (S.isActive !== '') q += '&isActive=' + S.isActive;

                    API.get('/api/admin/employees' + q).then(function (r) {
                        renderTable(r.data.content);
                        renderPagination(r.data);
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="9" class="empty">' + esc(e.message) + '</td></tr>';
                    });
                }

                function renderTable(list) {
                    var tbody = document.getElementById('emp-tbody');
                    if (!list || list.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="9"><div class="empty"><div class="empty-icon">&#128101;</div>No employees found</div></td></tr>';
                        return;
                    }
                    tbody.innerHTML = list.map(function (e) {
                        var roleBadge = e.role === 'SUPER_ADMIN'
                            ? '<span class="badge" style="background:#ede9fe;color:#5b21b6">Super Admin</span>'
                            : e.role === 'ADMIN'
                                ? '<span class="badge" style="background:#dbeafe;color:#1e40af">Admin</span>'
                                : '<span class="badge" style="background:#f1f5f9;color:#475569">Employee</span>';

                        var activeBadge = e.isActive
                            ? '<span class="badge" style="background:#dcfce7;color:#166534">Active</span>'
                            : '<span class="badge" style="background:#fee2e2;color:#991b1b">Inactive</span>';

                        var districts = e.assignedDistricts === 'ALL' || !e.assignedDistricts
                            ? '<span class="muted small">All</span>'
                            : '<span title="' + esc(e.assignedDistricts) + '" style="font-size:12px">'
                            + (e.districtList.length > 2
                                ? e.districtList.slice(0, 2).join(', ') + ' <span class="muted">+' + (e.districtList.length - 2) + '</span>'
                                : e.districtList.join(', '))
                            + '</span>';

                        return '<tr class="tr-click" onclick="location.href=\'/admin/employees/' + e.id + '\'">'
                            + '<td class="muted small">#' + e.id + '</td>'
                            + '<td><div class="fw">' + esc(e.name) + '</div>'
                            + '    <div class="muted small">' + esc(e.email || '') + '</div></td>'
                            + '<td><code style="font-size:12.5px;background:#f1f5f9;padding:2px 7px;border-radius:4px">' + esc(e.username) + '</code></td>'
                            + '<td>' + esc(e.mobile) + '</td>'
                            + '<td>' + roleBadge + '</td>'
                            + '<td>' + districts + '</td>'
                            + '<td>' + activeBadge + '</td>'
                            + '<td class="muted small">' + fmtDate(e.createdAt) + '</td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act">'
                            + '    <a href="/admin/employees/' + e.id + '" class="act-btn act-view">Edit</a>'
                            + '    <button onclick="confirmToggle(' + e.id + ',\'' + esc(e.name) + '\',' + e.isActive + ')" '
                            + '            class="act-btn ' + (e.isActive ? 'act-status' : 'act-assign') + '">'
                            + (e.isActive ? 'Deactivate' : 'Activate') + '</button>'
                            + '  </div>'
                            + '</td>'
                            + '</tr>';
                    }).join('');
                }

                /* Pagination */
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
                            b.addEventListener('click', function () { S.page = pg; loadEmployees(); });
                            nums.appendChild(b);
                        })(i);
                    }
                }
                function bindPagination() {
                    document.getElementById('pg-prev').addEventListener('click', function () { if (S.page > 0) { S.page--; loadEmployees(); } });
                    document.getElementById('pg-next').addEventListener('click', function () { S.page++; loadEmployees(); });
                }

                /* Search & Filters */
                function bindSearch() {
                    document.getElementById('search').addEventListener('input', debounce(function (e) {
                        S.search = e.target.value.trim(); S.page = 0; loadEmployees();
                    }, 400));
                }
                function bindFilters() {
                    document.getElementById('f-role').addEventListener('change', function () {
                        S.role = this.value; S.page = 0; loadEmployees();
                    });
                    document.getElementById('f-active').addEventListener('change', function () {
                        S.isActive = this.value; S.page = 0; loadEmployees();
                    });
                }

                /* Toggle Active */
                var pendingToggleId = null;
                function confirmToggle(id, name, isActive) {
                    pendingToggleId = id;
                    document.getElementById('mt-title').textContent = isActive ? 'Deactivate Employee' : 'Activate Employee';
                    document.getElementById('mt-msg').textContent =
                        isActive
                            ? 'Deactivate "' + name + '"? They will no longer be able to log in.'
                            : 'Activate "' + name + '"? They will be able to log in again.';
                    document.getElementById('mt-confirm-btn').textContent = isActive ? 'Deactivate' : 'Activate';
                    document.getElementById('mt-confirm-btn').className =
                        'btn ' + (isActive ? 'btn-danger' : 'btn-success');
                    Modal.open('mod-toggle');
                }
                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('mt-confirm-btn').addEventListener('click', function () {
                        if (!pendingToggleId) return;
                        API.put('/api/admin/employees/' + pendingToggleId + '/toggle', {}).then(function () {
                            Toast.ok('Employee status updated');
                            Modal.close('mod-toggle');
                            loadStats();
                            loadEmployees();
                        }).catch(function (e) { Toast.err(e.message); });
                    });
                });
            </script>
    </body>

    </html>