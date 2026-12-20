/* =====================================================
   AXO-G CRM — Core JS
   ===================================================== */

/* ── API ── */
var API = (function () {
    function token() { return sessionStorage.getItem('crm_token') || ''; }
    function hdr() {
        var h = { 'Content-Type': 'application/json' };
        var t = token();
        if (t) h['Authorization'] = 'Bearer ' + t;
        return h;
    }
    function go(url, opts) {
        var finalUrl = url;
        if (url.startsWith('/') && window.CONTEXT_PATH && !url.startsWith(window.CONTEXT_PATH + '/')) {
            if (url !== window.CONTEXT_PATH) finalUrl = window.CONTEXT_PATH + url;
        }
        opts = opts || {};
        if (!opts.credentials) opts.credentials = 'same-origin';
        return fetch(finalUrl, opts).then(function (r) {
            return r.json().then(function (d) {
                if (!r.ok || !d.success) throw new Error(d.error || d.message || 'Error');
                return d;
            });
        });
    }
    return {
        get: function (u) { return go(u, { headers: hdr() }); },
        post: function (u, b) { return go(u, { method: 'POST', headers: hdr(), body: JSON.stringify(b) }); },
        put: function (u, b) { return go(u, { method: 'PUT', headers: hdr(), body: JSON.stringify(b) }); },
        del: function (u) { return go(u, { method: 'DELETE', headers: hdr() }); }
    };
})();

/* ── Toast ── */
var Toast = (function () {
    var el;
    function box() {
        if (!el) { el = document.createElement('div'); el.id = 'toasts'; document.body.appendChild(el); }
        return el;
    }
    function show(msg, cls, ms) {
        var t = document.createElement('div');
        t.className = 'toast ' + cls;
        t.textContent = msg;
        box().appendChild(t);
        setTimeout(function () {
            t.style.transition = 'opacity .3s';
            t.style.opacity = '0';
            setTimeout(function () { t.remove(); }, 300);
        }, ms || 3500);
    }
    return {
        ok: function (m) { show(m, 'toast-ok'); },
        err: function (m) { show(m, 'toast-err'); },
        warn: function (m) { show(m, 'toast-warn'); },
        info: function (m) { show(m, 'toast-info'); }
    };
})();

/* ── Modal ── */
var _lastPointerDownTarget = null;
var _lastPointerUpTarget = null;
document.addEventListener('mousedown', function (e) {
    _lastPointerDownTarget = e.target;
    _lastPointerUpTarget = null;
}, true);
document.addEventListener('mouseup', function (e) {
    _lastPointerUpTarget = e.target;
}, true);

function isTrueBackdropClick(e, backdropEl) {
    if (!e || !backdropEl || e.target !== backdropEl) return false;
    if (backdropEl.getAttribute && backdropEl.getAttribute('data-static-backdrop') === 'true') return false;
    if (_lastPointerDownTarget !== backdropEl) return false;
    if (_lastPointerUpTarget && _lastPointerUpTarget !== backdropEl) return false;
    if (window.getSelection && String(window.getSelection()).length > 0) return false;
    var active = document.activeElement;
    if (active && (active.tagName === 'INPUT' || active.tagName === 'TEXTAREA') &&
        typeof active.selectionStart === 'number' && typeof active.selectionEnd === 'number' &&
        active.selectionEnd > active.selectionStart) {
        return false;
    }
    return true;
}
window.isTrueBackdropClick = isTrueBackdropClick;

var Modal = {
    open: function (id) { var el = document.getElementById(id); if (el) el.classList.add('show'); },
    close: function (id) { var el = document.getElementById(id); if (el) el.classList.remove('show'); }
};
document.addEventListener('click', function (e) {
    if (e.target && e.target.classList && e.target.classList.contains('modal-bg')) {
        if (isTrueBackdropClick(e, e.target)) {
            e.target.classList.remove('show');
        }
    }
});

/* ── Debounce ── */
function debounce(fn, ms) {
    var t;
    return function () {
        clearTimeout(t);
        var a = arguments, ctx = this;
        t = setTimeout(function () { fn.apply(ctx, a); }, ms || 400);
    };
}

/* ── Helpers ── */
function parseDateValue(s) {
    if (!s) return null;
    if (s instanceof Date) return isNaN(s.getTime()) ? null : s;
    if (Array.isArray(s) && s.length >= 3) {
        var arrDate = new Date(s[0], (s[1] || 1) - 1, s[2] || 1, s[3] || 0, s[4] || 0, s[5] || 0);
        return isNaN(arrDate.getTime()) ? null : arrDate;
    }
    if (typeof s === 'number') {
        var numDate = new Date(s);
        return isNaN(numDate.getTime()) ? null : numDate;
    }
    var raw = String(s).trim();
    if (!raw) return null;
    // Normalize space-separated SQL datetime 'YYYY-MM-DD HH:mm:ss' to ISO-like form
    var normalized = raw.replace(/^(\d{4}-\d{2}-\d{2})\s+(\d{2}:\d{2})/, '$1T$2');
    var d = new Date(normalized);
    return isNaN(d.getTime()) ? null : d;
}
function fmtDate(s) {
    var d = parseDateValue(s);
    if (!d) return s ? String(s) : '—';
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}
function fmtDT(s) {
    var d = parseDateValue(s);
    if (!d) return s ? String(s) : '—';
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
        + ' ' + d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' });
}
function fmtChatDT(s) {
    var d = parseDateValue(s);
    if (!d) return s ? String(s) : '';
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
        + ', ' + d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit', hour12: true });
}
function maskMob(m) {
    if (!m) return '—';
    var u = window.CRM_USER;
    if (u && (u.role === 'ADMIN' || u.role === 'SUPER_ADMIN' || u.role === 'EMPLOYEE')) return m;
    if (m.length === 10) return m.substring(0, 2) + '******' + m.substring(8);
    return m;
}
function esc(s) {
    return s ? String(s)
        .replace(/&/g, '&amp;').replace(/</g, '&lt;')
        .replace(/>/g, '&gt;').replace(/"/g, '&quot;') : '';
}
function statusLabel(s) {
    return {
        URGENT: 'Urgent', MEDIUM: '1–2 Months', LONG_TERM: '3–12 Months',
        UNASSIGNED: 'Unassigned', ASSIGNED: 'Assigned', PENDING: 'Pending',
        NOT_INTERESTED: 'Not Interested', CANCELLED: 'Cancelled',
        POSTPONED: 'Postponed', WORK_STARTED: 'Work Started', SITE_FINAL: 'Site Final',
        INTERESTED: 'Interested'
    }[s] || s;
}
function setSelectOptionSafe(selectEl, val) {
    if (!selectEl) return;
    if (val == null || val === '' || val === 'null' || val === 'undefined') {
        var hasEmpty = Array.prototype.some.call(selectEl.options, function (o) { return o.value === ''; });
        if (hasEmpty) {
            selectEl.value = '';
        } else {
            selectEl.selectedIndex = -1;
        }
        return;
    }
    var target = String(val);
    var exists = Array.prototype.some.call(selectEl.options, function (o) { return o.value === target; });
    if (!exists) {
        var opt = document.createElement('option');
        opt.value = target;
        opt.textContent = statusLabel(target) || target;
        selectEl.appendChild(opt);
    }
    selectEl.value = target;
}
function rowCls(s) {
    return s === 'URGENT' ? 'tr-urgent' : s === 'MEDIUM' ? 'tr-medium' : '';
}
function badgeHtml(s) {
    return '<span class="badge b-' + s + '">' + statusLabel(s) + '</span>';
}

/* ── Sidebar submenu toggle ── */
document.addEventListener('click', function (e) {
    var toggle = e.target.closest('.sb-toggle');
    if (!toggle) return;

    var subId = toggle.getAttribute('data-sub');
    var sub = document.getElementById(subId);
    if (sub) {
        var isOpen = sub.classList.contains('open');
        sub.classList.toggle('open', !isOpen);
        toggle.classList.toggle('open', !isOpen);
    }
});
function setActiveNav(id) {
    var el = document.getElementById(id);
    if (el) el.classList.add('active');
}

// Load counts for sidebar badges
(function loadSidebarBadges() {
    var followUpBadge = document.getElementById('sb-reminders-count');
    var workTrackingBadge = document.getElementById('sb-worktracking-count');
    var matchingBadge = document.getElementById('sb-matching-count');

    API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/counts').then(function (r) {
        var c = r.data;

        // Smart Matching count (Unassigned, Expired, Recalled)
        var mCount = (c.ASSIGN_UNASSIGNED || 0) + (c.ASSIGN_EXPIRED || 0) + (c.ASSIGN_RECALLED || 0);
        if (matchingBadge) {
            if (mCount > 0) {
                matchingBadge.textContent = mCount;
                matchingBadge.style.display = 'inline';
            } else {
                matchingBadge.style.display = 'none';
            }
        }

        // Follow-ups (today)
        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/follow-ups?date=' + new Date().toISOString().split('T')[0]).then(function (fr) {
            if (fr.data && fr.data.length > 0) {
                followUpBadge.textContent = fr.data.length;
                followUpBadge.style.display = 'inline';
            }
        });

        // Contractor Stats (Pending Today)
        var pendingContractorsBadge = document.getElementById('sb-pending-contractors-count');
        if (pendingContractorsBadge) {
            API.get((window.CONTEXT_PATH || '') + '/api/admin/contractors/stats').then(function(cr) {
                if (cr.data && cr.data.pendingToday > 0) {
                    pendingContractorsBadge.textContent = cr.data.pendingToday;
                    pendingContractorsBadge.style.display = 'inline';
                }
            });
        }

        // Work Tracking (Current Month MM/YYYY) — lightweight count endpoint
        var now = new Date();
        var currentMonth = String(now.getMonth() + 1).padStart(2, '0') + '/' + now.getFullYear();
        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/work-tracking/count?date=' + currentMonth).then(function (wr) {
            var cnt = Number(wr && wr.data != null ? wr.data : 0);
            if (cnt > 0) {
                workTrackingBadge.textContent = cnt;
                workTrackingBadge.style.display = 'inline';
            } else {
                workTrackingBadge.style.display = 'none';
            }
        });
    }).catch(function () { });
})();

