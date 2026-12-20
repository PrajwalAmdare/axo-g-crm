<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">

<head>
    <%@ include file="/WEB-INF/views/layout/head.jsp" %>
    <title>Employee Performance — AXO-G CRM</title>
    <style>
        .page-body {
            padding: 12px 24px !important;
        }

        .filter-bar {
            display: flex;
            gap: 16px;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            background: white;
            padding: 16px 20px;
            border-radius: var(--radius-sm);
            border: 1px solid var(--border);
            margin-bottom: 24px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.05);
        }

        .filter-left {
            display: flex;
            gap: 12px;
            align-items: center;
            flex-wrap: wrap;
        }

        .btn-group {
            display: inline-flex;
            border-radius: var(--radius-sm);
            background: #f1f5f9;
            padding: 4px;
            border: 1px solid var(--border);
        }

        .btn-group-item {
            border: none;
            outline: none;
            background: transparent;
            padding: 8px 16px;
            font-size: 13.5px;
            font-weight: 600;
            color: var(--text-2);
            border-radius: 6px;
            cursor: pointer;
            transition: all 0.2s;
        }

        .btn-group-item.active {
            background: white;
            color: var(--primary);
            box-shadow: 0 2px 4px rgba(0,0,0,0.08);
        }

        .custom-range {
            display: none;
            align-items: center;
            gap: 8px;
        }

        .custom-range.show {
            display: flex;
        }

        .custom-range input {
            height: 38px;
            width: 140px;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(165px, 1fr));
            gap: 14px;
            margin-bottom: 24px;
        }

        .perf-card {
            background: white;
            border: 1px solid var(--border);
            border-radius: 12px;
            padding: 20px;
            display: flex;
            align-items: center;
            gap: 16px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.05);
        }

        .perf-card-icon {
            width: 48px;
            height: 48px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
        }

        .perf-card-info {
            display: flex;
            flex-direction: column;
        }

        .perf-card-value {
            font-size: 24px;
            font-weight: 700;
            color: var(--text);
            line-height: 1.2;
        }

        .perf-card-label {
            font-size: 13px;
            font-weight: 500;
            color: var(--text-muted);
        }

        .dashboard-row {
            display: flex;
            flex-direction: column;
            gap: 24px;
            margin-bottom: 24px;
        }

        .chart-card {
            background: white;
            border: 1px solid var(--border);
            border-radius: 12px;
            padding: 24px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.05);
            min-height: 380px;
        }

        .tbl-wrap th {
            background: var(--border-light);
            color: var(--text-muted);
            font-weight: 700;
            font-size: 11.5px;
            text-transform: uppercase;
            letter-spacing: 0.02em;
            padding: 10px 14px !important;
            text-align: left;
        }

        .tbl-wrap td {
            padding: 10px 14px !important;
            border-bottom: 1px solid var(--border-light);
            font-size: 13px;
            color: var(--text);
            vertical-align: middle;
        }

        .avatar-circle {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: 700;
            color: white;
            font-size: 12px;
        }

        .employee-profile {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .rank-bar-wrap {
            width: 100%;
            height: 6px;
            background: #f1f5f9;
            border-radius: 3px;
            overflow: hidden;
            margin-top: 4px;
        }

        .rank-bar {
            height: 100%;
            background: var(--primary);
            border-radius: 3px;
            transition: width 0.6s ease;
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
                        <h1 class="h2">Employee Performance</h1>
                        <p class="muted">Monitor employee and admin activities, registrations, and status movements.</p>
                    </div>
                </div>

                <!-- Filters -->
                <div class="filter-bar">
                    <div class="filter-left">
                        <div class="btn-group" id="range-toggle-group">
                            <button class="btn-group-item active" onclick="setRange('month')">This Month</button>
                            <button class="btn-group-item" onclick="setRange('week')">This Week</button>
                            <button class="btn-group-item" onclick="setRange('day')">Today</button>
                            <button class="btn-group-item" onclick="setRange('custom')">Custom Range</button>
                        </div>
                        <div class="custom-range" id="custom-range-inputs">
                            <input type="date" id="start-date" class="form-input" onchange="onCustomDateChange()">
                            <span class="muted" style="font-size:13px">to</span>
                            <input type="date" id="end-date" class="form-input" onchange="onCustomDateChange()">
                        </div>
                    </div>
                    <div style="min-width: 240px;">
                        <div class="search-wrap" style="margin-bottom:0">
                            <span class="icon">&#128269;</span>
                            <input type="text" id="employee-search" placeholder="Search by name or username..." oninput="onSearch()">
                        </div>
                    </div>
                </div>

                <!-- Cumulative Stats Cards -->
                <div class="stats-grid">
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#e0e7ff;color:#4f46e5">&#128100;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-leads-created">0</div>
                            <div class="perf-card-label">Leads Registered</div>
                        </div>
                    </div>
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#fef3c7;color:#d97706">&#128260;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-status-updates">0</div>
                            <div class="perf-card-label">Status Transitions</div>
                        </div>
                    </div>
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#dcfce7;color:#16a34a">&#128119;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-leads-assigned">0</div>
                            <div class="perf-card-label">Contractor Matches</div>
                        </div>
                    </div>
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#e0f2fe;color:#0284c7">&#9989;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-reminders-cleared">0</div>
                            <div class="perf-card-label">Reminders Cleared</div>
                        </div>
                    </div>
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#fee2e2;color:#dc2626">&#128683;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-not-interested">0</div>
                            <div class="perf-card-label">Not Interested</div>
                        </div>
                    </div>
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#f3e8ff;color:#7c3aed">&#128119;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-work-started">0</div>
                            <div class="perf-card-label">Work Started</div>
                        </div>
                    </div>
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#ecfdf5;color:#059669">&#127959;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-site-final">0</div>
                            <div class="perf-card-label">Site Final</div>
                        </div>
                    </div>
                    <div class="perf-card">
                        <div class="perf-card-icon" style="background:#fce7f3;color:#db2777">&#127919;</div>
                        <div class="perf-card-info">
                            <div class="perf-card-value" id="card-total-actions">0</div>
                            <div class="perf-card-label">Overall Actions</div>
                        </div>
                    </div>
                </div>

                <!-- Rankings Table (Full Width, First) -->
                <div class="card" style="box-shadow: 0 1px 3px rgba(0,0,0,0.05);">
                    <div class="card-head">
                        <div class="card-title">Employee Rankings</div>
                        <div class="badge badge-primary" id="employee-count-badge">0</div>
                    </div>
                    <div class="card-body" style="padding:0">
                        <div class="tbl-wrap">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Rank</th>
                                        <th>Employee</th>
                                        <th>Role</th>
                                        <th>Created</th>
                                        <th>Updates</th>
                                        <th>Assigned</th>
                                        <th>Reminders Cleared</th>
                                        <th>Not Interested</th>
                                        <th>Work Started</th>
                                        <th>Site Final</th>
                                        <th style="text-align:right">Total</th>
                                    </tr>
                                </thead>
                                <tbody id="performance-tbody">
                                    <tr>
                                        <td colspan="11" class="spin-wrap">
                                            <div class="spin"></div>&nbsp; Loading metrics...
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Team Activity Share Chart (Full Width, Second) -->
                <div class="chart-card">
                    <div style="font-weight:700;font-size:16px;color:var(--text);margin-bottom:16px">Team Activity Share</div>
                    <div style="position:relative; height:360px; width:100%">
                        <canvas id="performanceChart"></canvas>
                    </div>
                </div>

            </div><!-- /page-body -->
        </div><!-- /shell-main -->
    </div><!-- /shell -->

    <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
    <script>
        var currentRange = 'month';
        var allData = [];
        var activeChart = null;

        // Custom avatar background colors based on initials
        var avatarColors = ['#6366f1', '#10b981', '#f59e0b', '#ef4444', '#ec4899', '#8b5cf6', '#06b6d4'];

        function pad2(n) {
            return n < 10 ? '0' + n : String(n);
        }

        function formatLocalDate(d) {
            return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate());
        }

        document.addEventListener('DOMContentLoaded', function () {
            document.getElementById('nav-employees-perf').classList.add('active');
            document.getElementById('topbar-title').textContent = 'Employee Performance';

            // Set default date range inputs (Today in local time)
            var todayStr = formatLocalDate(new Date());
            document.getElementById('start-date').value = todayStr;
            document.getElementById('end-date').value = todayStr;

            loadPerformanceData();
        });

        function setRange(range) {
            currentRange = range;
            
            // Toggle active state in button group
            var buttons = document.querySelectorAll('#range-toggle-group .btn-group-item');
            buttons.forEach(function (btn) {
                btn.classList.remove('active');
                if (btn.textContent.toLowerCase().includes(range.toLowerCase())) {
                    btn.classList.add('active');
                } else if (range === 'day' && btn.textContent.toLowerCase() === 'today') {
                    btn.classList.add('active');
                } else if (range === 'month' && btn.textContent.toLowerCase() === 'this month') {
                    btn.classList.add('active');
                } else if (range === 'week' && btn.textContent.toLowerCase() === 'this week') {
                    btn.classList.add('active');
                } else if (range === 'custom' && btn.textContent.toLowerCase().includes('custom')) {
                    btn.classList.add('active');
                }
            });

            // Toggle custom range inputs display
            var rangeInputs = document.getElementById('custom-range-inputs');
            if (range === 'custom') {
                rangeInputs.classList.add('show');
            } else {
                rangeInputs.classList.remove('show');
                loadPerformanceData();
            }
        }

        function onCustomDateChange() {
            if (currentRange === 'custom') {
                loadPerformanceData();
            }
        }

        function loadPerformanceData() {
            var tbody = document.getElementById('performance-tbody');
            tbody.innerHTML = '<tr><td colspan="11" class="spin-wrap"><div class="spin"></div>&nbsp; Loading metrics...</td></tr>';

            var url = (window.CONTEXT_PATH || '') + '/api/admin/employees/performance?range=' + currentRange;
            if (currentRange === 'custom') {
                var start = document.getElementById('start-date').value;
                var end = document.getElementById('end-date').value;
                url += '&startDate=' + start + '&endDate=' + end;
            }

            API.get(url).then(function (r) {
                allData = r.data || [];
                renderDashboard();
            }).catch(function (e) {
                tbody.innerHTML = '<tr><td colspan="11" class="empty">Error loading data: ' + esc(e.message) + '</td></tr>';
            });
        }

        function renderDashboard() {
            renderCards();
            renderTable(allData);
            renderChart(allData);
        }

        function renderCards() {
            var cumulativeLeadsCreated = 0;
            var cumulativeStatusUpdates = 0;
            var cumulativeLeadsAssigned = 0;
            var cumulativeRemindersCleared = 0;
            var cumulativeNotInterested = 0;
            var cumulativeWorkStarted = 0;
            var cumulativeSiteFinal = 0;
            var cumulativeTotalActions = 0;

            allData.forEach(function (e) {
                cumulativeLeadsCreated += e.leadsCreated || 0;
                cumulativeStatusUpdates += e.statusUpdates || 0;
                cumulativeLeadsAssigned += e.leadsAssigned || 0;
                cumulativeRemindersCleared += e.remindersCleared || 0;
                cumulativeNotInterested += e.notInterestedCount || 0;
                cumulativeWorkStarted += (e.workStartedCount != null ? e.workStartedCount : e.siteWorkStartCount) || 0;
                cumulativeSiteFinal += e.siteFinalCount || 0;
                cumulativeTotalActions += e.totalActions || 0;
            });

            document.getElementById('card-leads-created').textContent = cumulativeLeadsCreated;
            document.getElementById('card-status-updates').textContent = cumulativeStatusUpdates;
            document.getElementById('card-leads-assigned').textContent = cumulativeLeadsAssigned;
            document.getElementById('card-reminders-cleared').textContent = cumulativeRemindersCleared;
            document.getElementById('card-not-interested').textContent = cumulativeNotInterested;
            document.getElementById('card-work-started').textContent = cumulativeWorkStarted;
            document.getElementById('card-site-final').textContent = cumulativeSiteFinal;
            document.getElementById('card-total-actions').textContent = cumulativeTotalActions;
        }

        function renderTable(dataList) {
            var tbody = document.getElementById('performance-tbody');
            document.getElementById('employee-count-badge').textContent = dataList.length;

            if (dataList.length === 0) {
                tbody.innerHTML = '<tr><td colspan="11" class="empty">No employee actions found in this range.</td></tr>';
                return;
            }

            var maxActions = dataList.length > 0 ? dataList[0].totalActions : 1;
            if (maxActions === 0) maxActions = 1;

            var html = '';
            dataList.forEach(function (e, idx) {
                var initials = (e.name || e.username || 'E').charAt(0).toUpperCase();
                var colorIdx = Math.abs(hashCode(e.username || '')) % avatarColors.length;
                var color = avatarColors[colorIdx];

                var widthPercent = (e.totalActions / maxActions) * 100;
                
                var rankStr = '#' + (idx + 1);
                var rankColor = '#475569';
                if (idx === 0) { rankStr = '🥇'; rankColor = '#eab308'; }
                else if (idx === 1) { rankStr = '🥈'; rankColor = '#94a3b8'; }
                else if (idx === 2) { rankStr = '🥉'; rankColor = '#b45309'; }

                var niCount = e.notInterestedCount || 0;
                var wsCount = (e.workStartedCount != null ? e.workStartedCount : e.siteWorkStartCount) || 0;
                var sfCount = e.siteFinalCount || 0;

                html += '<tr>'
                    + '<td style="font-weight:700;font-size:14px;color:' + rankColor + '">' + rankStr + '</td>'
                    + '<td>'
                    + '  <div class="employee-profile">'
                    + '    <div class="avatar-circle" style="background:' + color + '">' + initials + '</div>'
                    + '    <div>'
                    + '      <div style="font-weight:600">' + esc(e.name) + '</div>'
                    + '      <div class="muted small">@' + esc(e.username) + '</div>'
                    + '    </div>'
                    + '  </div>'
                    + '</td>'
                    + '<td>' + badgeHtml(e.role) + '</td>'
                    + '<td>' + (e.leadsCreated || 0) + '</td>'
                    + '<td>' + (e.statusUpdates || 0) + '</td>'
                    + '<td>' + (e.leadsAssigned || 0) + '</td>'
                    + '<td><span style="font-weight:600;color:#0284c7;">' + (e.remindersCleared || 0) + '</span></td>'
                    + '<td><strong style="color:#dc2626;">' + niCount + '</strong></td>'
                    + '<td><strong style="color:#7c3aed;">' + wsCount + '</strong></td>'
                    + '<td><strong style="color:#059669;">' + sfCount + '</strong></td>'
                    + '<td style="text-align:right; font-weight:700">'
                    + '  <div>' + (e.totalActions || 0) + '</div>'
                    + '  <div class="rank-bar-wrap">'
                    + '    <div class="rank-bar" style="width:' + widthPercent + '%; background:' + color + '"></div>'
                    + '  </div>'
                    + '</td>'
                    + '</tr>';
            });
            tbody.innerHTML = html;
        }

        function renderChart(dataList) {
            var ctx = document.getElementById('performanceChart').getContext('2d');

            if (activeChart) {
                activeChart.destroy();
            }

            // Exclude employees with zero actions to keep the chart clean unless everyone is zero
            var chartData = dataList.filter(function (e) { return e.totalActions > 0; });
            if (chartData.length === 0) {
                chartData = dataList.slice(0, 5); // Fallback to first 5
            } else {
                chartData = chartData.slice(0, 8); // Top 8 contributors
            }

            var labels = chartData.map(function (e) { return e.name || e.username; });
            var createdData = chartData.map(function (e) { return e.leadsCreated; });
            var updatesData = chartData.map(function (e) { return e.statusUpdates; });
            var assignedData = chartData.map(function (e) { return e.leadsAssigned; });

            activeChart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: labels,
                    datasets: [
                        {
                            label: 'Leads Created',
                            data: createdData,
                            backgroundColor: '#4f46e5',
                            borderRadius: 4
                        },
                        {
                            label: 'Status Updates',
                            data: updatesData,
                            backgroundColor: '#d97706',
                            borderRadius: 4
                        },
                        {
                            label: 'Leads Assigned',
                            data: assignedData,
                            backgroundColor: '#16a34a',
                            borderRadius: 4
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    scales: {
                        x: {
                            stacked: true,
                            grid: { display: false }
                        },
                        y: {
                            stacked: true,
                            beginAtZero: true
                        }
                    },
                    plugins: {
                        legend: {
                            position: 'top',
                            labels: {
                                boxWidth: 12,
                                usePointStyle: true,
                                pointStyle: 'circle'
                            }
                        }
                    }
                }
            });
        }

        function onSearch() {
            var search = document.getElementById('employee-search').value.toLowerCase().trim();
            if (!search) {
                renderTable(allData);
                return;
            }

            var filtered = allData.filter(function (e) {
                var nameLower = (e.name || '').toLowerCase();
                var userLower = (e.username || '').toLowerCase();
                return nameLower.indexOf(search) > -1 || userLower.indexOf(search) > -1;
            });

            renderTable(filtered);
        }

        function hashCode(str) {
            var hash = 0;
            for (var i = 0; i < str.length; i++) {
                hash = str.charCodeAt(i) + ((hash << 5) - hash);
            }
            return hash;
        }
    </script>
</body>

</html>
