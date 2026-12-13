<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title>员工信息</title>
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
                            <h5>员工信息</h5>
                            <div class="ibox-tools">
                                <a href="${pageContext.request.contextPath}/user.do?method=toAddView" class="btn btn-primary btn-xs">添加员工</a>
                            </div>

                        </div>
                        <div class="ibox-content">
                            <form method="post" class="form-horizontal" action="${pageContext.request.contextPath}/user.do?method=search" >
<%--                            搜索框--%>
                            <div class="input-group">

                                <input type="text" placeholder="" class="input form-control"  style="width:200px" name="sch">

                                <button type="submit" class="btn btn btn-primary"> <i class="fa fa-search" ></i>搜索</button>
                            </div>
                            </form>

                            <table class="footable table table-stripped" data-page-size="8" data-filter=#filter>
                                <thead>
                                        <tr>
                                            <th>员工编号</th>
                                            <th>员工名称</th>
                                            <th>性别</th>
                                            <th>部门</th>
                                            <th>职位</th>
                                            <th>操作</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach items="${userList}" var="user">
                                        <tr class="gradeX">
                                            <td>${user.userid}</td>
                                            <td>${user.username}</td>
                                            <td>${user.sex}</td>
                                            <td>${user.departmentname}</td>
                                            <td>${user.positionname}</td>
                        <c:if test="${user.positionname != '总经理'}"
                        >
                                            <td class="center">
                                                <a href="${pageContext.request.contextPath}/user.do?method=userSelectById&userid=${user.userid}" class="btn btn-white btn-sm"><i class="fa fa-folder"></i> 查看 </a>
                                                <a href="${pageContext.request.contextPath}/user.do?method=userUpdateView&userid=${user.userid}" class="btn btn-white btn-sm"><i class="fa fa-pencil"></i> 编辑 </a>
                                                <a href="${pageContext.request.contextPath}/user.do?method=delOne&userid=${user.userid}" class="btn btn-white btn-sm" >删除</a>
                                            </td>
                        </c:if>
                                        </tr>
                                    </c:forEach>

                                    </tbody>
                                    <tfoot>
                                        <tr>
                                            <td colspan="6">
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
