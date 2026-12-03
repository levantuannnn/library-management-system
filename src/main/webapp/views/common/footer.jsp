<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty sessionScope.sessionUser}">
        </main>
      </div>
    </div>
    <footer class="app-footer">
      Hệ thống Quản lý Thư viện &middot; Java 17 &middot; Jakarta Servlet 6.0 &middot; JSP + JSTL
    </footer>
</c:if>
<div id="loadingOverlay" class="spinner-overlay" role="status" aria-label="Đang xử lý">
  <div class="spinner-border text-primary" style="width: 3rem; height: 3rem;" aria-hidden="true"></div>
  <span class="visually-hidden">Đang xử lý...</span>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
