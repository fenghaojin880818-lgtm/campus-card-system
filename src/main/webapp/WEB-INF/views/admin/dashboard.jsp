<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="学校大盘"/><jsp:param name="active" value="dashboard"/></jsp:include>
<h1>学校整体大盘</h1>
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/dashboard">
  <label class="field">开始日期<input type="date" name="start" value="${start}"></label>
  <label class="field">结束日期<input type="date" name="end" value="${end}"></label>
  <button class="btn" type="submit">按日期段统计</button>
  <span class="muted">默认近 30 天；发卡与余额为当前全校数据</span>
</form>
<div class="grid">
  <div class="stat"><div class="label">全校发卡量</div><div class="value">${overview.totalCards} 张</div>
    <div class="sub">正常 ${overview.normalCards} · 挂失 ${overview.lostCards} · 注销 ${overview.cancelledCards}</div></div>
  <div class="stat"><div class="label">卡内总余额（有效卡）</div><div class="value">¥<fmt:formatNumber value="${overview.totalBalance}" pattern="0.00"/></div>
    <div class="sub">学生 ${overview.totalStudents} 人 · 商家 ${overview.totalMerchants} 家 · 启用刷卡机 ${overview.enabledTerminals} 台</div></div>
  <div class="stat"><div class="label">日期段充值总额</div><div class="value">¥<fmt:formatNumber value="${overview.rechargeTotal}" pattern="0.00"/></div>
    <div class="sub">共 ${overview.rechargeCount} 笔</div></div>
  <div class="stat"><div class="label">日期段消费总额</div><div class="value">¥<fmt:formatNumber value="${overview.consumptionTotal}" pattern="0.00"/></div>
    <div class="sub">共 ${overview.consumptionCount} 笔 · 活跃学生 ${overview.activeStudents} 人</div></div>
  <div class="stat"><div class="label">日期段卡务办理</div><div class="value">${opCounts.openCount} / ${opCounts.lossCount} / ${opCounts.cancelCount}</div>
    <div class="sub">开卡 / 挂失 / 注销（解挂 ${opCounts.unlossCount}）</div></div>
</div>
<div class="card"><h2>按日趋势（充值与消费）</h2>
  <jsp:include page="../common/trend.jsp"><jsp:param name="rows" value="dailyTrend"/><jsp:param name="recharge" value="1"/></jsp:include>
</div>
<div class="two-col">
  <div class="card"><h2>商家销售排行（日期段）</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="merchantRanking"/><jsp:param name="suffix" value="笔"/></jsp:include>
  </div>
  <div class="card"><h2>全校消费时段分布</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="hourDistribution"/><jsp:param name="suffix" value="笔"/></jsp:include>
  </div>
</div>
<jsp:include page="../common/footer.jsp"/>
