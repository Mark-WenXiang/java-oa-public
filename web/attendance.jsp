<%@ page import="com.wanho.java175.attendance.pojo.Attendance" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Date" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>

    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <title> - 日历</title>
    <meta name="keywords" content="">
    <meta name="description" content="">

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.css?v=4.4.0" rel="stylesheet">

    <link href="css/plugins/iCheck/custom.css" rel="stylesheet">

    <link href="css/plugins/fullcalendar/fullcalendar.css" rel="stylesheet">
    <link href="css/plugins/fullcalendar/fullcalendar.print.css" rel="stylesheet">

    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">

</head>

<script>
    var i=0;
    function myDate(){
        var now=new Date();
        var year=now.getFullYear();
        var month=now.getMonth()+1;
        var day=now.getDate();
        var hours=now.getHours();
        var minutes=now.getMinutes();
        var seconds=now.getSeconds();

        document.getElementById("nowtime").innerHTML=year+"年"+month+"月"+day+"日"+hours+"："+minutes+"："+seconds;
    }
    setInterval(myDate,1000);
</script>
<%--打卡总表--%>
<body class="gray-bg">
    <div class="wrapper wrapper-content">
        <div class="row animated fadeInDown">
            <div class="col-sm-3">
                <div class="ibox float-e-margins">
                    <div class="ibox-title">
                        <h5>打卡日期栏</h5>
                        <div class="ibox-tools">
                            <a class="collapse-link">
                                <i class="fa fa-chevron-up"></i>
                            </a>
                            <a class="dropdown-toggle" data-toggle="dropdown" href="attendance.jsp#">
                                <i class="fa fa-wrench"></i>
                            </a>
                            <ul class="dropdown-menu dropdown-user">
                                <li><a href="attendance.jsp#">选项1</a>
                                </li>
                                <li><a href="attendance.jsp#">选项2</a>
                                </li>
                            </ul>
                            <a class="close-link">
                                <i class="fa fa-times"></i>
                            </a>
                        </div>
                    </div>
                    <div class="ibox-content">
                        <div id='external-events'>
                            <p>请选择</p>

                    <form action="${pageContext.request.contextPath}/attendance.do?method=addMorning" method="post">
                             <%--此处进行签到录入功能  导入到***数据 表中--%>
                            <div class='external-event navy-bg'style="width: 70%">签到</div>
                            <button class="btn btn-outline btn-primary dim" type="submit" ><i class="fa fa-check"></i>
                            </button>
                    </form>

                    <form action="${pageContext.request.contextPath}/attendance.do?method=addAfternoon" method="post">
                            <%--此处进行签退录入功能  导入到***数据 表中--%>
                            <div class='external-event navy-bg' style="width: 70%">签退</div>
                            <button class="btn btn-primary dim" type="submit"><i class="fa fa-check"></i>
                            </button>
                    </form>


                            <c:if test="${(add == true) or (update == true)}">
                            <h1><i class="text-xxx"> ${msg}</i></h1>
                            </c:if>

                             <%--回显日期和时间--%>
                            <p class="m-t">

                                <label id="nowtime"></label>
                            </p>

                        </div>
                    </div>
                </div>

                <c:if test="${(add == false) or (update ==false)}">
                <div class="ibox float-e-margins">
                    <div class="ibox-content">
                        <h2>签到状态</h2> ${msgadd}

                    </div>
                </div>
                </c:if>

            </div>
            <div class="col-sm-9">
                <div class="ibox float-e-margins">
                    <div class="ibox-title">
                        <h5>FullCalendar示例 </h5>
                        <div class="ibox-tools">
                            <a class="collapse-link">
                                <i class="fa fa-chevron-up"></i>
                            </a>
                            <a class="dropdown-toggle" data-toggle="dropdown" href="attendance.jsp#">
                                <i class="fa fa-wrench"></i>
                            </a>
                            <ul class="dropdown-menu dropdown-user">
                                <li><a href="attendance.jsp#">选项1</a>
                                </li>
                                <li><a href="attendance.jsp#">选项2</a>
                                </li>
                            </ul>
                            <a class="close-link">
                                <i class="fa fa-times"></i>
                            </a>
                        </div>
                    </div>
                    <div class="ibox-content">
                        <div id="calendar"></div>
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


    <script src="js/jquery-ui.custom.min.js"></script>

    <!-- iCheck -->
    <script src="js/plugins/iCheck/icheck.min.js"></script>

    <!-- Full Calendar -->
    <script src="js/plugins/fullcalendar/fullcalendar.min.js"></script>

    <script>
        $(document).ready(function () {

            $('.i-checks').iCheck({
                checkboxClass: 'icheckbox_square-green',
                radioClass: 'iradio_square-green',
            });

            /* initialize the external events
             -----------------------------------------------------------------*/

            $('#external-events div.external-event').each(function () {

                // create an Event Object (http://arshaw.com/fullcalendar/docs/event_data/Event_Object/)
                // it doesn't need to have a start or end
                var eventObject = {
                    title: $.trim($(this).text()) // use the element's text as the event title
                };

                // store the Event Object in the DOM element so we can get to it later
                $(this).data('eventObject', eventObject);

                // make the event draggable using jQuery UI
                $(this).draggable({
                    zIndex: 999,
                    revert: true, // will cause the event to go back to its
                    revertDuration: 0 //  original position after the drag
                });

            });


            /* initialize the calendar
             -----------------------------------------------------------------*/

            $('#calendar').fullCalendar({
                header: {
                    left: 'prev,next',
                    center: 'title',
                    right: 'month,agendaWeek,agendaDay'
                },
                editable: true,
                droppable: true, // this allows things to be dropped onto the calendar !!!
                drop: function (date, allDay) { // this function is called when something is dropped

                    // retrieve the dropped element's stored Event Object
                    var originalEventObject = $(this).data('eventObject');

                    // we need to copy it, so that multiple events don't have a reference to the same object
                    var copiedEventObject = $.extend({}, originalEventObject);

                    // assign it the date that was reported
                    copiedEventObject.start = date;
                    copiedEventObject.allDay = allDay;

                    // render the event on the calendar
                    // the last `true` argument determines if the event "sticks" (http://arshaw.com/fullcalendar/docs/event_rendering/renderEvent/)
                    $('#calendar').fullCalendar('renderEvent', copiedEventObject, true);

                    // is the "remove after drop" checkbox checked?
                    if ($('#drop-remove').is(':checked')) {
                        // if so, remove the element from the "Draggable Events" list
                        $(this).remove();
                    }

                },
                events: [
                    <%
                    List<Attendance> attendanceList =   (List<Attendance>) request.getAttribute("myAttendance");
                    if(attendanceList!=null){
                        for (Attendance list: attendanceList ) {

                            Date date = new Date();
                            java.sql.Date sDate = new java.sql.Date(date.getTime());
                if (list.getYmd()!=sDate){


                             if(list.getStates().equals("1")){
                        %>
                            {
                                title: '迟到',
                                start: new Date(<%=list.getYear()%> , <%=list.getMonth()-1%> , <%=list.getDay()%>)
                            },

                <%
                    } else if (list.getStates().equals("1")) {
                  %>
                            {
                                title: '早退',
                                start: new Date(<%=list.getYear()%> , <%=list.getMonth()-1%> , <%=list.getDay()%>)
                            },


                <%
                    }else if (list.getStates().equals("0") && list.getStatesa().equals("0")){
                %>
                            {
                                title: '满勤',
                                start: new Date(<%=list.getYear()%> , <%=list.getMonth()-1%> , <%=list.getDay()%>)
                            },

                    <%
                        }
                             }

                            }
                        }
                        %>

                ],
            });


        });
    </script>
    
    

</body>

</html>
