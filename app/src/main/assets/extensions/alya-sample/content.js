(function () {
  if (document.getElementById("alya-extension-badge")) return;
  const badge = document.createElement("div");
  badge.id = "alya-extension-badge";
  badge.textContent = "Alya extension active";
  badge.style.cssText = [
    "position:fixed",
    "right:12px",
    "bottom:12px",
    "z-index:2147483647",
    "padding:6px 10px",
    "border-radius:999px",
    "background:#f0895e",
    "color:#101216",
    "font:600 12px system-ui,sans-serif",
    "box-shadow:0 4px 16px rgba(0,0,0,.25)",
    "pointer-events:none",
  ].join(";");
  document.documentElement.appendChild(badge);
})();
