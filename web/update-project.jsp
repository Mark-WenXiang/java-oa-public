<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>编辑项目</title>
    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">
</head>
<body class="gray-bg">
<div class="wrapper wrapper-content">
    <div class="row">
        <div class="col-sm-10 col-sm-offset-1">
            <div class="ibox">
                <div class="ibox-title">
                    <div>
                        <h3 class="oa-page-title">编辑项目</h3>
                        <p class="oa-page-subtitle">更新项目进度、状态与成员</p>
                    </div>
                </div>
                <div class="ibox-content">
                    <c:if test="${not empty errorMessage}">
                        <div class="oa-alert" role="alert"><c:out value="${errorMessage}"/></div>
                    </c:if>

                    <form method="post" class="form-horizontal"
                          action="${pageContext.request.contextPath}/project.do?method=update">
                        <input type="hidden" name="pid" value="${project.pid}">

                        <div class="form-group">
                            <label class="col-sm-2 control-label">项目编号</label>
                            <div class="col-sm-10">
                                <p class="form-control-static"><c:out value="${project.pid}"/></p>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="pname">项目名称</label>
                            <div class="col-sm-10">
                                <input id="pname" name="pname" type="text" class="form-control"
                                       value="${fn:escapeXml(project.pname)}" required maxlength="255">
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="cont">项目简介</label>
                            <div class="col-sm-10">
                                <textarea id="cont" name="cont" class="form-control" rows="3"
                                          maxlength="255"><c:out value="${project.cont}"/></textarea>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="rate">当前进度</label>
                            <div class="col-sm-3">
                                <input id="rate" name="rate" type="number" class="form-control"
                                       value="${empty project.rate ? 0 : project.rate}" min="0" max="100">
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="bonus">项目奖金</label>
                            <div class="col-sm-3">
                                <input id="bonus" name="bonus" type="number" class="form-control"
                                       value="${empty project.bonus ? 0 : project.bonus}" min="0">
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="state">项目状态</label>
                            <div class="col-sm-3">
                                <select id="state" name="state" class="form-control">
                                    <option value="0" ${project.state == '0' ? 'selected' : ''}>进行中</option>
                                    <option value="1" ${project.state == '1' ? 'selected' : ''}>已完成</option>
                                    <option value="2" ${project.state == '2' ? 'selected' : ''}>已取消</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="members">项目成员</label>
                            <div class="col-sm-10">
                                <select id="members" name="members" class="form-control" multiple size="8">
                                    <c:forEach items="${userList}" var="user">
                                        <c:choose>
                                            <c:when test="${memberSelected[user.userid]}">
                                                <option value="${user.userid}" selected>
                                                    <c:out value="${user.username}"/>
                                                    <c:if test="${not empty user.departmentname}">（<c:out value="${user.departmentname}"/>）</c:if>
                                                </option>
                                            </c:when>
                                            <c:otherwise>
                                                <option value="${user.userid}">
                                                    <c:out value="${user.username}"/>
                                                    <c:if test="${not empty user.departmentname}">（<c:out value="${user.departmentname}"/>）</c:if>
                                                </option>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:forEach>
                                </select>
                                <span class="help-block">按住 Ctrl 可多选；当前登录用户会自动保留在项目中</span>
                            </div>
                        </div>

                        <div class="form-group">
                            <div class="col-sm-4 col-sm-offset-2">
                                <button class="btn btn-primary" type="submit">保存修改</button>
                                <a class="btn btn-white" href="${pageContext.request.contextPath}/project.do?method=detail&pid=${project.pid}">取消</a>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
