/* Cake Shop front-end behaviour (plain JavaScript, no library).
   - menu shadow when the page is scrolled
   - cards and sections fade in when they come into view
   - the quantity +/- buttons
   - a cake picture that fails to load is replaced by a cake emoji */
(function () {
  'use strict';

  var nav = document.querySelector('.site-nav');
  function onScroll() { if (nav) { nav.classList.toggle('scrolled', window.scrollY > 8); } }
  window.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  var items = document.querySelectorAll('.reveal');
  if ('IntersectionObserver' in window) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (e) {
        if (e.isIntersecting) { e.target.classList.add('in'); io.unobserve(e.target); }
      });
    }, { threshold: 0.12 });
    items.forEach(function (el, i) { el.style.transitionDelay = Math.min(i % 4, 3) * 70 + 'ms'; io.observe(el); });
  } else {
    items.forEach(function (el) { el.classList.add('in'); });
  }

  document.querySelectorAll('[data-qty]').forEach(function (box) {
    var input = box.querySelector('input');
    box.querySelectorAll('button').forEach(function (b) {
      b.addEventListener('click', function () {
        var v = parseInt(input.value || '1', 10) + parseInt(b.getAttribute('data-step'), 10);
        var min = parseInt(input.min || '1', 10), max = parseInt(input.max || '20', 10);
        input.value = Math.max(min, Math.min(max, v));
      });
    });
  });

  // "tick all" box in admin tables: <input type="checkbox" data-select-all="ids">
  document.querySelectorAll('[data-select-all]').forEach(function (box) {
    box.addEventListener('change', function () {
      document.querySelectorAll('input[type=checkbox][name="' + box.getAttribute('data-select-all') + '"]').forEach(function (c) { c.checked = box.checked; });
    });
  });

  document.querySelectorAll('img[data-fallback]').forEach(function (img) {
    img.addEventListener('error', function () {
      var d = document.createElement('div');
      d.className = img.parentNode.className + ' empty';
      d.textContent = '🎂';
      img.parentNode.replaceChild(d, img);
    });
  });
})();
