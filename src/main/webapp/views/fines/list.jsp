<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-cash-coin"></i> Quản lý phạt</h1>
</div>
<div class="card mb-3">
  <div class="card-body">
    <form action="${pageContext.request.contextPath}/fines/list" method="get" class="row g-2">
      <div class="col-md-6">
        <select class="form-select" name="status">
          <option value="">Tất cả trạng thái</option>
          <option value="UNPAID" ${param.status == 'UNPAID' ? 'selected' : ''}>Chưa trả (UNPAID)</option>
          <option value="PARTIAL" ${param.status == 'PARTIAL' ? 'selected' : ''}>Trả một phần (PARTIAL)</option>
          <option value="PAID" ${param.status == 'PAID' ? 'selected' : ''}>Đã trả (PAID)</option>
        </select>
      </div>
      <div class="col-md-6">
        <button type="submit" class="btn btn-primary"><i class="bi bi-funnel"></i> Lọc</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/fines/list">Đặt lại</a>
      </div>
    </form>
  </div>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty result || empty result.items}">
        <div class="empty-state"><i class="bi bi-cash-coin"></i>Không có khoản phạt nào.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover">
            <thead><tr><th>Mã phạt</th><th>Độc giả (id)</th><th>Loại</th><th>Số tiền</th><th>Đã trả</th><th>Trạng thái</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="f" items="${result.items}">
                <tr>
                  <td><c:out value="${f.id}"/></td>
                  <td><c:out value="${f.readerId}"/></td>
                  <td><span class="badge bg-secondary"><c:out value="${f.type}"/></span></td>
                  <td><fmt:formatNumber value="${f.amount}" type="number"/> đ</td>
                  <td><fmt:formatNumber value="${f.paidAmount}" type="number"/> đ</td>
                  <td><span class="badge ${f.status == 'PAID' ? 'bg-success' : (f.status == 'PARTIAL' ? 'bg-warning' : 'bg-danger')}"><c:out value="${f.status}"/></span></td>
                  <td>
                    <c:if test="${f.status != 'PAID'}">
                      <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/fines/pay?fineId=<c:out value='${f.id}'/>">Thu tiền</a>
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
                  <a class="page-link" href="${pageContext.request.contextPath}/fines/list?page=<c:out value='${p}'/>&amp;status=<c:out value='${param.status}'/>"><c:out value="${p}"/></a>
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
