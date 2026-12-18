// Presentation only: marks the CSR navbar link matching the current hash route with aria-current="page",
// so the shared stylesheet can draw it as the active tab (same look as the SSR interface).
const header = document.getElementById('header');

function highlight() {
    const route = window.location.hash || '#/';
    let best = null;
    header.querySelectorAll('nav a[href^="#/"]').forEach(link => {
        link.removeAttribute('aria-current');
        const href = link.getAttribute('href');
        const matches = route === href || route.startsWith(href + '/');
        if (matches && (!best || href.length > best.getAttribute('href').length)) {
            best = link;
        }
    });
    if (best) {
        best.setAttribute('aria-current', 'page');
    }
}

window.addEventListener('hashchange', highlight);
new MutationObserver(highlight).observe(header, { childList: true });
