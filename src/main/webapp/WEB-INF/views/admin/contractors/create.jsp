<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Register Contractor — AXO-G CRM</title>
    </head>

    <body>
        <div class="shell">
            <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>
                <div class="shell-main">
                    <%@ include file="/WEB-INF/views/layout/topbar.jsp" %>
                        <div class="page-body">

                            <div class="breadcrumb">
                                <a href="/admin/dashboard">Home</a>
                                <span class="sep">/</span>
                                <a href="/admin/contractors">Contractors</a>
                                <span class="sep">/</span>
                                <span>Register</span>
                            </div>

                            <div class="card" style="max-width:920px">
                                <div class="card-head">
                                    <div class="card-title">&#128119; Register Contractor</div>
                                </div>
                                <div class="card-body">
                                    <div class="form-alert err" id="form-err" style="display:none"></div>

                                    <!-- Basic Info -->
                                    <div class="section-label">Basic Information</div>
                                    <div class="form-grid mb-3">
                                        <div class="form-row">
                                            <label class="form-label req">Contractor Name</label>
                                            <input type="text" id="f-name" class="form-input" placeholder="Full name">
                                            <div class="form-err" id="e-name"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Firm / Company Name</label>
                                            <input type="text" id="f-firm" class="form-input" placeholder="Optional">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Mobile Number</label>
                                            <input type="tel" id="f-mobile" class="form-input" placeholder="10-digit"
                                                maxlength="10">
                                            <div class="form-err" id="e-mobile"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Alternative Mobile</label>
                                            <input type="tel" id="f-altmobile" class="form-input" placeholder="Optional"
                                                maxlength="10">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Email</label>
                                            <input type="email" id="f-email" class="form-input">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">GST Number</label>
                                            <input type="text" id="f-gst" class="form-input" placeholder="Optional">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Experience (Years)</label>
                                            <input type="number" id="f-exp" class="form-input" min="0" max="60"
                                                placeholder="0">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Work Categories</label>
                                            <input type="text" id="f-cats" class="form-input"
                                                placeholder="Civil, Structural, Interior">
                                            <div class="form-hint">Comma-separated</div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Working Pattern</label>
                                            <select id="f-pattern" class="form-input">
                                                <option value="">Select Working Pattern</option>
                                                <option value="Labour Rate">Labour Rate</option>
                                                <option value="With Material">With Material</option>
                                                <option value="Both">Both (Material + Labour)</option>
                                            </select>
                                        </div>
                                    </div>

                                    <!-- Location -->
                                    <div class="section-label">Location</div>
                                    <div class="form-grid mb-3">
                                        <div class="form-row">
                                            <label class="form-label req">Pincode</label>
                                            <input type="text" id="f-pin" class="form-input" placeholder="6-digit"
                                                maxlength="6">
                                            <div class="form-err" id="e-pin"></div>
                                        </div>
                                        <div class="form-row" id="state-row">
                                            <label class="form-label req">State</label>
                                            <div id="state-field-container">
                                                <select id="f-state" class="form-input" onchange="onStateChange()">
                                                    <option value="">Select state</option>
                                                </select>
                                            </div>
                                            <div class="form-err" id="e-state"></div>
                                        </div>
                                        <div class="form-row" id="district-row">
                                            <label class="form-label req">District</label>
                                            <div id="district-field-container">
                                                <select id="f-district" class="form-input">
                                                    <option value="">Select district</option>
                                                </select>
                                            </div>
                                            <div class="form-err" id="e-district"></div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Local Area / Location</label>
                                            <div style="position: relative;">
                                                <input type="text" id="f-area" class="form-input" placeholder="e.g. Sadar" autocomplete="off">
                                                <div id="f-area-suggestions" class="suggestions-box"></div>
                                            </div>
                                            <div class="form-err" id="e-area"></div>
                                            <input type="hidden" id="f-lat">
                                            <input type="hidden" id="f-lng">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Service Districts <span style="font-weight:400;color:var(--text-3);">(max 2)</span></label>
                                            <div id="sd-picker" style="display:flex;flex-wrap:wrap;gap:6px;min-height:38px;border:1px solid var(--border);border-radius:var(--radius-sm);padding:6px 8px;background:var(--input-bg);cursor:pointer;" onclick="openSdDropdown()"></div>
                                            <div id="sd-dropdown" style="display:none;position:absolute;z-index:999;background:var(--card-bg);border:1px solid var(--border);border-radius:var(--radius-sm);box-shadow:var(--shadow-md);max-height:200px;overflow-y:auto;min-width:220px;padding:4px 0;"></div>
                                            <div class="form-hint">Select up to 2 additional districts where contractor works</div>
                                        </div>
                                        <div class="form-row form-full">
                                            <label class="form-label">Landmark</label>
                                            <input type="text" id="f-landmark" class="form-input" placeholder="e.g. Near Temple / School">
                                        </div>
                                        <div class="form-row form-full">
                                            <label class="form-label">Home Address</label>
                                            <textarea id="f-home" class="form-input" rows="2"></textarea>
                                        </div>
                                        <div class="form-row form-full">
                                            <label class="form-label">Office Address</label>
                                            <textarea id="f-office" class="form-input" rows="2"></textarea>
                                        </div>
                                    </div>

                                    <!-- Subscription -->
                                    <div class="section-label">Package &amp; Subscription</div>
                                    <div class="form-grid mb-3">
                                        <div class="form-row">
                                            <label class="form-label">Package Plan</label>
                                            <select id="f-plan" class="form-input" onchange="onPlanChange()">
                            <option value="COPPER">Copper Pack</option>
                            <option value="SILVER">Silver Pack</option>
                            <option value="GOLDEN">Golden Pack</option>
                            <option value="PLATINUM">Platinum Pack</option>
                            <option value="DIAMOND">Diamond Pack</option>
                            <option value="FREE_5YEAR">Free 5 Years</option>
                        </select>
                                        
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Amount Paid (&#8377;)</label>
                                            <input type="number" id="f-amount" class="form-input" min="0" value="0">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Subscription Start</label>
                                            <input type="date" id="f-substart" class="form-input">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Subscription Expiry</label>
                                            <input type="date" id="f-subexpiry" class="form-input">
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">Initial Grade (0–5)</label>
                                            <select id="f-grade" class="form-input">
                                                <option value="0">0 — New</option>
                                                <option value="1">1 &#9733;</option>
                                                <option value="2">2 &#9733;&#9733;</option>
                                                <option value="3">3 &#9733;&#9733;&#9733;</option>
                                                <option value="4">4 &#9733;&#9733;&#9733;&#9733;</option>
                                                <option value="5">5 &#9733;&#9733;&#9733;&#9733;&#9733;</option>
                                            </select>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label">App Letter Grade (Optional)</label>
                                            <select id="f-grade-label" class="form-input">
                                                <option value="">Auto / Stars Only</option>
                                                <option value="A">A</option>
                                                <option value="B">B</option>
                                                <option value="C+">C+</option>
                                                <option value="C++">C++</option>
                                                <option value="C+++">C+++</option>
                                                <option value="D">D</option>
                                            </select>
                                        </div>
                                    </div>

                                    <div class="form-actions">
                                        <a href="/admin/contractors" class="btn btn-outline">Cancel</a>
                                        <button class="btn btn-primary" id="save-btn" onclick="saveContractor()">
                                            Register Contractor
                                        </button>
                                    </div>
                                </div>
                            </div>

                        </div>
                </div>
        </div>

        <style>
            .section-label {
                font-size: 11px;
                font-weight: 700;
                text-transform: uppercase;
                letter-spacing: .07em;
                color: var(--text-3);
                margin: 0 0 14px;
                padding-top: 4px;
            }
            .suggestions-box {
                position: absolute; top: 100%; left: 0; right: 0; background: var(--card-bg, #ffffff);
                border: 1px solid var(--border); border-radius: var(--radius-sm); z-index: 1000;
                max-height: 180px; overflow-y: auto; box-shadow: 0 4px 6px rgba(0,0,0,0.1); display: none;
            }
            .suggestion-item { padding: 8px 12px; cursor: pointer; border-bottom: 1px solid #f1f5f9; font-size: 12px; line-height: 1.4; }
            .suggestion-item:last-child { border-bottom: none; }
            .suggestion-item:hover { background: #f1f5f9; }
        </style>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-contractors').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'Register Contractor';
                    API.get('/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();

                        // Restricted logic for District / State
                        if (u.role !== 'SUPER_ADMIN') {
                            // 1. Districts
                            var districts = u.districtList || [];
                            var dCont = document.getElementById('district-field-container');
                            if (districts.length === 1) {
                                dCont.innerHTML = '<input type="text" id="f-district" class="form-input" value="' + districts[0] + '" readonly style="background:#f1f5f9;cursor:not-allowed">';
                            } else if (districts.length > 1) {
                                var html = '<select id="f-district" class="form-input">';
                                districts.forEach(function(d) { html += '<option value="' + d + '">' + d + '</option>'; });
                                html += '</select>';
                                dCont.innerHTML = html;
                            }

                            // 2. States
                            var states = u.stateList || [];
                            var sCont = document.getElementById('state-field-container');
                            if (states.length === 1) {
                                sCont.innerHTML = '<input type="text" id="f-state" class="form-input" value="' + states[0] + '" readonly style="background:#f1f5f9;cursor:not-allowed">';
                            } else if (states.length > 1) {
                                var html = '<select id="f-state" class="form-input">';
                                states.forEach(function(s) { html += '<option value="' + s + '">' + s + '</option>'; });
                                html += '</select>';
                                sCont.innerHTML = html;
                            }
                        } else {
                            // SUPER_ADMIN: Load only regions where active admins exist
                            loadActiveRegions();
                        }
                    });
                    // Set default subscription start to today
                    document.getElementById('f-substart').value = new Date().toISOString().split('T')[0];
                    
                    document.getElementById('state-field-container').addEventListener('change', function(e) {
                        if (e.target && e.target.id === 'f-state') {
                            onPlanChange();
                        }
                    });
                    document.getElementById('district-field-container').addEventListener('change', function(e) {
                        if (e.target && e.target.id === 'f-district') {
                            onPlanChange();
                        }
                    });

                    onPlanChange();
                    setupAreaSuggestions('f-area', 'f-area-suggestions', 'f-pin');
                });

                var activeData = { states: [], districts: [] };

                function loadActiveRegions() {
                    API.get('/api/public/active-regions').then(function(r) {
                        activeData = r.data;
                        var sSel = document.getElementById('f-state');
                        sSel.innerHTML = '<option value="">Select state</option>';
                        activeData.states.forEach(function(s) {
                            sSel.innerHTML += '<option value="' + s + '">' + s + '</option>';
                        });
                    });
                }

                function setSelectedStateAndDistrict(state, dist) {
                    if (state) {
                        var sSel = document.getElementById('f-state');
                        if (sSel && sSel.tagName === 'SELECT') {
                            for (var i = 0; i < sSel.options.length; i++) {
                                var txt = sSel.options[i].text.toLowerCase();
                                if (txt === state.toLowerCase() || txt.indexOf(state.toLowerCase()) !== -1 || state.toLowerCase().indexOf(txt) !== -1) {
                                    sSel.selectedIndex = i;
                                    break;
                                }
                            }
                        } else if (sSel && sSel.tagName === 'INPUT' && !sSel.value) {
                            sSel.value = state;
                        }
                    }
                    if (dist) {
                        var dSel = document.getElementById('f-district');
                        if (dSel && dSel.tagName === 'SELECT') {
                            for (var j = 0; j < dSel.options.length; j++) {
                                var txt = dSel.options[j].text.toLowerCase();
                                if (txt === dist.toLowerCase() || txt.indexOf(dist.toLowerCase()) !== -1 || dist.toLowerCase().indexOf(txt) !== -1) {
                                    dSel.selectedIndex = j;
                                    break;
                                }
                            }
                        } else if (dSel && dSel.tagName === 'INPUT' && !dSel.value) {
                            dSel.value = dist;
                        }
                    }
                    onPlanChange();
                }

                function setupAreaSuggestions(inputId, suggestionsId, pinInputId) {
                    var debounceTimer;
                    var areaInput = document.getElementById(inputId);
                    var suggestionsBox = document.getElementById(suggestionsId);

                    areaInput.addEventListener('input', function () {
                        clearTimeout(debounceTimer);
                        var query = this.value.trim();

                        if (query.length < 2) {
                            suggestionsBox.style.display = 'none';
                            return;
                        }

                        debounceTimer = setTimeout(function () {
                            var url = (window.CONTEXT_PATH || '') + '/api/location/places/autocomplete?q=' + encodeURIComponent(query);
                            fetch(url)
                                .then(function (res) { return res.json(); })
                                .then(function (response) {
                                    var data = (response && response.data) ? response.data : (Array.isArray(response) ? response : []);
                                    suggestionsBox.innerHTML = '';
                                    if (data && data.length > 0) {
                                        data.forEach(function (item) {
                                            var div = document.createElement('div');
                                            div.className = 'suggestion-item';
                                            div.style.padding = '8px 12px';
                                            div.style.cursor = 'pointer';
                                            div.style.borderBottom = '1px solid #f1f5f9';
                                            div.style.display = 'flex';
                                            div.style.alignItems = 'flex-start';
                                            div.style.gap = '8px';

                                            var icon = document.createElement('span');
                                            icon.style.fontSize = '14px';
                                            icon.style.marginTop = '1px';
                                            icon.textContent = '📍';

                                            var textWrap = document.createElement('div');
                                            var mainEl = document.createElement('div');
                                            mainEl.style.fontWeight = '600';
                                            mainEl.style.fontSize = '13px';
                                            mainEl.style.color = '#1e293b';
                                            mainEl.textContent = item.mainText || item.description || '';
                                            textWrap.appendChild(mainEl);

                                            if (item.secondaryText) {
                                                var secEl = document.createElement('div');
                                                secEl.style.fontSize = '11px';
                                                secEl.style.color = '#64748b';
                                                secEl.textContent = item.secondaryText;
                                                textWrap.appendChild(secEl);
                                            }

                                            div.appendChild(icon);
                                            div.appendChild(textWrap);

                                            div.onclick = function () {
                                                // Set Local Area from Google suggestion
                                                var areaName = item.mainText || item.description || '';
                                                areaInput.value = areaName;
                                                suggestionsBox.style.display = 'none';

                                                if (item.placeId && !item.placeId.startsWith('osm_')) {
                                                    var detailUrl = (window.CONTEXT_PATH || '') + '/api/location/places/details?placeId=' + encodeURIComponent(item.placeId);
                                                    fetch(detailUrl)
                                                        .then(function (r) { return r.json(); })
                                                        .then(function (detResp) {
                                                            var det = detResp.data || detResp;
                                                            if (det) {
                                                                if (det.latitude && det.longitude) {
                                                                    var latEl = document.getElementById('f-lat');
                                                                    var lngEl = document.getElementById('f-lng');
                                                                    if (latEl) latEl.value = det.latitude;
                                                                    if (lngEl) lngEl.value = det.longitude;
                                                                }
                                                                if (det.pincode && pinInputId) {
                                                                    var pinEl = document.getElementById(pinInputId);
                                                                    if (pinEl) pinEl.value = det.pincode;
                                                                }
                                                                if (det.state) {
                                                                    setSelectedStateAndDistrict(det.state, det.district);
                                                                }
                                                            }
                                                        })
                                                        .catch(function (err) {
                                                            console.error('Error fetching Google place details:', err);
                                                        });
                                                }
                                            };
                                            suggestionsBox.appendChild(div);
                                        });
                                        suggestionsBox.style.display = 'block';
                                    } else {
                                        suggestionsBox.style.display = 'none';
                                    }
                                })
                                .catch(function (err) {
                                    console.error('Area suggestions error:', err);
                                    suggestionsBox.style.display = 'none';
                                });
                        }, 350);
                    });

                    document.addEventListener('click', function (e) {
                        if (!areaInput.contains(e.target) && !suggestionsBox.contains(e.target)) {
                            suggestionsBox.style.display = 'none';
                        }
                    });
                }

                function onStateChange() {
                    // Note: In your current structure, active-regions returns flat lists.
                    // If you want state-dependent districts, you would need a tree-structured API.
                    // For now, we will show all active districts if they are SUPER_ADMIN,
                    // or keep them restricted if they are standard ADMIN.
                    
                    // However, to keep it simple and fulfill your "only where admin have" requirement:
                    var dSel = document.getElementById('f-district');
                    dSel.innerHTML = '<option value="">Select district</option>';
                    activeData.districts.forEach(function(d) {
                        dSel.innerHTML += '<option value="' + d + '">' + d + '</option>';
                    });
                }

                function onPlanChange() {
                    var plan = document.getElementById('f-plan').value;
                    var exp = document.getElementById('f-subexpiry');
                    var d = new Date(); d.setFullYear(d.getFullYear() + 1);
                    var dateStr = d.toISOString().split('T')[0];
                    exp.value = dateStr;
                    
                    var stateEl = document.getElementById('f-state');
                    var distEl = document.getElementById('f-district');
                    var state = stateEl ? (stateEl.value || '').trim() : '';
                    var district = distEl ? (distEl.value || '').trim() : '';
                    
                    if (state && district && plan && plan !== 'BASIC' && plan !== 'CUSTOM') {
                        API.get('/api/admin/packages?state=' + encodeURIComponent(state) + '&district=' + encodeURIComponent(district))
                            .then(function (r) {
                                var pkgs = r.data || [];
                                var found = pkgs.find(function(p) { return p.planType === plan && p.isActive; });
                                if (found) {
                                    document.getElementById('f-amount').value = found.price || 0;
                                } else {
                                    setDefaultPrice(plan);
                                }
                            })
                            .catch(function() {
                                setDefaultPrice(plan);
                            });
                    } else {
                        setDefaultPrice(plan);
                    }
                }

                function setDefaultPrice(plan) {
                    var amtEl = document.getElementById('f-amount');
                    if (!amtEl) return;
                    if (plan === 'STANDARD' || plan === 'SILVER') {
                        amtEl.value = 2000;
                    } else if (plan === 'PREMIUM' || plan === 'GOLDEN') {
                        amtEl.value = 5000;
                    } else if (plan === 'COPPER') {
                        amtEl.value = 1000;
                    } else if (plan === 'PLATINUM') {
                        amtEl.value = 10000;
                    } else if (plan === 'DIMAND' || plan === 'DIAMOND') {
                        amtEl.value = 15000;
                    } else {
                        amtEl.value = 0;
                    }
                }

                function v(id) { 
                    var el = document.getElementById('f-' + id);
                    return el ? (el.value || '').trim() : '';
                }
                function setErr(id, msg) {
                    var e = document.getElementById('e-' + id); if (e) e.textContent = msg;
                    var i = document.getElementById('f-' + id); if (i) i.classList.toggle('err', !!msg);
                }
                function clearErrs() {
                    ['name', 'mobile', 'pin', 'district', 'state', 'area'].forEach(function (k) { setErr(k, ''); });
                    var b = document.getElementById('form-err'); b.style.display = 'none'; b.textContent = '';
                }
                function validate() {
                    var ok = true;
                    if (!v('name')) { setErr('name', 'Required'); ok = false; }
                    var m = v('mobile');
                    if (!m || m.length !== 10 || !/^\d+$/.test(m)) { setErr('mobile', 'Enter valid 10-digit mobile'); ok = false; }
                    var p = v('pin');
                    if (!p || p.length !== 6 || !/^\d+$/.test(p)) { setErr('pin', 'Enter valid 6-digit pincode'); ok = false; }
                    if (!v('district')) { setErr('district', 'Required'); ok = false; }
                    if (!v('state')) { setErr('state', 'Select state'); ok = false; }
                    if (!v('area')) { setErr('area', 'Required'); ok = false; }
                    return ok;
                }

                function isEnglishOnly(str) {
                    if (!str) return true;
                    return /^[\x00-\x7F]*$/.test(str);
                }

                function saveContractor() {
                    clearErrs();

                    var allTexts = [v('name'), v('firm'), v('area'), v('cats'), v('home'), v('office'), v('landmark')];
                    for (var i = 0; i < allTexts.length; i++) {
                        if (!isEnglishOnly(allTexts[i])) {
                            var errBox = document.getElementById('form-err');
                            errBox.textContent = 'Please enter all information in English only. Marathi/other languages are not allowed.'; 
                            errBox.style.display = 'flex';
                            window.scrollTo(0, 0);
                            return;
                        }
                    }

                    if (!validate()) return;
                    var btn = document.getElementById('save-btn');
                    btn.disabled = true; btn.textContent = 'Saving...';

                    API.post('/api/admin/contractors', {
                        contractorName: v('name'),
                        firmName: v('firm'),
                        mobile: v('mobile'),
                        altMobile: v('altmobile'),
                        email: v('email'),
                        gstNumber: v('gst'),
                        experienceYears: parseInt(v('exp')) || 0,
                        workCategories: v('cats'),
                        workingPattern: v('pattern'),
                        pincode: v('pin'),
                        district: v('district'),
                        state: v('state'),
                        area: v('area'),
                        latitude: v('lat') ? parseFloat(v('lat')) : null,
                        longitude: v('lng') ? parseFloat(v('lng')) : null,
                        serviceDistricts: window._selectedSd ? window._selectedSd.join(',') : '',
                        homeAddress: v('home'),
                        officeAddress: v('office'),
                        landmark: v('landmark'),
                        packagePlan: v('plan'),
                        packageAmount: parseInt(v('amount')) || 0,
                        subscriptionStart: v('substart') || null,
                        subscriptionExpiry: v('subexpiry') || null,
                        grade: parseInt(v('grade')) || 0,
                        gradeLabel: v('grade-label') || null
                    }).then(function (r) {
                        Toast.ok('Contractor registered!');
                        setTimeout(function () { window.location.href = '/admin/contractors/' + r.data.id; }, 600);
                    }).catch(function (e) {
                        btn.disabled = false; btn.textContent = 'Register Contractor';
                        var b = document.getElementById('form-err');
                        b.textContent = e.message || 'Failed'; b.style.display = 'flex';
                        window.scrollTo(0, 0);
                    });
                }
            </script>
            <script>
                // ── Service Districts Chip-Picker (max 2) ──────────────────────
                window._selectedSd = [];
                window._allDistricts = [];

                function renderSdChips() {
                    var picker = document.getElementById('sd-picker');
                    picker.innerHTML = '';
                    if (_selectedSd.length === 0) {
                        picker.innerHTML = '<span style="color:var(--text-3);font-size:13px;">Click to select districts...</span>';
                        return;
                    }
                    _selectedSd.forEach(function(d) {
                        var chip = document.createElement('span');
                        chip.style.cssText = 'display:inline-flex;align-items:center;gap:4px;background:var(--primary);color:#fff;padding:3px 10px;border-radius:999px;font-size:12px;font-weight:600;';
                        chip.innerHTML = d + ' <span onclick="removeSd(\'' + d + '\')" style="cursor:pointer;font-size:14px;line-height:1;">&#10005;</span>';
                        picker.appendChild(chip);
                    });
                }

                function removeSd(d) {
                    _selectedSd = _selectedSd.filter(function(x) { return x !== d; });
                    renderSdChips();
                }

                function openSdDropdown() {
                    if (_selectedSd.length >= 2) { return; }
                    var dd = document.getElementById('sd-dropdown');
                    var picker = document.getElementById('sd-picker');
                    dd.innerHTML = '';
                    var primaryDistrict = (document.getElementById('f-district') ? document.getElementById('f-district').value : '').trim();
                    var available = _allDistricts.filter(function(d) {
                        return d !== primaryDistrict && _selectedSd.indexOf(d) === -1;
                    });
                    if (available.length === 0) {
                        dd.innerHTML = '<div style="padding:8px 12px;color:var(--text-3);font-size:13px;">No more districts available</div>';
                    } else {
                        available.forEach(function(d) {
                            var item = document.createElement('div');
                            item.textContent = d;
                            item.style.cssText = 'padding:8px 14px;cursor:pointer;font-size:13px;';
                            item.onmouseover = function() { item.style.background = 'var(--hover-bg)'; };
                            item.onmouseout = function() { item.style.background = ''; };
                            item.onclick = function(e) {
                                e.stopPropagation();
                                if (_selectedSd.length < 2) { _selectedSd.push(d); }
                                renderSdChips();
                                dd.style.display = 'none';
                            };
                            dd.appendChild(item);
                        });
                    }
                    var rect = picker.getBoundingClientRect();
                    dd.style.left = rect.left + 'px';
                    dd.style.top = (rect.bottom + window.scrollY) + 'px';
                    dd.style.width = rect.width + 'px';
                    dd.style.display = 'block';
                    document.addEventListener('click', function hideDd(ev) {
                        if (!dd.contains(ev.target) && ev.target !== picker) {
                            dd.style.display = 'none';
                            document.removeEventListener('click', hideDd);
                        }
                    });
                }

                // Load districts when active-regions loads
                var _origLoadAR = window.loadActiveRegions;
                window.loadActiveRegions = function() {
                    if (_origLoadAR) _origLoadAR();
                    API.get('/api/public/active-regions').then(function(r) {
                        window._allDistricts = r.data && r.data.districts ? r.data.districts : [];
                        renderSdChips();
                    });
                };
                renderSdChips();
            </script>
    </body>

    </html>