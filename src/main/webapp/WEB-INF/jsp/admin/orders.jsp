<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Orders"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h2 class="mb-0">Orders</h2>
  <form method="get" action="${pageContext.request.contextPath}/admin/orders">
    <select class="form-select" name="status" onchange="this.form.submit()">
      <option value="">All statuses</option>
      <c:forEach var="s" items="${statuses}">
        <option value="${s}" ${s == status ? 'selected' : ''}><c:out value="${s}"/></option>
      </c:forEach>
    </select>
  </form>
</div>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Order</th><th>Customer</th><th>Placed</th><th>For</th><th>Method</th><th>Total</th><th>Payment</th><th>Status</th></tr></thead>
  <tbody>
  <c:forEach var="o" items="${orders}">
    <tr>
      <td><a href="${pageContext.request.contextPath}/admin/orders/${o.orderId}"><c:out value="${o.orderNo}"/></a></td>
      <td><c:out value="${o.userName}"/></td>
      <td><c:out value="${o.createTimeText}"/></td>
      <td><c:out value="${o.pickupTimeText}"/></td>
      <td><c:out value="${o.deliveryMethod}"/></td>
      <td>$<fmt:formatNumber value="${o.totalPrice}" pattern="#,##0.00"/></td>
      <td><c:out value="${empty o.payStatus ? 'UNPAID' : o.payStatus}"/></td>
      <td><span class="badge st-${fn:toLowerCase(o.orderStatus)}"><c:out value="${o.orderStatus}"/></span></td>
    </tr>
  </c:forEach>
  <c:if test="${empty orders}"><tr><td colspan="8" class="text-muted">No orders.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
