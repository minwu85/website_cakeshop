<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Custom request"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<p><a href="${pageContext.request.contextPath}/admin/custom">&larr; All custom requests</a></p>
<div class="card card-soft p-4 mb-4">
  <div class="d-flex justify-content-between align-items-center">
    <h2 class="h4 mb-0"><c:out value="${req.requestNo}"/></h2>
    <span class="badge cr-${fn:toLowerCase(req.status)}"><c:out value="${req.status}"/></span>
  </div>
  <hr>
  <div class="row">
    <div class="col-md-6">
      <p class="mb-1"><strong>Customer:</strong> <c:out value="${req.userName}"/></p>
      <p class="mb-1"><strong>Occasion:</strong> <c:out value="${req.occasion}"/></p>
      <p class="mb-1"><strong>Flavour:</strong> <c:out value="${req.flavour}"/></p>
      <p class="mb-1"><strong>Servings:</strong> <c:out value="${req.servings}"/></p>
      <p class="mb-1"><strong>Needed:</strong> <c:out value="${req.neededTimeText}"/></p>
    </div>
    <div class="col-md-6">
      <p class="mb-1"><strong>Writing on cake:</strong> <c:out value="${empty req.cakeMessage ? '-' : req.cakeMessage}"/></p>
      <p class="mb-1"><strong>Customer budget:</strong> <c:choose><c:when test="${req.budget != null}">$<fmt:formatNumber value="${req.budget}" pattern="#,##0.00"/></c:when><c:otherwise>-</c:otherwise></c:choose></p>
      <p class="mb-1"><strong>Notes:</strong> <c:out value="${empty req.notes ? '-' : req.notes}"/></p>
      <p class="mb-1"><strong>Sent:</strong> <c:out value="${req.createTimeText}"/></p>
      <c:if test="${req.orderId != null}"><p class="mb-1"><strong>Order:</strong> <a href="${pageContext.request.contextPath}/admin/orders/${req.orderId}">open order</a></p></c:if>
    </div>
  </div>
</div>

<c:if test="${req.open}">
  <div class="row g-4">
    <div class="col-lg-7">
      <form class="card card-soft p-4" method="post" action="${pageContext.request.contextPath}/admin/custom/${req.requestId}/quote">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <h3 class="h5">${req.quoted ? 'Change the quote' : 'Send a quote'}</h3>
        <div class="mb-3"><label class="form-label" for="price">Price ($)</label>
          <input class="form-control" id="price" name="price" inputmode="decimal" required maxlength="9"
                 value="<c:out value='${req.quotePrice}'/>"></div>
        <div class="mb-3"><label class="form-label" for="note">Note to the customer (design, what is included)</label>
          <textarea class="form-control" id="note" name="note" rows="3" maxlength="500"><c:out value="${req.shopNote}"/></textarea></div>
        <button class="btn btn-berry align-self-start" type="submit">${req.quoted ? 'Update quote' : 'Send quote'}</button>
      </form>
    </div>
    <div class="col-lg-5">
      <form class="card card-soft p-4" method="post" action="${pageContext.request.contextPath}/admin/custom/${req.requestId}/decline"
            onsubmit="return confirm('Decline this request?');">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <h3 class="h5">Decline</h3>
        <div class="mb-3"><label class="form-label" for="reason">Reason (the customer will see it)</label>
          <textarea class="form-control" id="reason" name="reason" rows="3" maxlength="500" required></textarea></div>
        <button class="btn btn-outline-danger align-self-start" type="submit">Decline request</button>
      </form>
    </div>
  </div>
</c:if>
<c:if test="${not req.open and not empty req.shopNote}">
  <p><strong>Shop note:</strong> <c:out value="${req.shopNote}"/></p>
  <c:if test="${req.quotePrice != null}"><p><strong>Quoted:</strong> $<fmt:formatNumber value="${req.quotePrice}" pattern="#,##0.00"/></p></c:if>
</c:if>
<jsp:include page="../common/footer.jsp"/>
