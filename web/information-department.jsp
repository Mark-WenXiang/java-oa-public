<%--
  Created by IntelliJ IDEA.
  User: FWX
  Date: 2022/10/23
  Time: 下午 4:44
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>

<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - 部门详情</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">

</head>

<body class="gray-bg">
<div class="row">
    <div class="col-sm-9">
        <div class="wrapper wrapper-content animated fadeInUp">
            <div class="ibox">
                <div class="ibox-content">
                    <div class="row">
                        <div class="col-sm-12">
                            <div class="m-b-md">

                                <h2>
                                    <dd>
                                        <text name="name">${department.name}</text>
                                    </dd>
                                </h2>
                            </div>
                            <%--                            <dl class="dl-horizontal">--%>
                            <%--                                <dt>状态：</dt>--%>
                            <%--                                <dd><span class="label label-primary">进行中</span>--%>
                            <%--                                </dd>--%>
                            <%--                            </dl>--%>
                        </div>
                    </div>
                    <div class="row">
                        <div class="col-sm-5">
                            <dl class="dl-horizontal">

                                <dt>部门经理：</dt>
                                <dd>
                                    <text name="username">${department.username}</text>
                                </dd>
                                <dt>部门项目：</dt>
                                <dd>null</dd>
                                <dt>部门编号：</dt>
                                <dd>
                                    <text name="departmentid">${department.departmentid}</text>
                                </dd>
                            </dl>
                        </div>
                        <div class="col-sm-7" id="cluster_info">
                            <dl class="dl-horizontal">

                                <dt>最后更新：</dt>
                                <dd>
                                    <text name="updatetime">${department.updatetime}</text>
                                </dd>
                                <dt>创建于：</dt>
                                <dd>
                                    <text name="createtime">${department.createtime}</text>
                                </dd>
                                <dt>团队成员：</dt>
                                <dd class="project-people">
                                    <a href="project_detail.html">
                                        <img alt="image" class="img-circle" src="img/a3.jpg">
                                    </a>
                                    <a href="project_detail.html">
                                        <img alt="image" class="img-circle" src="img/a1.jpg">
                                    </a>
                                    <a href="project_detail.html">
                                        <img alt="image" class="img-circle" src="img/a2.jpg">
                                    </a>
                                    <a href="project_detail.html">
                                        <img alt="image" class="img-circle" src="img/a4.jpg">
                                    </a>
                                    <a href="project_detail.html">
                                        <img alt="image" class="img-circle" src="img/a5.jpg">
                                    </a>
                                </dd>
                            </dl>
                        </div>

                    </div>
                    <div class="row">
                        <div class="col-sm-12">
                            <dl class="dl-horizontal">
                                <%--                                <dt>当前进度</dt>--%>
                                <%--                                <dd>--%>
                                <%--                                    <div class="progress progress-striped active m-b-sm">--%>
                                <%--                                        <div style="width: 80%;" class="progress-bar"></div>--%>
                                <%--                                    </div>--%>
                                <%--                                    <small>当前已完成项目总进度的 <strong>80%</strong></small>--%>
                                <%--                                </dd>--%>
                            </dl>
                        </div>
                    </div>
                    <div class="row m-t-sm">
                        <div class="col-sm-12">
                            <div class="panel blank-panel">

                                <div class="panel-heading">
                                    <h3>部门详情</h3>
                                </div>

                                <div class="panel-body">
                                    <p class="small">
                                        <br>
                                        <text name="createtime">${department.informationdepartment}</text>

                                    </p>
                                </div>

                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <%--    部门信息--%>
    <div class="col-sm-3">
        <div class="wrapper wrapper-content project-manager">
            <h4>部门简介</h4>
            <%--            <img src="img/wenku_logo.png" class="img-responsive">--%>
            <p class="small font-bold">
                <span><i class="fa fa-circle text-warning"></i>${department.introduce}</span>
            </p>


            <div class="m-t-md">
                <a href="${pageContext.request.contextPath}/dep.do?method=depList"
                   class="btn btn-xs btn-primary">查看其他部门</a>

            </div>
        </div>
    </div>
</div>

<!-- 全局js -->
<script src="js/jquery.min.js?v=2.1.4"></script>
<script src="js/bootstrap.min.js?v=3.3.6"></script>


<!-- 自定义js -->
<script src="js/content.js?v=1.0.0"></script>


<script>
    $(document).ready(function () {

        $('#loading-example-btn').click(function () {
            btn = $(this);
            simpleLoad(btn, true)

            // Ajax example
            //                $.ajax().always(function () {
            //                    simpleLoad($(this), false)
            //                });

            simpleLoad(btn, false)
        });
    });

    function simpleLoad(btn, state) {
        if (state) {
            btn.children().addClass('fa-spin');
            btn.contents().last().replaceWith(" Loading");
        } else {
            setTimeout(function () {
                btn.children().removeClass('fa-spin');
                btn.contents().last().replaceWith(" Refresh");
            }, 2000);
        }
    }
</script>


</body>

</html>

