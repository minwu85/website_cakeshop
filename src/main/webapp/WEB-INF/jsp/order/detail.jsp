<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Order"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/order/list">&larr; My orders</a></p>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft p-4 mb-4">
  <div class="d-flex justify-content-between align-items-center">
    <h2 class="h4 mb-0">Order <c:out value="${order.orderNo}"/></h2>
    <span class="badge st-${fn:toLowerCase(order.orderStatus)}"><c:out value="${order.orderStatus}"/></span>
  </div>
  <hr>
  <div class="row">
    <div class="col-md-6">
      <p class="mb-1"><strong>Placed:</strong> <c:out value="${order.createTimeText}"/></p>
      <p class="mb-1"><strong>Method:</strong> <c:out value="${order.deliveryMethod == 'DELIVERY' ? 'Delivery' : 'Pickup in store'}"/></p>
      <p class="mb-1"><strong>Time:</strong> <c:out value="${order.pickupTimeText}"/></p>
      <c:if test="${order.deliveryMethod == 'DELIVERY'}"><p class="mb-1"><strong>Address:</strong> <c:out value="${order.deliveryAddress}"/></p></c:if>
      <c:if test="${not empty order.remark}"><p class="mb-1"><strong>Remark:</strong> <c:out value="${order.remark}"/></p></c:if>
      <p class="mb-1"><strong>Payment:</strong>
        <c:out value="${empty order.payStatus ? 'UNPAID' : order.payStatus}"/>
        <c:if test="${order.payMethod == 'PAY_AT_PICKUP'}">(pay in store / on delivery)</c:if>
        <c:if test="${order.payMethod == 'MOCK_CARD'}">(demo payment)</c:if>
      </p>
      <c:if test="${order.payable}">
        <a class="btn btn-berry btn-sm mt-1" href="${pageContext.request.contextPath}/order/${order.orderId}/pay">Pay now</a>
      </c:if>
    </div>
  </div>
  <table class="table mt-3 mb-0">
    <thead><tr><th>Cake</th><th>Unit price</th><th>Qty</th><th class="text-end">Subtotal</th></tr></thead>
    <tbody>
    <c:forEach var="i" items="${order.items}">
      <tr><td><c:out value="${i.cakeName}"/></td>
          <td>$<fmt:formatNumber value="${i.unitPrice}" pattern="#,##0.00"/></td>
          <td><c:out value="${i.quantity}"/></td>
          <td class="text-end">$<fmt:formatNumber value="${i.subtotal}" pattern="#,##0.00"/></td></tr>
    </c:forEach>
    </tbody>
    <tfoot><tr><th colspan="3" class="text-end">Total</th>
      <th class="text-end price">$<fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></th></tr></tfoot>
  </table>
  <c:if test="${order.orderStatus == 'PENDING'}">
    <form class="mt-3" method="post" action="${pageContext.request.contextPath}/order/${order.orderId}/cancel"
          onsubmit="return confirm('Cancel this order?')">
      <button class="btn btn-outline-danger" type="submit">Cancel order</button>
      <span class="text-muted small ms-2">You can cancel until the shop accepts the order.</span>
    </form>
  </c:if>
</div>
<jsp:include page="../common/footer.jsp"/>
