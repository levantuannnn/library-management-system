<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-tags"></i> Quản lý thể loại</h1>
</div>
<div class="row g-4">
  <div class="col-lg-4">
    <div class="card"><div class="card-header">
      <c:choose><c:when test="${not empty editCategory}">Sửa thể loại</c:when><c:otherwise>Thêm thể loại</c:otherwise></c:choose>
    </div><div class="card-body">
      <form action="${pageContext.request.contextPath}/categories/<c:out value='${not empty editCategory ? "edit" : "create"}'/>" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <c:if test="${not empty editCategory}">
          <input type="hidden" name="id" value="<c:out value='${editCategory.id}'/>">
        </c:if>
        <div class="mb-3">
          <label for="name" class="form-label">Tên thể loại <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="name" name="name" required value="<c:out value='${editCategory.name}'/>">
        </div>
        <div class="mb-3">
          <label for="description" class="form-label">Mô tả</label>
          <textarea class="form-control" id="description" name="description" rows="3"><c:out value="${editCategory.description}"/></textarea>
        </div>
        <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Lưu</button>
        <c:if test="${not empty editCategory}">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/categories/list">Hủy sửa</a>
        </c:if>
      </form>
    </div></div>
  </div>
  <div class="col-lg-8">
    <div class="card"><div class="card-body">
      <c:choose>
        <c:when test="${empty categories}">
          <div class="empty-state"><i class="bi bi-tags"></i>Chưa có thể loại nào.</div>
        </c:when>
        <c:otherwise>
          <div class="table-responsive"><table class="table table-hover">
            <thead><tr><th>Tên</th><th>Mô tả</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="c" items="${categories}">
                <tr>
                  <td><c:out value="${c.name}"/></td>
                  <td><c:out value="${c.description}"/></td>
                  <td class="text-nowrap text-end">
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/categories/list?editId=<c:out value='${c.id}'/>">Sửa</a>
                    <form action="${pageContext.request.contextPath}/categories/delete" method="post" class="d-inline">
                      <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                      <input type="hidden" name="id" value="<c:out value='${c.id}'/>">
                      <button type="submit" class="btn btn-sm btn-outline-danger" data-confirm="Xóa thể loại này?">Xóa</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table></div>
        </c:otherwise>
      </c:choose>
    </div></div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
