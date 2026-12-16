<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Dashboard"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
  <div>
    <h1 class="display h3 mb-0">Welcome back, <c:out value="${sessionScope.loginAdmin.realName != null ? sessionScope.loginAdmin.realName : sessionScope.loginAdmin.adminName}"/></h1>
    <div class="text-muted">Here is how the shop is doing. Role: <strong><c:out value="${sessionScope.loginAdmin.role}"/></strong></div>
  </div>
  <div class="d-flex gap-2">
    <c:if test="${sessionScope.loginAdmin.managerUp}"><a class="btn btn-berry btn-sm" href="${ctx}/admin/cakes/new">+ New cake</a></c:if>
    <a class="btn btn-outline-secondary btn-sm" href="${ctx}/admin/orders?status=PENDING">Orders waiting</a>
  </div>
</div>

<%-- KPI cards --%>
<div class="row g-3 mb-3">
  <div class="col-6 col-lg-4 col-xl-2"><div class="kpi"><span class="ico">&#128176;</span><div class="label">Sales today</div>
    <div class="value">$<fmt:formatNumber value="${kpi.salesToday}" pattern="#,##0.00"/></div><div class="hint">Orders today: <c:out value="${kpi.ordersToday}"/></div></div></div>
  <div class="col-6 col-lg-4 col-xl-2"><a class="text-decoration-none" href="${ctx}/admin/orders?status=PENDING">
    <div class="kpi ${kpi.pending > 0 ? 'warn' : ''}"><span class="ico">&#9203;</span><div class="label">Waiting for you</div>
    <div class="value"><c:out value="${kpi.pending}"/></div><div class="hint">pending orders</div></div></a></div>
  <div class="col-6 col-lg-4 col-xl-2"><div class="kpi"><span class="ico">&#127942;</span><div class="label">Revenue</div>
    <div class="value">$<fmt:formatNumber value="${kpi.revenueTotal}" pattern="#,##0"/></div><div class="hint">completed orders</div></div></div>
  <c:if test="${sessionScope.loginAdmin.managerUp}">
  <div class="col-6 col-lg-4 col-xl-2"><a class="text-decoration-none" href="${ctx}/admin/users"><div class="kpi"><span class="ico">&#128101;</span><div class="label">Customers</div>
    <div class="value"><c:out value="${kpi.customers}"/></div><div class="hint">+<c:out value="${kpi.newCustomers7d}"/> in 7 days</div></div></a></div>
  <div class="col-6 col-lg-4 col-xl-2"><a class="text-decoration-none" href="${ctx}/admin/cakes"><div class="kpi"><span class="ico">&#127874;</span><div class="label">Cakes on sale</div>
    <div class="value"><c:out value="${kpi.products}"/></div><div class="hint">listed products</div></div></a></div>
  <div class="col-6 col-lg-4 col-xl-2"><a class="text-decoration-none" href="${ctx}/admin/cakes">
    <div class="kpi ${kpi.lowStock > 0 ? 'warn' : ''}"><span class="ico">&#128230;</span><div class="label">Low stock</div>
    <div class="value"><c:out value="${kpi.lowStock}"/></div><div class="hint">3 or fewer left</div></div></a></div>
  </c:if>
</div>

<div class="row g-3 mb-3">
  <%-- sales chart --%>
  <div class="col-lg-8">
    <div class="card-soft p-3 h-100">
      <h2 class="h6 text-uppercase text-muted mb-2" style="letter-spacing:.08em">Sales, last 7 days</h2>
      <div class="bars" role="img" aria-label="Sales per day for the last 7 days">
        <c:forEach var="d" items="${days}">
          <div class="bar" title="${d.orders} orders">
            <span class="val">$<fmt:formatNumber value="${d.sales}" pattern="#,##0"/></span>
            <div class="barfill" style="height: ${d.heightPct}%"></div>
            <span class="day"><c:out value="${d.label}"/></span>
          </div>
        </c:forEach>
      </div>
      <hr>
      <h2 class="h6 text-uppercase text-muted mb-2" style="letter-spacing:.08em">Orders by status</h2>
      <div class="d-flex flex-wrap gap-2">
        <c:forEach var="s" items="${statuses}">
          <a class="text-decoration-none" href="${ctx}/admin/orders?status=${s.name}"><span class="badge st-${fn:toLowerCase(s.name)}"><c:out value="${s.name}"/> &middot; <c:out value="${s.value}"/></span></a>
        </c:forEach>
      </div>
    </div>
  </div>
  <%-- best sellers --%>
  <div class="col-lg-4">
    <div class="card-soft p-3 h-100">
      <h2 class="h6 text-uppercase text-muted mb-3" style="letter-spacing:.08em">Best sellers</h2>
      <c:forEach var="b" items="${best}">
        <div class="hbar"><span class="name" title="<c:out value='${b.name}'/>"><c:out value="${b.name}"/></span>
          <span class="track"><span class="fill" style="display:block;width:${b.pct}%"></span></span><span class="num"><c:out value="${b.value}"/></span></div>
      </c:forEach>
      <c:if test="${empty best}"><p class="text-muted mb-0">No sales yet. They will appear here after the first orders.</p></c:if>
    </div>
  </div>
</div>

<div class="row g-3 mb-4">
  <div class="col-lg-8">
    <div class="card-soft p-3 h-100">
      <div class="d-flex justify-content-between align-items-center mb-2">
        <h2 class="h6 text-uppercase text-muted mb-0" style="letter-spacing:.08em">Latest orders</h2>
        <a class="small" href="${ctx}/admin/orders">All orders &rarr;</a>
      </div>
      <div class="table-responsive">
      <table class="table table-sm align-middle mb-0">
        <thead><tr><th>Order</th><th>Customer</th><th>For</th><th>Total</th><th>Status</th></tr></thead>
        <tbody>
        <c:forEach var="o" items="${recent}" end="5">
          <tr>
            <td><a href="${ctx}/admin/orders/${o.orderId}"><c:out value="${o.orderNo}"/></a></td>
            <td><c:out value="${o.userName}"/></td>
            <td><c:out value="${o.pickupTimeText}"/></td>
            <td>$<fmt:formatNumber value="${o.totalPrice}" pattern="#,##0.00"/></td>
            <td><span class="badge st-${fn:toLowerCase(o.orderStatus)}"><c:out value="${o.orderStatus}"/></span></td>
          </tr>
        </c:forEach>
        <c:if test="${empty recent}"><tr><td colspan="5" class="text-muted">No orders yet.</td></tr></c:if>
        </tbody>
      </table>
      </div>
    </div>
  </div>
  <div class="col-lg-4">
    <div class="card-soft p-3 h-100">
      <h2 class="h6 text-uppercase text-muted mb-2" style="letter-spacing:.08em">Running low</h2>
      <c:forEach var="c" items="${lowStock}">
        <div class="d-flex justify-content-between align-items-center border-bottom py-2">
          <c:choose><c:when test="${sessionScope.loginAdmin.managerUp}"><a href="${ctx}/admin/cakes/${c.cakeId}/edit"><c:out value="${c.cakeName}"/></a></c:when><c:otherwise><c:out value="${c.cakeName}"/></c:otherwise></c:choose>
          <span class="badge ${c.stock == 0 ? 'badge-soldout' : 'st-pending'}"><c:out value="${c.stock}"/> left</span>
        </div>
      </c:forEach>
      <c:if test="${empty lowStock}"><p class="text-muted mb-0">All listed cakes have enough stock.</p></c:if>
    </div>
  </div>
</div>
<jsp:include page="../common/footer.jsp"/>
