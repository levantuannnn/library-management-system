/* Hệ thống Quản lý Thư viện — app.js: xác nhận xóa, CSRF, toast/flash, tìm kiếm */
(function () {
  "use strict";

  // Tự ẩn flash alert sau 6 giây
  document.querySelectorAll(".alert[data-auto-dismiss]").forEach(function (el) {
    setTimeout(function () {
      var alert = bootstrap.Alert.getOrCreateInstance(el);
      alert.close();
    }, 6000);
  });

  // Xác nhận trước khi submit form/button có data-confirm (xóa, từ chối, hủy...)
  document.querySelectorAll("[data-confirm]").forEach(function (el) {
    el.addEventListener("click", function (e) {
      var msg = el.getAttribute("data-confirm") || "Bạn có chắc chắn muốn thực hiện thao tác này?";
      if (!window.confirm(msg)) {
        e.preventDefault();
        e.stopPropagation();
      }
    });
  });

  // Trạng thái loading: khi submit form, hiện overlay + disable nút submit
  document.querySelectorAll("form[data-loading]").forEach(function (form) {
    form.addEventListener("submit", function () {
      var overlay = document.getElementById("loadingOverlay");
      if (overlay) {
        overlay.classList.add("show");
      }
      form.querySelectorAll("button[type=submit]").forEach(function (btn) {
        btn.disabled = true;
        btn.dataset.originalHtml = btn.innerHTML;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Đang xử lý...';
      });
    });
  });

  // Tìm kiếm nhanh trong bảng (lọc client-side theo data-search-text của từng dòng)
  document.querySelectorAll("[data-table-search]").forEach(function (input) {
    var selector = input.getAttribute("data-table-search");
    var table = document.querySelector(selector);
    if (!table) {
      return;
    }
    input.addEventListener("input", function () {
      var q = input.value.toLowerCase().trim();
      var visible = 0;
      table.querySelectorAll("tbody tr").forEach(function (row) {
        var text = (row.getAttribute("data-search-text") || row.textContent).toLowerCase();
        var show = q === "" || text.indexOf(q) !== -1;
        row.style.display = show ? "" : "none";
        if (show) {
          visible++;
        }
      });
      var empty = document.getElementById("clientSearchEmpty");
      if (empty) {
        empty.style.display = visible === 0 ? "" : "none";
      }
    });
  });

  // Toast cho flash message (nếu có phần tử toast trong trang)
  document.querySelectorAll(".toast[data-toast]").forEach(function (el) {
    var toast = new bootstrap.Toast(el, { delay: 6000 });
    toast.show();
  });

  // Chọn tất cả checkbox bản sao (form mượn/trả)
  document.querySelectorAll("[data-check-all]").forEach(function (master) {
    master.addEventListener("change", function () {
      var target = master.getAttribute("data-check-all");
      document.querySelectorAll(target).forEach(function (cb) {
        if (!cb.disabled) {
          cb.checked = master.checked;
        }
      });
    });
  });
})();
