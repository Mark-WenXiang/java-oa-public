<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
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
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">

</head>

<body class="gray-bg">
    <div class="wrapper wrapper-content animated fadeInRight">


            <div class="row">
                <div class="col-sm-12">
                    <div class="ibox float-e-margins">
                        <div class="ibox-title">
                            <div>
                                <h3 class="oa-page-title">员工信息</h3>
                                <p class="oa-page-subtitle">统一维护员工资料与账号状态</p>
                            </div>
                            <div class="ibox-tools">
                                <a href="${pageContext.request.contextPath}/user.do?method=toAddView" class="btn btn-primary btn-sm">
                                    <i class="fa fa-plus" aria-hidden="true"></i> 添加员工
                                </a>
                            </div>
                        </div>
                        <div class="ibox-content">
                            <form method="post" class="form-horizontal" action="${pageContext.request.contextPath}/user.do?method=search" >
<%--                            搜索框--%>
                            <div class="input-group">
                                <input type="text" placeholder="搜索员工编号、姓名或部门" class="input form-control" name="sch" aria-label="搜索员工">
                                <span class="input-group-btn">
                                    <button type="submit" class="btn btn-primary">
                                        <i class="fa fa-search" aria-hidden="true"></i> 搜索
                                    </button>
                                </span>
                            </div>
                            </form>

                            <div class="table-responsive">
                            <table class="table table-stripped" aria-label="员工列表">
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
                                    <c:if test="${empty page.list}">
                                        <tr>
                                            <td colspan="6" class="oa-empty">
                                                <i class="fa fa-users" aria-hidden="true"></i>
                                                暂无员工数据
                                            </td>
                                        </tr>
                                    </c:if>
                                    <c:forEach items="${page.list}" var="user">
                                        <tr class="gradeX">
                                            <td>${user.userid}</td>
                                            <td>${user.username}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${user.sex == '1'}">男</c:when>
                                                    <c:when test="${user.sex == '2'}">女</c:when>
                                                    <c:otherwise>—</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>${user.departmentname}</td>
                                            <td>${user.positionname}</td>
                        <c:if test="${user.positionname != '总经理'}"
                        >
                                            <td class="center">
                                                <a href="${pageContext.request.contextPath}/user.do?method=userSelectById&userid=${user.userid}" class="btn btn-white btn-sm"><i class="fa fa-eye" aria-hidden="true"></i> 查看 </a>
                                                <a href="${pageContext.request.contextPath}/user.do?method=userUpdateView&userid=${user.userid}" class="btn btn-white btn-sm"><i class="fa fa-pencil" aria-hidden="true"></i> 编辑 </a>
                                                <a href="${pageContext.request.contextPath}/user.do?method=delOne&userid=${user.userid}" class="btn btn-white btn-sm"><i class="fa fa-trash-o" aria-hidden="true"></i> 删除</a>
                                            </td>
                        </c:if>
                        <c:if test="${user.positionname == '总经理'}">
                                            <td class="center text-muted">—</td>
                        </c:if>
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
