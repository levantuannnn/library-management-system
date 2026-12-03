<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-arrow-return-left"></i> Trả sách nhanh</h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/return/list">
    <i class="bi bi-list"></i> Danh sách phiếu đang mượn
  </a>
</div>
<div class="row justify-content-center">
  <div class="col-lg-6">
    <div class="card"><div class="card-body p-4">
      <form action="${pageContext.request.contextPath}/return/form" method="get">
        <div class="mb-3">
          <label for="requestId" class="form-label">Mã phiếu mượn (id) <span class="text-danger">*</span></label>
          <input type="number" class="form-control" id="requestId" name="requestId" required
                 placeholder="Ví dụ: 5">
          <div class="form-text">Nhập id của phiếu đang ở trạng thái BORROWED / OVERDUE / PARTIAL_RETURNED.</div>
        </div>
        <button type="submit" class="btn btn-primary"><i class="bi bi-search"></i> Mở form trả sách</button>
      </form>
    </div></div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
