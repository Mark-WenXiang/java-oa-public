<!DOCTYPE html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html lang="zh-CN">

<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title>客户管理</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">

</head>

<body class="gray-bg">
<div class="wrapper wrapper-content  animated fadeInRight">
    <div class="row">
        <div class="col-sm-8">
            <div class="ibox">
                <div class="ibox-content">
                    <%--                    <span class="text small pull-right">最后更新：<i class="fa fa-clock-o"></i> 2015-09-01 12:00</span>--%>
                    <div class="oa-page-header">
                        <div>
                            <h2 class="oa-page-title">客户管理</h2>
                            <p class="oa-page-subtitle">维护客户与联系人信息</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/customer.do?method=toAddCusView" class="btn btn-primary">
                            <i class="fa fa-plus" aria-hidden="true"></i> 新增客户
                        </a>
                    </div>

                    <form method="post" class="form-horizontal"
                          action="${pageContext.request.contextPath}/customer.do?method=schCustomer">

                        <div class="input-group">
                            <input type="text" placeholder="搜索客户姓名、电话或公司" class="input form-control" name="sch" aria-label="搜索客户">
                            <span class="input-group-btn">
                                        <button type="submit" class=" btn btn btn-primary"> <i class="fa fa-search"></i> 搜索</button>

                                </span>
                        </div>
                    </form>

                    <%--                        <form method="post" class="form-horizontal" action="${pageContext.request.contextPath}/user.do?method=search" >--%>
                    <%--                            &lt;%&ndash;                            搜索框&ndash;%&gt;--%>
                    <%--                            <div class="input-group">--%>
                    <%--                                <input type="text" placeholder="" class="input form-control"  style="width:200px" name="sch">--%>
                    <%--                                <button type="submit" class="btn btn btn-primary"> <i class="fa fa-search" ></i>搜索</button>--%>
                    <%--                            </div>--%>
                    <%--                        </form>--%>

                    <div class="clients-list">
                        <ul class="nav nav-tabs">
                            <span class="pull-right small text"><c:out value="${customercount.customercount}" default="0"/> 个客户</span>
                            <li class="active"><a data-toggle="tab" href="#tab-1"><i class="fa fa-user"></i> 联系人</a>
                            </li>
                            <li class=""><a data-toggle="tab" href="#tab-2"><i class="fa fa-briefcase"></i> 公司</a>
                            </li>
                            <li class=""><a data-toggle="tab" href="#tab-3"><i class="fa fa-wrench"></i> 回收站</a>
                            </li>
                        </ul>
                        <div class="tab-content">
                            <div id="tab-1" class="tab-pane active">
                                <div class="full-height-scroll">
                                    <div class="table-responsive">
                                        <table class="table table-striped table-hover" aria-label="客户列表">
                                            <thead>
                                            <tr>
                                                <th>联系人</th>
                                                <th>联系电话</th>
                                                <th>公司</th>
                                                <th>操作</th>
                                            </tr>
                                            </thead>
                                            <tbody>
                                            <c:if test="${empty page.list}">
                                                <tr>
                                                    <td colspan="4" class="oa-empty">
                                                        <i class="fa fa-handshake-o" aria-hidden="true"></i>
                                                        暂无客户数据
                                                    </td>
                                                </tr>
                                            </c:if>
                                            <c:forEach items="${page.list}" var="customer">
                                                <tr class="gradeX">
                                                    <td><c:out value="${customer.customername}"/></td>
                                                    <td><i class="fa fa-phone" aria-hidden="true"></i> <c:out value="${customer.customerphone}"/></td>
                                                    <td><i class="fa fa-flag" aria-hidden="true"></i> <c:out value="${customer.customercompany}"/></td>
                                                    <td class="client-status">
                                                        <a href="${pageContext.request.contextPath}/customer.do?method=cusInformation&customerid=${customer.customerid}"
                                                           class="btn btn-white btn-sm">查看详情</a>
                                                        <a href="${pageContext.request.contextPath}/customer.do?method=cusDel&customerid=${customer.customerid}"
                                                           class="btn btn-white btn-sm">删除客户</a>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                                <jsp:include page="/commons/pagination.jsp"/>
                            </div>

                            <div id="tab-2" class="tab-pane">
                                <div class="full-height-scroll">
                                    <div class="table-responsive">
                                        <table class="table table-striped table-hover">
                                            <tbody>
                                            <tr>
                                                <td><a data-toggle="tab" href="#company-1" class="client-link">公司</a>
                                                </td>
                                                <td class="contact-type"><i class="fa fa-envelope"> </i>
                                                </td>
                                                <td> 联系邮箱</td>
                                                <td><i class="fa fa-map-marker"></i> 所在地</td>
                                                <td class="client-status"><span class="label label-primary">操作</span>
                                                </td>
                                            </tr>

                                            <c:forEach items="${page.list}" var="customer">
                                                <tr>
                                                    <td><a data-toggle="tab" href="#company-1"
                                                           class="client-link">${customer.customercompany}</a>
                                                    </td>
                                                    <td class="contact-type"><i class="fa fa-envelope"> </i>
                                                    <td>${customer.customeremail}</td>
                                                    <td><i class="fa fa-map-marker"></i>${customer.customercity}</td>
                                                    <td class="client-status">
                                                        <a href="${pageContext.request.contextPath}/customer.do?method=cusInformation&customerid=${customer.customerid}"
                                                           class="btn btn-outline btn-info">查看详情</a>
                                                        <a href="${pageContext.request.contextPath}/customer.do?method=cusUpdView&customerid=${customer.customerid}"
                                                           class="btn btn-outline btn-warning">修改信息</a>
                                                    </td>
                                                </tr>
                                            </c:forEach>

                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                                <jsp:include page="/commons/pagination.jsp"/>
                            </div>

                            <div id="tab-3" class="tab-pane">
                                <div class="full-height-scroll">
                                    <div class="table-responsive">
                                        <table class="table table-striped table-hover">
                                            <tbody>
                                            <tr>
                                                <td><a data-toggle="tab" href="#company-1" class="client-link">公司</a>
                                                </td>
                                                <td><a data-toggle="tab" href="#contact-1" class="client-link"> 联系人</a>
                                                </td>
