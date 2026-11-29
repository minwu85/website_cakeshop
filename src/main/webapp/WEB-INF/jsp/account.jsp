<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="common/header.jsp"><jsp:param name="titleKey" value="title.account"/></jsp:include>
<div class="card card-soft form-narrow p-4">
  <h2><spring:message code="account.title"/></h2>
  <p><spring:message code="account.signedInAs"/> <strong><c:out value="${sessionScope.loginUser.userName}"/></strong></p>
  <p><a href="${pageContext.request.contextPath}/order/list"><spring:message code="account.orders"/></a> &middot;
     <a href="${pageContext.request.contextPath}/cart"><spring:message code="account.cart"/></a></p>
  <p class="mb-0 text-muted"><spring:message code="account.later"/></p>
</div>
<jsp:include page="common/footer.jsp"/>
