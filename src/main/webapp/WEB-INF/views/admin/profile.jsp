<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="学生消费画像"/><jsp:param name="active" value="profile"/></jsp:include>
<h1>学生消费画像（学校视角）</h1>
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/profile">
  <label class="field">开始日期<input type="date" name="start" value="${start}"></label>
  <label class="field">结束日期<input type="date" name="end" value="${end}"></label>
  <button class="btn" type="submit">按日期段分析</button>
  <span class="muted">画像口径：日期段内消费/充值记录的 SQL 聚合；余额分布为当前有效卡</span>
</form>
<div class="grid">
  <div class="stat"><div class="label">人均消费（活跃学生）</div><div class="value">¥<fmt:formatNumber value="${summary.avgPerActiveStudent}" pattern="0.00"/></div>
    <div class="sub">活跃学生 ${summary.activeStudents} 人 · 消费总额 ¥<fmt:formatNumber value="${summary.consumptionTotal}" pattern="0.00"/></div></div>
  <div class="stat"><div class="label">平均客单价</div><div class="value">¥<fmt:formatNumber value="${summary.avgTransaction}" pattern="0.00"/></div>
    <div class="sub">共 ${summary.consumptionCount} 笔消费</div></div>
  <div class="stat"><div class="label">充值习惯</div><div class="value">¥<fmt:formatNumber value="${summary.avgRecharge}" pattern="0.00"/></div>
    <div class="sub">单笔平均充值 · 人均充值 <fmt:formatNumber value="${summary.avgRechargeTimes}" pattern="0.00"/> 次（${summary.rechargeStudents} 人充值）</div></div>
  <div class="stat"><div class="label">有效卡平均余额</div><div class="value">¥<fmt:formatNumber value="${summary.avgBalance}" pattern="0.00"/></div>
    <div class="sub">充值总额 ¥<fmt:formatNumber value="${summary.rechargeTotal}" pattern="0.00"/>（${summary.rechargeCount} 笔）</div></div>
</div>
<div class="two-col">
  <div class="card"><h2>消费频次分布（每名学生笔数）</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="frequency"/><jsp:param name="value" value="count"/><jsp:param name="suffix" value="人"/></jsp:include></div>
  <div class="card"><h2>余额区间分布（有效卡）</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="balanceDist"/><jsp:param name="suffix" value="张"/></jsp:include></div>
  <div class="card"><h2>偏好商家（按消费金额）</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="merchantPref"/><jsp:param name="suffix" value="笔"/></jsp:include></div>
  <div class="card"><h2>消费时段偏好</h2>
    <jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="hourPref"/><jsp:param name="suffix" value="笔"/></jsp:include></div>
</div>

<div class="card"><h2>查看单个学生画像</h2>
<form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/profile">
  <input type="hidden" name="start" value="${start}"><input type="hidden" name="end" value="${end}">
  <label class="field grow">按学号/姓名搜索学生<input name="q" value="<c:out value='${q}'/>" placeholder="如 233401010211 或 赵一帆"></label>
  <button class="btn secondary" type="submit">搜索</button>
</form>
<div class="table-wrap"><table>
<tr><th>学号</th><th>姓名</th><th>班级</th><th>卡号</th><th>余额</th><th>卡状态</th><th>操作</th></tr>
<c:forEach var="s" items="${students}">
<tr><td>${s.studentNo}</td><td><c:out value="${s.name}"/></td><td><c:out value="${s.className}"/></td>
<td>${empty s.cardNo ? '未开卡' : s.cardNo}</td>
<td><c:if test="${not empty s.balance}">¥<fmt:formatNumber value="${s.balance}" pattern="0.00"/></c:if></td>
<td>${empty s.cardStatus ? '-' : s.cardStatus}</td>
<td><a class="btn small" href="${pageContext.request.contextPath}/admin/profile?studentNo=${s.studentNo}&start=${start}&end=${end}">查看画像</a></td></tr>
</c:forEach>
</table></div></div>

<c:if test="${not empty profile}">
<div class="card"><h2><c:out value="${profile.studentName}"/>（${profile.studentNo} · <c:out value="${profile.className}"/>）个人画像</h2>
<div class="grid">
  <div class="stat"><div class="label">当前余额 / 卡状态</div>
    <div class="value"><c:choose><c:when test="${empty profile.cardNo or profile.cardNo=='0'}">未开卡</c:when>
    <c:otherwise>¥<fmt:formatNumber value="${profile.balance}" pattern="0.00"/></c:otherwise></c:choose></div>
    <div class="sub">${profile.cardNo} · ${profile.cardStatus}</div></div>
  <div class="stat"><div class="label">累计消费</div><div class="value">¥<fmt:formatNumber value="${profile.consumptionTotal}" pattern="0.00"/></div>
    <div class="sub">${profile.consumptionCount} 笔 · 客单价 ¥<fmt:formatNumber value="${profile.avgTransaction}" pattern="0.00"/></div></div>
  <div class="stat"><div class="label">累计充值</div><div class="value">¥<fmt:formatNumber value="${profile.rechargeTotal}" pattern="0.00"/></div>
    <div class="sub">${profile.rechargeCount} 笔 · 单笔平均 ¥<fmt:formatNumber value="${profile.avgRecharge}" pattern="0.00"/></div></div>
  <div class="stat"><div class="label">最近消费</div><div class="value" style="font-size:17px">${empty profile.lastConsumptionAt or profile.lastConsumptionAt=='0' ? '暂无' : profile.lastConsumptionAt}</div></div>
</div>
<div class="two-col">
  <div><h2>常去商家</h2><jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="studentMerchantPref"/><jsp:param name="suffix" value="笔"/></jsp:include></div>
  <div><h2>消费时段偏好</h2><jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="studentHourPref"/><jsp:param name="suffix" value="笔"/></jsp:include></div>
</div>
<h2 style="margin-top:16px">常去刷卡机（按笔数）</h2>
<jsp:include page="../common/bars.jsp"><jsp:param name="rows" value="studentTerminalPref"/><jsp:param name="suffix" value="笔"/></jsp:include>
<div class="two-col" style="margin-top:16px">
  <div><h2>最近消费记录</h2><div class="table-wrap"><table>
    <tr><th>时间</th><th>商家/刷卡机</th><th>金额</th></tr>
    <c:forEach var="c" items="${recentConsumptions}"><tr><td>${c.createdAt}</td>
      <td><c:out value="${c.merchantName}"/> ${c.terminalNo}</td>
      <td>¥<fmt:formatNumber value="${c.amount}" pattern="0.00"/></td></tr></c:forEach>
  </table></div></div>
  <div><h2>最近充值记录</h2><div class="table-wrap"><table>
    <tr><th>时间</th><th>金额</th><th>办理人员</th></tr>
    <c:forEach var="r" items="${recentRecharges}"><tr><td>${r.createdAt}</td>
      <td>¥<fmt:formatNumber value="${r.amount}" pattern="0.00"/></td><td>${r.operator}</td></tr></c:forEach>
  </table></div></div>
</div>
</div>
</c:if>
<jsp:include page="../common/footer.jsp"/>
