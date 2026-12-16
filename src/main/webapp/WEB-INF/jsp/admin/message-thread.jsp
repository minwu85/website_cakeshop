<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Conversation"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<p><a href="${pageContext.request.contextPath}/admin/messages">&larr; All messages</a></p>
<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
  <h2 class="h4 mb-0"><c:out value="${thread.subject}"/>
    <small class="text-muted">&middot; <c:out value="${thread.userName}"/>
      <c:if test="${not empty thread.orderNo}"> &middot; <a href="${pageContext.request.contextPath}/admin/orders/${thread.orderId}"><c:out value="${thread.orderNo}"/></a></c:if></small></h2>
  <div class="d-flex gap-2 align-items-center">
    <span class="badge ${thread.open ? 'cr-quoted' : 'cr-cancelled'}"><c:out value="${thread.status}"/></span>
    <form method="post" action="${pageContext.request.contextPath}/admin/messages/${thread.threadId}/${thread.open ? 'close' : 'reopen'}">
      <input type="hidden" name="_csrf" value="${csrfToken}">
      <button class="btn btn-sm btn-outline-secondary" type="submit">${thread.open ? 'Close conversation' : 'Reopen'}</button>
    </form>
  </div>
</div>
<div class="chat mb-4">
  <c:forEach var="m" items="${thread.messages}">
    <div class="bubble ${m.fromShop ? 'me' : 'shop'}">
      <div class="who">${m.fromShop ? 'Shop' : 'Customer'} &middot; <c:out value="${m.createTimeText}"/></div>
      <div class="text"><c:out value="${m.body}"/></div>
    </div>
  </c:forEach>
</div>
<c:if test="${thread.open}">
  <form class="card card-soft p-3 mb-5" method="post" action="${pageContext.request.contextPath}/admin/messages/${thread.threadId}/reply">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    <label class="form-label" for="body">Your reply</label>
    <textarea class="form-control mb-2" id="body" name="body" rows="3" required maxlength="1000"></textarea>
    <button class="btn btn-berry align-self-start" type="submit">Send reply</button>
  </form>
</c:if>
<jsp:include page="../common/footer.jsp"/>
