<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>审计日志</title>
    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">
</head>
<body class="gray-bg">
<div class="wrapper wrapper-content">
    <div class="ibox">
        <div class="ibox-title">
            <div>
                <h3 class="oa-page-title">审计日志</h3>
                <p class="oa-page-subtitle">记录用户请求的状态、耗时与来源</p>
            </div>
            <div class="ibox-tools">
                <a class="btn btn-white btn-sm" href="${pageContext.request.contextPath}/auditLog.do?method=list">
                    <i class="fa fa-refresh" aria-hidden="true"></i> 刷新
                </a>
            </div>
        </div>
        <div class="ibox-content">
            <div class="table-responsive">
                <table class="table table-stripped" aria-label="审计日志列表">
                    <thead>
                    <tr>
                        <th>时间</th>
                        <th>用户</th>
                        <th>方法</th>
                        <th>请求路径</th>
                        <th>状态</th>
                        <th>耗时</th>
                        <th>IP</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:if test="${empty page.list}">
                        <tr>
                            <td colspan="7" class="oa-empty">
                                <i class="fa fa-history" aria-hidden="true"></i>
                                暂无审计日志
                            </td>
                        </tr>
                    </c:if>
                    <c:forEach items="${page.list}" var="log">
                        <tr>
                            <td class="text-nowrap">
                                <fmt:formatDate value="${log.createdAt}" pattern="yyyy-MM-dd HH:mm:ss"/>
                            </td>
                            <td><c:out value="${log.userid}" default="-"/></td>
                            <td><span class="label label-info"><c:out value="${log.method}"/></span></td>
                            <td class="oa-audit-uri"><c:out value="${log.uri}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${log.status >= 500}">
                                        <span class="label label-danger">${log.status}</span>
                                    </c:when>
                                    <c:when test="${log.status >= 400}">
                                        <span class="label label-warning">${log.status}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="label label-success">${log.status}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-nowrap">${log.durationMs} ms</td>
                            <td class="text-nowrap"><c:out value="${log.ip}" default="-"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
            <jsp:include page="/commons/pagination.jsp"/>
        </div>
    </div>
</div>
</body>
</html>
