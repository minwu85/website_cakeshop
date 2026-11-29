<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Team members"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="mb-3">Team members</h2>
<form class="card card-soft p-3 mb-4" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/admin/team">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <div class="row g-2">
    <div class="col-md-3"><input class="form-control" name="name" placeholder="Name" required maxlength="100"></div>
    <div class="col-md-3"><input class="form-control" name="role" placeholder="Role (e.g. Head Baker)" maxlength="100"></div>
    <div class="col-md-2"><input class="form-control" type="number" name="sortNo" placeholder="Order" min="0" max="9999"></div>
    <div class="col-md-4"><input class="form-control" type="file" name="photo" accept="image/jpeg,image/png,image/gif,image/webp"></div>
    <div class="col-md-10"><input class="form-control" name="bio" placeholder="Short bio" maxlength="2000"></div>
    <div class="col-md-2"><button class="btn btn-berry w-100" type="submit">Add</button></div>
  </div>
</form>
<c:forEach var="m" items="${members}">
  <form class="card card-soft p-3 mb-3" method="post" enctype="multipart/form-data"
        action="${pageContext.request.contextPath}/admin/team/${m.memberId}">
  <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="row g-2 align-items-center">
      <div class="col-md-3"><input class="form-control" name="name" value="<c:out value='${m.name}'/>" required maxlength="100"></div>
      <div class="col-md-3"><input class="form-control" name="role" value="<c:out value='${m.role}'/>" maxlength="100"></div>
      <div class="col-md-2"><input class="form-control" type="number" name="sortNo" value="<c:out value='${m.sortNo}'/>" min="0" max="9999"></div>
      <div class="col-md-4"><input class="form-control" type="file" name="photo" accept="image/jpeg,image/png,image/gif,image/webp"></div>
      <div class="col-md-8"><input class="form-control" name="bio" value="<c:out value='${m.bio}'/>" maxlength="2000"></div>
      <div class="col-md-4 text-end">
        <c:if test="${not empty m.photo}"><img class="rounded me-2" style="height:38px" src="${pageContext.request.contextPath}/uploads/<c:out value='${m.photo}'/>" alt=""></c:if>
        <button class="btn btn-sm btn-outline-secondary" type="submit">Save</button>
        <button class="btn btn-sm btn-outline-danger" type="submit" formnovalidate
                formaction="${pageContext.request.contextPath}/admin/team/${m.memberId}/delete"
                onclick="return confirm('Remove this team member?')">Remove</button>
      </div>
    </div>
  </form>
</c:forEach>
<c:if test="${empty members}"><p class="text-muted">No team members yet.</p></c:if>
<jsp:include page="../common/footer.jsp"/>