// Global permission check
(function checkPermissions() {
    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
        var u = r.data;
        window.CRM_USER = u; // Store globally
        if (u.role !== 'SUPER_ADMIN') {
            ['nav-employees', 'nav-employees-perf', 'nav-audit'].forEach(function (id) {
                var el = document.getElementById(id);
                if (el) el.style.display = 'none';
            });
        }
        var userEl = document.getElementById('sb-username');
        if (userEl) userEl.textContent = u.name;
    }).catch(function () { });
})();

/* ── Packages Caching ── */
function getPackages(state, district, callback) {
    var key = 'pkgs_' + state + '_' + district;
    var cached = sessionStorage.getItem(key);
    if (cached) {
        callback(JSON.parse(cached));
        return;
    }

    var q = '?state=' + encodeURIComponent(state) + '&district=' + encodeURIComponent(district);
    API.get('/api/admin/packages' + q).then(function (r) {
        var data = r.data || [];
        sessionStorage.setItem(key, JSON.stringify(data));
        callback(data);
    }).catch(function (e) {
        Toast.err('Failed to load packages: ' + e.message);
        callback([]);
    });
}

/* ── Universal Header Search ── */
(function initUniversalSearch() {
    var searchInput = document.getElementById('universalSearchInput');
    var resultsDiv = document.getElementById('universalSearchResults');
    if (!searchInput || !resultsDiv) return;

    function performSearch(query) {
        if (!query) {
            resultsDiv.innerHTML = '';
            resultsDiv.classList.remove('show');
            return;
        }

        resultsDiv.innerHTML = '<div class="search-loading-spinner"><div class="search-spinner"></div>Searching...</div>';
        resultsDiv.classList.add('show');

        var contextPath = window.CONTEXT_PATH || '';

        Promise.all([
            API.get(contextPath + '/api/admin/leads?search=' + encodeURIComponent(query) + '&size=5').catch(function () { return { data: { content: [] } }; }),
            API.get(contextPath + '/api/admin/contractors?search=' + encodeURIComponent(query) + '&size=5').catch(function () { return { data: { content: [] } }; })
        ]).then(function (responses) {
            if (searchInput.value.trim().toLowerCase() !== query.toLowerCase()) return;

            var leads = responses[0].data.content || [];
            var contractors = responses[1].data.content || [];

            if (leads.length === 0 && contractors.length === 0) {
                resultsDiv.innerHTML = '<div class="search-result-empty">No results found for "' + esc(query) + '"</div>';
                return;
            }

            var html = '';

            if (leads.length > 0) {
                html += '<div class="search-group-title">Leads</div>';
                leads.forEach(function (l) {
                    var initials = (l.customerName || 'L').charAt(0).toUpperCase();
                    var meta = (l.mobile ? maskMob(l.mobile) : '—') + ' • ' + (l.district || '—');
                    html += '<div class="search-result-item" data-url="' + contextPath + '/admin/leads/' + l.id + '">' +
                        '  <div class="avatar">' + initials + '</div>' +
                        '  <div class="info">' +
                        '    <div class="name">' + esc(l.customerName) + '</div>' +
                        '    <div class="meta">' + esc(meta) + '</div>' +
                        '  </div>' +
                        '</div>';
                });
            }

            if (contractors.length > 0) {
                html += '<div class="search-group-title">Contractors</div>';
                contractors.forEach(function (c) {
                    var initials = (c.contractorName || 'C').charAt(0).toUpperCase();
                    var meta = (c.mobile ? maskMob(c.mobile) : '—') + ' • ' + (c.firmName || '—');
                    html += '<div class="search-result-item" data-url="' + contextPath + '/admin/contractors/' + c.id + '">' +
                        '  <div class="avatar" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)">' + initials + '</div>' +
                        '  <div class="info">' +
                        '    <div class="name">' + esc(c.contractorName) + '</div>' +
                        '    <div class="meta">' + esc(meta) + '</div>' +
                        '  </div>' +
                        '</div>';
                });
            }

            resultsDiv.innerHTML = html;
        }).catch(function (err) {
            resultsDiv.innerHTML = '<div class="search-result-empty">Search failed: ' + esc(err.message) + '</div>';
        });
    }

    var debouncedSearch = debounce(function () {
        performSearch(searchInput.value.trim());
    }, 300);

    searchInput.addEventListener('input', debouncedSearch);

    document.addEventListener('click', function (e) {
        if (!searchInput.contains(e.target) && !resultsDiv.contains(e.target)) {
            resultsDiv.classList.remove('show');
        }
    });

    searchInput.addEventListener('focus', function () {
        if (searchInput.value.trim()) {
            resultsDiv.classList.add('show');
        }
    });

    function isDetailUrl(url) {
        if (!url) return false;
        var cleanUrl = url.split('?')[0].split('#')[0];
        var segments = cleanUrl.split('/').filter(Boolean);
        var lastSegment = segments[segments.length - 1];
        return segments.includes('admin') && 
               (segments.includes('contractors') || segments.includes('leads') || segments.includes('employees')) && 
               /^\d+$/.test(lastSegment);
    }

    resultsDiv.addEventListener('click', function (e) {
        var item = e.target.closest('.search-result-item');
        if (item) {
            var url = item.getAttribute('data-url');
            if (url) {
                if (isDetailUrl(url)) {
                    resultsDiv.classList.remove('show');
                    DetailPopup.open(url);
                } else {
                    window.location.href = url;
                }
            }
        }
    });

    searchInput.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            var firstItem = resultsDiv.querySelector('.search-result-item');
            if (firstItem) {
                var url = firstItem.getAttribute('data-url');
                if (url) {
                    if (isDetailUrl(url)) {
                        resultsDiv.classList.remove('show');
                        DetailPopup.open(url);
                    } else {
                        window.location.href = url;
                    }
                }
            }
        }
    });
})();

