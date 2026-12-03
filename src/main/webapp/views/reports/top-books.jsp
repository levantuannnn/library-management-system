<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-trophy"></i> Sách được mượn nhiều nhất</h1>
  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/reports">
    <i class="bi bi-arrow-left"></i> Về báo cáo tổng hợp
  </a>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty topBooks}">
        <div class="empty-state"><i class="bi bi-trophy"></i>Chưa có dữ liệu mượn sách.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table table-hover">
            <thead><tr><th>#</th><th>Sách</th><th>Thể loại</th><th>Tác giả</th><th>Còn trống</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="b" items="${topBooks}" varStatus="st">
                <tr>
                  <td><c:out value="${st.count}"/></td>
                  <td><c:out value="${b.book.title}"/></td>
                  <td><c:out value="${b.categoryName}"/></td>
                  <td><c:out value="${b.authorNames}"/></td>
                  <td><c:out value="${b.availableCopies}"/> / <c:out value="${b.book.totalCopies}"/></td>
                  <td><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/books/detail?id=<c:out value='${b.book.id}'/>">Chi tiết</a></td>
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
