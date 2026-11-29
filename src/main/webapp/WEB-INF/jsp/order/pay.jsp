<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.pay"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/order/${order.orderId}">&larr; <spring:message code="order.title"/> <c:out value="${order.orderNo}"/></a></p>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft form-narrow p-4">
  <h2 class="h4"><spring:message code="order.payment"/></h2>
  <div class="alert alert-berry"><spring:message code="pay.demoNote"/></div>
  <p class="fs-4"><spring:message code="pay.amount"/>: <span class="price">$<fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></span></p>
  <form class="mb-3" method="post" action="${pageContext.request.contextPath}/order/${order.orderId}/pay">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <input type="hidden" name="method" value="MOCK_CARD">
    <button class="btn btn-berry w-100" type="submit"><spring:message code="pay.now"/></button>
  </form>
  <form method="post" action="${pageContext.request.contextPath}/order/${order.orderId}/pay">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <input type="hidden" name="method" value="PAY_AT_PICKUP">
    <button class="btn btn-outline-secondary w-100" type="submit"><spring:message code="pay.atPickup"/></button>
  </form>
</div>
<jsp:include page="../common/footer.jsp"/>
