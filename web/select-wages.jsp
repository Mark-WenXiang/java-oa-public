<%@ page import="com.wanho.java175.department.pojo.Department" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title>工资信息</title>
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
                    <h5>工资管理</h5>
                    <div class="ibox-tools">
                        <a href="add-department.jsp" class="btn btn-primary btn-xs">创建工资信息</a>
                    </div>

                </div>
                <div class="ibox-content">

                    <%--搜索框--%>
                    <div class="input-group">
                        <input type="text" placeholder="员工名称" class="input form-control">
                        <span class="input-group-btn">
                                        <button type="button" class="btn btn btn-primary"> <i class="fa fa-search"></i> 搜索</button>
                                        </span>
                    </div>


                    <table class="footable table table-stripped" data-page-size="8" data-filter=#filter>
                        <thead>
                        <tr>
                            <th>工资编号</th>
                            <th>员工编号</th>
                            <th>员工名称</th>
                            <th>职位</th>
                            <th>基本工资</th>
                            <th>加班工资</th>
                            <th>奖金</th>
                            <th>日期</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${wagesList}" var="wages">
                            <tr class="gradeX">
                            <td>${wages.wagesid}</td>
                            <td>${wages.userid}</td>
                            <td>${wages.username}</td>
                                <%--                                职位--%>
                            <td>${wages.position}</td>
                            <td>${wages.money}</td>
                            <td>${wages.overtimepay}</td>
                            <td>${wages.salary}</td>
                                <%--                                发放工资日期--%>
                            <td>${wages.yearmonth}</td>
                            <td class="center">
                                <a href="./information-department.jsp" class="btn btn-white btn-sm"><i class="fa fa-folder"></i> 查看 </a>
                                <a href="./update-department.jsp" class="btn btn-white btn-sm"><i class="fa fa-pencil"></i> 编辑 </a>
                                    <%--                                                ${pageContext.request.contextPath}/dep.do?method=update&departmentid=${dep.departmentid}--%>
                                <a href="" class="btn btn-white btn-sm" >删除</a>
                            </td>
                        </c:forEach>

                            </tr>
                        <tr class="gradeX">
                            <td>1</td>
                            <td>2</td>
                            <td>张三</td>
                            <%--                                职位--%>
                            <td>经理</td>
                            <td>4800</td>
                            <td>500</td>
                            <td>1200</td>
                            <%--                                发放工资日期--%>
                            <td>2012-05-07</td>
                            <td class="center">
                                <a href="./all-wages.jsp.jsp" class="btn btn-white btn-sm"><i class="fa fa-folder"></i> 查看 </a>
                                <a href="all-wages01.jsp" class="btn btn-white btn-sm"><i class="fa fa-pencil"></i> 编辑 </a>
                                <%--                                                ${pageContext.request.contextPath}/dep.do?method=update&departmentid=${dep.departmentid}--%>
                                <a href="" class="btn btn-white btn-sm" >删除</a>
                            </td>
                        </tr>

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
