<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="My profile"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="card card-soft form-narrow p-4">
  <h2 class="h4 mb-1">My profile</h2>
  <p class="text-muted small">Sign-in name: <strong><c:out value="${me.adminName}"/></strong> &middot; Role: <strong><c:out value="${me.roleLabel}"/></strong>
    (only a Super admin can change roles)</p>
  <form method="post" action="${pageContext.request.contextPath}/admin/profile">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="mb-3"><label class="form-label" for="realName">Real name</label>
      <input class="form-control" id="realName" name="realName" maxlength="100" value="<c:out value='${me.realName}'/>"></div>
    <div class="mb-3"><label class="form-label" for="email">Email</label>
      <input class="form-control" id="email" type="email" name="email" maxlength="100" value="<c:out value='${me.email}'/>"></div>
    <div class="mb-3"><label class="form-label" for="telephone">Telephone</label>
      <input class="form-control" id="telephone" name="telephone" maxlength="20" value="<c:out value='${me.telephone}'/>"></div>
    <button class="btn btn-berry w-100" type="submit">Save profile</button>
  </form>
</div>
<jsp:include page="../common/footer.jsp"/>
