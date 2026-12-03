<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-stack"></i> Bản sao — <c:out value="${bookDto.book.title}"/></h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/books/detail?id=<c:out value='${bookDto.book.id}'/>">
    <i class="bi bi-arrow-left"></i> Về chi tiết sách
  </a>
</div>
<c:if test="${sessionScope.sessionUser.roleName == 'ADMIN' || sessionScope.sessionUser.roleName == 'LIBRARIAN'}">
  <div class="card mb-4">
    <div class="card-header">Thêm bản sao mới</div>
    <div class="card-body">
      <form action="${pageContext.request.contextPath}/copies/create" method="post" data-loading class="row g-2">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <input type="hidden" name="bookId" value="<c:out value='${bookDto.book.id}'/>">
        <div class="col-md-3">
          <label for="copyCode" class="form-label">Mã bản sao <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="copyCode" name="copyCode" required placeholder="Ví dụ: BC001">
        </div>
        <div class="col-md-3">
          <label for="barcode" class="form-label">Mã vạch <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="barcode" name="barcode" required placeholder="Ví dụ: 97860001">
        </div>
        <div class="col-md-2">
          <label for="shelfId" class="form-label">Kệ sách</label>
          <select class="form-select" id="shelfId" name="shelfId">
            <option value="">— Chọn kệ —</option>
            <c:forEach var="s" items="${shelves}">
              <option value="<c:out value='${s.id}'/>"><c:out value="${s.code}"/> — <c:out value="${s.name}"/></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-md-2">
          <label for="acquiredDate" class="form-label">Ngày nhập</label>
          <input type="date" class="form-control" id="acquiredDate" name="acquiredDate">
        </div>
        <div class="col-md-2 d-flex align-items-end">
          <button type="submit" class="btn btn-primary w-100"><i class="bi bi-plus-lg"></i> Thêm bản sao</button>
        </div>
        <div class="col-md-6">
          <label for="conditionNote" class="form-label">Ghi chú tình trạng</label>
          <input type="text" class="form-control" id="conditionNote" name="conditionNote" placeholder="Ví dụ: Mới, bìa hơi sờn...">
        </div>
      </form>
    </div>
  </div>
</c:if>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty copies}">
        <div class="empty-state"><i class="bi bi-stack"></i>Chưa có bản sao nào cho sách này.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover">
            <thead><tr><th>Mã bản sao</th><th>Mã vạch</th><th>Kệ</th><th>Trạng thái</th><th>Ghi chú</th><th>Ngày nhập</th>
              <c:if test="${sessionScope.sessionUser.roleName == 'ADMIN' || sessionScope.sessionUser.roleName == 'LIBRARIAN'}"><th>Cập nhật trạng thái</th></c:if>
            </tr></thead>
            <tbody>
              <c:forEach var="cp" items="${copies}">
                <tr>
                  <td><c:out value="${cp.copyCode}"/></td>
                  <td><c:out value="${cp.barcode}"/></td>
                  <td><c:out value="${cp.shelfId}"/></td>
                  <td><span class="badge bg-secondary"><c:out value="${cp.status}"/></span></td>
                  <td><c:out value="${cp.conditionNote}"/></td>
                  <td><c:out value="${cp.acquiredDate}"/></td>
                  <c:if test="${sessionScope.sessionUser.roleName == 'ADMIN' || sessionScope.sessionUser.roleName == 'LIBRARIAN'}">
                    <td>
                      <form action="${pageContext.request.contextPath}/copies/update-status" method="post" class="d-flex gap-1">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="copyId" value="<c:out value='${cp.id}'/>">
                        <input type="hidden" name="bookId" value="<c:out value='${bookDto.book.id}'/>">
                        <select class="form-select form-select-sm" name="status" style="width:auto">
                          <option value="AVAILABLE" ${cp.status == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                          <option value="BORROWED" ${cp.status == 'BORROWED' ? 'selected' : ''}>BORROWED</option>
                          <option value="LOST" ${cp.status == 'LOST' ? 'selected' : ''}>LOST</option>
                          <option value="DAMAGED" ${cp.status == 'DAMAGED' ? 'selected' : ''}>DAMAGED</option>
                          <option value="MAINTENANCE" ${cp.status == 'MAINTENANCE' ? 'selected' : ''}>MAINTENANCE</option>
                        </select>
                        <button type="submit" class="btn btn-sm btn-outline-primary">Lưu</button>
                      </form>
                    </td>
                  </c:if>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
