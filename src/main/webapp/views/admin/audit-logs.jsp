<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-journal-text"></i> Nhật ký hệ thống</h1>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty logs}">
        <div class="empty-state">
          <i class="bi bi-journal-text"></i>
          Chưa có dữ liệu nhật ký để hiển thị.
        </div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive"><table class="table table-sm align-middle">
          <thead><tr><th>#</th><th>Người dùng</th><th>Hành động</th><th>Đối tượng</th><th>Chi tiết</th><th>IP</th><th>Thời gian</th></tr></thead>
          <tbody>
            <c:forEach var="log" items="${logs}">
              <tr>
                <td><c:out value="${log.id}"/></td>
                <td><c:out value="${log.userId}"/></td>
                <td><code><c:out value="${log.action}"/></code></td>
                <td><c:out value="${log.entityType}"/> #<c:out value="${log.entityId}"/></td>
                <td><c:out value="${log.details}"/></td>
                <td><c:out value="${log.ipAddress}"/></td>
                <td><c:out value="${log.createdAt}"/></td>
              </tr>
            </c:forEach>
          </tbody>
        </table></div>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
