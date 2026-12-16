<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.messages"/></jsp:include>
<section class="page-head">
  <span class="eyebrow"><spring:message code="msg.eyebrow"/></span>
  <h1 class="h2 mb-1"><spring:message code="msg.title"/></h1>
  <p class="text-muted mb-0"><spring:message code="msg.intro"/></p>
</section>
<jsp:include page="../common/flash.jsp"/>
<div class="row g-4 mb-5">
  <div class="col-lg-7">
    <h2 class="h5"><spring:message code="msg.mine"/></h2>
    <c:choose>
      <c:when test="${empty threads}"><p class="text-muted"><spring:message code="msg.none"/></p></c:when>
      <c:otherwise>
        <div class="list-group">
          <c:forEach var="t" items="${threads}">
            <a class="list-group-item list-group-item-action d-flex justify-content-between align-items-center"
               href="${pageContext.request.contextPath}/order/messages/${t.threadId}">
              <span>
                <strong><c:out value="${t.subject}"/></strong>
                <c:if test="${t.unreadForCustomer}"><span class="badge bg-danger ms-1"><spring:message code="msg.new"/></span></c:if><br>
                <small class="text-muted"><c:out value="${t.lastTimeText}"/>
                  <c:if test="${not empty t.orderNo}"> &middot; <c:out value="${t.orderNo}"/></c:if></small>
              </span>
              <span class="badge ${t.open ? 'cr-quoted' : 'cr-cancelled'}"><spring:message code="${t.open ? 'msg.status.open' : 'msg.status.closed'}"/></span>
            </a>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
  <div class="col-lg-5">
    <form class="card card-soft p-4" method="post" action="${pageContext.request.contextPath}/order/messages">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <h2 class="h5"><spring:message code="msg.newTitle"/></h2>
      <div class="mb-3"><label class="form-label" for="subject"><spring:message code="msg.subject"/></label>
        <input class="form-control" id="subject" name="subject" required minlength="3" maxlength="80" value="<c:out value='${subject}'/>"></div>
      <c:if test="${not empty myOrders}">
        <div class="mb-3"><label class="form-label" for="orderId"><spring:message code="msg.aboutOrder"/></label>
          <select class="form-select" id="orderId" name="orderId">
            <option value=""><spring:message code="msg.noOrder"/></option>
            <c:forEach var="o" items="${myOrders}">
              <option value="${o.orderId}" ${o.orderId == orderId ? 'selected' : ''}><c:out value="${o.orderNo}"/></option>
            </c:forEach>
          </select></div>
      </c:if>
      <div class="mb-3"><label class="form-label" for="body"><spring:message code="msg.body"/></label>
        <textarea class="form-control" id="body" name="body" rows="5" required maxlength="1000"><c:out value="${body}"/></textarea></div>
      <button class="btn btn-berry align-self-start" type="submit"><spring:message code="msg.send"/></button>
    </form>
  </div>
</div>
<jsp:include page="../common/footer.jsp"/>
