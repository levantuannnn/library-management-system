<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-arrow-return-left"></i> Trả sách</h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/return/list">
    <i class="bi bi-arrow-left"></i> Về danh sách
  </a>
</div>
<c:choose>
  <c:when test="${empty borrow}">
    <div class="empty-state card"><i class="bi bi-arrow-return-left"></i>Không tìm thấy phiếu mượn.</div>
  </c:when>
  <c:otherwise>
    <div class="row g-4">
      <div class="col-lg-5">
        <div class="card"><div class="card-header">Phiếu <c:out value="${borrow.requestCode}"/></div><div class="card-body">
          <dl class="row mb-0">
            <dt class="col-sm-4">Trạng thái</dt><dd class="col-sm-8"><span class="badge bg-secondary"><c:out value="${borrow.status}"/></span></dd>
            <dt class="col-sm-4">Độc giả (id)</dt><dd class="col-sm-8"><c:out value="${borrow.readerId}"/></dd>
            <dt class="col-sm-4">Ngày mượn</dt><dd class="col-sm-8"><c:out value="${borrow.borrowDate}"/></dd>
            <dt class="col-sm-4">Hạn trả</dt><dd class="col-sm-8"><c:out value="${borrow.dueDate}"/></dd>
            <dt class="col-sm-4">Ghi chú</dt><dd class="col-sm-8"><c:out value="${borrow.notes}"/></dd>
          </dl>
        </div></div>
      </div>
      <div class="col-lg-7">
        <div class="card"><div class="card-header">Trả một phần</div><div class="card-body">
          <div class="alert alert-info">
            <i class="bi bi-info-circle"></i>
            Chọn các cuốn cần trả bên dưới (chỉ liệt kê cuốn đang mượn/quá hạn).
            Phí quá hạn (nếu có) được tính theo số ngày trễ &times; phí/ngày trong cài đặt.
          </div>
          <form action="${pageContext.request.contextPath}/return/submit" method="post" data-loading>
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="requestId" value="<c:out value='${borrow.id}'/>">
            <c:choose>
              <c:when test="${not empty details}">
                <div class="mb-3">
                  <label class="form-label">Chọn cuốn cần trả <span class="text-danger">*</span></label>
                  <c:forEach var="d" items="${details}">
                    <c:if test="${d.status == 'BORROWED' || d.status == 'OVERDUE'}">
                      <div class="form-check">
                        <input class="form-check-input" type="checkbox" name="detailIds" value="<c:out value='${d.id}'/>" id="detail-<c:out value='${d.id}'/>">
                        <label class="form-check-label" for="detail-<c:out value='${d.id}'/>">
                          Chi tiết #<c:out value="${d.id}"/> — bản sao #<c:out value="${d.bookCopyId}"/> (hạn trả <c:out value="${d.dueDate}"/>)
                        </label>
                      </div>
                    </c:if>
                  </c:forEach>
                </div>
              </c:when>
              <c:otherwise>
                <div class="mb-3">
                  <label for="detailIds" class="form-label">Mã chi tiết phiếu cần trả <span class="text-danger">*</span></label>
                  <input type="text" class="form-control" id="detailIds" name="detailIds" required placeholder="Ví dụ: 21, 22">
                </div>
              </c:otherwise>
            </c:choose>
            <div class="mb-3">
              <label for="condition" class="form-label">Tình trạng khi trả</label>
              <select class="form-select" id="condition" name="condition">
                <option value="GOOD">Tốt (GOOD)</option>
                <option value="DAMAGED">Hư hỏng (DAMAGED) — phát sinh phí hư hỏng</option>
                <option value="LOST">Mất sách (LOST) — phát sinh phí mất sách</option>
              </select>
            </div>
            <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Xác nhận trả sách</button>
          </form>
        </div></div>
        <div class="card mt-3"><div class="card-header">Trả toàn bộ</div><div class="card-body">
          <p class="text-muted">Trả tất cả các cuốn còn đang mượn của phiếu này với tình trạng tốt.</p>
          <form action="${pageContext.request.contextPath}/return/return-all" method="post">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="requestId" value="<c:out value='${borrow.id}'/>">
            <button type="submit" class="btn btn-success" data-confirm="Trả toàn bộ sách của phiếu này?">
              <i class="bi bi-check-all"></i> Trả toàn bộ
            </button>
          </form>
        </div></div>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
