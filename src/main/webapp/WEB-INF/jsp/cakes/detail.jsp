<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.cake"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/cakes">&larr; <spring:message code="cake.back"/></a></p>
<div class="row g-4 mb-4">
  <div class="col-md-6">
    <c:choose>
      <c:when test="${not empty cake.image}">
        <img class="cake-img cake-img-lg" src="${pageContext.request.contextPath}/uploads/<c:out value='${cake.image}'/>" alt="<c:out value='${cake.cakeName}'/>">
      </c:when>
      <c:otherwise><div class="cake-img cake-img-lg cake-img-empty" style="font-size:6rem">&#127874;</div></c:otherwise>
    </c:choose>
  </div>
  <div class="col-md-6">
    <div class="text-muted"><spring:message code="common.code"/> <strong><c:out value="${cake.cakeCode}"/></strong> &middot; <c:out value="${cake.typeName}"/></div>
    <h1 class="h2"><c:out value="${cake.cakeName}"/></h1>
    <div class="price mb-2">$<fmt:formatNumber value="${cake.price}" pattern="#,##0.00"/></div>
    <c:choose>
      <c:when test="${cake.available}"><span class="badge badge-mint"><spring:message code="common.available"/></span></c:when>
      <c:otherwise><span class="badge badge-soldout"><spring:message code="common.soldout"/></span></c:otherwise>
    </c:choose>
    <p class="mt-3"><c:out value="${cake.description}"/></p>
    <table class="table table-sm">
      <tr><th><spring:message code="cake.size"/></th><td><c:out value="${cake.size}" default="-"/></td></tr>
      <tr><th><spring:message code="cake.ingredients"/></th><td><c:out value="${cake.ingredients}" default="-"/></td></tr>
      <tr><th><spring:message code="cake.allergens"/></th><td><c:out value="${cake.allergens}" default="-"/></td></tr>
      <tr><th><spring:message code="cake.makeTime"/></th><td><spring:message code="cake.makeTimeVal" arguments="${cake.makeHours}"/></td></tr>
      <tr><th><spring:message code="cake.keeps"/></th><td><spring:message code="cake.keepsVal" arguments="${cake.storageDays}"/></td></tr>
      <tr><th><spring:message code="cake.storage"/></th><td><c:out value="${cake.storageTip}" default="-"/></td></tr>
    </table>
    <c:choose>
      <c:when test="${cake.available}">
        <form class="d-flex gap-2" method="post" action="${pageContext.request.contextPath}/cart/add">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="cakeId" value="${cake.cakeId}">
          <input class="form-control" style="max-width:90px" type="number" name="quantity" min="1" max="20" value="1">
          <button class="btn btn-berry" type="submit"><spring:message code="common.addToCart"/></button>
        </form>
        <c:if test="${empty sessionScope.loginUser}"><div class="form-text"><spring:message code="cake.signinFirst"/></div></c:if>
      </c:when>
      <c:otherwise><button class="btn btn-secondary" disabled><spring:message code="common.soldout"/></button></c:otherwise>
    </c:choose>
  </div>
</div>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft p-4 mb-4">
  <h3 class="h5"><spring:message code="reviews.title"/>
    <c:if test="${commentCount > 0}">
      <span style="color:var(--caramel)">&#9733; <fmt:formatNumber value="${avgRating}" maxFractionDigits="1"/></span>
      <small class="text-muted">(<c:out value="${commentCount}"/>)</small>
    </c:if></h3>
  <c:if test="${canComment}">
    <form class="mb-4" method="post" action="${pageContext.request.contextPath}/comment/add">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <input type="hidden" name="cakeId" value="${cake.cakeId}">
      <div class="row g-2">
        <div class="col-md-2">
          <select class="form-select" name="rating" required>
            <option value="5">5 &#9733;</option><option value="4">4 &#9733;</option><option value="3">3 &#9733;</option>
            <option value="2">2 &#9733;</option><option value="1">1 &#9733;</option>
          </select></div>
        <div class="col-md-8"><input class="form-control" name="content" maxlength="1000" placeholder="<spring:message code='reviews.ph'/>" required></div>
        <div class="col-md-2"><button class="btn btn-berry w-100" type="submit"><spring:message code="reviews.post"/></button></div>
      </div>
    </form>
  </c:if>
  <c:if test="${not canComment and not empty sessionScope.loginUser}">
    <p class="text-muted small"><spring:message code="reviews.hint"/></p>
  </c:if>
  <c:forEach var="cm" items="${comments}">
    <div class="border-top py-2">
      <strong><c:out value="${cm.userName}"/></strong>
      <span style="color:var(--caramel)"><c:forEach begin="1" end="${cm.rating}">&#9733;</c:forEach></span>
      <small class="text-muted"><c:out value="${cm.createTimeText}"/></small>
      <div><c:out value="${cm.content}"/></div>
    </div>
  </c:forEach>
  <c:if test="${empty comments}"><p class="text-muted mb-0"><spring:message code="reviews.none"/></p></c:if>
</div>
<jsp:include page="../common/footer.jsp"/>
