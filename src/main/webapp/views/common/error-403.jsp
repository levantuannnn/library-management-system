<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jsp" %>
<div class="container py-5">
  <div class="row justify-content-center">
    <div class="col-md-6 text-center">
      <i class="bi bi-shield-lock display-1 text-muted"></i>
      <h1 class="mt-3">403 — Không có quyền truy cập</h1>
      <p class="text-muted">Bạn không có quyền xem trang này. Vui lòng đăng nhập bằng tài khoản phù hợp.</p>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/dashboard">
        <i class="bi bi-house"></i> Về trang chủ
      </a>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
    </div>
  </div>
</div>
<%@ include file="footer.jsp" %>
