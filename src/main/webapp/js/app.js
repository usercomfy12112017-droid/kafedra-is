/* Допоміжний скрипт: підтвердження небезпечних дій і друк. Без inline-скриптів (CSP: script-src 'self'). */
document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
      if (!window.confirm(form.getAttribute('data-confirm'))) {
        event.preventDefault();
      }
    });
  });
  document.querySelectorAll('.js-print').forEach(function (el) {
    el.addEventListener('click', function (event) {
      event.preventDefault();
      window.print();
    });
  });
});
