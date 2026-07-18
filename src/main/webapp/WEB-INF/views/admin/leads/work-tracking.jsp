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

                .tbl-wrap th {
                    background: var(--border-light);
                    color: var(--text-muted);
                    font-weight: 700;
                    font-size: 11.5px;
                    text-transform: uppercase;
                    letter-spacing: 0.02em;
                    padding: 6px 10px !important;
                    text-align: left;
                    position: sticky;
                    top: 0;
                    z-index: 10;
                }

                .tbl-wrap td {
                    padding: 6px 10px !important;
                    border-bottom: 1px solid var(--border-light);
                    font-size: 12.5px;
                    color: var(--text);
                    vertical-align: middle;
                }

                .tbl-wrap tr:hover td {
                    background: var(--border-light);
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
                                                    <td colspan="8" class="spin-wrap">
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

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                var now = new Date();
                var currentMonthStr = now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0');
                var S = { month: currentMonthStr, search: '', state: '', district: '' };
                var allRows = [];
                var currentUser = null;

                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-worktracking').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Work Tracking';
                    document.getElementById('tracking-month').value = currentMonthStr;

                    // Load user first to set dropdown restrictions
                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
                        currentUser = r.data;
                        document.getElementById('sb-username').textContent = currentUser.name;

                        initLocationFilters();
                        loadWorkTracking();
                    });

                    document.getElementById('tracking-month').addEventListener('change', function () {
                        S.month = this.value || 'all';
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
                });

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
                    if (S.month && S.month !== 'all') {
                        var parts = S.month.split('-');
                        displayDate = parts[1] + '/' + parts[0];
                    }

                    document.getElementById('table-title').textContent = (S.month === 'all') ? 'All Scheduled Leads' : 'Scheduled for ' + displayDate;

                    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/work-tracking').then(function (r) {
                        allRows = r.data;
                        filterTable();
                    }).catch(function () {
                        tbody.innerHTML = '<tr><td colspan="7" class="empty">Error loading data</td></tr>';
                    });
                }

                function filterTable() {
                    var tbody = document.getElementById('tracking-tbody');

                    var filterMonth = null;
                    if (S.month && S.month !== 'all') {
                        var parts = S.month.split('-'); // ["YYYY", "MM"]
                        filterMonth = { month: parseInt(parts[1], 10), year: parseInt(parts[0], 10) };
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
                        if (filterMonth) {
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
                        return '<tr class="tr-click" onclick="location.href=\'' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '\'">'
                            + '<td class="muted small">#' + l.id + '</td>'
                            + '<td><div class="fw">' + esc(l.customerName) + '</div>'
                            + '  <div class="muted small">' + maskMob(l.mobile) + '</div></td>'
                            + '<td>' + esc(l.constructionWork || '—') + '</td>'
                            + '<td>' + esc(l.district || '—') + ', ' + esc(l.state || '') + '</td>'
                            + '<td class="muted small"><div class="badge" style="background:#f1f5f9;color:#475569">' + esc(l.workDate || 'Not Set') + '</div></td>'
                            + '<td>' + badgeHtml(l.status) + '</td>'
                            + '<td onclick="event.stopPropagation()">'
                            + '  <div class="act"><a href="' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '" class="act-btn act-view">View</a></div>'
                            + '</td></tr>';
                    }).join('');
                }

                function parseWorkMonthYear(str) {
                    if (!str) return null;
                    var parts = str.split('/');
                    if (parts.length === 2) {
                        return {
                            month: parseInt(parts[0], 10),
                            year: parseInt(parts[1], 10)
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
                            return {
                                month: parseInt(partsDash[0], 10),
                                year: parseInt(partsDash[1], 10)
                            };
                        }
                    }
                    return null;
                }
            </script>
    </body>

    </html>