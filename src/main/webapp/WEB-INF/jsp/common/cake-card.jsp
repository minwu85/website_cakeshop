<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- expects request attribute "cake" (set with <c:set var="cake" ... scope="request"/> by the including page) --%>
<article class="pcard">
  <jsp:include page="fav-heart.jsp"/>
  <c:choose>
    <c:when test="${not cake.available}"><span class="ptag SOLD"><spring:message code="common.soldout"/></span></c:when>
    <c:when test="${not empty cake.tag}"><span class="ptag ${cake.tag}"><spring:message code="tag.${cake.tag}"/></span></c:when>
  </c:choose>
  <a class="pimg ${empty cake.imageUrl ? 'empty' : ''}" href="${pageContext.request.contextPath}/cakes/${cake.cakeId}" tabindex="-1" aria-hidden="true">
    <c:choose>
      <c:when test="${not empty cake.imageUrl}"><img data-fallback loading="lazy" src="${pageContext.request.contextPath}${cake.imageUrl}" alt="<c:out value='${cake.cakeName}'/>"></c:when>
      <c:otherwise>&#127874;</c:otherwise>
    </c:choose>
  </a>
  <div class="pbody">
    <div class="ptype"><c:out value="${cake.typeName}"/></div>
    <h3 class="pname"><a href="${pageContext.request.contextPath}/cakes/${cake.cakeId}"><c:out value="${cake.cakeName}"/></a></h3>
    <div class="pmeta">
      <c:if test="${cake.hasReviews}"><span class="stars">&#9733;</span> <fmt:formatNumber value="${cake.ratingRounded}" minFractionDigits="1" maxFractionDigits="1"/> <span>(<c:out value="${cake.reviewCount}"/>)</span> <span>&middot;</span></c:if>
      <span title="<spring:message code='cake.makeTime'/>">&#9200; <spring:message code="cake.hoursShort" arguments="${cake.makeHours}"/></span>
    </div>
    <div class="pfoot">
      <span class="price">$<fmt:formatNumber value="${cake.price}" pattern="#,##0.00"/></span>
      <form method="post" action="${pageContext.request.contextPath}/cart/add">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <input type="hidden" name="cakeId" value="${cake.cakeId}">
        <input type="hidden" name="quantity" value="1">
        <button class="btn-add" type="submit" title="<spring:message code='common.addToCart'/>" aria-label="<spring:message code='common.addToCart'/>" ${cake.available ? '' : 'disabled'}>+</button>
      </form>
    </div>
  </div>
</article>
