<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- The heart. Expects request attribute "cake". Guests are sent to sign in; customers toggle and come back to the same page. --%>
<c:set var="ctxPath" value="${pageContext.request.contextPath}"/>
<c:set var="fwdUri" value="${requestScope['javax.servlet.forward.request_uri']}"/>
<c:set var="fwdQuery" value="${requestScope['javax.servlet.forward.query_string']}"/>
<c:set var="backPath" value="${fn:substringAfter(fwdUri, ctxPath)}${empty fwdQuery ? '' : '?'}${fwdQuery}"/>
<c:set var="isFav" value="${favIds.contains(cake.cakeId)}"/>
<c:choose>
  <c:when test="${not empty sessionScope.loginUser}">
    <form class="fav-form" method="post" action="${ctxPath}/account/favourites/${cake.cakeId}/toggle">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <input type="hidden" name="back" value="<c:out value='${backPath}'/>">
      <button class="fav ${isFav ? 'on' : ''}" type="submit" aria-pressed="${isFav}"
              title="<spring:message code='${isFav ? "fav.remove" : "fav.add"}'/>"
              aria-label="<spring:message code='${isFav ? "fav.remove" : "fav.add"}'/>">${isFav ? '&#9829;' : '&#9825;'}</button>
    </form>
  </c:when>
  <c:otherwise>
    <a class="fav fav-link" href="${ctxPath}/login" title="<spring:message code='fav.signin'/>" aria-label="<spring:message code='fav.signin'/>">&#9825;</a>
  </c:otherwise>
</c:choose>
