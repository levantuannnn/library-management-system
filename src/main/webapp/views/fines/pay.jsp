<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-cash-coin"></i> Thanh toán phạt</h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/fines/list">
    <i class="bi bi-arrow-left"></i> Về danh sách phạt
  </a>
</div>
<c:choose>
  <c:when test="${empty fine}">
    <div class="empty-state card"><i class="bi bi-cash-coin"></i>Không tìm thấy khoản phạt.</div>
  </c:when>
  <c:otherwise>
    <div class="row justify-content-center">
      <div class="col-lg-6">
        <div class="card"><div class="card-body p-4">
          <dl class="row">
            <dt class="col-sm-4">Mã phạt</dt><dd class="col-sm-8"><c:out value="${fine.id}"/></dd>
            <dt class="col-sm-4">Loại phạt</dt><dd class="col-sm-8"><span class="badge bg-secondary"><c:out value="${fine.type}"/></span></dd>
            <dt class="col-sm-4">Độc giả (id)</dt><dd class="col-sm-8"><c:out value="${fine.readerId}"/></dd>
            <dt class="col-sm-4">Số tiền phạt</dt><dd class="col-sm-8"><fmt:formatNumber value="${fine.amount}" type="number"/> đ</dd>
            <dt class="col-sm-4">Đã trả</dt><dd class="col-sm-8"><fmt:formatNumber value="${fine.paidAmount}" type="number"/> đ</dd>
            <dt class="col-sm-4">Còn phải trả</dt><dd class="col-sm-8"><strong><fmt:formatNumber value="${fine.amount - fine.paidAmount}" type="number"/> đ</strong></dd>
            <dt class="col-sm-4">Trạng thái</dt><dd class="col-sm-8"><span class="badge bg-secondary"><c:out value="${fine.status}"/></span></dd>
          </dl>
          <c:choose>
            <c:when test="${fine.status == 'PAID'}">
              <div class="alert alert-success mb-0">Khoản phạt này đã được thanh toán đủ.</div>
            </c:when>
            <c:otherwise>
              <form action="${pageContext.request.contextPath}/fines/pay" method="post" data-loading>
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="fineId" value="<c:out value='${fine.id}'/>">
                <div class="mb-3">
                  <label for="amount" class="form-label">Số tiền thanh toán (VNĐ) <span class="text-danger">*</span></label>
                  <input type="number" min="1" step="1" class="form-control" id="amount" name="amount" required
                         value="<c:out value='${fine.amount - fine.paidAmount}'/>">
                </div>
                <div class="mb-3">
                  <label for="paymentMethod" class="form-label">Phương thức thanh toán</label>
                  <select class="form-select" id="paymentMethod" name="paymentMethod">
                    <option value="CASH">Tiền mặt</option>
                    <option value="BANK_TRANSFER">Chuyển khoản</option>
                    <option value="CARD">Thẻ</option>
                    <option value="EWALLET">Ví điện tử</option>
                  </select>
                </div>
                <div class="mb-3">
                  <label for="note" class="form-label">Ghi chú</label>
                  <input type="text" class="form-control" id="note" name="note" placeholder="Ghi chú (không bắt buộc)">
                </div>
                <button type="submit" class="btn btn-primary w-100"><i class="bi bi-check-lg"></i> Xác nhận thanh toán</button>
              </form>
            </c:otherwise>
          </c:choose>
        </div></div>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
