<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Products"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
  <div>
    <h1 class="display h3 mb-0">Products</h1>
    <div class="text-muted"><c:out value="${total}"/> cake(s) match &middot; <a href="${ctx}/admin/types">manage cake types</a></div>
  </div>
  <a class="btn btn-berry" href="${ctx}/admin/cakes/new">+ New cake</a>
</div>

<%-- state tabs with counters --%>
<div class="chips">
  <a class="chip ${state == 'ALL' ? 'active' : ''}" href="${ctx}/admin/cakes?state=ALL&amp;sort=${sort}">All <c:out value="${counts.allCount}"/></a>
  <a class="chip ${state == 'LISTED' ? 'active' : ''}" href="${ctx}/admin/cakes?state=LISTED&amp;sort=${sort}">Listed <c:out value="${counts.listed}"/></a>
  <a class="chip ${state == 'UNLISTED' ? 'active' : ''}" href="${ctx}/admin/cakes?state=UNLISTED&amp;sort=${sort}">Unlisted <c:out value="${counts.unlisted}"/></a>
  <a class="chip ${state == 'LOW' ? 'active' : ''}" href="${ctx}/admin/cakes?state=LOW&amp;sort=${sort}">Low stock <c:out value="${counts.low}"/></a>
  <a class="chip ${state == 'SOLDOUT' ? 'active' : ''}" href="${ctx}/admin/cakes?state=SOLDOUT&amp;sort=${sort}">Sold out <c:out value="${counts.soldout}"/></a>
</div>

<form class="toolbar" method="get" action="${ctx}/admin/cakes">
  <input type="hidden" name="state" value="${state}">
  <div class="search-box"><input class="form-control" name="q" placeholder="Name or code" value="<c:out value='${q}'/>"></div>
  <div class="d-flex flex-wrap gap-2 align-items-center">
    <select class="form-select" name="typeId" style="width:auto" onchange="this.form.submit()">
      <option value="">All types</option>
      <c:forEach var="t" items="${types}"><option value="${t.typeId}" ${t.typeId == typeId ? 'selected' : ''}><c:out value="${t.typeName}"/></option></c:forEach>
    </select>
    <select class="form-select" name="sort" style="width:auto" onchange="this.form.submit()">
      <option value="new" ${sort == 'new' ? 'selected' : ''}>Newest first</option>
      <option value="name" ${sort == 'name' ? 'selected' : ''}>Name A-Z</option>
      <option value="priceAsc" ${sort == 'priceAsc' ? 'selected' : ''}>Price: low to high</option>
      <option value="priceDesc" ${sort == 'priceDesc' ? 'selected' : ''}>Price: high to low</option>
      <option value="stockAsc" ${sort == 'stockAsc' ? 'selected' : ''}>Stock: fewest first</option>
      <option value="stockDesc" ${sort == 'stockDesc' ? 'selected' : ''}>Stock: most first</option>
    </select>
    <button class="btn btn-berry" type="submit">Search</button>
  </div>
</form>

<%-- bulk action bar (the row tick boxes belong to this form through the form="bulk" attribute) --%>
<form id="bulk" class="card-soft p-2 mb-2 d-flex flex-wrap gap-2 align-items-center" method="post" action="${ctx}/admin/cakes/bulk">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <input type="hidden" name="back" value="<c:out value='${back}'/>">
  <span class="small text-muted ms-1">With the ticked cakes:</span>
  <select class="form-select form-select-sm" name="action" style="width:auto" required>
    <option value="">Choose...</option>
    <option value="LIST">List in the shop</option>
    <option value="UNLIST">Unlist (hide)</option>
    <option value="TAG_BESTSELLER">Badge: Bestseller</option>
    <option value="TAG_NEW">Badge: New</option>
    <option value="TAG_SEASONAL">Badge: Seasonal</option>
    <option value="TAG_NONE">Remove badge</option>
  </select>
  <button class="btn btn-sm btn-outline-secondary" type="submit">Apply</button>
</form>

<div class="table-responsive card-soft p-2">
<table class="table align-middle mb-0">
  <thead><tr>
    <th style="width:34px"><input type="checkbox" data-select-all="ids" aria-label="Tick all"></th>
    <th></th><th>Cake</th><th>Type</th><th>Price</th><th style="min-width:150px">Stock</th><th>Shop</th><th></th>
  </tr></thead>
  <tbody>
  <c:forEach var="c" items="${cakes}">
    <tr>
      <td><input type="checkbox" name="ids" value="${c.cakeId}" form="bulk" aria-label="Tick ${c.cakeCode}"></td>
      <td style="width:64px">
        <c:choose>
          <c:when test="${not empty c.imageUrl}"><img src="${ctx}${c.imageUrl}" alt="" style="width:56px;height:44px;object-fit:cover;border-radius:10px"></c:when>
          <c:otherwise><span style="font-size:1.6rem">&#127874;</span></c:otherwise>
        </c:choose>
      </td>
      <td>
        <div class="fw-bold"><c:out value="${c.cakeName}"/>
          <c:if test="${not empty c.tag}"><span class="ptag ${c.tag}" style="position:static;font-size:.62rem"><c:out value="${c.tag}"/></span></c:if></div>
        <div class="small text-muted"><c:out value="${c.cakeCode}"/></div>
      </td>
      <td><c:out value="${c.typeName}"/></td>
      <td>$<fmt:formatNumber value="${c.price}" pattern="#,##0.00"/></td>
      <td>
        <form class="d-flex gap-1" method="post" action="${ctx}/admin/cakes/${c.cakeId}/stock">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <input type="hidden" name="stockSeen" value="${c.stock}">
          <input type="hidden" name="back" value="<c:out value='${back}'/>">
          <input class="form-control form-control-sm" style="width:78px" type="number" name="stock" min="0" max="100000" value="${c.stock}" aria-label="Stock of ${c.cakeCode}">
          <button class="btn btn-sm btn-outline-secondary" type="submit" title="Save stock">&#10003;</button>
          <c:choose>
            <c:when test="${c.stock == 0}"><span class="badge badge-soldout align-self-center">0</span></c:when>
            <c:when test="${c.stock <= 3}"><span class="badge st-pending align-self-center">low</span></c:when>
          </c:choose>
        </form>
      </td>
      <td><c:choose>
        <c:when test="${c.status == 1}"><span class="badge badge-mint">Listed</span></c:when>
        <c:otherwise><span class="badge badge-hidden">Unlisted</span></c:otherwise></c:choose></td>
      <td class="text-end text-nowrap">
        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/cakes/${c.cakeId}" target="_blank" title="See it in the shop">View</a>
        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/admin/cakes/${c.cakeId}/edit">Edit</a>
        <form class="d-inline" method="post"
              action="${ctx}/admin/cakes/${c.cakeId}/${c.status == 1 ? 'unlist' : 'relist'}"
              onsubmit="return confirm('${c.status == 1 ? 'Hide this cake from customers?' : 'List this cake again?'}')">
          <input type="hidden" name="_csrf" value="${csrfToken}">
          <button class="btn btn-sm btn-outline-danger" type="submit">${c.status == 1 ? 'Unlist' : 'Relist'}</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty cakes}"><tr><td colspan="8" class="text-muted">No cakes match these filters.</td></tr></c:if>
  </tbody>
</table>
</div>
<jsp:include page="../common/pager.jsp"/>
<jsp:include page="../common/footer.jsp"/>
