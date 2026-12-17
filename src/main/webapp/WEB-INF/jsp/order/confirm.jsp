<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.confirm"/></jsp:include>
<h2 class="my-4"><spring:message code="confirm.title"/></h2>
<jsp:include page="../common/flash.jsp"/>
<div class="card card-soft p-3 mb-4 table-responsive">
  <table class="table mb-0">
    <thead><tr><th><spring:message code="common.code"/></th><th><spring:message code="common.cake"/></th><th><spring:message code="common.qty"/></th><th class="text-end"><spring:message code="common.subtotal"/></th></tr></thead>
    <tbody>
    <c:forEach var="i" items="${items}">
      <tr><td><c:out value="${i.cakeCode}"/></td><td><c:out value="${i.cakeName}"/></td><td><c:out value="${i.quantity}"/></td>
          <td class="text-end">$<fmt:formatNumber value="${i.subtotal}" pattern="#,##0.00"/></td></tr>
    </c:forEach>
    </tbody>
    <tfoot><tr><th colspan="3" class="text-end"><spring:message code="common.total"/></th>
      <th class="text-end price">$<fmt:formatNumber value="${total}" pattern="#,##0.00"/></th></tr></tfoot>
  </table>
</div>
<%-- coupon and points: a small GET form (nothing private in the address); the order form below carries the checked values --%>
<form class="card card-soft p-3 mb-3" method="get" action="${pageContext.request.contextPath}/order/confirm">
  <h3 class="h6 text-uppercase text-muted" style="letter-spacing:.08em"><spring:message code="disc.title"/></h3>
  <div class="row g-2 align-items-end">
    <div class="col-md-4"><label class="form-label small" for="coupon"><spring:message code="disc.coupon"/></label>
      <input class="form-control" id="coupon" name="coupon" maxlength="20" autocomplete="off" value="<c:out value='${couponInput}'/>"></div>
    <div class="col-md-4"><label class="form-label small" for="points"><spring:message code="disc.points"/></label>
      <input class="form-control" id="points" name="points" type="number" min="0" step="10" max="${maxPoints}" value="<c:out value='${pointsInput}'/>">
      <div class="form-text"><spring:message code="disc.pointsHint" arguments="${pointsBalance},${maxPoints}"/></div></div>
    <div class="col-md-2"><button class="btn btn-outline-secondary w-100" type="submit"><spring:message code="disc.apply"/></button></div>
  </div>
  <c:if test="${not empty discount and not discount.none}">
    <div class="mt-3 small">
      <c:if test="${discount.couponDiscount.signum() > 0}"><div class="d-flex justify-content-between"><span><spring:message code="disc.couponLine"/> <strong><c:out value="${discount.couponCode}"/></strong></span><span>&minus;$<fmt:formatNumber value="${discount.couponDiscount}" pattern="#,##0.00"/></span></div></c:if>
      <c:if test="${discount.pointsUsed > 0}"><div class="d-flex justify-content-between"><span><spring:message code="disc.pointsLine" arguments="${discount.pointsUsed}"/></span><span>&minus;$<fmt:formatNumber value="${discount.pointsDiscount}" pattern="#,##0.00"/></span></div></c:if>
      <div class="d-flex justify-content-between fw-bold border-top mt-1 pt-1"><span><spring:message code="disc.payable"/></span><span class="price">$<fmt:formatNumber value="${payable}" pattern="#,##0.00"/></span></div>
    </div>
  </c:if>
</form>
<form class="card card-soft p-4 mb-5" method="post" action="${pageContext.request.contextPath}/order/submit">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <input type="hidden" name="coupon" value="<c:out value='${discount.couponCode}'/>">
  <input type="hidden" name="points" value="${empty discount ? 0 : discount.pointsUsed}">
  <div class="mb-3" role="radiogroup" aria-labelledby="how-label">
    <div class="form-label d-block" id="how-label"><spring:message code="confirm.how"/></div>
    <div class="form-check form-check-inline">
      <input class="form-check-input" type="radio" name="method" id="m1" value="PICKUP" ${method == 'DELIVERY' ? '' : 'checked'}>
      <label class="form-check-label" for="m1"><spring:message code="confirm.pickup"/></label></div>
    <div class="form-check form-check-inline">
      <input class="form-check-input" type="radio" name="method" id="m2" value="DELIVERY" ${method == 'DELIVERY' ? 'checked' : ''}>
      <label class="form-check-label" for="m2"><spring:message code="confirm.delivery"/></label></div>
  </div>
  <div class="mb-3"><label class="form-label" for="addr"><spring:message code="confirm.address"/></label>
    <c:if test="${not empty addresses}">
      <select class="form-select mb-2" aria-label="<spring:message code='confirm.pickSaved' javaScriptEscape='false'/>" onchange="if (this.value) { document.getElementById('addr').value = this.value; }">
        <option value=""><spring:message code="confirm.pickSaved"/></option>
        <c:forEach var="a" items="${addresses}">
          <option value="<c:out value='${a.oneLine}'/>"><c:out value="${a.oneLine}"/></option>
        </c:forEach>
      </select>
    </c:if>
    <input class="form-control" id="addr" name="address" maxlength="255" value="<c:out value='${address}'/>">
    <div class="form-text"><a href="${pageContext.request.contextPath}/account/addresses"><spring:message code="confirm.manageAddresses"/></a></div></div>
  <div class="mb-3"><label class="form-label" for="f-requestedTime"><spring:message code="confirm.time"/></label>
    <input id="f-requestedTime" class="form-control" type="datetime-local" name="requestedTime" min="${earliest}" required
           value="<c:out value='${requestedTime}'/>">
    <div class="form-text"><spring:message code="confirm.earliest"/> <c:out value="${earliest}"/></div></div>
  <div class="mb-3"><label class="form-label" for="f-remark"><spring:message code="confirm.remark"/></label>
    <textarea id="f-remark" class="form-control" name="remark" rows="2" maxlength="500"><c:out value="${remark}"/></textarea></div>
  <p class="text-muted small"><spring:message code="confirm.payHint"/></p>
  <div class="d-flex gap-2">
    <button class="btn btn-berry" type="submit"><spring:message code="confirm.place"/></button>
    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/cart"><spring:message code="confirm.backCart"/></a>
  </div>
</form>
<jsp:include page="../common/footer.jsp"/>
