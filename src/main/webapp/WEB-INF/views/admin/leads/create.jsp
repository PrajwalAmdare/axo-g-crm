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

                /* ── Duplicate-mobile modal ── */
                #dup-modal-overlay {
                    display: none; position: fixed; inset: 0;
                    background: rgba(0,0,0,.45); z-index: 9000;
                    align-items: center; justify-content: center;
                }
                #dup-modal-overlay.open { display: flex; }
                #dup-modal {
                    background: #fff; border-radius: 12px; padding: 28px 32px;
                    max-width: 420px; width: 90%; box-shadow: 0 20px 60px rgba(0,0,0,.25);
                    animation: dupSlideIn .18s ease;
                    position: fixed;
                    top: 50%; left: 50%;
                    transform: translate(-50%, -50%);
                    z-index: 9001;
                }
                @keyframes dupSlideIn {
                    from { transform: translateY(-16px); opacity: 0; }
                    to   { transform: translateY(0);     opacity: 1; }
                }
                #dup-modal .dup-icon { font-size: 36px; margin-bottom: 10px; }
                #dup-modal h3 { margin: 0 0 6px; font-size: 16px; color: #1e293b; }
                #dup-modal p  { margin: 0 0 18px; font-size: 13px; color: #64748b; line-height: 1.55; }
                #dup-modal .dup-lead-card {
                    background: #f8fafc; border: 1px solid #e2e8f0;
                    border-radius: 8px; padding: 12px 14px; margin-bottom: 18px;
                    font-size: 13px; color: #334155;
                }
                #dup-modal .dup-lead-card strong { font-size: 14px; color: #0f172a; }
                #dup-modal .dup-lead-card .dup-meta { color: #64748b; font-size: 12px; margin-top: 3px; }
                #dup-modal .dup-actions { display: flex; gap: 10px; flex-wrap: wrap; }
                #dup-modal .dup-actions .btn-view-lead {
                    flex: 1; padding: 9px 14px; background: #6366f1; color: #fff;
                    border: none; border-radius: 7px; cursor: pointer; font-size: 13px;
                    font-weight: 600; text-decoration: none; display: flex;
                    align-items: center; justify-content: center; gap: 5px;
                }
                #dup-modal .dup-actions .btn-view-lead:hover { background: #4f46e5; }
                #dup-modal .dup-actions .btn-continue {
                    flex: 1; padding: 9px 14px; background: #fff; color: #475569;
                    border: 1px solid #cbd5e1; border-radius: 7px; cursor: pointer;
                    font-size: 13px; font-weight: 500;
                }
                #dup-modal .dup-actions .btn-continue:hover { background: #f1f5f9; }
                #dup-mobile-badge {
                    display: none; background: #fef3c7; color: #92400e;
                    border: 1px solid #fcd34d; border-radius: 6px;
                    font-size: 11.5px; padding: 4px 8px; margin-top: 4px;
                    display: none; align-items: center; gap: 4px;
                }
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
                                                placeholder="10-digit mobile" maxlength="10"
                                                onblur="checkMobileDuplicate()">
                                            <div class="form-err" id="e-mobile"></div>
                                            <div id="dup-mobile-badge" style="display:none">&#9888; Duplicate — existing lead found</div>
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
                                                <option value="INTERESTED">&#128077; Interested</option>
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
                                             <label class="form-label">Work Month / Year</label>
                                             <input type="text" id="f-workdate" class="form-input" placeholder="e.g. 05/2024" style="display:none">
                                             <div class="form-err" id="e-workdate"></div>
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

                                         <div class="form-row form-full" style="grid-column: 1 / -1;">
                                             <label class="form-label req">Local Area / Location</label>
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
                        window.currentUserRole = u.role;
                        window.currentUserStates = u.stateList || [];
                        window.currentUserDistricts = u.districtList || [];

                        // All roles load states from API to get correct data-id mappings.
                        // We will filter options inside loadStates() based on currentUserRole and lists.
                        loadStates();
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
                    var url = (window.CONTEXT_PATH || '') + '/api/location/places/reverse-geocode?lat=' + lat + '&lng=' + lng;
                    fetch(url)
                        .then(function(res) { return res.json(); })
                        .then(function(response) {
                            var item = (response && response.data) ? response.data : response;
                            if (item && (item.area || item.state || item.pincode)) {
                                if (item.pincode) {
                                    document.getElementById('f-pin').value = item.pincode;
                                }
                                if (item.area) {
                                    document.getElementById('f-area-locality').value = item.area;
                                }
                                if (item.state) {
                                    autoSelectStateAndDistrict(item.state, item.district);
                                }
                                return;
                            }
                            // Fallback to OSM Nominatim
                            fallbackOsmReverse(lat, lng);
                        })
                        .catch(function(err) {
                            fallbackOsmReverse(lat, lng);
                        });
                }

                function fallbackOsmReverse(lat, lng) {
                    var url = 'https://nominatim.openstreetmap.org/reverse?format=json&lat=' + lat + '&lon=' + lng + '&addressdetails=1';
                    fetch(url)
                        .then(function(res) { return res.json(); })
                        .then(function(item) {
                            if (item && item.address) {
                                if (item.address.postcode) {
                                    document.getElementById('f-pin').value = item.address.postcode;
                                }
                                var areaName = item.address.suburb || item.address.neighbourhood || item.address.city_district || item.address.locality || item.address.village || item.address.town || item.display_name || "";
                                if (areaName) {
                                    document.getElementById('f-area-locality').value = areaName;
                                }
                                var state = item.address.state || "";
                                var dist = item.address.state_district || item.address.district || item.address.city || item.address.county || "";
                                if (state) {
                                    autoSelectStateAndDistrict(state, dist);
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
                        
                        if (query.length < 2) {
                            suggestionsBox.style.display = 'none';
                            return;
                        }

                        debounceTimer = setTimeout(function() {
                            var url = (window.CONTEXT_PATH || '') + '/api/location/places/autocomplete?q=' + encodeURIComponent(query);
                            
                            fetch(url)
                                .then(function(res) { return res.json(); })
                                .then(function(response) {
                                    var data = (response && response.data) ? response.data : (Array.isArray(response) ? response : []);
                                    suggestionsBox.innerHTML = '';
                                    if (data && data.length > 0) {
                                        data.forEach(function(item) {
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

                                            div.onclick = function() {
                                                // Set Local Area from Google suggestion
                                                var areaName = item.mainText || item.description || '';
                                                areaInput.value = areaName;
                                                suggestionsBox.style.display = 'none';

                                                if (item.placeId && !item.placeId.startsWith('osm_')) {
                                                    var detailUrl = (window.CONTEXT_PATH || '') + '/api/location/places/details?placeId=' + encodeURIComponent(item.placeId);
                                                    fetch(detailUrl)
                                                        .then(function(r) { return r.json(); })
                                                        .then(function(detResp) {
                                                            var det = detResp.data || detResp;
                                                            if (det) {
                                                                if (det.area && !areaInput.value) {
                                                                    areaInput.value = det.area;
                                                                }
                                                                if (det.latitude && det.longitude) {
                                                                    var lat = parseFloat(det.latitude);
                                                                    var lng = parseFloat(det.longitude);
                                                                    var newPos = [lat, lng];
                                                                    if (window.map) map.setView(newPos, 16);
                                                                    if (window.marker) marker.setLatLng(newPos);
                                                                    updateCoords(lat, lng);
                                                                }
                                                                if (det.pincode) {
                                                                    var pinEl = document.getElementById('f-pin');
                                                                    if (pinEl) pinEl.value = det.pincode;
                                                                }
                                                                if (det.state) {
                                                                    autoSelectStateAndDistrict(det.state, det.district);
                                                                }
                                                            }
                                                        })
                                                        .catch(function(err) {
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
                                .catch(function(err) {
                                    console.error('Geocoding suggestions error:', err);
                                    suggestionsBox.style.display = 'none';
                                });
                        }, 350);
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
                        var states = window.currentUserStates || [];
                        var isSuper = window.currentUserRole === 'SUPER_ADMIN';
                        r.data.forEach(function(s) {
                            var hasAll = states.includes('ALL') || states.includes('All') || states.includes('all');
                            if (isSuper || hasAll || states.includes(s.stateName)) {
                                var opt = document.createElement('option');
                                opt.value = s.stateName;
                                opt.textContent = s.stateName;
                                opt.setAttribute('data-id', s.stateId);
                                sel.appendChild(opt);
                            }
                        });
                        
                        if (!isSuper && states.length === 1 && sel.options.length > 1) {
                            sel.selectedIndex = 1;
                            sel.style.background = '#f1f5f9';
                            sel.style.pointerEvents = 'none';
                            onStateChange();
                        }
                    });
                }

                function onStateChange(callback) {
                    var sel = document.getElementById('f-state');
                    var opt = sel.options[sel.selectedIndex];
                    var stateId = opt ? opt.getAttribute('data-id') : null;
                    var dSel = document.getElementById('f-district');

                    if (!stateId) {
                        if (dSel) dSel.innerHTML = '<option value="">Select state first</option>';
                        if (typeof callback === 'function') callback();
                        return;
                    }

                    dSel.innerHTML = '<option value="">Loading districts...</option>';
                    API.get((window.CONTEXT_PATH || '') + '/api/location/districts/' + stateId).then(function(r) {
                        dSel.innerHTML = '<option value="">Select district</option>';
                        var isSuper = window.currentUserRole === 'SUPER_ADMIN';
                        var allowedDistricts = window.currentUserDistricts || [];
                        r.data.forEach(function(d) {
                            var hasAll = allowedDistricts.includes('ALL') || allowedDistricts.includes('All') || allowedDistricts.includes('all');
                            if (isSuper || hasAll || allowedDistricts.includes(d.districtName)) {
                                var opt = document.createElement('option');
                                opt.value = d.districtName;
                                opt.textContent = d.districtName;
                                dSel.appendChild(opt);
                            }
                        });
                        
                        if (!isSuper && allowedDistricts.length === 1 && dSel.options.length > 1) {
                            dSel.selectedIndex = 1;
                            dSel.style.background = '#f1f5f9';
                            dSel.style.pointerEvents = 'none';
                        } else {
                            dSel.style.background = '';
                            dSel.style.pointerEvents = 'auto';
                        }

                        if (typeof callback === 'function') callback();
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
                     ['name', 'mobile', 'work', 'pin', 'district', 'state', 'address', 'area-locality', 'workdate'].forEach(function (k) { setErr(k, ''); });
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

                     if (typeof isWorkMonthPickerHalfSelected === 'function' && isWorkMonthPickerHalfSelected('f-workdate')) {
                         setErr('workdate', 'Select both Month and Year');
                         ok = false;
                     } else if (v('workdate') && typeof parseWorkMonthYearStr === 'function' && !parseWorkMonthYearStr(v('workdate'))) {
                         setErr('workdate', 'Use MM/YYYY format (e.g. 05/2024)');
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

                 // ── Duplicate-mobile popup helpers ──
                 var _dupAcknowledged = false;

                 function checkMobileDuplicate() {
                     var mob = (document.getElementById('f-mobile').value || '').trim();
                     if (!mob || mob.length !== 10 || !/^\d+$/.test(mob)) return;
                     fetch((window.CONTEXT_PATH || '') + '/api/admin/leads/check-mobile?mobile=' + encodeURIComponent(mob), {
                         credentials: 'same-origin'
                     }).then(function(res) { return res.json(); })
                     .then(function(res) {
                         if (res && res.message === 'duplicate' && res.data) {
                             var d = res.data;
                             document.getElementById('dup-lead-name').textContent = d.name || '—';
                             document.getElementById('dup-lead-meta').textContent =
                                 'District: ' + (d.district || '—') + '  |  Status: ' + (d.status || '—') + '  |  Mobile: ' + d.mobile;
                             document.getElementById('dup-view-btn').href =
                                 (window.CONTEXT_PATH || '') + '/admin/leads/' + d.id;
                             document.getElementById('dup-modal-overlay').classList.add('open');
                             document.getElementById('dup-mobile-badge').style.display = 'flex';
                             _dupAcknowledged = false;
                         } else {
                             document.getElementById('dup-mobile-badge').style.display = 'none';
                             _dupAcknowledged = false;
                         }
                     }).catch(function() { /* silent fail */ });
                 }

                 function dismissDupModal() {
                     document.getElementById('dup-modal-overlay').classList.remove('open');
                     _dupAcknowledged = true;
                 }

                 function ensureNewLeadWorkPicker() {
                     var el = document.getElementById('f-workdate');
                     if (!el) return;
                     if (typeof initWorkMonthPicker === 'function') {
                         initWorkMonthPicker('f-workdate');
                     } else {
                         el.style.display = '';
                         if (!el.dataset.blurNormBound) {
                             el.dataset.blurNormBound = '1';
                             el.addEventListener('blur', function() {
                                 if (typeof normalizeWorkDateStr === 'function' && this.value) {
                                     this.value = normalizeWorkDateStr(this.value);
                                 }
                             });
                         }
                     }
                 }

                 // Initialize Month/Year dropdowns immediately (without waiting on external map resources)
                 ensureNewLeadWorkPicker();

                 // Close on backdrop click
                 document.addEventListener('DOMContentLoaded', function() {
                     ensureNewLeadWorkPicker();
                     document.getElementById('dup-modal-overlay').addEventListener('click', function(e) {
                         if (typeof isTrueBackdropClick === 'function' && isTrueBackdropClick(e, this)) dismissDupModal();
                     });
                 });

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
                         workDate: (typeof normalizeWorkDateStr === 'function' ? normalizeWorkDateStr(v('workdate')) : v('workdate')) || null,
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

        <!-- Duplicate Mobile Warning Modal (top-level for correct fixed positioning) -->
        <div id="dup-modal-overlay">
            <div id="dup-modal">
                <div class="dup-icon">&#9888;&#65039;</div>
                <h3>Mobile Number Already Registered</h3>
                <p>This mobile number is already linked to another lead. Would you like to view that lead or continue creating a new one?</p>
                <div class="dup-lead-card">
                    <strong id="dup-lead-name">&mdash;</strong>
                    <div class="dup-meta" id="dup-lead-meta">&mdash;</div>
                </div>
                <div class="dup-actions">
                    <a id="dup-view-btn" href="#" target="_blank" class="btn-view-lead">&#128065; View Existing Lead</a>
                <!--<button class="btn-continue" onclick="dismissDupModal()">Continue Anyway</button> -->
                </div>
            </div>
        </div>
    </body>

    </html>