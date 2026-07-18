<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Dashboard — AXO-G CRM</title>
    </head>

    <body>
        <div class="shell">

            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>

                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <!-- Modern Hero Stats -->
                            <div class="stats-row" style="margin-bottom: 32px; display: grid; gap: 24px;">
                                    <div class="stat-card clickable" onclick="location.href='${pageContext.request.contextPath}/admin/leads'">
                                        <div style="display:flex; justify-content:space-between; align-items: center;">
                                            <div class="stat-icon ic-yellow">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/></svg>
                                            </div>
                                            <div class="card-opt">&#8942;</div>
                                        </div>
                                        <div style="margin-top: 16px;">
                                            <div class="stat-lbl">Hot Leads</div>
                                            <div class="stat-val" id="s-urgent">—</div>
                                        </div>
                                        <canvas id="spark-hot" height="30"></canvas>
                                    </div>
                                    <div class="stat-card clickable" onclick="location.href='${pageContext.request.contextPath}/admin/leads'">
                                        <div style="display:flex; justify-content:space-between; align-items: center;">
                                            <div class="stat-icon ic-red">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="6"/><circle cx="12" cy="12" r="2"/></svg>
                                            </div>
                                            <div class="card-opt">&#8942;</div>
                                        </div>
                                        <div style="margin-top: 16px;">
                                            <div class="stat-lbl">Unassigned</div>
                                            <div class="stat-val" id="s-unassigned">—</div>
                                        </div>
                                        <canvas id="spark-unassigned" height="30"></canvas>
                                    </div>
                                    <div class="stat-card clickable" onclick="location.href='${pageContext.request.contextPath}/admin/leads/follow-ups'">
                                        <div style="display:flex; justify-content:space-between; align-items: center;">
                                            <div class="stat-icon ic-blue">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                                            </div>
                                            <div class="card-opt">&#8942;</div>
                                        </div>
                                        <div style="margin-top: 16px;">
                                            <div class="stat-lbl">Reminder</div>
                                            <div class="stat-val" id="s-reminders">—</div>
                                        </div>
                                        <canvas id="spark-reminders" height="30"></canvas>
                                    </div>
                                    <div class="stat-card clickable" onclick="location.href='${pageContext.request.contextPath}/admin/contractors'">
                                        <div style="display:flex; justify-content:space-between; align-items: center;">
                                            <div class="stat-icon ic-green">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/></svg>
                                            </div>
                                            <div class="card-opt">&#8942;</div>
                                        </div>
                                        <div style="margin-top: 16px;">
                                            <div class="stat-lbl">Active Contractor</div>
                                            <div class="stat-val" id="s-contractors">—</div>
                                        </div>
                                        <canvas id="spark-pros" height="30"></canvas>
                                    </div>
                                    <div class="stat-card clickable" onclick="location.href='${pageContext.request.contextPath}/admin/employees'">
                                        <div style="display:flex; justify-content:space-between; align-items: center;">
                                            <div class="stat-icon ic-blue">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
                                            </div>
                                            <div class="card-opt">&#8942;</div>
                                        </div>
                                        <div style="margin-top: 16px;">
                                            <div class="stat-lbl">Employees</div>
                                            <div class="stat-val" id="s-employees">—</div>
                                        </div>
                                        <canvas id="spark-employees" height="30"></canvas>
                                    </div>
                            </div>

                            <!-- Operational Regions (Moved above leads) -->
                            <div id="coverage-section" style="display:none; margin-bottom: 32px;">
                                <div style="background: white; padding: 20px 24px; border-radius: 16px; border: 1px solid var(--border); box-shadow: 0 4px 15px rgba(0,0,0,0.02);">
                                    <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 16px;">
                                        <div style="width: 32px; height: 32px; background: #eff6ff; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #3b82f6;">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
                                        </div>
                                        <div style="font-size: 16px; font-weight: 700; color: var(--text-1);">Operational Regions</div>
                                    </div>
                                    <div id="coverage-pills" style="display: flex; flex-direction: column; gap: 12px;"></div>
                                </div>
                            </div>

                            <div class="detail-grid">

                                <!-- LEFT: Recent leads table -->
                                <div style="flex: 1">
                                    <div class="tbl-wrap">
                                        <div class="tbl-head">
                                            <div class="tbl-head-title">Recent Lead Activity</div>
                                            <a href="${pageContext.request.contextPath}/admin/leads" class="btn btn-outline btn-sm">View All</a>
                                        </div>
                                        <table>
                                            <thead>
                                                <tr>
                                                    <th>Customer</th>
                                                    <th>District</th>
                                                    <th>Status</th>
                                                    <th>Created</th>
                                                    <th style="text-align: right">Action</th>
                                                </tr>
                                            </thead>
                                            <tbody id="recent-tbody">
                                                <tr>
                                                    <td colspan="5" class="spin-wrap">
                                                        <div class="spin"></div>&nbsp; Loading...
                                                    </td>
                                                </tr>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>


                            </div>

                        </div>
                </div><!-- /shell-main -->
        </div><!-- /shell -->

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                document.addEventListener('DOMContentLoaded', function () {
                    // Mark sidebar active
                    document.getElementById('nav-dashboard').classList.add('active');
                    if(document.getElementById('topbar-title')) document.getElementById('topbar-title').textContent = 'Dashboard';

                    // Init Sparklines
                    function initSpark(id, color, data) {
                        new Chart(document.getElementById(id).getContext('2d'), {
                            type: 'line',
                            data: {
                                labels: [1,2,3,4,5,6],
                                datasets: [{ data: data, borderColor: color, borderWidth: 2, fill: false, tension: 0.4 }]
                            },
                            options: {
                                plugins: { legend: { display: false } },
                                scales: { x: { display: false }, y: { display: false } },
                                elements: { point: { radius: 0 } }
                            }
                        });
                    }
                    initSpark('spark-hot', '#f59e0b', [5, 12, 8, 15, 10, 18]);
                    initSpark('spark-unassigned', '#ef4444', [20, 15, 25, 18, 30, 22]);
                    initSpark('spark-reminders', '#3b82f6', [8, 10, 6, 12, 14, 11]);
                    initSpark('spark-pros', '#10b981', [45, 48, 52, 50, 55, 60]);
                    initSpark('spark-employees', '#3b82f6', [10, 12, 11, 14, 15, 16]);

                    // Load user info
                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    }).catch(function () { });

                     // Load stats
                     API.get((window.CONTEXT_PATH || '') + '/api/admin/dashboard/stats').then(function (r) {
                         var d = r.data;
                         if(document.getElementById('s-total')) document.getElementById('s-total').textContent = d.totalLeads || 0;
                         if(document.getElementById('s-reminders')) document.getElementById('s-reminders').textContent = d.todayFollowUps || 0;
                         if(document.getElementById('s-urgent')) document.getElementById('s-urgent').textContent = d.hotLeads || 0;
                         if(document.getElementById('s-unassigned')) document.getElementById('s-unassigned').textContent = d.unassignedLeads || 0;
                         if(document.getElementById('s-contractors')) document.getElementById('s-contractors').textContent = d.activeContractors || 0;
                         if(document.getElementById('s-employees')) document.getElementById('s-employees').textContent = d.totalEmployees || 0;
                         // Also update sidebar badge if present
                         var sbBadge = document.getElementById('sb-reminders-count');
                         if (sbBadge) sbBadge.textContent = d.todayFollowUps;
                     }).catch(function () { Toast.err('Failed to load stats'); });

                    // Load recent leads
                    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads?page=0&size=10').then(function (r) {
                        var rows = r.data.content;
                        var tbody = document.getElementById('recent-tbody');
                        if (!rows || rows.length === 0) {
                            tbody.innerHTML = '<tr><td colspan="5" class="empty">No leads yet</td></tr>';
                            return;
                        }
                        tbody.innerHTML = rows.map(function (l) {
                            return '<tr class="tr-click ' + rowCls(l.status) + '" onclick="location.href=\'' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '\'">'
                                + '<td><div class="fw">' + esc(l.customerName) + '</div><div class="muted xsmall">#' + l.id + '</div></td>'
                                + '<td>' + esc(l.district || '—') + '</td>'
                                + '<td>' + badgeHtml(l.status) + '</td>'
                                + '<td class="muted small">' + fmtDate(l.createdAt) + '</td>'
                                + '<td onclick="event.stopPropagation()"><a href="' + (window.CONTEXT_PATH || '') + '/admin/leads/' + l.id + '" class="act-btn">View</a></td></tr>';
                        }).join('');
                    });




                    // Load Coverage (SuperAdmin only) - Moved above leads
                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function(r) {
                        if (r.data.role === 'SUPER_ADMIN') {
                            document.getElementById('coverage-section').style.display = 'block';
                            API.get((window.CONTEXT_PATH || '') + '/api/public/active-regions').then(function(ar) {
                                var pills = document.getElementById('coverage-pills');
                                
                                window.loadRegions = function(state) {
                                    var url = (window.CONTEXT_PATH || '') + '/api/public/active-regions';
                                    if (state) url += '?state=' + encodeURIComponent(state);
                                    
                                    API.get(url).then(function(ar) {
                                        var html = '';
                                        
                                        html += '<div style="display:flex; align-items:center; gap:12px;">'
                                              + '<div style="font-size:11px; font-weight:700; color:var(--text-3); text-transform:uppercase; min-width:80px;">States</div>'
                                              + '<div style="display:flex; flex-wrap:wrap; gap:8px;">';
                                        
                                        if (ar.data.states && ar.data.states.length > 0) {
                                            ar.data.states.forEach(function(s) {
                                                var activeClass = (state === s) ? ' active' : '';
                                                html += '<span class="pill-state' + activeClass + '" onclick="loadRegions(\'' + s + '\')" style="cursor:pointer;">' + s + '</span>';
                                            });
                                        } else {
                                            html += '<span class="pill-state">Maharashtra</span><span class="pill-state">Manipur</span>';
                                        }
                                        html += '</div></div>';
                                        
                                        if (state || (ar.data.districts && ar.data.districts.length > 0)) {
                                            html += '<div style="display:flex; align-items:center; gap:12px; margin-top: 8px;">'
                                                  + '<div style="font-size:11px; font-weight:700; color:var(--text-3); text-transform:uppercase; min-width:80px;">Districts</div>'
                                                  + '<div style="display:flex; flex-wrap:wrap; gap:8px;">';
                                            
                                            if (ar.data.districts && ar.data.districts.length > 0) {
                                                ar.data.districts.forEach(function(d) {
                                                    html += '<span class="pill-district">' + d + '</span>';
                                                });
                                            } else if (state) {
                                                html += '<span class="muted" style="font-size:13px;">No active districts in ' + state + '</span>';
                                            } else {
                                                html += '<span class="pill-district">Nagpur</span><span class="pill-district">Imphal</span>';
                                            }
                                            html += '</div></div>';
                                        }
                                        
                                        pills.innerHTML = html;
                                    });
                                }
                                loadRegions();
                            });
                        }
                    });
                });
            </script>
            <style>
                .detail-grid { display: flex; gap: 24px; margin-top: 24px; }
                .pill-state { display: inline-block; padding: 6px 14px; background: #eff6ff; color: #1d4ed8; border-radius: 99px; font-size: 13px; font-weight: 600; border: 1px solid #bfdbfe; transition: all 0.2s; }
                .pill-state.active { background: #2563eb; color: #ffffff; border-color: #1d4ed8; }
                .pill-state:hover { background: #dbeafe; transform: translateY(-1px); }
                .pill-district { display: inline-block; padding: 6px 14px; background: #f0fdf4; color: #15803d; border-radius: 99px; font-size: 13px; font-weight: 500; border: 1px solid #bbf7d0; transition: all 0.2s; }
                .pill-district:hover { background: #dcfce7; transform: translateY(-1px); }
                .xsmall { font-size: 10px; }
                .stat-card.clickable {
                    cursor: pointer;
                    transition: transform 0.2s, box-shadow 0.2s;
                }
                .stat-card.clickable:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 10px 20px rgba(0,0,0,0.05);
                }
            </style>
    </body>

    </html>