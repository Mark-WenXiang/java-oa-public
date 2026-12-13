
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - 登录</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">
    <!--[if lt IE 9]>
    <meta http-equiv="refresh" content="0;ie.html" />
    <![endif]-->
    <script>if(window.top !== window.self){ window.top.location = window.location;}</script>
</head>

<body class="gray-bg">

    <div class="middle-box text-center loginscreen  animated fadeInDown">
        <div>
            <div>

                <h1 class="logo-name">F5</h1>

            </div>
            <h3>欢迎进入卡子门F5集团</h3>

            <form class="m-t" role="form" action="${pageContext.request.contextPath}/login.do?method=login"method="post">
                <div class="form-group">
                   ${msg}

<%--                    <input type="email" class="form-control" placeholder="用户名" required="">--%>
                <input type="" class="form-control" placeholder="用户名" required="" name="userid" value="">
                </div>
                <div class="form-group">
                    <input type="password" class="form-control" placeholder="密码" required="" name="psd" value="">
                </div>
                <button type="submit" class="btn btn-primary block full-width m-b">登 录</button>
            </form>

                <p class="text-muted text-center"> <a href="getPswd.jsp"><small>忘记密码了？</small></a>
                </p>


        </div>
    </div>

    <!-- 全局js -->
    <script src="js/jquery.min.js?v=2.1.4"></script>
    <script src="js/bootstrap.min.js?v=3.3.6"></script>

    
    

</body>

</html>
