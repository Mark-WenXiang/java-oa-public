<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>所有项目</title>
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
                <h3 class="oa-page-title">所有项目</h3>
                <p class="oa-page-subtitle">查看项目进度、成员与状态</p>
            </div>
            <c:if test="${sessionScope.MyPositionID == '1' || sessionScope.MyPositionID == '2' || sessionScope.MyPositionID == '3'}">
                <div class="ibox-tools">
                    <a href="${pageContext.request.contextPath}/project.do?method=toAddView" class="btn btn-primary btn-sm">
                        <i class="fa fa-plus" aria-hidden="true"></i> 新建项目
                    </a>
                </div>
            </c:if>
        </div>
        <div class="ibox-content">
            <form method="get" class="form-horizontal"
                  action="${pageContext.request.contextPath}/project.do">
                <input type="hidden" name="method" value="list">
                <div class="input-group">
                    <input type="text" name="sch" class="form-control" placeholder="搜索项目编号、名称或简介" aria-label="搜索项目">
                    <span class="input-group-btn">
                        <button type="submit" class="btn btn-primary">
                            <i class="fa fa-search" aria-hidden="true"></i> 搜索
                        </button>
                    </span>
                </div>
            </form>

            <div class="table-responsive">
                <table class="table table-stripped" aria-label="项目列表">
                    <thead>
                    <tr>
                        <th>项目编号</th>
                        <th>项目名称</th>
                        <th>状态</th>
                        <th>进度</th>
                        <th>成员</th>
                        <th>创建日期</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:if test="${empty page.list}">
                        <tr>
                            <td colspan="7" class="oa-empty">
                                <i class="fa fa-briefcase" aria-hidden="true"></i>
                                暂无项目数据
                            </td>
                        </tr>
                    </c:if>
                    <c:forEach items="${page.list}" var="project">
                        <tr>
                            <td><c:out value="${project.pid}"/></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/project.do?method=detail&pid=${project.pid}">
                                    <c:out value="${project.pname}"/>
                                </a>
                                <br>
                                <small class="text-muted"><c:out value="${project.cont}"/></small>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${project.state == '1'}"><span class="label label-success">已完成</span></c:when>
                                    <c:when test="${project.state == '2'}"><span class="label label-default">已取消</span></c:when>
                                    <c:otherwise><span class="label label-primary">进行中</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td style="min-width: 130px;">
                                <div class="progress progress-mini" style="margin-bottom: 4px;">
                                    <div class="progress-bar" role="progressbar"
                                         style="width: ${empty project.rate ? 0 : project.rate}%"
                                         aria-valuenow="${empty project.rate ? 0 : project.rate}"
                                         aria-valuemin="0" aria-valuemax="100"></div>
                                </div>
                                <small class="text-muted">${empty project.rate ? 0 : project.rate}%</small>
                            </td>
                            <td class="text-muted"><c:out value="${empty project.memberNames ? '暂无成员' : project.memberNames}"/></td>
                            <td class="text-nowrap">
                                <fmt:formatDate value="${project.createtime}" pattern="yyyy-MM-dd"/>
                            </td>
                            <td class="center text-nowrap">
                                <a href="${pageContext.request.contextPath}/project.do?method=detail&pid=${project.pid}"
                                   class="btn btn-white btn-sm"><i class="fa fa-eye" aria-hidden="true"></i> 查看</a>
                                <c:if test="${sessionScope.MyPositionID == '1' || sessionScope.MyPositionID == '2' || sessionScope.MyPositionID == '3'}">
                                    <a href="${pageContext.request.contextPath}/project.do?method=updateView&pid=${project.pid}"
                                       class="btn btn-white btn-sm"><i class="fa fa-pencil" aria-hidden="true"></i> 编辑</a>
                                    <a href="${pageContext.request.contextPath}/project.do?method=delete&pid=${project.pid}"
                                       class="btn btn-white btn-sm"
                                       onclick="return confirm('确认删除该项目？');">
                                        <i class="fa fa-trash-o" aria-hidden="true"></i> 删除
                                    </a>
                                </c:if>
                            </td>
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
