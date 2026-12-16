<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Administrators"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="mb-3">Administrators</h2>
<form class="card card-soft p-3 mb-4" method="post" action="${pageContext.request.contextPath}/admin/admins">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <div class="row g-2">
    <div class="col-md-3"><input class="form-control" name="adminName" placeholder="Admin name (login)" required minlength="3" maxlength="50"></div>
    <div class="col-md-3"><input class="form-control" type="password" name="password" placeholder="Password (min 8)" required minlength="8" maxlength="64" autocomplete="new-password"></div>
    <div class="col-md-3"><input class="form-control" name="realName" placeholder="Real name" maxlength="100"></div>
    <div class="col-md-3"><input class="form-control" type="email" name="email" placeholder="Email" maxlength="100"></div>
    <div class="col-md-3">
      <select class="form-select" name="role">
        <option value="STAFF">Staff (orders only)</option>
        <option value="MANAGER">Manager (shop, no staff accounts)</option>
        <option value="SUPER">Super admin (everything)</option>
      </select></div>
    <div class="col-md-2"><button class="btn btn-berry w-100" type="submit">Add</button></div>
  </div>
</form>
<div class="table-responsive card card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr><th>Name</th><th>Real name</th><th>Email</th><th>Role</th><th>Status</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="a" items="${admins}">
    <tr>
      <td><c:out value="${a.adminName}"/></td>
      <td><c:out value="${a.realName}"/></td>
      <td><c:out value="${a.email}"/></td>
      <td><c:out value="${a.role == 'SUPER' ? 'Super admin' : (a.role == 'STAFF' ? 'Staff' : 'Manager')}"/></td>
      <td><c:choose>
        <c:when test="${a.status == 1}"><span class="badge badge-mint">Active</span></c:when>
        <c:otherwise><span class="badge badge-hidden">Disabled</span></c:otherwise></c:choose></td>
      <td class="text-end">
        <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/admins/${a.adminId}/edit">Edit</a>
        <c:if test="${a.adminId != sessionScope.loginAdmin.adminId}">
          <form class="d-inline" method="post"
                action="${pageContext.request.contextPath}/admin/admins/${a.adminId}/${a.status == 1 ? 'disable' : 'enable'}"
                onsubmit="return confirm('${a.status == 1 ? 'Disable this administrator?' : 'Enable this administrator?'}')">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <button class="btn btn-sm btn-outline-danger" type="submit">${a.status == 1 ? 'Disable' : 'Enable'}</button>
          </form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>
<jsp:include page="../common/footer.jsp"/>
