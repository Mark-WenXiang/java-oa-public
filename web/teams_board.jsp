<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - 团队管理</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">

</head>

<body class="gray-bg">
    <div class="wrapper wrapper-content animated fadeInRight">
        <div class="row">
    <c:forEach items="${departmentList}" var="department">
            <div class="col-sm-4">
                <div class="ibox">
                    <div class="ibox-title">
                        <h5>${department.departmentid} - ${department.name}</h5>
                    </div>
                    <div class="ibox-content">
                        <div class="team-members">
                <c:forEach items="${userList}" var="user">
                    <c:if test="${user.departmentname==department.name}">
                            <a href="${pageContext.request.contextPath}/user.do?method=toMyView&userid=${user.userid}"><img alt="member" class="img-circle" src="${pageContext.request.contextPath}/upload/${user.pic}">
                            </a>
                    </c:if>
                </c:forEach>
                        </div>
                        <h4>部门简介</h4>
                        <p>
                            ${department.introduce}
                        </p>
                        <div>
                            <span>当前项目进度：</span>
                            <div class="stat-percent">48%</div>
                            <div class="progress progress-mini">
                                <div style="width: 48%;" class="progress-bar"></div>
                            </div>
                        </div>
                        <div class="row  m-t-sm">
                            <div class="col-sm-4">
                                <div class="font-bold">项目</div>
                                12
                            </div>
                            <div class="col-sm-4">
                                <div class="font-bold">周期</div>
                                4个月
                            </div>
                            <div class="col-sm-4 text-right">
                                <div class="font-bold">预算</div>
                                &yen;200,913 <i class="fa fa-level-up text-navy"></i>
                            </div>
                        </div>

                    </div>
                </div>

            </div>
    </c:forEach>
        </div>


    </div>
    <!-- 全局js -->
    <script src="js/jquery.min.js?v=2.1.4"></script>
    <script src="js/bootstrap.min.js?v=3.3.6"></script>



    <!-- 自定义js -->
    <script src="js/content.js?v=1.0.0"></script>


    
    

</body>

</html>
