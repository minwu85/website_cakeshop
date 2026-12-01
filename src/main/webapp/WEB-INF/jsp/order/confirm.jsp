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
<form class="card card-soft p-4 mb-5" method="post" action="${pageContext.request.contextPath}/order/submit">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <div class="mb-3">
    <label class="form-label d-block"><spring:message code="confirm.how"/></label>
    <div class="form-check form-check-inline">
      <input class="form-check-input" type="radio" name="method" id="m1" value="PICKUP" ${method == 'DELIVERY' ? '' : 'checked'}>
      <label class="form-check-label" for="m1"><spring:message code="confirm.pickup"/></label></div>
    <div class="form-check form-check-inline">
      <input class="form-check-input" type="radio" name="method" id="m2" value="DELIVERY" ${method == 'DELIVERY' ? 'checked' : ''}>
      <label class="form-check-label" for="m2"><spring:message code="confirm.delivery"/></label></div>
  </div>
  <div class="mb-3"><label class="form-label"><spring:message code="confirm.address"/></label>
    <c:if test="${not empty addresses}">
      <select class="form-select mb-2" onchange="if (this.value) { document.getElementById('addr').value = this.value; }">
        <option value=""><spring:message code="confirm.pickSaved"/></option>
        <c:forEach var="a" items="${addresses}">
          <option value="<c:out value='${a.oneLine}'/>"><c:out value="${a.oneLine}"/></option>
        </c:forEach>
      </select>
    </c:if>
    <input class="form-control" id="addr" name="address" maxlength="255" value="<c:out value='${address}'/>">
    <div class="form-text"><a href="${pageContext.request.contextPath}/account/addresses"><spring:message code="confirm.manageAddresses"/></a></div></div>
  <div class="mb-3"><label class="form-label"><spring:message code="confirm.time"/></label>
    <input class="form-control" type="datetime-local" name="requestedTime" min="${earliest}" required
           value="<c:out value='${requestedTime}'/>">
    <div class="form-text"><spring:message code="confirm.earliest"/> <c:out value="${earliest}"/></div></div>
  <div class="mb-3"><label class="form-label"><spring:message code="confirm.remark"/></label>
    <textarea class="form-control" name="remark" rows="2" maxlength="500"><c:out value="${remark}"/></textarea></div>
  <p class="text-muted small"><spring:message code="confirm.payHint"/></p>
  <div class="d-flex gap-2">
    <button class="btn btn-berry" type="submit"><spring:message code="confirm.place"/></button>
    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/cart"><spring:message code="confirm.backCart"/></a>
  </div>
</form>
<jsp:include page="../common/footer.jsp"/>