/* ── Global Detail Popup Manager ── */
var DetailPopup = (function () {
    var modalEl = null;
    var iframeEl = null;
    var initialized = false;
    var lastOpenedId = null;
    var lastOpenedType = null;

    function init() {
        if (initialized) return;
        initialized = true;

        modalEl = document.createElement('div');
        modalEl.id = 'global-detail-popup';
        modalEl.className = 'global-popup-modal';
        modalEl.innerHTML = 
            '<div class="global-popup-content">' +
            '  <div class="global-popup-header">' +
            '    <h3 class="global-popup-title" id="global-popup-title-text">Details</h3>' +
            '    <button type="button" class="global-popup-close-btn" onclick="DetailPopup.close()" title="Close" aria-label="Close">&times;</button>' +
            '  </div>' +
            '  <div class="global-popup-body">' +
            '    <div class="global-popup-spinner">' +
            '      <div class="search-spinner"></div> Loading details...' +
            '    </div>' +
            '    <iframe id="global-popup-iframe" style="display:none;" frameborder="0"></iframe>' +
            '  </div>' +
            '</div>';

        document.body.appendChild(modalEl);
        iframeEl = document.getElementById('global-popup-iframe');

        modalEl.addEventListener('click', function (e) {
            if (isTrueBackdropClick(e, modalEl)) close();
        });
    }

    function resolveNextLeadTargetId(prevIds, assignedId, currentIds) {
        var cur = Array.isArray(currentIds) ? currentIds.map(String) : [];
        if (cur.length === 0) return null;
        var prev = Array.isArray(prevIds) ? prevIds.map(String) : [];
        var target = assignedId != null ? String(assignedId) : '';
        var idx = target ? prev.indexOf(target) : -1;
        if (idx >= 0) {
            for (var i = idx + 1; i < prev.length; i++) {
                if (cur.indexOf(prev[i]) !== -1) {
                    return prev[i];
                }
            }
            if (idx < cur.length) {
                return cur[idx];
            }
        }
        var curIdx = target ? cur.indexOf(target) : -1;
        if (curIdx >= 0 && curIdx + 1 < cur.length) {
            return cur[curIdx + 1];
        }
        if (curIdx >= 0) {
            return cur[curIdx];
        }
        return cur[cur.length - 1];
    }
    window.resolveNextLeadTargetId = resolveNextLeadTargetId;

    function findRowByIdAndType(id, type) {
        if (!id || !type) return null;
        var searchType = type.toLowerCase();
        if (searchType === 'leads') {
            var leadRow = document.getElementById('lead-row-' + id) || document.getElementById('matching-lead-row-' + id);
            if (leadRow) return leadRow;
        }
        var rows = document.querySelectorAll('.tr-click');
        var idBoundaryRe = new RegExp('(?:^|\\D)' + String(id).replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '(?:\\D|$)');
        for (var i = 0; i < rows.length; i++) {
            var onclickStr = rows[i].getAttribute('onclick');
            if (onclickStr && idBoundaryRe.test(onclickStr)) {
                var cleanOnClick = onclickStr.toLowerCase();
                if (cleanOnClick.includes('/' + searchType + '/') ||
                    (searchType === 'leads' && (cleanOnClick.includes('/leads/') || cleanOnClick.includes('gotodetail('))) ||
                    (searchType === 'contractors' && (cleanOnClick.includes('/contractors/') || cleanOnClick.includes('gotodetail('))) ||
                    (searchType === 'employees' && cleanOnClick.includes('/employees/'))) {
                    return rows[i];
                }
            }
        }
        return null;
    }

    function open(url) {
        init();
        var spinner = modalEl.querySelector('.global-popup-spinner');
        spinner.style.display = 'flex';
        iframeEl.style.display = 'none';
        iframeEl.src = 'about:blank';

        var titleText = "Details";
        var cleanUrl = url.split('?')[0].split('#')[0];
        
        // Extract ID and Type for highlighting upon close
        lastOpenedId = null;
        lastOpenedType = null;
        var segments = cleanUrl.split('/').filter(Boolean);
        var lastSegment = segments[segments.length - 1];
        if (segments.includes('admin') && /^\d+$/.test(lastSegment)) {
            lastOpenedId = lastSegment;
            var idx = segments.indexOf(lastSegment);
            if (idx > 0) {
                lastOpenedType = segments[idx - 1]; // e.g. "contractors", "leads", "employees"
            }
        }

        if (cleanUrl.includes('/admin/contractors/')) titleText = "Contractor Details";
        else if (cleanUrl.includes('/admin/leads/')) titleText = "Lead Details";
        else if (cleanUrl.includes('/admin/employees/')) titleText = "Employee Details";
        
        document.getElementById('global-popup-title-text').textContent = titleText;
        modalEl.classList.add('show');
        document.body.style.overflow = 'hidden';

        var sep = url.includes('?') ? '&' : '?';
        iframeEl.src = url + sep + 'embed=true';

        iframeEl.onload = function () {
            spinner.style.display = 'none';
            try {
                var iframeLoc = iframeEl.contentWindow.location;
                var pathname = iframeLoc.pathname;
                // If child iframe has navigated back to a list view page, automatically close the modal.
                if (pathname.endsWith('/admin/contractors') || pathname.endsWith('/admin/leads') || pathname.endsWith('/admin/employees')) {
                    close();
                    return;
                }
            } catch (err) {
                // Ignore cross-origin error in local environment
            }
            iframeEl.style.display = 'block';
        };
    }

    function close() {
        if (!modalEl) return;
        modalEl.classList.remove('show');
        document.body.style.overflow = '';
        iframeEl.src = 'about:blank';

        var closedType = lastOpenedType;
        var closedId = lastOpenedId;
        var assignedId = null;
        var prevLeadIds = [];
        try {
            assignedId = sessionStorage.getItem('leads_last_assigned_id');
            if (closedType === 'leads' && closedId && assignedId === String(closedId)) {
                sessionStorage.removeItem('leads_last_assigned_id');
                if (Array.isArray(window.activeLeads)) {
                    prevLeadIds = window.activeLeads.map(function (l) { return String(l.id); });
                } else if (Array.isArray(window.lastLoadedLeads)) {
                    prevLeadIds = window.lastLoadedLeads.map(function (l) { return String(l.id); });
                }
            } else {
                assignedId = null;
            }
        } catch (err) {}

        // Refresh parent page data lists dynamically without resetting scroll where supported
        var refreshPromises = [];
        try {
            if (typeof window.searchContractors === 'function') window.searchContractors();
            if (typeof window.searchLeads === 'function') window.searchLeads();
            if (typeof window.loadTracking === 'function') window.loadTracking();
            if (typeof window.loadWorkTracking === 'function') window.loadWorkTracking();
            if (typeof window.loadFollowups === 'function') window.loadFollowups();
            if (typeof window.refreshFollowUps === 'function') window.refreshFollowUps();
            if (typeof window.loadEmployees === 'function') window.loadEmployees();
            if (typeof window.loadContractors === 'function') window.loadContractors();
            if (typeof window.loadLeads === 'function') window.loadLeads(null, { preserveTable: true });
            if (typeof window.loadLeadQueue === 'function') window.loadLeadQueue(null, { preserveTable: true });
        } catch (err2) {}

        // Highlight and scroll to next lead (if assigned) or reopened row after lists re-render
        if (closedId && closedType) {
            var attempts = 0;
            var maxAttempts = 40; // up to 2 seconds
            var interval = setInterval(function () {
                var targetId = closedId;
                if (assignedId && prevLeadIds.length > 0) {
                    var currentIds = [];
                    if (Array.isArray(window.activeLeads)) {
                        currentIds = window.activeLeads.map(function (l) { return String(l.id); });
                    } else if (Array.isArray(window.lastLoadedLeads)) {
                        currentIds = window.lastLoadedLeads.map(function (l) { return String(l.id); });
                    }
                    var nextId = resolveNextLeadTargetId(prevLeadIds, assignedId, currentIds);
                    if (nextId) targetId = nextId;
                }
                var row = findRowByIdAndType(targetId, closedType);
                if (row) {
                    clearInterval(interval);
                    row.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    row.classList.remove('row-flash');
                    void row.offsetWidth; // trigger reflow to restart animation
                    row.classList.add('row-flash');
                    // Remove the class after the animation completes
                    setTimeout(function () {
                        row.classList.remove('row-flash');
                    }, 5100);
                }
                attempts++;
                if (attempts >= maxAttempts) {
                    clearInterval(interval);
                }
            }, 50);
        }
    }

    return { open: open, close: close };
})();

