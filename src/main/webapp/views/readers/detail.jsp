<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<c:choose>
  <c:when test="${empty reader}">
    <div class="empty-state card"><i class="bi bi-person-badge"></i>Không tìm thấy độc giả.</div>
  </c:when>
  <c:otherwise>
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0"><i class="bi bi-person-badge"></i> <c:out value="${reader.fullName}"/></h1>
      <div>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/readers/edit?id=<c:out value='${reader.id}'/>">
          <i class="bi bi-pencil"></i> Sửa
        </a>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/readers/list">
          <i class="bi bi-arrow-left"></i> Về danh sách
        </a>
      </div>
    </div>
    <div class="row g-4">
      <div class="col-lg-5">
        <div class="card"><div class="card-header">Thông tin độc giả</div><div class="card-body">
          <dl class="row mb-0">
            <dt class="col-sm-4">Mã độc giả</dt><dd class="col-sm-8"><c:out value="${reader.readerCode}"/></dd>
            <dt class="col-sm-4">Họ tên</dt><dd class="col-sm-8"><c:out value="${reader.fullName}"/></dd>
            <dt class="col-sm-4">Email</dt><dd class="col-sm-8"><c:out value="${reader.email}"/></dd>
            <dt class="col-sm-4">Điện thoại</dt><dd class="col-sm-8"><c:out value="${reader.phone}"/></dd>
            <dt class="col-sm-4">Địa chỉ</dt><dd class="col-sm-8"><c:out value="${reader.address}"/></dd>
            <dt class="col-sm-4">Ngày sinh</dt><dd class="col-sm-8"><c:out value="${reader.dateOfBirth}"/></dd>
            <dt class="col-sm-4">Ngày đăng ký</dt><dd class="col-sm-8"><c:out value="${reader.registeredDate}"/></dd>
            <dt class="col-sm-4">Trạng thái</dt><dd class="col-sm-8">
              <span class="badge ${reader.status == 'ACTIVE' ? 'bg-success' : 'bg-danger'}"><c:out value="${reader.status}"/></span>
            </dd>
          </dl>
          <hr>
          <form action="${pageContext.request.contextPath}/readers/set-status" method="post" class="d-inline">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="id" value="<c:out value='${reader.id}'/>">
            <c:choose>
              <c:when test="${reader.status == 'ACTIVE'}">
                <input type="hidden" name="status" value="LOCKED">
                <button type="submit" class="btn btn-warning" data-confirm="Khóa độc giả này? Độc giả bị khóa sẽ không được mượn sách.">
                  <i class="bi bi-lock"></i> Khóa độc giả
                </button>
              </c:when>
              <c:otherwise>
                <input type="hidden" name="status" value="ACTIVE">
                <button type="submit" class="btn btn-success"><i class="bi bi-unlock"></i> Mở khóa độc giả</button>
              </c:otherwise>
            </c:choose>
          </form>
          <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/borrow/list?readerId=<c:out value='${reader.id}'/>">Xem phiếu mượn</a>
        </div></div>
      </div>
      <div class="col-lg-7">
        <div class="card"><div class="card-header">Lịch sử mượn</div><div class="card-body">
          <c:choose>
            <c:when test="${empty history}">
              <p class="text-muted mb-0">Độc giả chưa có lịch sử mượn nào.</p>
            </c:when>
            <c:otherwise>
              <div class="table-responsive"><table class="table table-hover mb-0">
                <thead><tr><th>Mã phiếu</th><th>Trạng thái</th><th>Ngày yêu cầu</th><th>Hạn trả</th><th></th></tr></thead>
                <tbody>
                  <c:forEach var="b" items="${history}">
                    <tr>
                      <td><c:out value="${b.requestCode}"/></td>
                      <td><span class="badge bg-secondary"><c:out value="${b.status}"/></span></td>
                      <td><c:out value="${b.requestDate}"/></td>
                      <td><c:out value="${b.dueDate}"/></td>
                      <td><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/borrow/detail?id=<c:out value='${b.id}'/>">Chi tiết</a></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table></div>
            </c:otherwise>
          </c:choose>
        </div></div>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
