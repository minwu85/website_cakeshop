<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<div class="d-flex flex-wrap gap-3 my-4 pb-2 border-bottom">
  <a href="${pageContext.request.contextPath}/account"><spring:message code="account.nav.overview"/></a>
  <a href="${pageContext.request.contextPath}/account/profile"><spring:message code="account.nav.profile"/></a>
  <a href="${pageContext.request.contextPath}/account/points"><spring:message code="account.nav.points"/></a>
  <a href="${pageContext.request.contextPath}/account/favourites"><spring:message code="account.nav.favourites"/></a>
  <a href="${pageContext.request.contextPath}/account/addresses"><spring:message code="account.nav.addresses"/></a>
  <a href="${pageContext.request.contextPath}/account/password"><spring:message code="account.nav.password"/></a>
  <a href="${pageContext.request.contextPath}/order/list"><spring:message code="account.orders"/></a>
</div>
<jsp:include page="../common/flash.jsp"/>
