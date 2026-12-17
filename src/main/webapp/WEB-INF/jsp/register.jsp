<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="common/header.jsp"><jsp:param name="titleKey" value="title.register"/></jsp:include>
<div class="card card-soft form-narrow p-4">
  <h2 class="mb-3"><spring:message code="auth.register.title"/></h2>
  <c:if test="${not empty error}"><div class="alert alert-berry"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${pageContext.request.contextPath}/register">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="mb-3"><label class="form-label" for="f-userName"><spring:message code="auth.username"/></label>
      <input id="f-userName" class="form-control" name="userName" value="<c:out value='${userName}'/>" required minlength="3" maxlength="20"></div>
    <div class="mb-3"><label class="form-label" for="f-password"><spring:message code="auth.password"/></label>
      <input id="f-password" class="form-control" type="password" name="password" required minlength="6" maxlength="64"></div>
    <div class="mb-3"><label class="form-label" for="f-confirm"><spring:message code="auth.confirm"/></label>
      <input id="f-confirm" class="form-control" type="password" name="confirm" required></div>
    <div class="mb-3"><label class="form-label" for="f-email"><spring:message code="auth.email"/></label>
      <input id="f-email" class="form-control" type="email" name="email" value="<c:out value='${email}'/>"></div>
    <div class="mb-3"><label class="form-label" for="f-telephone"><spring:message code="auth.phone"/></label>
      <input id="f-telephone" class="form-control" name="telephone" value="<c:out value='${telephone}'/>"></div>
    <button class="btn btn-berry w-100" type="submit"><spring:message code="auth.register.btn"/></button>
  </form>
</div>
<jsp:include page="common/footer.jsp"/>
