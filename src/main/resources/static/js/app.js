(() => {
  const ready = () => {
    document.body.classList.add('page-ready');

    const currentPath = window.location.pathname.replace(/\/$/, '') || '/dashboard';
    document.querySelectorAll('.top nav a').forEach((link) => {
      const linkPath = new URL(link.href, window.location.origin).pathname.replace(/\/$/, '') || '/dashboard';
      if (linkPath === currentPath) {
        link.classList.add('active');
        link.setAttribute('aria-current', 'page');
      }
    });

    const clock = document.querySelector('#live-clock');
    const updateClock = () => {
      if (clock) clock.textContent = new Intl.DateTimeFormat(undefined, { hour: '2-digit', minute: '2-digit' }).format(new Date());
    };
    updateClock();
    window.setInterval(updateClock, 30000);

    const motionOff = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const revealItems = document.querySelectorAll('.card, .banner, .section-title');
    if (!motionOff && 'IntersectionObserver' in window) {
      const observer = new IntersectionObserver((entries, instance) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('visible');
            instance.unobserve(entry.target);
          }
        });
      }, { threshold: 0.08 });
      revealItems.forEach((item, index) => {
        item.classList.add('reveal');
        item.style.transitionDelay = `${Math.min(index % 4, 3) * 55}ms`;
        observer.observe(item);
      });
    }

    document.addEventListener('click', (event) => {
      const control = event.target.closest('.primary, .poweroff, .poweron, .top nav .link');
      if (!control || motionOff) return;
      const bounds = control.getBoundingClientRect();
      const diameter = Math.max(bounds.width, bounds.height);
      const ripple = document.createElement('span');
      ripple.className = 'ripple';
      ripple.style.width = `${diameter}px`;
      ripple.style.height = `${diameter}px`;
      ripple.style.left = `${event.clientX - bounds.left - diameter / 2}px`;
      ripple.style.top = `${event.clientY - bounds.top - diameter / 2}px`;
      control.appendChild(ripple);
      window.setTimeout(() => ripple.remove(), 600);
    });
  };

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', ready, { once: true });
  else ready();
})();
