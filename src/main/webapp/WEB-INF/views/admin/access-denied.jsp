<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Access Denied — AXO-G CRM</title>
    </head>

    <body>
        <div class="login-page">
            <div class="login-box" style="text-align:center">
                <div style="font-size:52px;margin-bottom:16px">&#128683;</div>
                <div class="brand" style="font-size:22px;color:#ef4444;margin-bottom:8px">
                    Access Denied
                </div>
                <p style="color:var(--text-2);font-size:14px;line-height:1.6;margin-bottom:20px">
                    Your IP address is not whitelisted to access the AXO-G CRM admin panel.
                    <br><br>
                    <strong>Your IP:</strong>
                    <code style="background:#f1f5f9;padding:3px 8px;border-radius:4px">
        <%= request.getParameter("ip") != null
             ? request.getParameter("ip") : "Unknown" %>
      </code>
                </p>
                <p style="color:var(--text-2);font-size:13px;margin-bottom:24px">
                    Contact your system administrator to whitelist your IP address.
                </p>
                <a href="/admin/login" style="background:var(--primary);color:#fff;padding:10px 24px;
              border-radius:6px;font-size:14px;font-weight:600">
                    Back to Login
                </a>
                <div class="login-footer" style="margin-top:24px">
                    AXO-G House Maker Service &copy; 2026
                </div>
            </div>
        </div>
    </body>

    </html>