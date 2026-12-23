(function () {
  if (window.__kutbiGA4Initialized) return;
  window.__kutbiGA4Initialized = true;
  var measurementId = "G-BLSXPE167H";
  window.dataLayer = window.dataLayer || [];
  window.gtag = window.gtag || function () { window.dataLayer.push(arguments); };
  var tag = document.createElement("script");
  tag.async = true;
  tag.src = "https://www.googletagmanager.com/gtag/js?id=" + measurementId;
  document.head.appendChild(tag);
  window.gtag("js", new Date());
  window.gtag("config", measurementId);
  document.addEventListener("click", function (event) {
    var target = event.target;
    if (!(target instanceof Element)) return;
    var link = target.closest("a[href]");
    if (!link) return;
    var href = link.getAttribute("href") || "";
    if (href.toLowerCase().startsWith("tel:")) {
      window.gtag("event", "phone_click", { page_path: window.location.pathname });
    } else if (/wa\.me|whatsapp\.com/i.test(href)) {
      window.gtag("event", "whatsapp_click", { page_path: window.location.pathname });
    }
  }, true);
})();