<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Blog posts"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h2 class="mb-0">Blog and knowledge posts</h2>
  <a class="btn btn-berry" href="${pageContext.request.contextPath}/admin/blogs/new">+ New post</a>
</div>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Title</th><th>Category</th><th>Date</th><th>Status</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="p" items="${posts}">
    <tr>
      <td><c:out value="${p.title}"/></td>
      <td><c:out value="${p.category == 'TEAM' ? 'Team blog' : 'Knowledge'}"/></td>
      <td><c:out value="${p.createTimeText}"/></td>
      <td><c:choose>
        <c:when test="${p.status == 1}"><span class="badge badge-mint">Published</span></c:when>
        <c:otherwise><span class="badge badge-hidden">Hidden</span></c:otherwise></c:choose></td>
      <td class="text-end">
        <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/blogs/${p.blogId}/edit">Edit</a>
        <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/blogs/${p.blogId}/${p.status == 1 ? 'hide' : 'show'}">
  <input type="hidden" name="_csrf" value="${csrfToken}">
          <button class="btn btn-sm btn-outline-danger" type="submit">${p.status == 1 ? 'Hide' : 'Publish'}</button>
        </form></td>
    </tr>
  </c:forEach>
  <c:if test="${empty posts}"><tr><td colspan="5" class="text-muted">No posts yet.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/footer.jsp"/>
