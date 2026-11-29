<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="../common/header.jsp"><jsp:param name="titleKey" value="title.article"/></jsp:include>
<p class="mt-3"><a href="${pageContext.request.contextPath}${post.category == 'TEAM' ? '/blog' : '/knowledge'}">&larr; <spring:message code="common.back"/></a></p>
<article class="card card-soft p-4 mb-5">
  <h1 class="h3"><c:out value="${post.title}"/></h1>
  <div class="text-muted small mb-3"><c:out value="${post.createTimeText}"/></div>
  <%-- plain text only: c:out escapes HTML, pre-wrap keeps the author's line breaks --%>
  <div style="white-space: pre-wrap"><c:out value="${post.content}"/></div>
</article>
<jsp:include page="../common/footer.jsp"/>
