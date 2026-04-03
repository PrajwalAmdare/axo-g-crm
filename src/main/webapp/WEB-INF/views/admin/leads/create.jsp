<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>New Lead — AXO-G CRM</title>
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
                                <span>New Lead</span>
                            </div>

                            <div class="card" style="max-width:880px">
                                <div class="card-head">
                                    <div class="card-title">&#128203; New Customer Inquiry</div>
                                </div>
                                <div class="card-body">

                                    <div class="form-alert err" id="form-err" style="display:none"></div>

                                    <div class="form-grid">

                                        <div class="form-row">
                                            <label class="form-label req">Customer Name</label>
                                            <input type="text" id="f-name" class="form-input" placeholder="Full name">
                                            <div class="form-err" id="e-name"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">Mobile Number</label>
                                            <input type="tel" id="f-mobile" class="form-input"
                                                placeholder="10-digit mobile" maxlength="10">
                                            <div class="form-err" id="e-mobile"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label">Alternative Mobile</label>
                                            <input type="tel" id="f-altmobile" class="form-input" placeholder="Optional"
                                                maxlength="10">
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">Construction Work</label>
                                            <select id="f-work" class="form-input">
                                                <option value="">Select work type</option>
                                                <option>House Construction</option>
                                                <option>Renovation / Repair</option>
                                                <option>Commercial Building</option>
                                                <option>Interior Work</option>
                                                <option>Structural Work</option>
                                                <option>Plumbing / Electrical</option>
                                                <option>Other</option>
                                            </select>
                                            <div class="form-err" id="e-work"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label">Budget</label>
                                            <select id="f-budget" class="form-input">
                                                <option value="">Select range</option>
                                                <option>Below &#8377;5 Lakh</option>
                                                <option>&#8377;5–10 Lakh</option>
                                                <option>&#8377;10–25 Lakh</option>
                                                <option>&#8377;25–50 Lakh</option>
                                                <option>Above &#8377;50 Lakh</option>
                                            </select>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">Urgency</label>
                                            <select id="f-status" class="form-input">
                                                <option value="URGENT">&#9889; Urgent (Immediate)</option>
                                                <option value="MEDIUM">1–2 Months</option>
                                                <option value="LONG_TERM">3–12 Months</option>
                                                <option value="UNASSIGNED">Not decided yet</option>
                                            </select>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">Pincode</label>
                                            <input type="text" id="f-pin" class="form-input"
                                                placeholder="6-digit pincode" maxlength="6">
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
                                            <label class="form-label">Follow-up Date</label>
                                            <input type="date" id="f-followup" class="form-input">
                                        </div>

                                        <div class="form-row form-full">
                                            <label class="form-label req">Address</label>
                                            <textarea id="f-address" class="form-input" rows="2"
                                                placeholder="Full site address"></textarea>
                                            <div class="form-err" id="e-address"></div>
                                        </div>

                                        <div class="form-row form-full">
                                            <label class="form-label">Note</label>
                                            <textarea id="f-note" class="form-input" rows="3"
                                                placeholder="Any special instructions..."></textarea>
                                        </div>

                                    </div><!-- /form-grid -->

                                    <div class="form-actions mt-3">
                                        <a href="/admin/leads" class="btn btn-outline">Cancel</a>
                                        <button class="btn btn-primary" id="save-btn" onclick="saveLead()">
                                            Save Lead
                                        </button>
                                    </div>

                                </div><!-- /card-body -->
                            </div><!-- /card -->

                        </div>
                </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-leads-toggle').classList.add('open');
                    document.getElementById('sub-leads').classList.add('open');
                    document.getElementById('nav-leads-new').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'New Lead';

                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });
                });

                function v(id) { return (document.getElementById(id).value || '').trim(); }

                function setErr(id, msg) {
                    var e = document.getElementById('e-' + id);
                    if (e) e.textContent = msg;
                    var i = document.getElementById('f-' + id);
                    if (i) i.classList.toggle('err', !!msg);
                }

                function clearErrs() {
                    ['name', 'mobile', 'work', 'pin', 'district', 'state', 'address'].forEach(function (k) { setErr(k, ''); });
                    var b = document.getElementById('form-err');
                    b.style.display = 'none'; b.textContent = '';
                }

                function validate() {
                    var ok = true;
                    if (!v('name')) { setErr('name', 'Required'); ok = false; }
                    var mob = v('mobile');
                    if (!mob || mob.length !== 10 || !/^\d+$/.test(mob)) {
                        setErr('mobile', 'Enter valid 10-digit mobile'); ok = false;
                    }
                    if (!v('work')) { setErr('work', 'Select work type'); ok = false; }
                    var pin = v('pin');
                    if (!pin || pin.length !== 6 || !/^\d+$/.test(pin)) {
                        setErr('pin', 'Enter valid 6-digit pincode'); ok = false;
                    }
                    if (!v('district')) { setErr('district', 'Required'); ok = false; }
                    if (!v('state')) { setErr('state', 'Select state'); ok = false; }
                    if (!v('address')) { setErr('address', 'Required'); ok = false; }
                    return ok;
                }

                function saveLead() {
                    clearErrs();
                    if (!validate()) return;
                    var btn = document.getElementById('save-btn');
                    btn.disabled = true; btn.textContent = 'Saving...';

                    API.post('/api/admin/leads', {
                        customerName: v('name'),
                        mobile: v('mobile'),
                        alternativeMobile: v('altmobile'),
                        constructionWork: v('work'),
                        budget: v('budget'),
                        status: v('status'),
                        pincode: v('pin'),
                        district: v('district'),
                        state: v('state'),
                        address: v('address'),
                        followUpDate: v('followup') || null,
                        note: v('note'),
                        source: 'MANUAL'
                    }).then(function (r) {
                        Toast.ok('Lead created!');
                        setTimeout(function () { window.location.href = '/admin/leads/' + r.data.id; }, 600);
                    }).catch(function (e) {
                        btn.disabled = false; btn.textContent = 'Save Lead';
                        var b = document.getElementById('form-err');
                        b.textContent = e.message || 'Failed to save lead';
                        b.style.display = 'flex';
                        window.scrollTo(0, 0);
                    });
                }
            </script>
    </body>

    </html>