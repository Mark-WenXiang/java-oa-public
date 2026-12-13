<%@ page import="com.wanho.java175.login.pojo.Login" %>
<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title>费用报销</title>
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
                            <h1>费用报销单</h1>
                            <div class="ibox-tools">
                                <a class="collapse-link">
                                    <i class="fa fa-chevron-up"></i>
                                </a>
                                <a class="dropdown-toggle" data-toggle="dropdown" href="tabs_panels.html#">
                                    <i class="fa fa-wrench"></i>
                                </a>

                                <a class="close-link">
                                    <i class="fa fa-times"></i>
                                </a>
                            </div>
                        </div>


                        <div class="ibox-content">

                            <%--提交报销单 提交报表--%>
                            <form class="form-horizontal m-t" action="${pageContext.request.contextPath}/expenseSubmit.do?method=add" method="post">

                                <%
                                    Login login = (Login) session.getAttribute("login");
                                    String loginUserid = login.getUserid();
                                %>
                                <div class="form-group" hidden>
                                    <label class="col-sm-2 control-label">外部js调用：</label>
                                    <div class="col-sm-10">
                                        <input id="hello" class="laydate-icon form-control layer-date">
                                    </div>
                                </div>

                                <!-- 报销ID id -->
<%--                                <div class="form-group">--%>
<%--                                    <label class="col-sm-2 control-label">报销ID: </label>--%>

<%--                                    <div class="col-sm-10">--%>
<%--                                        <input type="text" class="form-control" value="" style="width: 600px" id="id" >--%>
<%--                                    </div>--%>
<%--                                </div>--%>
                                <%--流程ID--%>


                                <div class="form-group">
                                    <label class="col-sm-2 control-label">申请类型：</label>
                                    <div class="col-sm-10">
                                        <select class="form-control m-b"  name="processid" id="processid" value="1"  style="width: 600px" readonly="readonly" >
                                            <option>费用报销</option>
                                        </select>
                                    </div>
                                </div>

                                <%--状态 states--%>
<%--                                <div class="form-group">--%>
<%--                                    <label class="col-sm-2 control-label">状态：</label>--%>
<%--                                    <div class="col-sm-10">--%>
<%--                                        <select class="form-control m-b" name="states" id="states">--%>
<%--                                            <option>0</option>--%>
<%--                                        </select>--%>
<%--                                    </div>--%>
<%--                                </div>--%>


                                <!-- 申请人id setid -->
                                <div class="form-group">
                                    <label class="col-sm-2 control-label">申请人：</label>

                                    <div class="col-sm-10">
                                        <input type="text" placeholder="" class="form-control" name="setid" value="<%=loginUserid%>" style="width: 600px" readonly="readonly"
                                               required="" aria-required="true" >
                                    </div>
                                </div>

                                <!-- 标题 title -->
                                <div class="form-group">
                                    <label class="col-sm-2 control-label">标题：</label>

                                    <div class="col-sm-10">
                                        <input type="text" class="form-control" value="" name="title" style="width: 600px" id="title">
                                    </div>
                                </div>


                                <!-- 内容 cont -->
                                <div class="form-group">
                                    <label class="col-sm-2 control-label">内容：</label>

                                    <div class="col-sm-10">
                                        <input type="text" class="form-control" value="" name="cont" style="width: 600px" id="cont">
                                    </div>
                                </div>

                                <div class="ibox-content">
                                <h3>
                                    日期选择
                                </h3>
                                    <div class="form-group">
                                        <%--创建时间: createtime--%>
<%--                                        <label class="col-sm-2 control-label" id="createtime">创建时间：</label>--%>
<%--                                        <div class="col-sm-10">--%>
<%--                                            <input readonly class="form-control layer-date" id="hello1" name="">--%>
<%--                                            <label class="laydate-icon inline demoicon"--%>
<%--                                                   onclick="laydate({elem: '#hello1'});"></label>--%>
<%--                                            <!--<input placeholder="结束日期" class="form-control layer-date" id="end">-->--%>
<%--                                        </div>--%>
                                        <%--开始时间 starttime--%>
<%--                                        <label class="col-sm-2 control-label" id="starttime">开始时间：</label>--%>
<%--                                        <div class="col-sm-10">--%>
<%--                                            <input readonly class="form-control layer-date" id="hello2" name="">--%>
<%--                                            <label class="laydate-icon inline demoicon"--%>
<%--                                                   onclick="laydate({elem: '#hello2'});"></label>--%>
<%--                                            <!--<input placeholder="结束日期" class="form-control layer-date" id="end">-->--%>
<%--                                        </div>--%>
                                        <%--修改时间： updatetime--%>
<%--                                        <label class="col-sm-2 control-label" id="updatetime">修改时间：</label>--%>
<%--                                        <div class="col-sm-10">--%>
<%--                                            <input readonly class="form-control layer-date" id="hello3" name="">--%>
<%--                                            <label class="laydate-icon inline demoicon"--%>
<%--                                                   onclick="laydate({elem: '#hello3'});"></label>--%>
<%--                                            <!--<input placeholder="结束日期" class="form-control layer-date" id="end">-->--%>
<%--                                        </div>--%>
                                        <%--结束时间： endtime--%>
                                        <label class="col-sm-2 control-label" id="endtime">期望报销时间：</label>
                                        <div class="col-sm-10">
                                            <input readonly class="form-control layer-date" id="hello4" name="endtime">
                                            <label class="laydate-icon inline demoicon"
                                                   onclick="laydate({elem: '#hello4'});"></label>
                                            <!--<input placeholder="结束日期" class="form-control layer-date" id="end">-->
                                        </div>
                                    </div>
                            </div>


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
        format: 'YYYY/MM/DD hh:mm:ss',
        min: laydate.now(), //设定最小日期为当前日期
        max: '2099-06-16 23:59:59', //最大日期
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