// Intercept clicks globally in capture phase to open popup
document.addEventListener('DOMContentLoaded', function () {
    // Parent page click interceptors
    document.addEventListener('click', function (e) {
        // Ignore clicks that originated from a drag inside a form input/textarea or with active text selection
        if (_lastPointerDownTarget && (_lastPointerDownTarget.tagName === 'INPUT' || _lastPointerDownTarget.tagName === 'TEXTAREA') && _lastPointerDownTarget !== e.target) {
            return;
        }
        if (window.getSelection && String(window.getSelection()).length > 0) {
            return;
        }
        // 1. Row click interceptor
        var tr = e.target.closest('.tr-click');
        if (tr && !e.target.closest('button') && !e.target.closest('a') && !e.target.closest('input')) {
            var onclickStr = tr.getAttribute('onclick');
            if (onclickStr && (onclickStr.includes('/admin/contractors/') || onclickStr.includes('/admin/leads/') || onclickStr.includes('/admin/employees/'))) {
                var match = onclickStr.match(/(?:location\.href\s*=\s*|go\()\s*['"]([^'"]+)['"]/);
                if (match && match[1]) {
                    e.stopPropagation();
                    e.preventDefault();
                    DetailPopup.open(match[1]);
                    return;
                }
            }
        }

        // 2. Anchor click interceptor
        var a = e.target.closest('a');
        if (a && a.href && !a.getAttribute('target')) {
            var href = a.href;
            if (href.includes('/admin/contractors/') || href.includes('/admin/leads/') || href.includes('/admin/employees/')) {
                var path = new URL(href, window.location.origin).pathname;
                var segments = path.split('/').filter(Boolean);
                var lastSegment = segments[segments.length - 1];
                if (segments.includes('admin') && /^\d+$/.test(lastSegment)) {
                    e.preventDefault();
                    e.stopPropagation();
                    DetailPopup.open(href);
                }
            }
        }
    }, true); // Capture phase is critical!
});

// Interceptor inside the child iframe to handle links
if (window.self !== window.top) {
    document.addEventListener('DOMContentLoaded', function () {
        document.addEventListener('click', function (e) {
            if (_lastPointerDownTarget && (_lastPointerDownTarget.tagName === 'INPUT' || _lastPointerDownTarget.tagName === 'TEXTAREA') && _lastPointerDownTarget !== e.target) {
                return;
            }
            if (window.getSelection && String(window.getSelection()).length > 0) {
                return;
            }
            var a = e.target.closest('a');
            if (a && a.href && !a.getAttribute('target')) {
                var url = new URL(a.href);
                var pathname = url.pathname;
                // If back to list, close modal
                if (pathname.endsWith('/admin/contractors') || pathname.endsWith('/admin/leads') || pathname.endsWith('/admin/employees')) {
                    e.preventDefault();
                    if (window.parent && window.parent.DetailPopup) {
                        window.parent.DetailPopup.close();
                    }
                } else {
                    // If to another detail page, tell parent to open it
                    var segments = pathname.split('/').filter(Boolean);
                    var lastSegment = segments[segments.length - 1];
                    if (segments.includes('admin') && /^\d+$/.test(lastSegment)) {
                        e.preventDefault();
                        if (window.parent && window.parent.DetailPopup) {
                            window.parent.DetailPopup.open(a.href);
                        } else {
                            window.location.href = a.href;
                        }
                    }
                }
            }
        });
    });
}

// Global Enter-to-Tab Navigation
document.addEventListener('keydown', function(e) {
    if (e.key === 'Enter') {
        var target = e.target;
        if (target.id === 'notifSearchInput' || target.id === 'universalSearchInput' || target.classList.contains('pg-jump-input')) return;
        // Only apply to input fields (except buttons) and selects
        if (target.tagName === 'INPUT' || target.tagName === 'SELECT') {
            e.preventDefault();
            
            // Find the closest container (form, modal, or fallback to document)
            var container = target.closest('.modal') || target.closest('form') || document;
            
            // Collect all focusable elements inside the container
            var focusables = Array.from(container.querySelectorAll('input:not([type="hidden"]):not([disabled]):not([readonly]), select:not([disabled]), textarea:not([disabled]), button:not([disabled])'));
            
            // Filter visible elements only
            focusables = focusables.filter(function(el) {
                return el.offsetWidth > 0 && el.offsetHeight > 0;
            });

            var index = focusables.indexOf(target);
            if (index > -1) {
                var next = focusables[index + 1];
                if (next) {
                    if (next.tagName === 'BUTTON') {
                        // We reached the buttons. Look for a primary/success button to submit.
                        var submitBtn = focusables.slice(index + 1).find(function(el) {
                            return el.tagName === 'BUTTON' && (el.classList.contains('btn-primary') || el.classList.contains('btn-success'));
                        });
                        
                        if (submitBtn) {
                            submitBtn.click();
                        } else {
                            next.focus();
                        }
                    } else {
                        next.focus();
                    }
                } else {
                    // Reached the end, check for a submit button in the container just in case
                    var submitBtn = container.querySelector('button.btn-primary, button.btn-success');
                    if (submitBtn && submitBtn.offsetWidth > 0) {
                        submitBtn.click();
                    }
                }
            }
        }
    }
});

/* ── Real-time Notifications ── */
(function initNotifications() {
    var knownMessageIds = new Set();
    var bellIcon = document.getElementById('topbarBellIcon');
    var notifBadge = document.getElementById('notifBadge');
    var notifDropdown = document.getElementById('notifDropdown');
    var notifList = document.getElementById('notifList');
    var notifCountText = document.getElementById('notifCountText');
    var contextPath = window.CONTEXT_PATH || '';

    if (!bellIcon || !notifDropdown) return;

    // Toggle dropdown
    bellIcon.addEventListener('click', function(e) {
        // Toggle only if clicked on the bell itself, not inside the dropdown
        if (!notifDropdown.contains(e.target)) {
            var isShowing = notifDropdown.style.display === 'block';
            notifDropdown.style.display = isShowing ? 'none' : 'block';
        }
    });

    // Close when clicking outside
    document.addEventListener('click', function(e) {
        if (!bellIcon.contains(e.target) && !notifDropdown.contains(e.target)) {
            notifDropdown.style.display = 'none';
        }
    });

    function formatTimeAgo(dateString) {
        var date = parseDateValue(dateString);
        if (!date) return '';
        var seconds = Math.max(0, Math.floor((new Date() - date) / 1000));
        var interval = seconds / 31536000;
        if (interval > 1) return Math.floor(interval) + " years ago";
        interval = seconds / 2592000;
        if (interval > 1) return Math.floor(interval) + " months ago";
        interval = seconds / 86400;
        if (interval > 1) return Math.floor(interval) + " days ago";
        interval = seconds / 3600;
        if (interval > 1) return Math.floor(interval) + " hours ago";
        interval = seconds / 60;
        if (interval > 1) return Math.floor(interval) + " minutes ago";
        return Math.floor(seconds) + " seconds ago";
    }

    function fetchNotifications() {
        API.get(contextPath + '/admin/notifications/messages/unread').then(function(r) {
            var messages = r.data || [];
            
            // Update badge
            if (messages.length > 0) {
                notifBadge.textContent = messages.length;
                notifBadge.style.display = 'block';
                notifCountText.textContent = messages.length + ' unread';
            } else {
                notifBadge.style.display = 'none';
                notifCountText.textContent = '0 unread';
            }

            // Update dropdown UI
            if (messages.length === 0) {
                notifList.innerHTML = '<div style="padding: 16px; text-align: center; color: #94a3b8; font-size: 14px;">No new messages</div>';
            } else {
                var html = '';
                var newCount = 0;
                messages.forEach(function(m) {
                    if (!knownMessageIds.has(m.id)) {
                        knownMessageIds.add(m.id);
                        newCount++;
                        if (newCount === 1) { // Only show toast for one to prevent spam
                            Toast.info('New message from ' + (m.contractorName || 'Contractor'));
                        }
                    }

                    var initials = (m.contractorName || 'C').charAt(0).toUpperCase();
                    var exactDT = fmtChatDT(m.createdAt);
                    var timeStr = formatTimeAgo(m.createdAt);
                    var stampHtml = exactDT
                        ? (esc(exactDT) + (timeStr ? ' &middot; ' + esc(timeStr) : ''))
                        : esc(timeStr);
                    
                    var districtStr = m.district ? m.district : 'Unknown';
                    var stateStr = m.state ? m.state : 'Unknown';
                    var locationStr = districtStr + ', ' + stateStr;
                    var cName = m.contractorName || 'Contractor';
                    var custName = m.customerName || 'Unknown';
                    var cId = m.contractorId || '';
                    var aId = m.assignmentId || '';

                    html += '<div class="notif-item" data-id="' + m.id + '" data-lead-id="' + m.leadId + '" data-assignment-id="' + aId + '" data-contractor-id="' + cId + '" data-contractor-name="' + esc(cName).toLowerCase() + '" data-customer-name="' + esc(custName).toLowerCase() + '" style="padding: 12px 16px; border-bottom: 1px solid #f1f5f9; cursor: pointer; display: flex; gap: 12px; transition: background 0.2s;">' +
                            '  <div style="width: 32px; height: 32px; border-radius: 50%; background: #e0e7ff; color: #4f46e5; display: flex; align-items: center; justify-content: center; font-weight: 600; flex-shrink: 0;">' + initials + '</div>' +
                            '  <div style="flex: 1; min-width: 0;">' +
                            '    <div style="font-size: 13px; font-weight: 600; color: #1e293b; margin-bottom: 2px;">' + esc(cName) + ' <span style="font-weight: 400; color: #64748b;">(' + esc(locationStr) + ')</span></div>' +
                            '    <div style="font-size: 12px; color: #64748b; margin-bottom: 2px;">Lead #' + m.leadId + ' <span style="font-weight: 400;">(' + esc(custName) + ')</span></div>' +
                            '    <div style="font-size: 13px; color: #475569; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-bottom: 4px;">' + esc(m.message) + '</div>' +
                            '    <div style="font-size: 11px; color: #94a3b8;">' + stampHtml + '</div>' +
                            '  </div>' +
                            '</div>';
                });
                notifList.innerHTML = html;
            }
        }).catch(function(e) {
            console.error("Failed to fetch notifications", e);
        });
    }

    // Handle clicks on notification items
    notifList.addEventListener('click', function(e) {
        var item = e.target.closest('.notif-item');
        if (!item) return;

        var messageId = item.getAttribute('data-id');
        var leadId = item.getAttribute('data-lead-id');
        var assignmentId = item.getAttribute('data-assignment-id');
        var contractorId = item.getAttribute('data-contractor-id');

        // Mark as read
        API.put(contextPath + '/admin/notifications/messages/' + messageId + '/status', { status: 'READ' })
            .then(function() {
                // Remove from known set to re-trigger if it comes back for some reason (it shouldn't)
                knownMessageIds.delete(parseInt(messageId));
                // Refetch immediately
                fetchNotifications();
                // Close dropdown
                notifDropdown.style.display = 'none';
                
                // Go to contractor profile and open chat
                if (contractorId && assignmentId) {
                    window.location.href = contextPath + '/admin/contractors/' + contractorId + '?openChatAssignmentId=' + assignmentId + '&openChatLeadId=' + leadId;
                } else if (contractorId) {
                    window.location.href = contextPath + '/admin/contractors/' + contractorId;
                } else {
                    // Fallback to lead detail if contractorId is missing
                    DetailPopup.open(contextPath + '/admin/leads/' + leadId);
                }
            }).catch(function(err) {
                Toast.err("Could not open message: " + err.message);
            });
    });

    // Initial fetch
    setTimeout(fetchNotifications, 2000); // slight delay to allow auth
    
    // Poll every 30 seconds
    setInterval(fetchNotifications, 30000);

    // Search filter for notifications
    var notifSearchInput = document.getElementById('notifSearchInput');
    if (notifSearchInput) {
        notifSearchInput.addEventListener('input', function(e) {
            var query = e.target.value.toLowerCase().trim();
            var items = notifList.querySelectorAll('.notif-item');
            items.forEach(function(item) {
                var leadId = item.getAttribute('data-lead-id') || '';
                var cName = item.getAttribute('data-contractor-name') || '';
                var custName = item.getAttribute('data-customer-name') || '';
                
                if (leadId.includes(query) || cName.includes(query) || custName.includes(query)) {
                    item.style.display = 'flex';
                } else {
                    item.style.display = 'none';
                }
            });
        });
    }
})();

/* ── Smart Pagination with Direct Page Number Search ── */
function renderSmartPagination(p, onPageChange, opts) {
    opts = opts || {};
    var bar = document.getElementById(opts.barId || 'pg-bar');
    if (!bar) return;
    if (!p || !p.totalElements) {
        bar.style.display = 'none';
        return;
    }
    bar.style.display = 'flex';

    var totalPages = Math.max(1, p.totalPages || 1);
    var cur = p.number || 0;
    var size = p.size || 20;
    var from = cur * size + 1;
    var to = Math.min(from + size - 1, p.totalElements);

    var infoEl = document.getElementById(opts.infoId || 'pg-info');
    if (infoEl) {
        infoEl.innerHTML = 'Showing ' + from + '–' + to + ' of ' + p.totalElements +
            ' <span class="muted" style="margin-left:6px;">(Page <strong>' + (cur + 1) + '</strong> of ' + totalPages + ')</span>';
    }

    var prevBtn = document.getElementById(opts.prevId || 'pg-prev');
    var nextBtn = document.getElementById(opts.nextId || 'pg-next');
    if (prevBtn) {
        prevBtn.disabled = !!p.first || cur <= 0;
        prevBtn.onclick = function () { if (cur > 0) onPageChange(cur - 1); };
    }
    if (nextBtn) {
        nextBtn.disabled = !!p.last || cur >= totalPages - 1;
        nextBtn.onclick = function () { if (cur < totalPages - 1) onPageChange(cur + 1); };
    }

    var nums = document.getElementById(opts.numsId || 'pg-nums');
    if (nums) {
        nums.innerHTML = '';
        var s = Math.max(0, cur - 2);
        var e = Math.min(totalPages - 1, s + 4);
        if (e - s < 4) {
            s = Math.max(0, e - 4);
        }

        function appendPageBtn(pg) {
            var b = document.createElement('button');
            b.type = 'button';
            b.className = 'pg-btn' + (pg === cur ? ' on' : '');
            b.textContent = pg + 1;
            b.addEventListener('click', function () {
                if (pg !== cur) onPageChange(pg);
            });
            nums.appendChild(b);
        }

        function appendEllipsis() {
            var span = document.createElement('span');
            span.className = 'pg-ellipsis';
            span.textContent = '...';
            nums.appendChild(span);
        }

        if (s > 0) {
            appendPageBtn(0);
            if (s > 1) appendEllipsis();
        }
        for (var i = s; i <= e; i++) {
            appendPageBtn(i);
        }
        if (e < totalPages - 1) {
            if (e < totalPages - 2) appendEllipsis();
            appendPageBtn(totalPages - 1);
        }
    }

    var jumpWrap = bar.querySelector('.pg-jump');
    if (!jumpWrap) {
        jumpWrap = document.createElement('div');
        jumpWrap.className = 'pg-jump';
        jumpWrap.innerHTML =
            '<span class="pg-jump-lbl">Go to page:</span>' +
            '<input type="number" class="pg-jump-input" min="1" placeholder="Page #" aria-label="Go to page number">' +
            '<button type="button" class="pg-jump-btn">Go</button>';
        bar.appendChild(jumpWrap);
    }
    jumpWrap.style.display = 'inline-flex';

    var inputEl = jumpWrap.querySelector('.pg-jump-input');
    var goBtn = jumpWrap.querySelector('.pg-jump-btn');
    inputEl.max = totalPages;
    inputEl.placeholder = totalPages > 1 ? ('1–' + totalPages) : '1';
    inputEl.title = 'Enter page number (1 to ' + totalPages + ')';

    function doJump() {
        var raw = (inputEl.value || '').trim();
        var targetPage = parseInt(raw, 10);
        if (!raw || isNaN(targetPage) || targetPage < 1 || targetPage > totalPages) {
            Toast.warn('Enter a page number between 1 and ' + totalPages);
            inputEl.focus();
            inputEl.select();
            return;
        }
        inputEl.value = '';
        if (targetPage - 1 !== cur) {
            onPageChange(targetPage - 1);
        }
    }

    inputEl.onkeydown = function (e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            e.stopPropagation();
            doJump();
        }
    };
    goBtn.onclick = doJump;
}

