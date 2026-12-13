<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - FAQ</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">

    <%--    <title> - 按钮</title>--%>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">

    <!-- Sweet Alert -->
    <link href="css/plugins/sweetalert/sweetalert.css" rel="stylesheet">

</head>

<body class="gray-bg">


<div class="row">
    <div class="col-sm-12">
        <div class="wrapper wrapper-content animated fadeInUp">
            <h1>意见审核窗口</h1>

<c:forEach items="${proposeAuditList}" var="audit">
<%--            审核结束 浏览模块--%>
            <div class="faq-item">
                <div class="row">
                    <div class="col-md-7">
                        <a data-toggle="collapse" href="faq.jsp#faq2" class="faq-question">${audit.title}</a>
                        <small><strong>${audit.username}</strong> <i class="fa fa-clock-o"></i>${audit.createtime}</small>
                    </div>
                    <div class="col-md-3">
                        <span class="small font-bold">意见类型</span>
                        <div class="tag-list">
                            <span class="tag-item">${audit.departmentname}</span>

                        </div>
                    </div>


                    <div class="col-md-2 text-right">

                        <p><a class="label label-info" href="${pageContext.request.contextPath}/propose.do?method=updatestates&states=1&proposeid=${audit.proposeid}" >同意</a>
                        </p>

                        <p><a class="label label-danger" href="${pageContext.request.contextPath}/propose.do?method=updatestates&states=2&proposeid=${audit.proposeid}"  >拒绝</a>
                        </p>

                    </div>
                </div>
                <div class="row">
                    <div class="col-sm-12">
                        <div id="faq2" class="panel-collapse collapse faq-answer">
                            <p>
                                    ${audit.cont}
                            </p>
                        </div>
                    </div>
                </div>
            </div>

</c:forEach>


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

<!-- Sweet alert -->
<script src="js/plugins/sweetalert/sweetalert.min.js"></script>

<script>
    $(document).ready(function () {

        $('.demo2').click(function () {

            swal({
                    title: "您确定要同意该条建议吗",
                    text: "同意后将无法恢复，请谨慎操作！",
                    type: "warning",
                    showCancelButton: true,
                    confirmButtonColor: "#DD6B55",
                    confirmButtonText: "是的，我要同意！",
                    cancelButtonText: "让我再考虑一下…",
                    closeOnConfirm: false,
                    closeOnCancel: false
                },
                function (isConfirm) {
                    if (isConfirm) {
                        swal("同意成功！", "该建议已通过审核。", "success");
                    } else {
                        swal("已取消", "您未进行操作！", "error");
                    }
                });
        });

        // $('.demo3').click(function () {
        //     swal({
        //         title: "您确定要删除这条信息吗",
        //         text: "删除后将无法恢复，请谨慎操作！",
        //         type: "warning",
        //         showCancelButton: true,
        //         confirmButtonColor: "#DD6B55",
        //         confirmButtonText: "删除",
        //         closeOnConfirm: false
        //     }, function () {
        //         swal("删除成功！", "您已经永久删除了这条信息。", "success");
        //     });
        // });

        $('.demo4').click(function () {
            swal({
                    title: "您确定要拒绝该条建议吗",
                    text: "删除后将无法恢复，请谨慎操作！",
                    type: "warning",
                    showCancelButton: true,
                    confirmButtonColor: "#DD6B55",
                    confirmButtonText: "是的，我要删除！",
                    cancelButtonText: "让我再考虑一下…",
                    closeOnConfirm: false,
                    closeOnCancel: false
                },
                function (isConfirm) {
                    if (isConfirm) {
                        swal("删除成功！", "该建议已拒绝通过审核。", "success");
                    } else {
                        swal("已取消", "您未进行操作！", "error");
                    }
                });
        });


    });
</script>

</body>

</html>
