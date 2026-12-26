<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="用户管理"/><jsp:param name="active" value="users"/></jsp:include>
<h1>用户管理</h1>
<div class="card"><h2>${empty editUser ? '添加用户' : '编辑用户'}</h2>
<form method="post" action="${pageContext.request.contextPath}/admin/users/save">
<input type="hidden" name="id" value="${editUser.id}">
<div class="form-grid">
  <label class="field">账号<input name="username" value="<c:out value='${editUser.username}'/>" ${empty editUser?'required':'readonly'}></label>
  <c:if test="${empty editUser}"><label class="field">初始密码<input name="password" required placeholder="至少6位"></label></c:if>
  <label class="field">角色<select name="role">
    <option value="ADMIN" ${editUser.role=='ADMIN'?'selected':''}>系统管理员（学校）</option>
    <option value="CARD" ${editUser.role=='CARD'?'selected':''}>卡务中心</option>
    <option value="STUDENT" ${editUser.role=='STUDENT'?'selected':''}>学生</option>
    <option value="MERCHANT" ${editUser.role=='MERCHANT'?'selected':''}>商家</option>
  </select></label>
  <label class="field">关联学号（学生角色填写）<input name="studentNo" value="<c:out value='${editUser.studentNo}'/>"></label>
  <label class="field">关联商家（商家角色选择）<select name="merchantId"><option value="">-- 不关联 --</option>
    <c:forEach var="m" items="${merchants}"><option value="${m.id}" ${editUser.merchantId==m.id?'selected':''}><c:out value="${m.name}"/></option></c:forEach>
  </select></label>
  <label class="field">状态<select name="status">
    <option value="1" ${editUser.status!=0?'selected':''}>启用</option>
    <option value="0" ${editUser.status==0?'selected':''}>停用</option>
  </select></label>
  <div class="actions"><button class="btn" type="submit">保存</button>
  <c:if test="${not empty editUser}"><a class="btn secondary" href="${pageContext.request.contextPath}/admin/users">取消编辑</a></c:if></div>
</div></form></div>
<div class="card">
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/users">
  <label class="field grow">搜索账号/姓名/商家<input name="q" value="<c:out value='${q}'/>"></label>
  <button class="btn secondary" type="submit">搜索</button>
</form>
<div class="table-wrap"><table>
<tr><th>账号</th><th>角色</th><th>关联信息</th><th>状态</th><th>操作</th></tr>
<c:forEach var="u" items="${users}">
<tr><td>${u.username}</td><td>${u.roleName}</td>
<td><c:out value="${u.studentName}"/> ${u.studentNo}<c:out value="${u.merchantName}"/></td>
<td><span class="badge ${u.status==1?'ok':'off'}">${u.status==1?'启用':'停用'}</span></td>
<td><div class="actions">
  <a class="btn small secondary" href="${pageContext.request.contextPath}/admin/users?edit=${u.id}">编辑</a>
  <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/users/toggle">
    <input type="hidden" name="id" value="${u.id}"><button class="btn small warn" type="submit">${u.status==1?'停用':'启用'}</button></form>
  <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/users/reset" data-confirm="确认重置该用户密码为 123456？">
    <input type="hidden" name="id" value="${u.id}"><button class="btn small secondary" type="submit">重置密码</button></form>
  <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/users/delete" data-confirm="确认删除该用户？">
    <input type="hidden" name="id" value="${u.id}"><button class="btn small danger" type="submit">删除</button></form>
</div></td></tr>
</c:forEach>
</table></div></div>
<jsp:include page="../common/footer.jsp"/>
