<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="数据统计"/><jsp:param name="active" value="stats"/></jsp:include>
<h1>数据统计</h1>
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/stats">
  <label class="field">开始日期<input type="date" name="start" value="${start}"></label>
  <label class="field">结束日期<input type="date" name="end" value="${end}"></label>
  <button class="btn" type="submit">统计</button>
  <span class="muted">统计指定时间段内开卡、挂失、注销数量及充值、消费总金额</span>
</form>
<div class="grid">
  <div class="stat"><div class="label">开卡数量</div><div class="value">${opCounts.openCount} 张</div></div>
  <div class="stat"><div class="label">挂失数量</div><div class="value">${opCounts.lossCount} 张</div><div class="sub">解挂 ${opCounts.unlossCount} 张</div></div>
  <div class="stat"><div class="label">注销数量</div><div class="value">${opCounts.cancelCount} 张</div></div>
  <div class="stat"><div class="label">充值总金额</div><div class="value">¥<fmt:formatNumber value="${overview.rechargeTotal}" pattern="0.00"/></div><div class="sub">${overview.rechargeCount} 笔</div></div>
  <div class="stat"><div class="label">消费总金额</div><div class="value">¥<fmt:formatNumber value="${overview.consumptionTotal}" pattern="0.00"/></div><div class="sub">${overview.consumptionCount} 笔</div></div>
</div>
<div class="card"><h2>按日趋势</h2>
  <jsp:include page="../common/trend.jsp"><jsp:param name="rows" value="dailyTrend"/><jsp:param name="recharge" value="1"/></jsp:include>
</div>
<div class="card"><h2>按日明细</h2>
<div class="table-wrap"><table>
<tr><th>日期</th><th>充值金额</th><th>消费金额</th><th>消费笔数</th></tr>
<c:forEach var="row" items="${dailyTrend}">
<tr><td>${row.label}</td><td>¥<fmt:formatNumber value="${row.amount}" pattern="0.00"/></td>
<td>¥<fmt:formatNumber value="${row.amount2}" pattern="0.00"/></td><td>${row.count}</td></tr>
</c:forEach>
</table></div></div>
<jsp:include page="../common/footer.jsp"/>
