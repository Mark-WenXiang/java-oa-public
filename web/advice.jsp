<%--
  Created by IntelliJ IDEA.
  User: FWX
  Date: 2022/10/18
  Time: 下午 7:06
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>



<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> 意见提交</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/plugins/iCheck/custom.css" rel="stylesheet">
    <link href="css/plugins/summernote/summernote.css" rel="stylesheet">
    <link href="css/plugins/summernote/summernote-bs3.css" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">


</head>

<body>
<%--<div class="col-sm-9 animated fadeInRight">--%>
<div class="col-sm-99 animated fadeInRight">

    <div class="mail-box-header">
        <div class="pull-right tooltip-demo">
            <a href="" class="btn btn-danger btn-sm" data-toggle="tooltip" data-placement="top" title="放弃"><i
                    class="fa fa-times"></i> 放弃</a>
        </div>
        <h2>
            请编辑您的意见
        </h2>
    </div>

    <div class="mail-box">


        <div class="mail-body">

            <form action="${pageContext.request.contextPath}/propose.do?method=addpropose" class="form-horizontal" method="post">

                <div class="form-group">
                    <label class="col-sm-2 control-label">意见标题：</label>

                    <div class="col-sm-10">
                        <input name="title" type="text" class="form-control" value="" style="width:500px" required="" aria-required="true">
                    </div>
                </div>

                <div class="hr-line-dashed"></div>

                <div class="form-group">
                    <label class="col-sm-2 control-label">意见接收人：</label>
                    <div class="col-sm-10">
                        <select class="form-control" name="getuserid"  style="width: 500px" required="" aria-required="true">

                            <c:forEach items="${managerList}" var="manager">
                                <option value="${manager.userid}">
                                        ${manager.departmentname}      ${manager.positionname} ${manager.username}
                                </option>
                            </c:forEach>

                        </select>
                    </div>
                </div>









                <div class="hr-line-dashed"></div>

                <div class="form-group">
                    <label class="col-sm-2 control-label">意见描述：</label>

                    <div class="col-sm-10">

                        <textarea name="cont" cols="30" rows="10" class="form-control" style="width: 750px;height: 200px"
                                  placeholder="请输入意见详情" required="" aria-required="true"></textarea>

                    </div>
                </div>


                <div class="form-group">
                    <div class="col-sm-4 col-sm-offset-2">
                        <button class="btn btn-primary" type="submit">发送</button>

                    </div>


                </div>

            </form>


        </div>



    </div>
</div>
</body>
<script>

</script>

</html>
