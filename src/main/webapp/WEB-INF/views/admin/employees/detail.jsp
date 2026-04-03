<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Employee — AXO-G CRM</title>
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
                                <a href="/admin/employees">Employees</a>
                                <span class="sep">/</span>
                                <span id="bc-name">—</span>
                            </div>

                            <div id="loading" class="spin-wrap">
                                <div class="spin"></div>&nbsp; Loading...
                            </div>

                            <div id="content" style="display:none">
                                <div style="display:grid;grid-template-columns:1fr 1fr;gap:20px">

                                    <!-- LEFT: Edit form -->
                                    <div class="card">
                                        <div class="card-head">
                                            <div>
                                                <div class="card-title" id="d-name">—</div>
                                                <div style="margin-top:5px" id="d-badges"></div>
                                            </div>
                                            <div id="d-status-badge"></div>
                                        </div>
                                        <div class="card-body">
                                            <div class="form-alert err" id="edit-err" style="display:none"></div>

                                            <div class="form-row mb-2">
                                                <label class="form-label req">Full Name</label>
                                                <input type="text" id="e-name" class="form-input">
                                            </div>
                                            <div class="form-row mb-2">
                                                <label class="form-label req">Mobile</label>
                                                <input type="tel" id="e-mobile" class="form-input" maxlength="10">
                                            </div>
                                            <div class="form-row mb-2">
                                                <label class="form-label">Email</label>
                                                <input type="email" id="e-email" class="form-input">
                                            </div>
                                            <div class="form-row mb-2">
                                                <label class="form-label">Role</label>
                                                <select id="e-role" class="form-input" onchange="onEditRoleChange()">
                                                    <option value="EMPLOYEE">Employee</option>
                                                    <option value="ADMIN">Admin</option>
                                                    <option value="SUPER_ADMIN">Super Admin</option>
                                                </select>
                                            </div>
                                            <div class="form-row mb-2">
                                                <label class="form-label">New Password</label>
                                                <input type="password" id="e-password" class="form-input"
                                                    placeholder="Leave blank to keep current">
                                            </div>
                                            <div class="form-actions mt-2">
                                                <button class="btn btn-primary" onclick="saveEdit()">Save
                                                    Changes</button>
                                            </div>
                                        </div>
                                    </div>

                                    <!-- RIGHT: District assignment -->
                                    <div style="display:flex;flex-direction:column;gap:20px">

                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">District Assignment</div>
                                            </div>
                                            <div class="card-body">
                                                <div class="form-row mb-2">
                                                    <label class="form-label">Assigned States</label>
                                                    <input type="text" id="d-states" class="form-input"
                                                        placeholder="Maharashtra, Madhya Pradesh">
                                                    <div class="form-hint">Comma-separated</div>
                                                </div>
                                                <div class="form-row mb-2">
                                                    <label class="form-label">Assigned Districts</label>
                                                    <input type="text" id="d-districts" class="form-input"
                                                        placeholder="Nagpur, Wardha, Amravati">
                                                    <div class="form-hint">Comma-separated</div>
                                                </div>

                                                <!-- Current chips display -->
                                                <div style="margin:12px 0 16px">
                                                    <div class="small muted mb-1">Currently assigned:</div>
                                                    <div id="district-chips"
                                                        style="display:flex;flex-wrap:wrap;gap:5px"></div>
                                                </div>

                                                <!-- Quick add -->
                                                <div style="margin-bottom:16px">
                                                    <div class="small muted mb-1">Quick add:</div>
                                                    <div style="display:flex;flex-wrap:wrap;gap:5px" id="quick-add">
                                                    </div>
                                                </div>

                                                <button class="btn btn-primary" style="width:100%"
                                                    onclick="saveDistricts()">
                                                    Save Districts
                                                </button>
                                            </div>
                                        </div>

                                        <!-- Info card -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Account Info</div>
                                            </div>
                                            <div class="card-body" style="padding-top:8px">
                                                <div class="info-list" id="account-info"></div>
                                            </div>
                                        </div>

                                    </div>
                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var EMP_ID = (function () { var p = window.location.pathname.split('/'); return parseInt(p[p.length - 1]); })();
                var currentEmp = null;

                var COMMON = ['Nagpur', 'Wardha', 'Amravati', 'Akola', 'Chandrapur',
                    'Pune', 'Mumbai', 'Nashik', 'Aurangabad', 'Solapur',
                    'Bhopal', 'Indore', 'Jabalpur', 'Gwalior'];

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-employees').classList.add('active');
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });
                    loadEmployee();
                    buildQuickAdd();
                });

                function loadEmployee() {
                    API.get('/api/admin/employees/' + EMP_ID).then(function (r) {
                        currentEmp = r.data;
                        renderEmployee(r.data);
                        document.getElementById('loading').style.display = 'none';
                        document.getElementById('content').style.display = 'block';
                        document.getElementById('topbar-title').textContent = r.data.name;
                    }).catch(function (e) {
                        document.getElementById('loading').innerHTML = '<div class="muted">' + esc(e.message) + '</div>';
                    });
                }

                function renderEmployee(emp) {
                    document.getElementById('bc-name').textContent = emp.name;
                    document.getElementById('d-name').textContent = emp.name;

                    // Role badge
                    var rColor = emp.role === 'SUPER_ADMIN' ? 'background:#ede9fe;color:#5b21b6'
                        : emp.role === 'ADMIN' ? 'background:#dbeafe;color:#1e40af'
                            : 'background:#f1f5f9;color:#475569';
                    document.getElementById('d-badges').innerHTML =
                        '<span class="badge" style="' + rColor + '">' + emp.role + '</span>';

                    // Active badge
                    document.getElementById('d-status-badge').innerHTML = emp.isActive
                        ? '<span class="badge" style="background:#dcfce7;color:#166534">Active</span>'
                        : '<span class="badge" style="background:#fee2e2;color:#991b1b">Inactive</span>';

                    // Populate edit form
                    document.getElementById('e-name').value = emp.name;
                    document.getElementById('e-mobile').value = emp.mobile;
                    document.getElementById('e-email').value = emp.email || '';
                    document.getElementById('e-role').value = emp.role;

                    // Populate district fields
                    var districts = emp.assignedDistricts === 'ALL' ? '' : (emp.assignedDistricts || '');
                    var states = emp.assignedStates === 'ALL' ? '' : (emp.assignedStates || '');
                    document.getElementById('d-districts').value = districts;
                    document.getElementById('d-states').value = states;

                    // Chips
                    renderDistrictChips(emp.districtList);

                    // Account info
                    document.getElementById('account-info').innerHTML = [
                        ['Username', emp.username],
                        ['Created', fmtDT(emp.createdAt)],
                        ['Created By', emp.createdBy || '—']
                    ].map(function (r) {
                        return '<div class="info-item">'
                            + '<div class="info-key">' + esc(r[0]) + '</div>'
                            + '<div class="info-val">' + esc(r[1]) + '</div>'
                            + '</div>';
                    }).join('');
                }

                function renderDistrictChips(list) {
                    var c = document.getElementById('district-chips');
                    if (!list || list.length === 0) {
                        c.innerHTML = '<span class="muted small">No districts assigned</span>';
                        return;
                    }
                    c.innerHTML = list.map(function (d) {
                        return '<span style="background:#eff6ff;color:#1e40af;padding:3px 10px;'
                            + 'border-radius:12px;font-size:12px;font-weight:600;">' + esc(d) + '</span>';
                    }).join('');
                }

                function buildQuickAdd() {
                    var container = document.getElementById('quick-add');
                    COMMON.forEach(function (d) {
                        var chip = document.createElement('button');
                        chip.type = 'button'; chip.textContent = d;
                        chip.style.cssText = 'padding:3px 10px;border-radius:12px;border:1px solid var(--border);'
                            + 'background:var(--card);font-size:12px;cursor:pointer;';
                        chip.addEventListener('click', function () {
                            var inp = document.getElementById('d-districts');
                            var parts = inp.value.trim() ? inp.value.split(',').map(function (s) { return s.trim(); }) : [];
                            if (parts.indexOf(d) === -1) { parts.push(d); inp.value = parts.join(', '); }
                        });
                        container.appendChild(chip);
                    });
                }

                function onEditRoleChange() { }

                function saveEdit() {
                    var payload = {
                        name: document.getElementById('e-name').value.trim(),
                        mobile: document.getElementById('e-mobile').value.trim(),
                        email: document.getElementById('e-email').value.trim(),
                        role: document.getElementById('e-role').value,
                        newPassword: document.getElementById('e-password').value.trim() || undefined
                    };
                    var errBox = document.getElementById('edit-err');
                    errBox.style.display = 'none';

                    API.put('/api/admin/employees/' + EMP_ID, payload).then(function () {
                        Toast.ok('Employee updated!');
                        loadEmployee();
                    }).catch(function (e) {
                        errBox.textContent = e.message; errBox.style.display = 'flex';
                    });
                }

                function saveDistricts() {
                    var raw = document.getElementById('d-districts').value;
                    var districts = raw.trim()
                        ? raw.split(',').map(function (s) { return s.trim(); }).filter(Boolean)
                        : [];
                    var rawS = document.getElementById('d-states').value;
                    var states = rawS.trim()
                        ? rawS.split(',').map(function (s) { return s.trim(); }).filter(Boolean)
                        : [];

                    API.put('/api/admin/employees/' + EMP_ID + '/districts', { districts: districts, states: states })
                        .then(function () {
                            Toast.ok('Districts saved!');
                            loadEmployee();
                        }).catch(function (e) { Toast.err(e.message); });
                }
            </script>
    </body>

    </html>