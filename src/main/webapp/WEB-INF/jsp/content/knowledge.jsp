<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Cake knowledge"/></jsp:include>
<h2 class="my-4">Cake knowledge</h2>
<p class="text-muted">Ingredients, cake types, storage tips and allergen guides.</p>
<c:forEach var="p" items="${posts}">
  <div class="card card-soft p-3 mb-3">
    <h3 class="h5 mb-1"><a href="${pageContext.request.contextPath}/blog/${p.blogId}"><c:out value="${p.title}"/></a></h3>
    <div class="text-muted small mb-2"><c:out value="${p.createTimeText}"/></div>
    <div><c:out value="${p.summary}"/></div>
  </div>
</c:forEach>
<c:if test="${empty posts}"><p class="text-muted">No articles yet.</p></c:if>
<jsp:include page="../common/footer.jsp"/>
