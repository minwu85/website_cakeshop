<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.addresses"/></jsp:include>
<jsp:include page="account-nav.jsp"/>
<h2 class="h4 mb-3"><spring:message code="address.title"/></h2>
<c:forEach var="a" items="${addresses}">
  <div class="card card-soft p-3 mb-3">
    <form method="post" action="${pageContext.request.contextPath}/account/addresses/${a.addressId}">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <div class="row g-2">
        <div class="col-md-3"><input class="form-control" name="receiver" value="<c:out value='${a.receiver}'/>" required maxlength="50"
                                     placeholder="<spring:message code='address.receiver'/>"></div>
        <div class="col-md-3"><input class="form-control" name="phone" value="<c:out value='${a.phone}'/>" required maxlength="20"
                                     placeholder="<spring:message code='address.phone'/>"></div>
        <div class="col-md-6"><input class="form-control" name="detail" value="<c:out value='${a.detail}'/>" required minlength="5" maxlength="180"
                                     placeholder="<spring:message code='address.detail'/>"></div>
      </div>
      <div class="d-flex flex-wrap gap-2 align-items-center mt-2">
        <button class="btn btn-sm btn-outline-secondary" type="submit"><spring:message code="address.save"/></button>
        <c:if test="${a.defaultAddress}"><span class="badge badge-mint"><spring:message code="address.default"/></span></c:if>
        <button class="btn btn-sm btn-outline-secondary" type="submit" formnovalidate
                formaction="${pageContext.request.contextPath}/account/addresses/${a.addressId}/default"
                ${a.defaultAddress ? 'hidden' : ''}><spring:message code="address.setDefault"/></button>
        <button class="btn btn-sm btn-outline-danger ms-auto" type="submit" formnovalidate
                formaction="${pageContext.request.contextPath}/account/addresses/${a.addressId}/delete"
                onclick="return confirm('<spring:message code="address.deleteConfirm" javaScriptEscape="true"/>')"><spring:message code="address.delete"/></button>
      </div>
    </form>
  </div>
</c:forEach>
<c:if test="${empty addresses}"><p class="text-muted"><spring:message code="address.none"/></p></c:if>

<c:if test="${fn:length(addresses) < maxAddresses}">
  <div class="card card-soft p-3 mb-5">
    <h3 class="h6"><spring:message code="address.add"/></h3>
    <form method="post" action="${pageContext.request.contextPath}/account/addresses">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <div class="row g-2">
        <div class="col-md-3"><input class="form-control" name="receiver" required maxlength="50" placeholder="<spring:message code='address.receiver'/>"></div>
        <div class="col-md-3"><input class="form-control" name="phone" required maxlength="20" placeholder="<spring:message code='address.phone'/>"></div>
        <div class="col-md-6"><input class="form-control" name="detail" required minlength="5" maxlength="180" placeholder="<spring:message code='address.detail'/>"></div>
      </div>
      <div class="form-check mt-2">
        <input class="form-check-input" type="checkbox" name="makeDefault" value="true" id="mkdef">
        <label class="form-check-label" for="mkdef"><spring:message code="address.makeDefault"/></label>
      </div>
      <button class="btn btn-berry mt-2" type="submit"><spring:message code="address.add"/></button>
    </form>
  </div>
</c:if>
<c:if test="${fn:length(addresses) >= maxAddresses}">
  <p class="text-muted"><spring:message code="address.limitHint" arguments="${maxAddresses}"/></p>
</c:if>
<jsp:include page="../common/footer.jsp"/>
