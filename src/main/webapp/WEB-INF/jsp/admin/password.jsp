<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="My password"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<div class="card card-soft form-narrow p-4">
  <h2 class="h4 mb-3">Change my password</h2>
  <form method="post" action="${pageContext.request.contextPath}/admin/password">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="mb-3"><label class="form-label">Current password</label>
      <input class="form-control" type="password" name="current" required autocomplete="current-password"></div>
    <div class="mb-3"><label class="form-label">New password (min 8)</label>
      <input class="form-control" type="password" name="newPassword" required minlength="8" maxlength="64" autocomplete="new-password"></div>
    <div class="mb-3"><label class="form-label">Repeat new password</label>
      <input class="form-control" type="password" name="confirm" required autocomplete="new-password"></div>
    <button class="btn btn-berry w-100" type="submit">Change password</button>
  </form>
</div>
<jsp:include page="../common/footer.jsp"/>
