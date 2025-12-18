const teamsBtn = document.getElementById('teams-btn');
const teamsDropdown = document.getElementById('teams-dropdown');
const teamsItems = teamsDropdown.querySelectorAll('li');

// Fungsi untuk menutup dropdown Pembalap
const closeDriverDropdown = () => {
    const driverDropdown = document.getElementById('driver-dropdown');
    if (driverDropdown) {
        driverDropdown.style.display = 'none';
    }
};

teamsBtn.addEventListener('click', (e) => {
    e.preventDefault();
    e.stopPropagation();

    const isOpen = teamsDropdown.style.display === 'block';

    // 1. TUTUP DROPDOWN LAIN (Pembalap) SEBELUM MEMBUKA/MENUTUP YANG INI
    if (!isOpen) {
        closeDriverDropdown();
    }
    
    // 2. BUKA/TUTUP DROPDOWN INI
    teamsDropdown.style.display = isOpen ? 'none' : 'block';

    if (!isOpen) {
        // Apply animation on open
        teamsItems.forEach((item, index) => {
            // Reset styles for re-animation
            item.style.opacity = '0';
            item.style.transform = 'translateY(-10px)';
            item.style.animation = 'none';

            // Start animation after a small delay
            setTimeout(() => {
                item.style.animation = `fadeDown 0.4s ease forwards`;
                item.style.animationDelay = `${index * 0.05}s`; 
            }, 50);
        });
    }
});

// Close dropdown when clicking outside
window.addEventListener('click', (e) => {
    if (!teamsDropdown.contains(e.target) && e.target !== teamsBtn) {
        teamsDropdown.style.display = 'none';
    }
});