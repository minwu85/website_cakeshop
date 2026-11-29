<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- expects request attributes: pageNo, totalPages, pagerBase (URL path + "?" + already-encoded filters) --%>
<c:if test="${totalPages > 1}">
  <nav class="d-flex justify-content-center align-items-center gap-3 my-4">
    <c:if test="${pageNo > 1}"><a class="btn btn-outline-secondary btn-sm" href="${pagerBase}page=${pageNo - 1}"><spring:message code="pager.prev"/></a></c:if>
    <span class="text-muted small"><spring:message code="pager.page" arguments="${pageNo},${totalPages}"/></span>
    <c:if test="${pageNo < totalPages}"><a class="btn btn-outline-secondary btn-sm" href="${pagerBase}page=${pageNo + 1}"><spring:message code="pager.next"/></a></c:if>
  </nav>
</c:if>
