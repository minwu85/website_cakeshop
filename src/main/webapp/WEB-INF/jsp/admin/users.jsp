<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Customers"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
  <h2 class="mb-0">Customers</h2>
  <form class="d-flex gap-2" method="get" action="${pageContext.request.contextPath}/admin/users">
    <input class="form-control" name="q" placeholder="Name, email or phone" value="<c:out value='${q}'/>">
    <button class="btn btn-berry" type="submit">Search</button>
  </form>
</div>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Name</th><th>Email</th><th>Telephone</th><th>Joined</th><th>Status</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="u" items="${users}">
    <tr>
      <td><c:out value="${u.userName}"/></td>
      <td><c:out value="${u.email}"/></td>
      <td><c:out value="${u.telephone}"/></td>
      <td><c:out value="${u.createTime}"/></td>
      <td><c:choose>
        <c:when test="${u.status == 1}"><span class="badge badge-mint">Active</span></c:when>
        <c:otherwise><span class="badge badge-hidden">Disabled</span></c:otherwise></c:choose></td>
      <td class="text-end">
        <form class="d-inline" method="post"
              action="${pageContext.request.contextPath}/admin/users/${u.userId}/${u.status == 1 ? 'disable' : 'enable'}"
              onsubmit="return confirm('${u.status == 1 ? 'Disable this customer? They will be signed out.' : 'Enable this customer?'}')">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <button class="btn btn-sm ${u.status == 1 ? 'btn-outline-danger' : 'btn-outline-secondary'}" type="submit">${u.status == 1 ? 'Disable' : 'Enable'}</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty users}"><tr><td colspan="6" class="text-muted">No customers found.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
