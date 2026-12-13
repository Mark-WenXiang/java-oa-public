<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>项目详情</title>
    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">
</head>
<body class="gray-bg">
<div class="wrapper wrapper-content">
    <div class="row">
        <div class="col-sm-8">
            <div class="ibox">
                <div class="ibox-title">
                    <div>
                        <h3 class="oa-page-title"><c:out value="${project.pname}"/></h3>
                        <p class="oa-page-subtitle">项目编号 <c:out value="${project.pid}"/></p>
                    </div>
                    <div class="ibox-tools">
                        <a class="btn btn-white btn-sm" href="${pageContext.request.contextPath}/project.do?method=list">
                            <i class="fa fa-arrow-left" aria-hidden="true"></i> 返回列表
                        </a>
                        <c:if test="${sessionScope.MyPositionID == '1' || sessionScope.MyPositionID == '2' || sessionScope.MyPositionID == '3'}">
                            <a class="btn btn-primary btn-sm"
                               href="${pageContext.request.contextPath}/project.do?method=updateView&pid=${project.pid}">
                                <i class="fa fa-pencil" aria-hidden="true"></i> 编辑项目
                            </a>
                        </c:if>
                    </div>
                </div>
                <div class="ibox-content">
                    <div class="oa-profile-row">
                        <span>项目状态</span>
                        <strong>
                            <c:choose>
                                <c:when test="${project.state == '1'}"><span class="label label-success">已完成</span></c:when>
                                <c:when test="${project.state == '2'}"><span class="label label-default">已取消</span></c:when>
                                <c:otherwise><span class="label label-primary">进行中</span></c:otherwise>
                            </c:choose>
                        </strong>
                    </div>
                    <div class="oa-profile-row">
                        <span>当前进度</span>
                        <strong>${empty project.rate ? 0 : project.rate}%</strong>
                    </div>
                    <div class="progress">
                        <div class="progress-bar" role="progressbar"
                             style="width: ${empty project.rate ? 0 : project.rate}%"
                             aria-valuenow="${empty project.rate ? 0 : project.rate}"
                             aria-valuemin="0" aria-valuemax="100"></div>
                    </div>
                    <div class="oa-profile-row">
                        <span>项目奖金</span>
                        <strong>￥<fmt:formatNumber value="${empty project.bonus ? 0 : project.bonus}" maxFractionDigits="0"/></strong>
                    </div>
                    <div class="oa-profile-row">
                        <span>创建时间</span>
                        <strong><fmt:formatDate value="${project.createtime}" pattern="yyyy-MM-dd HH:mm"/></strong>
                    </div>
                    <div class="oa-profile-row">
                        <span>更新时间</span>
                        <strong><fmt:formatDate value="${project.updatetime}" pattern="yyyy-MM-dd HH:mm"/></strong>
                    </div>
                    <div class="m-t-md">
                        <strong>项目简介</strong>
                        <p class="m-t-xs text-muted"><c:out value="${empty project.cont ? '暂无简介' : project.cont}"/></p>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-sm-4">
            <div class="ibox">
                <div class="ibox-title">
                    <div>
                        <h3 class="oa-page-title">项目成员</h3>
                        <p class="oa-page-subtitle">共 ${fn:length(members)} 人</p>
                    </div>
                </div>
                <div class="ibox-content">
                    <c:if test="${empty members}">
                        <div class="oa-empty">
                            <i class="fa fa-users" aria-hidden="true"></i>
                            暂无项目成员
                        </div>
                    </c:if>
                    <c:forEach items="${members}" var="member">
                        <div class="oa-profile-row">
                            <span><c:out value="${member.username}"/></span>
                            <strong class="text-muted">
                                <c:out value="${empty member.positionname ? '成员' : member.positionname}"/>
                            </strong>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
