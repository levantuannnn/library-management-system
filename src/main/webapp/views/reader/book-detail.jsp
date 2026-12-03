<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<c:choose>
  <c:when test="${empty bookDto}">
    <div class="empty-state card"><i class="bi bi-book"></i>Không tìm thấy sách.</div>
  </c:when>
  <c:otherwise>
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0"><c:out value="${book.title}"/></h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/catalog">
        <i class="bi bi-arrow-left"></i> Về tra cứu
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
            <dt class="col-sm-3">Số trang</dt><dd class="col-sm-9"><c:out value="${book.pages}"/></dd>
            <dt class="col-sm-3">Kho</dt><dd class="col-sm-9">
              Còn <strong><c:out value="${bookDto.availableCopies}"/></strong> / <c:out value="${book.totalCopies}"/> bản
            </dd>
            <dt class="col-sm-3">Mô tả</dt><dd class="col-sm-9"><c:out value="${book.description}"/></dd>
          </dl>
        </div></div>
        <div class="card mt-3">
          <div class="card-header">Đăng ký mượn sách này</div>
          <div class="card-body">
            <c:choose>
              <c:when test="${empty copies}">
                <p class="text-muted mb-0">Sách hiện chưa có bản sao nào trong kho.</p>
              </c:when>
              <c:otherwise>
                <form action="${pageContext.request.contextPath}/catalog/request" method="post" data-loading>
                  <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                  <input type="hidden" name="bookId" value="<c:out value='${book.id}'/>">
                  <div class="table-responsive">
                    <table class="table table-hover">
                      <thead><tr><th><input type="checkbox" data-check-all="input[name='copyIds']" aria-label="Chọn tất cả"></th><th>Mã bản sao</th><th>Mã vạch</th><th>Trạng thái</th></tr></thead>
                      <tbody>
                        <c:forEach var="cp" items="${copies}">
                          <tr>
                            <td>
                              <c:if test="${cp.status == 'AVAILABLE'}">
                                <input type="checkbox" name="copyIds" value="<c:out value='${cp.id}'/>">
                              </c:if>
                            </td>
                            <td><c:out value="${cp.copyCode}"/></td>
                            <td><c:out value="${cp.barcode}"/></td>
                            <td><span class="badge ${cp.status == 'AVAILABLE' ? 'bg-success' : 'bg-secondary'}"><c:out value="${cp.status}"/></span></td>
                          </tr>
                        </c:forEach>
                      </tbody>
                    </table>
                  </div>
                  <div class="mb-3">
                    <label for="notes" class="form-label">Ghi chú</label>
                    <textarea class="form-control" id="notes" name="notes" rows="2" placeholder="Ghi chú thêm cho thủ thư (không bắt buộc)"></textarea>
                  </div>
                  <button type="submit" class="btn btn-primary">
                    <i class="bi bi-send"></i> Gửi yêu cầu mượn
                  </button>
                </form>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
