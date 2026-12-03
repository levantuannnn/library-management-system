<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-plus-lg"></i> Tạo phiếu mượn</h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/borrow/list">
    <i class="bi bi-arrow-left"></i> Về danh sách phiếu
  </a>
</div>
<div class="row justify-content-center">
  <div class="col-lg-8">
    <div class="card"><div class="card-body p-4">
      <div class="alert alert-info">
        <i class="bi bi-info-circle"></i>
        Nhập mã độc giả (id) và mã các bản sao còn trống (id của <code>book_copies</code>, phân tách bằng dấu phẩy).
        Tick “Cho mượn trực tiếp” để tạo phiếu và cho mượn ngay tại quầy, không qua bước duyệt.
      </div>
      <form action="${pageContext.request.contextPath}/borrow/create" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <div class="mb-3">
          <label for="readerId" class="form-label">Mã độc giả (id) <span class="text-danger">*</span></label>
          <input type="number" class="form-control" id="readerId" name="readerId" required placeholder="Ví dụ: 3">
          <div class="form-text">Tra cứu mã độc giả tại <a href="${pageContext.request.contextPath}/readers/list">Danh sách độc giả</a>.</div>
        </div>
        <div class="mb-3">
          <label for="copyIds" class="form-label">Mã bản sao <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="copyIds" name="copyIds" required placeholder="Ví dụ: 12, 15, 21">
        </div>
        <div class="mb-3">
          <label for="notes" class="form-label">Ghi chú</label>
          <textarea class="form-control" id="notes" name="notes" rows="3"></textarea>
        </div>
        <div class="form-check mb-3">
          <input class="form-check-input" type="checkbox" id="direct" name="direct" value="true">
          <label class="form-check-label" for="direct">Cho mượn trực tiếp tại quầy (không cần duyệt)</label>
        </div>
        <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Tạo phiếu mượn</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/borrow/list">Hủy</a>
      </form>
    </div></div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
