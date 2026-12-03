<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<c:choose>
  <c:when test="${empty bookDto}">
    <div class="empty-state card"><i class="bi bi-book"></i>Không tìm thấy sách.</div>
  </c:when>
  <c:otherwise>
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0"><c:out value="${book.title}"/></h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/books/list">
        <i class="bi bi-arrow-left"></i> Về danh sách
      </a>
    </div>
    <div class="row g-4">
      <div class="col-md-4">
        <div class="card"><div class="card-body text-center">
          <c:choose>
            <c:when test="${not empty book.coverImage}">
              <img src="${pageContext.request.contextPath}/<c:out value='${book.coverImage}'/>" class="book-cover" alt="Bìa sách <c:out value='${book.title}'/>">
            </c:when>
            <c:otherwise>
              <div class="book-cover book-cover-placeholder"><i class="bi bi-book display-4"></i></div>
            </c:otherwise>
          </c:choose>
        </div></div>
      </div>
      <div class="col-md-8">
        <div class="card"><div class="card-body">
          <dl class="row mb-0">
            <dt class="col-sm-3">ISBN</dt><dd class="col-sm-9"><c:out value="${book.isbn}"/></dd>
            <dt class="col-sm-3">Tác giả</dt><dd class="col-sm-9"><c:out value="${bookDto.authorNames}"/></dd>
            <dt class="col-sm-3">Thể loại</dt><dd class="col-sm-9"><c:out value="${bookDto.categoryName}"/></dd>
            <dt class="col-sm-3">Nhà xuất bản</dt><dd class="col-sm-9"><c:out value="${bookDto.publisherName}"/></dd>
            <dt class="col-sm-3">Năm xuất bản</dt><dd class="col-sm-9"><c:out value="${book.publishedYear}"/></dd>
            <dt class="col-sm-3">Ngôn ngữ</dt><dd class="col-sm-9"><c:out value="${book.language}"/></dd>
            <dt class="col-sm-3">Số trang</dt><dd class="col-sm-9"><c:out value="${book.pages}"/></dd>
            <dt class="col-sm-3">Kho</dt><dd class="col-sm-9">
              Còn <strong><c:out value="${bookDto.availableCopies}"/></strong> / <c:out value="${book.totalCopies}"/> bản
              <span class="badge ${bookDto.availableCopies > 0 ? 'bg-success' : 'bg-danger'}">
                <c:out value="${bookDto.availableCopies > 0 ? 'Còn sách' : 'Hết sách'}"/>
              </span>
            </dd>
            <dt class="col-sm-3">Mô tả</dt><dd class="col-sm-9"><c:out value="${book.description}"/></dd>
          </dl>
        </div></div>
        <div class="mt-3 d-flex flex-wrap gap-2">
          <c:if test="${sessionScope.sessionUser.roleName == 'ADMIN' || sessionScope.sessionUser.roleName == 'LIBRARIAN'}">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/books/edit?id=<c:out value='${book.id}'/>">
              <i class="bi bi-pencil"></i> Sửa sách
            </a>
            <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/copies/list?bookId=<c:out value='${book.id}'/>">
              <i class="bi bi-stack"></i> Quản lý bản sao
            </a>
            <form action="${pageContext.request.contextPath}/books/delete" method="post" class="d-inline">
              <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
              <input type="hidden" name="id" value="<c:out value='${book.id}'/>">
              <button type="submit" class="btn btn-outline-danger" data-confirm="Xóa sách này? Sách sẽ bị xóa mềm, lịch sử mượn/trả vẫn được giữ.">
                <i class="bi bi-trash"></i> Xóa sách
              </button>
            </form>
          </c:if>
          <c:if test="${sessionScope.sessionUser.roleName == 'READER'}">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/catalog/detail?id=<c:out value='${book.id}'/>">
              <i class="bi bi-journal-arrow-up"></i> Đăng ký mượn
            </a>
          </c:if>
        </div>
      </div>
    </div>
    <div class="card mt-4">
      <div class="card-header">Bản sao của sách</div>
      <div class="card-body">
        <c:choose>
          <c:when test="${empty copies}">
            <p class="text-muted mb-0">Chưa có bản sao nào.</p>
          </c:when>
          <c:otherwise>
            <div class="table-responsive">
              <table class="table table-hover mb-0">
                <thead><tr><th>Mã bản sao</th><th>Mã vạch</th><th>Trạng thái</th><th>Ghi chú tình trạng</th></tr></thead>
                <tbody>
                  <c:forEach var="cp" items="${copies}">
                    <tr>
                      <td><c:out value="${cp.copyCode}"/></td>
                      <td><c:out value="${cp.barcode}"/></td>
                      <td><span class="badge bg-secondary"><c:out value="${cp.status}"/></span></td>
                      <td><c:out value="${cp.conditionNote}"/></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
