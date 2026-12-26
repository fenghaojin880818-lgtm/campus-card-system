<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>提示 - 校园卡信息管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body><div class="container" style="max-width:640px;margin-top:80px">
<div class="card">
<h1>操作提示</h1>
<div class="alert error"><c:out value="${empty errorMessage ? '页面不存在或服务器内部错误' : errorMessage}"/></div>
<p><a class="btn" href="${pageContext.request.contextPath}/home">返回首页</a>
<a class="btn secondary" href="javascript:history.back()">返回上一页</a></p>
</div></div></body></html>
