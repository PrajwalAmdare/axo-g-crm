<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>New Lead — AXO-G CRM</title>
            <style>
                .map-card { border: 1px solid var(--border); border-radius: var(--radius-sm); overflow: hidden; margin-top: 6px; }
                #map { width: 100%; height: 160px; background: #f1f5f9; }
                .address-container { display: flex; flex-direction: column; gap: 6px; }
                .address-actions { display: flex; gap: 8px; align-items: flex-start; }
                .loc-info { font-size: 11px; color: var(--text-3); display: flex; align-items: center; gap: 5px; margin-top: 2px; }
                .loc-info b { color: var(--text-2); }
                .suggestions-box {
                    position: absolute; top: 100%; left: 0; right: 0; background: white;
                    border: 1px solid var(--border); border-radius: var(--radius-sm); z-index: 1000;
                    max-height: 180px; overflow-y: auto; box-shadow: 0 4px 6px rgba(0,0,0,0.1); display: none;
                }
                .suggestion-item { padding: 7px 10px; cursor: pointer; border-bottom: 1px solid #eee; font-size: 12px; line-height: 1.4; }
                .suggestion-item:last-child { border-bottom: none; }
                .suggestion-item:hover { background: #f1f5f9; }

                /* ── Compact overrides for data-entry density ── */
                .page-body { padding-top: 10px !important; }
                .breadcrumb { margin-bottom: 8px !important; }
                .card { margin-bottom: 0 !important; }
                .card-head { padding: 12px 20px !important; }
                .card-body { padding: 16px 20px !important; }
                .form-grid.g3 { gap: 12px !important; grid-template-columns: repeat(5, 1fr) !important; }
                .form-row { gap: 3px !important; }
                .form-label { font-size: 11.5px !important; }
                .form-input { padding: 7px 10px !important; font-size: 13px !important; }
                textarea.form-input { min-height: 50px !important; }
                .section-label { font-size: 10px !important; margin: 2px 0 6px !important; padding-top: 6px !important;
                    border-top: 1px solid var(--border); }
                .form-full:first-child .section-label { border-top: none; padding-top: 0; }
                .form-actions { padding-top: 6px !important; }
            </style>
            <!-- Leaflet Maps (Free Alternative to Google Maps) -->
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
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
                                <a href="${pageContext.request.contextPath}/admin/leads">Leads</a>
                                <span class="sep">/</span>
                                <span>New Lead</span>
                            </div>

                            <div class="card" style="max-width:1100px">
                                <div class="card-head">
                                    <div class="card-title">&#128203; New Customer Inquiry</div>
                                </div>
                                <div class="card-body">

                                    <div class="form-alert err" id="form-err" style="display:none"></div>

                                    <div class="form-grid g3">
                                        <!-- SECTION 1: Personal Info -->
                                        <div class="form-full">
                                            <div class="section-label">Customer Details</div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Customer Name</label>
                                            <input type="text" id="f-name" class="form-input" placeholder="Full name">
                                            <div class="form-err" id="e-name"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">Mobile Number</label>
                                            <input type="tel" id="f-mobile" class="form-input"
                                                placeholder="10-digit mobile" maxlength="10">
                                            <div class="form-err" id="e-mobile"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label">Whatsapp Number</label>
                                            <input type="tel" id="f-altmobile" class="form-input" placeholder="Optional"
                                                maxlength="10">
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">Priority / Quality</label>
                                            <select id="f-status" class="form-input">
                                                <option value="HOT">&#128293; Hot (Ready to start)</option>
                                                <option value="WARM">&#127777; Warm (Deciding)</option>
                                                <option value="COLD">&#10052; Cold (Just inquiring)</option>
                                                <option value="NOT_INTERESTED">&#10060; Not Interested</option>
                                            </select>
                                        </div>

                                        <!-- SECTION 2: Project Details -->
                                        <div class="form-full">
                                            <div class="section-label">Project Requirements</div>
                                        </div>
                                        <div class="form-row">
                                            <label class="form-label req">Work Category</label>
                                            <select id="f-work" class="form-input">
                                                <option value="">Select category</option>
                                                <option value="Construction Work" selected>Construction Work</option>
                                                <option value="Architect">Architect</option>
                                                <option value="Civil Engineer">Civil Engineer</option>
                                                <option value="Civil Contractor">Civil Contractor</option>
                                                <option value="Interior Designer">Interior Designer</option>
                                                <option value="Builder">Builder</option>
                                                <option value="RCC Contractor">RCC Contractor</option>
                                                <option value="Other">Other</option>
                                            </select>
                                            <div class="form-err" id="e-work"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label">Budget</label>
                                            <select id="f-budget" class="form-input" onchange="toggleCustomBudget()">
                                                <option value="">Select range</option>
                                                <option value="CUSTOM">Custom Entry...</option>
                                                <option>Below &#8377;5 Lakh</option>
                                                <option>&#8377;5–10 Lakh</option>
                                                <option>&#8377;10–25 Lakh</option>
                                                <option>&#8377;25–50 Lakh</option>
                                                <option>Above &#8377;50 Lakh</option>
                                            </select>
                                            <input type="text" id="f-budget-custom" class="form-input mt-1" placeholder="Enter custom budget" style="display:none">
                                        </div>

                                         <div class="form-row">
                                             <label class="form-label">Work Area( in Sq. feet)</label>
                                             <input type="text" id="f-area" class="form-input" placeholder="e.g. 1500">
                                         </div>

                                         <div class="form-row">
                                             <label class="form-label">Work Month (MM/YYYY)</label>
                                             <input type="text" id="f-workdate" class="form-input" placeholder="e.g. 05/2024">
                                         </div>

                                         <!-- SECTION 3: Location -->
                                         <div class="form-full">
                                             <div class="section-label">Location & Site Details</div>
                                         </div>
                                         
                                         <div class="form-row form-full">
                                             <label class="form-label req">Address</label>
                                             <textarea id="f-address" class="form-input" rows="2" placeholder="Enter full address..."></textarea>
                                             <div class="form-err" id="e-address"></div>
                                         </div>

                                         <div class="form-row">
                                             <label class="form-label req">Area</label>
                                             <div style="position: relative;">
                                                 <input type="text" id="f-area-locality" class="form-input" placeholder="Start typing locality or area...">
                                                 <div id="area-suggestions" class="suggestions-box"></div>
                                             </div>
                                             <div class="form-err" id="e-area-locality"></div>
                                         </div>

                                         <div class="form-full">
                                             <div id="loc-display" class="loc-info" style="display:none">
                                                 <span>Verified:</span>
                                                 <b>Lat:</b> <span id="v-lat"></span>, 
                                                 <b>Lng:</b> <span id="v-lng"></span>
                                                 <input type="hidden" id="f-lat">
                                                 <input type="hidden" id="f-lng">
                                             </div>
                                             <div class="map-card">
                                                 <div id="map"></div>
                                             </div>
                                         </div>

                                        <div class="form-row">
                                            <label class="form-label req">Pincode</label>
                                            <input type="text" id="f-pin" class="form-input"
                                                placeholder="6-digit pincode" maxlength="6">
                                            <div class="form-err" id="e-pin"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">State</label>
                                            <div id="state-field-container">
                                                <select id="f-state" class="form-input" onchange="onStateChange()">
                                                    <option value="">Select state</option>
                                                </select>
                                            </div>
                                            <div class="form-err" id="e-state"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label req">District</label>
                                            <div id="district-field-container">
                                                <select id="f-district" class="form-input">
                                                    <option value="">Select state first</option>
                                                </select>
                                            </div>
                                            <div class="form-err" id="e-district"></div>
                                        </div>

                                        <div class="form-row">
                                            <label class="form-label">Follow-up Date</label>
                                            <input type="date" id="f-followup" class="form-input">
                                        </div>

                                        <!-- SECTION 4: Additional -->
                                        <div class="form-full">
                                            <div class="section-label">Additional Notes</div>
                                        </div>
                                        <div class="form-row form-full">
                                            <label class="form-label">Internal Note</label>
                                            <textarea id="f-note" class="form-input" rows="3"
                                                placeholder="Any special instructions..."></textarea>
                                        </div>

                                    </div><!-- /form-grid -->

                                    <div class="form-actions mt-3">
                                        <a href="${pageContext.request.contextPath}/admin/leads" class="btn btn-outline">Cancel</a>
                                        <button class="btn btn-primary" id="save-btn" onclick="saveLead()">
                                            Save Lead
                                        </button>
                                    </div>

                                </div><!-- /card-body -->
                            </div><!-- /card -->

                        </div>
                </div>
        </div>

        <%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
            <script>
                document.addEventListener('DOMContentLoaded', function () {
                    document.getElementById('nav-leads-new').classList.add('active');
                    document.getElementById('topbar-title').textContent = 'New Lead';

                    API.get((window.CONTEXT_PATH || '') + '/api/auth/me').then(function (r) {
                        var u = r.data;
                        document.getElementById('sb-username').textContent = u.name;
                        document.getElementById('topbar-name').textContent = u.name;
                        document.getElementById('topbar-role').textContent = u.role;
                        document.getElementById('topbar-avatar').textContent = u.name.charAt(0).toUpperCase();

                        // Territory Restriction
                        if (u.role !== 'SUPER_ADMIN') {
                            var districts = u.districtList || [];
                            var sCont = document.getElementById('state-field-container');
                            var dCont = document.getElementById('district-field-container');
                            
                            var states = u.stateList || [];
                            if (states.length === 1) {
                                sCont.innerHTML = '<input type="text" id="f-state" class="form-input" value="' + states[0] + '" readonly style="background:#f1f5f9;cursor:not-allowed">';
                            } else if (states.length > 1) {
                                var html = '<select id="f-state" class="form-input" onchange="onStateChangeManual()">';
                                states.forEach(function(s) { html += '<option value="' + s + '">' + s + '</option>'; });
                                html += '</select>';
                                sCont.innerHTML = html;
                            }

                            if (districts.length === 1) {
                                dCont.innerHTML = '<input type="text" id="f-district" class="form-input" value="' + districts[0] + '" readonly style="background:#f1f5f9;cursor:not-allowed">';
                            } else if (districts.length > 1) {
                                var html = '<select id="f-district" class="form-input">';
                                districts.forEach(function(d) { html += '<option value="' + d + '">' + d + '</option>'; });
                                html += '</select>';
                                dCont.innerHTML = html;
                            }
                        } else {
                            // Super Admin: Load everything from API
                            loadStates();
                        }
                    });
                    
                    initLeafletMap();
                    setupAreaAutocomplete();
                });

                function toggleCustomBudget() {
                    var sel = document.getElementById('f-budget');
                    var custom = document.getElementById('f-budget-custom');
                    if (sel.value === 'CUSTOM') {
                        custom.style.display = 'block';
                        custom.focus();
                    } else {
                        custom.style.display = 'none';
                    }
                }

                var map, marker;

                function initLeafletMap() {
                    var defaultPos = [21.1458, 79.0882]; // Nagpur
                    map = L.map('map').setView(defaultPos, 12);

                    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                    }).addTo(map);

                    marker = L.marker(defaultPos, { draggable: true }).addTo(map);

                    marker.on('dragend', function(event) {
                        var pos = marker.getLatLng();
                        updateCoords(pos.lat, pos.lng);
                        reverseGeocode(pos.lat, pos.lng);
                    });
                }

                function updateCoords(lat, lng) {
                    document.getElementById('f-lat').value = lat;
                    document.getElementById('f-lng').value = lng;
                    document.getElementById('v-lat').textContent = lat.toFixed(6);
                    document.getElementById('v-lng').textContent = lng.toFixed(6);
                    document.getElementById('loc-display').style.display = 'flex';
                }

                function reverseGeocode(lat, lng) {
                    var url = 'https://nominatim.openstreetmap.org/reverse?format=json&lat=' + lat + '&lon=' + lng + '&addressdetails=1';
                    fetch(url)
                        .then(function(res) { return res.json(); })
                        .then(function(item) {
                            if (item) {
                                if (item.address) {
                                    if (item.address.postcode) {
                                        document.getElementById('f-pin').value = item.address.postcode;
                                    }
                                    var areaName = item.address.suburb || item.address.neighbourhood || item.address.city_district || item.address.locality || item.address.village || item.address.town || item.display_name || "";
                                    document.getElementById('f-area-locality').value = areaName;
                                    
                                    var state = item.address.state || "";
                                    var dist = item.address.state_district || item.address.district || item.address.city || item.address.county || "";
                                    if (state) {
                                        autoSelectStateAndDistrict(state, dist);
                                    }
                                }
                            }
                        })
                        .catch(function(err) {
                            console.error('Reverse geocoding error:', err);
                        });
                }

                function autoSelectStateAndDistrict(stateName, districtName) {
                    if (!stateName) return;
                    var stateSelect = document.getElementById('f-state');
                    if (stateSelect && stateSelect.tagName === 'SELECT') {
                        for (var i = 0; i < stateSelect.options.length; i++) {
                            var optionText = stateSelect.options[i].text.toLowerCase();
                            if (optionText === stateName.toLowerCase() || optionText.indexOf(stateName.toLowerCase()) !== -1 || stateName.toLowerCase().indexOf(optionText) !== -1) {
                                stateSelect.selectedIndex = i;
                                onStateChange(function() {
                                    if (districtName) {
                                        var districtSelect = document.getElementById('f-district');
                                        if (districtSelect && districtSelect.tagName === 'SELECT') {
                                            for (var j = 0; j < districtSelect.options.length; j++) {
                                                var optText = districtSelect.options[j].text.toLowerCase();
                                                if (optText === districtName.toLowerCase() || optText.indexOf(districtName.toLowerCase()) !== -1 || districtName.toLowerCase().indexOf(optText) !== -1) {
                                                    districtSelect.selectedIndex = j;
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                });
                                break;
                            }
                        }
                    }
                }

                function setupAreaAutocomplete() {
                    var debounceTimer;
                    var areaInput = document.getElementById('f-area-locality');
                    var suggestionsBox = document.getElementById('area-suggestions');

                    areaInput.addEventListener('input', function() {
                        clearTimeout(debounceTimer);
                        var query = this.value.trim();
                        
                        if (query.length < 3) {
                            suggestionsBox.style.display = 'none';
                            return;
                        }

                        debounceTimer = setTimeout(function() {
                            var url = 'https://nominatim.openstreetmap.org/search?format=json&q=' + encodeURIComponent(query) + '&addressdetails=1&countrycodes=in&limit=5';
                            
                            fetch(url)
                                .then(function(res) { return res.json(); })
                                .then(function(data) {
                                    suggestionsBox.innerHTML = '';
                                    if (data && data.length > 0) {
                                        data.forEach(function(item) {
                                            var div = document.createElement('div');
                                            div.className = 'suggestion-item';
                                            div.textContent = item.display_name;
                                            div.onclick = function() {
                                                var areaName = item.address.suburb || item.address.neighbourhood || item.address.city_district || item.address.locality || item.address.village || item.address.town || item.display_name || "";
                                                areaInput.value = areaName;
                                                suggestionsBox.style.display = 'none';
                                                
                                                var lat = parseFloat(item.lat);
                                                var lng = parseFloat(item.lon);
                                                
                                                var newPos = [lat, lng];
                                                map.setView(newPos, 16);
                                                marker.setLatLng(newPos);
                                                updateCoords(lat, lng);
                                                
                                                if (item.address) {
                                                    if (item.address.postcode) {
                                                        document.getElementById('f-pin').value = item.address.postcode;
                                                    }
                                                    var state = item.address.state || "";
                                                    var dist = item.address.state_district || item.address.district || item.address.city || item.address.county || "";
                                                    if (state) {
                                                        autoSelectStateAndDistrict(state, dist);
                                                    }
                                                }
                                            };
                                            suggestionsBox.appendChild(div);
                                        });
                                        suggestionsBox.style.display = 'block';
                                    } else {
                                        suggestionsBox.style.display = 'none';
                                    }
                                })
                                .catch(function(err) {
                                    console.error('Geocoding error:', err);
                                    suggestionsBox.style.display = 'none';
                                });
                        }, 500);
                    });

                    document.addEventListener('click', function(e) {
                        if (!areaInput.contains(e.target) && !suggestionsBox.contains(e.target)) {
                            suggestionsBox.style.display = 'none';
                        }
                    });
                }

                function fillLocationFromPlace(place) {
                    var comps = place.address_components || [];
                    var pin = "", dist = "", state = "";
                    
                    comps.forEach(function(c) {
                        if (c.types.includes("postal_code")) pin = c.long_name;
                        if (c.types.includes("administrative_area_level_2")) dist = c.long_name;
                        if (c.types.includes("administrative_area_level_1")) state = c.long_name;
                    });

                    if (pin && !v('pin')) document.getElementById('f-pin').value = pin;
                    
                    // Select state first, then district
                    if (state) {
                        var stateSelect = document.getElementById('f-state');
                        if (stateSelect.tagName === 'SELECT') {
                            for (var i = 0; i < stateSelect.options.length; i++) {
                                if (stateSelect.options[i].text.toLowerCase() === state.toLowerCase()) {
                                    stateSelect.selectedIndex = i;
                                    onStateChange(function() {
                                        if (dist) {
                                            var distSelect = document.getElementById('f-district');
                                            if (distSelect.tagName === 'SELECT') {
                                                for (var j = 0; j < distSelect.options.length; j++) {
                                                    if (distSelect.options[j].text.toLowerCase() === dist.toLowerCase()) {
                                                        distSelect.selectedIndex = j;
                                                        break;
                                                    }
                                                }
                                            }
                                        }
                                    });
                                    break;
                                }
                            }
                        } else if (stateSelect.tagName === 'INPUT' && stateSelect.value.toLowerCase() === state.toLowerCase()) {
                            // Restricted user, verify district if it's a select
                        }
                    }
                }

                function loadStates() {
                    API.get((window.CONTEXT_PATH || '') + '/api/location/states').then(function(r) {
                        var sel = document.getElementById('f-state');
                        sel.innerHTML = '<option value="">Select state</option>';
                        r.data.forEach(function(s) {
                            var opt = document.createElement('option');
                            opt.value = s.stateName;
                            opt.textContent = s.stateName;
                            opt.setAttribute('data-id', s.stateId);
                            sel.appendChild(opt);
                        });
                    });
                }

                function onStateChange(callback) {
                    var sel = document.getElementById('f-state');
                    var opt = sel.options[sel.selectedIndex];
                    var stateId = opt ? opt.getAttribute('data-id') : null;
                    var dSel = document.getElementById('f-district');

                    if (!stateId) {
                        dSel.innerHTML = '<option value="">Select state first</option>';
                        if (callback) callback();
                        return;
                    }

                    dSel.innerHTML = '<option value="">Loading districts...</option>';
                    API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(function(r) {
                        dSel.innerHTML = '<option value="">Select district</option>';
                        r.data.forEach(function(d) {
                            var opt = document.createElement('option');
                            opt.value = d.districtName;
                            opt.textContent = d.districtName;
                            dSel.appendChild(opt);
                        });
                        if (callback) callback();
                    });
                }

                function v(id) { 
                    var el = document.getElementById('f-' + id);
                    return el ? (el.value || '').trim() : '';
                }

                function setErr(id, msg) {
                    var e = document.getElementById('e-' + id);
                    if (e) e.textContent = msg;
                    var i = document.getElementById('f-' + id);
                    if (i) i.classList.toggle('err', !!msg);
                }

                function clearErrs() {
                     ['name', 'mobile', 'work', 'pin', 'district', 'state', 'address', 'area-locality'].forEach(function (k) { setErr(k, ''); });
                     var b = document.getElementById('form-err');
                     b.style.display = 'none'; b.textContent = '';
                 }

                 function validate() {
                     var ok = true;
                     if (!v('name')) { setErr('name', 'Required'); ok = false; }
                     var mob = v('mobile');
                     if (!mob || mob.length !== 10 || !/^\d+$/.test(mob)) {
                         setErr('mobile', 'Enter valid 10-digit mobile'); ok = false;
                     }
                     if (!v('work')) { setErr('work', 'Select category'); ok = false; }
                     var pin = v('pin');
                     if (!pin || pin.length !== 6 || !/^\d+$/.test(pin)) {
                         setErr('pin', 'Enter valid 6-digit pincode'); ok = false;
                     }
                     if (!v('district')) { setErr('district', 'Required'); ok = false; }
                     if (!v('state')) { setErr('state', 'Select state'); ok = false; }
                     if (!v('address')) { setErr('address', 'Required'); ok = false; }
                     
                     if (!v('area-locality')) { 
                         setErr('area-locality', 'Required'); 
                         ok = false; 
                     } else if (!v('lat') || !v('lng')) {
                         setErr('area-locality', 'Please select an area/locality from suggestions or search to get coordinates.');
                         ok = false;
                     }
                     
                     return ok;
                 }

                 function formatToDDMMYYYY(d) {
                     if (!d) return null;
                     var p = d.split('-');
                     if (p.length === 3) return p[2] + '/' + p[1] + '/' + p[0];
                     return d;
                 }

                 function saveLead() {
                     clearErrs();
                     if (!validate()) return;
                     var btn = document.getElementById('save-btn');
                     btn.disabled = true; btn.textContent = 'Saving...';

                     var budgetValue = v('budget');
                     if (budgetValue === 'CUSTOM') {
                         budgetValue = (document.getElementById('f-budget-custom').value || '').trim();
                     }

                     API.post((window.CONTEXT_PATH || '') + '/api/admin/leads', {
                         customerName: v('name'),
                         mobile: v('mobile'),
                         alternativeMobile: v('altmobile'),
                         constructionWork: v('work'),
                         budget: budgetValue,
                         status: v('status'),
                         pincode: v('pin'),
                         district: v('district'),
                         state: v('state'),
                         address: v('address'),
                         area: v('area-locality'),
                         latitude: v('lat') || null,
                         longitude: v('lng') || null,
                         followUpDate: formatToDDMMYYYY(v('followup')),
                         note: v('note'),
                         workArea: v('area'),
                         workDate: v('workdate'),
                         source: 'MANUAL'
                     }).then(function (r) {
                         Toast.ok('Lead created!');
                         setTimeout(function () { window.location.href = (window.CONTEXT_PATH || '') + '/admin/leads/' + r.data.id; }, 600);
                     }).catch(function (e) {
                         btn.disabled = false; btn.textContent = 'Save Lead';
                         var b = document.getElementById('form-err');
                         b.textContent = e.message || 'Failed to save lead';
                         b.style.display = 'flex';
                         window.scrollTo(0, 0);
                     });
                 }
            </script>
    </body>

    </html>