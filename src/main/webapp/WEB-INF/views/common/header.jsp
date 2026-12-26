<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${param.title} - 校园卡信息管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<div class="topbar">
  <div class="brand">校园卡信息管理系统</div>
  <div class="who">
    <c:out value="${sessionScope.currentUser.username}"/>（<c:out value="${sessionScope.currentUser.roleName}"/>）
    <a href="${pageContext.request.contextPath}/logout">退出登录</a>
  </div>
</div>
<c:set var="role" value="${sessionScope.currentUser.role}"/>
<div class="nav">
  <c:choose>
    <c:when test="${role == 'ADMIN'}">
      <a href="${pageContext.request.contextPath}/admin/dashboard" class="${param.active=='dashboard'?'active':''}">学校大盘</a>
      <a href="${pageContext.request.contextPath}/admin/profile" class="${param.active=='profile'?'active':''}">学生消费画像</a>
      <a href="${pageContext.request.contextPath}/admin/stats" class="${param.active=='stats'?'active':''}">数据统计</a>
      <a href="${pageContext.request.contextPath}/admin/users" class="${param.active=='users'?'active':''}">用户管理</a>
      <a href="${pageContext.request.contextPath}/admin/students" class="${param.active=='students'?'active':''}">学生管理</a>
      <a href="${pageContext.request.contextPath}/admin/merchants" class="${param.active=='merchants'?'active':''}">商家管理</a>
      <a href="${pageContext.request.contextPath}/admin/terminals" class="${param.active=='terminals'?'active':''}">刷卡机管理</a>
    </c:when>
    <c:when test="${role == 'CARD'}">
      <a href="${pageContext.request.contextPath}/card/students" class="active">卡务办理（查学生/开卡/充值）</a>
    </c:when>
    <c:when test="${role == 'STUDENT'}">
      <a href="${pageContext.request.contextPath}/student/home" class="active">我的校园卡</a>
    </c:when>
    <c:when test="${role == 'MERCHANT'}">
      <a href="${pageContext.request.contextPath}/merchant/home" class="active">我的销售看板</a>
    </c:when>
  </c:choose>
</div>
<div class="container">
<c:if test="${not empty flashMessage}">
  <div class="alert ${flashType}"><c:out value="${flashMessage}"/></div>
</c:if>
