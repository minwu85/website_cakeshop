<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.favourites"/></jsp:include>
<jsp:include page="account-nav.jsp"/>
<h2 class="h4 mb-3"><spring:message code="fav.title"/></h2>
<c:choose>
  <c:when test="${empty cakes}">
    <p class="text-muted"><spring:message code="fav.none"/> <a href="${pageContext.request.contextPath}/cakes"><spring:message code="nav.cakes"/></a></p>
  </c:when>
  <c:otherwise>
    <div class="row g-3 mb-5">
      <c:forEach var="c" items="${cakes}">
        <div class="col-6 col-md-4 col-lg-3">
          <c:set var="cake" value="${c}" scope="request"/>
          <jsp:include page="../common/cake-card.jsp"/>
        </div>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>
<jsp:include page="../common/footer.jsp"/>
