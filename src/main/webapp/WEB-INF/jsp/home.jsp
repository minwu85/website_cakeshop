<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="common/header.jsp"><jsp:param name="titleKey" value="title.home"/></jsp:include>
<section class="hero">
  <h1><spring:message code="home.title"/></h1>
  <p class="lead"><spring:message code="home.lead"/></p>
  <a class="btn btn-berry" href="${pageContext.request.contextPath}/cakes"><spring:message code="home.seeAll"/></a>
</section>
<c:if test="${not empty latest}">
  <h2 class="h4 mb-3"><spring:message code="home.new"/></h2>
  <div class="row g-4 mb-5">
    <c:forEach var="item" items="${latest}">
      <c:set var="cake" value="${item}" scope="request"/>
      <div class="col-6 col-md-3"><jsp:include page="common/cake-card.jsp"/></div>
    </c:forEach>
  </div>
</c:if>
<jsp:include page="common/footer.jsp"/>
