<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="p" value="${requestScope['javax.servlet.forward.servlet_path']}"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="admin-menu">
  <span class="who">&#128100; <c:out value="${sessionScope.loginAdmin.adminName}"/> <small class="opacity-75">(<c:out value="${sessionScope.loginAdmin.roleLabel}"/>)</small></span>
  <a class="${p == '/admin/dashboard' ? 'active' : ''}" ${p == '/admin/dashboard' ? 'aria-current="page"' : ''} href="${ctx}/admin/dashboard">&#128202; Dashboard</a>
  <a class="${fn:startsWith(p, '/admin/orders') ? 'active' : ''}" ${fn:startsWith(p, '/admin/orders') ? 'aria-current="page"' : ''} href="${ctx}/admin/orders">&#128230; Orders</a>
  <a class="${fn:startsWith(p, '/admin/custom') ? 'active' : ''}" ${fn:startsWith(p, '/admin/custom') ? 'aria-current="page"' : ''} href="${ctx}/admin/custom">&#127856; Custom</a>
  <a class="${fn:startsWith(p, '/admin/messages') ? 'active' : ''}" ${fn:startsWith(p, '/admin/messages') ? 'aria-current="page"' : ''} href="${ctx}/admin/messages">&#128172; Messages<c:if test="${shopUnread > 0}"> <span class="badge bg-danger"><c:out value="${shopUnread}"/></span></c:if></a>
  <c:if test="${sessionScope.loginAdmin.managerUp}">
  <a class="${fn:startsWith(p, '/admin/cakes') || fn:startsWith(p, '/admin/types') ? 'active' : ''}" ${fn:startsWith(p, '/admin/cakes') || fn:startsWith(p, '/admin/types') ? 'aria-current="page"' : ''} href="${ctx}/admin/cakes">&#127874; Products</a>
  <a class="${fn:startsWith(p, '/admin/coupons') ? 'active' : ''}" ${fn:startsWith(p, '/admin/coupons') ? 'aria-current="page"' : ''} href="${ctx}/admin/coupons">&#127903; Coupons</a>
  <a class="${fn:startsWith(p, '/admin/users') ? 'active' : ''}" ${fn:startsWith(p, '/admin/users') ? 'aria-current="page"' : ''} href="${ctx}/admin/users">&#128101; Customers</a>
  <a class="${fn:startsWith(p, '/admin/comments') ? 'active' : ''}" ${fn:startsWith(p, '/admin/comments') ? 'aria-current="page"' : ''} href="${ctx}/admin/comments">&#11088; Reviews</a>
  <a class="${fn:startsWith(p, '/admin/blogs') || fn:startsWith(p, '/admin/team') ? 'active' : ''}" ${fn:startsWith(p, '/admin/blogs') || fn:startsWith(p, '/admin/team') ? 'aria-current="page"' : ''} href="${ctx}/admin/blogs">&#128221; Content</a>
  </c:if>
  <c:if test="${sessionScope.loginAdmin.superAdmin}">
    <a class="${fn:startsWith(p, '/admin/admins') ? 'active' : ''}" ${fn:startsWith(p, '/admin/admins') ? 'aria-current="page"' : ''} href="${ctx}/admin/admins">&#128736; Staff</a>
    <a class="${fn:startsWith(p, '/admin/audit') ? 'active' : ''}" ${fn:startsWith(p, '/admin/audit') ? 'aria-current="page"' : ''} href="${ctx}/admin/audit">&#128220; Audit log</a>
  </c:if>
  <a class="${p == '/admin/profile' ? 'active' : ''}" ${p == '/admin/profile' ? 'aria-current="page"' : ''} href="${ctx}/admin/profile">&#129489; Profile</a>
  <a class="${p == '/admin/password' ? 'active' : ''}" ${p == '/admin/password' ? 'aria-current="page"' : ''} href="${ctx}/admin/password">&#128273; Password</a>
  <form class="ms-auto" method="post" action="${ctx}/admin/logout">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <button class="btn btn-sm btn-outline-secondary" type="submit">Sign out</button>
  </form>
</div>
<c:if test="${not empty message}"><div class="alert alert-mint"><c:out value="${message}"/></div></c:if>
<c:if test="${not empty error}"><div class="alert alert-berry"><c:out value="${error}"/></div></c:if>
