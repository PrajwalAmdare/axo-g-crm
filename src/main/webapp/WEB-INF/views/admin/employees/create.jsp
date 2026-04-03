<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>New Employee — AXO-G CRM</title>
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
                                <span>New Employee</span>
                            </div>

                            <div class="card" style="max-width:860px">
                                <div class="card-head">
                                    <div class="card-title">&#128101; New Employee</div>
                                </div>
                                <div class="card-body">

                                    <div class="form-alert err" id="form-err" style="display:none"></div>

                                    <!-- Section: Basic Info -->
                                    <div style="font-size:12px;font-weight:700;text-transform:uppercase;
                      letter-spacing:.06em;color:var(--text-3);margin-bottom:14px">
                                        Basic Information
                                    </div>
                                    <div class="form-grid mb-3">
                                        <div class="form-row">
                                            <label class="form-label req">Full Name</label>
                                            <input type="text" id="f-name" class="form-input"
                                                placeholder="Employee full name">
                                            <div class="form-err" id="e-name"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Username</label>
                                            <input type="text" id="f-username" class="form-input"
                                                placeholder="Login username" autocomplete="off">
                                            <div class="form-err" id="e-username"></div>
                                            <div class="form-hint">Lowercase letters, numbers, underscore only</div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Mobile Number</label>
                                            <input type="tel" id="f-mobile" class="form-input"
                                                placeholder="10-digit mobile" maxlength="10">
                                            <div class="form-err" id="e-mobile"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Email</label>
                                            <input type="email" id="f-email" class="form-input" placeholder="Optional">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Password</label>
                                            <input type="password" id="f-password" class="form-input"
                                                placeholder="Min 6 characters" autocomplete="new-password">
                                            <div class="form-err" id="e-password"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Role</label>
                                            <select id="f-role" class="form-input" onchange="onRoleChange()">
                                                <option value="EMPLOYEE">Employee</option>
                                                <option value="ADMIN">Admin</option>
                                                <option value="SUPER_ADMIN">Super Admin</option>
                                            </select>
                                        </div>
                                    </div>

                                    <!-- Section: District Assignment -->
                                    <div id="district-section">
                                        <div style="font-size:12px;font-weight:700;text-transform:uppercase;
                        letter-spacing:.06em;color:var(--text-3);
                        margin-bottom:14px;margin-top:8px">
                                            District &amp; State Assignment
                                        </div>
                                        <div class="form-grid mb-3">
                                            <div class="form-row">
                                                <label class="form-label">Assigned States</label>
                                                <input type="text" id="f-states" class="form-input"
                                                    placeholder="e.g. Maharashtra, Madhya Pradesh">
                                                <div class="form-hint">
                                                    Comma-separated. Leave blank for no state access.
                                                </div>
                                            </div>
                                            <div class="form-row">
                                                <label class="form-label">Assigned Districts</label>
                                                <input type="text" id="f-districts" class="form-input"
                                                    placeholder="e.g. Nagpur, Wardha, Amravati">
                                                <div class="form-hint">
                                                    Comma-separated. Employee only sees leads from these districts.
                                                </div>
                                            </div>
                                        </div>

                                        <!-- District quick-add chips -->
                                        <div style="margin-bottom:20px">
                                            <div style="font-size:12px;color:var(--text-2);margin-bottom:8px">
                                                Quick add common districts:
                                            </div>
                                            <div style="display:flex;flex-wrap:wrap;gap:6px" id="quick-districts">
                                                <!-- filled by JS -->
                                            </div>
                                        </div>
                                    </div>

                                    <div class="form-actions">
                                        <a href="/admin/employees" class="btn btn-outline">Cancel</a>
                                        <button class="btn btn-primary" id="save-btn" onclick="saveEmployee()">
                                            Create Employee
                                        </button>
                                    </div>

                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var COMMON_DISTRICTS = [
                    'Nagpur', 'Wardha', 'Amravati', 'Akola', 'Chandrapur',
                    'Pune', 'Mumbai', 'Nashik', 'Aurangabad', 'Solapur',
                    'Bhopal', 'Indore', 'Jabalpur', 'Gwalior'
                ];

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-employees').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'New Employee';

                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });

                    // Render quick-add chips
                    var container = document.getElementById('quick-districts');
                    COMMON_DISTRICTS.forEach(function (d) {
                        var chip = document.createElement('button');
                        chip.type = 'button';
                        chip.textContent = d;
                        chip.style.cssText =
                            'padding:4px 12px;border-radius:20px;border:1.5px solid var(--border);'
                            + 'background:var(--card);font-size:12.5px;cursor:pointer;transition:all .15s;';
                        chip.addEventListener('click', function () {
                            addDistrict(d);
                            chip.style.background = 'var(--primary)';
                            chip.style.color = '#fff';
                            chip.style.borderColor = 'var(--primary)';
                        });
                        container.appendChild(chip);
                    });
                });

                function onRoleChange() {
                    var role = document.getElementById('f-role').value;
                    document.getElementById('district-section').style.display =
                        role === 'SUPER_ADMIN' ? 'none' : 'block';
                }

                function addDistrict(d) {
                    var inp = document.getElementById('f-districts');
                    var current = inp.value.trim();
                    var parts = current ? current.split(',').map(function (s) { return s.trim(); }) : [];
                    if (parts.indexOf(d) === -1) {
                        parts.push(d);
                        inp.value = parts.join(', ');
                    }
                }

                function v(id) { return (document.getElementById(id).value || '').trim(); }
                function setErr(id, msg) {
                    var e = document.getElementById('e-' + id);
                    if (e) e.textContent = msg;
                    var i = document.getElementById('f-' + id);
                    if (i) i.classList.toggle('err', !!msg);
                }
                function clearErrs() {
                    ['name', 'username', 'mobile', 'password'].forEach(function (k) { setErr(k, ''); });
                    var b = document.getElementById('form-err');
                    b.style.display = 'none'; b.textContent = '';
                }

                function validate() {
                    var ok = true;
                    if (!v('name')) { setErr('name', 'Required'); ok = false; }
                    var u = v('username');
                    if (!u || u.length < 4) { setErr('username', 'Min 4 characters'); ok = false; }
                    else if (!/^[a-zA-Z0-9_]+$/.test(u)) { setErr('username', 'Only letters, numbers, underscore'); ok = false; }
                    var m = v('mobile');
                    if (!m || m.length !== 10 || !/^\d+$/.test(m)) { setErr('mobile', 'Enter valid 10-digit mobile'); ok = false; }
                    if (v('password').length < 6) { setErr('password', 'Min 6 characters'); ok = false; }
                    return ok;
                }

                function saveEmployee() {
                    clearErrs();
                    if (!validate()) return;
                    var btn = document.getElementById('save-btn');
                    btn.disabled = true; btn.textContent = 'Saving...';

                    API.post('/api/admin/employees', {
                        name: v('name'),
                        username: v('username'),
                        password: v('password'),
                        mobile: v('mobile'),
                        email: v('email'),
                        role: v('role'),
                        assignedDistricts: v('districts') || null,
                        assignedStates: v('states') || null
                    }).then(function (r) {
                        Toast.ok('Employee created!');
                        setTimeout(function () { window.location.href = '/admin/employees/' + r.data.id; }, 600);
                    }).catch(function (e) {
                        btn.disabled = false; btn.textContent = 'Create Employee';
                        var b = document.getElementById('form-err');
                        b.textContent = e.message || 'Failed to create employee';
                        b.style.display = 'flex';
                        window.scrollTo(0, 0);
                    });
                }
            </script>
    </body>

    </html>