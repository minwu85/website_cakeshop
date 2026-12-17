<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="common/header.jsp"><jsp:param name="titleKey" value="title.home"/></jsp:include>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<div class="container"><jsp:include page="common/flash.jsp"/></div>

<%-- 1. hero: the cake picture leads --%>
<section class="hero2">
  <div class="container">
    <div class="row align-items-center g-4">
      <div class="col-lg-6">
        <span class="eyebrow"><spring:message code="home.hero.eyebrow"/></span>
        <h1 class="display"><spring:message code="home.hero.title.a"/> <em><spring:message code="home.hero.title.b"/></em></h1>
        <p class="lead"><spring:message code="home.hero.lead"/></p>
        <div class="d-flex flex-wrap gap-2 mt-3">
          <a class="btn btn-berry btn-lg-x" href="${ctx}/cakes"><spring:message code="home.hero.cta1"/></a>
          <a class="btn btn-ghost btn-lg-x" href="#occasions"><spring:message code="home.hero.cta2"/></a>
        </div>
        <div class="hero-points">
          <span><spring:message code="home.hero.p1"/></span><span><spring:message code="home.hero.p2"/></span><span><spring:message code="home.hero.p3"/></span>
        </div>
      </div>
      <div class="col-lg-6">
        <div class="hero-art">
          <img class="plate-img" src="${ctx}/images/cakes/hero.svg" alt="<spring:message code='home.hero.alt'/>">
          <span class="float-badge one">&#10024; <spring:message code="home.badge.one"/></span>
          <span class="float-badge two">&#9200; <spring:message code="home.badge.two"/></span>
        </div>
      </div>
    </div>
  </div>
</section>

<%-- 2. shop by occasion --%>
<section class="section" id="occasions">
  <div class="section-head reveal">
    <div><div class="kicker"><spring:message code="home.occasions.kicker"/></div><h2 class="display"><spring:message code="home.occasions.title"/></h2></div>
  </div>
  <div class="occasion-grid">
    <c:forEach var="t" items="${types}">
      <a class="occasion-tile reveal" href="${ctx}/cakes?typeId=${t.typeId}">
        <span class="emoji"><c:out value="${t.emoji}"/></span>
        <strong><c:out value="${t.typeName}"/></strong>
      </a>
    </c:forEach>
  </div>
</section>

<%-- 3. bestsellers --%>
<c:if test="${not empty bestsellers}">
<section class="section">
  <div class="section-head reveal">
    <div><div class="kicker"><spring:message code="home.best.kicker"/></div><h2 class="display"><spring:message code="home.best.title"/></h2></div>
    <a class="link-arrow" href="${ctx}/cakes"><spring:message code="home.viewAll"/></a>
  </div>
  <div class="row g-3 g-lg-4">
    <c:forEach var="item" items="${bestsellers}">
      <c:set var="cake" value="${item}" scope="request"/>
      <div class="col-6 col-lg-3 reveal"><jsp:include page="common/cake-card.jsp"/></div>
    </c:forEach>
  </div>
</section>
</c:if>

<%-- 4. how it works --%>
<section class="section">
  <div class="section-head reveal"><div><div class="kicker"><spring:message code="home.how.kicker"/></div><h2 class="display"><spring:message code="home.how.title"/></h2></div></div>
  <div class="row g-3">
    <div class="col-md-4 reveal"><div class="step"><span class="num">1</span><h3 class="h5"><spring:message code="home.how.s1"/></h3><p class="text-muted"><spring:message code="home.how.s1t"/></p></div></div>
    <div class="col-md-4 reveal"><div class="step"><span class="num">2</span><h3 class="h5"><spring:message code="home.how.s2"/></h3><p class="text-muted"><spring:message code="home.how.s2t"/></p></div></div>
    <div class="col-md-4 reveal"><div class="step"><span class="num">3</span><h3 class="h5"><spring:message code="home.how.s3"/></h3><p class="text-muted"><spring:message code="home.how.s3t"/></p></div></div>
  </div>
