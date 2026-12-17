<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${not empty message}"><div class="alert alert-mint mt-3" role="status"><c:out value="${message}"/></div></c:if>
<c:if test="${not empty error}"><div class="alert alert-berry mt-3" role="alert"><c:out value="${error}"/></div></c:if>
