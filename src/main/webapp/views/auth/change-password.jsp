<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-key"></i> Đổi mật khẩu</h1>
</div>
<div class="row justify-content-center">
  <div class="col-md-6">
    <div class="card">
      <div class="card-body p-4">
        <form action="${pageContext.request.contextPath}/change-password" method="post" data-loading>
          <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
          <div class="mb-3">
            <label for="oldPassword" class="form-label">Mật khẩu hiện tại <span class="text-danger">*</span></label>
            <input type="password" class="form-control" id="oldPassword" name="oldPassword" required>
          </div>
          <div class="mb-3">
            <label for="newPassword" class="form-label">Mật khẩu mới <span class="text-danger">*</span></label>
            <input type="password" class="form-control" id="newPassword" name="newPassword" required minlength="8"
                   placeholder="Ít nhất 8 ký tự">
          </div>
          <div class="mb-3">
            <label for="confirmPassword" class="form-label">Nhập lại mật khẩu mới <span class="text-danger">*</span></label>
            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required minlength="8">
          </div>
          <button type="submit" class="btn btn-primary">
            <i class="bi bi-check-lg"></i> Đổi mật khẩu
          </button>
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/dashboard">Hủy</a>
        </form>
      </div>
    </div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
