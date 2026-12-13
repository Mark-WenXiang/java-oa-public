<%@ page import="com.wanho.java175.login.pojo.Login" %>
<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title>添加日程</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">
</head>

<body class="gray-bg">


<div class="wrapper wrapper-content animated fadeIn">
    <div class="row">
        <div class="col-sm-12">

            <div class="row">
                <div class="col-sm-99">
                    <div class="ibox float-e-margins">
                        <div class="ibox-title">
                            <h1>离职申请表</h1>
                            <div class="ibox-tools">
                                <a class="collapse-link">
                                    <i class="fa fa-chevron-up"></i>
                                </a>
                                <a class="dropdown-toggle" data-toggle="dropdown" href="tabs_panels.html#">
                                    <i class="fa fa-wrench"></i>
                                </a>
                                <ul class="dropdown-menu dropdown-user">
                                    <li><a href="tabs_panels.html#">选项1</a>
                                    </li>
                                    <li><a href="tabs_panels.html#">选项2</a>
                                    </li>
                                </ul>
                                <a class="close-link">
                                    <i class="fa fa-times"></i>
                                </a>
                            </div>
                        </div>


                        <div class="ibox-content">

                            <%--提交辞职单 跳转界面--%>
                            <form method="post" class="form-horizontal"
                                  action="${pageContext.request.contextPath}/resignApplication.do?method=add" method="post">

                                <%
                                    Login login = (Login) session.getAttribute("login");
                                    String loginUserid = login.getUserid();
                                %>



<%--                                <div class="hr-line-dashed"></div>--%>
<%--                                <div class="form-group">--%>
<%--                                    <label class="col-sm-2 control-label">申请表id：</label>--%>

<%--                                    <div class="col-sm-10">--%>
<%--                                        <input type="text" class="form-control" value="" style="width: 600px"  name="id"--%>
<%--                                               required="" aria-required="true">--%>
<%--                                    </div>--%>
<%--                                </div>--%>
                                <div class="form-group">
                                    <label class="col-sm-2 control-label">申请类型：</label>
                                    <div class="col-sm-10">
                                        <select class="form-control m-b"  name="processid" id="processid" value="2" readonly style="width: 600px">
                                            <option>离职申请</option>
                                        </select>
                                    </div>
                                </div>

                                <div class="hr-line-dashed"></div>
                                <div class="form-group">
                                    <label class="col-sm-2 control-label">申请人：</label>

                                    <div class="col-sm-10">
                                        <input type="text" placeholder="" class="form-control" name="setid" value="<%=loginUserid%>" style="width: 600px"
                                               required="" aria-required="true" >
                                    </div>
                                </div>

                                <div class="hr-line-dashed"></div>
                                <div class="form-group">
                                    <%-- starttime--%>
                                    <label class="col-sm-2 control-label">离职日期：</label>
                                    <div class="col-sm-10">
                                        <input readonly class="form-control layer-date" id="hello1" name="endtime">
                                        <label class="laydate-icon inline demoicon"
                                               onclick="laydate({elem: '#hello1'});"></label>
                                        <!--<input placeholder="结束日期" class="form-control layer-date" id="end">-->
                                    </div>
                                </div>


                                <div class="hr-line-dashed"></div>
                                <div class="form-group">
                                    <%--title--%>
                                    <label class="col-sm-2 control-label">离职简介：</label>

                                    <div class="col-sm-10">
                                        <input type="text" class="form-control" value="" style="width: 600px"
                                               required="" aria-required="true" name="title">
                                    </div>
                                </div>

                                <div class="hr-line-dashed"></div>
                                <div class="form-group">
                                    <%-- 离职详情--%>
                                    <label class="col-sm-2 control-label">离职原因：</label>

                                    <div class="col-sm-10">
                                        <input type="text" class="form-control" value="" required="" name="cont" aria-required="true"
                                               style="width: 750px;height: 200px">
                                    </div>
                                </div>

                                <div class="hr-line-dashed"></div>
                                <div class="form-group">
                                    <div class="col-sm-4 col-sm-offset-2">
                                        <button class="btn btn-primary" type="submit">提交</button>
                                        <button class="btn btn-white" type="submit">取消</button>
                                    </div>
                                </div>

                            </form>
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


<!-- layerDate plugin javascript -->
<script src="js/plugins/layer/laydate/laydate.js"></script>
<script>
    //外部js调用
    laydate({
        elem: '#hello', //目标元素。由于laydate.js封装了一个轻量级的选择器引擎，因此elem还允许你传入class、tag但必须按照这种方式 '#id .class'
        event: 'focus' //响应事件。如果没有传入event，则按照默认的click
    });

    //日期范围限制
    const start = {
        elem: '#start',
        format: 'YYYY/MM/DD ',
        min: laydate.now(), //设定最小日期为当前日期
        max: '2099-06-16 ', //最大日期
        istime: true,
        istoday: false,
        choose: function (datas) {
            end.min = datas; //开始日选好后，重置结束日的最小日期
            end.start = datas //将结束日的初始值设定为开始日
        }
    };

    laydate(start);
    // laydate(end);
</script>


</body>

</html>
