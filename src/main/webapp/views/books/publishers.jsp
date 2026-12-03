<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0"><i class="bi bi-building"></i> Quản lý nhà xuất bản</h1>
</div>
<div class="row g-4">
  <div class="col-lg-4">
    <div class="card"><div class="card-header">
      <c:choose><c:when test="${not empty editPublisher}">Sửa nhà xuất bản</c:when><c:otherwise>Thêm nhà xuất bản</c:otherwise></c:choose>
    </div><div class="card-body">
      <form action="${pageContext.request.contextPath}/publishers/<c:out value='${not empty editPublisher ? "edit" : "create"}'/>" method="post" data-loading>
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <c:if test="${not empty editPublisher}">
          <input type="hidden" name="id" value="<c:out value='${editPublisher.id}'/>">
        </c:if>
        <div class="mb-3">
          <label for="name" class="form-label">Tên nhà xuất bản <span class="text-danger">*</span></label>
          <input type="text" class="form-control" id="name" name="name" required value="<c:out value='${editPublisher.name}'/>">
        </div>
        <div class="mb-3">
          <label for="address" class="form-label">Địa chỉ</label>
          <input type="text" class="form-control" id="address" name="address" value="<c:out value='${editPublisher.address}'/>">
        </div>
        <div class="mb-3">
          <label for="phone" class="form-label">Điện thoại</label>
          <input type="tel" class="form-control" id="phone" name="phone" value="<c:out value='${editPublisher.phone}'/>">
        </div>
        <div class="mb-3">
          <label for="email" class="form-label">Email</label>
          <input type="email" class="form-control" id="email" name="email" value="<c:out value='${editPublisher.email}'/>">
        </div>
        <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg"></i> Lưu</button>
        <c:if test="${not empty editPublisher}">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/publishers/list">Hủy sửa</a>
        </c:if>
      </form>
    </div></div>
  </div>
  <div class="col-lg-8">
    <div class="card"><div class="card-body">
      <c:choose>
        <c:when test="${empty publishers}">
          <div class="empty-state"><i class="bi bi-building"></i>Chưa có nhà xuất bản nào.</div>
        </c:when>
        <c:otherwise>
          <div class="table-responsive"><table class="table table-hover">
            <thead><tr><th>Tên</th><th>Địa chỉ</th><th>Điện thoại</th><th>Email</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="p" items="${publishers}">
                <tr>
                  <td><c:out value="${p.name}"/></td>
                  <td><c:out value="${p.address}"/></td>
                  <td><c:out value="${p.phone}"/></td>
                  <td><c:out value="${p.email}"/></td>
                  <td class="text-nowrap text-end">
                    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/publishers/list?editId=<c:out value='${p.id}'/>">Sửa</a>
                    <form action="${pageContext.request.contextPath}/publishers/delete" method="post" class="d-inline">
                      <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                      <input type="hidden" name="id" value="<c:out value='${p.id}'/>">
                      <button type="submit" class="btn btn-sm btn-outline-danger" data-confirm="Xóa nhà xuất bản này?">Xóa</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table></div>
        </c:otherwise>
      </c:choose>
    </div></div>
  </div>
</div>
<%@ include file="../common/footer.jsp" %>
