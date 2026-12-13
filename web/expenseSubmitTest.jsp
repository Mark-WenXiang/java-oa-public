<%--
  Created by IntelliJ IDEA.
  User: FWX
  Date: 2022/10/20
  Time: 上午 11:02
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Title</title>

<%--    <title> - Bootstrap3 表单构建器</title>--%>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/plugins/summernote/summernote.css" rel="stylesheet">
    <link href="css/plugins/summernote/summernote-bs3.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">
</head>
<body>
<h1>费用报销</h1>
<div style="margin-top: 20px">

<div class="col-md-6">

    <div class="form-group" style="margin-top: 20px">
        <label class="col-sm-3 control-label">标题：</label>
        <div class="col-sm-9">
            <input type="text" name="" class="form-control" placeholder="请输入文本">

        </div>
    </div>

    <div class="form-group" style="margin-top: 20px">
        <label class="col-sm-3 control-label">提单人员：</label>
        <div class="col-sm-9">
            <input type="text" name="" class="form-control" placeholder="user">

        </div>
    </div>

    <div class="form-group" style="margin-top: 20px">
        <label class="col-sm-3 control-label">相关客户：</label>
        <div class="col-sm-9">
            <input type="text" name="" class="form-control" placeholder="请输入文本">

        </div>
    </div>

    <div class="form-group" style="margin-top: 20px">
        <label class="col-sm-3 control-label">审核人员：</label>
        <div class="col-sm-9">
            <select class="form-control" name=""></select>
        </div>
    </div>

    <div class="form-group" style="margin-top: 20px">
        <label class="col-sm-3 control-label">报销事由：</label>
        <div class="col-sm-9">
            <input type="text" name="" class="form-control" placeholder="请输入文本">

        </div>
    </div>
</div>


<div class="col-md-6">
    <div class="form-group">
        <label class="col-sm-3 control-label">紧急程度：</label>
        <div class="col-sm-9">
            <select class="form-control" name=""></select>
        </div>
    </div>
    <div class="form-group">
        <label class="col-sm-3 control-label">证明人：</label>
        <div class="col-sm-9">
            <input type="text" name="" class="form-control" placeholder="请输入文本"> <span class="help-block m-b-none">说明文字</span>

        </div>
    </div>
    <div class="form-group">
        <label class="col-sm-3 control-label">报销方式：</label>
        <div class="col-sm-9">
            <select class="form-control" name=""></select>
        </div>
    </div>
    <div class="form-group">
        <label class="col-sm-3 control-label">相关票据：</label>
        <div class="col-sm-9">
            <input type="file" name="" class="form-control">
        </div>
    </div>
</div>
</div>
</body>
</html>
