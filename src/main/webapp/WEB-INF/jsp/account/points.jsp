<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.points"/></jsp:include>
<jsp:include page="account-nav.jsp"/>
<div class="card card-soft p-4 mb-4">
  <div class="text-muted small text-uppercase" style="letter-spacing:.08em"><spring:message code="points.balance"/></div>
  <div class="display-5 price"><c:out value="${balance}"/></div>
  <p class="text-muted mb-0"><spring:message code="points.how"/></p>
</div>
<c:choose>
  <c:when test="${empty history}"><p class="text-muted"><spring:message code="points.none"/></p></c:when>
  <c:otherwise>
    <div class="table-responsive card card-soft p-2 mb-5">
    <table class="table align-middle mb-0">
      <thead><tr><th><spring:message code="points.when"/></th><th><spring:message code="points.what"/></th><th><spring:message code="orders.col.order"/></th><th class="text-end"><spring:message code="points.change"/></th></tr></thead>
      <tbody>
      <c:forEach var="e" items="${history}">
        <tr><td><c:out value="${e.createTimeText}"/></td><td><spring:message code="points.reason.${e.reason}"/></td>
          <td><c:if test="${not empty e.orderNo}"><a href="${pageContext.request.contextPath}/order/${e.orderId}"><c:out value="${e.orderNo}"/></a></c:if></td>
          <td class="text-end fw-bold ${e.delta > 0 ? 'text-success' : 'text-danger'}"><c:out value="${e.delta > 0 ? '+' : ''}${e.delta}"/></td></tr>
      </c:forEach>
      </tbody>
    </table>
    </div>
  </c:otherwise>
</c:choose>
<jsp:include page="../common/footer.jsp"/>
