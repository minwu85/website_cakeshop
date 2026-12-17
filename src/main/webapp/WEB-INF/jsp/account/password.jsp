<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.password"/></jsp:include>
<jsp:include page="account-nav.jsp"/>
<div class="card card-soft form-narrow p-4">
  <h2 class="h4 mb-3"><spring:message code="password.title"/></h2>
  <form method="post" action="${pageContext.request.contextPath}/account/password">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="mb-3"><label class="form-label" for="f-current"><spring:message code="password.current"/></label>
      <input id="f-current" class="form-control" type="password" name="current" required autocomplete="current-password"></div>
    <div class="mb-3"><label class="form-label" for="f-newPassword"><spring:message code="password.new"/></label>
      <input id="f-newPassword" class="form-control" type="password" name="newPassword" required minlength="6" maxlength="64" autocomplete="new-password"></div>
    <div class="mb-3"><label class="form-label" for="f-confirm"><spring:message code="password.confirm"/></label>
      <input id="f-confirm" class="form-control" type="password" name="confirm" required autocomplete="new-password"></div>
    <button class="btn btn-berry w-100" type="submit"><spring:message code="password.change"/></button>
  </form>
</div>
<jsp:include page="../common/footer.jsp"/>
