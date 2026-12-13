<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> 我的流程申请</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico">
    <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <!-- jqgrid-->
    <link href="css/plugins/jqgrid/ui.jqgrid.css?0820" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=oa-1.0" rel="stylesheet">

    <style>
        /* Additional style to fix warning dialog position */

        #alertmod_table_list_2 {
            top: 900px !important;
        }
    </style>

</head>

<body class="gray-bg">

<h1 style="margin-left: 50px">我的流程申请记录</h1>


<div class="wrapper wrapper-content  animated fadeInRight">
    <div class="row">
        <div class="col-sm-12">
            <div class="ibox ">

                <div class="ibox-content">

                    <h4 class="m-t">申请记录表</h4>


                    <div class="jqGrid_wrapper">
                        <table id="table_list_2"></table>
                        <div id="pager_list_2"></div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- 全局js -->
<script src="js/jquery.min.js?v=2.1.4"></script>
<script src="js/bootstrap.min.js?v=3.3.6"></script>


<!-- Peity -->
<script src="js/plugins/peity/jquery.peity.min.js"></script>

<!-- jqGrid -->
<script src="js/plugins/jqgrid/i18n/grid.locale-cn.js?0820"></script>
<script src="js/plugins/jqgrid/jquery.jqGrid.min.js?0820"></script>

<!-- 自定义js -->
<script src="js/content.js?v=1.0.0"></script>

<!-- Page-Level Scripts -->
<script>
    $(document).ready(function () {

        $.jgrid.defaults.styleUI = 'Bootstrap';
        // Examle data for jqGrid
        var mydata = [
            {
                ID: "0135438402",
                title: "关于B座大楼沙发",
                applicant: "张三",
                type: "费用报销",
                date: "2015.09.10",
                details: "关于B座二楼待客厅沙发破损修复报销",
                state: "通过"
            },

            {
                ID: "0135438402",
                title: "关于a座地下室",
                applicant: "李四",
                type: "费用报销",
                date: "2019.12.11",
                details: "关于a座地下室野猫流浪猫粮问题",
                <%
                boolean t = false;
                if (t){
                    %>
                state: "通过"
                <%
            }else{
            %>
                state: "未通过"
                <%
              }
              %>
            },

            // {
            //     id: "2",
            //     invdate: "2010-05-25",
            //     name: "test2",
            //     note: "note2",
            //     tax: "20.00",
            //     total: "320.00"
            // },
            // {
            //     id: "3",
            //     invdate: "2007-09-01",
            //     name: "test3",
            //     note: "note3",
            //     tax: "30.00",
            //     total: "430.00"
            // },
            //
            // {
            //     id: "29",
            //     invdate: "2007-09-01",
            //     name: "test3",
            //     note: "note3",
            //     amount: "400.00",
            //     tax: "30.00",
            //     total: "430.00"
            // }
        ];

        // Configuration for jqGrid Example 2
        $("#table_list_2").jqGrid({
            data: mydata,
            datatype: "local",
            height: 450,
            autowidth: true,
            shrinkToFit: true,
            rowNum: 20,
            rowList: [10, 20, 30],
            colNames: ['流程单号', '申请标题', '申请人', '申请类型', '申请日期', '内容详情', '状态'],
            colModel: [
                {
                    name: 'ID',
                    index: 'ID',
                    editable: false,//是否允许编辑
                    width: 60,
                    sorttype: "int",//排序类型
                    search: true//是否允许查找
                },
                {
                    name: 'title',
                    index: 'title',
                    editable: true,
                    width: 90,
                    // sorttype: "date",//排序数据类型
                    // formatter: "date"//初始化 格式化
                },
                {
                    name: 'applicant',
                    index: 'applicant',
                    editable: true,//是否允许编辑
                    width: 65
                },
                {
                    name: 'type',
                    index: 'type',
                    editable: true,
                    width: 50,
                    // sorttype: "float",//排序数据类型
                    // formatter: "number"//初始化 格式化
                },
                {
                    name: 'date',
                    index: 'date',
                    editable: true,
                    width: 50,
                    sorttype: "date",
                    formatter: "date"
                },
                {
                    name: 'details',
                    index: 'details',
                    editable: true,
                    width: 120,
                    align: "center",//右对齐
                    // sorttype: "float"
                },
                {
                    name: 'state',
                    index: 'state',
                    editable: true,
                    width: 40,
                    sortable: false
                }

            ],
            pager: "#pager_list_2",
            viewrecords: true,
            caption: "jqGrid 示例2",
            add: true,
            edit: true,
            addtext: 'Add',
            edittext: 'Edit',
            hidegrid: false
        });

        // Add selection
        $("#table_list_2").setSelection(4, true);


        // Setup buttons
        $("#table_list_2").jqGrid('navGrid', '#pager_list_2', {
            edit: true,
            add: true,
            del: true,
            search: true
        }, {
            height: 200,
            reloadAfterSubmit: true
        });

        // Add responsive to jqGrid
        $(window).bind('resize', function () {
            var width = $('.jqGrid_wrapper').width();
            $('#table_list_2').setGridWidth(width);
        });
    });
</script>


</body>

</html>
