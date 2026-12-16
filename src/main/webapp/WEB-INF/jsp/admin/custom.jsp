<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Custom orders"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h2 class="mb-0">Custom cake requests</h2>
</div>
<ul class="nav nav-pills mb-3 gap-1 flex-wrap">
  <li class="nav-item"><a class="nav-link ${empty status ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/custom">All <span class="badge bg-secondary"><c:out value="${counts['ALL']}"/></span></a></li>
  <c:forEach var="s" items="${statuses}">
    <li class="nav-item"><a class="nav-link ${s == status ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/custom?status=${s}"><c:out value="${fn:substring(s, 0, 1)}${fn:toLowerCase(fn:substring(s, 1, 20))}"/> <span class="badge bg-secondary"><c:out value="${counts[s]}"/></span></a></li>
  </c:forEach>
</ul>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Request</th><th>Customer</th><th>Occasion</th><th>Servings</th><th>Needed</th><th>Budget</th><th>Quote</th><th>Status</th></tr></thead>
  <tbody>
  <c:forEach var="r" items="${requests}">
    <tr>
      <td><a href="${pageContext.request.contextPath}/admin/custom/${r.requestId}"><c:out value="${r.requestNo}"/></a></td>
      <td><c:out value="${r.userName}"/></td>
      <td><c:out value="${r.occasion}"/></td>
      <td><c:out value="${r.servings}"/></td>
      <td><c:out value="${r.neededTimeText}"/></td>
      <td><c:if test="${r.budget != null}">$<fmt:formatNumber value="${r.budget}" pattern="#,##0.00"/></c:if></td>
      <td><c:if test="${r.quotePrice != null}">$<fmt:formatNumber value="${r.quotePrice}" pattern="#,##0.00"/></c:if></td>
      <td><span class="badge cr-${fn:toLowerCase(r.status)}"><c:out value="${r.status}"/></span></td>
    </tr>
  </c:forEach>
  <c:if test="${empty requests}"><tr><td colspan="8" class="text-muted">No requests.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
