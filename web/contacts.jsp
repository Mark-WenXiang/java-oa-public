<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - 联系人</title>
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
        <c:forEach items="${userList}" var="user">
            <c:if test="${user.userid!=loginUserid}">

            <div class="col-sm-4">
                <div class="contact-box">
                    <a href="${pageContext.request.contextPath}/user.do?method=toMyView&userid=${user.userid}">
                        <div class="col-sm-4">
                            <div class="text-center">
                                <img alt="image" class="img-circle m-t-xs img-responsive" src="${pageContext.request.contextPath}/upload/${user.pic}">
                                <div class="m-t-xs font-bold">${user.positionname}</div>
                            </div>
                        </div>

                        <div class="col-sm-8">
                            <h3><strong>${user.username}</strong></h3>
                            <p><i class="fa fa-map-marker"></i>甘肃·兰州</p>
                            <address>
                            <strong>id:${user.userid}</strong><br>
                                E-mail:${user.email}<br>
                                Tel:${user.phone}<br>
                                部门:${user.departmentname}
                        </address>
                        </div>
                        <div class="clearfix"></div>
                    </a>
                </div>
            </div>

            </c:if>
        </c:forEach>

        </div>
    </div>

    <!-- 全局js -->
    <script src="js/jquery.min.js?v=2.1.4"></script>
    <script src="js/bootstrap.min.js?v=3.3.6"></script>



    <!-- 自定义js -->
    <script src="js/content.js?v=1.0.0"></script>



    <script>
        $(document).ready(function () {
            $('.contact-box').each(function () {
                animationHover(this, 'pulse');
            });
        });
    </script>

    
    

</body>

</html>
