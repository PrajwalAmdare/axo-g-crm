<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Employees — AXO-G CRM</title>
            <style>
                .stats-row {
                    display: grid;
                    gap: 10px;
                    margin-bottom: 12px;
                }
                
                .stat-card {
                    padding: 6px 12px !important;
                    border-radius: 8px !important;
                    gap: 8px !important;
                    min-height: 48px;
                    display: flex;
                    align-items: center;
                }
                
                .stat-card.clickable {
                    cursor: pointer;
                    transition: transform 0.2s, box-shadow 0.2s;
                }
            
                .stat-card.clickable:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 10px 20px rgba(0, 0, 0, 0.05);
                }

                .stat-val {
                    font-size: 1.1rem !important;
                    font-weight: 600 !important;
                    margin: 2px 0 0 0 !important;
                    line-height: 1;
                }
                
                .stat-lbl {
                    font-size: 10.5px !important;
                    color: #64748b;
                    line-height: 1;
                    margin-bottom: 2px;
                }
                
                .stat-icon {
                    width: 28px !important;
                    height: 28px !important;
                    border-radius: 6px !important;
                    font-size: 13px !important;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    flex-shrink: 0;
                }
                .stat-icon svg {
                    width: 16px;
                    height: 16px;
                }

                /* Premium Compact Filter Panel styling */
                .filter-panel {
                    display: flex;
                    align-items: center;
                    gap: 10px;
                    flex-wrap: wrap;
                    background: #ffffff;
                    border: 1px solid #e2e8f0;
                    border-radius: 12px;
                    padding: 6px 12px;
                    margin-bottom: 12px;
                }
                
                .filter-item {
                    display: flex;
                    align-items: center;
                    gap: 6px;
                }
                
                .filter-panel input, .filter-panel select {
                    height: 34px;
                    padding: 6px 12px;
                    border: 1px solid #e2e8f0;
                    border-radius: 8px;
                    font-size: 13px;
                    color: #334155;
                    background-color: #ffffff;
                    outline: none;
                    transition: border-color 0.2s, box-shadow 0.2s;
                    box-sizing: border-box;
                    margin-bottom: 0 !important;
                }
                .filter-panel input:focus, .filter-panel select:focus {
                    border-color: #6366f1;
                    box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.1);
                }
                
                /* Premium Action Buttons inside Filter Panel */
                .filter-panel .btn {
                    height: 34px !important;
                    padding: 0 14px !important;
                    font-size: 12.5px !important;
                    font-weight: 600 !important;
                    border-radius: 8px !important;
                    display: inline-flex !important;
                    align-items: center !important;
                    justify-content: center !important;
                    gap: 6px !important;
                    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1) !important;
                    margin-bottom: 0 !important;
                    border: 1.5px solid !important;
                    text-decoration: none !important;
                    cursor: pointer !important;
                    box-sizing: border-box !important;
                }
                .filter-panel .btn-outline {
                    background: #ffffff !important;
                    border-color: #cbd5e1 !important;
                    color: #475569 !important;
                }
                .filter-panel .btn-outline:hover {
                    background: #f8fafc !important;
                    border-color: #94a3b8 !important;
                    color: #1e293b !important;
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
                                <a href="/admin/dashboard">Home</a>
                                <span class="sep">/</span>
                                <span>Employees</span>
                            </div>

                            <div class="flex-between mb-3">
                                <div class="page-title">Employee Directory</div>
                                <a href="${pageContext.request.contextPath}/admin/employees/create" class="btn btn-primary" style="padding: 10px 24px;">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 6px;"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><line x1="19" y1="8" x2="19" y2="14"/><line x1="16" y1="11" x2="22" y2="11"/></svg>
                                    Add New Employee
                                </a>
                            </div>

                            <!-- Stats row -->
                            <div class="stats-row mb-3" style="grid-template-columns:repeat(4,1fr)">
                                <div class="stat-card clickable" data-filter="ALL">
                                    <div class="stat-icon" style="background: var(--primary-light); color: var(--primary);">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                                    </div>
                                    <div>
                                        <div class="stat-lbl">Total Workforce</div>
                                        <div class="stat-val" id="es-total">—</div>
                                    </div>
                                </div>
                                <div class="stat-card clickable" data-filter="ACTIVE">
                                    <div class="stat-icon" style="background: #dcfce7; color: #166534;">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                                    </div>
                                    <div>
                                        <div class="stat-lbl">Active Users</div>
                                        <div class="stat-val" id="es-active">—</div>
                                    </div>
                                </div>
                                <div class="stat-card clickable" data-filter="INACTIVE">
                                    <div class="stat-icon" style="background: #fee2e2; color: #991b1b;">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="18" x="3" y="3" rx="2"/><path d="m9 9 6 6"/><path d="m15 9-6 6"/></svg>
                                    </div>
                                    <div>
                                        <div class="stat-lbl">Inactive</div>
                                        <div class="stat-val" id="es-inactive">—</div>
                                    </div>
                                </div>
                                <div class="stat-card clickable" data-filter="ADMIN">
                                    <div class="stat-icon" style="background: #ede9fe; color: #5b21b6;">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10"/></svg>
                                    </div>
                                    <div>
                                        <div class="stat-lbl">Admin Tier</div>
                                        <div class="stat-val" id="es-admins">—</div>
                                    </div>
                                </div>
                            </div>

                            <!-- Premium Compact Filter Panel -->
                            <div class="filter-panel">
                                <!-- Search Input -->
                                <div class="filter-item" style="flex: 2; min-width: 240px;">
                                    <input type="text" id="search" placeholder="Search by name, username or mobile..." style="width: 100%;">
                                </div>
                                
                                <!-- Role Selector -->
                                <div class="filter-item">
                                    <select id="f-role" style="width: 150px; cursor: pointer;">
                                        <option value="">All Access Roles</option>
                                        <option value="SUPER_ADMIN">Super Admin</option>
                                        <option value="ADMIN">Admin</option>
                                        <option value="EMPLOYEE">Employee</option>
                                    </select>
                                </div>
                                
                                <!-- Status Selector -->
                                <div class="filter-item">
                                    <select id="f-active" style="width: 130px; cursor: pointer;">
                                        <option value="">All Statuses</option>
                                        <option value="true">Active Only</option>
                                        <option value="false">Inactive Only</option>
                                    </select>
                                </div>
                                    
                                <!-- Action Buttons -->
                                <div class="filter-item" style="margin-left: auto; gap: 6px;">
                                    <button class="btn btn-outline" onclick="resetFilters()">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8"/><path d="M21 3v5h-5"/><path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16"/><path d="M3 21v-5h5"/></svg>
                                        Reset
                                    </button>
                                </div>
                            </div>

                            <!-- Table -->
                            <div class="card" style="padding: 0; overflow: hidden;">
                                <div class="tbl-wrap">
                                    <table style="width: 100%; border-collapse: collapse;">
                                        <thead>
                                            <tr>
                                                <th style="padding-left: 24px;">Employee</th>
                                                <th>Contact</th>
                                                <th>Access Tier</th>
                                                <th>Managed Regions</th>
                                                <th>Account Status</th>
                                                <th style="text-align: right; padding-right: 24px;">Actions</th>
                                            </tr>
                                        </thead>
                                        <tbody id="emp-tbody">
                                            <tr>
                                                <td colspan="6" class="spin-wrap" style="padding: 60px 0;">
                                                    <div class="spin"></div><br><span class="muted small">Loading directory...</span>
                                                </td>
                                            </tr>
                                        </tbody>
                                    </table>
                                    <div class="pagination" id="pg-bar" style="display:none; padding: 20px 24px; border-top: 1px solid var(--border-light);">
                                        <div class="pg-info" id="pg-info" style="font-weight: 600; color: var(--text-2);"></div>
                                        <div style="display: flex; gap: 8px;">
                                            <button class="pg-btn" id="pg-prev" style="width: 40px; height: 40px; border-radius: 10px;">&larr;</button>
                                            <div id="pg-nums" style="display:flex;gap:4px"></div>
                                            <button class="pg-btn" id="pg-next" style="width: 40px; height: 40px; border-radius: 10px;">&rarr;</button>
                                        </div>
                                    </div>
                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <!-- Toggle Active Modal -->
        <div class="modal-bg" id="mod-toggle">
            <div class="modal" style="width: 420px;">
                <div class="modal-hd">
                    <div class="modal-title" id="mt-title">Confirm Status Change</div>
                    <div class="modal-x" onclick="Modal.close('mod-toggle')">&times;</div>
                </div>
                <div class="modal-bd" style="padding: 24px; text-align: center;">
                    <div id="mt-icon-box" style="width: 60px; height: 60px; border-radius: 30px; display: flex; align-items: center; justify-content: center; margin: 0 auto 20px; font-size: 24px;"></div>
                    <p id="mt-msg" style="color: var(--text-2); font-size: 15px; font-weight: 500;"></p>
                </div>
                <div class="modal-ft" style="background: #f8fafc; border-top: 1px solid var(--border-light); padding: 16px 24px; display: grid; grid-template-columns: 1fr 1.5fr; gap: 12px;">
                    <button class="btn btn-outline" onclick="Modal.close('mod-toggle')">Discard</button>
                    <button class="btn" id="mt-confirm-btn">Apply Change</button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var CTX = '${pageContext.request.contextPath}';
                var S = { page: 0, size: 15, search: '', role: '', isActive: '' };

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-employees').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Workforce';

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
                    bindCards();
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

                function resetFilters() {
                    document.getElementById('search').value = '';
                    document.getElementById('f-role').value = '';
                    document.getElementById('f-active').value = '';
                    S.search = '';
                    S.role = '';
                    S.isActive = '';
                    S.page = 0;
                    loadEmployees();
                }

                function bindCards() {
                    document.querySelectorAll('.stat-card.clickable').forEach(function(card) {
                        card.addEventListener('click', function() {
                            var f = this.getAttribute('data-filter');
                            if (f === 'ALL') {
                                document.getElementById('f-role').value = '';
                                document.getElementById('f-active').value = '';
                                S.role = '';
                                S.isActive = '';
                            } else if (f === 'ACTIVE') {
                                document.getElementById('f-role').value = '';
                                document.getElementById('f-active').value = 'true';
                                S.role = '';
                                S.isActive = 'true';
                            } else if (f === 'INACTIVE') {
                                document.getElementById('f-role').value = '';
                                document.getElementById('f-active').value = 'false';
                                S.role = '';
                                S.isActive = 'false';
                            } else if (f === 'ADMIN') {
                                document.getElementById('f-role').value = 'ADMIN';
                                document.getElementById('f-active').value = '';
                                S.role = 'ADMIN';
                                S.isActive = '';
                            }
                            S.page = 0;
                            loadEmployees();
                        });
                    });
                }

                function loadEmployees() {
                    var tbody = document.getElementById('emp-tbody');
                    tbody.innerHTML = '<tr><td colspan="6" class="spin-wrap" style="padding: 60px 0;"><div class="spin"></div><br><span class="muted small">Refreshing workforce directory...</span></td></tr>';

                    var q = '?page=' + S.page + '&size=' + S.size;
                    if (S.search) q += '&search=' + encodeURIComponent(S.search);
                    if (S.role) q += '&role=' + encodeURIComponent(S.role);
                    if (S.isActive !== '') q += '&isActive=' + S.isActive;

                    API.get('/api/admin/employees' + q).then(function (r) {
                        renderTable(r.data.content);
                        renderPagination(r.data);
                    }).catch(function (e) {
                        tbody.innerHTML = '<tr><td colspan="6" class="empty">' + esc(e.message) + '</td></tr>';
                    });
                }

                function renderTable(list) {
                    var tbody = document.getElementById('emp-tbody');
                    if (!list || list.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="6"><div class="empty" style="padding: 80px 0;"><div class="empty-icon" style="font-size: 48px; opacity: 0.2; margin-bottom: 16px;">👥</div><div style="font-weight: 700; color: var(--text-2);">No matching employees found</div></div></td></tr>';
                        return;
                    }
                    tbody.innerHTML = list.map(function (e) {
                        var roleBadge = e.role === 'SUPER_ADMIN'
                            ? '<span class="badge" style="background:#ede9fe;color:#5b21b6; border: none;">Super Admin</span>'
                            : e.role === 'ADMIN'
                                ? '<span class="badge" style="background:#dbeafe;color:#1e40af; border: none;">Regional Admin</span>'
                                : '<span class="badge" style="background:#f1f5f9;color:#475569; border: none;">Employee</span>';

                        var activeBadge = e.isActive
                            ? '<span class="badge" style="background:#dcfce7;color:#166534; border: none; padding-left: 10px; position: relative;"><span style="width: 6px; height: 6px; background: #22c55e; border-radius: 50%; position: absolute; left: 0; top: 50%; transform: translateY(-50%);"></span> Active</span>'
                            : '<span class="badge" style="background:#fee2e2;color:#991b1b; border: none; padding-left: 10px; position: relative;"><span style="width: 6px; height: 6px; background: #ef4444; border-radius: 50%; position: absolute; left: 0; top: 50%; transform: translateY(-50%);"></span> Inactive</span>';

                        var regions = (e.stateList || []).length + ' States, ' + (e.districtList || []).length + ' Districts';
                        if (e.role === 'SUPER_ADMIN') regions = '<span class="badge" style="background: var(--primary-light); color: var(--primary); border: none;">Global Access</span>';

                        return '<tr class="tr-click" onclick="location.href=\'' + CTX + '/admin/employees/' + e.id + '\'">'
                            + '<td style="padding-left: 24px;"><div style="display: flex; align-items: center; gap: 12px;">'
                            + '  <div style="width: 40px; height: 40px; border-radius: 12px; background: linear-gradient(135deg, var(--primary), #818cf8); color: white; display: flex; align-items: center; justify-content: center; font-weight: 800; font-size: 14px;">' + e.name.charAt(0).toUpperCase() + '</div>'
                            + '  <div>'
                            + '    <div class="fw" style="font-size: 14.5px;">' + esc(e.name) + '</div>'
                            + '    <div class="muted small">@' + esc(e.username) + '</div>'
                            + '  </div>'
                            + '</div></td>'
                            + '<td><div>' + esc(e.mobile) + '</div><div class="muted small">' + esc(e.email || 'No email') + '</div></td>'
                            + '<td>' + roleBadge + '</td>'
                            + '<td><div class="small fw" style="color: var(--text-2);">' + regions + '</div></td>'
                            + '<td>' + activeBadge + '</td>'
                            + '<td style="text-align: right; padding-right: 24px;" onclick="event.stopPropagation()">'
                            + '  <div style="display: flex; gap: 8px; justify-content: flex-end;">'
                            + '    <a href="' + CTX + '/admin/employees/' + e.id + '" class="btn btn-outline" style="padding: 6px 12px; font-size: 12px;">Manage</a>'
                            + '    <button onclick="confirmToggle(' + e.id + ',\'' + esc(e.name) + '\',' + e.isActive + ')" '
                            + '            class="btn ' + (e.isActive ? 'btn-outline' : 'btn-primary') + '" style="padding: 6px 12px; font-size: 12px; ' + (e.isActive ? 'color: #ef4444; border-color: #fee2e2;' : '') + '">'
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
                    document.getElementById('pg-info').innerHTML = 'Page <span style="color: var(--primary);">' + (p.number + 1) + '</span> of ' + p.totalPages + ' <span class="muted" style="font-weight: 400; margin-left: 8px;">(' + p.totalElements + ' total)</span>';
                    document.getElementById('pg-prev').disabled = p.first;
                    document.getElementById('pg-next').disabled = p.last;
                    var nums = document.getElementById('pg-nums'); nums.innerHTML = '';
                    var s = Math.max(0, p.number - 1), e = Math.min(p.totalPages - 1, s + 2);
                    for (var i = s; i <= e; i++) {
                        (function (pg) {
                            var b = document.createElement('button');
                            b.className = 'pg-btn' + (pg === p.number ? ' on' : '');
                            b.style.width = '40px'; b.style.height = '40px'; b.style.borderRadius = '10px';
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
                    document.getElementById('mt-title').textContent = isActive ? 'Confirm Deactivation' : 'Confirm Activation';
                    document.getElementById('mt-msg').innerHTML =
                        isActive
                            ? 'Are you sure you want to <b>deactivate</b> ' + esc(name) + '? They will lose all system access immediately.'
                            : 'Do you want to <b>reactivate</b> ' + esc(name) + '? They will regain their assigned permissions.';
                    
                    var iconBox = document.getElementById('mt-icon-box');
                    iconBox.innerHTML = isActive ? '⚠️' : '✅';
                    iconBox.style.background = isActive ? '#fee2e2' : '#dcfce7';
                    iconBox.style.color = isActive ? '#ef4444' : '#22c55e';

                    document.getElementById('mt-confirm-btn').textContent = isActive ? 'Deactivate User' : 'Activate User';
                    document.getElementById('mt-confirm-btn').className =
                        'btn ' + (isActive ? 'btn-danger' : 'btn-primary');
                    Modal.open('mod-toggle');
                }
                
                document.getElementById('mt-confirm-btn').addEventListener('click', function () {
                    if (!pendingToggleId) return;
                    var btn = this;
                    btn.disabled = true; btn.textContent = 'Updating...';
                    
                    API.put('/api/admin/employees/' + pendingToggleId + '/toggle', {}).then(function () {
                        Toast.ok('Account status updated');
                        Modal.close('mod-toggle');
                        loadStats();
                        loadEmployees();
                    }).catch(function (e) { Toast.err(e.message); })
                    .finally(function() { btn.disabled = false; });
                });
            </script>
    </body>

    </html>