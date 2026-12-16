<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Messages"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="mb-3">Messages</h2>
<ul class="nav nav-pills mb-3 gap-1 flex-wrap">
  <c:forEach var="f" items="${filters}">
    <li class="nav-item"><a class="nav-link ${f == filter ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/messages?filter=${f}"><c:out value="${fn:substring(f, 0, 1)}${fn:toLowerCase(fn:substring(f, 1, 20))}"/> <span class="badge bg-secondary"><c:out value="${counts[f]}"/></span></a></li>
  </c:forEach>
</ul>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Subject</th><th>Customer</th><th>Order</th><th>Messages</th><th>Last</th><th>Status</th></tr></thead>
  <tbody>
  <c:forEach var="t" items="${threads}">
    <tr class="${t.unreadForShop ? 'fw-bold' : ''}">
      <td><a href="${pageContext.request.contextPath}/admin/messages/${t.threadId}"><c:out value="${t.subject}"/></a>
        <c:if test="${t.unreadForShop}"><span class="badge bg-danger">new</span></c:if></td>
      <td><c:out value="${t.userName}"/></td>
      <td><c:if test="${not empty t.orderNo}"><a href="${pageContext.request.contextPath}/admin/orders/${t.orderId}"><c:out value="${t.orderNo}"/></a></c:if></td>
      <td><c:out value="${t.messageCount}"/></td>
      <td><c:out value="${t.lastTimeText}"/></td>
      <td><span class="badge ${t.open ? 'cr-quoted' : 'cr-cancelled'}"><c:out value="${t.status}"/></span></td>
    </tr>
  </c:forEach>
  <c:if test="${empty threads}"><tr><td colspan="6" class="text-muted">No conversations.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
