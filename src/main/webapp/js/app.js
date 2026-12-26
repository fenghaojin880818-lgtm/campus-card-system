// 删除等危险操作二次确认；登录页点击演示账号自动填充
document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('form[data-confirm]').forEach(function (f) {
    f.addEventListener('submit', function (e) {
      if (!window.confirm(f.getAttribute('data-confirm'))) e.preventDefault();
    });
  });
  document.querySelectorAll('tr[data-user]').forEach(function (tr) {
    tr.addEventListener('click', function () {
      var u = document.getElementById('username');
      var p = document.getElementById('password');
      if (u) u.value = tr.getAttribute('data-user');
      if (p) p.value = tr.getAttribute('data-pass');
    });
  });
});
