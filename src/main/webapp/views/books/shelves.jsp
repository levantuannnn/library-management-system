<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-archive"></i> Quản lý kệ sách</h1>
</div>
<div class="row g-4">
  <div class="col-lg-4">
    <div class="card"><div class="card-header">
      <c:choose><c:when test="${not empty editShelf}">Sửa kệ sách</c:when><c:otherwise>Thêm kệ sách</c:otherwise></c:choose>
    </div><div class="card-body">
      <form action="${pageContext.request.contextPath}/shelves/<c:out value='${not empty editShelf ? "edit" : "create"}'/>" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <c:if test="${not empty editShelf}">
          <input type="hidden" name="id" value="<c:out value='${editShelf.id}'/>">
        </c:if>
        <div class="mb-3">
          <label for="code" class="form-label">Mã kệ <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="code" name="code" required value="<c:out value='${editShelf.code}'/>" placeholder="Ví dụ: K01">
        </div>
        <div class="mb-3">
          <label for="name" class="form-label">Tên kệ <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="name" name="name" required value="<c:out value='${editShelf.name}'/>" placeholder="Ví dụ: Kệ Văn học">
        </div>
        <div class="mb-3">
          <label for="location" class="form-label">Vị trí</label>
          <input type="text" class="form-control" id="location" name="location" value="<c:out value='${editShelf.location}'/>" placeholder="Ví dụ: Tầng 2, khu A">
        </div>
        <div class="mb-3">
          <label for="capacity" class="form-label">Sức chứa (bản sao)</label>
          <input type="number" min="1" class="form-control" id="capacity" name="capacity" value="<c:out value='${not empty editShelf.capacity ? editShelf.capacity : 100}'/>">
        </div>
        <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Lưu</button>
        <c:if test="${not empty editShelf}">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/shelves/list">Hủy sửa</a>
        </c:if>
      </form>
      <p class="text-muted small mt-3 mb-0">CONTRACT không có method xóa kệ nên trang này không có nút xóa.</p>
    </div></div>
  </div>
  <div class="col-lg-8">
    <div class="card"><div class="card-body">
      <c:choose>
        <c:when test="${empty shelves}">
          <div class="empty-state"><i class="bi bi-archive"></i>Chưa có kệ sách nào.</div>
        </c:when>
        <c:otherwise>
          <div class="table-responsive"><table class="table table-hover">
            <thead><tr><th>Mã kệ</th><th>Tên kệ</th><th>Vị trí</th><th>Sức chứa</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="s" items="${shelves}">
                <tr>
                  <td><c:out value="${s.code}"/></td>
                  <td><c:out value="${s.name}"/></td>
                  <td><c:out value="${s.location}"/></td>
                  <td><c:out value="${s.capacity}"/></td>
                  <td class="text-end">
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/shelves/list?editId=<c:out value='${s.id}'/>">Sửa</a>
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
