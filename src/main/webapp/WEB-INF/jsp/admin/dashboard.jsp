<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Admin"/></jsp:include>
<h2 class="my-4">Admin dashboard</h2>
<p>Signed in as <strong><c:out value="${sessionScope.loginAdmin.adminName}"/></strong>
   (<c:out value="${sessionScope.loginAdmin.role}"/>)
   &middot; <a href="${pageContext.request.contextPath}/admin/logout">Sign out</a></p>
<div class="row g-3">
  <div class="col-md-4"><div class="card card-soft p-3">
    <div class="text-muted">Registered users</div>
    <div class="fs-2"><c:out value="${userCount}"/></div>
  </div></div>
</div>
<jsp:include page="../common/footer.jsp"/>
