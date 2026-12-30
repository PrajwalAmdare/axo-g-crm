<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jsp" %>
    <title>Profile Edit Requests — AXO-G CRM</title>
    <style>
        .diff-table { width: 100%; border-collapse: collapse; font-size: 12.5px; }
        .diff-table th, .diff-table td { padding: 7px 10px; border-bottom: 1px solid #e2e8f0; text-align: left; vertical-align: top; }
        .diff-table th { background: #f8fafc; font-weight: 700; color: #475569; font-size: 11px; text-transform: uppercase; }
        .diff-changed { background: #fefce8; }
        .diff-old { color: #b91c1c; text-decoration: line-through; background: #fef2f2; padding: 2px 5px; border-radius: 4px; display: inline-block; }
        .diff-new { color: #166534; font-weight: 700; background: #dcfce7; padding: 2px 5px; border-radius: 4px; display: inline-block; }
        .hist-card { border: 1px solid #e2e8f0; border-radius: 8px; padding: 10px 12px; margin-bottom: 8px; background: #f8fafc; }
    </style>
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
                    <a href="${pageContext.request.contextPath}/admin/contractors">Contractors</a>
                    <span class="sep">/</span>
                    <span>Profile Edit Requests</span>
                </div>

                <div class="card">
                    <div class="card-head" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:10px;">
                        <div class="card-title">&#128221; Contractor Profile Edit Requests</div>
                        <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
                            <input type="text" id="pe-search" class="form-input" placeholder="Search contractor / ID..." style="width:210px;" oninput="renderRequestsTable()">
                            <input type="number" id="pe-contractor-id" class="form-input" placeholder="Contractor ID" style="width:130px;">
                            <button class="btn btn-outline btn-sm" onclick="S.page=0;loadRequests()">Filter</button>
                            <button class="btn btn-outline btn-sm" onclick="resetFilters()">Reset</button>
                        </div>
                    </div>
                    <div class="card-body">
                        <div class="tabs" id="pe-tabs" style="margin-bottom:14px;">
                            <button class="tab on" data-status="PENDING">&#9203; Pending</button>
                            <button class="tab" data-status="APPROVED">&#10003; Approved</button>
                            <button class="tab" data-status="REJECTED">&#10007; Rejected</button>
                            <button class="tab" data-status="">All Requests</button>
                        </div>

                        <div class="tbl-wrap">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Req #</th>
                                        <th>Contractor</th>
                                        <th>Changed Fields Summary</th>
                                        <th>Status</th>
                                        <th>Requested At</th>
                                        <th>Reviewed</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody id="pe-tbody">
                                    <tr><td colspan="7" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>
                                </tbody>
                            </table>
                            <div class="pagination" id="pg-bar" style="display:none">
                                <div class="pg-info" id="pg-info"></div>
                                <button class="pg-btn" id="pg-prev">&#8592;</button>
                                <div id="pg-nums" style="display:flex;gap:4px"></div>
                                <button class="pg-btn" id="pg-next">&#8594;</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Diff & Profile History Modal -->
    <div class="modal-bg" id="mod-diff">
        <div class="modal" style="width:880px;max-width:96%;">
            <div class="modal-hd">
                <div class="modal-title" id="mod-diff-title">Profile Edit Comparison</div>
                <div class="modal-x" onclick="Modal.close('mod-diff')">&#10005;</div>
            </div>
            <div class="modal-bd" style="max-height:76vh;overflow-y:auto;">
                <div id="diff-meta" class="small muted mb-2"></div>
                <div class="section-label">Old vs Requested New Data</div>
                <div style="overflow-x:auto;margin-bottom:16px;">
                    <table class="diff-table">
                        <thead>
                            <tr>
                                <th style="width:24%;">Field</th>
                                <th style="width:38%;">Old Value</th>
                                <th style="width:38%;">Requested New Value</th>
                            </tr>
                        </thead>
                        <tbody id="diff-tbody"></tbody>
                    </table>
                </div>
                <div id="diff-reject-box" style="display:none;background:#fef2f2;border:1px solid #fecaca;border-radius:8px;padding:10px;margin-bottom:14px;">
                    <label class="form-label req">Rejection Reason</label>
                    <textarea id="pe-reject-reason" class="form-input" rows="2" placeholder="Explain why this profile change was rejected..."></textarea>
                    <div style="margin-top:8px;display:flex;gap:8px;justify-content:flex-end;">
                        <button class="btn btn-outline btn-sm" onclick="toggleRejectBox(false)">Cancel</button>
                        <button class="btn btn-danger btn-sm" onclick="confirmReject()">Confirm Reject</button>
                    </div>
                </div>

                <div class="section-label">Contractor Profile Snapshot History</div>
                <div id="pe-history-box" class="small muted">Loading history...</div>
            </div>
            <div class="modal-ft" id="mod-diff-ft">
                <button class="btn btn-outline" onclick="Modal.close('mod-diff')">Close</button>
            </div>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
    <script>
        var S = { page: 0, size: 20, status: 'PENDING', contractorId: '' };
        var currentRows = [];
        var activeRequest = null;

        document.addEventListener('DOMContentLoaded', function () {
            var navEl = document.getElementById('nav-profile-edits');
            if (navEl) navEl.classList.add('active');
            var topTitle = document.getElementById('topbar-title');
            if (topTitle) topTitle.textContent = 'Profile Edit Requests';

            try {
                var sp = new URLSearchParams(window.location.search);
                if (sp.get('contractorId')) {
                    S.contractorId = sp.get('contractorId');
                    document.getElementById('pe-contractor-id').value = S.contractorId;
                }
                if (sp.has('status')) {
                    S.status = sp.get('status') || '';
                }
            } catch (e) {}

            document.querySelectorAll('#pe-tabs .tab').forEach(function (t) {
                if ((t.dataset.status || '') === S.status) t.classList.add('on');
                else t.classList.remove('on');
                t.onclick = function () {
                    document.querySelectorAll('#pe-tabs .tab').forEach(function (x) { x.classList.remove('on'); });
                    t.classList.add('on');
                    S.status = t.dataset.status || '';
                    S.page = 0;
                    loadRequests();
                };
            });

            loadRequests();
        });

        function parseJsonSafe(raw) {
            if (!raw) return {};
            if (typeof raw === 'object') return raw;
            try { return JSON.parse(raw); } catch (e) { return { value: String(raw) }; }
        }

        function resetFilters() {
            document.getElementById('pe-search').value = '';
            document.getElementById('pe-contractor-id').value = '';
            S.contractorId = '';
            S.page = 0;
            loadRequests();
        }

        function loadRequests() {
            var cidInput = document.getElementById('pe-contractor-id');
            S.contractorId = cidInput ? (cidInput.value || '').trim() : '';
            var p = new URLSearchParams();
            p.set('page', String(S.page));
            p.set('size', String(S.size));
            if (S.status) p.set('status', S.status);
            if (S.contractorId) p.set('contractorId', S.contractorId);

            var tbody = document.getElementById('pe-tbody');
            tbody.innerHTML = '<tr><td colspan="7" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>';

            API.get('/api/admin/profile-edits?' + p.toString()).then(function (r) {
                var pageData = r.data || {};
                currentRows = pageData.content || [];
                renderRequestsTable();
                renderPagination(pageData);
            }).catch(function (e) {
                tbody.innerHTML = '<tr><td colspan="7" class="text-center muted" style="padding:20px;">Failed to load: ' + esc(e.message) + '</td></tr>';
            });
        }

        function getChangedSummary(oldObj, newObj) {
            var keys = Object.keys(newObj || {});
            var changed = [];
            keys.forEach(function (k) {
                var ov = oldObj ? oldObj[k] : undefined;
                var nv = newObj[k];
                if (nv !== undefined && nv !== null && String(nv) !== '' && String(ov != null ? ov : '') !== String(nv)) {
                    changed.push(k);
                }
            });
            return changed.length ? changed.join(', ') : 'Profile metadata';
        }

        function renderRequestsTable() {
            var q = (document.getElementById('pe-search').value || '').toLowerCase().trim();
            var filtered = !q ? currentRows : currentRows.filter(function (row) {
                return String(row.id).includes(q)
                    || String(row.contractorId || '').includes(q)
                    || (row.contractorName && row.contractorName.toLowerCase().includes(q));
            });

            var tbody = document.getElementById('pe-tbody');
            if (!filtered.length) {
                tbody.innerHTML = '<tr><td colspan="7" class="text-center muted" style="padding:32px;">No profile edit requests found</td></tr>';
                return;
            }

            tbody.innerHTML = filtered.map(function (row) {
                var oldObj = parseJsonSafe(row.oldData);
                var newObj = parseJsonSafe(row.newData);
                var stColor = row.status === 'APPROVED' ? 'background:#dcfce7;color:#166534;'
                    : (row.status === 'REJECTED' ? 'background:#fee2e2;color:#991b1b;' : 'background:#fef3c7;color:#92400e;');
                var actions = '<button class="btn btn-outline btn-sm" onclick="openDiffModal(' + row.id + ')">Review</button> ';
                if (row.status === 'PENDING') {
                    actions += '<button class="btn btn-success btn-sm" onclick="approveReq(' + row.id + ')">Approve</button> '
                        + '<button class="btn btn-danger btn-sm" onclick="openDiffModal(' + row.id + ', true)">Reject</button>';
                }
                return '<tr>'
                    + '<td><strong>#' + row.id + '</strong></td>'
                    + '<td><a href="' + (window.CONTEXT_PATH || '') + '/admin/contractors/' + row.contractorId + '" style="font-weight:700;color:#4f46e5;">' + esc(row.contractorName || ('Contractor #' + row.contractorId)) + '</a>'
                    + '<div class="muted xsmall">ID: ' + esc(row.contractorId) + '</div></td>'
                    + '<td class="small" style="max-width:260px;">' + esc(getChangedSummary(oldObj, newObj)) + '</td>'
                    + '<td><span class="badge" style="' + stColor + '">' + esc(row.status) + '</span>'
                    + (row.rejectionReason ? '<div class="xsmall" style="color:#b91c1c;margin-top:2px;">' + esc(row.rejectionReason) + '</div>' : '') + '</td>'
                    + '<td class="small muted">' + fmtDT(row.createdAt) + '</td>'
                    + '<td class="small muted">' + (row.reviewedBy ? esc(row.reviewedBy) + '<br>' + fmtDT(row.reviewedAt) : '—') + '</td>'
                    + '<td style="white-space:nowrap;">' + actions + '</td>'
                    + '</tr>';
            }).join('');
        }

        function renderPagination(p) {
            if (typeof renderSmartPagination === 'function') {
                renderSmartPagination(p, function (pg) { S.page = pg; loadRequests(); });
            }
        }

        function openDiffModal(reqId, focusReject) {
            activeRequest = currentRows.find(function (x) { return x.id === reqId; });
            if (!activeRequest) return;

            document.getElementById('mod-diff-title').textContent = 'Edit Request #' + activeRequest.id + ' — ' + (activeRequest.contractorName || ('Contractor #' + activeRequest.contractorId));
            document.getElementById('diff-meta').innerHTML =
                'Status: <strong>' + esc(activeRequest.status) + '</strong> &middot; Submitted: ' + fmtDT(activeRequest.createdAt)
                + (activeRequest.reviewedBy ? (' &middot; Reviewed by ' + esc(activeRequest.reviewedBy) + ' (' + fmtDT(activeRequest.reviewedAt) + ')') : '');

            var oldObj = parseJsonSafe(activeRequest.oldData);
            var newObj = parseJsonSafe(activeRequest.newData);
            var keySet = {};
            Object.keys(oldObj).forEach(function (k) { keySet[k] = true; });
            Object.keys(newObj).forEach(function (k) { keySet[k] = true; });
            var keys = Object.keys(keySet);

            var tbody = document.getElementById('diff-tbody');
            tbody.innerHTML = keys.map(function (k) {
                var ov = oldObj[k] != null ? String(oldObj[k]) : '';
                var nv = newObj[k] != null ? String(newObj[k]) : '';
                var changed = (nv !== '' && ov !== nv);
                return '<tr class="' + (changed ? 'diff-changed' : '') + '">'
                    + '<td><strong>' + esc(k) + '</strong></td>'
                    + '<td>' + (changed ? '<span class="diff-old">' + esc(ov || '—') + '</span>' : esc(ov || '—')) + '</td>'
                    + '<td>' + (changed ? '<span class="diff-new">' + esc(nv || '—') + '</span>' : esc(nv || '—')) + '</td>'
                    + '</tr>';
            }).join('') || '<tr><td colspan="3" class="muted text-center">No field comparison data</td></tr>';

            var ft = document.getElementById('mod-diff-ft');
            if (activeRequest.status === 'PENDING') {
                ft.innerHTML = '<button class="btn btn-outline" onclick="Modal.close(\'mod-diff\')">Close</button>'
                    + '<button class="btn btn-danger" onclick="toggleRejectBox(true)">&#10007; Reject</button>'
                    + '<button class="btn btn-success" onclick="approveReq(' + activeRequest.id + ')">&#10003; Approve Changes</button>';
            } else {
                ft.innerHTML = '<button class="btn btn-outline" onclick="Modal.close(\'mod-diff\')">Close</button>';
            }

            toggleRejectBox(!!focusReject && activeRequest.status === 'PENDING');
            loadHistory(activeRequest.contractorId);
            Modal.open('mod-diff');
        }

        function toggleRejectBox(show) {
            var box = document.getElementById('diff-reject-box');
            if (box) box.style.display = show ? 'block' : 'none';
            if (show) document.getElementById('pe-reject-reason').focus();
        }

        function approveReq(id) {
            if (!confirm('Approve profile edit request #' + id + ' and apply changes to contractor profile?')) return;
            API.post('/api/admin/profile-edits/' + id + '/approve', {}).then(function () {
                Toast.ok('Profile changes approved and applied!');
                Modal.close('mod-diff');
                loadRequests();
            }).catch(function (e) { Toast.err(e.message || 'Approval failed'); });
        }

        function confirmReject() {
            if (!activeRequest) return;
            var reason = (document.getElementById('pe-reject-reason').value || '').trim();
            if (!reason) { Toast.warn('Please enter a rejection reason'); return; }
            API.post('/api/admin/profile-edits/' + activeRequest.id + '/reject', { reason: reason }).then(function () {
                Toast.ok('Profile edit request rejected');
                Modal.close('mod-diff');
                loadRequests();
            }).catch(function (e) { Toast.err(e.message || 'Reject failed'); });
        }

        function loadHistory(contractorId) {
            var box = document.getElementById('pe-history-box');
            box.innerHTML = '<div class="spin-wrap"><div class="spin"></div>&nbsp; Loading snapshot history...</div>';
            API.get('/api/admin/profile-edits/history/' + contractorId).then(function (r) {
                var list = r.data || [];
                if (!list.length) {
                    box.innerHTML = '<div class="muted small">No saved profile snapshots yet.</div>';
                    return;
                }
                box.innerHTML = list.map(function (h) {
                    var snap = parseJsonSafe(h.profileSnapshot);
                    var summary = Object.keys(snap).slice(0, 8).map(function (k) {
                        return '<strong>' + esc(k) + ':</strong> ' + esc(String(snap[k] != null ? snap[k] : '—'));
                    }).join(' &middot; ');
                    return '<div class="hist-card">'
                        + '<div style="display:flex;justify-content:space-between;margin-bottom:4px;">'
                        + '<span><strong>Snapshot #' + h.id + '</strong>' + (h.profileEditRequestId ? ' (Req #' + h.profileEditRequestId + ')' : '') + '</span>'
                        + '<span class="muted xsmall">' + fmtDT(h.createdAt) + ' &middot; ' + esc(h.changedBy || 'System') + '</span>'
                        + '</div>'
                        + '<div class="xsmall" style="color:#334155;line-height:1.45;">' + (summary || '—') + '</div>'
                        + '</div>';
                }).join('');
            }).catch(function (e) {
                box.innerHTML = '<div class="muted small">Failed to load history: ' + esc(e.message) + '</div>';
            });
        }
    </script>
</body>
</html>
