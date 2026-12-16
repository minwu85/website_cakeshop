<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- Used for 403 / 404 / 500 through <error-page> in web.xml. Never prints the exception or a stack trace. --%>
<c:set var="code" value="${requestScope['javax.servlet.error.status_code']}"/>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="error.title"/></jsp:include>
<div class="card card-soft form-narrow p-4 text-center">
  <div style="font-size:3rem">&#127856;</div>
  <h2 class="h4"><c:out value="${code}"/>
    <c:choose>
      <c:when test="${code == 404}"><spring:message code="error.404"/></c:when>
      <c:when test="${code == 403}"><spring:message code="error.403"/></c:when>
      <c:otherwise><spring:message code="error.500"/></c:otherwise>
    </c:choose></h2>
  <a class="btn btn-berry mt-2" href="${pageContext.request.contextPath}/"><spring:message code="error.home"/></a>
</div>
<jsp:include page="../common/footer.jsp"/>
