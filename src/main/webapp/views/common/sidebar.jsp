<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="uri" value="${pageContext.request.requestURI}"/>
<c:set var="role" value="${sessionScope.sessionUser.roleName}"/>
<nav id="sidebarMenu" class="col-md-3 col-lg-2 d-md-block sidebar collapse">
  <div class="position-sticky pt-3">
    <c:if test="${role == 'ADMIN'}">
      <div class="sidebar-heading">Quản trị</div>
      <ul class="nav flex-column">
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/admin/dashboard') ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard"><i class="bi bi-speedometer2"></i> Bảng điều khiển</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/admin/users') ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/users"><i class="bi bi-people"></i> Người dùng</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/admin/reports') ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/reports"><i class="bi bi-bar-chart"></i> Báo cáo</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/admin/audit-logs') ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/audit-logs"><i class="bi bi-journal-text"></i> Nhật ký hệ thống</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/admin/settings') ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/settings"><i class="bi bi-gear"></i> Cài đặt</a></li>
      </ul>
    </c:if>
    <c:if test="${role == 'ADMIN' || role == 'LIBRARIAN'}">
      <div class="sidebar-heading">Nghiệp vụ thư viện</div>
      <ul class="nav flex-column">
        <c:if test="${role == 'LIBRARIAN'}">
          <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/librarian/dashboard') ? 'active' : ''}" href="${pageContext.request.contextPath}/librarian/dashboard"><i class="bi bi-speedometer2"></i> Bảng điều khiển</a></li>
        </c:if>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/books') || fn:contains(uri, '/copies') ? 'active' : ''}" href="${pageContext.request.contextPath}/books/list"><i class="bi bi-book"></i> Sách</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/categories') ? 'active' : ''}" href="${pageContext.request.contextPath}/categories/list"><i class="bi bi-tags"></i> Thể loại</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/authors') ? 'active' : ''}" href="${pageContext.request.contextPath}/authors/list"><i class="bi bi-pen"></i> Tác giả</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/publishers') ? 'active' : ''}" href="${pageContext.request.contextPath}/publishers/list"><i class="bi bi-building"></i> Nhà xuất bản</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/shelves') ? 'active' : ''}" href="${pageContext.request.contextPath}/shelves/list"><i class="bi bi-archive"></i> Kệ sách</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/readers') ? 'active' : ''}" href="${pageContext.request.contextPath}/readers/list"><i class="bi bi-person-badge"></i> Độc giả</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/borrow') ? 'active' : ''}" href="${pageContext.request.contextPath}/borrow/list"><i class="bi bi-arrow-left-right"></i> Phiếu mượn</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/return') ? 'active' : ''}" href="${pageContext.request.contextPath}/return/list"><i class="bi bi-arrow-return-left"></i> Trả sách</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/fines') ? 'active' : ''}" href="${pageContext.request.contextPath}/fines/list"><i class="bi bi-cash-coin"></i> Phạt</a></li>
      </ul>
    </c:if>
    <c:if test="${role == 'READER'}">
      <div class="sidebar-heading">Độc giả</div>
      <ul class="nav flex-column">
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/reader/dashboard') ? 'active' : ''}" href="${pageContext.request.contextPath}/reader/dashboard"><i class="bi bi-speedometer2"></i> Bảng điều khiển</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/catalog') ? 'active' : ''}" href="${pageContext.request.contextPath}/catalog"><i class="bi bi-search"></i> Tra cứu sách</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/borrow') ? 'active' : ''}" href="${pageContext.request.contextPath}/borrow/list"><i class="bi bi-journal-arrow-up"></i> Phiếu mượn của tôi</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/fines') ? 'active' : ''}" href="${pageContext.request.contextPath}/fines/list"><i class="bi bi-cash-coin"></i> Phạt của tôi</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/notifications') ? 'active' : ''}" href="${pageContext.request.contextPath}/notifications/list"><i class="bi bi-bell"></i> Thông báo</a></li>
        <li class="nav-item"><a class="nav-link ${fn:contains(uri, '/profile') ? 'active' : ''}" href="${pageContext.request.contextPath}/profile"><i class="bi bi-person"></i> Hồ sơ của tôi</a></li>
      </ul>
    </c:if>
    <div class="sidebar-heading">Tài khoản</div>
    <ul class="nav flex-column">
      <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/change-password"><i class="bi bi-key"></i> Đổi mật khẩu</a></li>
      <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/logout"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a></li>
    </ul>
  </div>
</nav>
