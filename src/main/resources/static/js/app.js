(() => {
  const ready = () => {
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

    const search = document.querySelector('#activity-search');
    if (search) {
      search.addEventListener('input', () => {
        const query = search.value.trim().toLocaleLowerCase();
        document.querySelectorAll('.activity-row').forEach((row) => {
          row.hidden = !row.textContent.toLocaleLowerCase().includes(query);
        });
      });
    }
  };
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', ready, { once: true });
  else ready();
})();
