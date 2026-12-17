<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Order"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<p><a href="${pageContext.request.contextPath}/admin/orders">&larr; All orders</a></p>
<div class="card card-soft p-4 mb-4">
  <div class="d-flex justify-content-between align-items-center">
    <h2 class="h4 mb-0">Order <c:out value="${order.orderNo}"/></h2>
    <span class="badge st-${fn:toLowerCase(order.orderStatus)}"><c:out value="${order.orderStatus}"/></span>
  </div>
  <hr>
  <p class="mb-1"><strong>Customer:</strong> <c:out value="${order.userName}"/></p>
  <p class="mb-1"><strong>Placed:</strong> <c:out value="${order.createTimeText}"/></p>
  <p class="mb-1"><strong>Method:</strong> <c:out value="${order.deliveryMethod}"/> &middot; <c:out value="${order.pickupTimeText}"/></p>
  <c:if test="${order.deliveryMethod == 'DELIVERY'}"><p class="mb-1"><strong>Address:</strong> <c:out value="${order.deliveryAddress}"/></p></c:if>
  <c:if test="${not empty order.remark}"><p class="mb-1"><strong>Remark:</strong> <c:out value="${order.remark}"/></p></c:if>
  <p class="mb-1"><strong>Payment:</strong> <c:out value="${empty order.payStatus ? 'UNPAID' : order.payStatus}"/>
     <c:if test="${not empty order.payMethod and order.payMethod != 'NONE'}">(<c:out value="${order.payMethod}"/>)</c:if>
     <c:if test="${order.payStatus != 'PAID' and order.payStatus != 'REFUNDED' and order.orderStatus != 'CANCELLED' and order.orderStatus != 'REJECTED'}">
       <form class="d-inline ms-2" method="post" action="${pageContext.request.contextPath}/admin/orders/${order.orderId}/paid"
             onsubmit="return confirm('Mark this order as paid in cash?')">
  <input type="hidden" name="_csrf" value="${csrfToken}">
         <button class="btn btn-sm btn-outline-secondary" type="submit">Mark paid (cash)</button>
       </form>
     </c:if></p>
  <table class="table mt-3">
    <thead><tr><th>Cake</th><th>Unit price</th><th>Qty</th><th class="text-end">Subtotal</th></tr></thead>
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
      <tr><td colspan="3" class="text-end">Cakes</td><td class="text-end">$<fmt:formatNumber value="${order.itemsTotal}" pattern="#,##0.00"/></td></tr>
      <c:if test="${order.discount.signum() > 0}"><tr><td colspan="3" class="text-end">Coupon <c:out value="${order.couponCode}"/></td><td class="text-end">&minus;$<fmt:formatNumber value="${order.discount}" pattern="#,##0.00"/></td></tr></c:if>
      <c:if test="${order.pointsUsed > 0}"><tr><td colspan="3" class="text-end">Points (${order.pointsUsed})</td><td class="text-end">&minus;$<fmt:formatNumber value="${order.pointsDiscount}" pattern="#,##0.00"/></td></tr></c:if>
    </c:if>
    <tr><th colspan="3" class="text-end">Total</th>
      <th class="text-end price">$<fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></th></tr></tfoot>
  </table>
  <c:if test="${not empty nextStatuses}">
    <div class="d-flex gap-2">
      <c:forEach var="s" items="${nextStatuses}">
        <form method="post" action="${pageContext.request.contextPath}/admin/orders/${order.orderId}/status"
              onsubmit="return confirm('Change status to ${s}?')">
  <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="to" value="${s}">
          <button class="btn ${s == 'REJECTED' ? 'btn-outline-danger' : 'btn-berry'}" type="submit">
            <c:out value="${s == 'ACCEPTED' ? 'Accept' : s == 'REJECTED' ? 'Reject' : s}"/></button>
        </form>
      </c:forEach>
    </div>
  </c:if>
</div>
<jsp:include page="../common/footer.jsp"/>
