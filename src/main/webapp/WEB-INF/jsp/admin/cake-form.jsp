<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Cake form"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<c:set var="isEdit" value="${not empty cake.cakeId}"/>
<h2 class="mb-3">${isEdit ? 'Edit cake' : 'New cake'}</h2>
<form class="card card-soft p-4 mb-4" method="post" enctype="multipart/form-data"
      action="${pageContext.request.contextPath}/admin/cakes${isEdit ? '/' : ''}${isEdit ? cake.cakeId : ''}">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <div class="row g-3">
    <div class="col-md-3"><label class="form-label" for="f-cakeCode">Code</label>
      <input id="f-cakeCode" class="form-control" name="cakeCode" value="<c:out value='${cake.cakeCode}'/>" required maxlength="20" placeholder="C001"></div>
    <div class="col-md-6"><label class="form-label" for="f-cakeName">Name</label>
      <input id="f-cakeName" class="form-control" name="cakeName" value="<c:out value='${cake.cakeName}'/>" required maxlength="100"></div>
    <div class="col-md-3"><label class="form-label" for="f-typeId">Type</label>
      <select id="f-typeId" class="form-select" name="typeId" required>
        <option value="">Choose...</option>
        <c:forEach var="t" items="${types}">
          <option value="${t.typeId}" ${t.typeId == cake.typeId ? 'selected' : ''}><c:out value="${t.typeName}"/></option>
        </c:forEach>
      </select></div>
    <div class="col-md-3"><label class="form-label" for="f-price">Price</label>
      <input id="f-price" class="form-control" name="price" type="number" step="0.01" min="0.01" value="<c:out value='${cake.price}'/>" required></div>
    <div class="col-md-3"><label class="form-label" for="f-size">Size</label>
      <input id="f-size" class="form-control" name="size" value="<c:out value='${cake.size}'/>" maxlength="50" placeholder="8 inch"></div>
    <div class="col-md-2"><label class="form-label" for="f-makeHours">Make (hours)</label>
      <input id="f-makeHours" class="form-control" name="makeHours" type="number" min="0" max="720" value="<c:out value='${cake.makeHours}'/>" required></div>
    <div class="col-md-2"><label class="form-label" for="f-storageDays">Keeps (days)</label>
      <input id="f-storageDays" class="form-control" name="storageDays" type="number" min="0" max="365" value="<c:out value='${cake.storageDays}'/>" required></div>
    <div class="col-md-2"><label class="form-label" for="f-stock">Stock</label>
      <input id="f-stock" class="form-control" name="stock" type="number" min="0" value="<c:out value='${cake.stock}'/>" required>
      <c:if test="${isEdit}"><input type="hidden" name="stockSeen" value="<c:out value='${empty cake.stockSeen ? cake.stock : cake.stockSeen}'/>"></c:if></div>
    <div class="col-12"><label class="form-label" for="f-ingredients">Ingredients</label>
      <textarea id="f-ingredients" class="form-control" name="ingredients" rows="2" maxlength="2000"><c:out value="${cake.ingredients}"/></textarea></div>
    <div class="col-12"><label class="form-label" for="f-allergens">Allergens</label>
      <textarea id="f-allergens" class="form-control" name="allergens" rows="2" maxlength="2000"><c:out value="${cake.allergens}"/></textarea></div>
    <div class="col-12"><label class="form-label" for="f-description">Description</label>
      <textarea id="f-description" class="form-control" name="description" rows="3" maxlength="2000"><c:out value="${cake.description}"/></textarea></div>
    <div class="col-md-8"><label class="form-label" for="f-storageTip">Storage tip</label>
      <input id="f-storageTip" class="form-control" name="storageTip" value="<c:out value='${cake.storageTip}'/>" maxlength="255" placeholder="Refrigerate at 4C"></div>
    <div class="col-md-4"><label class="form-label" for="f-status">Shop status</label>
      <select id="f-status" class="form-select" name="status">
        <option value="1" ${cake.status == 1 ? 'selected' : ''}>Listed</option>
        <option value="0" ${cake.status == 0 ? 'selected' : ''}>Unlisted</option>
      </select></div>
    <div class="col-md-4"><label class="form-label" for="f-tag">Badge on the card</label>
      <select id="f-tag" class="form-select" name="tag">
        <option value="">None</option>
        <option value="BESTSELLER" ${cake.tag == 'BESTSELLER' ? 'selected' : ''}>Bestseller</option>
        <option value="NEW" ${cake.tag == 'NEW' ? 'selected' : ''}>New</option>
        <option value="SEASONAL" ${cake.tag == 'SEASONAL' ? 'selected' : ''}>Seasonal</option>
      </select></div>
    <div class="col-12"><label class="form-label" for="f-picture">Picture (JPG, PNG, GIF or WEBP, max 2 MB)</label>
      <input id="f-picture" class="form-control" type="file" name="picture" accept="image/jpeg,image/png,image/gif,image/webp">
      <c:if test="${isEdit and not empty cake.imageUrl}">
        <img class="mt-2 rounded" style="max-height:120px" src="${pageContext.request.contextPath}${cake.imageUrl}" alt="">
        <div class="form-text">Leave empty to keep the current picture.</div>
      </c:if></div>
  </div>
  <div class="mt-4 d-flex gap-2">
    <button class="btn btn-berry" type="submit">Save</button>
    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/cakes">Cancel</a>
  </div>
</form>
<jsp:include page="../common/footer.jsp"/>
