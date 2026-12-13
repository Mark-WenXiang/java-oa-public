<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>工作台 · OA</title>
    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">
</head>
<body class="oa-home-body">
<div class="oa-home">
    <header class="oa-home-header">
        <div>
            <p class="oa-eyebrow">工作台</p>
            <h1>你好，<c:out value="${sessionScope.login.userid}" default="访客"/></h1>
            <p>今天是 <fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyy年MM月dd日 EEEE"/></p>
        </div>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/user.do?method=toAddView">
            <i class="fa fa-plus" aria-hidden="true"></i> 新增员工
        </a>
    </header>

    <section class="oa-quick-grid" aria-label="快捷操作">
        <a class="oa-quick-card" href="${pageContext.request.contextPath}/user.do?method=toAddView">
            <span class="oa-quick-icon"><i class="fa fa-user-plus" aria-hidden="true"></i></span>
            <span><h3>新增员工</h3><p>维护人员与账号信息</p></span>
        </a>
        <a class="oa-quick-card" href="${pageContext.request.contextPath}/dep.do?method=toAddView">
            <span class="oa-quick-icon"><i class="fa fa-sitemap" aria-hidden="true"></i></span>
            <span><h3>新建部门</h3><p>完善组织架构</p></span>
        </a>
        <a class="oa-quick-card" href="${pageContext.request.contextPath}/email.do?method=sendEmailView">
            <span class="oa-quick-icon"><i class="fa fa-envelope-o" aria-hidden="true"></i></span>
            <span><h3>写邮件</h3><p>发起内部沟通</p></span>
        </a>
        <a class="oa-quick-card" href="${pageContext.request.contextPath}/attendance.do?method=allView">
            <span class="oa-quick-icon"><i class="fa fa-clock-o" aria-hidden="true"></i></span>
            <span><h3>考勤打卡</h3><p>查看今日出勤状态</p></span>
        </a>
    </section>

    <div class="oa-home-grid">
        <section class="oa-panel" aria-labelledby="module-title">
            <div class="oa-panel-header">
                <h2 id="module-title">常用功能</h2>
                <span>快速进入业务模块</span>
            </div>
            <div class="oa-module-grid">
                <a class="oa-module-link" href="${pageContext.request.contextPath}/user.do?method=userList"><i class="fa fa-users" aria-hidden="true"></i> 员工管理</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/dep.do?method=depList"><i class="fa fa-building-o" aria-hidden="true"></i> 部门管理</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/customer.do?method=customerView"><i class="fa fa-handshake-o" aria-hidden="true"></i> 客户管理</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/email.do?method=allView"><i class="fa fa-inbox" aria-hidden="true"></i> 内部邮件</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/schedule.do?method=allView"><i class="fa fa-calendar" aria-hidden="true"></i> 我的日程</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/wages.do?method=myList"><i class="fa fa-credit-card" aria-hidden="true"></i> 我的工资</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/all-projects.jsp"><i class="fa fa-briefcase" aria-hidden="true"></i> 项目协作</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/ProApply.do?method=proAppplyList"><i class="fa fa-file-text-o" aria-hidden="true"></i> 我的申请</a>
                <a class="oa-module-link" href="${pageContext.request.contextPath}/ProcessAudit.do?method=processAuditList"><i class="fa fa-check-square-o" aria-hidden="true"></i> 流程审核</a>
            </div>
        </section>

        <aside class="oa-panel" aria-labelledby="profile-title">
            <div class="oa-panel-header">
                <h2 id="profile-title">账号信息</h2>
                <span>当前登录</span>
            </div>
            <div class="oa-profile-content">
                <div class="oa-profile-row"><span>登录账号</span><strong><c:out value="${sessionScope.login.userid}" default="—"/></strong></div>
                <div class="oa-profile-row"><span>职位编号</span><strong><c:out value="${sessionScope.MyPositionID}" default="—"/></strong></div>
                <div class="oa-profile-row"><span>登录状态</span><strong><span class="label label-success">已登录</span></strong></div>
                <div class="oa-profile-row"><span>系统版本</span><strong>v1.0</strong></div>
            </div>
        </aside>
    </div>

    <section class="oa-panel" aria-labelledby="todo-title">
        <div class="oa-panel-header">
            <h2 id="todo-title">待办事项</h2>
            <a href="${pageContext.request.contextPath}/ProApply.do?method=proAppplyList">查看我的申请 <i class="fa fa-angle-right" aria-hidden="true"></i></a>
        </div>
        <div class="oa-todo-content">
            <i class="fa fa-check-square-o" aria-hidden="true"></i>
            <p>暂无待办事项，你可以从上方快捷入口开始处理工作。</p>
            <a class="btn btn-white btn-sm" href="${pageContext.request.contextPath}/ProApply.do?method=proAppplyList">查看申请记录</a>
        </div>
    </section>
</div>
</body>
</html>
