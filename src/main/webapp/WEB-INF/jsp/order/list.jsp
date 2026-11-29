<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.orders"/></jsp:include>
<h2 class="my-4"><spring:message code="orders.title"/></h2>
<jsp:include page="../common/flash.jsp"/>
<c:choose>
<c:when test="${empty orders}"><p class="text-muted"><spring:message code="orders.none"/></p></c:when>
<c:otherwise>
<div class="table-responsive card card-soft p-2 mb-3">
<table class="table align-middle mb-0">
  <thead><tr><th><spring:message code="orders.col.order"/></th><th><spring:message code="orders.col.placed"/></th><th><spring:message code="orders.col.for"/></th><th><spring:message code="common.total"/></th><th><spring:message code="orders.col.status"/></th></tr></thead>
  <tbody>
  <c:forEach var="o" items="${orders}">
    <tr>
      <td><a href="${pageContext.request.contextPath}/order/${o.orderId}"><c:out value="${o.orderNo}"/></a></td>
      <td><c:out value="${o.createTimeText}"/></td>
      <td><c:out value="${o.pickupTimeText}"/></td>
      <td>$<fmt:formatNumber value="${o.totalPrice}" pattern="#,##0.00"/></td>
      <td><span class="badge st-${fn:toLowerCase(o.orderStatus)}"><spring:message code="status.${o.orderStatus}"/></span></td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
</c:otherwise>
</c:choose>
<jsp:include page="../common/footer.jsp"/>
