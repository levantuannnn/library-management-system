<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-speedometer2"></i> Bảng điều khiển thủ thư</h1>
  <div>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/borrow/create">
      <i class="bi bi-plus-lg"></i> Tạo phiếu mượn
    </a>
    <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/return/list">
      <i class="bi bi-arrow-return-left"></i> Trả sách
    </a>
  </div>
</div>
<c:choose>
  <c:when test="${empty stats}">
    <div class="empty-state card"><i class="bi bi-inbox"></i>Chưa có dữ liệu thống kê. Vui lòng kiểm tra kết nối cơ sở dữ liệu.</div>
  </c:when>
  <c:otherwise>
    <div class="row g-3 mb-4">
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-primary"><i class="bi bi-book"></i></div>
        <div><div class="stat-value"><c:out value="${stats.totalBooks}"/></div><div class="stat-label">Tổng số sách</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-success"><i class="bi bi-check-circle"></i></div>
        <div><div class="stat-value"><c:out value="${stats.availableBooks}"/></div><div class="stat-label">Bản sao còn trống</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-warning"><i class="bi bi-clock-history"></i></div>
        <div><div class="stat-value"><c:out value="${stats.pendingRequests}"/></div><div class="stat-label">Yêu cầu chờ duyệt</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-danger"><i class="bi bi-exclamation-triangle"></i></div>
        <div><div class="stat-value"><c:out value="${stats.overdueBooks}"/></div><div class="stat-label">Quá hạn</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-info"><i class="bi bi-journal-arrow-up"></i></div>
        <div><div class="stat-value"><c:out value="${stats.todayBorrows}"/></div><div class="stat-label">Mượn hôm nay</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-success"><i class="bi bi-journal-arrow-down"></i></div>
        <div><div class="stat-value"><c:out value="${stats.todayReturns}"/></div><div class="stat-label">Trả hôm nay</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-secondary"><i class="bi bi-people"></i></div>
        <div><div class="stat-value"><c:out value="${stats.totalReaders}"/></div><div class="stat-label">Độc giả</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-danger"><i class="bi bi-cash-coin"></i></div>
        <div><div class="stat-value"><fmt:formatNumber value="${stats.totalUnpaidFines}" type="number"/> đ</div><div class="stat-label">Phạt chưa thu</div></div>
      </div></div></div>
    </div>
    <div class="row g-3">
      <div class="col-lg-8">
        <div class="card"><div class="card-header">Lượt mượn theo tháng</div>
          <div class="card-body"><canvas id="borrowChart" height="120"></canvas></div>
        </div>
      </div>
      <div class="col-lg-4">
        <div class="card"><div class="card-header">Sách được mượn nhiều nhất</div>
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
                      <span class="text-muted small"> — còn <c:out value="${b.availableCopies}"/> bản</span>
                    </li>
                  </c:forEach>
                </ol>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
    <script>
      document.addEventListener("DOMContentLoaded", function () {
        var ctx = document.getElementById("borrowChart");
        if (ctx && window.Chart) {
          new Chart(ctx, {
            type: "bar",
            data: {
              labels: [<c:out value="${chartLabels}" escapeXml="false"/>],
              datasets: [{ label: "Lượt mượn", data: [<c:out value="${chartData}" escapeXml="false"/>],
                           backgroundColor: "#1d4ed8", borderRadius: 6 }]
            },
            options: { responsive: true, plugins: { legend: { display: false } },
                       scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }
          });
        }
      });
    </script>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
