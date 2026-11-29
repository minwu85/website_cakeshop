<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="common/header.jsp"><jsp:param name="title" value="My account"/></jsp:include>
<div class="card card-soft form-narrow p-4">
  <h2>My account</h2>
  <p>Signed in as <strong><c:out value="${sessionScope.loginUser.userName}"/></strong>.</p>
  <p><a href="${pageContext.request.contextPath}/order/list">My orders</a> &middot;
     <a href="${pageContext.request.contextPath}/cart">My cart</a></p>
  <p class="mb-0 text-muted">Profile editing arrives in a later version.</p>
</div>
<jsp:include page="common/footer.jsp"/>
