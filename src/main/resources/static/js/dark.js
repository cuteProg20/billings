document.getElementById('themeToggle').addEventListener('click', function() {
    const nav = document.getElementById('main-nav');

    if (nav.classList.contains('bg-white')) {
        // Switch to Dark
        nav.classList.remove('bg-white', 'navbar-light');
        nav.classList.add('dark-theme', 'navbar-dark');
    } else {
        // Switch to Light
        nav.classList.remove('dark-theme', 'navbar-dark');
        nav.classList.add('bg-white', 'navbar-light');
    }
});