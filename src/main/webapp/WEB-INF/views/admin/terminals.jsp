<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="刷卡机管理"/><jsp:param name="active" value="terminals"/></jsp:include>
<h1>刷卡机管理</h1>
<div class="card"><h2>${empty editTerminal ? '添加刷卡机' : '编辑刷卡机'}</h2>
<form method="post" action="${pageContext.request.contextPath}/admin/terminals/save">
<input type="hidden" name="id" value="${editTerminal.id}">
<div class="form-grid">
  <label class="field">机号<input name="terminalNo" value="<c:out value='${editTerminal.terminalNo}'/>" required placeholder="如 POS-009"></label>
  <label class="field">地点<input name="location" value="<c:out value='${editTerminal.location}'/>" required></label>
  <label class="field">所属商家<select name="merchantId" required>
    <c:forEach var="m" items="${merchants}"><option value="${m.id}" ${editTerminal.merchantId==m.id?'selected':''}><c:out value="${m.name}"/></option></c:forEach>
  </select></label>
  <label class="field">使用状态<select name="status">
    <option value="启用" ${editTerminal.status!='停用'?'selected':''}>启用</option>
    <option value="停用" ${editTerminal.status=='停用'?'selected':''}>停用</option>
  </select></label>
  <div class="actions"><button class="btn" type="submit">保存</button>
  <c:if test="${not empty editTerminal}"><a class="btn secondary" href="${pageContext.request.contextPath}/admin/terminals">取消编辑</a></c:if></div>
</div></form></div>
<div class="card">
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/terminals">
  <label class="field grow">搜索机号/地点/商家<input name="q" value="<c:out value='${q}'/>"></label>
  <button class="btn secondary" type="submit">搜索</button>
</form>
<div class="table-wrap"><table>
<tr><th>机号</th><th>地点</th><th>所属商家</th><th>状态</th><th>操作</th></tr>
<c:forEach var="t" items="${terminals}">
<tr><td>${t.terminalNo}</td><td><c:out value="${t.location}"/></td><td><c:out value="${t.merchantName}"/></td>
<td><span class="badge ${t.status=='启用'?'ok':'off'}">${t.status}</span></td>
<td><div class="actions">
  <a class="btn small secondary" href="${pageContext.request.contextPath}/admin/terminals?edit=${t.id}">编辑</a>
  <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/terminals/delete" data-confirm="确认删除该刷卡机？已有消费记录的刷卡机将无法删除。">
    <input type="hidden" name="id" value="${t.id}"><button class="btn small danger" type="submit">删除</button></form>
</div></td></tr>
</c:forEach>
</table></div></div>
<jsp:include page="../common/footer.jsp"/>
