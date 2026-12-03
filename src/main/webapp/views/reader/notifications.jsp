<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-bell"></i> Thông báo của tôi</h1>
  <div>
    <a class="btn btn-outline-primary ${unreadOnly ? 'active' : ''}" href="${pageContext.request.contextPath}/notifications/list?unreadOnly=true">Chưa đọc</a>
    <a class="btn btn-outline-secondary ${not unreadOnly ? 'active' : ''}" href="${pageContext.request.contextPath}/notifications/list">Tất cả</a>
  </div>
</div>
<div class="card">
  <div class="card-body">
    <c:choose>
      <c:when test="${empty notifications}">
        <div class="empty-state"><i class="bi bi-bell"></i>Không có thông báo nào.</div>
      </c:when>
      <c:otherwise>
        <div class="list-group list-group-flush">
          <c:forEach var="n" items="${notifications}">
            <div class="list-group-item ${n.read ? '' : 'list-group-item-primary'}">
              <div class="d-flex w-100 justify-content-between">
                <h5 class="mb-1"><c:out value="${n.title}"/></h5>
                <small class="text-muted"><c:out value="${n.createdAt}"/></small>
              </div>
              <p class="mb-1"><c:out value="${n.message}"/></p>
              <div class="d-flex gap-2 align-items-center">
                <span class="badge bg-secondary"><c:out value="${n.type}"/></span>
                <c:if test="${not n.read}">
                  <form action="${pageContext.request.contextPath}/notifications/mark-read" method="post" class="d-inline">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <input type="hidden" name="id" value="<c:out value='${n.id}'/>">
                    <button type="submit" class="btn btn-sm btn-outline-primary">Đánh dấu đã đọc</button>
                  </form>
                </c:if>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
