<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${param.title}" default="Cake Shop"/> - Cake Shop</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;700&family=Playfair+Display:wght@600&display=swap" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
<nav class="navbar navbar-expand-md">
  <div class="container">
    <a class="brand" href="${pageContext.request.contextPath}/">Cake Shop</a>
    <ul class="navbar-nav ms-auto flex-row gap-3">
      <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/">Home</a></li>
      <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/cakes">Cakes</a></li>
      <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/knowledge">Knowledge</a></li>
      <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/blog">Team</a></li>
      <c:choose>
        <c:when test="${not empty sessionScope.loginUser}">
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/cart">Cart</a></li>
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/order/list">My orders</a></li>
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/account">
            <c:out value="${sessionScope.loginUser.userName}"/></a></li>
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/logout">Sign out</a></li>
        </c:when>
        <c:otherwise>
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/login">Sign in</a></li>
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/register">Register</a></li>
        </c:otherwise>
      </c:choose>
    </ul>
  </div>
</nav>
<main class="container">
