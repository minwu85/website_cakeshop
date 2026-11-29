<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Manage cakes"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h2 class="mb-0">Cakes</h2>
  <a class="btn btn-berry" href="${pageContext.request.contextPath}/admin/cakes/new">+ New cake</a>
</div>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Code</th><th>Name</th><th>Type</th><th>Price</th><th>Stock</th><th>Shop</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="c" items="${cakes}">
    <tr>
      <td><c:out value="${c.cakeCode}"/></td>
      <td><c:out value="${c.cakeName}"/></td>
      <td><c:out value="${c.typeName}"/></td>
      <td>$<fmt:formatNumber value="${c.price}" pattern="#,##0.00"/></td>
      <td><c:out value="${c.stock}"/></td>
      <td><c:choose>
        <c:when test="${c.status == 1}"><span class="badge badge-mint">Listed</span></c:when>
        <c:otherwise><span class="badge badge-hidden">Unlisted</span></c:otherwise></c:choose></td>
      <td class="text-end">
        <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/cakes/${c.cakeId}/edit">Edit</a>
        <form class="d-inline" method="post"
              action="${pageContext.request.contextPath}/admin/cakes/${c.cakeId}/${c.status == 1 ? 'unlist' : 'relist'}"
              onsubmit="return confirm('${c.status == 1 ? 'Hide this cake from customers?' : 'List this cake again?'}')">
  <input type="hidden" name="_csrf" value="${csrfToken}">
          <button class="btn btn-sm btn-outline-danger" type="submit">${c.status == 1 ? 'Unlist' : 'Relist'}</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty cakes}"><tr><td colspan="7" class="text-muted">No cakes yet.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/footer.jsp"/>
