<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Contractor — AXO-G CRM</title>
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
                                <span id="bc-name">—</span>
                            </div>

                            <div id="loading" class="spin-wrap">
                                <div class="spin"></div>&nbsp; Loading...
                            </div>
                            <div id="content" style="display:none">

                                <div style="display:grid;grid-template-columns:1.4fr 1fr;gap:20px">

                                    <!-- LEFT: Profile + Info -->
                                    <div style="display:flex;flex-direction:column;gap:20px">

                                        <!-- Header card -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div>
                                                    <div class="card-title" id="d-name">—</div>
                                                    <div id="d-firm" class="muted small" style="margin-top:3px"></div>
                                                    <div style="display:flex;gap:6px;margin-top:8px" id="d-badges">
                                                    </div>
                                                </div>
                                                <div
                                                    style="display:flex;flex-direction:column;gap:6px;align-items:flex-end">
                                                    <div id="d-grade-stars" style="font-size:20px;letter-spacing:-2px">
                                                    </div>
                                                    <div class="muted small" id="d-grade-text"></div>
                                                    <div style="display:flex;gap:6px;margin-top:4px">
                                                        <button class="btn btn-outline btn-sm"
                                                            onclick="Modal.open('mod-grade')">
                                                            Update Grade
                                                        </button>
                                                        <button class="btn btn-sm" id="btn-block-toggle"
                                                            onclick="openBlockModal()">
                                                            Block
                                                        </button>
                                                    </div>
                                                </div>
                                            </div>
                                            <div class="card-body" style="padding-top:4px">
                                                <div class="info-list" id="info-main"></div>
                                            </div>
                                        </div>

                                        <!-- Subscription history -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Subscription History</div>
                                                <button class="btn btn-outline btn-sm" onclick="Modal.open('mod-sub')">
                                                    + New Subscription
                                                </button>
                                            </div>
                                            <div class="card-body" style="padding:0">
                                                <div id="sub-list">
                                                    <div class="spin-wrap">
                                                        <div class="spin"></div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                    </div>

                                    <!-- RIGHT: Stats + Actions -->
                                    <div style="display:flex;flex-direction:column;gap:20px">

                                        <!-- Stats -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Performance</div>
                                            </div>
                                            <div class="card-body">
                                                <div style="display:grid;grid-template-columns:1fr 1fr;gap:14px">
                                                    <div
                                                        style="text-align:center;padding:14px;background:#f8fafc;border-radius:8px">
                                                        <div style="font-size:28px;font-weight:800" id="p-leads">—</div>
                                                        <div class="muted small">Total Leads</div>
                                                    </div>
                                                    <div
                                                        style="text-align:center;padding:14px;background:#f0fdf4;border-radius:8px">
                                                        <div style="font-size:28px;font-weight:800;color:#166534"
                                                            id="p-finals">—</div>
                                                        <div class="muted small">Finals</div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Quick actions -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Quick Actions</div>
                                            </div>
                                            <div class="card-body" style="display:flex;flex-direction:column;gap:10px">
                                                <button class="btn btn-primary" onclick="Modal.open('mod-sub')"
                                                    style="width:100%">
                                                    &#128176; Activate Subscription
                                                </button>
                                                <button class="btn btn-outline" onclick="grantMembership()"
                                                    style="width:100%">
                                                    &#127942; Grant 5-Year Free Membership
                                                </button>
                                                <button class="btn btn-outline" onclick="Modal.open('mod-grade')"
                                                    style="width:100%">
                                                    &#11088; Update Grade
                                                </button>
                                            </div>
                                        </div>

                                        <!-- Location info -->
                                        <div class="card">
                                            <div class="card-head">
                                                <div class="card-title">Coverage</div>
                                            </div>
                                            <div class="card-body" style="padding-top:4px">
                                                <div class="info-list" id="info-coverage"></div>
                                            </div>
                                        </div>

                                    </div>
                                </div>
                            </div><!-- /content -->
                        </div>
                </div>
        </div>

        <!-- Grade Modal -->
        <div class="modal-bg" id="mod-grade">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">Update Grade</div>
                    <div class="modal-x" onclick="Modal.close('mod-grade')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div class="form-row mb-2">
                        <label class="form-label req">New Grade (0–5)</label>
                        <div style="display:flex;gap:10px;align-items:center">
                            <input type="range" id="grade-slider" min="0" max="5" value="0" style="flex:1"
                                oninput="updateGradeDisplay()">
                            <span id="grade-display"
                                style="font-size:20px;min-width:30px;text-align:center;font-weight:800">0</span>
                        </div>
                        <div id="grade-stars-preview" style="font-size:22px;letter-spacing:-2px;margin-top:6px">
                            &#9734;&#9734;&#9734;&#9734;&#9734;
                        </div>
                    </div>
                    <div class="form-row">
                        <label class="form-label req">Reason</label>
                        <textarea id="grade-reason" class="form-input" rows="2"
                            placeholder="Why is this grade being updated?"></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-grade')">Cancel</button>
                    <button class="btn btn-primary" onclick="submitGrade()">Update Grade</button>
                </div>
            </div>
        </div>

        <!-- Block/Unblock Modal -->
        <div class="modal-bg" id="mod-block">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title" id="block-title">Block Contractor</div>
                    <div class="modal-x" onclick="Modal.close('mod-block')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div class="form-row">
                        <label class="form-label req" id="block-label">Reason for blocking</label>
                        <textarea id="block-reason" class="form-input" rows="3"
                            placeholder="Enter reason..."></textarea>
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-block')">Cancel</button>
                    <button class="btn btn-danger" id="block-confirm-btn" onclick="submitBlock()">
                        Block
                    </button>
                </div>
            </div>
        </div>

        <!-- Subscription Modal -->
        <div class="modal-bg" id="mod-sub">
            <div class="modal">
                <div class="modal-hd">
                    <div class="modal-title">Activate Subscription</div>
                    <div class="modal-x" onclick="Modal.close('mod-sub')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div class="form-row mb-2">
                        <label class="form-label req">Plan</label>
                        <select id="sub-plan" class="form-input" onchange="onSubPlanChange()">
                            <option value="BASIC">Basic (Free)</option>
                            <option value="STANDARD">Standard (&#8377;2,000)</option>
                            <option value="PREMIUM">Premium (&#8377;5,000)</option>
                            <option value="CUSTOM">Custom</option>
                        </select>
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label req">Amount (&#8377;)</label>
                        <input type="number" id="sub-amount" class="form-input" value="0">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label req">Start Date</label>
                        <input type="date" id="sub-start" class="form-input">
                    </div>
                    <div class="form-row mb-2">
                        <label class="form-label req">Expiry Date</label>
                        <input type="date" id="sub-expiry" class="form-input">
                    </div>
                    <div class="form-row">
                        <label class="form-label">Payment Reference</label>
                        <input type="text" id="sub-ref" class="form-input"
                            placeholder="Razorpay order ID or manual ref">
                    </div>
                </div>
                <div class="modal-ft">
                    <button class="btn btn-outline" onclick="Modal.close('mod-sub')">Cancel</button>
                    <button class="btn btn-primary" onclick="submitSub()">Activate</button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var C_ID = (function () { var p = window.location.pathname.split('/'); return parseInt(p[p.length - 1]); })();
                var currentContractor = null;

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-contractors').classList.add('active');
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    });
                    // Set defaults for sub modal
                    document.getElementById('sub-start').value = new Date().toISOString().split('T')[0];
                    onSubPlanChange();
                    loadContractor();
                });

                function loadContractor() {
                    API.get('/api/admin/contractors/' + C_ID).then(function (r) {
                        currentContractor = r.data;
                        render(r.data);
                        loadSubHistory();
                        document.getElementById('loading').style.display = 'none';
                        document.getElementById('content').style.display = 'block';
                        document.getElementById('topbar-title').textContent = r.data.contractorName;
                    }).catch(function (e) {
                        document.getElementById('loading').innerHTML = '<div class="muted">' + esc(e.message) + '</div>';
                    });
                }

                function render(c) {
                    document.getElementById('bc-name').textContent = c.contractorName;
                    document.getElementById('d-name').textContent = c.contractorName;
                    document.getElementById('d-firm').textContent = c.firmName || '';

                    // Grade stars
                    var stars = '';
                    for (var i = 1; i <= 5; i++) stars += '<span style="color:' + (i <= c.grade ? '#f59e0b' : '#d1d5db') + '">&#9733;</span>';
                    document.getElementById('d-grade-stars').innerHTML = stars;
                    document.getElementById('d-grade-text').textContent = 'Grade ' + c.grade + ' / 5';
                    document.getElementById('grade-slider').value = c.grade;
                    updateGradeDisplay();

                    // Badges
                    var stColor = c.status === 'ACTIVE' ? 'background:#dcfce7;color:#166534'
                        : c.status === 'BLOCKED' ? 'background:#fee2e2;color:#991b1b'
                            : 'background:#f1f5f9;color:#475569';
                    var pkgLabel = { BASIC: 'Basic', STANDARD: 'Standard', PREMIUM: 'Premium', FREE_5YEAR: 'Free 5yr', CUSTOM: 'Custom' }[c.packagePlan] || c.packagePlan;
                    var pkgColor = c.packagePlan === 'PREMIUM' || c.packagePlan === 'FREE_5YEAR' ? 'background:#fef3c7;color:#92400e'
                        : c.packagePlan === 'STANDARD' ? 'background:#dbeafe;color:#1e40af'
                            : 'background:#f1f5f9;color:#475569';
                    var subBadge = c.subscriptionActive
                        ? '<span class="badge" style="background:#dcfce7;color:#166534">Sub Active</span>'
                        : '<span class="badge" style="background:#fee2e2;color:#991b1b">Sub Expired</span>';
                    document.getElementById('d-badges').innerHTML =
                        '<span class="badge" style="' + stColor + '">' + c.status + '</span>'
                        + '<span class="badge" style="' + pkgColor + '">' + pkgLabel + '</span>'
                        + subBadge;

                    // Block button
                    var bb = document.getElementById('btn-block-toggle');
                    if (c.status === 'BLOCKED') {
                        bb.textContent = 'Unblock'; bb.className = 'btn btn-success btn-sm';
                    } else {
                        bb.textContent = 'Block'; bb.className = 'btn btn-danger btn-sm';
                    }

                    // Performance
                    document.getElementById('p-leads').textContent = c.totalLeadsSent;
                    document.getElementById('p-finals').textContent = c.totalFinals;

                    // Main info rows
                    document.getElementById('info-main').innerHTML = [
                        ['Mobile', c.mobile || '—'],
                        ['Alt Mobile', c.altMobile || '—'],
                        ['Email', c.email || '—'],
                        ['GST', c.gstNumber || '—'],
                        ['Experience', c.experienceYears ? c.experienceYears + ' years' : '—'],
                        ['Work Types', c.workCategories || '—'],
                        ['Home Address', c.homeAddress || '—'],
                        ['Office', c.officeAddress || '—'],
                        ['Registered By', c.registeredBy || '—'],
                        ['Registered On', fmtDate(c.createdAt)]
                    ].map(rowHtml).join('');

                    // Coverage info
                    document.getElementById('info-coverage').innerHTML = [
                        ['Pincode', c.pincode || '—'],
                        ['District', c.district || '—'],
                        ['State', c.state || '—'],
                        ['Service Pincodes', c.servicePincodes || '—'],
                        ['Sub Start', c.subscriptionStart || '—'],
                        ['Sub Expiry', c.subscriptionExpiry || '—'],
                        ['Block Reason', c.blockReason || '—']
                    ].map(rowHtml).join('');
                }

                function rowHtml(r) {
                    return '<div class="info-item"><div class="info-key">' + esc(r[0]) + '</div><div class="info-val">' + esc(String(r[1])) + '</div></div>';
                }

                /* Subscription History */
                function loadSubHistory() {
                    API.get('/api/admin/contractors/' + C_ID + '/subscriptions').then(function (r) {
                        var list = r.data;
                        var el = document.getElementById('sub-list');
                        if (!list || list.length === 0) {
                            el.innerHTML = '<div class="empty"><div class="empty-icon">&#128176;</div>No subscription records</div>';
                            return;
                        }
                        el.innerHTML = '<table><thead><tr><th>Plan</th><th>Amount</th><th>Start</th><th>Expiry</th><th>Ref</th><th>By</th></tr></thead><tbody>'
                            + list.map(function (s) {
                                return '<tr>'
                                    + '<td><span class="badge b-ASSIGNED">' + s.plan + '</span></td>'
                                    + '<td>&#8377;' + s.amount + '</td>'
                                    + '<td class="muted small">' + s.startDate + '</td>'
                                    + '<td class="muted small">' + s.expiry + '</td>'
                                    + '<td class="muted small">' + esc(s.ref || '—') + '</td>'
                                    + '<td class="muted small">' + esc(s.createdBy || '—') + '</td>'
                                    + '</tr>';
                            }).join('')
                            + '</tbody></table>';
                    });
                }

                /* Grade */
                function updateGradeDisplay() {
                    var v = document.getElementById('grade-slider').value;
                    document.getElementById('grade-display').textContent = v;
                    var stars = '';
                    for (var i = 1; i <= 5; i++) stars += '<span style="color:' + (i <= parseInt(v) ? '#f59e0b' : '#d1d5db') + '">&#9733;</span>';
                    document.getElementById('grade-stars-preview').innerHTML = stars;
                }
                function submitGrade() {
                    var grade = parseInt(document.getElementById('grade-slider').value);
                    var reason = document.getElementById('grade-reason').value.trim();
                    if (!reason) { Toast.warn('Reason is required for audit log'); return; }
                    API.put('/api/admin/contractors/' + C_ID + '/grade', { grade: grade, reason: reason })
                        .then(function () { Toast.ok('Grade updated!'); Modal.close('mod-grade'); loadContractor(); })
                        .catch(function (e) { Toast.err(e.message); });
                }

                /* Block / Unblock */
                function openBlockModal() {
                    var isBlocked = currentContractor && currentContractor.status === 'BLOCKED';
                    if (isBlocked) {
                        // Unblock directly
                        API.put('/api/admin/contractors/' + C_ID + '/unblock', {})
                            .then(function () { Toast.ok('Contractor unblocked'); loadContractor(); })
                            .catch(function (e) { Toast.err(e.message); });
                        return;
                    }
                    document.getElementById('block-reason').value = '';
                    Modal.open('mod-block');
                }
                function submitBlock() {
                    var reason = document.getElementById('block-reason').value.trim();
                    if (!reason) { Toast.warn('Reason is required'); return; }
                    API.put('/api/admin/contractors/' + C_ID + '/block', { reason: reason })
                        .then(function () { Toast.ok('Contractor blocked'); Modal.close('mod-block'); loadContractor(); })
                        .catch(function (e) { Toast.err(e.message); });
                }

                /* Subscription */
                function onSubPlanChange() {
                    var plan = document.getElementById('sub-plan').value;
                    var expiry = document.getElementById('sub-expiry');
                    var d = new Date(); d.setFullYear(d.getFullYear() + 1);
                    expiry.value = d.toISOString().split('T')[0];
                    if (plan === 'STANDARD') document.getElementById('sub-amount').value = 2000;
                    else if (plan === 'PREMIUM') document.getElementById('sub-amount').value = 5000;
                    else if (plan === 'BASIC') document.getElementById('sub-amount').value = 0;
                }
                function submitSub() {
                    var start = document.getElementById('sub-start').value;
                    var expiry = document.getElementById('sub-expiry').value;
                    if (!start || !expiry) { Toast.warn('Start and expiry dates are required'); return; }
                    API.put('/api/admin/contractors/' + C_ID + '/subscription', {
                        plan: document.getElementById('sub-plan').value,
                        amount: parseInt(document.getElementById('sub-amount').value) || 0,
                        startDate: start,
                        expiryDate: expiry,
                        paymentReference: document.getElementById('sub-ref').value.trim() || null
                    }).then(function () {
                        Toast.ok('Subscription activated!');
                        Modal.close('mod-sub');
                        loadContractor();
                        loadSubHistory();
                    }).catch(function (e) { Toast.err(e.message); });
                }

                /* 5-Year Membership */
                function grantMembership() {
                    if (!confirm('Grant 5-year free membership to this contractor?')) return;
                    API.put('/api/admin/contractors/' + C_ID + '/membership', {})
                        .then(function () { Toast.ok('5-year membership granted!'); loadContractor(); })
                        .catch(function (e) { Toast.err(e.message); });
                }
            </script>
    </body>

    </html>