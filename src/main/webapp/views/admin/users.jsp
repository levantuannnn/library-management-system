<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-people"></i> Quản lý người dùng</h1>
  <a class="btn btn-primary" href="${pageContext.request.contextPath}/readers/create">
    <i class="bi bi-plus-lg"></i> Thêm độc giả
  </a>
</div>
<div class="alert alert-info">
  <i class="bi bi-info-circle"></i>
  CONTRACT chưa có Service liệt kê tài khoản User, nên trang này hiển thị danh sách độc giả
  (nhóm người dùng chính của hệ thống). Tài khoản thủ thư/quản trị được quản lý trực tiếp trong cơ sở dữ liệu.
</div>
<div class="card mb-3">
  <div class="card-body">
    <form action="${pageContext.request.contextPath}/admin/users" method="get" class="row g-2">
      <div class="col-md-8">
        <input type="search" class="form-control" name="q" placeholder="Tìm theo tên, mã độc giả, email..."
               value="<c:out value='${param.q}'/>">
      </div>
      <div class="col-md-4">
        <button type="submit" class="btn btn-primary"><i class="bi bi-search"></i> Tìm kiếm</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/users">Đặt lại</a>
      </div>
    </form>
  </div>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty result || empty result.items}">
        <div class="empty-state"><i class="bi bi-people"></i>Chưa có độc giả nào.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover">
            <thead><tr><th>Mã</th><th>Họ tên</th><th>Email</th><th>Điện thoại</th><th>Trạng thái</th><th>Ngày đăng ký</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="r" items="${result.items}">
                <tr>
                  <td><c:out value="${r.readerCode}"/></td>
                  <td><c:out value="${r.fullName}"/></td>
                  <td><c:out value="${r.email}"/></td>
                  <td><c:out value="${r.phone}"/></td>
                  <td><span class="badge ${r.status == 'ACTIVE' ? 'bg-success' : 'bg-danger'}"><c:out value="${r.status}"/></span></td>
                  <td><c:out value="${r.registeredDate}"/></td>
                  <td class="text-nowrap">
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/readers/detail?id=<c:out value='${r.id}'/>">Chi tiết</a>
                    <form action="${pageContext.request.contextPath}/admin/users/set-status" method="post" class="d-inline">
                      <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                      <input type="hidden" name="id" value="<c:out value='${r.id}'/>">
                      <c:choose>
                        <c:when test="${r.status == 'ACTIVE'}">
                          <input type="hidden" name="status" value="LOCKED">
                          <button type="submit" class="btn btn-sm btn-outline-warning" data-confirm="Khóa tài khoản độc giả này? Độc giả bị khóa sẽ không được mượn sách.">Khóa</button>
                        </c:when>
                        <c:otherwise>
                          <input type="hidden" name="status" value="ACTIVE">
                          <button type="submit" class="btn btn-sm btn-outline-success">Mở khóa</button>
                        </c:otherwise>
                      </c:choose>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
        <c:if test="${result.totalPages > 1}">
          <nav aria-label="Phân trang">
            <ul class="pagination mb-0">
              <c:forEach var="p" begin="1" end="${result.totalPages}">
                <li class="page-item ${p == result.page ? 'active' : ''}">
                  <a class="page-link" href="${pageContext.request.contextPath}/admin/users?page=<c:out value='${p}'/>&amp;q=<c:out value='${param.q}'/>"><c:out value="${p}"/></a>
                </li>
              </c:forEach>
            </ul>
          </nav>
        </c:if>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
