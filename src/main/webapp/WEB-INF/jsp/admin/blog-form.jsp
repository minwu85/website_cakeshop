<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="../common/header.jsp"><jsp:param name="title" value="Post form"/></jsp:include>
<jsp:include page="admin-nav.jsp"/>
<c:set var="isEdit" value="${not empty blog.blogId}"/>
<h2 class="mb-3">${isEdit ? 'Edit post' : 'New post'}</h2>
<form class="card card-soft p-4 mb-4" method="post"
      action="${pageContext.request.contextPath}/admin/blogs${isEdit ? '/' : ''}${isEdit ? blog.blogId : ''}">
  <input type="hidden" name="_csrf" value="${csrfToken}">
  <div class="row g-3">
    <div class="col-md-8"><label class="form-label" for="f-title">Title</label>
      <input id="f-title" class="form-control" name="title" value="<c:out value='${blog.title}'/>" required maxlength="200"></div>
    <div class="col-md-2"><label class="form-label" for="f-category">Category</label>
      <select id="f-category" class="form-select" name="category">
        <option value="KNOWLEDGE" ${blog.category == 'KNOWLEDGE' ? 'selected' : ''}>Knowledge</option>
        <option value="TEAM" ${blog.category == 'TEAM' ? 'selected' : ''}>Team blog</option>
      </select></div>
    <div class="col-md-2"><label class="form-label" for="f-status">Status</label>
      <select id="f-status" class="form-select" name="status">
        <option value="1" ${blog.status == 1 ? 'selected' : ''}>Published</option>
        <option value="0" ${blog.status == 0 ? 'selected' : ''}>Hidden</option>
      </select></div>
    <div class="col-12"><label class="form-label" for="f-content">Content (plain text, line breaks are kept)</label>
      <textarea id="f-content" class="form-control" name="content" rows="14" maxlength="20000" required><c:out value="${blog.content}"/></textarea></div>
  </div>
  <div class="mt-4 d-flex gap-2">
    <button class="btn btn-berry" type="submit">Save</button>
    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/blogs">Cancel</a>
  </div>
</form>
<jsp:include page="../common/footer.jsp"/>
