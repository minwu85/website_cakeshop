<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.account"/></jsp:include>
<jsp:include page="account-nav.jsp"/>
<div class="card card-soft form-narrow p-4">
  <h2 class="h4"><spring:message code="account.title"/></h2>
  <p><spring:message code="account.signedInAs"/> <strong><c:out value="${sessionScope.loginUser.userName}"/></strong></p>
  <form method="post" action="${pageContext.request.contextPath}/account/profile">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <div class="mb-3"><label class="form-label" for="f-sex"><spring:message code="account.sex"/></label>
      <select id="f-sex" class="form-select" name="sex">
        <option value=""><spring:message code="sex.none"/></option>
        <option value="F" ${sessionScope.loginUser.sex == 'F' ? 'selected' : ''}><spring:message code="sex.F"/></option>
        <option value="M" ${sessionScope.loginUser.sex == 'M' ? 'selected' : ''}><spring:message code="sex.M"/></option>
        <option value="O" ${sessionScope.loginUser.sex == 'O' ? 'selected' : ''}><spring:message code="sex.O"/></option>
      </select></div>
    <div class="mb-3"><label class="form-label" for="f-birthday"><spring:message code="account.birthday"/></label>
      <input id="f-birthday" class="form-control" type="date" name="birthday" min="1900-01-01"
             value="<fmt:formatDate value='${sessionScope.loginUser.birthday}' pattern='yyyy-MM-dd'/>"></div>
    <div class="mb-3"><label class="form-label" for="f-telephone"><spring:message code="auth.phone"/></label>
      <input id="f-telephone" class="form-control" name="telephone" maxlength="20" value="<c:out value='${sessionScope.loginUser.telephone}'/>"></div>
    <div class="mb-3"><label class="form-label" for="f-email"><spring:message code="auth.email"/></label>
      <input id="f-email" class="form-control" type="email" name="email" maxlength="100" value="<c:out value='${sessionScope.loginUser.email}'/>"></div>
    <button class="btn btn-berry w-100" type="submit"><spring:message code="account.save"/></button>
  </form>
</div>
<jsp:include page="../common/footer.jsp"/>
