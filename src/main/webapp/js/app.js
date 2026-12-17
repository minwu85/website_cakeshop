/* Cake Shop front-end behaviour (plain JavaScript, no library).
   - menu shadow when the page is scrolled
   - cards and sections fade in when they come into view
   - the light/dark switch
   - the quantity +/- buttons
   - a cake picture that fails to load is replaced by a cake emoji */
(function () {
  'use strict';

  // light / dark switch: the choice is remembered; the page already has data-bs-theme (set in the head)
  var toggle = document.getElementById('themeToggle');
  function showTheme() {
    var dark = document.documentElement.getAttribute('data-bs-theme') === 'dark';
    if (toggle) { toggle.setAttribute('aria-pressed', dark ? 'true' : 'false'); toggle.firstElementChild.innerHTML = dark ? '&#9728;' : '&#9790;'; }
    var meta = document.querySelector('meta[name=theme-color]'); if (meta) { meta.setAttribute('content', dark ? '#1c1512' : '#e8567a'); }
  }
  if (toggle) {
    toggle.addEventListener('click', function () {
      var next = document.documentElement.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
      document.documentElement.setAttribute('data-bs-theme', next);
      try { localStorage.setItem('theme', next); } catch (e) { /* private mode: the choice just is not remembered */ }
      showTheme();
    });
  }
  showTheme();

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
