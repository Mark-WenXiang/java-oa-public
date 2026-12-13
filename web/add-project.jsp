<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>新建项目</title>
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
                        <h3 class="oa-page-title">新建项目</h3>
                        <p class="oa-page-subtitle">填写项目基础信息并选择参与成员</p>
                    </div>
                </div>
                <div class="ibox-content">
                    <c:if test="${not empty errorMessage}">
                        <div class="oa-alert" role="alert"><c:out value="${errorMessage}"/></div>
                    </c:if>

                    <form method="post" class="form-horizontal"
                          action="${pageContext.request.contextPath}/project.do?method=add">
                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="pid">项目编号</label>
                            <div class="col-sm-10">
                                <input id="pid" type="text" class="form-control" value="${nextPid}" readonly>
                                <span class="help-block">系统自动生成，无需手动填写</span>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="pname">项目名称</label>
                            <div class="col-sm-10">
                                <input id="pname" name="pname" type="text" class="form-control"
                                       placeholder="例如：企业协同办公平台升级" required maxlength="255">
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="cont">项目简介</label>
                            <div class="col-sm-10">
                                <textarea id="cont" name="cont" class="form-control" rows="3"
                                          placeholder="项目目标、范围或关键交付物" maxlength="255"></textarea>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="rate">当前进度</label>
                            <div class="col-sm-3">
                                <input id="rate" name="rate" type="number" class="form-control"
                                       value="0" min="0" max="100">
                            </div>
                            <div class="col-sm-7">
                                <span class="help-block">0-100，用于项目列表进度条</span>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="bonus">项目奖金</label>
                            <div class="col-sm-3">
                                <input id="bonus" name="bonus" type="number" class="form-control"
                                       value="0" min="0">
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="state">项目状态</label>
                            <div class="col-sm-3">
                                <select id="state" name="state" class="form-control">
                                    <option value="0">进行中</option>
                                    <option value="1">已完成</option>
                                    <option value="2">已取消</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-group">
                            <label class="col-sm-2 control-label" for="members">项目成员</label>
                            <div class="col-sm-10">
                                <select id="members" name="members" class="form-control" multiple size="8">
                                    <c:forEach items="${userList}" var="user">
                                        <option value="${user.userid}">
                                            <c:out value="${user.username}"/>
                                            <c:if test="${not empty user.departmentname}">（<c:out value="${user.departmentname}"/>）</c:if>
                                        </option>
                                    </c:forEach>
                                </select>
                                <span class="help-block">按住 Ctrl 可多选；当前登录用户会自动加入项目</span>
                            </div>
                        </div>

                        <div class="form-group">
                            <div class="col-sm-4 col-sm-offset-2">
                                <button class="btn btn-primary" type="submit">保存项目</button>
                                <a class="btn btn-white" href="${pageContext.request.contextPath}/project.do?method=list">取消</a>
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
