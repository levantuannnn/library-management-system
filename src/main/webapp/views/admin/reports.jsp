<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-bar-chart"></i> Báo cáo tổng hợp</h1>
  <div>
    <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/reports/monthly">
      <i class="bi bi-calendar3"></i> Mượn theo tháng
    </a>
    <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/reports/top-books">
      <i class="bi bi-trophy"></i> Sách mượn nhiều nhất
    </a>
  </div>
</div>
<c:choose>
  <c:when test="${empty stats}">
    <div class="empty-state card"><i class="bi bi-inbox"></i>Chưa có dữ liệu báo cáo.</div>
  </c:when>
  <c:otherwise>
    <div class="row g-3 mb-4">
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body">
        <div class="stat-value"><c:out value="${stats.totalBooks}"/></div><div class="stat-label">Tổng số sách</div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body">
        <div class="stat-value"><c:out value="${stats.totalCopies}"/></div><div class="stat-label">Tổng số bản sao</div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body">
        <div class="stat-value"><c:out value="${stats.borrowedBooks}"/></div><div class="stat-label">Sách đang mượn</div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body">
        <div class="stat-value"><fmt:formatNumber value="${stats.totalUnpaidFines}" type="number"/> đ</div><div class="stat-label">Phạt chưa thu</div>
      </div></div></div>
    </div>
    <div class="row g-3">
      <div class="col-lg-6">
        <div class="card"><div class="card-header">Lượt mượn 12 tháng gần nhất</div>
          <div class="card-body">
            <c:choose>
              <c:when test="${empty borrowByMonth}">
                <p class="text-muted mb-0">Chưa có dữ liệu mượn theo tháng.</p>
              </c:when>
              <c:otherwise>
                <div class="table-responsive">
                  <table class="table table-sm mb-0">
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
      </div>
      <div class="col-lg-6">
        <div class="card"><div class="card-header">Top sách được mượn nhiều nhất</div>
          <div class="card-body">
            <c:choose>
              <c:when test="${empty topBooks}">
                <p class="text-muted mb-0">Chưa có dữ liệu mượn sách.</p>
              </c:when>
              <c:otherwise>
                <ol class="mb-0">
                  <c:forEach var="b" items="${topBooks}">
                    <li class="mb-2">
                      <a href="${pageContext.request.contextPath}/books/detail?id=<c:out value='${b.book.id}'/>"><c:out value="${b.book.title}"/></a>
                      <span class="text-muted small"> — <c:out value="${b.categoryName}"/> — còn <c:out value="${b.availableCopies}"/> bản</span>
                    </li>
                  </c:forEach>
                </ol>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
