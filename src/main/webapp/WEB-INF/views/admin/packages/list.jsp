<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jsp" %>
    <title>Subscription Packages — AXO-G CRM</title>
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
                <span>Subscription Packages</span>
            </div>

            <div class="filters" style="display:flex; gap:10px; align-items:center; flex-wrap:wrap;">
                <div class="search-wrap" style="flex:1; min-width:200px;">
                    <h2 style="margin:0;font-size:1.25rem">Subscription Packages</h2>
                </div>
                <select id="filter-state" class="f-select" style="display:none;">
                    <option value="">All States</option>
                </select>
                <select id="filter-district" class="f-select" style="display:none;">
                    <option value="">All Districts</option>
                </select>
                <button class="btn btn-primary" onclick="openCreate()">+ Create New Package</button>
            </div>

            <div class="tbl-wrap">
                <table style="width: 100%;">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Package Info</th>
                            <th>Plan</th>
                            <th>Location</th>
                            <th>Price</th>
                            <th>Disc.</th>
                            <th>Net Fees</th>
                            <th>GST</th>
                            <th>Total</th>
                            <th>Days</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody id="pkg-tbody">
                        <tr><td colspan="10" class="spin-wrap"><div class="spin"></div>&nbsp; Loading...</td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<!-- Package Modal -->
<div class="modal-bg" id="mod-pkg">
    <div class="modal">
        <div class="modal-hd">
            <div class="modal-title" id="mod-title">Add Package</div>
            <div class="modal-x" onclick="Modal.close('mod-pkg')">&#10005;</div>
        </div>
        <div class="modal-bd">
            <form id="pkg-form">
                <input type="hidden" id="f-id">
                <div class="form-row mb-2">
                    <label class="form-label req">Package Name</label>
                    <input type="text" id="f-name" class="form-input" required placeholder="e.g. Standard - Nagpur">
                </div>
                <div class="form-grid mb-2">
                    <div>
                        <label class="form-label req">Plan Type</label>
                        <select id="f-type" class="form-input" required>
                            <option value="COPPER">Copper Pack</option>
                            <option value="SILVER">Silver Pack</option>
                            <option value="GOLDEN">Golden Pack</option>
                            <option value="PLATINUM">Platinum Pack</option>
                            <option value="DIAMOND">Diamond Pack</option>
                            <option value="FREE_5YEAR">Free 5 Years</option>
                        </select>
                    </div>
                    <div>
                        <label class="form-label req">State</label>
                        <select id="f-state" class="form-input" required>
                            <option value="ALL">All States</option>
                        </select>
                    </div>
                    <div>
                        <label class="form-label req">District</label>
                        <select id="f-district" class="form-input" required>
                            <option value="ALL">All Districts</option>
                        </select>
                    </div>
                </div>
                <div class="form-grid mb-2">
                    <div>
                        <label class="form-label req">Price (₹)</label>
                        <input type="number" id="f-price" class="form-input" required value="0">
                    </div>
                    <div>
                        <label class="form-label req">Duration (Days)</label>
                        <input type="number" id="f-days" class="form-input" required value="365">
                    </div>
                </div>
                <div class="form-grid mb-2">
                    <div>
                        <label class="form-label">Discount (₹)</label>
                        <input type="number" id="f-discount" class="form-input" value="0" step="0.01">
                    </div>
                    <div>
                        <label class="form-label">GST (%)</label>
                        <input type="number" id="f-gst" class="form-input" value="18" step="0.01">
                    </div>
                </div>
                <!-- Real-time Price Breakdown Card -->
                <div class="form-row mb-3" style="background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 12px; margin-top: 4px;">
                    <div style="font-size: 12px; font-weight: 700; color: #475569; margin-bottom: 8px; border-bottom: 1px dashed #e2e8f0; padding-bottom: 4px; text-transform: uppercase; letter-spacing: 0.5px;">Price Breakdown (Auto-Calculated)</div>
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 4px; font-size: 12px; line-height: 1.5;">
                        <span style="color: #64748b;">Base Price:</span>
                        <strong style="text-align: right; color: #1e293b;" id="calc-base">₹0.00</strong>
                        
                        <span style="color: #64748b;">Discount Amount:</span>
                        <strong style="text-align: right; color: #10b981;" id="calc-discount">-₹0.00</strong>
                        
                        <span style="color: #475569; font-weight: 600;">Discounted Price:</span>
                        <strong style="text-align: right; color: #1e293b;" id="calc-discounted">₹0.00</strong>
                        
                        <span style="color: #64748b;">GST Amount:</span>
                        <strong style="text-align: right; color: #f43f5e;" id="calc-gst">+₹0.00</strong>
                        
                        <span style="font-weight: 700; color: #4f46e5; border-top: 1px solid #cbd5e1; padding-top: 6px; margin-top: 4px;">Final Package Price:</span>
                        <strong style="text-align: right; font-weight: 700; color: #4f46e5; border-top: 1px solid #cbd5e1; padding-top: 6px; margin-top: 4px; font-size: 13.5px;" id="calc-total">₹0.00</strong>
                    </div>
                </div>
                <div class="form-row mb-2">
                    <label class="form-label">Package Color (for appearance)</label>
                    <input type="color" id="f-color" class="form-input" value="#ffffff" style="height: 40px; padding: 2px;">
                </div>
                <div class="form-row mb-2">
                    <label class="form-label">Description</label>
                    <textarea id="f-desc" class="form-input" rows="3" placeholder="Features included..."></textarea>
                </div>
                <div class="form-row">
                    <label class="chk-wrap">
                        <input type="checkbox" id="f-active" checked>
                        <span>Active & Available for purchase</span>
                    </label>
                </div>
            </form>
        </div>
        <div class="modal-ft">
            <button class="btn btn-outline" onclick="Modal.close('mod-pkg')">Cancel</button>
            <button class="btn btn-primary" onclick="savePkg()">Save Package</button>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/layout/scripts.jsp" %>
