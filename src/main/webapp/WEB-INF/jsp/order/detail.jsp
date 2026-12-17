<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.order"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/order/list">&larr; <spring:message code="orders.title"/></a></p>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft p-4 mb-4">
  <div class="d-flex justify-content-between align-items-center">
    <h2 class="h4 mb-0"><spring:message code="order.title"/> <c:out value="${order.orderNo}"/></h2>
    <span class="badge st-${fn:toLowerCase(order.orderStatus)}"><spring:message code="status.${order.orderStatus}"/></span>
  </div>
  <hr>
  <div class="row">
    <div class="col-md-6">
      <p class="mb-1"><strong><spring:message code="orders.col.placed"/>:</strong> <c:out value="${order.createTimeText}"/></p>
      <p class="mb-1"><strong><spring:message code="order.method"/>:</strong> <spring:message code="method.${order.deliveryMethod}"/></p>
      <p class="mb-1"><strong><spring:message code="order.time"/>:</strong> <c:out value="${order.pickupTimeText}"/></p>
      <c:if test="${order.deliveryMethod == 'DELIVERY'}"><p class="mb-1"><strong><spring:message code="order.address"/>:</strong> <c:out value="${order.deliveryAddress}"/></p></c:if>
      <c:if test="${not empty order.remark}"><p class="mb-1"><strong><spring:message code="order.remark"/>:</strong> <c:out value="${order.remark}"/></p></c:if>
      <p class="mb-1"><strong><spring:message code="order.payment"/>:</strong>
        <spring:message code="paystatus.${empty order.payStatus ? 'UNPAID' : order.payStatus}"/>
        <c:if test="${order.payMethod == 'PAY_AT_PICKUP'}">(<spring:message code="pay.methodPickup"/>)</c:if>
        <c:if test="${order.payMethod == 'MOCK_CARD'}">(<spring:message code="pay.methodDemo"/>)</c:if>
      </p>
      <c:if test="${order.payable}">
        <a class="btn btn-berry btn-sm mt-1" href="${pageContext.request.contextPath}/order/${order.orderId}/pay"><spring:message code="order.paynow"/></a>
      </c:if>
    </div>
  </div>
  <div class="table-responsive">
  <table class="table mt-3 mb-0">
    <thead><tr><th><spring:message code="common.cake"/></th><th><spring:message code="order.unit"/></th><th><spring:message code="common.qty"/></th><th class="text-end"><spring:message code="common.subtotal"/></th></tr></thead>
    <tbody>
    <c:forEach var="i" items="${order.items}">
      <tr><td><c:out value="${i.cakeName}"/></td>
          <td>$<fmt:formatNumber value="${i.unitPrice}" pattern="#,##0.00"/></td>
          <td><c:out value="${i.quantity}"/></td>
          <td class="text-end">$<fmt:formatNumber value="${i.subtotal}" pattern="#,##0.00"/></td></tr>
    </c:forEach>
    </tbody>
    <tfoot>
    <c:if test="${order.hasDiscount}">
      <tr><td colspan="3" class="text-end"><spring:message code="disc.itemsTotal"/></td><td class="text-end">$<fmt:formatNumber value="${order.itemsTotal}" pattern="#,##0.00"/></td></tr>
      <c:if test="${order.discount.signum() > 0}"><tr><td colspan="3" class="text-end"><spring:message code="disc.couponLine"/> <c:out value="${order.couponCode}"/></td><td class="text-end">&minus;$<fmt:formatNumber value="${order.discount}" pattern="#,##0.00"/></td></tr></c:if>
      <c:if test="${order.pointsUsed > 0}"><tr><td colspan="3" class="text-end"><spring:message code="disc.pointsLine" arguments="${order.pointsUsed}"/></td><td class="text-end">&minus;$<fmt:formatNumber value="${order.pointsDiscount}" pattern="#,##0.00"/></td></tr></c:if>
    </c:if>
    <tr><th colspan="3" class="text-end"><spring:message code="common.total"/></th>
      <th class="text-end price">$<fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></th></tr></tfoot>
  </table>
  </div>
  <c:if test="${order.orderStatus == 'PENDING'}">
    <form class="mt-3" method="post" action="${pageContext.request.contextPath}/order/${order.orderId}/cancel"
          onsubmit="return confirm('<spring:message code="order.cancelConfirm" javaScriptEscape="true"/>')">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <button class="btn btn-outline-danger" type="submit"><spring:message code="order.cancel"/></button>
      <span class="text-muted small ms-2"><spring:message code="order.cancelHint"/></span>
    </form>
  </c:if>
</div>
<jsp:include page="../common/footer.jsp"/>
