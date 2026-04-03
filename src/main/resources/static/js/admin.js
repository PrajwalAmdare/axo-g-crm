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
        return fetch(url, opts).then(function (r) {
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
    return m.substring(0, 4) + '••••' + m.substring(8);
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
        POSTPONED: 'Postponed'
    }[s] || s;
}
function rowCls(s) {
    return s === 'URGENT' ? 'tr-urgent' : s === 'MEDIUM' ? 'tr-medium' : '';
}
function badgeHtml(s) {
    return '<span class="badge b-' + s + '">' + statusLabel(s) + '</span>';
}

/* ── Sidebar submenu ── */
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.sb-toggle').forEach(function (el) {
        el.addEventListener('click', function () {
            var sub = document.getElementById(el.dataset.sub);
            if (!sub) return;
            sub.classList.toggle('open');
            el.classList.toggle('open');
        });
    });
});
// Page-level active nav helper (call from each page's DOMContentLoaded)
function setActiveNav(id) {
    var el = document.getElementById(id);
    if (el) el.classList.add('active');
}