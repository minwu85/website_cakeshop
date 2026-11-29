<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.cakes"/></jsp:include>
<h2 class="my-4"><spring:message code="cakes.title"/></h2>
<form class="row g-2 mb-4" method="get" action="${pageContext.request.contextPath}/cakes">
  <div class="col-md-4">
    <select class="form-select" name="typeId" onchange="this.form.submit()">
      <option value=""><spring:message code="cakes.allTypes"/></option>
      <c:forEach var="t" items="${types}">
        <option value="${t.typeId}" ${t.typeId == typeId ? 'selected' : ''}><c:out value="${t.typeName}"/></option>
      </c:forEach>
    </select>
  </div>
  <div class="col-md-5"><input class="form-control" name="q" placeholder="<spring:message code='cakes.searchPh'/>" value="<c:out value='${q}'/>"></div>
  <div class="col-md-3"><button class="btn btn-berry w-100" type="submit"><spring:message code="common.search"/></button></div>
</form>
<c:choose>
  <c:when test="${empty cakes}"><p class="text-muted"><spring:message code="cakes.none"/></p></c:when>
  <c:otherwise>
    <div class="row g-4">
      <c:forEach var="item" items="${cakes}">
        <%-- page-scope variables are not visible in a jsp:include, so pass the cake as a request attribute --%>
        <c:set var="cake" value="${item}" scope="request"/>
        <div class="col-6 col-md-4 col-lg-3"><jsp:include page="../common/cake-card.jsp"/></div>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
