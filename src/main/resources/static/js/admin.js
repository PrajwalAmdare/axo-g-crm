/* =====================================================
   AXO-G CRM — Core JS
   ===================================================== */

/* ── API ── */
var API = (function () {
    function token() { return sessionStorage.getItem('crm_token') || ''; }
    function hdr() {
        return {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + token()
        };
    }
    function go(url, opts) {
        var finalUrl = url;
        if (url.startsWith('/') && window.CONTEXT_PATH && !url.startsWith(window.CONTEXT_PATH + '/')) {
            if (url !== window.CONTEXT_PATH) finalUrl = window.CONTEXT_PATH + url;
        }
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
var Modal = {
    open: function (id) { var el = document.getElementById(id); if (el) el.classList.add('show'); },
    close: function (id) { var el = document.getElementById(id); if (el) el.classList.remove('show'); }
};
document.addEventListener('click', function (e) {
    if (e.target.classList.contains('modal-bg')) e.target.classList.remove('show');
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
function fmtDate(s) {
    if (!s) return '—';
    var d = new Date(s);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}
function fmtDT(s) {
    if (!s) return '—';
    var d = new Date(s);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
        + ' ' + d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' });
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
        UNASSIGNED: 'Unassigned', ASSIGNED: 'Assigned',
        NOT_INTERESTED: 'Not Interested', CANCELLED: 'Cancelled',
        POSTPONED: 'Postponed', WORK_STARTED: 'Work Started', SITE_FINAL: 'Site Final',
        INTERESTED: 'Interested'
    }[s] || s;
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

        // Work Tracking (Current Month MM/YYYY)
        var now = new Date();
        var currentMonth = String(now.getMonth() + 1).padStart(2, '0') + '/' + now.getFullYear();
        API.get((window.CONTEXT_PATH || '') + '/api/admin/leads/work-tracking?date=' + currentMonth).then(function (wr) {
            if (wr.data && wr.data.length > 0) {
                workTrackingBadge.textContent = wr.data.length;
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
            '    <button class="global-popup-close-btn" onclick="DetailPopup.close()">&times;</button>' +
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
            if (e.target === modalEl) close();
        });
    }

    function findRowByIdAndType(id, type) {
        if (!id || !type) return null;
        var rows = document.querySelectorAll('.tr-click');
        var searchType = type.toLowerCase();
        for (var i = 0; i < rows.length; i++) {
            var onclickStr = rows[i].getAttribute('onclick');
            if (onclickStr && onclickStr.includes(id)) {
                var cleanOnClick = onclickStr.toLowerCase();
                if (cleanOnClick.includes('/' + searchType + '/') || 
                    (searchType === 'leads' && cleanOnClick.includes('/leads/')) ||
                    (searchType === 'contractors' && cleanOnClick.includes('/contractors/')) ||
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

        // Refresh parent page data lists dynamically if functions exist
        if (typeof window.searchContractors === 'function') window.searchContractors();
        if (typeof window.searchLeads === 'function') window.searchLeads();
        if (typeof window.loadTracking === 'function') window.loadTracking();
        if (typeof window.loadFollowups === 'function') window.loadFollowups();
        if (typeof window.loadEmployees === 'function') window.loadEmployees();
        if (typeof window.loadContractors === 'function') window.loadContractors();
        if (typeof window.loadLeads === 'function') window.loadLeads();

        // Highlight and scroll to the row after lists have re-rendered
        if (lastOpenedId && lastOpenedType) {
            var attempts = 0;
            var maxAttempts = 30; // up to 1.5 seconds
            var interval = setInterval(function () {
                var row = findRowByIdAndType(lastOpenedId, lastOpenedType);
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
        if (target.id === 'notifSearchInput' || target.id === 'universalSearchInput') return;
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
        var date = new Date(dateString);
        var seconds = Math.floor((new Date() - date) / 1000);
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
                    var timeStr = formatTimeAgo(m.createdAt);
                    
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
                            '    <div style="font-size: 11px; color: #94a3b8;">' + timeStr + '</div>' +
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