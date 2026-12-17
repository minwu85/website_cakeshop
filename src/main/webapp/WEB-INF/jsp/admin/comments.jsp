<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Reviews"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="mb-3">Reviews</h2>
<ul class="nav nav-pills mb-3 gap-1 flex-wrap">
  <c:forEach var="f" items="${filters}">
    <li class="nav-item"><a class="nav-link ${f == filter ? 'active' : ''}" href="${ctx}/admin/comments?filter=${f}"><c:choose>
      <c:when test="${f == 'LOW'}">Low (1-2 stars)</c:when>
      <c:when test="${f == 'UNREPLIED'}">Needs a reply</c:when>
      <c:otherwise><c:out value="${fn:substring(f, 0, 1)}${fn:toLowerCase(fn:substring(f, 1, 20))}"/></c:otherwise></c:choose>
      <span class="badge bg-secondary"><c:out value="${counts[f]}"/></span></a></li>
  </c:forEach>
</ul>
<form class="row g-2 mb-3" method="get" action="${ctx}/admin/comments">
  <input type="hidden" name="filter" value="${filter}">
  <div class="col-md-5"><input class="form-control" name="q" value="<c:out value='${q}'/>" maxlength="100" placeholder="Search cake, customer or text"></div>
  <div class="col-md-3"><select class="form-select" name="rating" aria-label="Stars">
    <option value="">Any stars</option>
    <c:forEach var="s" begin="1" end="5"><option value="${s}" ${rating == s ? 'selected' : ''}>${s} star${s > 1 ? 's' : ''}</option></c:forEach>
  </select></div>
  <div class="col-md-2"><button class="btn btn-berry w-100" type="submit">Filter</button></div>
</form>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Cake</th><th>Customer</th><th>Stars</th><th>Review and reply</th><th>When</th><th>Status</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="cm" items="${comments}">
    <tr>
      <td><a href="${ctx}/cakes/${cm.cakeId}"><c:out value="${cm.cakeName}"/></a></td>
      <td><c:out value="${cm.userName}"/></td>
      <td class="text-nowrap"><span class="stars"><c:forEach begin="1" end="${cm.rating}">&#9733;</c:forEach></span></td>
      <td style="min-width:280px;max-width:420px">
        <div><c:out value="${cm.content}"/></div>
        <c:if test="${cm.hasReply}">
          <div class="shop-reply mt-2"><strong>Shop reply</strong> <small class="text-muted"><c:out value="${cm.replyTimeText}"/></small><br><c:out value="${cm.replyText}"/></div>
        </c:if>
        <details class="mt-2">
          <summary class="small text-muted">${cm.hasReply ? 'Edit reply' : 'Reply'}</summary>
          <form class="mt-2" method="post" action="${ctx}/admin/comments/${cm.commentId}/reply">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <input type="hidden" name="back" value="<c:out value='${back}'/>">
            <textarea class="form-control form-control-sm mb-1" name="text" rows="2" maxlength="500" required><c:out value="${cm.replyText}"/></textarea>
            <button class="btn btn-sm btn-berry" type="submit">Save reply</button>
          </form>
          <c:if test="${cm.hasReply}">
            <form class="mt-1" method="post" action="${ctx}/admin/comments/${cm.commentId}/reply/delete" onsubmit="return confirm('Remove this reply?');">
              <input type="hidden" name="_csrf" value="${csrfToken}">
              <input type="hidden" name="back" value="<c:out value='${back}'/>">
              <button class="btn btn-sm btn-outline-secondary" type="submit">Remove reply</button>
            </form>
          </c:if>
        </details>
      </td>
      <td class="text-nowrap"><c:out value="${cm.createTimeText}"/></td>
      <td><c:choose>
        <c:when test="${cm.status == 1}"><span class="badge badge-mint">Visible</span></c:when>
        <c:otherwise><span class="badge badge-hidden">Hidden</span></c:otherwise></c:choose></td>
      <td class="text-end">
        <form method="post" action="${ctx}/admin/comments/${cm.commentId}/${cm.status == 1 ? 'hide' : 'show'}">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="back" value="<c:out value='${back}'/>">
          <button class="btn btn-sm ${cm.status == 1 ? 'btn-outline-danger' : 'btn-outline-secondary'}" type="submit">${cm.status == 1 ? 'Hide' : 'Show'}</button>
        </form></td>
    </tr>
  </c:forEach>
  <c:if test="${empty comments}"><tr><td colspan="7" class="text-muted">No reviews match.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
