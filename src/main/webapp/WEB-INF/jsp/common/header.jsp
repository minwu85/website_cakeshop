<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%-- After a forward the original URL is in the "forward" attribute; that is how pages know where they are. --%>
<c:set var="reqPath" value="${requestScope['javax.servlet.forward.servlet_path']}"/>
<c:set var="isAdminArea" value="${fn:startsWith(reqPath, '/admin')}"/>
<!DOCTYPE html>
<html lang="${pageContext.response.locale.language}">
<head>
  <meta charset="UTF-8">
  <%-- dark mode: decided before the page is painted, so there is no white flash --%>
  <script>(function(){try{var t=localStorage.getItem('theme');if(!t){t=window.matchMedia&&window.matchMedia('(prefers-color-scheme: dark)').matches?'dark':'light';}document.documentElement.setAttribute('data-bs-theme',t);}catch(e){}})();</script>
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="theme-color" content="#e8567a">
  <title><c:choose><c:when test="${not empty param.titleKey}"><spring:message code="${param.titleKey}" text="Cake Shop"/></c:when><c:otherwise><c:out value="${param.title}" default="Cake Shop"/></c:otherwise></c:choose> - Cake Shop</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800&family=Playfair+Display:ital,wght@0,500;0,600;1,500&family=Noto+Sans+SC:wght@400;700&display=swap" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/style.css?v=2.0.0" rel="stylesheet">
</head>
<body class="${isAdminArea ? 'admin' : ''}">
<a class="skip-link" href="#main"><spring:message code="nav.skip"/></a>
<nav class="navbar navbar-expand-lg site-nav" aria-label="<spring:message code='nav.main'/>">
  <div class="container">
    <a class="brand" href="${pageContext.request.contextPath}/"><span class="logo">&#129473;</span> Cake Shop
      <c:if test="${isAdminArea}"><span class="badge bg-light text-dark ms-1" style="font-size:.6rem">ADMIN</span></c:if></a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"
            aria-controls="mainNav" aria-expanded="false" aria-label="<spring:message code='nav.menu'/>">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="mainNav">
      <ul class="navbar-nav ms-auto align-items-lg-center gap-lg-1">
        <c:choose>
          <c:when test="${isAdminArea}">
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/"><spring:message code="nav.viewShop"/></a></li>
          </c:when>
          <c:otherwise>
            <li class="nav-item"><a class="nav-link ${reqPath == '/' ? 'active' : ''}" ${reqPath == '/' ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/"><spring:message code="nav.home"/></a></li>
            <li class="nav-item"><a class="nav-link ${fn:startsWith(reqPath, '/cakes') ? 'active' : ''}" ${fn:startsWith(reqPath, '/cakes') ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/cakes"><spring:message code="nav.cakes"/></a></li>
            <li class="nav-item"><a class="nav-link ${fn:startsWith(reqPath, '/order/custom') ? 'active' : ''}" ${fn:startsWith(reqPath, '/order/custom') ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/order/custom"><spring:message code="nav.custom"/></a></li>
            <li class="nav-item"><a class="nav-link ${reqPath == '/knowledge' ? 'active' : ''}" ${reqPath == '/knowledge' ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/knowledge"><spring:message code="nav.knowledge"/></a></li>
            <li class="nav-item"><a class="nav-link ${fn:startsWith(reqPath, '/blog') ? 'active' : ''}" ${fn:startsWith(reqPath, '/blog') ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/blog"><spring:message code="nav.team"/></a></li>
            <c:choose>
              <c:when test="${not empty sessionScope.loginUser}">
                <li class="nav-item"><a class="nav-link cart-pill ${fn:startsWith(reqPath, '/cart') ? 'active' : ''}" ${fn:startsWith(reqPath, '/cart') ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/cart">
                  <spring:message code="nav.cart"/> <c:if test="${cartCount > 0}"><span class="cart-count"><c:out value="${cartCount}"/></span></c:if></a></li>
                <li class="nav-item"><a class="nav-link ${fn:startsWith(reqPath, '/order') and not fn:startsWith(reqPath, '/order/custom') and not fn:startsWith(reqPath, '/order/messages') ? 'active' : ''}" ${fn:startsWith(reqPath, '/order') and not fn:startsWith(reqPath, '/order/custom') and not fn:startsWith(reqPath, '/order/messages') ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/order/list"><spring:message code="nav.orders"/></a></li>
                <li class="nav-item"><a class="nav-link cart-pill ${fn:startsWith(reqPath, '/order/messages') ? 'active' : ''}" ${fn:startsWith(reqPath, '/order/messages') ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/order/messages"><spring:message code="nav.messages"/> <c:if test="${messageUnread > 0}"><span class="cart-count"><c:out value="${messageUnread}"/></span></c:if></a></li>
                <li class="nav-item"><a class="nav-link ${fn:startsWith(reqPath, '/account') ? 'active' : ''}" ${fn:startsWith(reqPath, '/account') ? 'aria-current="page"' : ''} href="${pageContext.request.contextPath}/account"><span class="avatar avatar-sm"><c:choose><c:when test="${not empty sessionScope.loginUser.avatarUrl}"><img src="${pageContext.request.contextPath}${sessionScope.loginUser.avatarUrl}" alt=""></c:when><c:otherwise><c:out value="${sessionScope.loginUser.initial}"/></c:otherwise></c:choose></span> <c:out value="${sessionScope.loginUser.userName}"/></a></li>
                <li class="nav-item">
                  <form method="post" action="${pageContext.request.contextPath}/logout">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <button class="btn btn-link nav-link" type="submit"><spring:message code="nav.signout"/></button>
                  </form></li>
              </c:when>
              <c:otherwise>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/login"><spring:message code="nav.signin"/></a></li>
                <li class="nav-item ms-lg-1"><a class="btn btn-berry btn-sm" href="${pageContext.request.contextPath}/register"><spring:message code="nav.register"/></a></li>
              </c:otherwise>
            </c:choose>
          </c:otherwise>
        </c:choose>
        <li class="nav-item ms-lg-2">
          <button type="button" class="theme-toggle" id="themeToggle" aria-label="<spring:message code='nav.theme'/>" aria-pressed="false"><span aria-hidden="true">&#9790;</span></button>
        </li>
        <li class="nav-item ms-lg-2">
          <c:choose>
            <c:when test="${pageContext.response.locale.language == 'zh'}">
              <a class="nav-link lang-pill" href="?lang=en" onclick="return setLang('en')">EN</a>
            </c:when>
            <c:otherwise>
              <a class="nav-link lang-pill" href="?lang=zh" onclick="return setLang('zh')">&#20013;&#25991;</a>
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
<main class="container" id="main" tabindex="-1">