</section>

<%-- 5. new arrivals --%>
<c:if test="${not empty latest}">
<section class="section">
  <div class="section-head reveal">
    <div><div class="kicker"><spring:message code="home.new.kicker"/></div><h2 class="display"><spring:message code="home.new.title"/></h2></div>
    <a class="link-arrow" href="${ctx}/cakes"><spring:message code="home.viewAll"/></a>
  </div>
  <div class="row g-3 g-lg-4">
    <c:forEach var="item" items="${latest}">
      <c:set var="cake" value="${item}" scope="request"/>
      <div class="col-6 col-lg-3 reveal"><jsp:include page="common/cake-card.jsp"/></div>
    </c:forEach>
  </div>
</section>
</c:if>

<%-- 6. call to action --%>
<div class="cta-band reveal">
  <h2 class="display"><spring:message code="home.cta.title"/></h2>
  <p><spring:message code="home.cta.text"/></p>
  <a class="btn btn-berry btn-lg-x" href="${ctx}/cakes"><spring:message code="home.cta.button"/></a>
</div>

<%-- 7. seasonal --%>
<c:if test="${not empty seasonal}">
<section class="section">
  <div class="section-head reveal">
    <div><div class="kicker"><spring:message code="home.seasonal.kicker"/></div><h2 class="display"><spring:message code="home.seasonal.title"/></h2></div>
  </div>
  <div class="row g-3 g-lg-4">
    <c:forEach var="item" items="${seasonal}">
      <c:set var="cake" value="${item}" scope="request"/>
      <div class="col-6 col-lg-3 reveal"><jsp:include page="common/cake-card.jsp"/></div>
    </c:forEach>
  </div>
</section>
</c:if>

<%-- 7b. custom cake call to action --%>
<section class="section">
  <div class="cta-band reveal">
    <div><h2 class="display mb-1"><spring:message code="home.custom.title"/></h2><p class="mb-0"><spring:message code="home.custom.text"/></p></div>
    <a class="btn btn-light btn-lg" href="${ctx}/order/custom"><spring:message code="home.custom.cta"/></a>
  </div>
</section>

<%-- 8. why us --%>
<section class="section">
  <div class="section-head reveal"><div><h2 class="display"><spring:message code="home.why.title"/></h2></div></div>
  <div class="row g-3">
    <div class="col-md-4 reveal"><div class="feature"><div class="ico">&#127850;</div><h3><spring:message code="home.why.f1"/></h3><p class="mb-0 text-muted"><spring:message code="home.why.f1t"/></p></div></div>
    <div class="col-md-4 reveal"><div class="feature"><div class="ico">&#127806;</div><h3><spring:message code="home.why.f2"/></h3><p class="mb-0 text-muted"><spring:message code="home.why.f2t"/></p></div></div>
    <div class="col-md-4 reveal"><div class="feature"><div class="ico">&#127991;</div><h3><spring:message code="home.why.f3"/></h3><p class="mb-0 text-muted"><spring:message code="home.why.f3t"/></p></div></div>
  </div>
</section>

<%-- 9. real reviews (only shown when customers have written some) --%>
<c:if test="${not empty reviews}">
<section class="section">
  <div class="section-head reveal"><div><h2 class="display"><spring:message code="home.reviews.title"/></h2></div></div>
  <div class="row g-3">
    <c:forEach var="r" items="${reviews}">
      <div class="col-md-4 reveal"><div class="review-card">
        <div class="stars mb-1"><c:forEach begin="1" end="${r.rating}">&#9733;</c:forEach></div>
        <p class="mb-2">&ldquo;<c:out value="${r.content}"/>&rdquo;</p>
        <div class="small text-muted"><strong><c:out value="${r.userName}"/></strong> &middot; <a href="${ctx}/cakes/${r.cakeId}"><c:out value="${r.cakeName}"/></a></div>
      </div></div>
    </c:forEach>
  </div>
</section>
</c:if>
<jsp:include page="common/footer.jsp"/>
