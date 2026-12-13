<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Java175 OA 办公自动化系统登录">
    <title>登录 · OA 工作台</title>
    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">
</head>
<body class="oa-login-body">
<main class="oa-login-page">
    <section class="oa-login-brand" aria-label="OA 办公自动化系统">
        <div class="oa-brand-mark">OA</div>
        <div class="oa-brand-copy">
            <p class="oa-brand-kicker">Java175 Workspace</p>
            <h1>让日常办公<br>更清晰、更高效</h1>
            <p>部门、员工、邮件、考勤与流程，一个工作台统一管理。</p>
            <ul class="oa-brand-list">
                <li><i class="fa fa-check-circle"></i> 组织与人员信息统一维护</li>
                <li><i class="fa fa-check-circle"></i> 邮件、日程与考勤集中处理</li>
                <li><i class="fa fa-check-circle"></i> 项目与审批流程清晰可追踪</li>
            </ul>
        </div>
        <p class="oa-brand-footer">Java175 OA · Windows 本地运行版</p>
    </section>

    <section class="oa-login-panel" aria-label="账号登录">
        <div class="oa-login-card">
            <div class="oa-login-mobile-brand" aria-hidden="true">OA</div>
            <p class="oa-login-kicker">欢迎回来</p>
            <h2>登录 OA 工作台</h2>
            <p class="oa-login-subtitle">请输入你的账号和密码</p>

            <c:if test="${not empty msg}">
                <div class="oa-alert" role="alert"><c:out value="${msg}"/></div>
            </c:if>

            <form class="oa-login-form" role="form" action="${pageContext.request.contextPath}/login.do?method=login" method="post">
                <div class="oa-field">
                    <label for="userid">账号</label>
                    <div class="oa-input-wrap">
                        <i class="fa fa-user" aria-hidden="true"></i>
                        <input id="userid" name="userid" type="text" class="form-control" autocomplete="username" placeholder="请输入账号" required>
                    </div>
                </div>
                <div class="oa-field">
                    <label for="psd">密码</label>
                    <div class="oa-input-wrap">
                        <i class="fa fa-lock" aria-hidden="true"></i>
                        <input id="psd" name="psd" type="password" class="form-control" autocomplete="current-password" placeholder="请输入密码" required>
                        <button type="button" class="oa-toggle-password" data-target="psd" aria-label="显示密码" aria-pressed="false">
                            <i class="fa fa-eye" aria-hidden="true"></i>
                        </button>
                    </div>
                </div>
                <div class="oa-login-meta">
                    <a href="${pageContext.request.contextPath}/getPswd.jsp">忘记密码？</a>
                </div>
                <button type="submit" class="oa-login-submit">
                    登录 <i class="fa fa-arrow-right" aria-hidden="true"></i>
                </button>
            </form>

            <div class="oa-demo-account">
                <span>演示账号</span><code>admin</code><span>/</span><code>123456</code>
            </div>
        </div>
        <p class="oa-login-copyright">© 2026 Java175 OA</p>
    </section>
</main>
<script>
    document.querySelectorAll('.oa-toggle-password').forEach(function (button) {
        button.addEventListener('click', function () {
            var input = document.getElementById(button.getAttribute('data-target'));
            var show = input.type === 'password';
            input.type = show ? 'text' : 'password';
            button.setAttribute('aria-pressed', show ? 'true' : 'false');
            button.setAttribute('aria-label', show ? '隐藏密码' : '显示密码');
            button.innerHTML = '<i class="fa ' + (show ? 'fa-eye-slash' : 'fa-eye') + '" aria-hidden="true"></i>';
        });
    });
</script>
</body>
</html>
