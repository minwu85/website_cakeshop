<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Admin sign in"/></jsp:include>
<div class="card card-soft form-narrow p-4">
  <h2 class="mb-3">Admin sign in</h2>
  <c:if test="${not empty error}"><div class="alert alert-berry"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${pageContext.request.contextPath}/admin/login">
  <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="mb-3"><label class="form-label" for="f-adminName">Admin name</label>
      <input id="f-adminName" class="form-control" name="adminName" value="<c:out value='${adminName}'/>" required></div>
    <div class="mb-3"><label class="form-label" for="f-password">Password</label>
      <input id="f-password" class="form-control" type="password" name="password" required></div>
    <button class="btn btn-berry w-100" type="submit">Sign in</button>
  </form>
</div>
<jsp:include page="../common/footer.jsp"/>
