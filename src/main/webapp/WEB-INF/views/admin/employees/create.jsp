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
                                <a href="${pageContext.request.contextPath}/admin/employees">Employees</a>
                                <span class="sep">/</span>
                                <span>New Employee</span>
                            </div>

                            <div class="card" style="max-width: 1100px; margin: 0 auto; overflow: visible;">
                                <div class="card-head">
                                    <div class="card-title">Register New Employee</div>
                                    <div class="badge" style="background: var(--primary-light); color: var(--primary); border: none;">System Access</div>
                                </div>
                                <div class="card-body">

                                    <div class="form-alert err" id="form-err" style="display:none; margin-bottom: 24px;"></div>

                                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 40px;">
                                        
                                        <!-- LEFT: Personal & Security -->
                                        <div>
                                            <div class="section-label">Account Information</div>
                                            
                                            <div class="form-grid g2 mb-3">
                                                <div class="form-row">
                                                    <label class="form-label req">Full Name</label>
                                                    <input type="text" id="f-name" class="form-input" placeholder="e.g. John Doe">
                                                    <div class="form-err" id="e-name"></div>
                                                </div>
                                                <div class="form-row">
                                                    <label class="form-label req">Username</label>
                                                    <input type="text" id="f-username" class="form-input" placeholder="login_id" autocomplete="off">
                                                    <div class="form-err" id="e-username"></div>
                                                </div>
                                            </div>

                                            <div class="form-grid g2 mb-3">
                                                <div class="form-row">
                                                    <label class="form-label req">Mobile Number</label>
                                                    <input type="tel" id="f-mobile" class="form-input" placeholder="10-digit number" maxlength="10">
                                                    <div class="form-err" id="e-mobile"></div>
                                                </div>
                                                <div class="form-row">
                                                    <label class="form-label">Email Address</label>
                                                    <input type="email" id="f-email" class="form-input" placeholder="john@example.com">
                                                </div>
                                            </div>

                                            <div class="form-grid g2 mb-3">
                                                <div class="form-row">
                                                    <label class="form-label req">Access Role</label>
                                                    <select id="f-role" class="form-input" onchange="onRoleChange()">
                                                        <option value="EMPLOYEE">Employee (Standard)</option>
                                                        <option value="ADMIN">Admin (Regional)</option>
                                                        <option value="SUPER_ADMIN">Super Admin (System)</option>
                                                    </select>
                                                </div>
                                                <div class="form-row">
                                                    <label class="form-label req">Secure Password</label>
                                                    <input type="password" id="f-password" class="form-input" placeholder="Min 6 characters" autocomplete="new-password">
                                                    <div class="form-err" id="e-password"></div>
                                                </div>
                                            </div>

                                        </div>

                                        <!-- RIGHT: Territory Assignment -->
                                        <div id="district-section" style="border-left: 1px solid var(--border-light); padding-left: 40px;">
                                            <div class="section-label">Territory Access</div>
                                            
                                            <div class="form-grid g2 mb-3">
                                                <div class="form-row">
                                                    <label class="form-label">Primary State</label>
                                                    <select id="f-states-dd" class="form-input" onchange="loadDistrictsForState()">
                                                        <option value="">Select State...</option>
                                                    </select>
                                                </div>
                                                <div class="form-row">
                                                    <label class="form-label">State Summary</label>
                                                    <div id="state-summary" class="badge-row" style="padding: 8px; background: #f8fafc; border-radius: 10px; min-height: 40px;">
                                                        <span class="muted xsmall">None selected</span>
                                                    </div>
                                                </div>
                                            </div>

                                            <div class="form-row mb-3">
                                                <label class="form-label">Operational Districts</label>
                                                <div id="district-container" style="background: #f8fafc; border-radius: 12px; padding: 12px; height: 180px; overflow-y: auto; border: 1.5px solid var(--border);">
                                                    <div class="muted xsmall text-center" style="margin-top: 60px;">Pick a state to view districts</div>
                                                </div>
                                            </div>

                                            <div class="form-row">
                                                <label class="form-label small">Selected Districts</label>
                                                <div id="selection-summary" class="badge-row" style="padding: 8px; background: #f8fafc; border-radius: 10px; min-height: 40px;">
                                                    <span class="muted xsmall">None selected</span>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    <div style="margin-top: 40px; padding-top: 24px; border-top: 1px solid var(--border-light); display: flex; justify-content: space-between; align-items: center;">
                                        <div class="muted small">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="vertical-align: middle; margin-right: 4px;"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
                                            Super Admins automatically have access to all territories.
                                        </div>
                                        <div style="display: flex; gap: 12px;">
                                            <a href="/admin/employees" class="btn btn-outline" style="padding: 10px 24px;">Discard</a>
                                            <button class="btn btn-primary" id="save-btn" onclick="saveEmployee()" style="padding: 10px 32px;">Create Account</button>
                                        </div>
                                    </div>

                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <input type="hidden" id="f-districts">
        <input type="hidden" id="f-states">

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var SELECTED_DISTRICTS = new Set();
                var SELECTED_STATES = new Set();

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

                    // Load states dropdown
                    API.get('/api/location/states').then(function(r) {
                        var dd = document.getElementById('f-states-dd');
                        r.data.forEach(function(s) {
                            var opt = document.createElement('option');
                            opt.value = s.stateId;
                            opt.textContent = s.stateName;
                            dd.appendChild(opt);
                        });
                    });
                });

                function loadDistrictsForState() {
                    var stateId = document.getElementById('f-states-dd').value;
                    var stateName = document.getElementById('f-states-dd').options[document.getElementById('f-states-dd').selectedIndex].text;
                    var container = document.getElementById('district-container');
                    
                    if (!stateId) {
                        container.innerHTML = '<div class="muted xsmall text-center" style="margin-top:60px;">Pick a state to view districts</div>';
                        return;
                    }

                    if (stateId && stateName !== 'Select State...') {
                        SELECTED_STATES.add(stateName);
                        updateSummary();
                    }

                    container.innerHTML = '<div class="spin-wrap" style="padding: 40px 0;"><div class="spin"></div></div>';
                    
                    API.get('/api/location/districts/' + stateId).then(function(r) {
                        var list = r.data;
                        if (!list || list.length === 0) {
                            container.innerHTML = '<div class="muted xsmall text-center" style="margin-top:60px;">No districts available</div>';
                            return;
                        }
                        
                        container.innerHTML = list.map(function(d) {
                            var checked = SELECTED_DISTRICTS.has(d.districtName) ? 'checked' : '';
                            return '<div style="margin-bottom:8px; display:flex; align-items:center; gap:10px">' +
                                   '  <input type="checkbox" id="dist-' + d.id + '" value="' + d.districtName + '" ' + checked + ' onchange="toggleDistrict(\'' + d.districtName + '\', this.checked)">' +
                                   '  <label for="dist-' + d.id + '" style="cursor:pointer; font-size:13px; font-weight:500;">' + esc(d.districtName) + '</label>' +
                                   '</div>';
                        }).join('');
                    });
                }

                function toggleDistrict(name, checked) {
                    if (checked) SELECTED_DISTRICTS.add(name);
                    else SELECTED_DISTRICTS.delete(name);
                    updateSummary();
                }

                function updateSummary() {
                    var summaryD = document.getElementById('selection-summary');
                    var summaryS = document.getElementById('state-summary');
                    var dists = Array.from(SELECTED_DISTRICTS);
                    var states = Array.from(SELECTED_STATES);
                    
                    document.getElementById('f-districts').value = dists.join(', ');
                    document.getElementById('f-states').value = states.join(', ');

                    if (states.length === 0) {
                        summaryS.innerHTML = '<span class="muted xsmall">None selected</span>';
                    } else {
                        summaryS.innerHTML = states.map(function(s) {
                            return '<span class="badge" style="background:#f0fdf4;color:#166534;padding:4px 10px;font-size:11px;border:1px solid #dcfce7">' + 
                                   esc(s) + ' <span style="cursor:pointer;margin-left:6px;opacity:0.6" onclick="removeState(\''+s+'\')">&times;</span></span>';
                        }).join('');
                    }

                    if (dists.length === 0) {
                        summaryD.innerHTML = '<span class="muted xsmall">None selected</span>';
                    } else {
                        summaryD.innerHTML = dists.map(function(d) {
                            return '<span class="badge" style="background:#eff6ff;color:#1e40af;padding:4px 10px;font-size:11px;border:1px solid #dbeafe">' + 
                                   esc(d) + ' <span style="cursor:pointer;margin-left:6px;opacity:0.6" onclick="removeDistrict(\''+d+'\')">&times;</span></span>';
                        }).join('');
                    }
                }

                function removeDistrict(name) {
                    SELECTED_DISTRICTS.delete(name);
                    var cb = document.querySelector('input[type="checkbox"][value="' + name + '"]');
                    if (cb) cb.checked = false;
                    updateSummary();
                }

                function removeState(name) {
                    SELECTED_STATES.delete(name);
                    updateSummary();
                }

                function onRoleChange() {
                    var role = document.getElementById('f-role').value;
                    document.getElementById('district-section').style.opacity = role === 'SUPER_ADMIN' ? '0.4' : '1';
                    document.getElementById('district-section').style.pointerEvents = role === 'SUPER_ADMIN' ? 'none' : 'all';
                }

                function v(id) { 
                    var el = document.getElementById('f-' + id);
                    return el ? (el.value || '').trim() : '';
                }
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
                        Toast.ok('Employee created successfully!');
                        setTimeout(function () { window.location.href = CTX + '/admin/employees/' + r.data.id; }, 600);
                    }).catch(function (e) {
                        btn.disabled = false; btn.textContent = 'Create Account';
                        var b = document.getElementById('form-err');
                        b.textContent = e.message || 'Failed to create employee';
                        b.style.display = 'flex';
                        window.scrollTo(0, 0);
                    });
                }
            </script>
    </body>

    </html>