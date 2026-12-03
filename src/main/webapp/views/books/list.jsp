<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-book"></i> Danh sách sách</h1>
  <c:if test="${sessionScope.sessionUser.roleName == 'ADMIN' || sessionScope.sessionUser.roleName == 'LIBRARIAN'}">
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/books/create">
      <i class="bi bi-plus-lg"></i> Thêm sách
    </a>
  </c:if>
</div>
<div class="card mb-3">
  <div class="card-body">
    <form action="${pageContext.request.contextPath}/books/list" method="get" class="row g-2">
      <div class="col-md-4">
        <input type="search" class="form-control" name="q" placeholder="Tìm theo tên sách, ISBN..."
               value="<c:out value='${param.q}'/>">
      </div>
      <div class="col-md-2">
        <select class="form-select" name="categoryId">
          <option value="">Tất cả thể loại</option>
          <c:forEach var="c" items="${categories}">
            <option value="<c:out value='${c.id}'/>" ${param.categoryId == c.id ? 'selected' : ''}><c:out value="${c.name}"/></option>
          </c:forEach>
        </select>
      </div>
      <div class="col-md-2">
        <select class="form-select" name="authorId">
          <option value="">Tất cả tác giả</option>
          <c:forEach var="a" items="${authors}">
            <option value="<c:out value='${a.id}'/>" ${param.authorId == a.id ? 'selected' : ''}><c:out value="${a.name}"/></option>
          </c:forEach>
        </select>
      </div>
      <div class="col-md-2">
        <select class="form-select" name="sortBy">
          <option value="">Sắp xếp mặc định</option>
          <option value="title" ${param.sortBy == 'title' ? 'selected' : ''}>Tên A–Z</option>
          <option value="publishedYear" ${param.sortBy == 'publishedYear' ? 'selected' : ''}>Năm xuất bản</option>
        </select>
      </div>
      <div class="col-md-2">
        <button type="submit" class="btn btn-primary w-100"><i class="bi bi-search"></i> Tìm</button>
      </div>
    </form>
  </div>
</div>
<c:choose>
  <c:when test="${empty result || empty result.items}">
    <div class="empty-state card"><i class="bi bi-book"></i>Không tìm thấy sách nào phù hợp.</div>
  </c:when>
  <c:otherwise>
    <div class="row g-3">
      <c:forEach var="dto" items="${result.items}">
        <div class="col-6 col-md-4 col-lg-3">
          <div class="card h-100">
            <c:choose>
              <c:when test="${not empty dto.book.coverImage}">
                <img src="${pageContext.request.contextPath}/<c:out value='${dto.book.coverImage}'/>" class="book-cover" alt="Bìa sách <c:out value='${dto.book.title}'/>">
              </c:when>
              <c:otherwise>
                <div class="book-cover book-cover-placeholder"><i class="bi bi-book"></i></div>
              </c:otherwise>
            </c:choose>
            <div class="card-body d-flex flex-column">
              <h5 class="card-title"><c:out value="${dto.book.title}"/></h5>
              <p class="card-text text-muted small mb-1"><c:out value="${dto.authorNames}"/></p>
              <p class="card-text small mb-2">
                <span class="badge bg-light text-dark"><c:out value="${dto.categoryName}"/></span>
                <span class="badge ${dto.availableCopies > 0 ? 'bg-success' : 'bg-danger'}">
                  Còn <c:out value="${dto.availableCopies}"/> bản
                </span>
              </p>
              <a class="btn btn-sm btn-outline-primary mt-auto" href="${pageContext.request.contextPath}/books/detail?id=<c:out value='${dto.book.id}'/>">Chi tiết</a>
            </div>
          </div>
        </div>
      </c:forEach>
    </div>
    <c:if test="${result.totalPages > 1}">
      <nav aria-label="Phân trang" class="mt-4">
        <ul class="pagination justify-content-center">
          <c:forEach var="p" begin="1" end="${result.totalPages}">
            <li class="page-item ${p == result.page ? 'active' : ''}">
              <a class="page-link" href="${pageContext.request.contextPath}/books/list?page=<c:out value='${p}'/>&amp;q=<c:out value='${param.q}'/>&amp;categoryId=<c:out value='${param.categoryId}'/>&amp;authorId=<c:out value='${param.authorId}'/>&amp;sortBy=<c:out value='${param.sortBy}'/>"><c:out value="${p}"/></a>
            </li>
          </c:forEach>
        </ul>
      </nav>
    </c:if>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
