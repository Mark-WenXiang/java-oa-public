<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> 意见箱-faq</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">

</head>

<body class="gray-bg">
    <div class="row">
        <div class="col-sm-12">
            <div class="wrapper wrapper-content animated fadeInUp">

                <div class="ibox-content m-b-sm border-bottom">
                    <div class="text-center p-lg">
                        <h2>请提交您宝贵的意见，我们将竭诚为您服务！</h2>
                        <span>您可以点击</span>
                        <a title="Create new cluster" class="btn btn-primary btn-sm" href="advice.jsp"><i class="fa fa-plus">新</i> <span class="bold">建</span>
                        </a>来反馈您的意见
                    </div>
                </div>

<%--                意见记录 检索--%>
<c:forEach items="${proposeList}" var="propose">
                <div class="faq-item">
                    <div class="row">
                        <div class="col-md-7">
                            <a data-toggle="collapse" href="faq.jsp#faq1" class="faq-question">${propose.title}</a>
                            <small><strong>${propose.username}</strong> <i class="fa fa-clock-o"></i> ${propose.createtime}</small>
                        </div>

                        <div class="col-md-3">
                            <span class="small font-bold">意见类型</span>
                            <div class="tag-list">
                                <span class="tag-item">${propose.departmentname}</span>
<%--                                <span class="tag-item">理财</span>--%>
                            </div>
                        </div>
                        <c:if test="${propose.states == '0'}">
                        <div class="col-md-2 text-right">
                            <td><a href="#"><i class="fa  text-xxx">未审核</i></a></td>
                        </div>
                        </c:if>
                        <c:if test="${propose.states == '2'}">
                            <div class="col-md-2 text-right">
                                <td><a href="#"><i class="fa fa-remove text-xxx">未通过</i></a></td>
                            </div>
                        </c:if>
                        <c:if test="${propose.states == '1'}">
                            <div class="col-md-2 text-right">
                                <td><a href="#"><i class="fa fa-check text-navy"></i> 通过</a></td>
                            </div>
                        </c:if>

                    </div>
                    <div class="row">
                        <div class="col-sm-12">
                            <div id="faq1" class="panel-collapse collapse faq-answer">
                                <p>
                                        ${propose.cont}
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

    
    

</body>

</html>