<script>
    document.addEventListener('DOMContentLoaded', function() {
        document.getElementById('nav-packages').classList.add('active');
        document.getElementById('topbar-title').textContent = 'Subscription Packages';
        
        API.get('/api/auth/me').then(function(r) {
            window.currentUser = r.data;
            loadPackages();
            initLocationSelectors();
            initFilters();
        });

        // Add real-time price calculations event listeners
        var priceInput = document.getElementById('f-price');
        var discountInput = document.getElementById('f-discount');
        var gstInput = document.getElementById('f-gst');
        if (priceInput) priceInput.addEventListener('input', updateCalculations);
        if (discountInput) discountInput.addEventListener('input', updateCalculations);
        if (gstInput) gstInput.addEventListener('input', updateCalculations);
    });

    function initLocationSelectors() {
        var u = window.currentUser;
        var selS = document.getElementById('f-state');
        var selD = document.getElementById('f-district');
        
        if (u.role === 'SUPER_ADMIN') {
            API.get('/api/location/states').then(function(resS) {
                selS.innerHTML = '<option value="ALL">All States</option>';
                resS.data.forEach(function(s) {
                    var o = document.createElement('option');
                    o.value = s.stateName; o.textContent = s.stateName;
                    o.dataset.id = s.stateId;
                    selS.appendChild(o);
                });
            });

            window.loadDistrictsForState = function(stateName, stateId, callback) {
                selD.innerHTML = '<option value="ALL">All Districts</option>';
                if (stateName !== 'ALL' && stateId) {
                    API.get('/api/location/districts/' + stateId).then(function(resD) {
                        resD.data.forEach(function(d) {
                            var o = document.createElement('option');
                            o.value = d.districtName; o.textContent = d.districtName;
                            selD.appendChild(o);
                        });
                        if (callback) callback();
                    });
                } else {
                    if (callback) callback();
                }
            };

            selS.onchange = function() {
                var opt = this.options[this.selectedIndex];
                window.loadDistrictsForState(this.value, opt ? opt.dataset.id : null);
            };
        } else {
            // Regional Admin
            var states = u.stateList || [];
            var assignedDistricts = u.districtList || [];
            
            if (states.includes('ALL')) {
                API.get('/api/location/states').then(function(resS) {
                    selS.innerHTML = '';
                    resS.data.forEach(function(s) {
                        var o = document.createElement('option');
                        o.value = s.stateName; o.textContent = s.stateName;
                        o.dataset.id = s.stateId;
                        selS.appendChild(o);
                    });
                    selS.onchange();
                });
            } else {
                selS.innerHTML = '';
                states.forEach(function(s) {
                    var o = document.createElement('option');
                    o.value = s; o.textContent = s;
                    selS.appendChild(o);
                });
                if (states.length === 1) {
                    selS.disabled = true; selS.style.background = '#f1f5f9';
                    selS.value = states[0];
                }
                setTimeout(function() { selS.onchange(); }, 100);
            }
            
            window.loadDistrictsForState = function(stateName, stateId, callback) {
                selD.innerHTML = '<option value="">Select District</option>';
                if (!stateName) { if(callback) callback(); return; }

                var getS = stateId ? Promise.resolve({data:[{stateId: stateId}]}) : API.get('/api/location/states');
                
                getS.then(function(rs) {
                    var sObj = stateId ? rs.data[0] : rs.data.find(function(x) { return x.stateName === stateName; });
                    if (sObj) {
                        API.get('/api/location/districts/' + sObj.stateId).then(function(rd) {
                            selD.innerHTML = '';
                            rd.data.forEach(function(d) {
                                if (assignedDistricts.includes(d.districtName) || assignedDistricts.includes('ALL')) {
                                    var o = document.createElement('option');
                                    o.value = d.districtName; o.textContent = d.districtName;
                                    selD.appendChild(o);
                                }
                            });
                            if (selD.options.length === 1) {
                                selD.disabled = true; selD.style.background = '#f1f5f9';
                            } else {
                                selD.disabled = false; selD.style.background = '#fff';
                            }
                            if (callback) callback();
                        });
                    } else {
                        if (callback) callback();
                    }
                });
            };

            selS.onchange = function() {
                var opt = this.options[this.selectedIndex];
                window.loadDistrictsForState(this.value, opt ? opt.dataset.id : null);
            };
        }
    }

    var allPackages = [];

    function loadPackages() {
        var tbody = document.getElementById('pkg-tbody');
        API.get('/api/admin/packages').then(function(r) {
            allPackages = r.data;
            renderPackages(allPackages);
        });
    }

    function renderPackages(list) {
        var tbody = document.getElementById('pkg-tbody');
        var stateFilter = document.getElementById('filter-state').value;
        var districtFilter = document.getElementById('filter-district').value;

        var filteredList = list.filter(function(p) {
            var matchState = !stateFilter || p.state === stateFilter || p.state === 'ALL';
            var matchDistrict = !districtFilter || p.district === districtFilter || p.district === 'ALL';
            return matchState && matchDistrict;
        });

        if (filteredList.length === 0) {
            tbody.innerHTML = '<tr><td colspan="10" class="empty">No packages found</td></tr>';
            return;
        }

        tbody.innerHTML = filteredList.map(function(p) {
            var axog = p.price - (p.discount || 0);
            var total = axog + (axog * (p.gst || 0) / 100);
            return '<tr>' +
                '<td>#' + p.id + '</td>' +
                '<td style="max-width: 280px; white-space: normal; word-wrap: break-word;">' +
                '  <div class="fw" style="display:flex;align-items:flex-start;gap:6px;margin-bottom:4px;">' +
                '    <span style="display:inline-block;width:10px;height:10px;flex-shrink:0;border-radius:50%;background:' + (p.color || '#ddd') + ';margin-top:4px;"></span>' + 
                '    <span style="line-height:1.2;">' + esc(p.packageName) + '</span>' +
                '  </div>' +
                '  <div class="muted small" style="line-height:1.3; padding-left:16px;">' + esc(p.description || '') + '</div>' +
                '</td>' +
                '<td><span class="badge">' + p.planType + '</span></td>' +
                '<td><div style="font-size: 11px;">' + (p.district === 'ALL' ? 'All Districts' : esc(p.district)) + '<br><span class="muted">' + (p.state === 'ALL' ? 'All States' : esc(p.state)) + '</span></div></td>' +
                '<td>₹' + p.price + '</td>' +
                '<td>₹' + (p.discount || 0) + '</td>' +
                '<td style="font-weight:600; color:#4f46e5;">₹' + axog.toFixed(2) + '</td>' +
                '<td>' + (p.gst || 0) + '%</td>' +
                '<td style="font-weight:700; color:#10b981;">₹' + total.toFixed(2) + '</td>' +
                '<td>' + p.durationDays + '</td>' +
                '<td>' + (p.isActive ? '<span class="badge badge-success" style="background:#dcfce7;color:#166534">Active</span>' : '<span class="badge" style="background:#fee2e2;color:#991b1b">Deactive</span>') + '</td>' +
                '<td>' +
                '  <div class="act">' +
                '    <button class="act-btn act-view" onclick="openEdit(' + JSON.stringify(p).replace(/"/g, '&quot;') + ')">Edit</button>' +
                '    <button class="act-btn act-del" style="background:#fee2e2;color:#991b1b" onclick="deletePkg(' + p.id + ')">Delete</button>' +
                '  </div>' +
                '</td>' +
                '</tr>';
        }).join('');
    }

    function initFilters() {
        var u = window.currentUser;
        if (u.role !== 'SUPER_ADMIN') return;

        var selS = document.getElementById('filter-state');
        var selD = document.getElementById('filter-district');
        
        selS.style.display = 'inline-block';
        selD.style.display = 'inline-block';

        API.get('/api/location/states').then(function(resS) {
            resS.data.forEach(function(s) {
                var o = document.createElement('option');
                o.value = s.stateName; o.textContent = s.stateName;
                o.dataset.id = s.stateId;
                selS.appendChild(o);
            });
        });

        selS.onchange = function() {
            var stateName = this.value;
            var opt = this.options[this.selectedIndex];
            var stateId = opt ? opt.dataset.id : null;

            selD.innerHTML = '<option value="">All Districts</option>';
            if (stateName) {
                API.get('/api/location/districts/' + stateId).then(function(resD) {
                    resD.data.forEach(function(d) {
                        var o = document.createElement('option');
                        o.value = d.districtName; o.textContent = d.districtName;
                        selD.appendChild(o);
                    });
                    renderPackages(allPackages);
                });
            } else {
                renderPackages(allPackages);
            }
        };

        selD.onchange = function() {
            renderPackages(allPackages);
        };
    }

    function openCreate() {
        document.getElementById('pkg-form').reset();
        document.getElementById('f-id').value = '';
        document.getElementById('f-color').value = '#ffffff';
        document.getElementById('mod-title').textContent = 'Add Package';
        Modal.open('mod-pkg');
        updateCalculations();
    }

    function openEdit(p) {
        document.getElementById('f-id').value = p.id;
        document.getElementById('f-name').value = p.packageName;
        document.getElementById('f-type').value = p.planType;
        document.getElementById('f-state').value = p.state;
        
        var selS = document.getElementById('f-state');
        var opt = selS.options[selS.selectedIndex];
        if (window.loadDistrictsForState) {
            window.loadDistrictsForState(p.state, opt ? opt.dataset.id : null, function() {
                document.getElementById('f-district').value = p.district;
            });
        }
        
        document.getElementById('f-price').value = p.price;
        document.getElementById('f-days').value = p.durationDays;
        document.getElementById('f-discount').value = p.discount || 0;
        document.getElementById('f-gst').value = p.gst || 0;
        document.getElementById('f-desc').value = p.description || '';
        document.getElementById('f-active').checked = p.isActive;
        document.getElementById('f-color').value = p.color || '#ffffff';
        document.getElementById('mod-title').textContent = 'Edit Package';
        Modal.open('mod-pkg');
        updateCalculations();
    }

    function savePkg() {
        var id = document.getElementById('f-id').value;
        var data = {
            packageName: document.getElementById('f-name').value,
            planType: document.getElementById('f-type').value,
            state: document.getElementById('f-state').value,
            district: document.getElementById('f-district').value,
            price: parseInt(document.getElementById('f-price').value),
            durationDays: parseInt(document.getElementById('f-days').value),
            discount: parseFloat(document.getElementById('f-discount').value) || 0,
            gst: parseFloat(document.getElementById('f-gst').value) || 0,
            description: document.getElementById('f-desc').value,
            isActive: document.getElementById('f-active').checked,
            color: document.getElementById('f-color').value
        };

        var req = id ? API.put('/api/admin/packages/'+id, data) : API.post('/api/admin/packages', data);
        req.then(function() {
            Toast.ok('Package saved');
            Modal.close('mod-pkg');
            loadPackages();
        }).catch(function(e) { Toast.err(e.message); });
    }

    function deletePkg(id) {
        if (!confirm('Are you sure you want to delete this package? This action cannot be undone.')) return;
        API.del('/api/admin/packages/' + id).then(function() {
            Toast.ok('Package deleted');
            loadPackages();
        }).catch(function(e) { Toast.err(e.message); });
    }

    function updateCalculations() {
        var basePrice = parseFloat(document.getElementById('f-price').value) || 0;
        var discountAmt = parseFloat(document.getElementById('f-discount').value) || 0;
        var gstPercent = parseFloat(document.getElementById('f-gst').value) || 0;

        var discountedPrice = Math.max(0, basePrice - discountAmt);
        var gstAmt = discountedPrice * (gstPercent / 100.0);
        var totalPrice = discountedPrice + gstAmt;

        document.getElementById('calc-base').textContent = '₹' + basePrice.toFixed(2);
        document.getElementById('calc-discount').textContent = '-₹' + discountAmt.toFixed(2);
        document.getElementById('calc-discounted').textContent = '₹' + discountedPrice.toFixed(2);
        document.getElementById('calc-gst').textContent = '+₹' + gstAmt.toFixed(2);
        document.getElementById('calc-total').textContent = '₹' + totalPrice.toFixed(2);
    }
    
    function esc(s) {
        if (!s) return '';
        return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }
</script>
</body>
</html>
