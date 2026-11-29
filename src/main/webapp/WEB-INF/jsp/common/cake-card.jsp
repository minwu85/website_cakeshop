<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- expects request attribute "cake" (set by <c:set var="cake" ... scope="request"/> in the including page) --%>
<div class="card card-soft h-100">
  <a href="${pageContext.request.contextPath}/cakes/${cake.cakeId}">
    <c:choose>
      <c:when test="${not empty cake.image}">
        <img class="cake-img" src="${pageContext.request.contextPath}/uploads/<c:out value='${cake.image}'/>" alt="<c:out value='${cake.cakeName}'/>">
      </c:when>
      <c:otherwise><div class="cake-img cake-img-empty">&#127874;</div></c:otherwise>
    </c:choose>
  </a>
  <div class="p-3">
    <div class="text-muted small"><c:out value="${cake.cakeCode}"/> &middot; <c:out value="${cake.typeName}"/></div>
    <h5 class="mb-1"><a class="text-decoration-none" style="color:inherit"
        href="${pageContext.request.contextPath}/cakes/${cake.cakeId}"><c:out value="${cake.cakeName}"/></a></h5>
    <div class="d-flex justify-content-between align-items-center">
      <span class="price">$<fmt:formatNumber value="${cake.price}" pattern="#,##0.00"/></span>
      <c:choose>
        <c:when test="${cake.available}"><span class="badge badge-mint"><spring:message code="common.available"/></span></c:when>
        <c:otherwise><span class="badge badge-soldout"><spring:message code="common.soldout"/></span></c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
