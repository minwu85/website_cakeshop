<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.customDetail"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/order/custom">&larr; <spring:message code="custom.title"/></a></p>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft p-4 mb-4">
  <div class="d-flex justify-content-between align-items-center">
    <h2 class="h4 mb-0"><spring:message code="custom.request"/> <c:out value="${req.requestNo}"/></h2>
    <span class="badge cr-${fn:toLowerCase(req.status)}"><spring:message code="custom.status.${req.status}"/></span>
  </div>
  <hr>
  <div class="row">
    <div class="col-md-6">
      <p class="mb-1"><strong><spring:message code="custom.occasion"/>:</strong> <spring:message code="custom.occ.${req.occasion}"/></p>
      <p class="mb-1"><strong><spring:message code="custom.flavour"/>:</strong> <spring:message code="custom.fl.${req.flavour}"/></p>
      <p class="mb-1"><strong><spring:message code="custom.servings"/>:</strong> <c:out value="${req.servings}"/></p>
      <p class="mb-1"><strong><spring:message code="custom.when"/>:</strong> <c:out value="${req.neededTimeText}"/></p>
    </div>
    <div class="col-md-6">
      <c:if test="${not empty req.cakeMessage}"><p class="mb-1"><strong><spring:message code="custom.message"/>:</strong> &ldquo;<c:out value="${req.cakeMessage}"/>&rdquo;</p></c:if>
      <c:if test="${req.budget != null}"><p class="mb-1"><strong><spring:message code="custom.budget"/>:</strong> $<fmt:formatNumber value="${req.budget}" pattern="#,##0.00"/></p></c:if>
      <c:if test="${not empty req.notes}"><p class="mb-1"><strong><spring:message code="custom.notes"/>:</strong> <c:out value="${req.notes}"/></p></c:if>
    </div>
  </div>
</div>

<c:if test="${req.status == 'REQUESTED'}">
  <div class="alert alert-info"><spring:message code="custom.waiting"/></div>
</c:if>

<c:if test="${req.status == 'QUOTED'}">
  <div class="card card-soft p-4 mb-4 border-berry">
    <h3 class="h5"><spring:message code="custom.quoteReady"/></h3>
    <p class="display-6 price mb-2">$<fmt:formatNumber value="${req.quotePrice}" pattern="#,##0.00"/></p>
    <c:if test="${not empty req.shopNote}"><p class="mb-3"><strong><spring:message code="custom.shopNote"/>:</strong> <c:out value="${req.shopNote}"/></p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/order/custom/${req.requestId}/accept">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <div class="mb-3" role="radiogroup" aria-labelledby="how-label">
        <div class="form-label d-block" id="how-label"><spring:message code="confirm.how"/></div>
        <div class="form-check form-check-inline">
          <input class="form-check-input" type="radio" name="method" id="m1" value="PICKUP" checked>
          <label class="form-check-label" for="m1"><spring:message code="confirm.pickup"/></label></div>
        <div class="form-check form-check-inline">
          <input class="form-check-input" type="radio" name="method" id="m2" value="DELIVERY">
          <label class="form-check-label" for="m2"><spring:message code="confirm.delivery"/></label></div>
      </div>
      <div class="mb-3"><label class="form-label" for="addr"><spring:message code="confirm.address"/></label>
        <c:if test="${not empty addresses}">
          <select class="form-select mb-2" onchange="if (this.value) { document.getElementById('addr').value = this.value; }">
            <option value=""><spring:message code="confirm.pickSaved"/></option>
            <c:forEach var="a" items="${addresses}"><option value="<c:out value='${a.oneLine}'/>"><c:out value="${a.oneLine}"/></option></c:forEach>
          </select>
        </c:if>
        <input class="form-control" id="addr" name="address" maxlength="255" value="<c:out value='${address}'/>"></div>
      <p class="text-muted small"><spring:message code="custom.acceptHint"/></p>
      <button class="btn btn-berry" type="submit"><spring:message code="custom.accept"/></button>
    </form>
  </div>
</c:if>

<c:if test="${req.status == 'DECLINED'}">
  <div class="alert alert-berry"><strong><spring:message code="custom.declinedTitle"/></strong>
    <c:if test="${not empty req.shopNote}"><br><c:out value="${req.shopNote}"/></c:if></div>
</c:if>

<c:if test="${req.status == 'ACCEPTED' and req.orderId != null}">
  <a class="btn btn-berry" href="${pageContext.request.contextPath}/order/${req.orderId}"><spring:message code="custom.viewOrder"/></a>
</c:if>

<c:if test="${req.open}">
  <form class="d-inline" method="post" action="${pageContext.request.contextPath}/order/custom/${req.requestId}/cancel"
        onsubmit="return confirm('<spring:message code="custom.cancelConfirm" javaScriptEscape="true"/>');">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <button class="btn btn-outline-secondary mt-2" type="submit"><spring:message code="custom.cancel"/></button>
  </form>
</c:if>
<jsp:include page="../common/footer.jsp"/>
