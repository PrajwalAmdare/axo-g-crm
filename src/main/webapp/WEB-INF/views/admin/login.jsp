<%@ page contentType="text/html;charset=UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <%@ include file="/WEB-INF/views/layout/head.jsp" %>
            <title>Login — AXO-G CRM</title>
    </head>

    <body>

        <div class="login-page">
            <div class="login-box">

                <div class="login-logo">
                    <div class="brand">AXO-G CRM</div>
                    <div class="sub">House Maker Service — Admin Panel</div>
                    <div class="divider"></div>
                </div>

                <% if ("true".equals(request.getParameter("error"))) { %>
                    <div class="login-alert error">
                        <span>&#10060;</span> Invalid username or password
                    </div>
                    <% } %>

                        <% if ("true".equals(request.getParameter("logout"))) { %>
                            <div class="login-alert success">
                                <span>&#10003;</span> You have been logged out
                            </div>
                            <% } %>

                                <form method="post" action="/admin/login-process" id="loginForm">

                                    <div class="login-field">
                                        <label for="username">Username</label>
                                        <input type="text" id="username" name="username"
                                            placeholder="Enter your username" autocomplete="username" required
                                            autofocus>
                                    </div>

                                    <div class="login-field">
                                        <label for="password">Password</label>
                                        <input type="password" id="password" name="password"
                                            placeholder="Enter your password" autocomplete="current-password" required>
                                    </div>

                                    <button type="submit" class="login-btn" id="loginBtn">
                                        Sign In
                                    </button>

                                </form>

                                <div class="login-footer">
                                    AXO-G House Maker Service &copy; 2026
                                </div>

            </div>
        </div>

        <script>
            document.getElementById('loginForm').addEventListener('submit', function () {
                var btn = document.getElementById('loginBtn');
                btn.disabled = true;
                btn.textContent = 'Signing in...';
            });
        </script>

    </body>

    </html>