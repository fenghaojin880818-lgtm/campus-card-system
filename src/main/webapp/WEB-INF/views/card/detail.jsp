<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="卡务办理详情"/></jsp:include>
<h1>卡务办理：<c:out value="${student.name}"/>（${student.studentNo} · <c:out value="${student.className}"/>）</h1>
<div class="grid">
  <div class="stat"><div class="label">卡号</div><div class="value" style="font-size:20px">${empty student.cardNo?'未开卡':student.cardNo}</div>
    <div class="sub">开卡时间 ${empty student.openedAt?'-':student.openedAt}</div></div>
  <div class="stat"><div class="label">当前余额</div><div class="value"><c:choose>
    <c:when test="${empty student.balance}">-</c:when>
    <c:otherwise>¥<fmt:formatNumber value="${student.balance}" pattern="0.00"/></c:otherwise></c:choose></div></div>
  <div class="stat"><div class="label">卡状态</div><div class="value" style="font-size:20px">${empty student.cardStatus?'未开卡':student.cardStatus}</div></div>
</div>
<div class="card"><h2>业务办理</h2>
<div class="actions">
  <c:if test="${empty student.cardNo or student.cardStatus=='注销'}">
    <form class="inline" method="post" action="${pageContext.request.contextPath}/card/open">
      <input type="hidden" name="studentNo" value="${student.studentNo}">
      <button class="btn" type="submit">${student.cardStatus=='注销'?'重新开卡（复用原卡号）':'开卡'}</button></form>
  </c:if>
  <c:if test="${student.cardStatus=='正常'}">
    <form class="inline" method="post" action="${pageContext.request.contextPath}/card/loss" data-confirm="确认挂失该卡？挂失后不能消费。">
      <input type="hidden" name="studentNo" value="${student.studentNo}">
      <button class="btn warn" type="submit">挂失</button></form>
  </c:if>
  <c:if test="${student.cardStatus=='挂失'}">
    <form class="inline" method="post" action="${pageContext.request.contextPath}/card/unloss">
      <input type="hidden" name="studentNo" value="${student.studentNo}">
      <button class="btn" type="submit">解挂</button></form>
  </c:if>
  <c:if test="${not empty student.cardNo and student.cardStatus!='注销'}">
    <form class="inline" method="post" action="${pageContext.request.contextPath}/card/cancel" data-confirm="确认注销该卡？注销后不能充值和消费，重新开卡将复用原卡号且余额清零。">
      <input type="hidden" name="studentNo" value="${student.studentNo}">
      <button class="btn danger" type="submit">注销</button></form>
  </c:if>
</div>
<c:if test="${not empty student.cardNo and student.cardStatus!='注销'}">
<form method="post" action="${pageContext.request.contextPath}/card/recharge" style="margin-top:16px">
  <input type="hidden" name="studentNo" value="${student.studentNo}">
  <div class="form-grid">
    <label class="field">充值金额（元）<input name="amount" type="number" step="0.01" min="0.01" required placeholder="如 50"></label>
    <button class="btn" type="submit">充值</button>
  </div>
</form>
</c:if>
<p style="margin-top:14px"><a href="${pageContext.request.contextPath}/card/students">← 返回学生列表</a></p>
</div>
<c:if test="${not empty student.cardNo}">
<div class="two-col">
<div class="card"><h2>充值记录</h2><div class="table-wrap"><table>
<tr><th>时间</th><th>金额</th><th>办理人员</th></tr>
<c:forEach var="r" items="${recharges}"><tr><td>${r.createdAt}</td>
<td>¥<fmt:formatNumber value="${r.amount}" pattern="0.00"/></td><td>${r.operator}</td></tr></c:forEach>
</table></div></div>
<div class="card"><h2>消费记录</h2><div class="table-wrap"><table>
<tr><th>时间</th><th>商家/刷卡机</th><th>金额</th></tr>
<c:forEach var="c" items="${consumptions}"><tr><td>${c.createdAt}</td>
<td><c:out value="${c.merchantName}"/> ${c.terminalNo}</td>
<td>¥<fmt:formatNumber value="${c.amount}" pattern="0.00"/></td></tr></c:forEach>
</table></div></div>
</div>
<div class="card"><h2>卡务操作记录</h2><div class="table-wrap"><table>
<tr><th>时间</th><th>操作</th><th>办理人员</th></tr>
<c:forEach var="o" items="${ops}"><tr><td>${o.createdAt}</td><td>${o.opType}</td><td>${o.operator}</td></tr></c:forEach>
</table></div></div>
</c:if>
<jsp:include page="../common/footer.jsp"/>
