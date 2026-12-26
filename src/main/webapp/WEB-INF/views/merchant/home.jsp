<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="我的销售看板"/></jsp:include>
<h1><c:out value="${merchant.name}"/> · 销售看板</h1>
<p class="muted">只统计本店所属刷卡机的销售数据 · <c:out value="${merchant.location}"/> · <c:out value="${merchant.contact}"/></p>
<div class="card">
  <h2>本店刷卡机</h2>
  <p class="muted">停用后，学生无法使用该刷卡机消费。启用后可恢复使用。</p>
  <div class="table-wrap"><table>
    <tr><th>刷卡机编号</th><th>位置</th><th>状态</th><th>操作</th></tr>
    <c:forEach var="t" items="${terminals}">
      <tr>
        <td><c:out value="${t.terminalNo}"/></td>
        <td><c:out value="${t.location}"/></td>
        <td><c:out value="${t.status}"/></td>
        <td>
          <form method="post" action="${pageContext.request.contextPath}/merchant/terminal-status">
            <input type="hidden" name="terminalId" value="${t.id}">
            <c:choose>
              <c:when test="${t.status == '启用'}">
                <input type="hidden" name="status" value="停用">
                <button class="btn" type="submit">停用</button>
              </c:when>
              <c:otherwise>
                <input type="hidden" name="status" value="启用">
                <button class="btn" type="submit">启用</button>
              </c:otherwise>
            </c:choose>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table></div>
  <c:if test="${empty terminals}"><p class="muted">本店暂无刷卡机。</p></c:if>
</div>
<div class="grid">
  <div class="stat"><div class="label">今日销售额</div><div class="value">¥<fmt:formatNumber value="${todaySummary.salesTotal}" pattern="0.00"/></div>
    <div class="sub">${todaySummary.salesCount} 笔 · 客单价 ¥<fmt:formatNumber value="${todaySummary.avgAmount}" pattern="0.00"/></div></div>
  <div class="stat"><div class="label">本月销售额</div><div class="value">¥<fmt:formatNumber value="${monthSummary.salesTotal}" pattern="0.00"/></div>
    <div class="sub">${monthSummary.salesCount} 笔 · 客单价 ¥<fmt:formatNumber value="${monthSummary.avgAmount}" pattern="0.00"/></div></div>
  <div class="stat"><div class="label">所选日期段销售额</div><div class="value">¥<fmt:formatNumber value="${rangeSummary.salesTotal}" pattern="0.00"/></div>
    <div class="sub">${rangeSummary.salesCount} 笔 · 客单价 ¥<fmt:formatNumber value="${rangeSummary.avgAmount}" pattern="0.00"/> · 消费学生 ${rangeSummary.customerCount} 人</div></div>
</div>
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/merchant/home">
  <label class="field">开始日期<input type="date" name="start" value="${start}"></label>
  <label class="field">结束日期<input type="date" name="end" value="${end}"></label>
  <button class="btn" type="submit">按日期段查看</button>
  <span class="muted">默认本月；下方排行、时段与记录随日期段变化，趋势固定近 30 天</span>
</form>
<div class="card"><h2>近 30 天销售趋势（${trendStart} 起）</h2>
  <jsp:include page="../common/trend.jsp"><jsp:param name="rows" value="dailyTrend"/></jsp:include>
</div>
<div class="two-col">
  <div class="card"><h2>按刷卡机销售排行（日期段）</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="terminalRanking"/><jsp:param name="suffix" value="笔"/></jsp:include></div>
  <div class="card"><h2>消费时段分布（日期段）</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="hourDistribution"/><jsp:param name="suffix" value="笔"/></jsp:include></div>
</div>
<div class="card"><h2>本店消费记录（日期段，最近 100 笔）</h2>
<div class="table-wrap"><table>
<tr><th>消费时间</th><th>刷卡机</th><th>卡号</th><th>学生</th><th>金额</th></tr>
<c:forEach var="c" items="${records}">
<tr><td>${c.createdAt}</td><td>${c.terminalNo}<div class="muted"><c:out value="${c.location}"/></div></td>
<td>${c.cardNo}</td><td><c:out value="${c.studentName}"/>（${c.studentNo}）</td>
<td>¥<fmt:formatNumber value="${c.amount}" pattern="0.00"/></td></tr>
</c:forEach>
</table></div></div>
<jsp:include page="../common/footer.jsp"/>
