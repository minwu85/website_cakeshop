<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="Sign in"/></jsp:include>
<div class="card card-soft form-narrow p-4">
  <h2 class="mb-3">Sign in</h2>
  <c:if test="${not empty message}"><div class="alert alert-mint"><c:out value="${message}"/></div></c:if>
  <c:if test="${not empty error}"><div class="alert alert-berry"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <div class="mb-3"><label class="form-label">Username</label>
      <input class="form-control" name="userName" value="<c:out value='${userName}'/>" required></div>
    <div class="mb-3"><label class="form-label">Password</label>
      <input class="form-control" type="password" name="password" required></div>
    <button class="btn btn-berry w-100" type="submit">Sign in</button>
  </form>
  <p class="mt-3 mb-0">No account? <a href="${pageContext.request.contextPath}/register">Register</a></p>
</div>
<jsp:include page="common/footer.jsp"/>
