<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.team"/></jsp:include>
<h2 class="my-4"><spring:message code="team.title"/></h2>
<div class="row g-4 mb-5">
  <c:forEach var="m" items="${members}">
    <div class="col-6 col-md-3">
      <div class="card card-soft h-100 text-center">
        <c:choose>
          <c:when test="${not empty m.photo}">
            <img class="cake-img" src="${pageContext.request.contextPath}/uploads/<c:out value='${m.photo}'/>" alt="<c:out value='${m.name}'/>">
          </c:when>
          <c:otherwise><div class="cake-img cake-img-empty">&#128104;&#8205;&#127859;</div></c:otherwise>
        </c:choose>
        <div class="p-3">
          <h3 class="h6 mb-0"><c:out value="${m.name}"/></h3>
          <div class="text-muted small"><c:out value="${m.role}"/></div>
          <div class="small mt-2"><c:out value="${m.bio}"/></div>
        </div>
      </div>
    </div>
  </c:forEach>
  <c:if test="${empty members}"><p class="text-muted"><spring:message code="team.none"/></p></c:if>
</div>
<h2 class="h4 mb-3"><spring:message code="team.stories"/></h2>
<c:forEach var="p" items="${posts}">
  <div class="card card-soft p-3 mb-3">
    <h3 class="h5 mb-1"><a href="${pageContext.request.contextPath}/blog/${p.blogId}"><c:out value="${p.title}"/></a></h3>
    <div class="text-muted small mb-2"><c:out value="${p.createTimeText}"/></div>
    <div><c:out value="${p.summary}"/></div>
  </div>
</c:forEach>
<c:if test="${empty posts}"><p class="text-muted"><spring:message code="team.noStories"/></p></c:if>
<jsp:include page="../common/footer.jsp"/>
