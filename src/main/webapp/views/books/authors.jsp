<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-pen"></i> Quản lý tác giả</h1>
</div>
<div class="row g-4">
  <div class="col-lg-4">
    <div class="card"><div class="card-header">
      <c:choose><c:when test="${not empty editAuthor}">Sửa tác giả</c:when><c:otherwise>Thêm tác giả</c:otherwise></c:choose>
    </div><div class="card-body">
      <form action="${pageContext.request.contextPath}/authors/<c:out value='${not empty editAuthor ? "edit" : "create"}'/>" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <c:if test="${not empty editAuthor}">
          <input type="hidden" name="id" value="<c:out value='${editAuthor.id}'/>">
        </c:if>
        <div class="mb-3">
          <label for="name" class="form-label">Tên tác giả <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="name" name="name" required value="<c:out value='${editAuthor.name}'/>">
        </div>
        <div class="mb-3">
          <label for="birthYear" class="form-label">Năm sinh</label>
          <input type="number" class="form-control" id="birthYear" name="birthYear" value="<c:out value='${editAuthor.birthYear}'/>">
        </div>
        <div class="mb-3">
          <label for="bio" class="form-label">Tiểu sử</label>
          <textarea class="form-control" id="bio" name="bio" rows="3"><c:out value="${editAuthor.bio}"/></textarea>
        </div>
        <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Lưu</button>
        <c:if test="${not empty editAuthor}">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/authors/list">Hủy sửa</a>
        </c:if>
      </form>
    </div></div>
  </div>
  <div class="col-lg-8">
    <div class="card"><div class="card-body">
      <c:choose>
        <c:when test="${empty authors}">
          <div class="empty-state"><i class="bi bi-pen"></i>Chưa có tác giả nào.</div>
        </c:when>
        <c:otherwise>
          <div class="table-responsive"><table class="table table-hover">
            <thead><tr><th>Tên</th><th>Năm sinh</th><th>Tiểu sử</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="a" items="${authors}">
                <tr>
                  <td><c:out value="${a.name}"/></td>
                  <td><c:out value="${a.birthYear}"/></td>
                  <td><c:out value="${a.bio}"/></td>
                  <td class="text-nowrap text-end">
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/authors/list?editId=<c:out value='${a.id}'/>">Sửa</a>
                    <form action="${pageContext.request.contextPath}/authors/delete" method="post" class="d-inline">
                      <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                      <input type="hidden" name="id" value="<c:out value='${a.id}'/>">
                      <button type="submit" class="btn btn-sm btn-outline-danger" data-confirm="Xóa tác giả này?">Xóa</button>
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
