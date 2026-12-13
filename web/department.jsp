<!DOCTYPE html>
<html lang="zh-CN">
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title>部门信息</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/plugins/footable/footable.core.css" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">

</head>

<body class="gray-bg">
    <div class="wrapper wrapper-content animated fadeInRight">

            <div class="row">
                <div class="col-sm-12">
                    <div class="ibox float-e-margins">
                        <div class="ibox-title">
                            <div>
                                <h3 class="oa-page-title">部门管理</h3>
                                <p class="oa-page-subtitle">维护组织架构与部门信息</p>
                            </div>
                            <div class="ibox-tools">
                                <a href="${pageContext.request.contextPath}/dep.do?method=toAddView" class="btn btn-primary btn-sm">
                                    <i class="fa fa-plus" aria-hidden="true"></i> 新建部门
                                </a>
                            </div>
                        </div>
                        <div class="ibox-content">
                        <form method="post" class="form-horizontal" action="${pageContext.request.contextPath}/dep.do?method=searchDep" >
                            <%--搜索框--%>
                            <div class="input-group">
                                <input type="text" placeholder="请搜索部门相关信息" class="input form-control" name="sch" aria-label="搜索部门">
                                <span class="input-group-btn">
                                        <button type="submit" class="btn btn btn-primary"> <i class="fa fa-search"></i> 搜索</button>
                                        </span>
                            </div>
                            </form>


                            <div class="table-responsive">
                            <table class="table table-stripped" aria-label="部门列表">
                                <thead>
                                        <tr>
                                            <th>部门编号</th>
                                            <th>部门名称</th>
                                            <th>部门简介</th>
                                            <th>创建日期</th>
                                            <th>修改日期</th>
                                            <th>操作</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                    <c:if test="${empty page.list}">
                                        <tr>
                                            <td colspan="6" class="oa-empty">
                                                <i class="fa fa-building-o" aria-hidden="true"></i>
                                                暂无部门数据
                                            </td>
                                        </tr>
                                    </c:if>
                                    <c:forEach items="${page.list}" var="dep">
                                        <tr class="gradeX">


                                            <td>${dep.departmentid}</td>
                                            <td>${dep.name}</td>
                                            <td>${dep.introduce}</td>
                                            <td>${dep.createtime}</td>
                                            <td>${dep.updatetime}</td>
                                            <td class="center">
                                                <a href="${pageContext.request.contextPath}/dep.do?method=informationDep&departmentid=${dep.departmentid}" class="btn btn-white btn-sm"><i class="fa fa-eye" aria-hidden="true"></i> 查看 </a>
                                                <a href="${pageContext.request.contextPath}/dep.do?method=updateView&departmentid=${dep.departmentid}&nowManagerId=${dep.userid}" class="btn btn-white btn-sm"><i class="fa fa-pencil" aria-hidden="true"></i> 编辑 </a>
                                                <a href="${pageContext.request.contextPath}/dep.do?method=deleteDep&departmentid=${dep.departmentid}" class="btn btn-white btn-sm"><i class="fa fa-trash-o" aria-hidden="true"></i> 删除</a>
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
            </div>
        </div>
    <!-- 全局js -->
    <script src="js/jquery.min.js?v=2.1.4"></script>
    <script src="js/bootstrap.min.js?v=3.3.6"></script>
    <!-- 自定义js -->
    <script src="js/content.js?v=1.0.0"></script>

    
    

</body>

</html>
