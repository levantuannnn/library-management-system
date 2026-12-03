<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0">
    <i class="bi bi-book"></i>
    <c:choose><c:when test="${not empty book}">Sửa sách</c:when><c:otherwise>Thêm sách mới</c:otherwise></c:choose>
  </h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/books/list">
    <i class="bi bi-arrow-left"></i> Về danh sách
  </a>
</div>
<div class="row justify-content-center">
  <div class="col-lg-8">
    <div class="card">
      <div class="card-body p-4">
        <c:choose>
          <c:when test="${not empty book}">
            <form action="${pageContext.request.contextPath}/books/edit" method="post" enctype="multipart/form-data" data-loading>
            <input type="hidden" name="id" value="<c:out value='${book.id}'/>">
          </c:when>
          <c:otherwise>
            <form action="${pageContext.request.contextPath}/books/create" method="post" enctype="multipart/form-data" data-loading>
          </c:otherwise>
        </c:choose>
          <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
          <input type="hidden" name="existingCoverImage" value="<c:out value='${book.coverImage}'/>">
          <div class="row">
            <div class="col-md-6 mb-3">
              <label for="isbn" class="form-label">ISBN <span class="text-danger">*</span></label>
              <input type="text" class="form-control" id="isbn" name="isbn" required
                     value="<c:out value='${book.isbn}'/>" placeholder="Ví dụ: 9786041234567">
            </div>
            <div class="col-md-6 mb-3">
              <label for="title" class="form-label">Tên sách <span class="text-danger">*</span></label>
              <input type="text" class="form-control" id="title" name="title" required
                     value="<c:out value='${book.title}'/>">
            </div>
          </div>
          <div class="row">
            <div class="col-md-6 mb-3">
              <label for="categoryId" class="form-label">Thể loại</label>
              <select class="form-select" id="categoryId" name="categoryId">
                <option value="">— Chọn thể loại —</option>
                <c:forEach var="c" items="${categories}">
                  <option value="<c:out value='${c.id}'/>" ${book.categoryId == c.id ? 'selected' : ''}><c:out value="${c.name}"/></option>
                </c:forEach>
              </select>
            </div>
            <div class="col-md-6 mb-3">
              <label for="publisherId" class="form-label">Nhà xuất bản</label>
              <select class="form-select" id="publisherId" name="publisherId">
                <option value="">— Chọn nhà xuất bản —</option>
                <c:forEach var="p" items="${publishers}">
                  <option value="<c:out value='${p.id}'/>" ${book.publisherId == p.id ? 'selected' : ''}><c:out value="${p.name}"/></option>
                </c:forEach>
              </select>
            </div>
          </div>
          <div class="mb-3">
            <label for="authorIds" class="form-label">Tác giả (giữ Ctrl/Cmd để chọn nhiều)</label>
            <select class="form-select" id="authorIds" name="authorIds" multiple size="4">
              <c:forEach var="a" items="${authors}">
                <option value="<c:out value='${a.id}'/>"><c:out value="${a.name}"/></option>
              </c:forEach>
            </select>
          </div>
          <div class="row">
            <div class="col-md-4 mb-3">
              <label for="publishedYear" class="form-label">Năm xuất bản</label>
              <input type="number" class="form-control" id="publishedYear" name="publishedYear"
                     value="<c:out value='${book.publishedYear}'/>">
            </div>
            <div class="col-md-4 mb-3">
              <label for="language" class="form-label">Ngôn ngữ</label>
              <select class="form-select" id="language" name="language">
                <option value="vi" ${book.language == 'vi' || empty book.language ? 'selected' : ''}>Tiếng Việt</option>
                <option value="en" ${book.language == 'en' ? 'selected' : ''}>Tiếng Anh</option>
                <option value="other" ${book.language == 'other' ? 'selected' : ''}>Khác</option>
              </select>
            </div>
            <div class="col-md-4 mb-3">
              <label for="pages" class="form-label">Số trang</label>
              <input type="number" min="1" class="form-control" id="pages" name="pages"
                     value="<c:out value='${book.pages}'/>">
            </div>
          </div>
          <div class="mb-3">
            <label for="description" class="form-label">Mô tả</label>
            <textarea class="form-control" id="description" name="description" rows="4"><c:out value="${book.description}"/></textarea>
          </div>
          <div class="mb-3">
            <label for="coverImage" class="form-label">Ảnh bìa (JPEG/PNG/WebP, tối đa 5MB)</label>
            <input type="file" class="form-control" id="coverImage" name="coverImage" accept="image/jpeg,image/png,image/webp">
            <c:if test="${not empty book.coverImage}">
              <div class="form-text">Ảnh hiện tại: <c:out value="${book.coverImage}"/> (để trống nếu không đổi)</div>
            </c:if>
          </div>
          <div class="mb-3">
            <label for="status" class="form-label">Trạng thái</label>
            <select class="form-select" id="status" name="status">
              <option value="ACTIVE" ${book.status == 'ACTIVE' || empty book.status ? 'selected' : ''}>Đang lưu hành</option>
              <option value="INACTIVE" ${book.status == 'INACTIVE' ? 'selected' : ''}>Ngừng lưu hành</option>
            </select>
          </div>
          <button type="submit" class="btn btn-primary">
            <i class="bi bi-check-lg"></i> <c:choose><c:when test="${not empty book}">Cập nhật</c:when><c:otherwise>Thêm sách</c:otherwise></c:choose>
          </button>
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/books/list">Hủy</a>
        </form>
      </div>
    </div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
