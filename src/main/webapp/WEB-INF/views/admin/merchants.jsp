<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="商家管理"/><jsp:param name="active" value="merchants"/></jsp:include>
<h1>商家管理</h1>
<div class="card"><h2>${empty editMerchant ? '添加商家' : '编辑商家'}</h2>
<form method="post" action="${pageContext.request.contextPath}/admin/merchants/save">
<input type="hidden" name="id" value="${editMerchant.id}">
<div class="form-grid">
  <label class="field">商家名称<input name="name" value="<c:out value='${editMerchant.name}'/>" required></label>
  <label class="field">地点<input name="location" value="<c:out value='${editMerchant.location}'/>" required></label>
  <label class="field">联系方式<input name="contact" value="<c:out value='${editMerchant.contact}'/>"></label>
  <c:if test="${empty editMerchant}">
  <label class="field">商家登录账号（可选，密码123456）<input name="account" placeholder="如 merchant04"></label>
  </c:if>
  <div class="actions"><button class="btn" type="submit">保存</button>
  <c:if test="${not empty editMerchant}"><a class="btn secondary" href="${pageContext.request.contextPath}/admin/merchants">取消编辑</a></c:if></div>
</div></form></div>
<div class="card">
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/merchants">
  <label class="field grow">搜索商家/地点<input name="q" value="<c:out value='${q}'/>"></label>
  <button class="btn secondary" type="submit">搜索</button>
</form>
<div class="table-wrap"><table>
<tr><th>商家名称</th><th>地点</th><th>联系方式</th><th>刷卡机数量</th><th>操作</th></tr>
<c:forEach var="m" items="${merchants}">
<tr><td><c:out value="${m.name}"/></td><td><c:out value="${m.location}"/></td><td><c:out value="${m.contact}"/></td>
<td>${m.terminalCount}</td>
<td><div class="actions">
  <a class="btn small secondary" href="${pageContext.request.contextPath}/admin/merchants?edit=${m.id}">编辑</a>
  <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/merchants/delete" data-confirm="确认删除该商家？已有刷卡机/账号的商家将无法删除。">
    <input type="hidden" name="id" value="${m.id}"><button class="btn small danger" type="submit">删除</button></form>
</div></td></tr>
</c:forEach>
</table></div></div>
<jsp:include page="../common/footer.jsp"/>
