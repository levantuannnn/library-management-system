<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-speedometer2"></i> Xin chào, <c:out value="${sessionScope.sessionUser.fullName}"/></h1>
  <a class="btn btn-primary" href="${pageContext.request.contextPath}/catalog">
    <i class="bi bi-search"></i> Tra cứu sách
  </a>
</div>
<c:choose>
  <c:when test="${empty reader}">
    <div class="alert alert-warning">
      <i class="bi bi-exclamation-triangle"></i>
      Chưa có hồ sơ độc giả gắn với tài khoản này. Vui lòng liên hệ thủ thư để được cấp mã độc giả.
    </div>
  </c:when>
  <c:otherwise>
    <div class="row g-3 mb-4">
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-primary"><i class="bi bi-book"></i></div>
        <div><div class="stat-value"><c:out value="${stats.myBorrowed}"/></div><div class="stat-label">Sách đang mượn</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-danger"><i class="bi bi-exclamation-triangle"></i></div>
        <div><div class="stat-value"><c:out value="${stats.myOverdue}"/></div><div class="stat-label">Sách quá hạn</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-warning"><i class="bi bi-cash-coin"></i></div>
        <div><div class="stat-value"><fmt:formatNumber value="${stats.myUnpaidFines}" type="number"/> đ</div><div class="stat-label">Phạt chưa trả</div></div>
      </div></div></div>
      <div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body d-flex gap-3">
        <div class="stat-icon bg-info"><i class="bi bi-person-badge"></i></div>
        <div><div class="stat-value"><c:out value="${reader.readerCode}"/></div><div class="stat-label">Mã độc giả</div></div>
      </div></div></div>
    </div>
    <div class="row g-3">
      <div class="col-lg-8">
        <div class="card">
          <div class="card-header d-flex justify-content-between align-items-center">
            Phiếu mượn gần đây
            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/borrow/list">Xem tất cả</a>
          </div>
          <div class="card-body">
            <c:choose>
              <c:when test="${empty recentBorrows || empty recentBorrows.items}">
                <p class="text-muted mb-0">Bạn chưa có phiếu mượn nào. Hãy tra cứu sách và đăng ký mượn.</p>
              </c:when>
              <c:otherwise>
                <div class="table-responsive">
                  <table class="table table-hover mb-0">
                    <thead><tr><th>Mã phiếu</th><th>Trạng thái</th><th>Ngày yêu cầu</th><th>Hạn trả</th><th></th></tr></thead>
                    <tbody>
                      <c:forEach var="b" items="${recentBorrows.items}">
                        <tr>
                          <td><c:out value="${b.requestCode}"/></td>
                          <td><span class="badge bg-secondary"><c:out value="${b.status}"/></span></td>
                          <td><c:out value="${b.requestDate}"/></td>
                          <td><c:out value="${b.dueDate}"/></td>
                          <td><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/borrow/detail?id=<c:out value='${b.id}'/>">Chi tiết</a></td>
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
      <div class="col-lg-4">
        <div class="card">
          <div class="card-header">Hồ sơ của bạn</div>
          <div class="card-body">
            <p class="mb-1"><strong>Họ tên:</strong> <c:out value="${reader.fullName}"/></p>
            <p class="mb-1"><strong>Email:</strong> <c:out value="${reader.email}"/></p>
            <p class="mb-1"><strong>Điện thoại:</strong> <c:out value="${reader.phone}"/></p>
            <p class="mb-1"><strong>Trạng thái:</strong> <span class="badge ${reader.status == 'ACTIVE' ? 'bg-success' : 'bg-danger'}"><c:out value="${reader.status}"/></span></p>
            <p class="mb-3"><strong>Ngày đăng ký:</strong> <c:out value="${reader.registeredDate}"/></p>
            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/profile">Xem hồ sơ</a>
            <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/notifications/list">
              Thông báo <c:if test="${unreadCount > 0}"><span class="badge bg-danger"><c:out value="${unreadCount}"/></span></c:if>
            </a>
          </div>
        </div>
      </div>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
