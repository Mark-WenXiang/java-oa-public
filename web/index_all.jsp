<%@ page import="com.wanho.java175.login.pojo.Login" %><%--
  Created by IntelliJ IDEA.
  User: 12442
  Date: 2022/10/17
  Time: 15:14
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>






<html>

  <head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="renderer" content="webkit">
      <meta http-equiv="X-UA-Compatible" content="IE=edge,chrome=1">
    <title> hAdmin- 主页</title>

    <meta name="keywords" content="">
    <meta name="description" content="">

    <!--[if lt IE 9]>
    <meta http-equiv="refresh" content="0;ie.html" />
    <![endif]-->

    <link rel="shortcut icon" href="favicon.ico"> <link href="css/bootstrap.min.css?v=3.3.6" rel="stylesheet">
    <link href="css/font-awesome.min.css?v=4.4.0" rel="stylesheet">
    <link href="css/animate.css" rel="stylesheet">
    <link href="css/style.css?v=4.1.0" rel="stylesheet">
  </head>

  <body class="fixed-sidebar full-height-layout gray-bg" style="overflow:hidden">
  <div id="wrapper">
    <!--左侧导航开始-->
    <nav class="navbar-default navbar-static-side" role="navigation">
      <div class="nav-close"><i class="fa fa-times-circle"></i>
      </div>
      <div class="sidebar-collapse">
        <ul class="nav" id="side-menu">
          <li class="nav-header">
            <div class="dropdown profile-element">
              <a data-toggle="dropdown" class="dropdown-toggle" href="#">
                                <span class="clear">
                                    <span class="block m-t-xs" style="font-size:20px;">
                                        <i class="fa fa-area-chart"></i>
                                        <strong class="font-bold">hAdmin</strong>
                                    </span>
                                </span>
              </a>
            </div>
            <div class="logo-element">hAdmin
            </div>
          </li>

<%--          快捷功能菜单栏--%>
          <li class="hidden-folded padder m-t m-b-sm text-muted text-xs">
            <span class="ng-scope">快捷功能</span>
          </li>


          <li>
            <a class="J_menuItem" href="index_v1.jsp">
              <i class="fa fa-home"></i>
              <span class="nav-label">主页</span>
            </a>
          </li>

          <li>
            <a href="#">
              <i class="fa fa fa-bar-chart-o"></i>
              <span class="nav-label">项目管理</span>
              <span class="fa arrow"></span>
            </a>

            <ul class="nav nav-second-level">
              <li>
                <a class="J_menuItem" href="add-project.jsp">新建项目</a>
              </li>

                <li>
                    <a class="J_menuItem" href="my-projects.jsp">我的项目</a>
                </li>

              <li>
                <a class="J_menuItem" href="all-projects.jsp">所有项目</a>
              </li>
            </ul>
          </li>

          <li>
            <a href="#">
              <i class="fa fa fa-bar-chart-o"></i>
              <span class="nav-label">部门管理</span>
              <span class="fa arrow"></span>
            </a>
            <ul class="nav nav-second-level">
              <li>
                <a class="J_menuItem" href="${pageContext.request.contextPath}/dep.do?method=depList">部门信息</a>
              </li>
                <li>
                <a class="J_menuItem" href="${pageContext.request.contextPath}/dep.do?method=toAddView">新建部门</a>
              </li>
                <li>
                <a class="J_menuItem" href="${pageContext.request.contextPath}/dep.do?method=myinformationDep">我的部门</a>
              </li>

            </ul>
          </li>


          <li class="line dk"></li>
          <li class="hidden-folded padder m-t m-b-sm text-muted text-xs">
            <span class="ng-scope">公司业务</span>
          </li>
          <li>
            <a href="mailbox.jsp"><i class="fa fa-envelope"></i> <span class="nav-label">信箱 </span><span class="label label-warning pull-right"></span></a>
            <ul class="nav nav-second-level">
              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/email.do?method=allView">查看邮件</a>
              </li>
              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/email.do?method=sendEmailView">写信</a>
              </li>
            </ul>
          </li>
          <li>
            <a href="#"><i class="fa fa-edit"></i> <span class="nav-label">员工信息</span><span class="fa arrow"></span></a>
            <ul class="nav nav-second-level">
              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/user.do?method=userList">全体员工</a>
              </li>
              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/user.do?method=toAddView">添加员工</a>
              </li>
                <li><a class="J_menuItem" href="${pageContext.request.contextPath}/user.do?method=mySelectById">查看个人</a>
                </li>
                <li><a class="J_menuItem" href="${pageContext.request.contextPath}/user.do?method=myUpdateView">修改个人</a>
                </li>

            </ul>
          </li>
          <li>
            <a href="#"><i class="fa fa-desktop"></i> <span class="nav-label">我的</span><span class="fa arrow"></span></a>
            <ul class="nav nav-second-level">

              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/user.do?method=contactsView">联系人</a>
              </li>
              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/user.do?method=myView">个人资料</a>
              </li>

              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/user.do?method=toDepartmentView">团队管理</a>
              </li>

              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/customer.do?method=customerView">客户管理</a>
              </li>

              <li>
                <a href="#">博客 <span class="fa arrow"></span></a>
                <ul class="nav nav-third-level">
                  <li><a class="J_menuItem" href="blog.html">文章列表</a>
                  </li>
                  <li><a class="J_menuItem" href="article.html">文章详情</a>
                  </li>
                </ul>
              </li>


              <li>
                <a href="#">提交意见 <span class="fa arrow"></span></a>
                <ul class="nav nav-third-level">
                  <li><a class="J_menuItem" href="${pageContext.request.contextPath}/propose.do?method=adviceList">发送</a>
                  </li>
                  <li><a class="J_menuItem" href="${pageContext.request.contextPath}/propose.do?method=proposeList">意见箱</a>
                  </li>
                  <li><a class="J_menuItem" href="${pageContext.request.contextPath}/propose.do?method=auditList&auditStates=0">建议审核</a>
                  </li>
                </ul>
              </li>


              <li>
                  <a class="J_menuItem" href="${pageContext.request.contextPath}/schedule.do?method=allView">日程</a>
              </li>
              <li><a class="J_menuItem" href="pin_board.html">标签墙</a>
              </li>

            </ul>
          </li>
          <li class="line dk"></li>
          <li class="hidden-folded padder m-t m-b-sm text-muted text-xs">
            <span class="ng-scope">考勤业务</span>
          </li>
          <li>
            <a class="J_menuItem" href="${pageContext.request.contextPath}/attendance.do?method=allView"><i class="fa fa-magic"></i> <span class="nav-label">打卡</span></a>
          </li>
          <li>
            <a href="#"><i class="fa fa-cutlery"></i> <span class="nav-label">工资查询</span><span class="fa arrow"></span></a>
            <ul class="nav nav-second-level">
              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/wages.do?method=myList">我的工资</a>
              </li>
              <li><a class="J_menuItem" href="${pageContext.request.contextPath}/wages.do?method=list">基本工资</a>
              </li>
                <li><a class="J_menuItem" href="${pageContext.request.contextPath}/wages.do?method=payList">全体工资</a>
                </li>
            </ul>
          </li>

          <li class="line dk"></li>
          <li class="hidden-folded padder m-t m-b-sm text-muted text-xs">
            <span class="ng-scope">业务流程</span>
          </li>
