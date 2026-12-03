<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-cash-coin"></i> Phạt của tôi</h1>
</div>
<c:if test="${not empty totalUnpaid}">
  <div class="alert ${totalUnpaid > 0 ? 'alert-warning' : 'alert-success'}">
    <i class="bi bi-cash-coin"></i>
    Tổng phạt chưa trả: <strong><fmt:formatNumber value="${totalUnpaid}" type="number"/> đ</strong>
    <c:if test="${totalUnpaid > 0}">
      — bạn cần thanh toán hết phạt trước khi được mượn sách mới.
    </c:if>
  </div>
</c:if>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty fines}">
        <div class="empty-state"><i class="bi bi-cash-coin"></i>Bạn không có khoản phạt nào. Tốt lắm!</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover">
            <thead><tr><th>Mã phạt</th><th>Loại</th><th>Số tiền</th><th>Đã trả</th><th>Còn lại</th><th>Trạng thái</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="f" items="${fines}">
                <tr>
                  <td><c:out value="${f.id}"/></td>
                  <td><span class="badge bg-secondary"><c:out value="${f.type}"/></span></td>
                  <td><fmt:formatNumber value="${f.amount}" type="number"/> đ</td>
                  <td><fmt:formatNumber value="${f.paidAmount}" type="number"/> đ</td>
                  <td><fmt:formatNumber value="${f.amount - f.paidAmount}" type="number"/> đ</td>
                  <td><span class="badge ${f.status == 'PAID' ? 'bg-success' : (f.status == 'PARTIAL' ? 'bg-warning' : 'bg-danger')}"><c:out value="${f.status}"/></span></td>
                  <td>
                    <c:if test="${f.status != 'PAID'}">
                      <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/fines/pay?fineId=<c:out value='${f.id}'/>">Thanh toán</a>
                    </c:if>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
