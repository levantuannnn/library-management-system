<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-gear"></i> Cài đặt hệ thống</h1>
</div>
<div class="row justify-content-center">
  <div class="col-lg-8">
    <div class="card">
      <div class="card-body p-4">
        <c:choose>
          <c:when test="${empty settings}">
            <div class="empty-state"><i class="bi bi-gear"></i>Chưa tải được cài đặt. Vui lòng kiểm tra kết nối cơ sở dữ liệu.</div>
          </c:when>
          <c:otherwise>
            <form action="${pageContext.request.contextPath}/admin/settings" method="post" data-loading>
              <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
              <div class="row">
                <div class="col-md-6 mb-3">
                  <label for="max_borrow_books" class="form-label">Số sách tối đa được mượn cùng lúc</label>
                  <input type="number" min="1" class="form-control" id="max_borrow_books" name="max_borrow_books"
                         value="<c:out value='${settings['max_borrow_books']}'/>" required>
                </div>
                <div class="col-md-6 mb-3">
                  <label for="borrow_days" class="form-label">Số ngày mượn chuẩn</label>
                  <input type="number" min="1" class="form-control" id="borrow_days" name="borrow_days"
                         value="<c:out value='${settings['borrow_days']}'/>" required>
                </div>
                <div class="col-md-6 mb-3">
                  <label for="max_renewals" class="form-label">Số lần gia hạn tối đa / cuốn</label>
                  <input type="number" min="0" class="form-control" id="max_renewals" name="max_renewals"
                         value="<c:out value='${settings['max_renewals']}'/>" required>
                </div>
                <div class="col-md-6 mb-3">
                  <label for="session_timeout_minutes" class="form-label">Thời gian timeout phiên (phút)</label>
                  <input type="number" min="5" class="form-control" id="session_timeout_minutes" name="session_timeout_minutes"
                         value="<c:out value='${settings['session_timeout_minutes']}'/>" required>
                </div>
                <div class="col-md-6 mb-3">
                  <label for="fine_per_day" class="form-label">Phí quá hạn (VNĐ/ngày/cuốn)</label>
                  <input type="number" min="0" class="form-control" id="fine_per_day" name="fine_per_day"
                         value="<c:out value='${settings['fine_per_day']}'/>" required>
                </div>
                <div class="col-md-6 mb-3">
                  <label for="fine_lost_book" class="form-label">Phí mất sách (VNĐ/cuốn)</label>
                  <input type="number" min="0" class="form-control" id="fine_lost_book" name="fine_lost_book"
                         value="<c:out value='${settings['fine_lost_book']}'/>" required>
                </div>
                <div class="col-md-6 mb-3">
                  <label for="fine_damaged_book" class="form-label">Phí hư hỏng sách (VNĐ/cuốn)</label>
                  <input type="number" min="0" class="form-control" id="fine_damaged_book" name="fine_damaged_book"
                         value="<c:out value='${settings['fine_damaged_book']}'/>" required>
                </div>
                <div class="col-md-6 mb-3 d-flex align-items-end">
                  <div class="form-check">
                    <input class="form-check-input" type="checkbox" id="allow_reader_registration"
                           name="allow_reader_registration" value="true"
                           ${settings['allow_reader_registration'] == 'true' ? 'checked' : ''}>
                    <label class="form-check-label" for="allow_reader_registration">
                      Cho phép khách tự đăng ký tài khoản độc giả
                    </label>
                  </div>
                </div>
              </div>
              <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Lưu cài đặt</button>
              <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/dashboard">Hủy</a>
            </form>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
