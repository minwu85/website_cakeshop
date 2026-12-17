<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.account"/></jsp:include>
<jsp:include page="account-nav.jsp"/>
<c:set var="u" value="${sessionScope.loginUser}"/>
<div class="row g-4 mb-4">
  <div class="col-lg-4">
    <div class="card card-soft p-4 text-center h-100">
      <div class="avatar avatar-xl mx-auto mb-3">
        <c:choose>
          <c:when test="${not empty u.avatarUrl}"><img src="${pageContext.request.contextPath}${u.avatarUrl}" alt=""></c:when>
          <c:otherwise><c:out value="${u.initial}"/></c:otherwise>
        </c:choose>
      </div>
      <h2 class="h4 mb-0"><c:out value="${u.userName}"/></h2>
      <p class="text-muted small"><spring:message code="account.since"/> <fmt:formatDate value="${u.createTime}" pattern="yyyy-MM-dd"/></p>
      <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/account/avatar">
        <input type="hidden" name="_csrf" value="${csrfToken}">
        <input class="form-control form-control-sm mb-2" type="file" name="avatar" accept="image/png,image/jpeg,image/gif,image/webp" required
               aria-label="<spring:message code='account.avatar'/>">
        <button class="btn btn-berry btn-sm w-100" type="submit"><spring:message code="account.avatarUpload"/></button>
        <div class="form-text"><spring:message code="account.avatarHint"/></div>
      </form>
      <c:if test="${not empty u.avatarUrl}">
        <form class="mt-2" method="post" action="${pageContext.request.contextPath}/account/avatar/remove">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <button class="btn btn-link btn-sm text-muted" type="submit"><spring:message code="account.avatarRemove"/></button>
        </form>
      </c:if>
    </div>
  </div>
  <div class="col-lg-8">
    <div class="row g-3">
      <div class="col-6 col-md-4"><a class="text-decoration-none" href="${pageContext.request.contextPath}/order/list"><div class="kpi"><span class="ico">&#128230;</span><div class="label"><spring:message code="account.kpi.orders"/></div><div class="value"><c:out value="${ov.orders}"/></div></div></a></div>
      <div class="col-6 col-md-4"><div class="kpi"><span class="ico">&#128176;</span><div class="label"><spring:message code="account.kpi.spent"/></div><div class="value">$<fmt:formatNumber value="${ov.spent}" pattern="#,##0"/></div></div></div>
      <div class="col-6 col-md-4"><a class="text-decoration-none" href="${pageContext.request.contextPath}/account/favourites"><div class="kpi"><span class="ico">&#9829;</span><div class="label"><spring:message code="account.kpi.favs"/></div><div class="value"><c:out value="${ov.favourites}"/></div></div></a></div>
      <div class="col-6 col-md-4"><a class="text-decoration-none" href="${pageContext.request.contextPath}/account/points"><div class="kpi"><span class="ico">&#11088;</span><div class="label"><spring:message code="account.kpi.points"/></div><div class="value"><c:out value="${ov.points}"/></div></div></a></div>
      <div class="col-6 col-md-4"><a class="text-decoration-none" href="${pageContext.request.contextPath}/order/custom"><div class="kpi"><span class="ico">&#127856;</span><div class="label"><spring:message code="account.kpi.custom"/></div><div class="value"><c:out value="${ov.openCustom}"/></div></div></a></div>
      <div class="col-6 col-md-4"><a class="text-decoration-none" href="${pageContext.request.contextPath}/order/messages"><div class="kpi ${ov.unreadMessages > 0 ? 'warn' : ''}"><span class="ico">&#128172;</span><div class="label"><spring:message code="account.kpi.messages"/></div><div class="value"><c:out value="${ov.unreadMessages}"/></div></div></a></div>
    </div>
    <div class="card card-soft p-3 mt-3">
      <div class="d-flex justify-content-between align-items-center mb-2">
        <h3 class="h6 text-uppercase text-muted mb-0" style="letter-spacing:.08em"><spring:message code="account.recent"/></h3>
        <a href="${pageContext.request.contextPath}/order/list"><spring:message code="account.all"/></a></div>
      <c:choose>
        <c:when test="${empty ov.recentOrders}"><p class="text-muted mb-0"><spring:message code="orders.none"/> <a href="${pageContext.request.contextPath}/cakes"><spring:message code="nav.cakes"/></a></p></c:when>
        <c:otherwise>
          <c:forEach var="o" items="${ov.recentOrders}">
            <div class="d-flex justify-content-between align-items-center border-bottom py-2">
              <a href="${pageContext.request.contextPath}/order/${o.orderId}"><c:out value="${o.orderNo}"/></a>
              <span>$<fmt:formatNumber value="${o.totalPrice}" pattern="#,##0.00"/></span>
              <span class="badge st-${fn:toLowerCase(o.orderStatus)}"><spring:message code="status.${o.orderStatus}"/></span>
            </div>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
<jsp:include page="../common/footer.jsp"/>
