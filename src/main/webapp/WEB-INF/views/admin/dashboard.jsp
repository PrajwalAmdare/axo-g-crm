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

                            <!-- Stats -->
                            <div class="stats-row">
                                <div class="stat-card">
                                    <div class="stat-icon ic-blue">&#128203;</div>
                                    <div>
                                        <div class="stat-lbl">Total Leads</div>
                                        <div class="stat-val" id="s-total">—</div>
                                        <div class="stat-sub">All time</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-yellow">&#9889;</div>
                                    <div>
                                        <div class="stat-lbl">Urgent</div>
                                        <div class="stat-val" id="s-urgent">—</div>
                                        <div class="stat-sub">Need action now</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-red">&#128228;</div>
                                    <div>
                                        <div class="stat-lbl">Unassigned</div>
                                        <div class="stat-val" id="s-unassigned">—</div>
                                        <div class="stat-sub">Waiting assignment</div>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon ic-green">&#128119;</div>
                                    <div>
                                        <div class="stat-lbl">Active Contractors</div>
                                        <div class="stat-val" id="s-contractors">—</div>
                                        <div class="stat-sub">Valid subscription</div>
                                    </div>
                                </div>
                            </div>

                            <!-- Recent leads table -->
                            <div class="tbl-wrap">
                                <div class="tbl-head">
                                    <div class="tbl-head-title">Recent Leads</div>
                                    <a href="/admin/leads" class="btn btn-outline btn-sm">View All</a>
                                </div>
                                <table>
                                    <thead>
                                        <tr>
                                            <th>#</th>
                                            <th>Customer</th>
                                            <th>District</th>
                                            <th>Work Type</th>
                                            <th>Status</th>
                                            <th>Created</th>
                                            <th>Action</th>
                                        </tr>
                                    </thead>
                                    <tbody id="recent-tbody">
                                        <tr>
                                            <td colspan="7" class="spin-wrap">
                                                <div class="spin"></div>&nbsp; Loading...
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>

                        </div><!-- /page-body -->
                </div><!-- /shell-main -->
        </div><!-- /shell -->

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                document.addEventListener('DOMContentLoaded', function () {
                    // Mark sidebar active
                    document.getElementById('nav-dashboard').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Dashboard';

                    // Load user info
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();
                    }).catch(function () { });

                    // Load stats
                    API.get('/api/admin/dashboard/stats').then(function (r) {
                        var d = r.data;
                        document.getElementById('s-total').textContent = d.totalLeads;
                        document.getElementById('s-urgent').textContent = d.urgentLeads;
                        document.getElementById('s-unassigned').textContent = d.unassignedLeads;
                        document.getElementById('s-contractors').textContent = d.activeContractors;
                    }).catch(function () { Toast.err('Failed to load stats'); });

                    // Load recent leads
                    API.get('/api/admin/leads?page=0&size=10').then(function (r) {
                        var rows = r.data.content;
                        var tbody = document.getElementById('recent-tbody');
                        if (!rows || rows.length === 0) {
                            tbody.innerHTML = '<tr><td colspan="7" class="empty"><div class="empty-icon">&#128203;</div>No leads yet</td></tr>';
                            return;
                        }
                        tbody.innerHTML = rows.map(function (l) {
                            return '<tr class="tr-click ' + rowCls(l.status) + '" onclick="location.href=\'/admin/leads/' + l.id + '\'">'
                                + '<td class="muted small">#' + l.id + '</td>'
                                + '<td><div class="fw">' + esc(l.customerName) + '</div>'
                                + '  <div class="muted small">' + maskMob(l.mobile) + '</div></td>'
                                + '<td>' + esc(l.district || '—') + '</td>'
                                + '<td>' + esc(l.constructionWork || '—') + '</td>'
                                + '<td>' + badgeHtml(l.status) + '</td>'
                                + '<td class="muted small">' + fmtDate(l.createdAt) + '</td>'
                                + '<td onclick="event.stopPropagation()">'
                                + '  <div class="act"><a href="/admin/leads/' + l.id + '" class="act-btn act-view">View</a></div>'
                                + '</td></tr>';
                        }).join('');
                    }).catch(function () { Toast.err('Failed to load recent leads'); });
                });
            </script>
    </body>

    </html>