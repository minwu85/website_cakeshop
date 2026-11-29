<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Comments"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="mb-3">Comments</h2>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Cake</th><th>User</th><th>Rating</th><th>Comment</th><th>When</th><th>Status</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="cm" items="${comments}">
    <tr>
      <td><a href="${pageContext.request.contextPath}/cakes/${cm.cakeId}"><c:out value="${cm.cakeName}"/></a></td>
      <td><c:out value="${cm.userName}"/></td>
      <td><c:out value="${cm.rating}"/>/5</td>
      <td style="max-width:320px"><c:out value="${cm.content}"/></td>
      <td><c:out value="${cm.createTimeText}"/></td>
      <td><c:choose>
        <c:when test="${cm.status == 1}"><span class="badge badge-mint">Visible</span></c:when>
        <c:otherwise><span class="badge badge-hidden">Hidden</span></c:otherwise></c:choose></td>
      <td class="text-end">
        <form method="post" action="${pageContext.request.contextPath}/admin/comments/${cm.commentId}/${cm.status == 1 ? 'hide' : 'show'}">
  <input type="hidden" name="_csrf" value="${csrfToken}">
          <button class="btn btn-sm ${cm.status == 1 ? 'btn-outline-danger' : 'btn-outline-secondary'}" type="submit">${cm.status == 1 ? 'Hide' : 'Show'}</button>
        </form></td>
    </tr>
  </c:forEach>
  <c:if test="${empty comments}"><tr><td colspan="7" class="text-muted">No comments yet.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/footer.jsp"/>
