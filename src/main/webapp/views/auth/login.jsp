<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="auth-wrapper">
  <div class="card auth-card shadow">
    <div class="card-body p-4">
      <div class="text-center mb-4">
        <i class="bi bi-book-half display-4 text-primary"></i>
        <h1 class="h4 mt-2">Đăng nhập</h1>
        <p class="text-muted small">Hệ thống Quản lý Thư viện</p>
      </div>
      <form action="${pageContext.request.contextPath}/login" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <div class="mb-3">
          <label for="username" class="form-label">Tên đăng nhập</label>
          <input type="text" class="form-control" id="username" name="username" required autofocus
                 value="<c:out value='${username}'/>" placeholder="Nhập tên đăng nhập">
        </div>
        <div class="mb-3">
          <label for="password" class="form-label">Mật khẩu</label>
          <input type="password" class="form-control" id="password" name="password" required
                 placeholder="Nhập mật khẩu">
        </div>
        <button type="submit" class="btn btn-primary w-100">
          <i class="bi bi-box-arrow-in-right"></i> Đăng nhập
        </button>
      </form>
      <hr>
      <p class="text-center small mb-0">
        Chưa có tài khoản?
        <a href="${pageContext.request.contextPath}/register">Đăng ký làm độc giả</a>
      </p>
      <p class="text-center small text-muted mt-2 mb-0">
        Tài khoản mẫu: admin / librarian1 / reader1 (mật khẩu xem trong seed.sql)
      </p>
    </div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
