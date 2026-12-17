<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.cake"/></jsp:include>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<nav class="mt-3 small" aria-label="breadcrumb">
  <a href="${ctx}/">&#127968;</a> &rsaquo; <a href="${ctx}/cakes"><spring:message code="nav.cakes"/></a> &rsaquo;
  <a href="${ctx}/cakes?typeId=${cake.typeId}"><c:out value="${cake.typeName}"/></a>
</nav>

<div class="row g-4 g-lg-5 mt-1 mb-4">
  <div class="col-md-6">
    <div class="detail-img">
      <c:choose>
        <c:when test="${not empty cake.imageUrl}"><img data-fallback src="${ctx}${cake.imageUrl}" alt="<c:out value='${cake.cakeName}'/>"></c:when>
        <c:otherwise><div class="cake-img cake-img-empty" style="font-size:6rem">&#127874;</div></c:otherwise>
      </c:choose>
    </div>
  </div>
  <div class="col-md-6">
    <div class="mb-1">
      <c:if test="${not empty cake.tag}"><span class="ptag ${cake.tag}" style="position:static"><spring:message code="tag.${cake.tag}"/></span></c:if>
      <span class="ptype ms-1"><c:out value="${cake.typeName}"/> &middot; <c:out value="${cake.cakeCode}"/></span>
    </div>
    <h1 class="display h2 mb-2"><c:out value="${cake.cakeName}"/></h1>
    <div class="pmeta mb-2">
      <c:choose>
        <c:when test="${commentCount > 0}"><span class="stars">&#9733;&#9733;&#9733;&#9733;&#9733;</span> <strong><fmt:formatNumber value="${avgRating}" maxFractionDigits="1"/></strong> <a href="#reviews">(<c:out value="${commentCount}"/> <spring:message code="reviews.title"/>)</a></c:when>
        <c:otherwise><a href="#reviews"><spring:message code="card.noReviews"/></a></c:otherwise>
      </c:choose>
    </div>
    <div class="price detail-price mb-2">$<fmt:formatNumber value="${cake.price}" pattern="#,##0.00"/></div>
    <p><c:out value="${cake.description}"/></p>

    <div class="facts">
      <div class="fact"><div class="k"><spring:message code="cake.size"/></div><div class="v"><c:out value="${cake.size}" default="-"/></div></div>
      <div class="fact"><div class="k"><spring:message code="cake.makeTime"/></div><div class="v"><spring:message code="cake.hoursShort" arguments="${cake.makeHours}"/></div></div>
      <div class="fact"><div class="k"><spring:message code="cake.keeps"/></div><div class="v"><spring:message code="cake.keepsVal" arguments="${cake.storageDays}"/></div></div>
      <div class="fact"><div class="k"><spring:message code="detail.status"/></div><div class="v">
        <c:choose><c:when test="${cake.available}"><span style="color:#2f8f66">&#9679; <spring:message code="common.available"/></span></c:when><c:otherwise><span style="color:var(--danger)">&#9679; <spring:message code="common.soldout"/></span></c:otherwise></c:choose></div></div>
    </div>

    <div class="mb-2 d-flex align-items-center gap-2"><span class="fav-wrap"><jsp:include page="../common/fav-heart.jsp"/></span><small class="text-muted"><spring:message code="fav.hint"/></small></div>
    <c:choose>
      <c:when test="${cake.available}">
        <form class="d-flex flex-wrap gap-2 align-items-center" method="post" action="${ctx}/cart/add">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="cakeId" value="${cake.cakeId}">
          <div class="qty" data-qty>
            <button class="btn btn-sm" type="button" data-step="-1" aria-label="-">&minus;</button>
            <input type="number" name="quantity" min="1" max="20" value="1" aria-label="<spring:message code='common.qty'/>">
            <button class="btn btn-sm" type="button" data-step="1" aria-label="+">+</button>
          </div>
          <button class="btn btn-berry btn-lg-x" type="submit">&#128722; <spring:message code="common.addToCart"/></button>
        </form>
        <c:if test="${empty sessionScope.loginUser}"><div class="form-text"><spring:message code="cake.signinFirst"/></div></c:if>
      </c:when>
      <c:otherwise><button class="btn btn-secondary btn-lg-x" disabled><spring:message code="common.soldout"/></button></c:otherwise>
    </c:choose>

    <div class="mt-4">
      <details class="more" open><summary><spring:message code="cake.ingredients"/></summary><c:out value="${cake.ingredients}" default="-"/></details>
      <details class="more"><summary><spring:message code="cake.allergens"/></summary><c:out value="${cake.allergens}" default="-"/></details>
      <details class="more"><summary><spring:message code="cake.storage"/></summary><c:out value="${cake.storageTip}" default="-"/></details>
    </div>
  </div>
</div>

<jsp:include page="../common/flash.jsp"/>
<div class="card-soft p-4 mb-4" id="reviews">
  <h2 class="h4 display"><spring:message code="reviews.title"/></h2>
  <c:if test="${breakdown.total > 0}">
    <div class="rating-box mb-4">
      <div class="rating-big">
        <div class="num"><fmt:formatNumber value="${breakdown.average}" minFractionDigits="1" maxFractionDigits="1"/></div>
        <div class="stars"><c:forEach begin="1" end="${breakdown.rounded}">&#9733;</c:forEach></div>
        <small class="text-muted"><spring:message code="reviews.basedOn" arguments="${breakdown.total}"/></small>
      </div>
      <div class="rating-bars">
        <c:forEach var="row" items="${breakdown.rows}">
          <div class="rrow"><span class="lbl"><c:out value="${row.stars}"/> &#9733;</span>
            <span class="track"><span class="fill" style="width:${row.percent}%"></span></span>
            <span class="cnt"><c:out value="${row.count}"/></span></div>
        </c:forEach>
      </div>
    </div>
  </c:if>
  <c:if test="${canComment}">
    <form class="mb-4" method="post" action="${ctx}/comment/add">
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
    <div class="border-top py-3">
      <strong><c:out value="${cm.userName}"/></strong>
      <span class="stars"><c:forEach begin="1" end="${cm.rating}">&#9733;</c:forEach></span>
      <small class="text-muted"><c:out value="${cm.createTimeText}"/></small>
      <div><c:out value="${cm.content}"/></div>
      <c:if test="${cm.hasReply}"><div class="shop-reply mt-2"><strong><spring:message code="reviews.shopReply"/></strong> <small class="text-muted"><c:out value="${cm.replyTimeText}"/></small><br><c:out value="${cm.replyText}"/></div></c:if>
    </div>
  </c:forEach>
  <c:if test="${empty comments}"><p class="text-muted mb-0"><spring:message code="reviews.none"/></p></c:if>
</div>

<c:if test="${not empty related}">
<section class="section">
  <div class="section-head"><div><h2 class="display"><spring:message code="detail.related"/></h2></div></div>
  <div class="row g-3 g-lg-4">
    <c:forEach var="item" items="${related}">
      <c:set var="cake" value="${item}" scope="request"/>
      <div class="col-6 col-lg-3"><jsp:include page="../common/cake-card.jsp"/></div>
    </c:forEach>
  </div>
</section>
</c:if>
<jsp:include page="../common/footer.jsp"/>
