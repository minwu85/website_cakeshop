<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="common/header.jsp"><jsp:param name="titleKey" value="title.signin"/></jsp:include>
<div class="card card-soft form-narrow p-4">
  <h2 class="mb-3"><spring:message code="auth.signin.title"/></h2>
  <c:if test="${not empty message}"><div class="alert alert-mint"><c:out value="${message}"/></div></c:if>
  <c:if test="${not empty error}"><div class="alert alert-berry"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="mb-3"><label class="form-label" for="f-userName"><spring:message code="auth.username"/></label>
      <input id="f-userName" class="form-control" name="userName" value="<c:out value='${userName}'/>" required></div>
    <div class="mb-3"><label class="form-label" for="f-password"><spring:message code="auth.password"/></label>
      <input id="f-password" class="form-control" type="password" name="password" required></div>
    <button class="btn btn-berry w-100" type="submit"><spring:message code="auth.signin.title"/></button>
  </form>
  <p class="mt-3 mb-0"><spring:message code="auth.noAccount"/> <a href="${pageContext.request.contextPath}/register"><spring:message code="nav.register"/></a></p>
</div>
<jsp:include page="common/footer.jsp"/>
