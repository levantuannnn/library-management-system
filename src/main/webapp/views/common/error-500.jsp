<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ include file="header.jsp" %>
<div class="container py-5">
  <div class="row justify-content-center">
    <div class="col-md-6 text-center">
      <i class="bi bi-exclamation-triangle display-1 text-warning"></i>
      <h1 class="mt-3">500 — Lỗi hệ thống</h1>
      <p class="text-muted">Đã xảy ra lỗi không mong muốn. Vui lòng thử lại sau hoặc liên hệ quản trị viên.</p>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/dashboard">
        <i class="bi bi-house"></i> Về trang chủ
      </a>
    </div>
  </div>
</div>
<%@ include file="footer.jsp" %>
