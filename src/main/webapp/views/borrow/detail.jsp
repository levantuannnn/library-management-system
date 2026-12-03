<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<c:choose>
  <c:when test="${empty borrow}">
    <div class="empty-state card"><i class="bi bi-arrow-left-right"></i>Không tìm thấy phiếu mượn.</div>
  </c:when>
  <c:otherwise>
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0"><i class="bi bi-arrow-left-right"></i> Phiếu <c:out value="${borrow.requestCode}"/></h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/borrow/list">
        <i class="bi bi-arrow-left"></i> Về danh sách
      </a>
    </div>
    <div class="row g-4">
      <div class="col-lg-6">
        <div class="card"><div class="card-header">Thông tin phiếu</div><div class="card-body">
          <dl class="row mb-0">
            <dt class="col-sm-4">Mã phiếu</dt><dd class="col-sm-8"><c:out value="${borrow.requestCode}"/></dd>
            <dt class="col-sm-4">Trạng thái</dt><dd class="col-sm-8"><span class="badge bg-secondary"><c:out value="${borrow.status}"/></span></dd>
            <dt class="col-sm-4">Độc giả (id)</dt><dd class="col-sm-8">
              <c:choose>
                <c:when test="${not empty reader}">
                  <a href="${pageContext.request.contextPath}/readers/detail?id=<c:out value='${reader.id}'/>"><c:out value="${reader.fullName}"/></a>
                  (<c:out value="${reader.readerCode}"/>)
                </c:when>
                <c:otherwise><c:out value="${borrow.readerId}"/></c:otherwise>
              </c:choose>
            </dd>
            <dt class="col-sm-4">Ngày yêu cầu</dt><dd class="col-sm-8"><c:out value="${borrow.requestDate}"/></dd>
            <dt class="col-sm-4">Ngày duyệt</dt><dd class="col-sm-8"><c:out value="${borrow.approveDate}"/></dd>
            <dt class="col-sm-4">Ngày mượn</dt><dd class="col-sm-8"><c:out value="${borrow.borrowDate}"/></dd>
            <dt class="col-sm-4">Hạn trả</dt><dd class="col-sm-8"><c:out value="${borrow.dueDate}"/></dd>
            <dt class="col-sm-4">Ngày trả</dt><dd class="col-sm-8"><c:out value="${borrow.returnDate}"/></dd>
            <dt class="col-sm-4">Ghi chú</dt><dd class="col-sm-8"><c:out value="${borrow.notes}"/></dd>
          </dl>
        </div></div>
      </div>
      <div class="col-lg-6">
        <div class="card"><div class="card-header">Thao tác</div><div class="card-body d-grid gap-2">
          <c:if test="${sessionScope.sessionUser.roleName == 'ADMIN' || sessionScope.sessionUser.roleName == 'LIBRARIAN'}">
            <c:if test="${borrow.status == 'PENDING'}">
              <form action="${pageContext.request.contextPath}/borrow/approve" method="post">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="id" value="<c:out value='${borrow.id}'/>">
                <button type="submit" class="btn btn-success w-100"><i class="bi bi-check-lg"></i> Duyệt phiếu</button>
              </form>
              <form action="${pageContext.request.contextPath}/borrow/reject" method="post">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="id" value="<c:out value='${borrow.id}'/>">
                <div class="input-group">
                  <input type="text" class="form-control" name="reason" placeholder="Lý do từ chối">
                  <button type="submit" class="btn btn-danger" data-confirm="Từ chối phiếu này?">Từ chối</button>
                </div>
              </form>
            </c:if>
            <c:if test="${borrow.status == 'APPROVED'}">
              <form action="${pageContext.request.contextPath}/borrow/confirm" method="post">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <input type="hidden" name="id" value="<c:out value='${borrow.id}'/>">
                <button type="submit" class="btn btn-primary w-100"><i class="bi bi-check-lg"></i> Xác nhận cho mượn</button>
              </form>
            </c:if>
            <c:if test="${borrow.status == 'BORROWED' || borrow.status == 'OVERDUE' || borrow.status == 'PARTIAL_RETURNED'}">
              <a class="btn btn-outline-primary w-100" href="${pageContext.request.contextPath}/return/form?requestId=<c:out value='${borrow.id}'/>">
                <i class="bi bi-arrow-return-left"></i> Trả sách
              </a>
            </c:if>
          </c:if>
          <c:if test="${borrow.status == 'BORROWED'}">
            <form action="${pageContext.request.contextPath}/borrow/renew" method="post">
              <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
              <input type="hidden" name="requestId" value="<c:out value='${borrow.id}'/>">
              <div class="input-group">
                <input type="number" class="form-control" name="detailId" placeholder="Mã chi tiết phiếu (borrow_detail id)" required>
                <button type="submit" class="btn btn-outline-primary">Gia hạn cuốn này</button>
              </div>
              <div class="form-text">Chỉ gia hạn khi phiếu đang mượn, chưa quá hạn và chưa vượt số lần gia hạn tối đa.</div>
            </form>
          </c:if>
          <c:if test="${borrow.status == 'PENDING' || borrow.status == 'APPROVED'}">
            <form action="${pageContext.request.contextPath}/borrow/cancel" method="post">
              <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
              <input type="hidden" name="id" value="<c:out value='${borrow.id}'/>">
              <button type="submit" class="btn btn-outline-danger w-100" data-confirm="Hủy phiếu mượn này?">Hủy phiếu</button>
            </form>
          </c:if>
          <c:if test="${borrow.status != 'PENDING' && borrow.status != 'APPROVED' && borrow.status != 'BORROWED' && borrow.status != 'OVERDUE' && borrow.status != 'PARTIAL_RETURNED'}">
            <p class="text-muted mb-0">Phiếu đã kết thúc, không còn thao tác nào.</p>
          </c:if>
        </div></div>
      </div>
    </div>
    <div class="card mt-3"><div class="card-header">Sách trong phiếu</div><div class="card-body">
      <c:choose>
        <c:when test="${empty details}">
          <p class="text-muted mb-0">Phiếu chưa có chi tiết sách.</p>
        </c:when>
        <c:otherwise>
          <div class="table-responsive"><table class="table table-sm align-middle">
            <thead><tr><th>Mã chi tiết</th><th>Mã bản sao</th><th>Trạng thái</th><th>Hạn trả</th><th>Ngày trả</th><th>Gia hạn</th></tr></thead>
            <tbody>
              <c:forEach var="d" items="${details}">
                <tr>
                  <td><c:out value="${d.id}"/></td>
                  <td><c:out value="${d.bookCopyId}"/></td>
                  <td><span class="badge bg-secondary"><c:out value="${d.status}"/></span></td>
                  <td><c:out value="${d.dueDate}"/></td>
                  <td><c:out value="${d.returnDate}"/></td>
                  <td><c:out value="${d.renewedCount}"/></td>
                </tr>
              </c:forEach>
            </tbody>
          </table></div>
        </c:otherwise>
      </c:choose>
    </div></div>
  </c:otherwise>
</c:choose>
<%@ include file="../common/footer.jsp" %>
