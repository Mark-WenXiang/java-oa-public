<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title> 我的流程申请</title>
    <meta name="keywords" content="">
    <meta name="description" content="">
    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <!-- jqgrid-->
    <link href="css/plugins/jqgrid/ui.jqgrid.css?0820" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">
    <style>
        /* Additional style to fix warning dialog position */
        #alertmod_table_list_2 {
            top: 900px !important;
        }
    </style>
</head>
<body class="gray-bg">
<h1 style="margin-left: 50px">我的流程申请记录</h1>

<div class="wrapper wrapper-content animated fadeInRight">

    <div class="row">
        <div class="col-sm-12">
            <div class="ibox float-e-margins">
                <div class="ibox-title">
                    <h5>申请记录</h5>
                    <div class="ibox-tools">
                        <a class="collapse-link">
                            <i class="fa fa-chevron-up"></i>
                        </a>
                        <a class="dropdown-toggle" data-toggle="dropdown" href="#">
                            <i class="fa fa-wrench"></i>
                        </a>
                        <a class="close-link">
                            <i class="fa fa-times"></i>
                        </a>
                    </div>
                </div>
                <div class="ibox-content">
                    <table class="footable table table-stripped toggle-arrow-tiny" data-page-size="8">
                        <thead>

                        <tr>
                            <th>流程单号</th><%--id--%>
                            <th>申请标题</th><%--title--%>
                            <th>申请人</th><%--setid--%>
                            <th>申请类型</th><%--processid--%>
                            <th>申请日期</th><%--creattime--%>
                            <th>内容详情</th><%--cont--%>
                            <th>状态</th><%--states--%>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${proApplyList}" var="pro">
                            <tr>
                                <td>${pro.id}</td>
                                <td>${pro.title}</td>
                                <td>${pro.setid}</td>
                                <td>${(pro.processid eq "1") ? "费用报销":"离职申请"}</td>
                                <td>${pro.createtime}</td>
                                <td><span class="pie">${pro.cont}</span></td>
                                <td>${(pro.states eq "1") ? "通过":"未通过"}</td>


<%--                                <c:if test="${pro.states == '1'}">--%>
<%--                                    <td><a href="#"><i class="fa fa-check text-navy"></i> 通过</a></td>--%>
<%--                                </c:if>--%>
<%--                                <c:if test="${pro.states == '0'}">--%>
<%--                                    <td><a href="#"><i class="fa fa-check text-navy"></i> 未通过</a></td>--%>
<%--                                </c:if>--%>
<%--                                <c:if test="${pro.processid == '1'}">--%>
<%--                                    <td><a href="#"><i class="fa fa-check text-navy"></i> 费用报销</a></td>--%>
<%--                                </c:if>--%>
<%--                                <c:if test="${pro.processid == '2'}">--%>
<%--                                    <td><a href="#"><i class="fa fa-check text-navy"></i> 离职</a></td>--%>
<%--                                </c:if>--%>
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


<!-- Peity -->
<script src="js/plugins/peity/jquery.peity.min.js"></script>

<!-- jqGrid -->
<script src="js/plugins/jqgrid/i18n/grid.locale-cn.js?0820"></script>
<script src="js/plugins/jqgrid/jquery.jqGrid.min.js?0820"></script>

<!-- 自定义js -->
<script src="js/content.js?v=1.0.0"></script>
<script>
    $(document).ready(function () {

        $('.footable').footable();
        $('.footable2').footable();

    });

</script>
</body>
</html>
