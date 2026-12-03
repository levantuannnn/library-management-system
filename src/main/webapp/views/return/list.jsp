<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-arrow-return-left"></i> Danh sách trả sách</h1>
  <c:if test="${sessionScope.sessionUser.roleName == 'ADMIN' || sessionScope.sessionUser.roleName == 'LIBRARIAN'}">
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/return">
      <i class="bi bi-search"></i> Trả sách nhanh
    </a>
  </c:if>
</div>
<div class="card mb-3">
  <div class="card-body">
    <form action="${pageContext.request.contextPath}/return/list" method="get" class="row g-2">
      <div class="col-md-6">
        <select class="form-select" name="status">
          <option value="BORROWED" ${param.status == 'BORROWED' || empty param.status ? 'selected' : ''}>Đang mượn (BORROWED)</option>
          <option value="OVERDUE" ${param.status == 'OVERDUE' ? 'selected' : ''}>Quá hạn (OVERDUE)</option>
          <option value="PARTIAL_RETURNED" ${param.status == 'PARTIAL_RETURNED' ? 'selected' : ''}>Trả một phần (PARTIAL_RETURNED)</option>
          <option value="RETURNED" ${param.status == 'RETURNED' ? 'selected' : ''}>Đã trả (RETURNED)</option>
        </select>
      </div>
      <div class="col-md-6">
        <button type="submit" class="btn btn-primary"><i class="bi bi-funnel"></i> Lọc</button>
      </div>
    </form>
  </div>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty result || empty result.items}">
        <div class="empty-state"><i class="bi bi-arrow-return-left"></i>Không có phiếu nào ở trạng thái đã chọn.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover">
            <thead><tr><th>Mã phiếu</th><th>Độc giả (id)</th><th>Trạng thái</th><th>Ngày mượn</th><th>Hạn trả</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="b" items="${result.items}">
                <tr>
                  <td><c:out value="${b.requestCode}"/></td>
                  <td><c:out value="${b.readerId}"/></td>
                  <td><span class="badge bg-secondary"><c:out value="${b.status}"/></span></td>
                  <td><c:out value="${b.borrowDate}"/></td>
                  <td><c:out value="${b.dueDate}"/></td>
                  <td class="text-nowrap">
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/borrow/detail?id=<c:out value='${b.id}'/>">Chi tiết</a>
                    <c:if test="${b.status == 'BORROWED' || b.status == 'OVERDUE' || b.status == 'PARTIAL_RETURNED'}">
                      <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/return/form?requestId=<c:out value='${b.id}'/>">Trả sách</a>
                    </c:if>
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
                  <a class="page-link" href="${pageContext.request.contextPath}/return/list?page=<c:out value='${p}'/>&amp;status=<c:out value='${param.status}'/>"><c:out value="${p}"/></a>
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
