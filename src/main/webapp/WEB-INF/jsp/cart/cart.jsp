<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.cart"/></jsp:include>
<h2 class="my-4"><spring:message code="cart.title"/></h2>
<jsp:include page="../common/flash.jsp"/>
<c:choose>
<c:when test="${empty items}">
  <p class="text-muted"><spring:message code="cart.empty"/> <a href="${pageContext.request.contextPath}/cakes"><spring:message code="cart.browse"/></a></p>
</c:when>
<c:otherwise>
<div class="table-responsive card card-soft p-2 mb-3">
<table class="table align-middle mb-0">
  <thead><tr><th><spring:message code="common.cake"/></th><th><spring:message code="common.price"/></th><th style="width:150px"><spring:message code="common.qty"/></th><th><spring:message code="common.subtotal"/></th><th></th></tr></thead>
  <tbody>
  <c:forEach var="i" items="${items}">
    <tr>
      <td><a href="${pageContext.request.contextPath}/cakes/${i.cakeId}"><c:out value="${i.cakeName}"/></a>
          <div class="text-muted small"><c:out value="${i.cakeCode}"/></div>
          <c:if test="${not i.buyable}"><div class="text-danger small"><spring:message code="cart.unbuyable"/></div></c:if></td>
      <td>$<fmt:formatNumber value="${i.price}" pattern="#,##0.00"/></td>
      <td>
        <form class="d-flex gap-1" method="post" action="${pageContext.request.contextPath}/cart/update">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="cakeId" value="${i.cakeId}">
          <input class="form-control form-control-sm" type="number" name="quantity" min="0" max="20" value="${i.quantity}">
          <button class="btn btn-sm btn-outline-secondary" type="submit"><spring:message code="common.update"/></button>
        </form>
      </td>
      <td>$<fmt:formatNumber value="${i.subtotal}" pattern="#,##0.00"/></td>
      <td class="text-end">
        <form method="post" action="${pageContext.request.contextPath}/cart/remove">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="cakeId" value="${i.cakeId}">
          <button class="btn btn-sm btn-outline-danger" type="submit"><spring:message code="common.remove"/></button>
        </form>
      </td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>
<div class="d-flex justify-content-between align-items-center mb-5">
  <div class="fs-4"><spring:message code="common.total"/>: <span class="price">$<fmt:formatNumber value="${total}" pattern="#,##0.00"/></span></div>
  <a class="btn btn-berry" href="${pageContext.request.contextPath}/order/confirm"><spring:message code="cart.continue"/></a>
</div>
</c:otherwise>
</c:choose>
<jsp:include page="../common/footer.jsp"/>
