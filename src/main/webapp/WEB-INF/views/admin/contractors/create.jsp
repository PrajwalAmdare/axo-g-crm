<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Register Contractor — AXO-G CRM</title>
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
                                <a href="/admin/contractors">Contractors</a>
                                <span class="sep">/</span>
                                <span>Register</span>
                            </div>

                            <div class="card" style="max-width:920px">
                                <div class="card-head">
                                    <div class="card-title">&#128119; Register Contractor</div>
                                </div>
                                <div class="card-body">
                                    <div class="form-alert err" id="form-err" style="display:none"></div>

                                    <!-- Basic Info -->
                                    <div class="section-label">Basic Information</div>
                                    <div class="form-grid mb-3">
                                        <div class="form-row">
                                            <label class="form-label req">Contractor Name</label>
                                            <input type="text" id="f-name" class="form-input" placeholder="Full name">
                                            <div class="form-err" id="e-name"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Firm / Company Name</label>
                                            <input type="text" id="f-firm" class="form-input" placeholder="Optional">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Mobile Number</label>
                                            <input type="tel" id="f-mobile" class="form-input" placeholder="10-digit"
                                                maxlength="10">
                                            <div class="form-err" id="e-mobile"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Alternative Mobile</label>
                                            <input type="tel" id="f-altmobile" class="form-input" placeholder="Optional"
                                                maxlength="10">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Email</label>
                                            <input type="email" id="f-email" class="form-input">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">GST Number</label>
                                            <input type="text" id="f-gst" class="form-input" placeholder="Optional">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Experience (Years)</label>
                                            <input type="number" id="f-exp" class="form-input" min="0" max="60"
                                                placeholder="0">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Work Categories</label>
                                            <input type="text" id="f-cats" class="form-input"
                                                placeholder="Civil, Structural, Interior">
                                            <div class="form-hint">Comma-separated</div>
                                        </div>
                                    </div>

                                    <!-- Location -->
                                    <div class="section-label">Location</div>
                                    <div class="form-grid mb-3">
                                        <div class="form-row">
                                            <label class="form-label req">Pincode</label>
                                            <input type="text" id="f-pin" class="form-input" placeholder="6-digit"
                                                maxlength="6">
                                            <div class="form-err" id="e-pin"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">District</label>
                                            <input type="text" id="f-district" class="form-input"
                                                placeholder="e.g. Nagpur">
                                            <div class="form-err" id="e-district"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">State</label>
                                            <select id="f-state" class="form-input">
                                                <option value="">Select state</option>
                                                <option value="Maharashtra">Maharashtra</option>
                                                <option value="Madhya Pradesh">Madhya Pradesh</option>
                                                <option value="Gujarat">Gujarat</option>
                                                <option value="Delhi">Delhi</option>
                                                <option value="Other">Other</option>
                                            </select>
                                            <div class="form-err" id="e-state"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Service Pincodes</label>
                                            <input type="text" id="f-spins" class="form-input"
                                                placeholder="440001, 440022, 440023">
                                            <div class="form-hint">Where contractor takes work</div>
                                        </div>
                                        <div class="form-row form-full">
                                            <label class="form-label">Home Address</label>
                                            <textarea id="f-home" class="form-input" rows="2"></textarea>
                                        </div>
                                        <div class="form-row form-full">
                                            <label class="form-label">Office Address</label>
                                            <textarea id="f-office" class="form-input" rows="2"></textarea>
                                        </div>
                                    </div>

                                    <!-- Subscription -->
                                    <div class="section-label">Package &amp; Subscription</div>
                                    <div class="form-grid mb-3">
                                        <div class="form-row">
                                            <label class="form-label">Package Plan</label>
                                            <select id="f-plan" class="form-input" onchange="onPlanChange()">
                                                <option value="BASIC">Basic (Free)</option>
                                                <option value="STANDARD">Standard (&#8377;2,000)</option>
                                                <option value="PREMIUM">Premium (&#8377;5,000)</option>
                                                <option value="CUSTOM">Custom</option>
                                            </select>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Amount Paid (&#8377;)</label>
                                            <input type="number" id="f-amount" class="form-input" min="0" value="0">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Subscription Start</label>
                                            <input type="date" id="f-substart" class="form-input">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Subscription Expiry</label>
                                            <input type="date" id="f-subexpiry" class="form-input">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Initial Grade (0–5)</label>
                                            <select id="f-grade" class="form-input">
                                                <option value="0">0 — New</option>
                                                <option value="1">1 &#9733;</option>
                                                <option value="2">2 &#9733;&#9733;</option>
                                                <option value="3">3 &#9733;&#9733;&#9733;</option>
                                                <option value="4">4 &#9733;&#9733;&#9733;&#9733;</option>
                                                <option value="5">5 &#9733;&#9733;&#9733;&#9733;&#9733;</option>
                                            </select>
                                        </div>
                                    </div>

                                    <div class="form-actions">
                                        <a href="/admin/contractors" class="btn btn-outline">Cancel</a>
                                        <button class="btn btn-primary" id="save-btn" onclick="saveContractor()">
                                            Register Contractor
                                        </button>
                                    </div>
                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <style>
            .section-label {
                font-size: 11px;
                font-weight: 700;
                text-transform: uppercase;
                letter-spacing: .07em;
                color: var(--text-3);
                margin: 0 0 14px;
                padding-top: 4px;
            }
        </style>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-contractors').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Register Contractor';
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });
                    // Set default subscription start to today
                    document.getElementById('f-substart').value = new Date().toISOString().split('T')[0];
                    onPlanChange();
                });

                function onPlanChange() {
                    var plan = document.getElementById('f-plan').value;
                    var exp = document.getElementById('f-subexpiry');
                    if (plan === 'STANDARD') {
                        document.getElementById('f-amount').value = 2000;
                        var d = new Date(); d.setFullYear(d.getFullYear() + 1);
                        exp.value = d.toISOString().split('T')[0];
                    } else if (plan === 'PREMIUM') {
                        document.getElementById('f-amount').value = 5000;
                        var d = new Date(); d.setFullYear(d.getFullYear() + 1);
                        exp.value = d.toISOString().split('T')[0];
                    } else if (plan === 'BASIC') {
                        document.getElementById('f-amount').value = 0;
                        var d = new Date(); d.setFullYear(d.getFullYear() + 1);
                        exp.value = d.toISOString().split('T')[0];
                    }
                }

                function v(id) { return (document.getElementById(id).value || '').trim(); }
                function setErr(id, msg) {
                    var e = document.getElementById('e-' + id); if (e) e.textContent = msg;
                    var i = document.getElementById('f-' + id); if (i) i.classList.toggle('err', !!msg);
                }
                function clearErrs() {
                    ['name', 'mobile', 'pin', 'district', 'state'].forEach(function (k) { setErr(k, ''); });
                    var b = document.getElementById('form-err'); b.style.display = 'none'; b.textContent = '';
                }
                function validate() {
                    var ok = true;
                    if (!v('name')) { setErr('name', 'Required'); ok = false; }
                    var m = v('mobile');
                    if (!m || m.length !== 10 || !/^\d+$/.test(m)) { setErr('mobile', 'Enter valid 10-digit mobile'); ok = false; }
                    var p = v('pin');
                    if (!p || p.length !== 6 || !/^\d+$/.test(p)) { setErr('pin', 'Enter valid 6-digit pincode'); ok = false; }
                    if (!v('district')) { setErr('district', 'Required'); ok = false; }
                    if (!v('state')) { setErr('state', 'Select state'); ok = false; }
                    return ok;
                }

                function saveContractor() {
                    clearErrs();
                    if (!validate()) return;
                    var btn = document.getElementById('save-btn');
                    btn.disabled = true; btn.textContent = 'Saving...';

                    API.post('/api/admin/contractors', {
                        contractorName: v('name'),
                        firmName: v('firm'),
                        mobile: v('mobile'),
                        altMobile: v('altmobile'),
                        email: v('email'),
                        gstNumber: v('gst'),
                        experienceYears: parseInt(v('exp')) || 0,
                        workCategories: v('cats'),
                        pincode: v('pin'),
                        district: v('district'),
                        state: v('state'),
                        servicePincodes: v('spins'),
                        homeAddress: v('home'),
                        officeAddress: v('office'),
                        packagePlan: v('plan'),
                        packageAmount: parseInt(v('amount')) || 0,
                        subscriptionStart: v('substart') || null,
                        subscriptionExpiry: v('subexpiry') || null,
                        grade: parseInt(v('grade')) || 0
                    }).then(function (r) {
                        Toast.ok('Contractor registered!');
                        setTimeout(function () { window.location.href = '/admin/contractors/' + r.data.id; }, 600);
                    }).catch(function (e) {
                        btn.disabled = false; btn.textContent = 'Register Contractor';
                        var b = document.getElementById('form-err');
                        b.textContent = e.message || 'Failed'; b.style.display = 'flex';
                        window.scrollTo(0, 0);
                    });
                }
            </script>
    </body>

    </html>