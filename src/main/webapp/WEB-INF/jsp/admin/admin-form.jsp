<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Edit administrator"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<p><a href="${pageContext.request.contextPath}/admin/admins">&larr; Administrators</a></p>
<h2 class="mb-3">Edit <c:out value="${target.adminName}"/></h2>
<form class="card card-soft p-4 mb-4" method="post" action="${pageContext.request.contextPath}/admin/admins/${target.adminId}">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <div class="row g-3">
    <div class="col-md-6"><label class="form-label" for="f-realName">Real name</label>
      <input id="f-realName" class="form-control" name="realName" value="<c:out value='${target.realName}'/>" maxlength="100"></div>
    <div class="col-md-6"><label class="form-label" for="f-email">Email</label>
      <input id="f-email" class="form-control" type="email" name="email" value="<c:out value='${target.email}'/>" maxlength="100"></div>
    <div class="col-md-6"><label class="form-label" for="f-telephone">Telephone</label>
      <input id="f-telephone" class="form-control" name="telephone" value="<c:out value='${target.telephone}'/>" maxlength="20"></div>
    <div class="col-md-6"><label class="form-label" for="f-role">Role</label>
      <select id="f-role" class="form-select" name="role" ${target.adminId == sessionScope.loginAdmin.adminId ? 'disabled' : ''}>
        <option value="STAFF" ${target.role == 'STAFF' ? 'selected' : ''}>Staff (orders only)</option>
        <option value="MANAGER" ${target.role == 'MANAGER' || target.role == 'NORMAL' ? 'selected' : ''}>Manager (shop, no staff accounts)</option>
        <option value="SUPER" ${target.role == 'SUPER' ? 'selected' : ''}>Super admin (everything)</option>
      </select>
      <c:if test="${target.adminId == sessionScope.loginAdmin.adminId}">
        <input type="hidden" name="role" value="${target.role}">
        <div class="form-text">You cannot change your own role.</div>
      </c:if></div>
    <div class="col-12"><label class="form-label" for="f-remark">Remark</label>
      <input id="f-remark" class="form-control" name="remark" value="<c:out value='${target.remark}'/>" maxlength="255"></div>
  </div>
  <div class="mt-4"><button class="btn btn-berry" type="submit">Save</button></div>
</form>
<form class="card card-soft p-4 mb-5" method="post" action="${pageContext.request.contextPath}/admin/admins/${target.adminId}/password"
      onsubmit="return confirm('Set a new password for this administrator?')">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <h3 class="h5">Reset password</h3>
  <div class="row g-2">
    <div class="col-md-6"><input class="form-control" type="password" name="newPassword" placeholder="New password (min 8)"
                                 required minlength="8" maxlength="64" autocomplete="new-password"></div>
    <div class="col-md-3"><button class="btn btn-outline-danger" type="submit">Reset</button></div>
  </div>
</form>
<jsp:include page="../common/footer.jsp"/>
