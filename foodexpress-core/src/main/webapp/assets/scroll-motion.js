/* Isolated FoodExpress Scroll Motion (removable in one step) */
(() => {
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

    // 1. Subtle 2px scroll progress hairline at top of viewport (GPU transform only)
    const bar = document.createElement('div');
    bar.className = 'fe-scroll-bar';
    bar.setAttribute('aria-hidden', 'true');
    document.body.appendChild(bar);

    let ticking = false;
    const updateBar = () => {
        const doc = document.documentElement;
        const max = doc.scrollHeight - doc.clientHeight;
        const progress = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0;
        bar.style.transform = `scaleX(${progress})`;
        ticking = false;
    };
    window.addEventListener('scroll', () => {
        if (!ticking) {
            requestAnimationFrame(updateBar);
            ticking = true;
        }
    }, { passive: true });
    updateBar();

    // 2. Smooth once-only reveal for cards and sections on scroll
    const targets = document.querySelectorAll(
        '.fe-stats-row > *, .fe-zones-strip > *, .fe-resto-grid > *, .fe-kpi-row > *, .fe-dash-split > *, .fe-track-grid > *'
    );
    if (!targets.length || !('IntersectionObserver' in window)) return;

    targets.forEach((el, idx) => {
        el.classList.add('fe-reveal');
        el.style.transitionDelay = `${(idx % 6) * 45}ms`;
    });

    const io = new IntersectionObserver((entries) => {
        for (const entry of entries) {
            if (entry.isIntersecting) {
                entry.target.classList.add('is-visible');
                io.unobserve(entry.target);
            }
        }
    }, { threshold: 0.08, rootMargin: '0px 0px -24px 0px' });

    targets.forEach((el) => io.observe(el));
})();
