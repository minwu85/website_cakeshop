<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.custom"/></jsp:include>
<section class="page-head">
  <span class="eyebrow"><spring:message code="custom.eyebrow"/></span>
  <h1 class="h2 mb-1"><spring:message code="custom.title"/></h1>
  <p class="text-muted mb-0"><spring:message code="custom.intro"/></p>
</section>
<jsp:include page="../common/flash.jsp"/>
<div class="row g-4 mb-5">
  <div class="col-lg-7">
    <form class="card card-soft p-4" method="post" action="${pageContext.request.contextPath}/order/custom">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label" for="occasion"><spring:message code="custom.occasion"/></label>
          <select class="form-select" id="occasion" name="occasion">
            <c:forEach var="o" items="${occasions}">
              <option value="${o}" ${o == occasion ? 'selected' : ''}><spring:message code="custom.occ.${o}"/></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-md-6">
          <label class="form-label" for="flavour"><spring:message code="custom.flavour"/></label>
          <select class="form-select" id="flavour" name="flavour">
            <c:forEach var="f" items="${flavours}">
              <option value="${f}" ${f == flavour ? 'selected' : ''}><spring:message code="custom.fl.${f}"/></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-md-6">
          <label class="form-label" for="servings"><spring:message code="custom.servings"/></label>
          <input class="form-control" id="servings" type="number" name="servings" min="2" max="60" required
                 value="<c:out value='${servings}'/>">
          <div class="form-text"><spring:message code="custom.servingsHint"/></div>
        </div>
        <div class="col-md-6">
          <label class="form-label" for="neededTime"><spring:message code="custom.when"/></label>
          <input class="form-control" id="neededTime" type="datetime-local" name="neededTime" min="${earliest}" required
                 value="<c:out value='${neededTime}'/>">
          <div class="form-text"><spring:message code="custom.whenHint" arguments="${minNotice}"/></div>
        </div>
        <div class="col-12">
          <label class="form-label" for="cakeMessage"><spring:message code="custom.message"/></label>
          <input class="form-control" id="cakeMessage" name="cakeMessage" maxlength="40" value="<c:out value='${cakeMessage}'/>">
          <div class="form-text"><spring:message code="custom.messageHint"/></div>
        </div>
        <div class="col-md-6">
          <label class="form-label" for="budget"><spring:message code="custom.budget"/></label>
          <div class="input-group"><span class="input-group-text">$</span>
            <input class="form-control" id="budget" name="budget" inputmode="decimal" maxlength="9" value="<c:out value='${budget}'/>"></div>
          <div class="form-text"><spring:message code="custom.budgetHint"/></div>
        </div>
        <div class="col-12">
          <label class="form-label" for="notes"><spring:message code="custom.notes"/></label>
          <textarea class="form-control" id="notes" name="notes" rows="3" maxlength="500"><c:out value="${notes}"/></textarea>
        </div>
      </div>
      <button class="btn btn-berry mt-4 align-self-start" type="submit"><spring:message code="custom.submit"/></button>
    </form>
  </div>
  <div class="col-lg-5">
    <div class="card card-soft p-4 mb-3">
      <h2 class="h5"><spring:message code="custom.how"/></h2>
      <ol class="mb-0 ps-3 small">
        <li class="mb-1"><spring:message code="custom.step1"/></li>
        <li class="mb-1"><spring:message code="custom.step2"/></li>
        <li class="mb-1"><spring:message code="custom.step3"/></li>
        <li><spring:message code="custom.step4"/></li>
      </ol>
    </div>
    <h2 class="h5"><spring:message code="custom.mine"/></h2>
    <c:choose>
      <c:when test="${empty requests}"><p class="text-muted"><spring:message code="custom.none"/></p></c:when>
      <c:otherwise>
        <div class="list-group">
          <c:forEach var="r" items="${requests}">
            <a class="list-group-item list-group-item-action d-flex justify-content-between align-items-center"
               href="${pageContext.request.contextPath}/order/custom/${r.requestId}">
              <span><strong><c:out value="${r.requestNo}"/></strong><br>
                <small class="text-muted"><spring:message code="custom.occ.${r.occasion}"/> &middot; <c:out value="${r.neededTimeText}"/></small></span>
              <span class="badge cr-${fn:toLowerCase(r.status)}"><spring:message code="custom.status.${r.status}"/></span>
            </a>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<jsp:include page="../common/footer.jsp"/>
