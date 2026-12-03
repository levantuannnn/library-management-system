<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${not empty pageTitle ? pageTitle : 'Hệ thống Quản lý Thư viện'}"/></title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
<c:choose>
  <c:when test="${empty sessionScope.sessionUser}">
    <nav class="navbar navbar-dark bg-dark">
      <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/login">
          <i class="bi bi-book-half"></i> Thư viện
        </a>
      </div>
    </nav>
    <c:if test="${not empty sessionScope.flashSuccess}">
      <div class="container mt-3">
        <div class="alert alert-success alert-dismissible fade show" data-auto-dismiss role="alert">
          <c:out value="${sessionScope.flashSuccess}"/>
          <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
      </div>
      <c:remove var="flashSuccess" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
      <div class="container mt-3">
        <div class="alert alert-danger alert-dismissible fade show" data-auto-dismiss role="alert">
          <c:out value="${sessionScope.flashError}"/>
          <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
      </div>
      <c:remove var="flashError" scope="session"/>
    </c:if>
    <c:if test="${not empty error}">
      <div class="container mt-3">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
          <c:out value="${error}"/>
          <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
      </div>
    </c:if>
  </c:when>
  <c:otherwise>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark sticky-top">
      <div class="container-fluid">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">
          <i class="bi bi-book-half"></i> Thư viện
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#topNav"
                aria-controls="topNav" aria-expanded="false" aria-label="Mở menu">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="topNav">
          <ul class="navbar-nav ms-auto align-items-lg-center">
            <li class="nav-item">
              <a class="nav-link position-relative" href="${pageContext.request.contextPath}/notifications/list"
                 title="Thông báo">
                <i class="bi bi-bell fs-5"></i>
                <c:if test="${unreadCount > 0}">
                  <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                    <c:out value="${unreadCount}"/>
                  </span>
                </c:if>
              </a>
            </li>
            <li class="nav-item dropdown">
              <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                <i class="bi bi-person-circle"></i> <c:out value="${sessionScope.sessionUser.fullName}"/>
                <span class="badge bg-primary ms-1"><c:out value="${sessionScope.sessionUser.roleName}"/></span>
              </a>
              <ul class="dropdown-menu dropdown-menu-end">
                <li><a class="dropdown-item" href="${pageContext.request.contextPath}/profile">
                  <i class="bi bi-person"></i> Hồ sơ của tôi</a></li>
                <li><a class="dropdown-item" href="${pageContext.request.contextPath}/change-password">
                  <i class="bi bi-key"></i> Đổi mật khẩu</a></li>
                <li><hr class="dropdown-divider"></li>
                <li>
                  <form action="${pageContext.request.contextPath}/logout" method="get" class="px-3 py-1">
                    <button type="submit" class="btn btn-link text-danger text-decoration-none p-0">
                      <i class="bi bi-box-arrow-right"></i> Đăng xuất
                    </button>
                  </form>
                </li>
              </ul>
            </li>
          </ul>
        </div>
      </div>
    </nav>
    <div class="container-fluid">
      <div class="row">
        <jsp:include page="/views/common/sidebar.jsp"/>
        <main class="col-md-9 ms-sm-auto col-lg-10 px-md-4 py-4">
          <c:if test="${not empty sessionScope.flashSuccess}">
            <div class="alert alert-success alert-dismissible fade show" data-auto-dismiss role="alert">
              <c:out value="${sessionScope.flashSuccess}"/>
              <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
            <c:remove var="flashSuccess" scope="session"/>
          </c:if>
          <c:if test="${not empty sessionScope.flashError}">
            <div class="alert alert-danger alert-dismissible fade show" data-auto-dismiss role="alert">
              <c:out value="${sessionScope.flashError}"/>
              <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
            <c:remove var="flashError" scope="session"/>
          </c:if>
          <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
              <c:out value="${error}"/>
              <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
          </c:if>
  </c:otherwise>
</c:choose>
