<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.messages"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/order/messages">&larr; <spring:message code="msg.title"/></a></p>
<jsp:include page="../common/flash.jsp"/>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h2 class="h4 mb-0"><c:out value="${thread.subject}"/>
    <c:if test="${not empty thread.orderNo}"><small class="text-muted">&middot; <a href="${pageContext.request.contextPath}/order/${thread.orderId}"><c:out value="${thread.orderNo}"/></a></small></c:if></h2>
  <span class="badge ${thread.open ? 'cr-quoted' : 'cr-cancelled'}"><spring:message code="${thread.open ? 'msg.status.open' : 'msg.status.closed'}"/></span>
</div>
<div class="chat mb-4">
  <c:forEach var="m" items="${thread.messages}">
    <div class="bubble ${m.fromShop ? 'shop' : 'me'}">
      <div class="who"><c:choose><c:when test="${m.fromShop}"><spring:message code="msg.fromShop"/></c:when><c:otherwise><spring:message code="msg.fromYou"/></c:otherwise></c:choose>
        &middot; <c:out value="${m.createTimeText}"/></div>
      <div class="text"><c:out value="${m.body}"/></div>
    </div>
  </c:forEach>
</div>
<c:choose>
  <c:when test="${thread.open}">
    <form class="card card-soft p-3 mb-5" method="post" action="${pageContext.request.contextPath}/order/messages/${thread.threadId}/reply">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <label class="form-label" for="body"><spring:message code="msg.reply"/></label>
      <textarea class="form-control mb-2" id="body" name="body" rows="3" required maxlength="1000"><c:out value="${draft}"/></textarea>
      <button class="btn btn-berry align-self-start" type="submit"><spring:message code="msg.send"/></button>
    </form>
  </c:when>
  <c:otherwise>
    <div class="alert alert-info"><spring:message code="msg.closedHint"/> <a href="${pageContext.request.contextPath}/order/messages"><spring:message code="msg.newTitle"/></a></div>
  </c:otherwise>
</c:choose>
<jsp:include page="../common/footer.jsp"/>
