<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Confirm order"/></jsp:include>
<h2 class="my-4">Confirm your order</h2>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft p-3 mb-4">
  <table class="table mb-0">
    <thead><tr><th>Code</th><th>Cake</th><th>Qty</th><th class="text-end">Subtotal</th></tr></thead>
    <tbody>
    <c:forEach var="i" items="${items}">
      <tr><td><c:out value="${i.cakeCode}"/></td><td><c:out value="${i.cakeName}"/></td><td><c:out value="${i.quantity}"/></td>
          <td class="text-end">$<fmt:formatNumber value="${i.subtotal}" pattern="#,##0.00"/></td></tr>
    </c:forEach>
    </tbody>
    <tfoot><tr><th colspan="3" class="text-end">Total</th>
      <th class="text-end price">$<fmt:formatNumber value="${total}" pattern="#,##0.00"/></th></tr></tfoot>
  </table>
</div>
<form class="card card-soft p-4 mb-5" method="post" action="${pageContext.request.contextPath}/order/submit">
  <div class="mb-3">
    <label class="form-label d-block">How do you want to get your cake?</label>
    <div class="form-check form-check-inline">
      <input class="form-check-input" type="radio" name="method" id="m1" value="PICKUP" ${method == 'DELIVERY' ? '' : 'checked'}>
      <label class="form-check-label" for="m1">Pick up in store</label></div>
    <div class="form-check form-check-inline">
      <input class="form-check-input" type="radio" name="method" id="m2" value="DELIVERY" ${method == 'DELIVERY' ? 'checked' : ''}>
      <label class="form-check-label" for="m2">Delivery</label></div>
  </div>
  <div class="mb-3"><label class="form-label">Delivery address (delivery only)</label>
    <input class="form-control" name="address" maxlength="255" value="<c:out value='${address}'/>"></div>
  <div class="mb-3"><label class="form-label">Pickup / delivery date and time</label>
    <input class="form-control" type="datetime-local" name="requestedTime" min="${earliest}" required
           value="<c:out value='${requestedTime}'/>">
    <div class="form-text">Your cakes need time to make. Earliest: <c:out value="${earliest}"/>.</div></div>
  <div class="mb-3"><label class="form-label">Remark (optional)</label>
    <textarea class="form-control" name="remark" rows="2" maxlength="500"><c:out value="${remark}"/></textarea></div>
  <p class="text-muted small">Payment is added in the next version. You will be able to pay for this order after you place it.</p>
  <div class="d-flex gap-2">
    <button class="btn btn-berry" type="submit">Place order</button>
    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/cart">Back to cart</a>
  </div>
</form>
<jsp:include page="../common/footer.jsp"/>
