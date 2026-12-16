<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div class="d-flex flex-wrap gap-3 align-items-center my-3 pb-2 border-bottom">
  <strong><c:out value="${sessionScope.loginAdmin.adminName}"/></strong>
  <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
  <a href="${pageContext.request.contextPath}/admin/orders">Orders</a>
  <a href="${pageContext.request.contextPath}/admin/cakes">Cakes</a>
  <a href="${pageContext.request.contextPath}/admin/types">Cake types</a>
  <a href="${pageContext.request.contextPath}/admin/comments">Comments</a>
  <a href="${pageContext.request.contextPath}/admin/blogs">Blog</a>
  <a href="${pageContext.request.contextPath}/admin/team">Team</a>
  <a href="${pageContext.request.contextPath}/admin/users">Customers</a>
  <c:if test="${sessionScope.loginAdmin.superAdmin}">
    <a href="${pageContext.request.contextPath}/admin/admins">Administrators</a>
    <a href="${pageContext.request.contextPath}/admin/audit">Audit log</a>
  </c:if>
  <a href="${pageContext.request.contextPath}/admin/password">My password</a>
  <form class="ms-auto" method="post" action="${pageContext.request.contextPath}/admin/logout">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <button class="btn btn-link p-0" type="submit">Sign out</button>
  </form>
</div>
<c:if test="${not empty message}"><div class="alert alert-mint"><c:out value="${message}"/></div></c:if>
<c:if test="${not empty error}"><div class="alert alert-berry"><c:out value="${error}"/></div></c:if>
