<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html lang="${pageContext.response.locale.language}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:choose>
    <c:when test="${not empty param.titleKey}"><spring:message code="${param.titleKey}" text="Cake Shop"/></c:when>
    <c:otherwise><c:out value="${param.title}" default="Cake Shop"/></c:otherwise>
  </c:choose> - Cake Shop</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;700&family=Playfair+Display:wght@600&family=Noto+Sans+SC:wght@400;700&display=swap" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
<nav class="navbar navbar-expand-lg">
  <div class="container">
    <a class="brand" href="${pageContext.request.contextPath}/">Cake Shop</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"
            aria-controls="mainNav" aria-expanded="false" aria-label="<spring:message code='nav.menu'/>">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="mainNav">
      <ul class="navbar-nav ms-auto align-items-lg-center gap-lg-2">
        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/"><spring:message code="nav.home"/></a></li>
        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/cakes"><spring:message code="nav.cakes"/></a></li>
        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/knowledge"><spring:message code="nav.knowledge"/></a></li>
        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/blog"><spring:message code="nav.team"/></a></li>
        <c:choose>
          <c:when test="${not empty sessionScope.loginUser}">
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/cart"><spring:message code="nav.cart"/></a></li>
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/order/list"><spring:message code="nav.orders"/></a></li>
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/account">
              <c:out value="${sessionScope.loginUser.userName}"/></a></li>
            <li class="nav-item">
              <form method="post" action="${pageContext.request.contextPath}/logout">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <button class="btn btn-link nav-link" type="submit"><spring:message code="nav.signout"/></button>
              </form></li>
          </c:when>
          <c:otherwise>
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/login"><spring:message code="nav.signin"/></a></li>
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/register"><spring:message code="nav.register"/></a></li>
          </c:otherwise>
        </c:choose>
        <li class="nav-item">
          <c:choose>
            <c:when test="${pageContext.response.locale.language == 'zh'}">
              <a class="nav-link" href="?lang=en" onclick="return setLang('en')">English</a>
            </c:when>
            <c:otherwise>
              <a class="nav-link" href="?lang=zh" onclick="return setLang('zh')">中文</a>
            </c:otherwise>
          </c:choose>
        </li>
      </ul>
    </div>
  </div>
</nav>
<script>
  // keep the current page and its other query parameters, only change ?lang=
  function setLang(l) { var u = new URL(window.location.href); u.searchParams.set('lang', l); window.location.href = u.toString(); return false; }
</script>
<main class="container">
