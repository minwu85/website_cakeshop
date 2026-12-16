<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="error.db.title"/></jsp:include>
<div class="card card-soft form-narrow p-4 text-center">
  <div style="font-size:3rem">&#127856;</div>
  <h2 class="h4"><spring:message code="error.db.title"/></h2>
  <p><spring:message code="error.db.text"/></p>
  <a class="btn btn-berry" href="${pageContext.request.contextPath}/"><spring:message code="error.tryAgain"/></a>
</div>
<jsp:include page="../common/footer.jsp"/>
