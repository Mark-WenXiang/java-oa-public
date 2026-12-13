<%--
  Created by IntelliJ IDEA.
  User: FWX
  Date: 2022/10/19
  Time: 下午 10:59
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>

<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title>流程审核窗口</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/plugins/footable/footable.core.css" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">

</head>

<body class="gray-bg">

<h1 style="margin-left: 50px">流程审核</h1>

<div class="wrapper wrapper-content animated fadeInRight">

    <div class="row">
        <div class="col-sm-12">
            <div class="ibox float-e-margins">
                <div class="ibox-title">
                    <%--                    <h5>申请记录</h5>--%>

                    <div class="ibox-tools">
                        <a class="collapse-link">
                            <i class="fa fa-chevron-up"></i>
                        </a>
                        <a class="dropdown-toggle" data-toggle="dropdown" href="#">
                            <i class="fa fa-wrench"></i>
                        </a>
                        <ul class="dropdown-menu dropdown-user">
                            <li><a href="#">选项 01</a>
                            </li>
                            <li><a href="#">选项 02</a>
                            </li>
                        </ul>
                        <a class="close-link">
                            <i class="fa fa-times"></i>
                        </a>
                    </div>
                </div>

                <div class="ibox-content">

                    <table class="footable table table-stripped toggle-arrow-tiny" data-page-size="8">

                        <thead>
                        <%--                            <button type="button" class="btn btn-outline btn-success demo2" style="margin-left: 1000px" >同意</button>--%>

                        <%--                            <button type="button" class="btn btn-outline btn-danger demo4">拒绝</button>--%>
                        <tr>
                            <%--                            <th>流程编号</th>&lt;%&ndash;id&ndash;%&gt;--%>
                            <th>标题</th><%--setid--%>
                            <th>申请人</th><%--processid--%>
                            <th>申请类型</th><%--createtime--%>
                            <th>截止日期</th><%--starttime--%>
                            <th data-hide="all">内容</th><%--cont--%>
                            <th>截止日期</th><%--endtime--%>
                            <%--                            <th>状态</th>&lt;%&ndash;states&ndash;%&gt;--%>
                            <th>操作</th><%--states--%>

                        </tr>
                        </thead>


                        <tbody>

                        <c:forEach items="${processAuditList}" var="prolist">
                            <tr>
                                    <%--                            <td>${prolist.id}</td>--%>
                                <td>${prolist.title}</td>
                                <td>${prolist.setid}</td>
                                <td>${(prolist.processid eq "1") ? "费用报销":"离职申请"}</td>
                                <td>${prolist.createtime}</td>
                                <td><span class="pie">${prolist.cont}</span></td>
                                <td>${prolist.endtime}</td>
                                    <%--                            <td>${(prolist.states eq "1") ? "通过":"未通过"}</td>--%>
                                <td class="center">
                                    <a href="${pageContext.request.contextPath}/ProcessAudit.do?method=agrPro&id=${prolist.id}" class="btn btn-white btn-sm">同意</a>
                                    <a href="${pageContext.request.contextPath}/ProcessAudit.do?method=refPro&id=${prolist.id}" class="btn btn-white btn-sm">拒绝</a>
                                </td>

                                    <%--                            <c:if test="${processdetails.states == '0'}">--%>
                                    <%--                                <td><a href="#"><i class="fa fa-check text-navy"></i> 通过</a></td>--%>
                                    <%--                            </c:if>--%>
                                    <%--                            <c:if test="${processdetails.states == '1'}">--%>
                                    <%--                                <td><a href="#"><i class="fa fa-check text-navy"></i> 未通过</a></td>--%>
                                    <%--                            </c:if>--%>
                                    <%--                            <c:if test="${processdetails.processid == '1'}">--%>
                                    <%--                                <td><a href="#"><i class="fa fa-check text-navy"></i> 费用报销</a></td>--%>
                                    <%--                            </c:if>--%>
                                    <%--                            <c:if test="${processdetails.processid == '2'}">--%>
                                    <%--                                <td><a href="#"><i class="fa fa-check text-navy"></i> 离职</a></td>--%>
                                    <%--                            </c:if>--%>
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

<!-- 自定义js -->
<script src="js/content.js?v=1.0.0"></script>

<!-- jqGrid -->
<script src="js/plugins/jqgrid/i18n/grid.locale-cn.js?0820"></script>
<script src="js/plugins/jqgrid/jquery.jqGrid.min.js?0820"></script>

<script>
    $(document).ready(function () {

        $('.footable').footable();
        $('.footable2').footable();

    });

</script>

</body>

</html>
