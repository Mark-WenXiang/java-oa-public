<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="status" value="${not empty errorStatus ? errorStatus : (not empty requestScope['javax.servlet.error.status_code'] ? requestScope['javax.servlet.error.status_code'] : 500)}"/>
<c:set var="message" value="${not empty errorMessage ? errorMessage : (not empty requestScope['javax.servlet.error.message'] ? requestScope['javax.servlet.error.message'] : '页面暂时无法访问')}"/>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>页面异常 · OA</title>
    <link rel="shortcut icon" href="favicon.ico">
    <link href="${pageContext.request.contextPath}/css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css?v=oa-1.0" rel="stylesheet">
</head>
<body class="oa-home-body">
<main class="oa-error-page">
    <section class="oa-error-card" role="alert">
        <div class="oa-error-icon" aria-hidden="true">
            <i class="fa ${status == 404 ? 'fa-map-signs' : 'fa-exclamation-triangle'}"></i>
        </div>
        <p class="oa-error-kicker">发生了一点问题</p>
        <div class="oa-error-code"><c:out value="${status}"/></div>
        <h1>${status == 404 ? '页面不存在' : '页面暂时无法访问'}</h1>
        <p class="oa-error-message"><c:out value="${message}"/></p>
        <div class="oa-error-actions">
            <button type="button" class="btn btn-white" onclick="history.back()">
                <i class="fa fa-arrow-left" aria-hidden="true"></i> 返回上一页
            </button>
            <c:choose>
                <c:when test="${not empty sessionScope.login}">
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/index_all.jsp">
                        <i class="fa fa-home" aria-hidden="true"></i> 返回工作台
                    </a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/index.jsp">
                        <i class="fa fa-sign-in" aria-hidden="true"></i> 返回登录
                    </a>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</main>
</body>
</html>