<%--                                                <td class="contact-type"><i class="fa fa-phone"> </i>--%>
<%--                                                <td> 联系电话</td>--%>
<%--                                                <td class="contact-type"><i class="fa fa-envelope"> </i>--%>
<%--                                                </td>--%>
<%--                                                <td> 联系邮箱</td>--%>
<%--                                                <td><i class="fa fa-map-marker"></i> 所在地</td>--%>
                                                <td class="client-status"><span class="label label-primary">操作</span>
                                                </td>
                                            </tr>

                                            <c:forEach items="${cusHiddenList}" var="cusHiddenList">
                                                <tr>
                                                    <td><a data-toggle="tab" href="#company-1"
                                                           class="client-link">${cusHiddenList.customercompany}</a>
                                                    </td>
                                                    <td><a data-toggle="tab" href="#contact-1"
                                                           class="client-link "></a>${cusHiddenList.customername}</td>
<%--                                                    <td class="contact-type"><i class="fa fa-phone"> </i>--%>
<%--                                                    <td>${cusHiddenList.customerphone}</td>--%>
<%--                                                    <td class="contact-type"><i class="fa fa-envelope"> </i>--%>
<%--                                                    <td>${cusHiddenList.customeremail}</td>--%>
<%--                                                    <td><i class="fa fa-map-marker"></i>${cusHiddenList.customercity}--%>
                                                    </td>
                                                    <td class="client-status">
<%--                                                        <a href="${pageContext.request.contextPath}/customer.do?method=cusInformation&customerid=${cusHiddenList.customerid}"--%>
<%--                                                           class="btn btn-outline btn-info">查看详情</a>--%>
                                                        <a href="${pageContext.request.contextPath}/customer.do?method=cusRestore&customerid=${cusHiddenList.customerid}"
                                                           class="btn btn-outline btn-success">恢复</a>
                                                    </td>
                                                </tr>
                                            </c:forEach>

                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </div>

        <div class="col-sm-4">
            <div class="ibox ">

                <div class="ibox-content">
                    <div class="tab-content">
                        <div id="contact-1" class="tab-pane active">
                            <c:choose>
                            <c:when test="${not empty customerInf.customername}">
                            <div class="row m-b-lg">

                                <div class="col-lg-4 text-center">
                                    <h2>${customerInf.customername}</h2>

                                    <div class="m-b-sm">
                                        <img alt="img" class="img-circle"
                                             src="customersface/${customerInf.customerface}"
                                             style="width: 62px">
                                    </div>
                                </div>
                                <div class="col-lg-8">
                                    <h3>${customerInf.customercompany}</h3>
                                    <p>${customerInf.customerintroduct}</p>

                                    <%--                                    <button type="button" class="btn btn-primary btn-sm btn-block"><i--%>
                                    <%--                                            class="fa fa-envelope"></i> 发送消息--%>
                                    <%--                                    </button>--%>
                                </div>
                            </div>
                            <div class="client-detail">
                                <div class="full-height-scroll">

                                    <strong>详细信息</strong>

                                    <ul class="list-group clear-list">
                                        <li class="list-group-item fist-item">
                                            <span class="pull-right fa fa-phone">${customerInf.customerphone}</span>
                                            请联系我
                                        </li>
                                        <li class="list-group-item">
                                            <span class="pull-right"><a
                                                    href="https://mail.qq.com">${customerInf.customeremail}</a></span>
                                            Email
                                        </li>
                                        <li class="list-group-item">
                                            <span class="pull-right">${customerInf.customercity}</span> 公司所在地
                                        </li>
                                        <li class="list-group-item">
                                            <span class="pull-right"> 11:06 </span> 当前状态
                                        </li>
                                    </ul>
                                    <form action="${pageContext.request.contextPath}/customer.do?method=cusNote" method="post">
                                    <strong>备注</strong>
                                        <input type="text" name="customerid" value="${customerInf.customerid}" hidden>

<%--                                    <p>--%>
<%--                                        ${customerInf.customernote}--%>
<%--                                    </p>--%>
<%--                                    <textarea class="form-control" id="message" rows="3" name="customernote" value="${customerInf.customernote}" ></textarea>--%>
                                        <input type="text" placeholder="note" class="form-control" name="customernote" value="${customerInf.customernote}">
                                        <hr/>
                                        <button type="submit"  class="btn btn-outline btn-default">保存</button>
                                    </form>

                                </div>
                            </div>
                            </c:when>
                            <c:otherwise>
                                <div class="oa-empty" style="padding: 72px 20px;">
                                    <i class="fa fa-user-circle-o" aria-hidden="true"></i>
                                    <p>从左侧列表选择客户查看详情</p>
                                </div>
                            </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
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
