<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Audit log"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
  <h2 class="mb-0">Audit log</h2>
  <form class="d-flex gap-2" method="get" action="${pageContext.request.contextPath}/admin/audit">
    <input class="form-control" name="action" placeholder="Action starts with (e.g. orders, login)" value="<c:out value='${action}'/>">
    <button class="btn btn-berry" type="submit">Filter</button>
  </form>
</div>
<div class="table-responsive card card-soft p-2">
<table class="table table-sm align-middle mb-0">
  <thead><tr><th>Time</th><th>Admin</th><th>Action</th><th>Target</th><th>Details</th><th>Result</th><th>IP</th></tr></thead>
  <tbody>
  <c:forEach var="l" items="${logs}">
    <tr>
      <td class="text-nowrap"><c:out value="${l.createTimeText}"/></td>
      <td><c:out value="${l.adminName}" default="-"/></td>
      <td><c:out value="${l.action}"/></td>
      <td><c:out value="${l.targetId}"/></td>
      <td><c:out value="${l.detail}"/></td>
      <td><span class="badge ${l.outcome == 'OK' ? 'badge-mint' : 'badge-soldout'}"><c:out value="${l.outcome}"/></span></td>
      <td><c:out value="${l.ip}"/></td>
    </tr>
  </c:forEach>
  <c:if test="${empty logs}"><tr><td colspan="7" class="text-muted">No entries.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
