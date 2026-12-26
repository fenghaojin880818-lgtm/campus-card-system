<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>登录 - 校园卡信息管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<div class="login-wrap">
<div class="login-card">
  <h1>校园卡信息管理系统</h1>
  <c:if test="${not empty errorMessage}"><div class="alert error"><c:out value="${errorMessage}"/></div></c:if>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <div class="form-grid">
      <label class="field">账号
        <input id="username" name="username" value="<c:out value='${username}'/>" required placeholder="请输入账号">
      </label>
      <label class="field">密码
        <input id="password" name="password" type="password" required placeholder="请输入密码">
      </label>
      <button class="btn" type="submit">登 录</button>
    </div>
  </form>
  <div class="demo-accounts">
    <h2>演示账号（点击一行自动填充）</h2>
    <div class="table-wrap"><table>
      <tr><th>角色视角</th><th>账号</th><th>密码</th><th>登录后看什么</th></tr>
      <tr data-user="admin" data-pass="admin123"><td>管理员（学校）</td><td>admin</td><td>admin123</td><td>学校大盘、学生消费画像、基础信息管理、数据统计</td></tr>
      <tr data-user="card01" data-pass="card123"><td>卡务中心</td><td>card01</td><td>card123</td><td>开卡、挂失/解挂/注销、充值、查学生记录</td></tr>
      <tr data-user="233401010211" data-pass="123456"><td>学生（赵一帆）</td><td>233401010211</td><td>123456</td><td>本人余额、模拟消费、充值/消费记录、改密码</td></tr>
      <tr data-user="merchant01" data-pass="123456"><td>商家（梧桐食堂）</td><td>merchant01</td><td>123456</td><td>本店销售看板：销售额、客单价、刷卡机排行、趋势</td></tr>
      <tr data-user="merchant02" data-pass="123456"><td>商家（蓝天超市）</td><td>merchant02</td><td>123456</td><td>只看蓝天超市自己的销售</td></tr>
    </table></div>
    <p class="muted">其他学生账号均为本人学号 / 123456；商家 merchant03 为湖畔咖啡吧。</p>
  </div>
</div>
</div>
</body>
</html>
