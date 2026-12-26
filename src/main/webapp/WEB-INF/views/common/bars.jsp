<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="rows" value="${requestScope[param.rows]}"/>
<c:if test="${empty rows}"><p class="muted">暂无数据</p></c:if>
<c:forEach var="row" items="${rows}">
  <div class="bar-row">
    <div><c:out value="${row.label}"/></div>
    <div class="bar-track"><div class="bar-fill ${param.color}" style="width:${param.value=='count' ? row.percent2 : row.percent}%"></div></div>
    <div class="bar-value">
      <c:choose>
        <c:when test="${param.value=='count'}">${row.count} ${param.suffix}</c:when>
        <c:otherwise>¥<fmt:formatNumber value="${row.amount}" pattern="0.00"/><c:if test="${not empty param.suffix}"> · ${row.count}${param.suffix}</c:if></c:otherwise>
      </c:choose>
    </div>
  </div>
</c:forEach>
