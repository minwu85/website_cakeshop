<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.cakes"/></jsp:include>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="page-hero">
  <div class="container"><span class="eyebrow"><spring:message code="cakes.eyebrow"/></span><h1 class="display mt-2"><spring:message code="cakes.title"/></h1></div>
</div>

<jsp:include page="../common/flash.jsp"/>

<%-- occasion chips: keep the search text and the sort order --%>
<div class="chips" role="tablist">
  <a class="chip ${empty typeId ? 'active' : ''}" href="${ctx}/cakes?sort=${sort}${empty q ? '' : '&amp;q='}<c:out value='${q}'/>"><spring:message code="cakes.allTypes"/></a>
  <c:forEach var="t" items="${types}">
    <a class="chip ${t.typeId == typeId ? 'active' : ''}" href="${ctx}/cakes?typeId=${t.typeId}&amp;sort=${sort}${empty q ? '' : '&amp;q='}<c:out value='${q}'/>"><c:out value="${t.emoji}"/> <c:out value="${t.typeName}"/></a>
  </c:forEach>
</div>

<form class="toolbar" method="get" action="${ctx}/cakes">
  <c:if test="${not empty typeId}"><input type="hidden" name="typeId" value="${typeId}"></c:if>
  <div class="search-box"><input class="form-control" name="q" placeholder="<spring:message code='cakes.searchPh'/>" value="<c:out value='${q}'/>"></div>
  <div class="d-flex align-items-center gap-2">
    <label class="small text-muted mb-0" for="sort"><spring:message code="cakes.sort"/></label>
    <select class="form-select" id="sort" name="sort" onchange="this.form.submit()" style="width:auto">
      <option value="new" ${sort == 'new' ? 'selected' : ''}><spring:message code="sort.new"/></option>
      <option value="rating" ${sort == 'rating' ? 'selected' : ''}><spring:message code="sort.rating"/></option>
      <option value="priceAsc" ${sort == 'priceAsc' ? 'selected' : ''}><spring:message code="sort.priceAsc"/></option>
      <option value="priceDesc" ${sort == 'priceDesc' ? 'selected' : ''}><spring:message code="sort.priceDesc"/></option>
      <option value="name" ${sort == 'name' ? 'selected' : ''}><spring:message code="sort.name"/></option>
    </select>
    <button class="btn btn-berry" type="submit"><spring:message code="common.search"/></button>
  </div>
</form>

<c:choose>
  <c:when test="${empty cakes}"><div class="card-soft p-5 text-center"><div style="font-size:3rem">&#127856;</div><p class="text-muted mb-0"><spring:message code="cakes.none"/></p></div></c:when>
  <c:otherwise>
    <div class="row g-3 g-lg-4">
      <c:forEach var="item" items="${cakes}">
        <%-- page-scope variables are not visible in a jsp:include, so pass the cake as a request attribute --%>
        <c:set var="cake" value="${item}" scope="request"/>
        <div class="col-6 col-md-4 col-xl-3 reveal"><jsp:include page="../common/cake-card.jsp"/></div>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
