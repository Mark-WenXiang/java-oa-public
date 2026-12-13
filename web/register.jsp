<%@ page import="com.wanho.java175.user.pojo.User" %>
<%@ page import="com.wanho.java175.login.service.LoginService" %>
<%@ page import="com.wanho.java175.login.service.impl.LoginServiceImpl" %>
<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - 修改</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/plugins/iCheck/custom.css" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">
    <script>if(window.top !== window.self){ window.top.location = window.location;}</script>

</head>

<body class="gray-bg">

    <div class="middle-box text-center loginscreen   animated fadeInDown">
        <div>
            <div>

                <h1 class="logo-name">F5</h1>

            </div>
            <h3>忘 记 密 码</h3>
            <p>修 改 账 户 密 码</p>
            ${msg1}
            ${msg2}
<%--            ${user}--%>

            <form class="m-t" role="form" action="${pageContext.request.contextPath}/login.do?method=update" method="post">
                <div class="form-group" hidden>

                    <input type="phone" name="phone" id="phone" class="form-control" placeholder="手机号" required="" value="${user.phone}">
                </div>
                <div class="form-group">

                    <input type="text" name="userid" id="userid" class="form-control" placeholder="请输入用户名" required="" value="${user.userid}" readonly="readonly">
                </div>
                <div class="form-group">
                    <input type="password" name="psd" id="psd" class="form-control" placeholder="请输入密码" required="">
                </div>
                <div class="form-group">
                    <input type="password" name="repsd" class="form-control" placeholder="请再次输入密码" required="">
                </div>
                <div class="form-group text-left">
                    <div class="checkbox i-checks">
                        <label class="no-padding">
<!--                            <input type="checkbox"><i></i> 我同意注册协议</label>-->
                        </label>
                    </div>
                    </div>
                <button type="submit" class="btn btn-primary block full-width m-b" id="btn">确 认 修 改</button>

                <p class="text-muted text-center"><small>想起密码了？</small><a href="index.jsp">点此登录</a>
                </p>

            </form>
        </div>
    </div>

    <!-- 全局js -->
    <script src="js/jquery.min.js?v=2.1.4"></script>
    <script src="js/bootstrap.min.js?v=3.3.6"></script>
    <!-- iCheck -->
    <script src="js/plugins/iCheck/icheck.min.js"></script>
    <script>
        $(document).ready(function () {
            $('.i-checks').iCheck({
                checkboxClass: 'icheckbox_square-green',
                radioClass: 'iradio_square-green',
            });
        });
    </script>
    <script>
        // //查询userid
        // let useridList=()=>{
        //     $.ajax({
        //         url:`http://localhost:8080/woakw_Web_exploded//RegisterController.do/selectuserid`,
        //         method:`GET`,
        //         data:{phone:$(`#phone`).val(),'userid':$(`#userid`).val(),'psd':$(`#psd`).val()},
        //         success:(res)=>{
        //             console.log(res)
        //
        //         },
        //     })
        //
        // }
        //加载 即执行 查询userid
        //useridList();
        // $('#btn').bind('click',()=>{
        //     event.preventDefault()
        //     useridList()
        // })
    </script>

    
    

</body>

</html>
