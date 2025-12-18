/**
 * Admin Dashboard - API Integration
 * Loads dashboard statistics from backend API
 */

document.addEventListener('DOMContentLoaded', async () => {
    // Check authentication
    if (!f1api.isAuthenticated()) {
        alert('Silakan login terlebih dahulu');
        window.location.href = '../../index.html';
        return;
    }

    await loadDashboardData();
    await loadStockReport();
    await loadSalesChart();
});

/**
 * Load all dashboard data from API
 */
async function loadDashboardData() {
    try {
        const response = await f1api.getDashboard({ recentOrdersLimit: 5, topProductsLimit: 5 });
        
        if (response.success && response.data) {
            renderStats(response.data.stats);
            renderTopProducts(response.data.topProducts);
            renderRecentOrders(response.data.recentOrders);
        }
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
}

/**
 * Render dashboard statistics
 */
function renderStats(stats) {
    if (!stats) return;

    // Total Revenue
    const revenueEl = document.getElementById('totalRevenue');
    if (revenueEl) {
        const revenue = stats.totalRevenue || 0;
        revenueEl.textContent = 'Rp ' + parseInt(revenue).toLocaleString('id-ID');
    }

    // Total Users/Customers
    const usersEl = document.getElementById('totalUsers');
    if (usersEl) {
        usersEl.textContent = (stats.totalUsers || 0).toLocaleString('id-ID');
    }

    // Total Orders
    const ordersEl = document.getElementById('totalOrders');
    if (ordersEl) {
        ordersEl.textContent = (stats.totalOrders || 0).toLocaleString('id-ID');
    }

    // Pending Orders (as "Stok Rendah" equivalent)
    const pendingEl = document.getElementById('pendingOrders');
    if (pendingEl) {
        pendingEl.textContent = (stats.pendingOrders || 0) + ' Item';
    }
}

/**
 * Render top products table
 */
function renderTopProducts(products) {
    const tbody = document.getElementById('topProductsBody');
    if (!tbody || !products) return;

    tbody.innerHTML = '';

    if (products.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center">Tidak ada data</td></tr>';
        return;
    }

    products.forEach(product => {
        const tr = document.createElement('tr');
        const revenue = product.totalRevenue ? parseInt(product.totalRevenue).toLocaleString('id-ID') : '0';
        tr.innerHTML = `
            <td>${product.productName || 'N/A'}</td>
            <td>${product.categoryName || 'N/A'}</td>
            <td>${product.totalSold || 0}</td>
            <td>Rp ${revenue}</td>
        `;
        tbody.appendChild(tr);
    });
}

/**
 * Render stock report based on products
 */
async function loadStockReport() {
    try {
        const response = await f1api.getProducts({ size: 20 });
        if (response.success && response.data.content) {
            renderStockTable(response.data.content);
        }
    } catch (error) {
        console.error('Error loading stock:', error);
    }
}

/**
 * Render stock table
 */
function renderStockTable(products) {
    const tbody = document.getElementById('stockReportBody');
    if (!tbody) return;

    tbody.innerHTML = '';

    if (products.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center">Tidak ada data</td></tr>';
        return;
    }

    products.forEach(product => {
        const tr = document.createElement('tr');
        let statusClass = 'text-success';
        let statusText = 'Tersedia';

        if (product.stock === 0) {
            statusClass = 'text-danger';
            statusText = 'Habis';
        } else if (product.stock < 10) {
            statusClass = 'text-warning';
            statusText = 'Hampir Habis';
        }

        tr.innerHTML = `
            <td>${product.name}</td>
            <td>${product.categoryName || 'N/A'}</td>
            <td>${product.stock}</td>
            <td class="${statusClass}">${statusText}</td>
        `;
        tbody.appendChild(tr);
    });
}

/**
 * Render recent orders (optional section)
 */
function renderRecentOrders(orders) {
    // This can be used if there's a recent orders section
    console.log('Recent orders:', orders);
}

/**
 * Load and render sales chart from API
 */
async function loadSalesChart() {
    // Get sales data for the last 12 months
    const endDate = new Date();
    const startDate = new Date();
    startDate.setMonth(startDate.getMonth() - 11);
    startDate.setDate(1);

    const startStr = startDate.toISOString().split('T')[0];
    const endStr = endDate.toISOString().split('T')[0];

    try {
        const response = await f1api.getSalesReport(startStr, endStr, 'month');
        console.log('Sales report response:', response);
        
        // Handle different response structures
        let salesDetails = null;
        if (response.success && response.data) {
            // Could be response.data.details or response.data.data or response.data directly
            salesDetails = response.data.details || response.data.data || response.data;
        }
        
        if (salesDetails && Array.isArray(salesDetails) && salesDetails.length > 0) {
            updateSalesChart(salesDetails);
        } else {
            // Show chart with current month data from dashboard stats
            showFallbackChart();
        }
    } catch (error) {
        console.error('Error loading sales chart:', error);
        showFallbackChart();
    }
}

/**
 * Show fallback chart with basic data
 */
function showFallbackChart() {
    const ctx = document.getElementById('salesChart');
    if (!ctx) return;

    // Get current month name
    const monthNames = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
    const currentMonth = new Date().getMonth();
    
    // Generate last 6 months labels
    const labels = [];
    for (let i = 5; i >= 0; i--) {
        const monthIndex = (currentMonth - i + 12) % 12;
        labels.push(monthNames[monthIndex]);
    }

    // Get total revenue from dashboard if available
    const revenueEl = document.getElementById('totalRevenue');
    const currentRevenue = revenueEl ? 
        parseInt(revenueEl.textContent.replace(/[^0-9]/g, '')) || 0 : 0;

    // Create sample data with current revenue at the end
    const data = [0, 0, 0, 0, 0, currentRevenue];

    createChart(ctx, labels, data);
}

/**
 * Update the sales chart with API data
 */
function updateSalesChart(salesData) {
    const ctx = document.getElementById('salesChart');
    if (!ctx) return;

    // If no data, show fallback
    if (!salesData || salesData.length === 0) {
        showFallbackChart();
        return;
    }

    // Prepare data
    const labels = salesData.map(item => {
        if (item.period) {
            const parts = item.period.split('-');
            if (parts.length >= 2) {
                const monthNames = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
                return monthNames[parseInt(parts[1]) - 1] || item.period;
            }
        }
        return item.period || 'N/A';
    });

    const data = salesData.map(item => item.revenue || item.totalRevenue || 0);

    createChart(ctx, labels, data);
}

/**
 * Create chart with given labels and data
 */
function createChart(ctx, labels, data) {
    // Destroy existing chart if any
    const existingChart = Chart.getChart(ctx);
    if (existingChart) {
        existingChart.destroy();
    }

    // Create new chart
    new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Pendapatan Bulanan (Rp)',
                data: data,
                borderColor: '#FF1801',
                backgroundColor: 'rgba(255,24,1,0.2)',
                borderWidth: 3,
                tension: 0.4,
                fill: true,
                pointBackgroundColor: '#FF1801',
                pointBorderColor: '#FFF',
                pointRadius: 5,
                pointHoverRadius: 8
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: { labels: { color: '#FFF' } },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return 'Rp ' + context.raw.toLocaleString('id-ID');
                        }
                    }
                }
            },
            scales: {
                x: { 
                    ticks: { color: '#FFF' },
                    grid: { color: 'rgba(255,255,255,0.1)' }
                },
                y: { 
                    ticks: { 
                        color: '#FFF',
                        callback: function(value) {
                            return 'Rp ' + (value / 1000000).toFixed(1) + 'jt';
                        }
                    },
                    grid: { color: 'rgba(255,255,255,0.1)' },
                    beginAtZero: true
                }
            }
        }
    });
}


