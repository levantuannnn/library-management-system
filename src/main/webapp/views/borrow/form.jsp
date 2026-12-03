<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-journal-arrow-up"></i> Đăng ký mượn sách</h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/catalog">
    <i class="bi bi-search"></i> Tra cứu sách
  </a>
</div>
<div class="row justify-content-center">
  <div class="col-lg-8">
    <div class="card"><div class="card-body p-4">
      <div class="alert alert-info">
        <i class="bi bi-info-circle"></i>
        Nhập mã các bản sao còn trống (id của <code>book_copies</code>, phân tách bằng dấu phẩy).
        Bạn có thể xem mã bản sao ở trang chi tiết sách trong mục Tra cứu.
      </div>
      <form action="${pageContext.request.contextPath}/borrow/create" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <div class="mb-3">
          <label for="copyIds" class="form-label">Mã bản sao muốn mượn <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="copyIds" name="copyIds" required
                 placeholder="Ví dụ: 12, 15, 21">
          <div class="form-text">Tối đa theo cấu hình hệ thống (mặc định 5 cuốn đang mượn cùng lúc).</div>
        </div>
        <div class="mb-3">
          <label for="notes" class="form-label">Ghi chú</label>
          <textarea class="form-control" id="notes" name="notes" rows="3" placeholder="Ghi chú thêm cho thủ thư (không bắt buộc)"></textarea>
        </div>
        <button type="submit" class="btn btn-primary"><i class="bi bi-send"></i> Gửi yêu cầu mượn</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/borrow/list">Hủy</a>
      </form>
    </div></div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
