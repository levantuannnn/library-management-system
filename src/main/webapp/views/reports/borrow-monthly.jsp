<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-calendar3"></i> Báo cáo mượn theo tháng</h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/reports">
    <i class="bi bi-arrow-left"></i> Về báo cáo tổng hợp
  </a>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty borrowByMonth}">
        <div class="empty-state"><i class="bi bi-calendar3"></i>Chưa có dữ liệu mượn theo tháng.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover">
            <thead><tr><th>Tháng</th><th class="text-end">Lượt mượn</th></tr></thead>
            <tbody>
              <c:forEach var="row" items="${borrowByMonth}">
                <tr>
                  <td><c:out value="${row.month}${row.label}${row.period}"/></td>
                  <td class="text-end"><c:out value="${row.count}${row.total}${row.borrowCount}"/></td>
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
