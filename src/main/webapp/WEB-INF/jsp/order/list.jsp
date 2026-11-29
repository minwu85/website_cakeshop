<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="My orders"/></jsp:include>
<h2 class="my-4">My orders</h2>
<jsp:include page="../common/flash.jsp"/>
<c:choose>
<c:when test="${empty orders}"><p class="text-muted">You have not placed any orders yet.</p></c:when>
<c:otherwise>
<div class="table-responsive card card-soft p-2 mb-5">
<table class="table align-middle mb-0">
  <thead><tr><th>Order</th><th>Placed</th><th>For</th><th>Total</th><th>Status</th></tr></thead>
  <tbody>
  <c:forEach var="o" items="${orders}">
    <tr>
      <td><a href="${pageContext.request.contextPath}/order/${o.orderId}"><c:out value="${o.orderNo}"/></a></td>
      <td><c:out value="${o.createTimeText}"/></td>
      <td><c:out value="${o.pickupTimeText}"/></td>
      <td>$<fmt:formatNumber value="${o.totalPrice}" pattern="#,##0.00"/></td>
      <td><span class="badge st-${fn:toLowerCase(o.orderStatus)}"><c:out value="${o.orderStatus}"/></span></td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>
</c:otherwise>
</c:choose>
<jsp:include page="../common/footer.jsp"/>
