<%--
  Created by IntelliJ IDEA.
  User: 26764
  Date: 2022/10/24
  Time: 11:27
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Title</title>
</head>
<body>
<input type="hidden" id="ctx" value="${pageContext.request.contextPath}">
<h1>通过短信找回密码</h1>
<form class="m-t" role="form" onsubmit="return false">
手机号码:<input type="text" id="phone" name="phone"  value=""><br>
验证码:<input type="text" id="code"><button type="button" id="sendBtn">发送验证码</button>
<hr>
<button type="button" id="findPswd">找回密码</button>
<br>
</form>
<script src="${pageContext.request.contextPath}/js/jquery.min.js"></script>
<script src="${pageContext.request.contextPath}/js/getPswd.js"></script>
</body>
</html>