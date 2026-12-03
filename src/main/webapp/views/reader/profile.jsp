<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-person"></i> Hồ sơ của tôi</h1>
</div>
<c:choose>
  <c:when test="${empty reader}">
    <div class="alert alert-warning">
      <i class="bi bi-exclamation-triangle"></i>
      Chưa có hồ sơ độc giả gắn với tài khoản này. Vui lòng liên hệ thủ thư.
    </div>
  </c:when>
  <c:otherwise>
    <div class="row g-4">
      <div class="col-lg-6">
        <div class="card"><div class="card-header">Cập nhật thông tin</div><div class="card-body">
          <form action="${pageContext.request.contextPath}/profile" method="post" data-loading>
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <div class="mb-3">
              <label for="fullName" class="form-label">Họ tên <span class="text-danger">*</span></label>
              <input type="text" class="form-control" id="fullName" name="fullName" required
                     value="<c:out value='${reader.fullName}'/>">
            </div>
            <div class="mb-3">
              <label for="email" class="form-label">Email <span class="text-danger">*</span></label>
              <input type="email" class="form-control" id="email" name="email" required
                     value="<c:out value='${reader.email}'/>">
            </div>
            <div class="mb-3">
              <label for="phone" class="form-label">Số điện thoại</label>
              <input type="tel" class="form-control" id="phone" name="phone" value="<c:out value='${reader.phone}'/>">
            </div>
            <div class="mb-3">
              <label for="dateOfBirth" class="form-label">Ngày sinh</label>
              <input type="date" class="form-control" id="dateOfBirth" name="dateOfBirth"
                     value="<c:out value='${reader.dateOfBirth}'/>">
            </div>
            <div class="mb-3">
              <label for="address" class="form-label">Địa chỉ</label>
              <input type="text" class="form-control" id="address" name="address" value="<c:out value='${reader.address}'/>">
            </div>
            <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Lưu thay đổi</button>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/change-password">Đổi mật khẩu</a>
          </form>
        </div></div>
      </div>
      <div class="col-lg-6">
        <div class="card"><div class="card-header">Thông tin tài khoản</div><div class="card-body">
          <dl class="row mb-0">
            <dt class="col-sm-4">Mã độc giả</dt><dd class="col-sm-8"><c:out value="${reader.readerCode}"/></dd>
            <dt class="col-sm-4">Tên đăng nhập</dt><dd class="col-sm-8"><c:out value="${sessionScope.sessionUser.username}"/></dd>
            <dt class="col-sm-4">Trạng thái</dt><dd class="col-sm-8">
              <span class="badge ${reader.status == 'ACTIVE' ? 'bg-success' : 'bg-danger'}"><c:out value="${reader.status}"/></span>
            </dd>
            <dt class="col-sm-4">Ngày đăng ký</dt><dd class="col-sm-8"><c:out value="${reader.registeredDate}"/></dd>
          </dl>
        </div></div>
        <div class="card mt-3"><div class="card-header">Lịch sử mượn gần đây</div><div class="card-body">
          <c:choose>
            <c:when test="${empty history}">
              <p class="text-muted mb-0">Bạn chưa có lịch sử mượn nào.</p>
            </c:when>
            <c:otherwise>
              <ul class="list-unstyled mb-0">
                <c:forEach var="b" items="${history}">
                  <li class="mb-2">
                    <a href="${pageContext.request.contextPath}/borrow/detail?id=<c:out value='${b.id}'/>"><c:out value="${b.requestCode}"/></a>
                    — <span class="badge bg-secondary"><c:out value="${b.status}"/></span>
                    <span class="text-muted small"><c:out value="${b.requestDate}"/></span>
                  </li>
                </c:forEach>
              </ul>
            </c:otherwise>
          </c:choose>
        </div></div>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
