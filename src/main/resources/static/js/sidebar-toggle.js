// Sidebar toggle functionality
document.addEventListener('DOMContentLoaded', function() {
    initializeSidebarToggle();
});

function initializeSidebarToggle() {
    console.log('Initializing sidebar toggle...');

    // Sidebar toggle button
    const sidebarToggler = document.querySelector('.sidebartoggler');
    if (sidebarToggler) {
        sidebarToggler.addEventListener('click', function(e) {
            e.preventDefault();
            toggleSidebar();
        });
    }

    // Mobile menu toggle
    const navToggler = document.querySelector('.nav-toggler');
    if (navToggler) {
        navToggler.addEventListener('click', function(e) {
            e.preventDefault();
            toggleMobileSidebar();
        });
    }

    // Close the sidebar when clicking outside on mobile
    document.addEventListener('click', function(e) {
        if (window.innerWidth < 768) {
            const sidebar = document.querySelector('.left-sidebar');
            const navToggler = document.querySelector('.nav-toggler');

            if (sidebar && navToggler &&
                !sidebar.contains(e.target) &&
                !navToggler.contains(e.target) &&
                document.body.classList.contains('show-sidebar')) {
                closeMobileSidebar();
            }
        }
    });

    // Handle window resize
    window.addEventListener('resize', function() {
        if (window.innerWidth >= 768) {
            // On desktop, ensure sidebar is visible
            document.body.classList.remove('show-sidebar', 'mini-sidebar');
        } else {
            // On mobile, ensure the sidebar is hidden by default
            if (!document.body.classList.contains('show-sidebar')) {
                document.body.classList.add('mini-sidebar');
            }
        }
    });
}

function toggleSidebar() {
    const body = document.body;

    if (body.classList.contains('mini-sidebar')) {
        // Expand sidebar
        body.classList.remove('mini-sidebar');
        console.log('Sidebar expanded');
    } else {
        // Collapse sidebar
        body.classList.add('mini-sidebar');
        console.log('Sidebar collapsed');
    }
}

function toggleMobileSidebar() {
    const body = document.body;

    if (body.classList.contains('show-sidebar')) {
        closeMobileSidebar();
    } else {
        openMobileSidebar();
    }
}

function openMobileSidebar() {
    document.body.classList.add('show-sidebar');
    document.body.classList.remove('mini-sidebar');
    console.log('Mobile sidebar opened');
}

function closeMobileSidebar() {
    document.body.classList.remove('show-sidebar');
    document.body.classList.add('mini-sidebar');
    console.log('Mobile sidebar closed');
}

// Make functions available globally
window.toggleSidebar = toggleSidebar;
window.toggleMobileSidebar = toggleMobileSidebar;