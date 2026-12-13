<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - 查看邮件</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/plugins/iCheck/custom.css" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">

</head>

<body class="gray-bg">
    <div class="wrapper wrapper-content">
        <div class="row">
            <div class="col-sm-3">
                <div class="ibox float-e-margins">
                    <div class="ibox-content mailbox-content">
                        <div class="file-manager">
                            <a class="btn btn-block btn-primary compose-mail" href="mail_sent.jsp">写信</a>
                            <div class="space-25"></div>
                            <h5>文件夹</h5>
                            <ul class="folder-list m-b-md" style="padding: 0">
                                <li>
                                    <a href="${pageContext.request.contextPath}/email.do?method=allView"> <i class="fa fa-inbox "></i> 收件箱 <span class="label label-warning pull-right">${noRead}</span>
                                    </a>
                                </li>
                                <li>
                                    <a href="${pageContext.request.contextPath}/email.do?method=sendEmailView"> <i class="fa fa-envelope-o"></i> 发信</a>
                                </li>

                                <li>
                                    <a href="${pageContext.request.contextPath}/email.do?method=delMail"> <i class="fa fa-trash-o"></i> 垃圾箱</a>
                                </li>
                            </ul>
                            <h5>分类</h5>
                            <ul class="category-list" style="padding: 0">
                                <li>
                                    <a href="mail_sent.jsp#"> <i class="fa fa-circle text-navy"></i> 工作</a>
                                </li>
                                <li>
                                    <a href="mail_sent.jsp#"> <i class="fa fa-circle text-danger"></i> 文档</a>
                                </li>
                                <li>
                                    <a href="mail_sent.jsp#"> <i class="fa fa-circle text-primary"></i> 社交</a>
                                </li>
                                <li>
                                    <a href="mail_sent.jsp#"> <i class="fa fa-circle text-info"></i> 广告</a>
                                </li>
                                <li>
                                    <a href="mail_sent.jsp#"> <i class="fa fa-circle text-warning"></i> 客户端</a>
                                </li>
                            </ul>

                            <h5 class="tag-title">标签</h5>
                            <ul class="tag-list" style="padding: 0">
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 朋友</a>
                                </li>
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 工作</a>
                                </li>
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 家庭</a>
                                </li>
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 孩子</a>
                                </li>
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 假期</a>
                                </li>
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 音乐</a>
                                </li>
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 照片</a>
                                </li>
                                <li><a href="mail_sent.jsp"><i class="fa fa-tag"></i> 电影</a>
                                </li>
                            </ul>
                            <div class="clearfix"></div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="col-sm-9 animated fadeInRight">
                <div class="mail-box-header">
                    <div class="pull-right tooltip-demo">
                 </div>
                    <h2>
                    查看邮件
                </h2>
                    <div class="mail-tools tooltip-demo m-t-md">


                        <h3>
                        <span class="font-noraml">主题： </span>${email.title}
                    </h3>
                        <h5>
                        <span class="pull-right font-noraml">${email.createday}  ${email.createtime}</span>
                        <span class="font-noraml">发件人： </span>${username}
                    </h5>
                    </div>
                </div>
                <div class="mail-box">


                    <div class="mail-body">
                        <h4>${email.cont}</h4>

                    </div>

                    <div class="mail-body text-right tooltip-demo">
                        <a class="btn btn-sm btn-white" href="${pageContext.request.contextPath}/email.do?method=sendEmailView&getemail=${email.setmail}"><i class="fa fa-reply"></i> 回复</a>
                        <a title="" href="${pageContext.request.contextPath}/email.do?method=delF&emailid=${emailid}" data-placement="top" data-toggle="tooltip" data-original-title="删除邮件" class="btn btn-sm btn-white"><i class="fa fa-trash-o"></i> 删除</a>
                    </div>
                    <div class="clearfix"></div>


                </div>
            </div>
        </div>
    </div>


    <!-- 全局js -->
    <script src="js/jquery.min.js?v=2.1.4"></script>
    <script src="js/bootstrap.min.js?v=3.3.6"></script>



    <!-- 自定义js -->
    <script src="js/content.js?v=1.0.0"></script>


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

    
    

</body>

</html>
