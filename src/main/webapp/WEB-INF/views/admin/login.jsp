<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jsp" %>
        <title>Login — AXO-G CRM</title>
    <style>
        body {
            display: flex;
            align-items: center;
            justify-content: center;
            height: 100vh;
            background: #f8fafc !important;
            background-image: radial-gradient(at 0% 0%, rgba(99, 102, 241, 0.1) 0px, transparent 50%),
                radial-gradient(at 100% 100%, rgba(168, 85, 247, 0.1) 0px, transparent 50%) !important;
            margin: 0;
        }
    
        .login-box {
            width: 100%;
            max-width: 400px;
            padding: 40px;
            background: rgba(255, 255, 255, 0.8) !important;
            backdrop-filter: blur(12px);
            -webkit-backdrop-filter: blur(12px);
            border: 1px solid rgba(255, 255, 255, 0.9);
            border-radius: 24px;
            box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.1);
            text-align: center;
            animation: slideUp 0.6s ease-out;
        }
    
        @keyframes slideUp {
            from {
                opacity: 0;
                transform: translateY(20px);
            }
    
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
    
        .login-logo {
            font-size: 32px;
            font-weight: 900;
            background: linear-gradient(135deg, #4f46e5 0%, #a855f7 100%);
            -webkit-background-clip: text;
            background-clip: text;
            -webkit-text-fill-color: transparent;
            letter-spacing: -1.5px;
            margin-bottom: 8px;
        }
    
        .login-sub {
            color: #64748b;
            font-size: 14px;
            margin-bottom: 30px;
            letter-spacing: 1px;
        }
    
        .login-field {
            margin-bottom: 20px;
            text-align: left;
        }
    
        .login-field label {
            display: block;
            font-size: 12px;
            font-weight: 700;
            color: #475569;
            text-transform: uppercase;
            margin-bottom: 8px;
        }
    
        .login-field input {
            width: 100%;
            padding: 12px 16px;
            border-radius: 12px;
            border: 1px solid #e2e8f0;
            background: #fff;
            font-size: 15px;
            transition: all 0.2s;
            outline: none;
        }
    
        .login-field input:focus {
            border-color: #6366f1;
            box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.1);
        }
    
        .btn-login {
            width: 100%;
            padding: 14px;
            border-radius: 12px;
            background: #6366f1;
            color: #fff;
            font-weight: 700;
            border: none;
            cursor: pointer;
            transition: all 0.2s;
            margin-top: 10px;
            box-shadow: 0 10px 15px -3px rgba(99, 102, 241, 0.3);
        }
    
        .btn-login:hover {
            background: #4f46e5;
            transform: translateY(-2px);
        }
    
        .login-alert {
            padding: 12px;
            border-radius: 12px;
            font-size: 13px;
            font-weight: 600;
            margin-bottom: 20px;
        }
    
        .login-alert.error {
            background: #fee2e2;
            color: #991b1b;
        }
    
        .login-alert.success {
            background: #dcfce7;
            color: #166534;
        }
    </style>
</head>
<body>
    <div class="login-box">
        <div style="display: flex; justify-content: center; align-items: center; margin-bottom: 30px;">
            <img src="${pageContext.request.contextPath}/static/images/logo.png" alt="Logo" style="height: 150px; width: auto;">
        </div>

        <% if ("true".equals(request.getParameter("error"))) { %>
            <div class="login-alert error">Invalid username or password</div>
            <% } %>
        <% if ("true".equals(request.getParameter("logout"))) { %>
            <div class="login-alert success">Logged out successfully</div>
            <% } %>

        <form method="post" action="${pageContext.request.contextPath}/admin/login-process">
            <div class="login-field">
                <label>Username</label>
                <input type="text" name="username" placeholder="Enter username" required autofocus>
                </div>
            <div class="login-field">
                <label>Password</label>
                <input type="password" name="password" placeholder="••••••••" required>
                </div>
            <button type="submit" class="btn-login">Sign In</button>
            </form>
        <div style="margin-top: 30px; font-size: 11px; color: #94a3b8; font-weight: 600;">
            SECURE ACCESS &middot; AXO-G CRM v2.0
        </div>
        </div>
</body>
</html>