<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-journal-arrow-up"></i> Phiếu mượn của tôi</h1>
  <div>
    <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/catalog">
      <i class="bi bi-search"></i> Tra cứu sách
    </a>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/borrow/create">
      <i class="bi bi-plus-lg"></i> Đăng ký mượn
    </a>
  </div>
</div>
<div class="card mb-3">
  <div class="card-body">
    <form action="${pageContext.request.contextPath}/borrow/list" method="get" class="row g-2">
      <div class="col-md-6">
        <select class="form-select" name="status">
          <option value="">Tất cả trạng thái</option>
          <c:forEach var="s" items="${['PENDING','APPROVED','REJECTED','BORROWED','RETURNED','PARTIAL_RETURNED','OVERDUE','CANCELLED']}">
            <option value="<c:out value='${s}'/>" ${param.status == s ? 'selected' : ''}><c:out value="${s}"/></option>
          </c:forEach>
        </select>
      </div>
      <div class="col-md-6">
        <button type="submit" class="btn btn-primary"><i class="bi bi-funnel"></i> Lọc</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/borrow/list">Đặt lại</a>
      </div>
    </form>
  </div>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty result || empty result.items}">
        <div class="empty-state"><i class="bi bi-journal-arrow-up"></i>Bạn chưa có phiếu mượn nào. Hãy tra cứu sách và đăng ký mượn.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover align-middle">
            <thead><tr><th>Mã phiếu</th><th>Trạng thái</th><th>Ngày yêu cầu</th><th>Ngày mượn</th><th>Hạn trả</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="b" items="${result.items}">
                <tr>
                  <td><c:out value="${b.requestCode}"/></td>
                  <td><span class="badge bg-secondary"><c:out value="${b.status}"/></span></td>
                  <td><c:out value="${b.requestDate}"/></td>
                  <td><c:out value="${b.borrowDate}"/></td>
                  <td><c:out value="${b.dueDate}"/></td>
                  <td class="text-nowrap">
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/borrow/detail?id=<c:out value='${b.id}'/>">Chi tiết</a>
                    <c:if test="${b.status == 'PENDING' || b.status == 'APPROVED'}">
                      <form action="${pageContext.request.contextPath}/borrow/cancel" method="post" class="d-inline">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="id" value="<c:out value='${b.id}'/>">
                        <button type="submit" class="btn btn-sm btn-outline-danger" data-confirm="Hủy yêu cầu mượn này?">Hủy</button>
                      </form>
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
                  <a class="page-link" href="${pageContext.request.contextPath}/borrow/list?page=<c:out value='${p}'/>&amp;status=<c:out value='${param.status}'/>"><c:out value="${p}"/></a>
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