/* ── Smart Back Navigation State Helper for Lead Pages ── */
var LeadNav = (function () {
    function saveReturnContext(url, label) {
        try {
            if (url) sessionStorage.setItem('leads_return_url', url);
            if (label) sessionStorage.setItem('leads_return_label', label);
        } catch (e) {}
    }

    function clearLeadListState() {
        try {
            sessionStorage.removeItem('leads_state');
            sessionStorage.removeItem('leads_scroll');
            sessionStorage.removeItem('leads_last_lead_id');
            sessionStorage.removeItem('leads_last_url');
            sessionStorage.removeItem('leads_return_url');
            sessionStorage.removeItem('leads_return_label');
        } catch (e) {}
    }

    function clearMatchingState() {
        try {
            sessionStorage.removeItem('matching_state');
            sessionStorage.removeItem('matching_scroll');
            sessionStorage.removeItem('matching_last_lead_id');
            sessionStorage.removeItem('leads_return_url');
            sessionStorage.removeItem('leads_return_label');
        } catch (e) {}
    }

    return {
        saveReturnContext: saveReturnContext,
        clearLeadListState: clearLeadListState,
        clearMatchingState: clearMatchingState
    };
})();

/* ── Assigned / Matched Contractor Inactive Status Display Helpers ── */
function resolveContractorInactiveReason(item, fallbackAssignment) {
    if (item && item.contractorStatusReason) return item.contractorStatusReason;
    if (fallbackAssignment && fallbackAssignment.contractorStatusReason) return fallbackAssignment.contractorStatusReason;
    var st = (item && item.contractorStatus) || (fallbackAssignment && fallbackAssignment.contractorStatus) || '';
    if (st === 'SUBSCRIPTION_EXPIRED') return 'Pack Expired';
    if (st === 'BLOCKED') return 'Banned';
    if (st === 'DEACTIVATED') return 'Deactive';
    if (st === 'NOT_REGISTERED') return 'Not Registered';
    if (st === 'PENDING_APPROVAL') return 'Pending Approval';
    return '';
}

function formatContractorDisplayText(name, inactiveReason) {
    var base = name || 'Unknown';
    return inactiveReason ? (base + ' [' + inactiveReason + ']') : base;
}

function renderNewContractorTagHtml(item, fallbackAssignment) {
    var inactiveReason = resolveContractorInactiveReason(item, fallbackAssignment);
    if (inactiveReason) return '';
    var isNew = !!(
        (item && item.isNewContractor === true) ||
        (fallbackAssignment && fallbackAssignment.isNewContractor === true)
    );
    if (!isNew) return '';
    return '<span class="badge-new-contractor" style="display:inline-flex;align-items:center;background:#16a34a;color:#ffffff;border:1px solid #15803d;font-size:9.5px;font-weight:700;padding:1px 6px;border-radius:999px;line-height:1.2;flex-shrink:0;" title="Registered within last 1 month">New</span>';
}

function renderOtherDistrictTagHtml(item) {
    if (!item || !item.otherDistrict) return '';
    var distName = item.contractorDistrict || item.district || '';
    var label = distName ? ('Other District (' + esc(distName) + ')') : 'Other District';
    return '<span class="badge-other-district" style="display:inline-flex;align-items:center;background:#fef3c7;color:#92400e;border:1px solid #f59e0b;font-size:9.5px;font-weight:700;padding:1px 6px;border-radius:999px;line-height:1.2;flex-shrink:0;" title="Contractor belongs to another district">' + label + '</span>';
}

function matchesContractorSearchQuery(c, query) {
    if (!query) return true;
    return (c.contractorName && c.contractorName.toLowerCase().includes(query)) ||
           (c.firmName && c.firmName.toLowerCase().includes(query)) ||
           (c.packageName && c.packageName.toLowerCase().includes(query)) ||
           (c.district && c.district.toLowerCase().includes(query)) ||
           (c.otherDistrict && 'other district'.includes(query)) ||
           (c.matchScore && c.matchScore.toString().includes(query)) ||
           (c.grade && c.grade.toString().includes(query));
}

