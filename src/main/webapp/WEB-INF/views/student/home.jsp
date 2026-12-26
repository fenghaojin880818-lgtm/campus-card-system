<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="我的校园卡"/></jsp:include>
<h1>我的校园卡</h1>
<c:choose>
<c:when test="${empty card}">
  <div class="card"><div class="alert error">你尚未开卡，请到卡务中心办理开卡。</div>
  <p><c:out value="${student.name}"/>（${student.studentNo} · <c:out value="${student.className}"/>）</p></div>
</c:when>
<c:otherwise>
<div class="campus-card-face" style="margin-bottom:16px">
  <div>校园卡</div>
  <div class="balance">¥<fmt:formatNumber value="${card.balance}" pattern="0.00"/></div>
  <div><c:out value="${student.name}"/> · ${student.studentNo} · <c:out value="${student.className}"/></div>
  <div>卡号 ${card.cardNo} · 状态 ${card.status} · 开卡 ${card.openedAt}</div>
</div>
<div class="two-col">
<div class="card"><h2>模拟消费</h2>
<c:choose>
<c:when test="${card.status!='正常'}"><div class="alert error">校园卡当前为${card.status}状态，不能消费。</div></c:when>
<c:otherwise>
<form method="post" action="${pageContext.request.contextPath}/student/consume">
<div class="form-grid">
  <label class="field">选择刷卡机<select name="terminalNo" required>
    <c:forEach var="t" items="${terminals}">
      <option value="${t.terminalNo}">${t.terminalNo} · <c:out value="${t.merchantName}"/> · <c:out value="${t.location}"/></option>
    </c:forEach>
  </select></label>
  <label class="field">消费金额（元）<input name="amount" type="number" step="0.01" min="0.01" required placeholder="如 12.50"></label>
  <button class="btn" type="submit">确认消费</button>
</div></form>
</c:otherwise></c:choose>
</div>
<div class="card"><h2>修改密码</h2>
<form method="post" action="${pageContext.request.contextPath}/student/password">
<div class="form-grid">
  <label class="field">原密码<input name="oldPassword" type="password" required></label>
  <label class="field">新密码<input name="newPassword" type="password" required placeholder="至少6位"></label>
  <label class="field">确认新密码<input name="confirmPassword" type="password" required></label>
  <button class="btn secondary" type="submit">修改密码</button>
</div></form>
</div>
</div>
<div class="two-col">
<div class="card"><h2>我的消费记录</h2><div class="table-wrap"><table>
<tr><th>时间</th><th>商家/刷卡机</th><th>金额</th></tr>
<c:forEach var="c" items="${consumptions}"><tr><td>${c.createdAt}</td>
<td><c:out value="${c.merchantName}"/> ${c.terminalNo}<div class="muted"><c:out value="${c.location}"/></div></td>
<td>¥<fmt:formatNumber value="${c.amount}" pattern="0.00"/></td></tr></c:forEach>
</table></div></div>
<div class="card"><h2>我的充值记录</h2><div class="table-wrap"><table>
<tr><th>时间</th><th>金额</th><th>办理人员</th></tr>
<c:forEach var="r" items="${recharges}"><tr><td>${r.createdAt}</td>
<td>¥<fmt:formatNumber value="${r.amount}" pattern="0.00"/></td><td>${r.operator}</td></tr></c:forEach>
</table></div></div>
</div>
</c:otherwise>
</c:choose>
<jsp:include page="../common/footer.jsp"/>
