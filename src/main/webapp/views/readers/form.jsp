<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0">
    <i class="bi bi-person-badge"></i>
    <c:choose><c:when test="${not empty reader}">Sửa độc giả</c:when><c:otherwise>Thêm độc giả mới</c:otherwise></c:choose>
  </h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/readers/list">
    <i class="bi bi-arrow-left"></i> Về danh sách
  </a>
</div>
<div class="row justify-content-center">
  <div class="col-lg-8">
    <div class="card"><div class="card-body p-4">
      <c:choose>
        <c:when test="${not empty reader}">
          <form action="${pageContext.request.contextPath}/readers/edit" method="post" data-loading>
          <input type="hidden" name="id" value="<c:out value='${reader.id}'/>">
        </c:when>
        <c:otherwise>
          <form action="${pageContext.request.contextPath}/readers/create" method="post" data-loading>
        </c:otherwise>
      </c:choose>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <div class="row">
          <div class="col-md-6 mb-3">
            <label for="readerCode" class="form-label">Mã độc giả</label>
            <input type="text" class="form-control" id="readerCode" name="readerCode"
                   value="<c:out value='${reader.readerCode}'/>" placeholder="Để trống để tự sinh mã">
          </div>
          <div class="col-md-6 mb-3">
            <label for="fullName" class="form-label">Họ tên <span class="text-danger">*</span></label>
            <input type="text" class="form-control" id="fullName" name="fullName" required
                   value="<c:out value='${reader.fullName}'/>">
          </div>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label for="email" class="form-label">Email <span class="text-danger">*</span></label>
            <input type="email" class="form-control" id="email" name="email" required
                   value="<c:out value='${reader.email}'/>">
          </div>
          <div class="col-md-6 mb-3">
            <label for="phone" class="form-label">Số điện thoại</label>
            <input type="tel" class="form-control" id="phone" name="phone" value="<c:out value='${reader.phone}'/>">
          </div>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label for="dateOfBirth" class="form-label">Ngày sinh</label>
            <input type="date" class="form-control" id="dateOfBirth" name="dateOfBirth"
                   value="<c:out value='${reader.dateOfBirth}'/>">
          </div>
          <div class="col-md-6 mb-3">
            <label for="address" class="form-label">Địa chỉ</label>
            <input type="text" class="form-control" id="address" name="address" value="<c:out value='${reader.address}'/>">
          </div>
        </div>
        <c:if test="${empty reader}">
          <div class="row">
            <div class="col-md-6 mb-3">
              <label for="username" class="form-label">Tên đăng nhập <span class="text-danger">*</span></label>
              <input type="text" class="form-control" id="username" name="username" required>
            </div>
            <div class="col-md-6 mb-3">
              <label for="password" class="form-label">Mật khẩu <span class="text-danger">*</span></label>
              <input type="password" class="form-control" id="password" name="password" required minlength="8"
                     placeholder="Ít nhất 8 ký tự">
            </div>
          </div>
        </c:if>
        <div class="mb-3">
          <label for="status" class="form-label">Trạng thái</label>
          <select class="form-select" id="status" name="status">
            <option value="ACTIVE" ${reader.status == 'ACTIVE' || empty reader.status ? 'selected' : ''}>Đang hoạt động</option>
            <option value="LOCKED" ${reader.status == 'LOCKED' ? 'selected' : ''}>Đã khóa</option>
          </select>
        </div>
        <button type="submit" class="btn btn-primary">
          <i class="bi bi-check-lg"></i> <c:choose><c:when test="${not empty reader}">Cập nhật</c:when><c:otherwise>Tạo độc giả</c:otherwise></c:choose>
        </button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/readers/list">Hủy</a>
      </form>
    </div></div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
