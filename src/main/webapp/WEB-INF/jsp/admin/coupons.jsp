<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Coupons"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="mb-3">Coupons</h2>
<form class="card card-soft p-3 mb-4" method="post" action="${ctx}/admin/coupons">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <h3 class="h6 text-uppercase text-muted" style="letter-spacing:.08em">New coupon</h3>
  <div class="row g-2">
    <div class="col-md-2"><label class="form-label small" for="code">Code</label>
      <input class="form-control" id="code" name="code" required minlength="3" maxlength="20" placeholder="WELCOME10" style="text-transform:uppercase"></div>
    <div class="col-md-2"><label class="form-label small" for="kind">Type</label>
      <select class="form-select" id="kind" name="kind"><option value="PERCENT">Percent off</option><option value="AMOUNT">Dollars off</option></select></div>
    <div class="col-md-2"><label class="form-label small" for="value">Value</label>
      <input class="form-control" id="value" name="value" required inputmode="decimal" maxlength="7" placeholder="10"></div>
    <div class="col-md-2"><label class="form-label small" for="minOrder">Minimum order $</label>
      <input class="form-control" id="minOrder" name="minOrder" inputmode="decimal" maxlength="7" placeholder="0"></div>
    <div class="col-md-2"><label class="form-label small" for="maxUses">Max uses</label>
      <input class="form-control" id="maxUses" name="maxUses" inputmode="numeric" maxlength="6" placeholder="unlimited"></div>
    <div class="col-md-2 d-flex align-items-end"><button class="btn btn-berry w-100" type="submit">Create</button></div>
    <div class="col-md-3"><label class="form-label small" for="startsAt">Starts (optional)</label>
      <input class="form-control" id="startsAt" name="startsAt" type="datetime-local"></div>
    <div class="col-md-3"><label class="form-label small" for="expiresAt">Ends (optional)</label>
      <input class="form-control" id="expiresAt" name="expiresAt" type="datetime-local"></div>
    <div class="col-md-6 small text-muted align-self-end">Each customer can use a coupon once. The customer always pays at least $1.00. Points: 1 per $1 when an order is completed, 10 points = $1.</div>
  </div>
</form>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Code</th><th>Discount</th><th>Min order</th><th>Used</th><th>Valid</th><th>Status</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="cp" items="${coupons}">
    <tr>
      <td><strong><c:out value="${cp.code}"/></strong></td>
      <td><c:choose><c:when test="${cp.percent}"><fmt:formatNumber value="${cp.value}" maxFractionDigits="0"/>% off</c:when><c:otherwise>$<fmt:formatNumber value="${cp.value}" pattern="#,##0.00"/> off</c:otherwise></c:choose></td>
      <td>$<fmt:formatNumber value="${cp.minOrder}" pattern="#,##0.00"/></td>
      <td><c:out value="${cp.usedCount}"/> / <c:out value="${empty cp.maxUses ? 'unlimited' : cp.maxUses}"/></td>
      <td class="small"><c:out value="${empty cp.startsAtText ? 'now' : cp.startsAtText}"/> &rarr; <c:out value="${empty cp.expiresAtText ? 'no end' : cp.expiresAtText}"/></td>
      <td><c:choose><c:when test="${cp.usable}"><span class="badge badge-mint">On</span></c:when><c:otherwise><span class="badge badge-hidden">Off</span></c:otherwise></c:choose></td>
      <td class="text-end"><form method="post" action="${ctx}/admin/coupons/${cp.couponId}/${cp.usable ? 'off' : 'on'}">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <button class="btn btn-sm ${cp.usable ? 'btn-outline-danger' : 'btn-outline-secondary'}" type="submit">${cp.usable ? 'Switch off' : 'Switch on'}</button></form></td>
    </tr>
  </c:forEach>
  <c:if test="${empty coupons}"><tr><td colspan="7" class="text-muted">No coupons yet.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/footer.jsp"/>
