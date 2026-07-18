var LeadsPage = (function () {
    var state = {
        page: 0, size: 20,
        status: '', search: '', district: '', stateName: ''
    };

    // ===== INIT =====
    function init() {
        loadCounts();
        loadLeads();
        setupTabs();
        setupSearch();
        setupFilters();
        setupPagination();

        // Check URL params for initial filter
        var params = new URLSearchParams(window.location.search);
        if (params.get('status')) {
            state.status = params.get('status');
            setActiveTab(state.status);
        }
    }

    // ===== LOAD COUNTS =====
    function loadCounts() {
        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/counts').then(function (res) {
            var c = res.data;
            safeSet('cnt-all', c.all || 0);
            safeSet('cnt-urgent', c.URGENT || 0);
            safeSet('cnt-medium', c.MEDIUM || 0);
            safeSet('cnt-long', c.LONG_TERM || 0);
            safeSet('cnt-unassigned', c.UNASSIGNED || 0);
        });
    }

    function safeSet(id, val) {
        var el = document.getElementById(id);
        if (el) el.textContent = val;
    }

    // ===== LOAD LEADS =====
    function loadLeads() {
        var tbody = document.getElementById('leadsTableBody');
        tbody.innerHTML = '<tr class="loading-row"><td colspan="10"><div class="spinner"></div> Loading...</td></tr>';

        var params = buildParams();
        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads?' + params).then(function (res) {
            renderTable(res.data.content);
            renderPagination(res.data);
        }).catch(function (err) {
            tbody.innerHTML = '<tr><td colspan="10" class="text-center text-muted py-4">Failed to load leads. ' + err.message + '</td></tr>';
            Toast.error('Failed to load leads');
        });
    }

    function buildParams() {
        var p = {
            page: state.page,
            size: state.size
        };
        if (state.status) p.status = state.status;
        if (state.search) p.search = state.search;
        if (state.district) p.district = state.district;
        if (state.stateName) p.stateName = state.stateName;
        return new URLSearchParams(p).toString();
    }

    // ===== RENDER TABLE =====
    function renderTable(leads) {
        var tbody = document.getElementById('leadsTableBody');
        if (!leads || leads.length === 0) {
            tbody.innerHTML = '<tr><td colspan="10">'
                + '<div class="empty-state"><div class="empty-icon">📭</div>'
                + '<div>No leads found</div>'
                + '<div class="text-sm text-muted" style="margin-top:6px">Try adjusting your filters</div></div>'
                + '</td></tr>';
            return;
        }
        tbody.innerHTML = leads.map(renderRow).join('');
    }

    function renderRow(lead) {
        var rowClass = getRowClass(lead.status);
        return '<tr class="clickable ' + rowClass + '" onclick="location.href=\'' + (window.CONTEXT_PATH || '') + '/admin/leads/' + lead.id + '\'">'
            + '<td class="text-muted">#' + lead.id + '</td>'
            + '<td>'
            + '<div class="fw-600">' + escHtml(lead.customerName) + '</div>'
            + '<div class="text-muted text-sm">' + (lead.address ? escHtml(lead.address).substring(0, 30) : '') + '</div>'
            + '</td>'
            + '<td>' + maskMobile(lead.mobile) + '</td>'
            + '<td>'
            + '<div>' + escHtml(lead.district || '-') + '</div>'
            + '<div class="text-muted text-sm">' + (lead.pincode || '') + '</div>'
            + '</td>'
            + '<td>' + escHtml(lead.constructionWork || '-') + '</td>'
            + '<td>' + escHtml(lead.budget || '-') + '</td>'
            + '<td><span class="badge badge-' + lead.status + '">' + formatStatus(lead.status) + '</span></td>'
            + '<td>' + (lead.assignedEmployeeName
                ? '<span class="fw-600">' + escHtml(lead.assignedEmployeeName) + '</span>'
                : '<span class="text-muted">—</span>') + '</td>'
            + '<td class="text-muted">' + formatDate(lead.createdAt) + '</td>'
            + '<td onclick="event.stopPropagation()" style="white-space:nowrap">'
            + '<div class="actions">'
            + '<a href="' + (window.CONTEXT_PATH || '') + '/admin/leads/' + lead.id + '" class="btn-action btn-view">View</a>'
            + '<button onclick="openStatusModal(' + lead.id + ',\'' + lead.status + '\')" class="btn-action btn-status">Status</button>'
            + '</div>'
            + '</td>'
            + '</tr>';
    }

    // ===== TABS =====
    function setupTabs() {
        document.querySelectorAll('.status-tab').forEach(function (tab) {
            tab.addEventListener('click', function () {
                state.status = tab.dataset.status || '';
                state.page = 0;
                setActiveTab(state.status);
                loadLeads();
            });
        });
    }

    function setActiveTab(status) {
        document.querySelectorAll('.status-tab').forEach(function (t) {
            t.classList.toggle('active', (t.dataset.status || '') === status);
        });
    }

    // ===== SEARCH =====
    function setupSearch() {
        var input = document.getElementById('searchInput');
        if (!input) return;
        input.addEventListener('input', debounce(function () {
            state.search = input.value.trim();
            state.page = 0;
            loadLeads();
        }, 400));
    }

    // ===== FILTERS =====
    function setupFilters() {
        var distFilter = document.getElementById('districtFilter');
        var stateFilter = document.getElementById('stateFilter');

        // Load districts from API
        API.get((window.CONTEXT_PATH || '') + '/api/admin/meta/districts').then(function (res) {
            if (!distFilter) return;
            res.data.forEach(function (d) {
                var opt = document.createElement('option');
                opt.value = d; opt.textContent = d;
                distFilter.appendChild(opt);
            });
        }).catch(function () { });

        if (distFilter) distFilter.addEventListener('change', function () {
            state.district = distFilter.value;
            state.page = 0;
            loadLeads();
        });
        if (stateFilter) stateFilter.addEventListener('change', function () {
            state.stateName = stateFilter.value;
            state.page = 0;
            loadLeads();
        });
    }

    // ===== PAGINATION =====
    function setupPagination() {
        document.getElementById('btnPrev').addEventListener('click', function () {
            if (state.page > 0) { state.page--; loadLeads(); }
        });
        document.getElementById('btnNext').addEventListener('click', function () {
            state.page++;
            loadLeads();
        });
    }

    function renderPagination(paged) {
        var bar = document.getElementById('paginationBar');
        var pageInfo = document.getElementById('pageInfo');
        var btnPrev = document.getElementById('btnPrev');
        var btnNext = document.getElementById('btnNext');
        var pageNums = document.getElementById('pageNumbers');

        if (paged.totalElements === 0) {
            bar.style.display = 'none';
            return;
        }
        bar.style.display = 'flex';

        var from = paged.number * paged.size + 1;
        var to = Math.min(from + paged.size - 1, paged.totalElements);
        pageInfo.textContent = 'Showing ' + from + '–' + to + ' of ' + paged.totalElements;

        btnPrev.disabled = paged.first;
        btnNext.disabled = paged.last;

        // Page number buttons (show max 5)
        pageNums.innerHTML = '';
        var total = paged.totalPages;
        var cur = paged.number;
        var start = Math.max(0, cur - 2);
        var end = Math.min(total - 1, start + 4);
        for (var i = start; i <= end; i++) {
            (function (pg) {
                var btn = document.createElement('button');
                btn.className = 'page-btn' + (pg === cur ? ' active' : '');
                btn.textContent = pg + 1;
                btn.addEventListener('click', function () { state.page = pg; loadLeads(); });
                pageNums.appendChild(btn);
            })(i);
        }
    }

    // ===== ESCAPE HTML =====
    function escHtml(str) {
        if (!str) return '';
        return String(str)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;')
            .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }

    document.addEventListener('DOMContentLoaded', init);

    // Public API for inline event handlers
    return { reload: loadLeads };
})();

// ===== STATUS MODAL (global) =====
function openStatusModal(leadId, currentStatus) {
    document.getElementById('statusLeadId').value = leadId;
    document.getElementById('newStatusSelect').value = currentStatus;
    document.getElementById('statusNote').value = '';
    document.getElementById('followUpDate').value = '';
    Modal.open('statusModal');
}

function submitStatusChange() {
    var leadId = document.getElementById('statusLeadId').value;
    var status = document.getElementById('newStatusSelect').value;
    var note = document.getElementById('statusNote').value;
    var followUp = document.getElementById('followUpDate').value;

    API.put((window.CONTEXT_PATH || '') + '/api/admin/leads/' + leadId + '/status', {
        status: status, note: note, followUpDate: followUp || null
    }).then(function () {
        Toast.success('Status updated successfully');
        Modal.close('statusModal');
        LeadsPage.reload();
    }).catch(function (err) {
        Toast.error('Failed: ' + err.message);
    });
}