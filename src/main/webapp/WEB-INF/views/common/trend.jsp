<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="rows" value="${requestScope[param.rows]}"/>
<div class="trend">
<c:forEach var="row" items="${rows}">
  <div class="day" title="${row.label} 消费 ¥<fmt:formatNumber value="${row.amount2}" pattern="0.00"/>（${row.count} 笔）<c:if test="${param.recharge=='1'}"> 充值 ¥<fmt:formatNumber value="${row.amount}" pattern="0.00"/></c:if>">
    <div class="cols">
      <c:if test="${param.recharge=='1'}"><div class="col recharge" style="height:${row.percent}%"></div></c:if>
      <div class="col" style="height:${row.percent2}%"></div>
    </div>
    <div class="dlabel">${fn:substring(row.label,5,10)}</div>
  </div>
</c:forEach>
</div>
<div class="legend"><i style="background:#1f6f5b"></i>消费金额<c:if test="${param.recharge=='1'}"><i style="background:#b9cdc4"></i>充值金额</c:if>（鼠标悬停看当日数值）</div>
