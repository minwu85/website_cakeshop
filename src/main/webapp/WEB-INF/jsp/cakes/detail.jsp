<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Cake detail"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}/cakes">&larr; All cakes</a></p>
<div class="row g-4 mb-4">
  <div class="col-md-6">
    <c:choose>
      <c:when test="${not empty cake.image}">
        <img class="cake-img cake-img-lg" src="${pageContext.request.contextPath}/uploads/<c:out value='${cake.image}'/>" alt="<c:out value='${cake.cakeName}'/>">
      </c:when>
      <c:otherwise><div class="cake-img cake-img-lg cake-img-empty" style="font-size:6rem">&#127874;</div></c:otherwise>
    </c:choose>
  </div>
  <div class="col-md-6">
    <div class="text-muted">Code <strong><c:out value="${cake.cakeCode}"/></strong> &middot; <c:out value="${cake.typeName}"/></div>
    <h1 class="h2"><c:out value="${cake.cakeName}"/></h1>
    <div class="price mb-2">$<fmt:formatNumber value="${cake.price}" pattern="#,##0.00"/></div>
    <c:choose>
      <c:when test="${cake.available}"><span class="badge badge-mint">Available</span></c:when>
      <c:otherwise><span class="badge badge-soldout">Sold out</span></c:otherwise>
    </c:choose>
    <p class="mt-3"><c:out value="${cake.description}"/></p>
    <table class="table table-sm">
      <tr><th>Size</th><td><c:out value="${cake.size}" default="-"/></td></tr>
      <tr><th>Ingredients</th><td><c:out value="${cake.ingredients}" default="-"/></td></tr>
      <tr><th>Allergens</th><td><c:out value="${cake.allergens}" default="-"/></td></tr>
      <tr><th>Time to make</th><td><c:out value="${cake.makeHours}"/> hours (order ahead)</td></tr>
      <tr><th>Keeps for</th><td><c:out value="${cake.storageDays}"/> days</td></tr>
      <tr><th>Storage</th><td><c:out value="${cake.storageTip}" default="-"/></td></tr>
    </table>
    <c:choose>
      <c:when test="${cake.available}">
        <form class="d-flex gap-2" method="post" action="${pageContext.request.contextPath}/cart/add">
          <input type="hidden" name="cakeId" value="${cake.cakeId}">
          <input class="form-control" style="max-width:90px" type="number" name="quantity" min="1" max="20" value="1">
          <button class="btn btn-berry" type="submit">Add to cart</button>
        </form>
        <c:if test="${empty sessionScope.loginUser}"><div class="form-text">You will be asked to sign in first.</div></c:if>
      </c:when>
      <c:otherwise><button class="btn btn-secondary" disabled>Sold out</button></c:otherwise>
    </c:choose>
  </div>
</div>
<div class="card card-soft p-4 mb-4">
  <h3 class="h5">Comments</h3>
  <p class="text-muted mb-0">Customer comments and ratings arrive in 0.5.0.</p>
</div>
<jsp:include page="../common/footer.jsp"/>
