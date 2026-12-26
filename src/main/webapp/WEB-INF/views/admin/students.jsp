<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="学生管理"/><jsp:param name="active" value="students"/></jsp:include>
<h1>学生管理</h1>
<div class="card"><h2>${empty editStudent ? '添加学生' : '编辑学生'}</h2>
<form method="post" action="${pageContext.request.contextPath}/admin/students/save">
<input type="hidden" name="id" value="${editStudent.id}">
<div class="form-grid">
  <label class="field">学号<input name="studentNo" value="<c:out value='${editStudent.studentNo}'/>" required></label>
  <label class="field">姓名<input name="name" value="<c:out value='${editStudent.name}'/>" required></label>
  <label class="field">班级<input name="className" value="<c:out value='${editStudent.className}'/>" required></label>
  <c:if test="${empty editStudent}">
  <label class="field">同时创建登录账号（学号/123456）<select name="createAccount">
    <option value="1">是</option><option value="0">否</option></select></label>
  </c:if>
  <div class="actions"><button class="btn" type="submit">保存</button>
  <c:if test="${not empty editStudent}"><a class="btn secondary" href="${pageContext.request.contextPath}/admin/students">取消编辑</a></c:if></div>
</div></form></div>
<div class="card">
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/students">
  <label class="field grow">搜索学号/姓名/班级<input name="q" value="<c:out value='${q}'/>"></label>
  <button class="btn secondary" type="submit">搜索</button>
</form>
<div class="table-wrap"><table>
<tr><th>学号</th><th>姓名</th><th>班级</th><th>卡号</th><th>余额</th><th>卡状态</th><th>操作</th></tr>
<c:forEach var="s" items="${students}">
<tr><td>${s.studentNo}</td><td><c:out value="${s.name}"/></td><td><c:out value="${s.className}"/></td>
<td>${empty s.cardNo?'未开卡':s.cardNo}</td>
<td><c:if test="${not empty s.balance}">¥<fmt:formatNumber value="${s.balance}" pattern="0.00"/></c:if></td>
<td><c:if test="${not empty s.cardStatus}"><span class="badge ${s.cardStatus=='正常'?'ok':(s.cardStatus=='挂失'?'lost':'cancel')}">${s.cardStatus}</span></c:if></td>
<td><div class="actions">
  <a class="btn small secondary" href="${pageContext.request.contextPath}/admin/students?edit=${s.id}">编辑</a>
  <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/students/delete" data-confirm="确认删除该学生？已有校园卡/账号的学生将无法删除。">
    <input type="hidden" name="id" value="${s.id}"><button class="btn small danger" type="submit">删除</button></form>
</div></td></tr>
</c:forEach>
</table></div></div>
<jsp:include page="../common/footer.jsp"/>
