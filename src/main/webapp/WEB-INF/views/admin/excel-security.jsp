<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">

<head>
    <%@ include file="/WEB-INF/views/layout/head.jsp" %>
    <title>Excel Security &amp; Downloads — AXO-G CRM</title>
</head>

<body>
    <div class="shell">
        <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
        <div class="shell-main">
            <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
            <div class="page-body">

                <div class="breadcrumb">
                    <a href="${pageContext.request.contextPath}/admin/dashboard">Home</a>
                    <span class="sep">/</span>
                    <span>Excel Security &amp; Downloads</span>
                </div>

                <!-- Security Policy Banner -->
                <div style="background:linear-gradient(135deg,#0f172a,#1e293b); color:#ffffff; padding:18px 22px; border-radius:14px; margin-bottom:22px; display:flex; align-items:center; justify-content:space-between; gap:16px; flex-wrap:wrap; box-shadow:0 6px 20px rgba(15,23,42,0.12);">
                    <div style="display:flex; align-items:flex-start; gap:14px;">
                        <div style="width:42px; height:42px; border-radius:10px; background:rgba(239,68,68,0.18); border:1px solid rgba(248,113,113,0.4); display:flex; align-items:center; justify-content:center; font-size:20px; flex-shrink:0;">&#128737;</div>
                        <div>
                            <div style="font-size:16px; font-weight:700; margin-bottom:4px;">Superadmin Excel Data Protection (30-Minute Mandatory Delay)</div>
                            <div style="font-size:13px; color:#cbd5e1; line-height:1.45;">
                                Every Excel sheet request (Leads &amp; Contractors) unlocks strictly after a <strong>30-minute countdown timer</strong>.
                                All download alerts and reminder logs are permanent and <strong>cannot be deleted</strong>.
                            </div>
                        </div>
                    </div>
                    <button class="btn btn-outline btn-sm" onclick="refreshAll()" style="background:rgba(255,255,255,0.08); color:#ffffff; border-color:rgba(255,255,255,0.22);">
                        &#8635; Refresh
                    </button>
                </div>

                <!-- Stat cards -->
                <div class="stats-row" style="grid-template-columns:repeat(4,1fr); margin-bottom:22px;">
                    <div class="stat-card">
                        <div class="stat-icon ic-yellow">&#9203;</div>
                        <div>
                            <div class="stat-lbl">Locked (Waiting 30 Min)</div>
                            <div class="stat-val" id="ex-stat-locked">0</div>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon ic-green">&#9989;</div>
                        <div>
                            <div class="stat-lbl">Ready To Download</div>
                            <div class="stat-val" id="ex-stat-ready">0</div>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon ic-blue">&#128229;</div>
                        <div>
                            <div class="stat-lbl">Downloaded</div>
                            <div class="stat-val" id="ex-stat-downloaded">0</div>
                        </div>
                    </div>
                    <div class="stat-card" id="ex-stat-alerts-card" style="display:none;">
                        <div class="stat-icon ic-red">&#128276;</div>
                        <div>
                            <div class="stat-lbl">Unread Reminders</div>
                            <div class="stat-val" id="ex-stat-alerts">0</div>
                        </div>
                    </div>
                </div>

                <!-- Tabs -->
                <div class="tabs" id="ex-tabs" style="margin-bottom:16px;">
                    <button class="tab on" data-tab="requests">Excel Download Queue &amp; Timers</button>
                    <button class="tab" data-tab="alerts" id="ex-tab-alerts" style="display:none;">Superadmin Reminder Messages (Non-Deletable)</button>
                </div>

                <!-- Panel 1: Excel Download Requests -->
                <div id="ex-panel-requests">
                    <div class="filters" style="margin-bottom:12px;">
                        <select id="ex-status-filter" class="f-select" onchange="reqState.page = 0; loadRequests();">
                            <option value="">All Requests</option>
                            <option value="PENDING">Pending / Ready</option>
                            <option value="DOWNLOADED">Downloaded</option>
                            <option value="REJECTED">Blocked / Rejected</option>
                        </select>
                    </div>

                    <div class="tbl-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Export Type</th>
                                    <th>Requested By</th>
                                    <th>Filters &amp; Records</th>
                                    <th>Requested At</th>
                                    <th>Unlock Time (30 Min)</th>
                                    <th>Timer / Status</th>
                                    <th style="text-align:right;">Action</th>
                                </tr>
                            </thead>
                            <tbody id="ex-req-tbody">
                                <tr>
                                    <td colspan="8" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td>
                                </tr>
                            </tbody>
                        </table>
                        <div class="pagination" id="ex-req-pg" style="display:none;">
                            <div class="pg-info" id="ex-req-pg-info"></div>
                            <button class="pg-btn" id="ex-req-prev">&#8592;</button>
                            <div id="ex-req-nums" style="display:flex;gap:4px;"></div>
                            <button class="pg-btn" id="ex-req-next">&#8594;</button>
                        </div>
                    </div>
                </div>

                <!-- Panel 2: Non-Deletable Superadmin Reminder Messages -->
                <div id="ex-panel-alerts" style="display:none;">
                    <div style="background:#fef2f2; border:1px solid #fecaca; color:#991b1b; padding:10px 14px; border-radius:8px; font-size:12.5px; margin-bottom:12px; display:flex; align-items:center; gap:8px;">
                        <strong>Permanent Security Audit:</strong> These reminder messages notify Superadmin immediately on every Excel export request and cannot be deleted.
                    </div>

                    <div class="tbl-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Alert Type</th>
                                    <th>Requester</th>
                                    <th>Reminder Message</th>
                                    <th>WhatsApp</th>
                                    <th>Sent At</th>
                                    <th>Receipt</th>
                                </tr>
                            </thead>
                            <tbody id="ex-alert-tbody">
                                <tr>
                                    <td colspan="7" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td>
                                </tr>
                            </tbody>
                        </table>
                        <div class="pagination" id="ex-alert-pg" style="display:none;">
                            <div class="pg-info" id="ex-alert-pg-info"></div>
                            <button class="pg-btn" id="ex-alert-prev">&#8592;</button>
                            <div id="ex-alert-nums" style="display:flex;gap:4px;"></div>
                            <button class="pg-btn" id="ex-alert-next">&#8594;</button>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
    <script>
        var currentRole = '';
        var activeTab = 'requests';
        var reqState = { page: 0, size: 20, status: '' };
        var alertState = { page: 0, size: 25 };
        var requestRows = [];
        var timerTickHandle = null;

        document.addEventListener('DOMContentLoaded', function () {
            setActiveNav('nav-excel-security');
            if (document.getElementById('topbar-title')) {
                document.getElementById('topbar-title').textContent = 'Excel Security & Downloads';
            }

            API.get('/api/auth/me').then(function (r) {
                var u = r.data || {};
                currentRole = u.role || '';
                document.getElementById('sb-username').textContent = u.name || u.username;
                document.getElementById('topbar-name').textContent = u.name || u.username;
                document.getElementById('topbar-role').textContent = u.role || '';
                document.getElementById('topbar-avatar').textContent = (u.name || 'A').charAt(0).toUpperCase();

                if (currentRole === 'SUPER_ADMIN') {
                    document.getElementById('ex-tab-alerts').style.display = 'inline-flex';
                    document.getElementById('ex-stat-alerts-card').style.display = 'flex';
                    loadAlerts();
                }
                refreshAll();
            });

            document.querySelectorAll('#ex-tabs .tab').forEach(function (btn) {
                btn.addEventListener('click', function () {
                    document.querySelectorAll('#ex-tabs .tab').forEach(function (b) { b.classList.remove('on'); });
                    btn.classList.add('on');
                    activeTab = btn.getAttribute('data-tab');
                    document.getElementById('ex-panel-requests').style.display = activeTab === 'requests' ? 'block' : 'none';
                    document.getElementById('ex-panel-alerts').style.display = activeTab === 'alerts' ? 'block' : 'none';
                    if (activeTab === 'alerts') loadAlerts();
                });
            });

            window.onExcelAlertAcknowledged = function () {
                if (currentRole === 'SUPER_ADMIN') loadAlerts();
                loadSummaryStats();
            };

            setInterval(function () {
                loadRequests();
                if (currentRole === 'SUPER_ADMIN') loadAlerts();
                loadSummaryStats();
            }, 30000);
        });

        function refreshAll() {
            loadRequests();
            loadSummaryStats();
            if (currentRole === 'SUPER_ADMIN') loadAlerts();
        }

        function loadSummaryStats() {
            API.get('/api/admin/excel-exports/summary').then(function (r) {
                var d = r.data || {};
                if (d.isSuperAdmin) {
                    document.getElementById('ex-stat-alerts').textContent = d.unreadAlertsCount || 0;
                }
            }).catch(function () { });
        }

        function loadRequests() {
            reqState.status = document.getElementById('ex-status-filter').value || '';
            var q = '?page=' + reqState.page + '&size=' + reqState.size;
            if (reqState.status) q += '&status=' + encodeURIComponent(reqState.status);

            API.get('/api/admin/excel-exports' + q).then(function (r) {
                var pg = r.data || {};
                var loadedAt = Date.now();
                requestRows = (pg.content || []).map(function (item) {
                    item._deadlineMs = loadedAt + Math.max(0, Number(item.remainingSeconds || 0)) * 1000;
                    return item;
                });
                renderRequestsTable();
                renderRequestPagination(pg);
                startCountdownLoop();
            }).catch(function (e) {
                document.getElementById('ex-req-tbody').innerHTML =
                    '<tr><td colspan="8" class="empty">' + esc(e && e.message ? e.message : 'Failed to load export queue') + '</td></tr>';
            });
        }

        function computeStatusBadge(item, remSec) {
            if (item.effectiveStatus === 'REJECTED') {
                return '<span class="badge" style="background:#fee2e2;color:#991b1b;">Blocked</span>'
                    + (item.rejectionReason ? '<div class="muted xsmall" style="margin-top:3px;">' + esc(item.rejectionReason) + '</div>' : '');
            }
            if (item.effectiveStatus === 'EXPIRED') {
                return '<span class="badge" style="background:#f1f5f9;color:#475569;">Expired</span>';
            }
            if (remSec > 0) {
                return '<span class="badge ex-cd-badge" data-id="' + item.id + '" style="background:#fef3c7;color:#92400e;font-variant-numeric:tabular-nums;">&#9203; Locked ' + ExcelSecurity.formatMMSS(remSec) + '</span>';
            }
            if (item.effectiveStatus === 'DOWNLOADED') {
                return '<span class="badge" style="background:#dbeafe;color:#1e40af;">Downloaded (' + (item.downloadCount || 1) + 'x)</span>';
            }
            return '<span class="badge" style="background:#dcfce7;color:#15803d;">Ready to Download</span>';
        }

        function renderRequestsTable() {
            var tbody = document.getElementById('ex-req-tbody');
            if (!requestRows.length) {
                tbody.innerHTML = '<tr><td colspan="8" class="empty">No Excel export requests found.</td></tr>';
                document.getElementById('ex-stat-locked').textContent = '0';
                document.getElementById('ex-stat-ready').textContent = '0';
                document.getElementById('ex-stat-downloaded').textContent = '0';
                return;
            }

            var lockedCnt = 0, readyCnt = 0, dlCnt = 0;
            var nowMs = Date.now();

            tbody.innerHTML = requestRows.map(function (item) {
                var remSec = (item.effectiveStatus === 'REJECTED' || item.effectiveStatus === 'EXPIRED')
                    ? 0
                    : Math.max(0, Math.ceil((item._deadlineMs - nowMs) / 1000));

                if (item.effectiveStatus === 'DOWNLOADED') dlCnt++;
                else if (item.effectiveStatus !== 'REJECTED' && item.effectiveStatus !== 'EXPIRED') {
                    if (remSec > 0) lockedCnt++;
                    else readyCnt++;
                }

                var canDownload = (item.effectiveStatus !== 'REJECTED' && item.effectiveStatus !== 'EXPIRED' && remSec <= 0);
                var actionHtml = '';
                if (item.effectiveStatus === 'REJECTED') {
                    actionHtml = '<span class="muted small">Blocked by ' + esc(item.rejectedBy || 'Superadmin') + '</span>';
                } else if (canDownload) {
                    actionHtml += '<button type="button" class="btn btn-primary btn-xs" onclick="ExcelSecurity.downloadExportFile(' + item.id + ', this)" style="background:#16a34a;border-color:#16a34a;">Download .xlsx</button>';
                } else {
                    actionHtml += '<button type="button" class="btn btn-outline btn-xs ex-dl-wait" data-id="' + item.id + '" disabled style="opacity:0.7;cursor:not-allowed;">Wait ' + ExcelSecurity.formatMMSS(remSec) + '</button>';
                }

                if (currentRole === 'SUPER_ADMIN' && item.effectiveStatus !== 'REJECTED' && item.effectiveStatus !== 'DOWNLOADED') {
                    actionHtml += ' <button type="button" class="btn btn-outline btn-xs" onclick="rejectExportRequest(' + item.id + ')" style="color:#dc2626;border-color:#fca5a5;">Block</button>';
                }

                var variantTag = (item.exportVariant && item.exportVariant !== 'DEFAULT')
                    ? (' <span class="muted small">(' + esc(item.exportVariant) + ')</span>') : '';

                return '<tr>' +
                    '<td class="muted small">#' + item.id + '</td>' +
                    '<td><strong>' + esc(item.exportType) + '</strong>' + variantTag + '</td>' +
                    '<td><div style="font-weight:600;color:#1e293b;">' + esc(item.requestedByName || item.requestedByUsername) + '</div>' +
                    '  <div class="muted xsmall">' + esc(item.requestedByUsername) + ' &middot; ' + esc(item.requestedByRole) + '</div></td>' +
                    '<td style="max-width:260px;word-break:break-word;font-size:12px;">' + esc(item.filterSummary || 'All Records') +
                    '  <div class="muted xsmall"><strong>' + (item.recordCount || 0) + '</strong> matching rows</div></td>' +
                    '<td class="muted small">' + fmtDT(item.requestedAt) + '</td>' +
                    '<td class="small" style="font-weight:600;color:#0f172a;">' + fmtDT(item.availableAt) + '</td>' +
                    '<td id="ex-st-cell-' + item.id + '">' + computeStatusBadge(item, remSec) + '</td>' +
                    '<td id="ex-act-cell-' + item.id + '" style="text-align:right;white-space:nowrap;">' + actionHtml + '</td>' +
                    '</tr>';
            }).join('');

            document.getElementById('ex-stat-locked').textContent = String(lockedCnt);
            document.getElementById('ex-stat-ready').textContent = String(readyCnt);
            document.getElementById('ex-stat-downloaded').textContent = String(dlCnt);
        }

        function startCountdownLoop() {
            if (timerTickHandle) clearInterval(timerTickHandle);
            timerTickHandle = setInterval(function () {
                var nowMs = Date.now();
                var anyTransitioned = false;
                requestRows.forEach(function (item) {
                    if (item.effectiveStatus === 'REJECTED' || item.effectiveStatus === 'EXPIRED') return;
                    var remSec = Math.max(0, Math.ceil((item._deadlineMs - nowMs) / 1000));
                    var badgeEl = document.querySelector('.ex-cd-badge[data-id="' + item.id + '"]');
                    var waitBtn = document.querySelector('.ex-dl-wait[data-id="' + item.id + '"]');
                    if (remSec > 0) {
                        var fmt = ExcelSecurity.formatMMSS(remSec);
                        if (badgeEl) badgeEl.innerHTML = '&#9203; Locked ' + fmt;
                        if (waitBtn) waitBtn.textContent = 'Wait ' + fmt;
                    } else if (badgeEl || waitBtn) {
                        anyTransitioned = true;
                    }
                });
                if (anyTransitioned) {
                    renderRequestsTable();
                    ExcelSecurity.pollSummary();
                }
            }, 1000);
        }

        function rejectExportRequest(id) {
            var reason = window.prompt('Optional reason for blocking Excel request #' + id + ':', 'Unauthorized data export blocked by Superadmin');
            if (reason === null) return;
            API.post('/api/admin/excel-exports/' + id + '/reject', { reason: reason }).then(function () {
                Toast.ok('Export request #' + id + ' permanently blocked. Security log recorded.');
                refreshAll();
                ExcelSecurity.pollSummary();
            }).catch(function (e) {
                Toast.err(e && e.message ? e.message : 'Failed to block request');
            });
        }

        function loadAlerts() {
            var q = '?page=' + alertState.page + '&size=' + alertState.size;
            API.get('/api/admin/excel-exports/alerts' + q).then(function (r) {
                var pg = r.data || {};
                var list = pg.content || [];
                var tbody = document.getElementById('ex-alert-tbody');
                if (!list.length) {
                    tbody.innerHTML = '<tr><td colspan="7" class="empty">No Superadmin reminder messages recorded yet.</td></tr>';
                } else {
                    tbody.innerHTML = list.map(function (a) {
                        var badgeBg = a.alertType === 'REQUEST_REJECTED' ? '#fee2e2;color:#991b1b'
                            : (a.alertType === 'DOWNLOAD_COMPLETED' ? '#dbeafe;color:#1e40af' : '#fef3c7;color:#92400e');
                        var waStr = a.whatsappSent
                            ? '<span class="badge" style="background:#dcfce7;color:#15803d;">Sent (' + esc(a.whatsappTargets || 'Admin') + ')</span>'
                            : '<span class="muted xsmall">' + (a.whatsappTargets ? ('Attempted: ' + esc(a.whatsappTargets)) : 'In-App Only') + '</span>';
                        var ackHtml = a.acknowledged
                            ? '<span class="badge" style="background:#f1f5f9;color:#475569;">Seen by ' + esc(a.acknowledgedBy || 'Superadmin') + '</span>'
                            : '<button type="button" class="btn btn-outline btn-xs" onclick="ExcelSecurity.ackAlert(' + a.id + ')">Acknowledge</button>';

                        return '<tr>' +
                            '<td class="muted small">#' + a.id + '</td>' +
                            '<td><span class="badge" style="background:' + badgeBg + ';">' + esc((a.alertType || '').replace(/_/g, ' ')) + '</span></td>' +
                            '<td><strong>' + esc(a.requestedByName || a.requestedByUsername) + '</strong><div class="muted xsmall">' + esc(a.requestedByUsername) + ' &middot; ' + esc(a.requestedByRole) + '</div></td>' +
                            '<td style="max-width:340px;font-size:12.5px;line-height:1.4;">' + esc(a.message) + '</td>' +
                            '<td>' + waStr + '</td>' +
                            '<td class="muted small">' + fmtDT(a.createdAt) + '</td>' +
                            '<td style="white-space:nowrap;">' + ackHtml + '</td>' +
                            '</tr>';
                    }).join('');
                }
                renderAlertPagination(pg);
            }).catch(function () { });
        }

        function renderRequestPagination(p) {
            renderSmartPagination(p, function (newPage) {
                reqState.page = newPage;
                loadRequests();
            }, {
                barId: 'ex-req-pg', infoId: 'ex-req-pg-info',
                prevId: 'ex-req-prev', nextId: 'ex-req-next', numsId: 'ex-req-nums'
            });
        }

        function renderAlertPagination(p) {
            renderSmartPagination(p, function (newPage) {
                alertState.page = newPage;
                loadAlerts();
            }, {
                barId: 'ex-alert-pg', infoId: 'ex-alert-pg-info',
                prevId: 'ex-alert-prev', nextId: 'ex-alert-next', numsId: 'ex-alert-nums'
            });
        }
    </script>
</body>

</html>
