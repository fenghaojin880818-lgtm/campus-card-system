<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="卡务办理"/></jsp:include>
<h1>卡务办理</h1>
<div class="card">
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/card/students">
  <label class="field grow">按学号/姓名/班级查询学生<input name="q" value="<c:out value='${q}'/>" placeholder="如 233401010218 或 周晓彤（未开卡演示）"></label>
  <button class="btn" type="submit">查询</button>
</form>
<div class="table-wrap"><table>
<tr><th>学号</th><th>姓名</th><th>班级</th><th>卡号</th><th>余额</th><th>卡状态</th><th>开卡时间</th><th>操作</th></tr>
<c:forEach var="s" items="${students}">
<tr><td>${s.studentNo}</td><td><c:out value="${s.name}"/></td><td><c:out value="${s.className}"/></td>
<td>${empty s.cardNo?'未开卡':s.cardNo}</td>
<td><c:if test="${not empty s.balance}">¥<fmt:formatNumber value="${s.balance}" pattern="0.00"/></c:if></td>
<td><c:if test="${not empty s.cardStatus}"><span class="badge ${s.cardStatus=='正常'?'ok':(s.cardStatus=='挂失'?'lost':'cancel')}">${s.cardStatus}</span></c:if></td>
<td>${s.openedAt}</td>
<td><a class="btn small" href="${pageContext.request.contextPath}/card/detail?studentNo=${s.studentNo}">办理/查看记录</a></td></tr>
</c:forEach>
</table></div></div>
<jsp:include page="../common/footer.jsp"/>
