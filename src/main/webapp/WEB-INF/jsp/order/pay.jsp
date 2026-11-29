<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Payment"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/order/${order.orderId}">&larr; Order <c:out value="${order.orderNo}"/></a></p>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft form-narrow p-4">
  <h2 class="h4">Payment</h2>
  <div class="alert alert-berry">Demo only: no real money moves and no card details are collected.</div>
  <p class="fs-4">Amount: <span class="price">$<fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></span></p>
  <form class="mb-3" method="post" action="${pageContext.request.contextPath}/order/${order.orderId}/pay">
    <input type="hidden" name="method" value="MOCK_CARD">
    <button class="btn btn-berry w-100" type="submit">Pay now (demo)</button>
  </form>
  <form method="post" action="${pageContext.request.contextPath}/order/${order.orderId}/pay">
    <input type="hidden" name="method" value="PAY_AT_PICKUP">
    <button class="btn btn-outline-secondary w-100" type="submit">Pay in store / on delivery</button>
  </form>
</div>
<jsp:include page="../common/footer.jsp"/>
