<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Cake types"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<h2 class="mb-3">Cake types</h2>
<form class="card card-soft p-3 mb-4 row g-2 flex-row" method="post" action="${pageContext.request.contextPath}/admin/types">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <div class="col-md-4"><input class="form-control" name="typeName" placeholder="New type name" required maxlength="100"></div>
  <div class="col-md-6"><input class="form-control" name="description" placeholder="Description (optional)" maxlength="1000"></div>
  <div class="col-md-2"><button class="btn btn-berry w-100" type="submit">Add</button></div>
</form>
<div class="card card-soft p-2">
  <c:forEach var="t" items="${types}">
    <form class="row g-2 align-items-center p-2" method="post" action="${pageContext.request.contextPath}/admin/types/${t.typeId}">
  <input type="hidden" name="_csrf" value="${csrfToken}">
      <div class="col-md-3"><input class="form-control" name="typeName" value="<c:out value='${t.typeName}'/>" required maxlength="100"></div>
      <div class="col-md-5"><input class="form-control" name="description" value="<c:out value='${t.description}'/>" maxlength="1000"></div>
      <div class="col-md-1">
        <c:choose>
          <c:when test="${t.status == 1}"><span class="badge badge-mint">Active</span></c:when>
          <c:otherwise><span class="badge badge-hidden">Disabled</span></c:otherwise>
        </c:choose></div>
      <div class="col-md-3 text-end">
        <button class="btn btn-sm btn-outline-secondary" type="submit">Save</button>
        <button class="btn btn-sm btn-outline-danger" type="submit" formnovalidate
                formaction="${pageContext.request.contextPath}/admin/types/${t.typeId}/${t.status == 1 ? 'disable' : 'enable'}">
          ${t.status == 1 ? 'Disable' : 'Enable'}</button>
      </div>
    </form>
  </c:forEach>
</div>
<jsp:include page="../common/footer.jsp"/>
