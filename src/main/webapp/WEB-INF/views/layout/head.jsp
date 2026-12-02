<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<link rel="apple-touch-icon" sizes="180x180" href="${pageContext.request.contextPath}/static/apple-touch-icon.png">
<link rel="icon" type="image/png" sizes="32x32" href="${pageContext.request.contextPath}/static/favicon-32x32.png">
<link rel="icon" type="image/png" sizes="16x16" href="${pageContext.request.contextPath}/static/favicon-16x16.png">
<link rel="manifest" href="${pageContext.request.contextPath}/static/site.webmanifest">
<link rel="shortcut icon" href="${pageContext.request.contextPath}/static/favicon.ico">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/admin.css?v=2.4">
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/modern-plus.css?v=2.2">
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
    window.CONTEXT_PATH = '${pageContext.request.contextPath}';
    if (localStorage.getItem('sidebar-collapsed') === 'true' && window.innerWidth > 1024) {
        document.documentElement.classList.add('sidebar-collapsed');
    }
    if (window.self !== window.top) {
        document.documentElement.classList.add('in-iframe');
    }
</script>