/* ── Work Month/Year Standardization & Dropdown Picker Helpers ── */
function parseWorkMonthYearStr(raw) {
    if (!raw) return null;
    var clean = String(raw).replace(/[\u00A0\u200B\uFEFF]/g, ' ').trim();
    if (!clean) return null;

    function expandYr(tok) {
        var n = parseInt(tok, 10);
        if (String(tok).length === 2) return n >= 80 ? (1900 + n) : (2000 + n);
        return n;
    }
    function validYM(m, y) {
        if (isNaN(m) || isNaN(y) || m < 1 || m > 12 || y < 1980 || y > 2099) return null;
        return { month: m, year: y };
    }

    // MM/YYYY, M/YYYY, MM/YY, M/YY, -, ., \, comma, space
    var match = clean.match(/^(\d{1,2})\s*[/\-.,\\\s]\s*(\d{2}|\d{4})$/);
    if (match) return validYM(parseInt(match[1], 10), expandYr(match[2]));

    // YYYY-MM, YYYY/M, YYYY.MM, YYYY\MM
    match = clean.match(/^(\d{4})\s*[/\-.,\\\s]\s*(\d{1,2})$/);
    if (match) return validYM(parseInt(match[2], 10), parseInt(match[1], 10));

    // YYYY-MM-DD
    match = clean.match(/^(\d{4})\s*[/\-.\s\\]\s*(\d{1,2})\s*[/\-.\s\\]\s*(\d{1,2})$/);
    if (match) return validYM(parseInt(match[2], 10), parseInt(match[1], 10));

    // DD/MM/YYYY or DD/MM/YY
    match = clean.match(/^(\d{1,2})\s*[/\-.\s\\]\s*(\d{1,2})\s*[/\-.\s\\]\s*(\d{2}|\d{4})$/);
    if (match) return validYM(parseInt(match[2], 10), expandYr(match[3]));

    // Compact digits without separator: MMYYYY (052024), MYYYY (52024), MMYY (0524)
    if (/^\d{6}$/.test(clean)) {
        return validYM(parseInt(clean.substring(0, 2), 10), parseInt(clean.substring(2), 10));
    }
    if (/^\d{5}$/.test(clean)) {
        return validYM(parseInt(clean.substring(0, 1), 10), parseInt(clean.substring(1), 10));
    }
    if (/^\d{4}$/.test(clean) && clean.indexOf('19') !== 0 && clean.indexOf('20') !== 0) {
        return validYM(parseInt(clean.substring(0, 2), 10), expandYr(clean.substring(2)));
    }

    // Month Name + Year ("May 24", "June 2026", "Sept-2025", "May '24") and DD Month Year ("15-May-2024")
    var fullM = ['january', 'february', 'march', 'april', 'may', 'june', 'july', 'august', 'september', 'october', 'november', 'december'];
    var shortM = ['jan', 'feb', 'mar', 'apr', 'may', 'jun', 'jul', 'aug', 'sep', 'oct', 'nov', 'dec'];
    var lower = clean.toLowerCase();
    var monthCheckTarget = lower.replace(/^\d{1,2}[\s,/\-.]+/, '').trim();
    for (var i = 0; i < 12; i++) {
        var prefixes = i === 8 ? [fullM[i], 'sept', shortM[i]] : [fullM[i], shortM[i]];
        for (var pIdx = 0; pIdx < prefixes.length; pIdx++) {
            var tok = prefixes[pIdx];
            if (monthCheckTarget.indexOf(tok) === 0) {
                var after = monthCheckTarget.substring(tok.length);
                if (after.length > 0 && /[a-z]/i.test(after.charAt(0))) continue;
                var yrPart = after.replace(/^[\s,/.\-']+/, '').trim();
                if (/^(\d{2}|\d{4})$/.test(yrPart)) {
                    return validYM(i + 1, expandYr(yrPart));
                }
            }
        }
    }
    return null;
}

function normalizeWorkDateStr(raw) {
    if (!raw) return '';
    var p = parseWorkMonthYearStr(raw);
    if (p) {
        return String(p.month).padStart(2, '0') + '/' + String(p.year);
    }
    return String(raw).trim();
}

function initWorkMonthPicker(inputId) {
    var input = document.getElementById(inputId);
    if (!input || !input.parentNode || input.dataset.wmInitialized === '1') return;
    input.dataset.wmInitialized = '1';

    var initialVal = input.value || '';
    input.type = 'hidden';

    var wrap = document.createElement('div');
    wrap.id = inputId + '-picker';
    wrap.style.display = 'flex';
    wrap.style.gap = '8px';
    wrap.style.alignItems = 'center';

    var mSel = document.createElement('select');
    mSel.id = inputId + '-month';
    mSel.className = 'form-input';
    mSel.style.flex = '1';
    mSel.style.minWidth = '0';
    mSel.setAttribute('aria-label', 'Work Month');

    var months = [
        ['', 'Month'],
        ['01', '01 - Jan'], ['02', '02 - Feb'], ['03', '03 - Mar'], ['04', '04 - Apr'],
        ['05', '05 - May'], ['06', '06 - Jun'], ['07', '07 - Jul'], ['08', '08 - Aug'],
        ['09', '09 - Sep'], ['10', '10 - Oct'], ['11', '11 - Nov'], ['12', '12 - Dec']
    ];
    months.forEach(function (pair) {
        var opt = document.createElement('option');
        opt.value = pair[0];
        opt.textContent = pair[1];
        mSel.appendChild(opt);
    });

    var ySel = document.createElement('select');
    ySel.id = inputId + '-year';
    ySel.className = 'form-input';
    ySel.style.width = '105px';
    ySel.style.flexShrink = '0';
    ySel.setAttribute('aria-label', 'Work Year');

    var yEmpty = document.createElement('option');
    yEmpty.value = '';
    yEmpty.textContent = 'Year';
    ySel.appendChild(yEmpty);

    var curYear = new Date().getFullYear();
    for (var y = 2020; y <= curYear + 5; y++) {
        var yOpt = document.createElement('option');
        yOpt.value = String(y);
        yOpt.textContent = String(y);
        ySel.appendChild(yOpt);
    }

    function sync() {
        var mm = mSel.value;
        var yy = ySel.value;
        input.value = (mm && yy) ? (mm + '/' + yy) : '';
        var errEl = document.getElementById(inputId.replace(/^f-/, 'e-'));
        if (errEl) errEl.textContent = '';
    }

    mSel.addEventListener('change', sync);
    ySel.addEventListener('change', sync);

    wrap.appendChild(mSel);
    wrap.appendChild(ySel);
    input.parentNode.insertBefore(wrap, input.nextSibling);

    if (initialVal) {
        setWorkMonthPickerValue(inputId, initialVal);
    }
}

function setWorkMonthPickerValue(inputId, rawVal) {
    var input = document.getElementById(inputId);
    if (!input) return;
    var mSel = document.getElementById(inputId + '-month');
    var ySel = document.getElementById(inputId + '-year');
    var parsed = parseWorkMonthYearStr(rawVal);

    if (!mSel || !ySel) {
        input.value = parsed ? (String(parsed.month).padStart(2, '0') + '/' + parsed.year) : (rawVal || '');
        return;
    }

    if (parsed) {
        var mm = String(parsed.month).padStart(2, '0');
        var yy = String(parsed.year);
        var hasYear = false;
        for (var i = 0; i < ySel.options.length; i++) {
            if (ySel.options[i].value === yy) {
                hasYear = true;
                break;
            }
        }
        if (!hasYear) {
            var opt = document.createElement('option');
            opt.value = yy;
            opt.textContent = yy;
            ySel.appendChild(opt);
        }
        mSel.value = mm;
        ySel.value = yy;
        input.value = mm + '/' + yy;
    } else {
        mSel.value = '';
        ySel.value = '';
        input.value = '';
    }
}

function isWorkMonthPickerHalfSelected(inputId) {
    var mSel = document.getElementById(inputId + '-month');
    var ySel = document.getElementById(inputId + '-year');
    if (!mSel || !ySel) return false;
    return Boolean((mSel.value && !ySel.value) || (!mSel.value && ySel.value));
}

function getMatchAssignmentStatusBadge(assignment, multiline) {
    if (!assignment) {
        return multiline
            ? '<span class="badge" style="background:#f1f5f9; color:#64748b; font-size:9px; padding:1px 4px; border-radius:4px; line-height: 1;">Pending</span>'
            : '';
    }
    var marginAttr = multiline ? '' : 'margin-left:auto;flex-shrink:0;';
    var fontSz = multiline ? '9px' : '9.5px';
    var extraBr = multiline ? ' border-radius:4px;' : '';
    if (assignment.assignmentStatus === 'ACCEPTED') {
        var sep = multiline ? '<br>' : ' ';
        var actionTxt = assignment.contractorAction
            ? (multiline ? sep + esc(assignment.contractorAction) : ' (' + esc(assignment.contractorAction) + ')')
            : '';
        return '<span class="badge" style="background:#dcfce7;color:#15803d;font-size:' + fontSz + ';padding:1px 4px;' + marginAttr + extraBr + ' line-height: 1;">Accepted' + actionTxt + '</span>';
    }
    if (assignment.assignmentStatus === 'EXPIRED') {
        return '<span class="badge" style="background:#fef2f2;color:#991b1b;font-size:' + fontSz + ';padding:1px 4px;' + marginAttr + extraBr + ' line-height: 1;">Expired</span>';
    }
    return '<span class="badge" style="background:#fee2e2;color:#991b1b;font-size:' + fontSz + ';padding:1px 4px;' + marginAttr + extraBr + ' line-height: 1;">Sent</span>';
}

function renderMatchActionButtons(opts) {
    var compact = !!opts.compact;
    var height = compact ? '22px' : '26px';
    var pad = compact ? '2px 6px' : '3px 8px';
    var fontSz = compact ? '10px' : '10.5px';
    var mb = compact ? ' margin-bottom:0;' : '';
    var hasUnassign = !!(opts.isSent && opts.assignmentId && opts.onUnassignExpr);

    var sendHtml;
    if (opts.isUnavailable) {
        var titleTxt = opts.inactiveReason ? ('Contractor unavailable (' + esc(opts.inactiveReason) + ')') : 'Contractor unavailable';
        sendHtml = '<button type="button" disabled class="btn btn-outline btn-xs" style="color:#dc2626; border-color:#fca5a5; opacity:0.7; cursor:not-allowed; padding:' + pad + '; font-size:' + fontSz + '; width:' + (hasUnassign ? 'auto' : '100%') + '; flex:1; justify-content:center; height:' + height + '; line-height:1;' + mb + '" title="' + titleTxt + '">Unavailable</button>';
    } else {
        var btnText = opts.isSent ? 'Send Again' : 'Send';
        var btnClass = opts.isSent ? 'btn btn-outline btn-xs' : 'btn btn-primary btn-xs';
        sendHtml = '<button onclick="' + opts.onSendExpr + '" class="' + btnClass + '" style="padding:' + pad + '; font-size:' + fontSz + '; width:' + (hasUnassign ? 'auto' : '100%') + '; flex:1; justify-content:center; height:' + height + '; line-height:1;' + mb + '">' + btnText + '</button>';
    }

    if (hasUnassign) {
        return '<div style="display:flex; gap:4px; width:100%;">'
            + sendHtml
            + '<button onclick="' + opts.onUnassignExpr + '" class="btn btn-outline btn-xs" style="color:#ef4444; border-color:#fca5a5; padding:' + pad + '; font-size:' + fontSz + '; justify-content:center; height:' + height + '; line-height:1;' + mb + '" title="Recall/Unassign">Unassign</button>'
            + '</div>';
    }
    return sendHtml;
}

/* ── Superadmin Excel Security & 30-Minute Download Timer ── */
var ExcelSecurity = (function () {
    var timerInterval = null;
    var activeModalReq = null;
    var activeModalDeadlineMs = 0;
    var activeModalHadWait = false;
    var autoDownloadTriggeredForId = null;
    var knownAlertIds = new Set();

    function ctxPath() {
        return window.CONTEXT_PATH || '';
    }

    function formatMMSS(sec) {
        var s = Math.max(0, Math.floor(sec || 0));
        var hrs = Math.floor(s / 3600);
        var mins = Math.floor((s % 3600) / 60);
        var rem = s % 60;
        var base = String(mins).padStart(2, '0') + ':' + String(rem).padStart(2, '0');
        return hrs > 0 ? (hrs + ':' + base) : base;
    }

    function ensureTimerModal() {
        var existing = document.getElementById('mod-excel-security-timer');
        if (existing) return existing;

        var modal = document.createElement('div');
        modal.id = 'mod-excel-security-timer';
        modal.className = 'modal-bg';
        modal.setAttribute('data-static-backdrop', 'true');
        modal.innerHTML =
            '<div class="modal" style="max-width:520px;">' +
            '  <div class="modal-hd" style="background:linear-gradient(135deg,#0f172a,#1e293b);color:#ffffff;">' +
            '    <div class="modal-title" style="display:flex;align-items:center;gap:8px;color:#ffffff;">' +
            '      <span>&#128274;</span> Excel Security 30-Minute Timer' +
            '    </div>' +
            '    <div class="modal-x" onclick="Modal.close(\'mod-excel-security-timer\')" style="color:#cbd5e1;">&#10005;</div>' +
            '  </div>' +
            '  <div class="modal-bd" style="padding:20px;">' +
            '    <div id="exsec-status-box" style="text-align:center;padding:18px;border-radius:12px;background:#fffbeb;border:1px solid #fcd34d;margin-bottom:14px;">' +
            '      <div id="exsec-status-label" style="font-size:12px;font-weight:700;text-transform:uppercase;letter-spacing:.5px;color:#b45309;margin-bottom:6px;">Security Lock Active</div>' +
            '      <div id="exsec-countdown" style="font-size:38px;font-weight:800;font-variant-numeric:tabular-nums;color:#0f172a;line-height:1.1;">30:00</div>' +
            '      <div id="exsec-unlock-at" style="font-size:12px;color:#64748b;margin-top:6px;">Calculating unlock time...</div>' +
            '    </div>' +
            '    <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:10px;padding:12px 14px;font-size:12.5px;color:#334155;margin-bottom:12px;">' +
            '      <div style="margin-bottom:4px;"><strong>Export Type:</strong> <span id="exsec-type">—</span> &nbsp;|&nbsp; <strong>Records:</strong> <span id="exsec-count">0</span></div>' +
            '      <div style="margin-bottom:4px;"><strong>Requested By:</strong> <span id="exsec-requester">—</span></div>' +
            '      <div style="word-break:break-word;"><strong>Filters:</strong> <span id="exsec-filters">—</span></div>' +
            '    </div>' +
            '    <div style="display:flex;align-items:flex-start;gap:8px;padding:10px 12px;border-radius:8px;background:#fef2f2;border:1px solid #fecaca;color:#991b1b;font-size:12px;line-height:1.45;">' +
            '      <span style="font-size:15px;">&#128737;</span>' +
            '      <div>A permanent security reminder message has been sent to Superadmin and logged in Audit Logs. Reminder messages cannot be deleted.</div>' +
            '    </div>' +
            '  </div>' +
            '  <div class="modal-ft" style="display:flex;justify-content:space-between;align-items:center;gap:10px;border-top:1px solid #e2e8f0;padding:12px 20px;">' +
            '    <a href="' + ctxPath() + '/admin/excel-security" class="btn btn-outline btn-sm" style="text-decoration:none;">View Export Queue</a>' +
            '    <div style="display:flex;gap:8px;">' +
            '      <button type="button" class="btn btn-outline btn-sm" onclick="Modal.close(\'mod-excel-security-timer\')">Close (Keep Running)</button>' +
            '      <button type="button" id="exsec-download-btn" class="btn btn-primary btn-sm" disabled>Locked (30:00)</button>' +
            '    </div>' +
            '  </div>' +
            '</div>';
        document.body.appendChild(modal);
        return modal;
    }

    function updateModalCountdown() {
        if (!activeModalReq) return;
        var cdEl = document.getElementById('exsec-countdown');
        var lblEl = document.getElementById('exsec-status-label');
        var boxEl = document.getElementById('exsec-status-box');
        var btnEl = document.getElementById('exsec-download-btn');
        if (!cdEl || !btnEl) return;

        if (activeModalReq.effectiveStatus === 'REJECTED') {
            clearInterval(timerInterval);
            timerInterval = null;
            if (boxEl) {
                boxEl.style.background = '#fef2f2';
                boxEl.style.borderColor = '#fca5a5';
            }
            if (lblEl) {
                lblEl.style.color = '#b91c1c';
                lblEl.textContent = 'Blocked By Superadmin';
            }
            cdEl.textContent = 'BLOCKED';
            btnEl.disabled = true;
            btnEl.textContent = 'Blocked';
            btnEl.style.background = '#ef4444';
            btnEl.style.borderColor = '#ef4444';
            return;
        }

        var remSec = Math.max(0, Math.ceil((activeModalDeadlineMs - Date.now()) / 1000));
        if (remSec <= 0) {
            clearInterval(timerInterval);
            timerInterval = null;
            if (boxEl) {
                boxEl.style.background = '#f0fdf4';
                boxEl.style.borderColor = '#86efac';
            }
            if (lblEl) {
                lblEl.style.color = '#15803d';
                lblEl.textContent = 'Ready For Download';
            }
            cdEl.textContent = '00:00';
            btnEl.disabled = false;
            btnEl.textContent = 'Download Excel Now';
            btnEl.style.background = '#16a34a';
            btnEl.style.borderColor = '#16a34a';
            btnEl.onclick = function () {
                downloadExportFile(activeModalReq.id, btnEl);
            };
            if (activeModalHadWait && autoDownloadTriggeredForId !== activeModalReq.id) {
                autoDownloadTriggeredForId = activeModalReq.id;
                downloadExportFile(activeModalReq.id, btnEl);
            }
        } else {
            var formatted = formatMMSS(remSec);
            if (boxEl) {
                boxEl.style.background = '#fffbeb';
                boxEl.style.borderColor = '#fcd34d';
            }
            if (lblEl) {
                lblEl.style.color = '#b45309';
                lblEl.textContent = 'Security Lock Active';
            }
            cdEl.textContent = formatted;
            btnEl.disabled = true;
            btnEl.textContent = 'Locked (' + formatted + ')';
            btnEl.style.background = '';
            btnEl.style.borderColor = '';
        }
    }

    function openTimerModal(req) {
        ensureTimerModal();
        activeModalReq = req;
        var remSec = Math.max(0, Number(req.remainingSeconds || 0));
        activeModalDeadlineMs = remSec > 0 ? (Date.now() + (remSec + 1) * 1000) : Date.now();
        activeModalHadWait = remSec > 0;

        document.getElementById('exsec-type').textContent = req.exportType || 'EXCEL';
        document.getElementById('exsec-count').textContent = req.recordCount != null ? req.recordCount : 0;
        document.getElementById('exsec-requester').textContent =
            (req.requestedByName || req.requestedByUsername || 'User') + ' (' + (req.requestedByRole || '') + ')';
        document.getElementById('exsec-filters').textContent = req.filterSummary || 'All Records';
        document.getElementById('exsec-unlock-at').textContent =
            req.availableAt ? ('Unlocks at: ' + fmtDT(req.availableAt)) : '';

        if (timerInterval) clearInterval(timerInterval);
        updateModalCountdown();
        if (req.effectiveStatus !== 'REJECTED' && req.remainingSeconds > 0) {
            timerInterval = setInterval(updateModalCountdown, 1000);
        }
        Modal.open('mod-excel-security-timer');
    }

    function submitExportRequest(exportType, exportVariant, filters, triggerBtn) {
        var btn = triggerBtn || null;
        var origHtml = btn ? btn.innerHTML : '';
        if (btn) {
            btn.disabled = true;
            btn.textContent = 'Requesting...';
        }
        return API.post('/api/admin/excel-exports/request', {
            exportType: exportType,
            exportVariant: exportVariant || 'DEFAULT',
            filters: filters || {}
        }).then(function (r) {
            var req = r.data;
            openTimerModal(req);
            if (req.unlocked) {
                Toast.ok('Excel export is unlocked and ready to download.');
            } else {
                Toast.info('30-minute security timer started. Superadmin has been reminded.');
            }
            pollSummary();
            return req;
        }).catch(function (err) {
            Toast.err(err && err.message ? err.message : 'Failed to request Excel export');
            throw err;
        }).finally(function () {
            if (btn) {
                btn.disabled = false;
                btn.innerHTML = origHtml;
            }
        });
    }

    function downloadExportFile(requestId, triggerBtn) {
        var btn = triggerBtn || null;
        var origHtml = btn ? btn.innerHTML : '';
        if (btn) {
            btn.disabled = true;
            btn.textContent = 'Downloading...';
        }
        var url = ctxPath() + '/api/admin/excel-exports/' + encodeURIComponent(requestId) + '/download';
        var token = sessionStorage.getItem('crm_token') || '';

        var dlHeaders = {};
        if (token) dlHeaders['Authorization'] = 'Bearer ' + token;

        return fetch(url, {
            method: 'GET',
            credentials: 'same-origin',
            headers: dlHeaders
        }).then(function (res) {
            if (!res.ok) {
                return res.json().catch(function () { return {}; }).then(function (errData) {
                    if (res.status === 423 && errData && errData.data) {
                        if (autoDownloadTriggeredForId === requestId) {
                            autoDownloadTriggeredForId = null;
                        }
                        openTimerModal(errData.data);
                    }
                    throw new Error(errData.message || errData.error || ('Download failed (' + res.status + ')'));
                });
            }
            var disp = res.headers.get('Content-Disposition') || '';
            var match = disp.match(/filename="?([^"]+)"?/i);
            var filename = match && match[1] ? match[1] : ('excel_export_' + requestId + '.xlsx');
            return res.blob().then(function (blob) {
                return { blob: blob, filename: filename };
            });
        }).then(function (result) {
            var dlUrl = window.URL.createObjectURL(result.blob);
            var a = document.createElement('a');
            a.href = dlUrl;
            a.download = result.filename;
            document.body.appendChild(a);
            a.click();
            a.remove();
            window.URL.revokeObjectURL(dlUrl);
            Toast.ok('Excel downloaded! Security log updated.');
            pollSummary();
            return result;
        }).catch(function (err) {
            Toast.err(err && err.message ? err.message : 'Unable to download Excel');
        }).finally(function () {
            if (btn) {
                btn.disabled = false;
                btn.innerHTML = origHtml;
            }
        });
    }

    function renderAlertDropdown(summary) {
        var wrap = document.getElementById('topbarExcelAlertWrap');
        var badge = document.getElementById('excelAlertBadge');
        var countText = document.getElementById('excelAlertCountText');
        var listEl = document.getElementById('excelAlertList');
        if (!wrap) return;

        if (!summary || !summary.isSuperAdmin) {
            wrap.style.display = 'none';
            return;
        }
        wrap.style.display = 'inline-block';

        var unreadCount = Number(summary.unreadAlertsCount || 0);
        if (badge) {
            if (unreadCount > 0) {
                badge.textContent = unreadCount > 99 ? '99+' : String(unreadCount);
                badge.style.display = 'block';
            } else {
                badge.style.display = 'none';
            }
        }
        if (countText) {
            countText.textContent = unreadCount + ' unread';
        }

        var alerts = summary.latestUnreadAlerts || [];
        var sbBadge = document.getElementById('sb-excel-sec-badge');
        if (sbBadge) {
            var totalBadge = unreadCount + Number(summary.totalPendingRequestsCount || 0);
            if (totalBadge > 0) {
                sbBadge.textContent = totalBadge;
                sbBadge.style.display = 'inline';
            } else {
                sbBadge.style.display = 'none';
            }
        }

        var toastedIds = {};
        try {
            toastedIds = JSON.parse(sessionStorage.getItem('exsec_toasted_alerts') || '{}') || {};
        } catch (e) { toastedIds = {}; }
        var toastedChanged = false;
        alerts.forEach(function (a) {
            if (!knownAlertIds.has(a.id)) {
                knownAlertIds.add(a.id);
                if (!toastedIds[String(a.id)]) {
                    toastedIds[String(a.id)] = 1;
                    toastedChanged = true;
                    Toast.warn(a.title + ' — ' + (a.requestedByName || a.requestedByUsername));
                }
            }
        });
        if (toastedChanged) {
            try { sessionStorage.setItem('exsec_toasted_alerts', JSON.stringify(toastedIds)); } catch (e2) {}
        }

        if (!listEl) return;
        if (alerts.length === 0) {
            listEl.innerHTML = '<div style="padding:16px;text-align:center;color:#94a3b8;font-size:13px;">No unread security reminders</div>';
            return;
        }
        listEl.innerHTML = alerts.map(function (a) {
            return '<div style="padding:10px 14px;border-bottom:1px solid #f1f5f9;">' +
                '  <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:8px;">' +
                '    <div style="font-size:12.5px;font-weight:700;color:#991b1b;">' + esc(a.title) + '</div>' +
                '    <button type="button" onclick="ExcelSecurity.ackAlert(' + a.id + ', event)" style="border:1px solid #cbd5e1;background:#fff;border-radius:4px;padding:2px 7px;font-size:10.5px;cursor:pointer;color:#334155;flex-shrink:0;">Ack</button>' +
                '  </div>' +
                '  <div style="font-size:12px;color:#475569;margin:4px 0;line-height:1.35;">' + esc(a.message) + '</div>' +
                '  <div style="font-size:11px;color:#94a3b8;">' + esc(fmtChatDT(a.createdAt)) + '</div>' +
                '</div>';
        }).join('');
    }

    var pillTick = null;
    var pillDeadlineMs = 0;

    function updateTimerPill(req) {
        var pill = document.getElementById('topbarExcelTimerPill');
        var textEl = document.getElementById('topbarExcelTimerText');
        if (!pill || !textEl) return;

        if (pillTick) {
            clearInterval(pillTick);
            pillTick = null;
        }
        if (!req) {
            pill.style.display = 'none';
            return;
        }

        pill.style.display = 'inline-flex';
        if (req.effectiveStatus === 'READY' || req.unlocked) {
            pill.style.background = '#f0fdf4';
            pill.style.borderColor = '#16a34a';
            pill.style.color = '#15803d';
            textEl.textContent = '✓ Excel Ready #' + req.id;
            return;
        }

        pill.style.background = '#fffbeb';
        pill.style.borderColor = '#f59e0b';
        pill.style.color = '#b45309';
        pillDeadlineMs = Date.now() + Math.max(0, Number(req.remainingSeconds || 0)) * 1000;

        function tick() {
            var rem = Math.max(0, Math.ceil((pillDeadlineMs - Date.now()) / 1000));
            if (rem <= 0) {
                clearInterval(pillTick);
                pillTick = null;
                pill.style.background = '#f0fdf4';
                pill.style.borderColor = '#16a34a';
                pill.style.color = '#15803d';
                textEl.textContent = '✓ Excel Ready #' + req.id;
            } else {
                textEl.textContent = '⏳ Excel ' + formatMMSS(rem);
            }
        }
        tick();
        pillTick = setInterval(tick, 1000);
    }

    function pollSummary() {
        return API.get('/api/admin/excel-exports/summary').then(function (r) {
            var d = r.data || {};
            renderAlertDropdown(d);
            updateTimerPill(d.latestActiveRequest || null);

            if (activeModalReq && d.latestActiveRequest && activeModalReq.id === d.latestActiveRequest.id) {
                activeModalReq = d.latestActiveRequest;
                var syncRem = Math.max(0, Number(activeModalReq.remainingSeconds || 0));
                activeModalDeadlineMs = syncRem > 0 ? (Date.now() + (syncRem + 1) * 1000) : Date.now();
                updateModalCountdown();
            } else if (activeModalReq && activeModalReq.effectiveStatus !== 'REJECTED' && activeModalReq.effectiveStatus !== 'DOWNLOADED') {
                var modalEl = document.getElementById('mod-excel-security-timer');
                if (modalEl && modalEl.classList.contains('show')) {
                    API.get('/api/admin/excel-exports/' + activeModalReq.id).then(function (oneRes) {
                        if (oneRes && oneRes.data && activeModalReq && activeModalReq.id === oneRes.data.id) {
                            activeModalReq = oneRes.data;
                            var oneRem = Math.max(0, Number(activeModalReq.remainingSeconds || 0));
                            activeModalDeadlineMs = oneRem > 0 ? (Date.now() + (oneRem + 1) * 1000) : Date.now();
                            updateModalCountdown();
                        }
                    }).catch(function () { });
                }
            }
        }).catch(function () { });
    }

    function ackAlert(alertId, ev) {
        if (ev) ev.stopPropagation();
        return API.post('/api/admin/excel-exports/alerts/' + alertId + '/acknowledge', {}).then(function () {
            pollSummary();
            if (typeof window.onExcelAlertAcknowledged === 'function') {
                window.onExcelAlertAcknowledged();
            }
        }).catch(function (e) {
            Toast.err(e && e.message ? e.message : 'Failed to acknowledge reminder');
        });
    }

    document.addEventListener('DOMContentLoaded', function () {
        var icon = document.getElementById('topbarExcelAlertIcon');
        var dd = document.getElementById('excelAlertDropdown');
        if (icon && dd) {
            icon.addEventListener('click', function (e) {
                e.stopPropagation();
                dd.style.display = (dd.style.display === 'block') ? 'none' : 'block';
            });
            document.addEventListener('click', function (e) {
                if (!icon.contains(e.target) && !dd.contains(e.target)) {
                    dd.style.display = 'none';
                }
            });
        }
        setTimeout(pollSummary, 1200);
        setInterval(pollSummary, 15000);
    });

    return {
        submitExportRequest: submitExportRequest,
        downloadExportFile: downloadExportFile,
        openTimerModal: openTimerModal,
        formatMMSS: formatMMSS,
        ackAlert: ackAlert,
        pollSummary: pollSummary
    };
})();
window.ExcelSecurity = ExcelSecurity;