<!DOCTYPE html>
<html>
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
    <link href="css/style.css?v=4.1.0" rel="stylesheet">

</head>

<body class="gray-bg">
    <div class="wrapper wrapper-content animated fadeInRight">

            <div class="row">
                <div class="col-sm-12">
                    <div class="ibox float-e-margins">
                        <div class="ibox-title">
                            <h5>部门管理</h5>


                        </div>
                        <div class="ibox-content">
                        <form method="post" class="form-horizontal" action="${pageContext.request.contextPath}/dep.do?method=searchDep" >
                            <%--搜索框--%>
                            <div class="input-group">
                                <input type="text" placeholder="请搜索部门相关信息" class="input form-control" name="sch">
                                <span class="input-group-btn">
                                        <button type="submit" class="btn btn btn-primary"> <i class="fa fa-search"></i> 搜索</button>
                                        </span>
                            </div>
                            </form>


                            <table class="footable table table-stripped" data-page-size="8" data-filter=#filter>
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
                                    <c:forEach items="${depList}" var="dep">
                                        <tr class="gradeX">


                                            <td>${dep.departmentid}</td>
                                            <td>${dep.name}</td>
                                            <td>${dep.introduce}</td>
                                            <td>${dep.createtime}</td>
                                            <td>${dep.updatetime}</td>
                                            <td class="center">
                                                <a href="${pageContext.request.contextPath}/dep.do?method=informationDep&departmentid=${dep.departmentid}" class="btn btn-white btn-sm"><i class="fa fa-folder"></i> 查看 </a>
                                                <a href="${pageContext.request.contextPath}/dep.do?method=updateView&departmentid=${dep.departmentid}&nowManagerId=${dep.userid}" class="btn btn-white btn-sm"><i class="fa fa-pencil"></i> 编辑 </a>
                                                <a href="${pageContext.request.contextPath}/dep.do?method=deleteDep&departmentid=${dep.departmentid}" class="btn btn-white btn-sm" >删除</a>
                                            </td>
                                        </tr>
                                    </c:forEach>

                                    </tbody>
                                    <tfoot>
                                        <tr>
                                            <td colspan="5">
                                                <ul class="pagination pull-right"></ul>
                                            </td>
                                        </tr>
                                    </tfoot>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    <!-- 全局js -->
    <script src="js/jquery.min.js?v=2.1.4"></script>
    <script src="js/bootstrap.min.js?v=3.3.6"></script>
    <script src="js/plugins/footable/footable.all.min.js"></script>

    <!-- 自定义js -->
    <script src="js/content.js?v=1.0.0"></script>
    <script>
        $(document).ready(function() {

            $('.footable').footable();
            $('.footable2').footable();

        });

    </script>

    
    

</body>

</html>