<%--          <li>--%>
<%--            <a class="J_menuItem" href="attendance.jsp"><i class="fa fa-magic"></i> <span class="nav-label">打卡</span></a>--%>
<%--          </li>--%>
          <li>
            <a href="#"><i class="fa fa-cutlery"></i> <span class="nav-label">流程管理</span><span class="fa arrow"></span></a>
            <ul class="nav nav-second-level">
              <li><a class="J_menuItem" href="processCreate.jsp">新建流程</a>
              </li>

                <li><a class="J_menuItem" href="${pageContext.request.contextPath}/ProApply.do?method=proAppplyList">我的申请</a>
              </li>

                <li><a class="J_menuItem" href="${pageContext.request.contextPath}/ProcessAudit.do?method=processAuditList">流程审核</a>
                </li>
            </ul>
          </li>



        </ul>
      </div>
    </nav>
    <!--左侧导航结束-->
    <!--右侧部分开始-->
    <div id="page-wrapper" class="gray-bg dashbard-1">

<%--        右侧顶部邮箱按钮显示--%>
      <div class="row border-bottom">
        <nav class="navbar navbar-static-top" role="navigation" style="margin-bottom: 0">
          <div class="navbar-header"><a class="navbar-minimalize minimalize-styl-2 btn btn-info " href="#"><i class="fa fa-bars"></i> </a>
            <form role="search" class="navbar-form-custom" method="post" action="search_results.html">
              <div class="form-group">
<%--                <input type="text" placeholder="请输入您需要查找的内容 …" class="form-control" name="top-search" id="top-search">--%>
              </div>
            </form>
          </div>
          <ul class="nav navbar-top-links navbar-right">
            <li class="dropdown">
              <a class="J_menuItem" data-toggle="dropdown" href="mailbox.jsp">
                <i class="fa fa-envelope"></i> <span class="label label-warning">16</span>
              </a>
            </li>
            <li class="dropdown">
              <a class="dropdown-toggle count-info" data-toggle="dropdown" href="#">
                <i class="fa fa-bell"></i> <span class="label label-primary">8</span>
              </a>
              <ul class="dropdown-menu dropdown-alerts">
                <li>
                  <a href="mailbox.jsp">
                    <div>
                      <i class="fa fa-envelope fa-fw"></i> 您有16条未读消息
                      <span class="pull-right text-muted small">4分钟前</span>
                    </div>
                  </a>
                </li>
                <li class="divider"></li>
                <li>
                  <a href="profile.html">
                    <div>
                      <i class="fa fa-qq fa-fw"></i> 3条新回复
                      <span class="pull-right text-muted small">12分钟钱</span>
                    </div>
                  </a>
                </li>
                <li class="divider"></li>
                <li>
                  <div class="text-center link-block">
                    <a class="J_menuItem" href="notifications.html">
                      <strong>查看所有 </strong>
                      <i class="fa fa-angle-right"></i>
                    </a>
                  </div>
                </li>
              </ul>
            </li>
          </ul>
        </nav>
      </div>


      <div class="row J_mainContent" id="content-main">
        <iframe id="J_iframe" width="100%" height="100%" src="index_v1.jsp" frameborder="0" data-id="index_v1.html" seamless></iframe>
      </div>
    </div>
    <!--右侧部分结束-->
  </div>

  <!-- 全局js -->
  <script src="js/jquery.min.js?v=2.1.4"></script>
  <script src="js/bootstrap.min.js?v=3.3.6"></script>
  <script src="js/plugins/metisMenu/jquery.metisMenu.js"></script>
  <script src="js/plugins/slimscroll/jquery.slimscroll.min.js"></script>
  <script src="js/plugins/layer/layer.min.js"></script>

  <!-- 自定义js -->
  <script src="js/hAdmin.js?v=4.1.0"></script>
  <script type="text/javascript" src="js/index.js"></script>

  <!-- 第三方插件 -->
  <script src="js/plugins/pace/pace.min.js"></script>

  </body>
</html>
