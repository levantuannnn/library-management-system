<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="auth-wrapper">
  <div class="card auth-card auth-card-wide shadow">
    <div class="card-body p-4">
      <div class="text-center mb-4">
        <i class="bi bi-person-plus display-4 text-primary"></i>
        <h1 class="h4 mt-2">Đăng ký tài khoản độc giả</h1>
        <p class="text-muted small">Tạo tài khoản để tra cứu và đăng ký mượn sách trực tuyến.</p>
      </div>
      <form action="${pageContext.request.contextPath}/register" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <div class="row">
          <div class="col-md-6 mb-3">
            <label for="username" class="form-label">Tên đăng nhập <span class="text-danger">*</span></label>
            <input type="text" class="form-control" id="username" name="username" required
                   value="<c:out value='${username}'/>" placeholder="Ví dụ: vannguyen">
          </div>
          <div class="col-md-6 mb-3">
            <label for="fullName" class="form-label">Họ tên <span class="text-danger">*</span></label>
            <input type="text" class="form-control" id="fullName" name="fullName" required
                   value="<c:out value='${fullName}'/>" placeholder="Họ và tên đầy đủ">
          </div>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label for="email" class="form-label">Email <span class="text-danger">*</span></label>
            <input type="email" class="form-control" id="email" name="email" required
                   value="<c:out value='${email}'/>" placeholder="email@vidu.vn">
          </div>
          <div class="col-md-6 mb-3">
            <label for="phone" class="form-label">Số điện thoại</label>
            <input type="tel" class="form-control" id="phone" name="phone"
                   value="<c:out value='${phone}'/>" placeholder="09xxxxxxxx">
          </div>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label for="dateOfBirth" class="form-label">Ngày sinh</label>
            <input type="date" class="form-control" id="dateOfBirth" name="dateOfBirth">
          </div>
          <div class="col-md-6 mb-3">
            <label for="address" class="form-label">Địa chỉ</label>
            <input type="text" class="form-control" id="address" name="address"
                   value="<c:out value='${address}'/>" placeholder="Địa chỉ liên hệ">
          </div>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label for="password" class="form-label">Mật khẩu <span class="text-danger">*</span></label>
            <input type="password" class="form-control" id="password" name="password" required minlength="8"
                   placeholder="Ít nhất 8 ký tự">
          </div>
          <div class="col-md-6 mb-3">
            <label for="confirmPassword" class="form-label">Nhập lại mật khẩu <span class="text-danger">*</span></label>
            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required minlength="8"
                   placeholder="Nhập lại mật khẩu">
          </div>
        </div>
        <button type="submit" class="btn btn-primary w-100">
          <i class="bi bi-person-plus"></i> Đăng ký
        </button>
      </form>
      <hr>
      <p class="text-center small mb-0">
        Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
      </p>
    </div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
