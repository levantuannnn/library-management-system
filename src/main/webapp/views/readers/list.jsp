<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-person-badge"></i> Danh sách độc giả</h1>
  <a class="btn btn-primary" href="${pageContext.request.contextPath}/readers/create">
    <i class="bi bi-plus-lg"></i> Thêm độc giả
  </a>
</div>
<div class="card mb-3">
  <div class="card-body">
    <form action="${pageContext.request.contextPath}/readers/list" method="get" class="row g-2">
      <div class="col-md-8">
        <input type="search" class="form-control" name="q" placeholder="Tìm theo tên, mã độc giả, email..."
               value="<c:out value='${param.q}'/>">
      </div>
      <div class="col-md-4">
        <button type="submit" class="btn btn-primary"><i class="bi bi-search"></i> Tìm kiếm</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/readers/list">Đặt lại</a>
      </div>
    </form>
  </div>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty result || empty result.items}">
        <div class="empty-state"><i class="bi bi-person-badge"></i>Không tìm thấy độc giả nào.</div>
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
                    <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/readers/edit?id=<c:out value='${r.id}'/>">Sửa</a>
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
                  <a class="page-link" href="${pageContext.request.contextPath}/readers/list?page=<c:out value='${p}'/>&amp;q=<c:out value='${param.q}'/>"><c:out value="${p}"/></a>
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
