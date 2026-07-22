<header class="topbar">
    <div style="display: flex; align-items: center; gap: 16px;">
        <button id="sidebarToggle" class="btn-menu-toggle" style="padding: 6px; border-radius: 6px; cursor: pointer; color: var(--text-2); background: rgba(0,0,0,0.03); border: none;">
            <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="3" y1="12" x2="21" y2="12"></line><line x1="3" y1="6" x2="21" y2="6"></line><line x1="3" y1="18" x2="21" y2="18"></line></svg>
        </button>
        <div class="topbar-logo-wrap">
            <img src="${pageContext.request.contextPath}/static/images/logo.png" alt="Logo" class="topbar-logo">
        </div>
        <div class="topbar-search">
            <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="color: #94a3b8"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
            <input type="text" id="universalSearchInput" placeholder="Search leads, contractors..." autocomplete="off">
            <div id="universalSearchResults" class="topbar-search-results"></div>
            <div id="topbar-title" style="display:none"></div>
        </div>
    </div>
    <div class="topbar-right">

        <div class="topbar-notif" style="position: relative;">
            <div id="topbarBellIcon" style="cursor: pointer; display: inline-block;">
                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="color: #64748b"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
                <span class="notif-ping" id="notifBadge" style="display:none; position: absolute; top: -5px; right: -5px; background: #ef4444; color: white; border-radius: 50%; font-size: 10px; width: 16px; height: 16px; text-align: center; line-height: 16px; font-weight: bold;">0</span>
            </div>
            
            <div id="notifDropdown" class="notif-dropdown" style="display: none; position: absolute; right: 0; top: 100%; margin-top: 10px; width: 320px; background: white; border-radius: 8px; box-shadow: 0 10px 25px rgba(0,0,0,0.1); border: 1px solid #e2e8f0; z-index: 1000; overflow: hidden;">
                <div style="padding: 12px 16px; border-bottom: 1px solid #e2e8f0; font-weight: 600; color: #0f172a; display: flex; justify-content: space-between;">
                    Messages <span id="notifCountText" style="color: #64748b; font-size: 12px; font-weight: 400;">0 unread</span>
                </div>
                <div style="padding: 8px 16px; border-bottom: 1px solid #e2e8f0; background: #f8fafc;">
                    <input type="text" id="notifSearchInput" placeholder="Search lead ID, customer, contractor..." style="width: 100%; padding: 6px 12px; border: 1px solid #cbd5e1; border-radius: 4px; font-size: 13px; outline: none;">
                </div>
                <div id="notifList" style="max-height: 350px; overflow-y: auto;">
                    <!-- Notifications will be injected here -->
                    <div style="padding: 16px; text-align: center; color: #94a3b8; font-size: 14px;">No new messages</div>
                </div>
            </div>
        </div>

        <div class="topbar-sep"></div>
        <div class="topbar-avatar" id="topbar-avatar">A</div>
        <div class="topbar-user">
            <span class="name" id="topbar-name">—</span>
            <span class="role" id="topbar-role">—</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/logout" class="btn-logout" style="margin-left: 10px;">Logout</a>
    </div>
</header>
<script>
    document.addEventListener("DOMContentLoaded", function() {
        const sidebarToggle = document.getElementById('sidebarToggle');
        const sidebarOverlay = document.getElementById('sidebarOverlay');
        
        function toggleSidebar() {
            if (window.innerWidth > 1024) {
                const isCollapsed = document.documentElement.classList.toggle('sidebar-collapsed');
                localStorage.setItem('sidebar-collapsed', isCollapsed ? 'true' : 'false');
            } else {
                document.body.classList.toggle('sidebar-open');
            }
        }

        if (sidebarToggle) {
            sidebarToggle.addEventListener('click', toggleSidebar);
        }

        if (sidebarOverlay) {
            sidebarOverlay.addEventListener('click', function() {
                document.body.classList.remove('sidebar-open');
            });
        }

        // Collapsed Sidebar Tooltips
        let tooltipEl = null;
        document.addEventListener('mouseover', function(e) {
            if (!document.documentElement.classList.contains('sidebar-collapsed')) return;
            
            const item = e.target.closest('.sb-item');
            if (!item) return;

            const title = item.getAttribute('data-title');
            if (!title) return;

            if (!tooltipEl) {
                tooltipEl = document.createElement('div');
                tooltipEl.id = 'sidebar-tooltip';
                tooltipEl.style.cssText = `
                    position: fixed;
                    z-index: 9999;
                    background: rgba(15, 23, 42, 0.95);
                    color: #ffffff;
                    padding: 6px 12px;
                    font-size: 12px;
                    font-weight: 600;
                    border-radius: 8px;
                    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
                    pointer-events: none;
                    opacity: 0;
                    transform: translateX(-5px);
                    transition: opacity 0.15s ease, transform 0.15s ease;
                    white-space: nowrap;
                    border: 1px solid rgba(255, 255, 255, 0.08);
                    backdrop-filter: blur(8px);
                `;
                document.body.appendChild(tooltipEl);
            }

            tooltipEl.textContent = title;
            const rect = item.getBoundingClientRect();
            
            // Position tooltip next to the hovered item
            tooltipEl.style.left = (rect.right + 12) + 'px';
            tooltipEl.style.top = (rect.top + (rect.height - tooltipEl.offsetHeight) / 2) + 'px';
            
            // Trigger animation
            requestAnimationFrame(() => {
                tooltipEl.style.opacity = '1';
                tooltipEl.style.transform = 'translateX(0)';
            });
        });

        document.addEventListener('mouseout', function(e) {
            if (tooltipEl && (!e.relatedTarget || !e.relatedTarget.closest('.sb-item'))) {
                tooltipEl.style.opacity = '0';
                tooltipEl.style.transform = 'translateX(-5px)';
            }
        });

        // Mobile Tabs Logic
        document.addEventListener('click', function(e) {
            if (e.target.classList.contains('mobile-tab-btn')) {
                const targetId = e.target.getAttribute('data-target');
                if (!targetId) return;

                // Remove active class from all buttons in this nav
                const nav = e.target.closest('.mobile-tabs-nav');
                nav.querySelectorAll('.mobile-tab-btn').forEach(btn => btn.classList.remove('active'));
                
                // Add active class to clicked button
                e.target.classList.add('active');

                // Hide all panes
                document.querySelectorAll('.mobile-tab-pane').forEach(pane => pane.classList.remove('active'));
                
                // Show target pane
                const targetPane = document.getElementById(targetId);
                if (targetPane) targetPane.classList.add('active');
            }
        });
        
        // Notification logic is handled by admin.js initNotifications()
    });
</script>