<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Admin"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="my-3">Admin dashboard</h2>
<p>Role: <strong><c:out value="${sessionScope.loginAdmin.role}"/></strong></p>
<div class="row g-3">
  <div class="col-md-4"><div class="card card-soft p-3">
    <div class="text-muted">Registered users</div>
    <div class="fs-2"><c:out value="${userCount}"/></div>
  </div></div>
  <div class="col-md-4"><div class="card card-soft p-3">
    <div class="text-muted">Pending orders</div>
    <div class="fs-2"><a href="${pageContext.request.contextPath}/admin/orders?status=PENDING"><c:out value="${pendingOrders}"/></a></div>
  </div></div>
  <div class="col-md-4"><div class="card card-soft p-3">
    <div class="text-muted">Revenue (completed orders)</div>
    <div class="fs-2">$<fmt:formatNumber value="${revenue}" pattern="#,##0.00"/></div>
  </div></div>
</div>
<jsp:include page="../common/footer.jsp"/>
