<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Work Tracking — AXO-G CRM</title>
            <style>
                .page-body {
                    padding: 12px 24px !important;
                }

                .filter-bar {
                    display: flex;
                    gap: 12px;
                    align-items: flex-end;
                    flex-wrap: wrap;
                    background: white;
                    padding: 16px;
                    border-radius: var(--radius-sm);
                    border: 1px solid var(--border);
                    margin-bottom: 20px;
                }

                .filter-item {
                    display: flex;
                    flex-direction: column;
                    gap: 6px;
                }

                .filter-item label {
                    font-size: 12px;
                    font-weight: 600;
                    color: var(--text-2);
                }

                .filter-item .form-input {
                    height: 38px;
                    min-width: 160px;
                }

                .tbl-wrap table {
                    width: 100%;
                }

                .tbl-wrap th {
                    background: var(--border-light);
                    color: var(--text-muted);
                    font-weight: 700;
                    font-size: 11.5px;
                    text-transform: uppercase;
                    letter-spacing: 0.02em;
                    padding: 8px 10px !important;
                    text-align: left;
                    position: sticky;
                    top: 0;
                    z-index: 10;
                    white-space: nowrap;
                }

                .tbl-wrap td {
                    padding: 8px 10px !important;
                    border-bottom: 1px solid var(--border-light);
                    font-size: 12.5px;
                    color: var(--text);
                    vertical-align: top;
                    white-space: normal;
                    word-break: break-word;
                }

                .tbl-wrap tr:hover td {
                    background: var(--bg-hover, #f8fafc);
                }
            </style>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <div class="flex-between mb-4">
                                <div>
                                    <h1 class="h2">Work Tracking</h1>
                                    <p class="muted">Monitor every lead's work start date and construction progress.</p>
                                </div>
                            </div>

                            <div class="filter-bar">
                                <div class="filter-item" style="flex: 1; min-width: 200px;">
                                    <label>Search Customer</label>
                                    <div class="search-wrap" style="margin-bottom:0">
                                        <span class="icon">&#128269;</span>
                                        <input type="text" id="tracking-search" placeholder="Name or Mobile...">
                                    </div>
                                </div>
                                <div class="filter-item">
                                    <label>Month</label>
                                    <input type="month" id="tracking-month" class="form-input">
                                </div>
                                <div class="filter-item">
                                    <label>&nbsp;</label>
                                    <button class="btn btn-outline" id="btn-old-inquiries" onclick="loadOldInquiries()" style="height:38px; color: var(--danger); border-color: var(--danger);">
                                        &#9888; Old Customer Inquiry
                                    </button>
                                </div>
                                <div class="filter-item">
                                    <label>State</label>
                                    <select id="f-state" class="form-input" onchange="onStateChange()">
                                        <option value="">All States</option>
                                    </select>
                                </div>
                                <div class="filter-item">
                                    <label>District</label>
                                    <select id="f-district" class="form-input">
                                        <option value="">All Districts</option>
                                    </select>
                                </div>
                                <div class="filter-item">
                                    <button class="btn btn-outline" style="height:38px"
                                        onclick="resetFilter()">Reset</button>
                                </div>
                            </div>

                            <!-- Tracking table -->
                            <div class="card">
                                <div class="card-head">
                                    <div class="card-title" id="table-title">All Scheduled Leads</div>
                                    <div class="badge badge-primary" id="count-badge">0</div>
                                </div>
                                <div class="card-body" style="padding:0">
                                    <div class="tbl-wrap">
                                        <table>
                                            <thead>
                                                <tr>
                                                    <th>Sr. No.</th>
                                                    <th>Customer</th>
                                                    <th>Work Type</th>
                                                    <th>Location</th>
                                                    <th>Work Month</th>
                                                    <th>Status</th>
                                                    <th>Action</th>
                                                </tr>
                                            </thead>
                                            <tbody id="tracking-tbody">
                                                <tr>
                                                    <td colspan="7" class="spin-wrap">
                                                        <div class="spin"></div>&nbsp; Loading leads...
                                                    </td>
                                                </tr>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </div>

                        </div><!-- /page-body -->
                </div><!-- /shell-main -->
        </div><!-- /shell -->

        <!-- Update Status & Month Modal -->
        <div class="modal-bg" id="mod-work-edit" data-static-backdrop="true">
            <div class="modal" style="max-width: 440px;">
                <div class="modal-hd">
                    <div class="modal-title">Change Status &amp; Work Month</div>
                    <div class="modal-x" onclick="Modal.close('mod-work-edit')">&#10005;</div>
                </div>
                <div class="modal-bd">
                    <div class="muted small mb-2" id="wt-edit-customer" style="font-weight: 600;">—</div>
                    <div class="form-row mb-2">
                        <label class="form-label req">Change Status</label>
                        <select id="wt-edit-status" class="form-input">
                            <option value="HOT">&#128293; Hot</option>
                            <option value="WARM">&#127777; Warm</option>
                            <option value="INTERESTED">&#128077; Interested</option>
                            <option value="COLD">&#10052; Cold</option>
                            <option value="PENDING">&#9203; Pending</option>
                            <option value="POSTPONED">&#9208; Postponed</option>
                            <option value="NOT_INTERESTED">&#128683; Not Interested</option>
                            <option value="CANCELLED">&#128683; Cancelled</option>
                            <option value="WORK_STARTED">&#128119; Work Started</option>
                            <option value="SITE_FINAL">&#127959; Site Final</option>
                        </select>
                    </div>
                    <div class="form-row">
                        <label class="form-label req">Work Month / Year</label>
                        <input type="text" id="wt-edit-month" class="form-input" placeholder="MM/YYYY">
                    </div>
                </div>
                <div class="modal-ft">
                    <button type="button" class="btn btn-outline" onclick="Modal.close('mod-work-edit')">Cancel</button>
                    <button type="button" class="btn btn-primary" id="wt-edit-save-btn" onclick="saveWorkAndMonth()">Update Status &amp; Month</button>
                </div>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var now = new Date();
                var currentMonthStr = now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0');
                var S = { month: currentMonthStr, search: '', state: '', district: '' };
                var allRows = [];
                var currentUser = null;
                var DISMISSIBLE_WORK_STATUSES = {
                    CANCELLED: true,
                    NOT_INTERESTED: true,
                    WORK_STARTED: true
                };

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-worktracking').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Work Tracking';
                    document.getElementById('tracking-month').value = currentMonthStr;

                    // Load user first to set dropdown restrictions
                    var urlParams = new URLSearchParams(window.location.search);
                    if (urlParams.get('month')) {
                        var rawParamMonth = urlParams.get('month').trim();
                        if (rawParamMonth === 'all' || rawParamMonth === 'old') {
                            S.month = rawParamMonth;
                            document.getElementById('tracking-month').value = '';
                        } else {
                            var parsedParam = parseWorkMonthYear(rawParamMonth);
                            if (parsedParam) {
                                var isoMonth = parsedParam.year + '-' + String(parsedParam.month).padStart(2, '0');
                                S.month = isoMonth;
                                document.getElementById('tracking-month').value = isoMonth;
                            } else {
                                S.month = rawParamMonth;
                                document.getElementById('tracking-month').value = rawParamMonth;
                            }
                        }
                    }
                    // Start loading work tracking data immediately in parallel with /api/auth/me
                    loadWorkTracking();

                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
                        currentUser = r.data;
                        document.getElementById('sb-username').textContent = currentUser.name;

                        initLocationFilters();
                        if (allRows.length > 0 && (S.state || S.district)) {
                            filterTable();
                        }
                    });

                    var trackingMonthInput = document.getElementById('tracking-month');
                    trackingMonthInput.addEventListener('change', function () {
                        var rawVal = (this.value || '').trim();
                        if (!rawVal) {
                            S.month = 'all';
                        } else {
                            var parsedInput = parseWorkMonthYear(rawVal);
                            if (parsedInput) {
                                var isoVal = parsedInput.year + '-' + String(parsedInput.month).padStart(2, '0');
                                S.month = isoVal;
                                this.value = isoVal;
                            } else {
                                Toast.warn('Please select a valid month (MM/YYYY)');
                                this.value = '';
                                return;
                            }
                        }
                        document.getElementById('btn-old-inquiries').style.background = '';
                        document.getElementById('btn-old-inquiries').style.color = 'var(--danger)';
                        try {
                            var u = new URLSearchParams(window.location.search);
                            u.set('month', S.month);
                            window.history.replaceState(null, '', window.location.pathname + '?' + u.toString());
                        } catch (e) {}
                        loadWorkTracking();
                    });

                    document.getElementById('tracking-search').addEventListener('input', debounce(function (e) {
                        S.search = e.target.value.toLowerCase();
                        filterTable();
                    }, 300));

                    document.getElementById('f-state').addEventListener('change', function () {
                        S.state = this.value;
                        filterTable();
                    });

                    document.getElementById('f-district').addEventListener('change', function () {
                        S.district = this.value;
                        filterTable();
                    });

                    if (typeof initWorkMonthPicker === 'function') {
                        initWorkMonthPicker('wt-edit-month');
                    }
                });

                function loadOldInquiries() {
                    S.month = 'old';
                    document.getElementById('tracking-month').value = '';
                    var btn = document.getElementById('btn-old-inquiries');
                    btn.style.background = 'var(--danger-light)';
                    btn.style.color = 'var(--danger-dark)';
                    loadWorkTracking();
                }

                function initLocationFilters() {
                    var sel = document.getElementById('f-state');
                    if (currentUser.role === 'SUPER_ADMIN') {
                        API.get((window.CONTEXT_PATH || '') + '/api/location/states').then(function (r) {
                            r.data.forEach(function (s) {
                                var opt = document.createElement('option');
                                opt.value = s.stateName;
                                opt.textContent = s.stateName;
                                opt.setAttribute('data-id', s.stateId);
                                sel.appendChild(opt);
                            });
                        });
                    } else {
                        var states = currentUser.stateList || [];
                        states.forEach(function (s) {
                            var opt = document.createElement('option');
                            opt.value = s;
                            opt.textContent = s;
                            sel.appendChild(opt);
                        });
                        if (states.length === 1) {
                            sel.value = states[0]; S.state = states[0];
                            sel.disabled = true; sel.style.background = '#f1f5f9';
                            onStateChange();
                        }
                    }
                }

                function onStateChange() {
                    var sel = document.getElementById('f-state');
                    var dSel = document.getElementById('f-district');
                    dSel.innerHTML = '<option value="">All Districts</option>';

                    if (currentUser.role === 'SUPER_ADMIN') {
                        var opt = sel.options[sel.selectedIndex];
                        var stateId = opt ? opt.getAttribute('data-id') : null;
                        if (stateId) {
                            API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(function (r) {
                                r.data.forEach(function (d) {
                                    var opt = document.createElement('option');
                                    opt.value = d.districtName;
                                    opt.textContent = d.districtName;
                                    dSel.appendChild(opt);
                                });
                            });
                        }
                    } else {
                        var districts = currentUser.districtList || [];
                        districts.forEach(function (d) {
                            var opt = document.createElement('option');
                            opt.value = d;
                            opt.textContent = d;
                            dSel.appendChild(opt);
                        });
                        if (districts.length === 1) {
                            dSel.value = districts[0]; S.district = districts[0];
                            dSel.disabled = true; dSel.style.background = '#f1f5f9';
                        }
                    }
                }

                function resetFilter() {
                    document.getElementById('tracking-month').value = '';
                    document.getElementById('tracking-search').value = '';

                    if (currentUser.role === 'SUPER_ADMIN') {
                        document.getElementById('f-state').value = '';
                        document.getElementById('f-district').innerHTML = '<option value="">All Districts</option>';
                    } else {
                        // Keep restricted values
                    }

                    S = {
                        month: 'all',
                        search: '',
                        state: document.getElementById('f-state').value,
                        district: document.getElementById('f-district').value
                    };
                    loadWorkTracking();
                }

                function loadWorkTracking() {
                    var tbody = document.getElementById('tracking-tbody');
                    tbody.innerHTML = '<tr><td colspan="7" class="spin-wrap"><div class="spin"></div>&nbsp; Loading leads...</td></tr>';

                    var displayDate = S.month;
                    if (S.month === 'old') {
                        displayDate = 'Old Inquiries';
                        document.getElementById('table-title').textContent = 'Old Customer Inquiries';
                    } else if (S.month && S.month !== 'all') {
                        var parsedTitleMonth = parseWorkMonthYear(S.month);
                        displayDate = parsedTitleMonth
                            ? (String(parsedTitleMonth.month).padStart(2, '0') + '/' + parsedTitleMonth.year)
                            : S.month;
                        document.getElementById('table-title').textContent = 'Scheduled for ' + displayDate;
                    } else {
                        document.getElementById('table-title').textContent = 'All Scheduled Leads';
                    }

                    var url = (window.CONTEXT_PATH || '') + '/api/admin/leads/work-tracking';
                    if (S.month) {
                        url += '?date=' + encodeURIComponent(S.month);
                    }

                    API.get(url).then(function (r) {
                        allRows = r.data;
                        filterTable();
                    }).catch(function () {
                        tbody.innerHTML = '<tr><td colspan="7" class="empty">Error loading data</td></tr>';
                    });
                }

                function filterTable() {
                    var tbody = document.getElementById('tracking-tbody');

                    var filterMonth = null;
                    var isOldInquiry = false;
                    if (S.month === 'old') {
                        isOldInquiry = true;
                    } else if (S.month && S.month !== 'all') {
                        filterMonth = parseWorkMonthYear(S.month);
                    }

                    var filtered = allRows.filter(function (l) {
                        // 1. Search Filter with null-safety
                        var customerNameLower = (l.customerName || '').toLowerCase();
                        var mobileStr = l.mobile || '';
                        var matchSearch = !S.search ||
                            customerNameLower.indexOf(S.search) > -1 ||
                            mobileStr.indexOf(S.search) > -1;

                        // 2. Month Filter matching June 2026, 06/2026, etc. via parseWorkMonthYear
                        var matchMonth = true;
                        if (isOldInquiry) {
                            matchMonth = true; // Backend already filters old inquiries
                        } else if (filterMonth) {
                            var parsed = parseWorkMonthYear(l.workDate);
                            matchMonth = parsed && parsed.month === filterMonth.month && parsed.year === filterMonth.year;
                        }

                        // 3. Location Filters
                        var matchState = !S.state || (l.state && l.state === S.state);
                        var matchDist = !S.district || (l.district && l.district === S.district);

                        return matchSearch && matchMonth && matchState && matchDist;
                    });

                    document.getElementById('count-badge').textContent = filtered.length;

                    if (filtered.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="7" class="empty"><div class="empty-icon">&#128679;</div>No leads match your filters</td></tr>';
                        return;
                    }

                    tbody.innerHTML = filtered.map(function (l) {
                        var canDismiss = !!DISMISSIBLE_WORK_STATUSES[l.status];
                        var dismissBtnHtml = canDismiss
                            ? '    <button type="button" onclick="dismissWorkTracking(' + l.id + ', \'' + esc(l.status) + '\')" style="background:none;border:none;cursor:pointer;color:#dc2626;display:inline-flex;align-items:center;" title="Remove from Work Tracking"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6"/><path d="m9 9 6 6"/></svg></button>'
                            : '';

                        return '<tr class="tr-click" onclick="location.href=\'' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '\'">'
                            + '<td class="muted small">#' + l.id + '</td>'
                            + '<td><div class="fw">' + esc(l.customerName) + '</div>'
                            + '  <div class="muted small">' + maskMob(l.mobile) + '</div></td>'
                            + '<td>' + esc(l.constructionWork || '—') + '</td>'
                            + '<td>' + esc(l.district || '—') + ', ' + esc(l.state || '') + '</td>'
                            + '<td class="muted small"><div class="badge" style="background:#f1f5f9;color:#475569">' + esc((typeof normalizeWorkDateStr === 'function' ? normalizeWorkDateStr(l.workDate) : l.workDate) || 'Not Set') + '</div></td>'
                            + '<td>' + badgeHtml(l.status) + '</td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act" style="display:flex;align-items:center;gap:6px;flex-wrap:nowrap;">'
                            + '    <a href="' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '" class="act-btn act-view">View</a>'
                            + '    <button type="button" class="act-btn" onclick="openWorkEditModal(' + l.id + ')" title="Change Status &amp; Month" style="background:#eef2ff;color:#4338ca;border:1px solid #c7d2fe;">Edit</button>'
                            + dismissBtnHtml
                            + '  </div>'
                            + '</td></tr>';
                    }).join('');
                }

                function parseWorkMonthYear(str) {
                    if (typeof parseWorkMonthYearStr === 'function') {
                        return parseWorkMonthYearStr(str);
                    }
                    if (!str) return null;
                    var parts = str.split('/');
                    if (parts.length === 2) {
                        var yr = parseInt(parts[1], 10);
                        if (String(parts[1]).trim().length === 2) yr = yr >= 80 ? (1900 + yr) : (2000 + yr);
                        return {
                            month: parseInt(parts[0], 10),
                            year: yr
                        };
                    }
                    var partsDash = str.split('-');
                    if (partsDash.length === 2) {
                        if (partsDash[0].length === 4) {
                            return {
                                month: parseInt(partsDash[1], 10),
                                year: parseInt(partsDash[0], 10)
                            };
                        } else {
                            var yrD = parseInt(partsDash[1], 10);
                            if (String(partsDash[1]).trim().length === 2) yrD = yrD >= 80 ? (1900 + yrD) : (2000 + yrD);
                            return {
                                month: parseInt(partsDash[0], 10),
                                year: yrD
                            };
                        }
                    }
                    return null;
                }

                var editingWorkLeadId = null;
                var workEditInFlight = false;

                function openWorkEditModal(leadId) {
                    var lead = allRows.find(function (r) { return r.id === leadId; });
                    if (!lead) return;
                    editingWorkLeadId = leadId;
                    var custEl = document.getElementById('wt-edit-customer');
                    if (custEl) custEl.textContent = '#' + lead.id + ' — ' + (lead.customerName || '');
                    setSelectOptionSafe(document.getElementById('wt-edit-status'), lead.status);
                    if (typeof setWorkMonthPickerValue === 'function') {
                        setWorkMonthPickerValue('wt-edit-month', lead.workDate || '');
                    } else {
                        document.getElementById('wt-edit-month').value = lead.workDate || '';
                    }
                    Modal.open('mod-work-edit');
                }

                function saveWorkAndMonth() {
                    if (!editingWorkLeadId || workEditInFlight) return;
                    var statusVal = document.getElementById('wt-edit-status').value;
                    if (!statusVal) {
                        Toast.err('Please select Status');
                        return;
                    }
                    if (typeof isWorkMonthPickerHalfSelected === 'function' && isWorkMonthPickerHalfSelected('wt-edit-month')) {
                        Toast.warn('Please select both Work Month and Work Year');
                        return;
                    }
                    var rawMonthVal = (document.getElementById('wt-edit-month').value || '').trim();
                    var monthVal = (typeof normalizeWorkDateStr === 'function' ? normalizeWorkDateStr(rawMonthVal) : rawMonthVal);
                    if (!monthVal) {
                        Toast.err('Please select Work Month and Year');
                        return;
                    }

                    workEditInFlight = true;
                    var saveBtn = document.getElementById('wt-edit-save-btn');
                    if (saveBtn) {
                        saveBtn.disabled = true;
                        saveBtn.textContent = 'Updating...';
                    }

                    API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + editingWorkLeadId + '/status', {
                        status: statusVal,
                        workDate: monthVal
                    }).then(function (r) {
                        var savedDate = (r && r.data && r.data.workDate) ? r.data.workDate : monthVal;
                        Toast.ok('Status & Month updated (' + savedDate + ')');
                        Modal.close('mod-work-edit');
                        loadWorkTracking();
                    }).catch(function (err) {
                        Toast.err('Failed to update status & month: ' + err.message);
                    }).finally(function () {
                        workEditInFlight = false;
                        if (saveBtn) {
                            saveBtn.disabled = false;
                            saveBtn.textContent = 'Update Status & Month';
                        }
                    });
                }

                function dismissWorkTracking(leadId, status) {
                    if (!DISMISSIBLE_WORK_STATUSES[status]) {
                        Toast.warn('Close (X) is only allowed for Cancel, Not Interested, or Work Start leads.');
                        return;
                    }
                    if (!confirm('Are you sure you want to remove this lead from Work Tracking?')) return;
                    
                    API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/status', {
                        status: status,
                        clearWorkDate: true
                    }).then(function() {
                        Toast.ok('Lead removed from Work Tracking');
                        loadWorkTracking();
                    }).catch(function(err) {
                        Toast.err('Failed to remove from Work Tracking: ' + err.message);
                    });
                }
            </script>
    </body>

    </html>