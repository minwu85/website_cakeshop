<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
</main>
<c:set var="reqPath2" value="${requestScope['javax.servlet.forward.servlet_path']}"/>
<c:choose>
  <c:when test="${fn:startsWith(reqPath2, '/admin')}">
    <footer>Cake Shop admin &middot; v2.0.0</footer>
  </c:when>
  <c:otherwise>
    <footer class="site-footer">
      <div class="container">
        <div class="row g-4">
          <div class="col-md-4">
            <h4>&#129473; Cake Shop</h4>
            <p><spring:message code="footer.about"/></p>
          </div>
          <div class="col-6 col-md-2">
            <h4><spring:message code="footer.shop"/></h4>
            <ul>
              <li><a href="${pageContext.request.contextPath}/cakes"><spring:message code="nav.cakes"/></a></li>
              <li><a href="${pageContext.request.contextPath}/knowledge"><spring:message code="nav.knowledge"/></a></li>
              <li><a href="${pageContext.request.contextPath}/blog"><spring:message code="nav.team"/></a></li>
            </ul>
          </div>
          <div class="col-6 col-md-2">
            <h4><spring:message code="footer.account"/></h4>
            <ul>
              <li><a href="${pageContext.request.contextPath}/account"><spring:message code="nav.account"/></a></li>
              <li><a href="${pageContext.request.contextPath}/order/list"><spring:message code="nav.orders"/></a></li>
              <li><a href="${pageContext.request.contextPath}/cart"><spring:message code="nav.cart"/></a></li>
            </ul>
          </div>
          <div class="col-md-4">
            <h4><spring:message code="footer.help"/></h4>
            <ul>
              <li>&#9200; <spring:message code="footer.help1"/></li>
              <li>&#128274; <spring:message code="footer.help2"/></li>
              <li>&#129398; <spring:message code="footer.help3"/></li>
            </ul>
          </div>
        </div>
        <div class="legal d-flex flex-wrap justify-content-between gap-2">
          <span>&copy; Cake Shop &middot; <spring:message code="footer.demo"/></span>
          <span>v2.0.0 &middot; <a href="${pageContext.request.contextPath}/admin/login"><spring:message code="footer.staff"/></a></span>
        </div>
      </div>
    </footer>
  </c:otherwise>
</c:choose>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/app.js?v=2.0.0"></script>
</body>
</html>
