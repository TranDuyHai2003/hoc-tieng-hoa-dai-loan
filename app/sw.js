/* Service worker: cache toàn bộ app để dùng offline (trừ nhận dạng giọng nói cần mạng) */
var CACHE = 'twlearn-v11';
var FILES = ['./', './index.html', './style.css', './app.js', './pinyin.js', './tone.js', './charmap.js', './roadmap.js', './tips.js', './chardecomp.js',
  './data_p0.js', './data_p1a.js', './data_p1b.js', './data_p1x.js', './data_p1y.js', './data_p2.js', './data_p2x.js', './data_p3.js',
  './manifest.webmanifest', './icon-192.png', './icon-512.png'];
self.addEventListener('install', function (e) {
  e.waitUntil(caches.open(CACHE).then(function (c) { return c.addAll(FILES); }).then(function () { return self.skipWaiting(); }));
});
self.addEventListener('activate', function (e) {
  e.waitUntil(caches.keys().then(function (keys) {
    return Promise.all(keys.filter(function (k) { return k !== CACHE; }).map(function (k) { return caches.delete(k); }));
  }).then(function () { return self.clients.claim(); }));
});
self.addEventListener('fetch', function (e) {
  if (e.request.method !== 'GET') return;
  e.respondWith(
    fetch(e.request).then(function (res) {
      var copy = res.clone();
      caches.open(CACHE).then(function (c) { c.put(e.request, copy); });
      return res;
    }).catch(function () { return caches.match(e.request); })
  );
});
