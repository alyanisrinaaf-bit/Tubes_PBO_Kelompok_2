/**
 * Admin Orders Page - API Integration (Improved)
 * Handles order management operations with filters, detail view, and better UX
 */

let currentPage = 0;
const pageSize = 10;
let currentFilter = '';
let currentSearch = '';
let selectedOrderId = null;

document.addEventListener('DOMContentLoaded', async () => {
    // Check authentication
    if (!f1api.isAuthenticated()) {
        alert('Silakan login terlebih dahulu');
        window.location.href = '../../index.html';
        return;
    }

    setupFilters();
    await loadOrders();
});

/**
 * Setup filter and search handlers
 */
function setupFilters() {
    const statusFilter = document.getElementById('statusFilter');
    const searchInput = document.getElementById('searchInput');
    const searchBtn = document.getElementById('searchBtn');

    if (statusFilter) {
        statusFilter.addEventListener('change', async () => {
            currentFilter = statusFilter.value;
            currentPage = 0;
            await loadOrders();
        });
    }

    if (searchInput && searchBtn) {
        searchBtn.addEventListener('click', async () => {
            currentSearch = searchInput.value.trim();
            currentPage = 0;
            await loadOrders();
        });

        searchInput.addEventListener('keypress', async (e) => {
            if (e.key === 'Enter') {
                currentSearch = searchInput.value.trim();
                currentPage = 0;
                await loadOrders();
            }
        });
    }
}

/**
 * Load orders from API with filters
 */
async function loadOrders() {
    const tableBody = document.getElementById('orderTableBody');
    tableBody.innerHTML = '<tr><td colspan="7" class="text-center"><div class="spinner-border spinner-border-sm text-light" role="status"></div> Memuat data...</td></tr>';

    try {
        const params = {
            page: currentPage,
            size: pageSize
        };
        
        if (currentFilter) params.status = currentFilter;
        if (currentSearch) params.search = currentSearch;

        const response = await f1api.getOrders(params);
        
        if (response.success && response.data) {
            renderOrderTable(response.data.content || []);
            renderPagination(response.data);
            updateSummaryStats(response.data.content || []);
        } else {
            tableBody.innerHTML = '<tr><td colspan="7" class="text-center text-danger">Gagal memuat data</td></tr>';
        }
    } catch (error) {
        console.error('Error loading orders:', error);
        tableBody.innerHTML = `<tr><td colspan="7" class="text-center text-danger">${error.message}</td></tr>`;
    }
}

/**
 * Render orders to table
 */
function renderOrderTable(orders) {
    const tableBody = document.getElementById('orderTableBody');
    tableBody.innerHTML = '';

    if (orders.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="7" class="text-center">Tidak ada pesanan</td></tr>';
        return;
    }

    orders.forEach(order => {
        const tr = document.createElement('tr');
        tr.dataset.id = order.id;
        tr.style.cursor = 'pointer';
        
        const orderDate = order.createdAt ? formatDate(order.createdAt) : 'N/A';
        const totalAmount = order.totalAmount ? formatCurrency(order.totalAmount) : 'Rp 0';
        const status = order.status || 'pending';
        const statusBadge = getStatusBadge(status);

        tr.innerHTML = `
            <td><strong>#${order.orderNumber || order.id}</strong></td>
            <td>${order.userName || 'Customer'}</td>
            <td>${orderDate}</td>
            <td>${totalAmount}</td>
            <td>${statusBadge}</td>
            <td>
                ${getActionButtons(order)}
            </td>
            <td>
                <button class="btn btn-outline-info btn-sm" onclick="viewOrderDetail(${order.id})" title="Lihat Detail">
                    <i class="bi bi-eye"></i> Detail
                </button>
            </td>
        `;
        
        // Click row to view detail
        tr.addEventListener('click', (e) => {
            if (!e.target.closest('button') && !e.target.closest('select')) {
                viewOrderDetail(order.id);
            }
        });
        
        tableBody.appendChild(tr);
    });
}

/**
 * Format date to Indonesian format
 */
function formatDate(dateStr) {
    const date = new Date(dateStr);
    return date.toLocaleDateString('id-ID', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

/**
 * Format currency
 */
function formatCurrency(amount) {
    return 'Rp ' + parseInt(amount).toLocaleString('id-ID');
}

/**
 * Get status badge HTML
 */
function getStatusBadge(status) {
    const badges = {
        pending: '<span class="badge bg-warning text-dark">Pending</span>',
        approved: '<span class="badge bg-info">Disetujui</span>',
        processing: '<span class="badge bg-primary">Diproses</span>',
        shipped: '<span class="badge bg-secondary">Dikirim</span>',
        delivered: '<span class="badge bg-success">Selesai</span>',
        cancelled: '<span class="badge bg-danger">Dibatalkan</span>'
    };
    return badges[status?.toLowerCase()] || `<span class="badge bg-secondary">${status}</span>`;
}

/**
 * Get action buttons based on order status
 */
function getActionButtons(order) {
    const status = order.status?.toLowerCase();
    
    if (status === 'pending') {
        return `
            <button class="btn btn-success btn-sm" onclick="approveOrder(${order.id})" title="Setujui">✓ Setujui</button>
            <button class="btn btn-danger btn-sm" onclick="rejectOrder(${order.id})" title="Tolak">✗ Tolak</button>
        `;
    } else if (status === 'cancelled') {
        return `<span class="badge bg-danger">Final</span>`;
    } else if (status === 'delivered') {
        return `<span class="badge bg-success">Final</span>`;
    } else {
        return `
            <select class="form-select form-select-sm bg-dark text-light border-secondary" 
                    onchange="updateOrderStatus(${order.id}, this.value, '${status}')" 
                    style="width: auto; display: inline-block;">
                ${getAllStatusOptions(status)}
            </select>
        `;
    }
}

/**
 * Get next valid status options based on current status
 */
function getNextStatusOptions(currentStatus) {
    const transitions = {
        approved: [
            { value: 'approved', label: '-- Status --', disabled: true },
            { value: 'processing', label: 'Proses Pesanan' },
            { value: 'cancelled', label: 'Batalkan' }
        ],
        processing: [
            { value: 'processing', label: '-- Status --', disabled: true },
            { value: 'shipped', label: 'Kirim Pesanan' }
        ],
        shipped: [
            { value: 'shipped', label: '-- Status --', disabled: true },
            { value: 'delivered', label: 'Pesanan Diterima' }
        ]
    };

    const options = transitions[currentStatus?.toLowerCase()] || [];
    return options.map(opt => 
        `<option value="${opt.value}" ${opt.disabled ? 'disabled selected' : ''}>${opt.label}</option>`
    ).join('');
}

/**
 * Get all status options for dropdown
 */
function getAllStatusOptions(currentStatus) {
    const statuses = [
        { value: 'pending', label: 'Pending' },
        { value: 'approved', label: 'Disetujui' },
        { value: 'processing', label: 'Diproses' },
        { value: 'shipped', label: 'Dikirim' },
        { value: 'delivered', label: 'Selesai' },
        { value: 'cancelled', label: 'Dibatalkan' }
    ];

    return statuses.map(s => 
        `<option value="${s.value}" ${s.value === currentStatus?.toLowerCase() ? 'selected' : ''}>${s.label}</option>`
    ).join('');
}

/**
 * View order detail
 */
async function viewOrderDetail(orderId) {
    selectedOrderId = orderId;
    
    try {
        const response = await f1api.getOrderById(orderId);
        
        if (response.success && response.data) {
            const order = response.data;
            showOrderDetailCard(order);
        }
    } catch (error) {
        alert('Error memuat detail pesanan: ' + error.message);
    }
}

/**
 * Show order detail in the status card
 */
function showOrderDetailCard(order) {
    const detailCard = document.getElementById('orderDetailCard');
    if (!detailCard) return;

    const orderDate = order.createdAt ? formatDate(order.createdAt) : 'N/A';
    const totalAmount = formatCurrency(order.totalAmount || 0);
    const statusBadge = getStatusBadge(order.status);

    let itemsHtml = '';
    if (order.items && order.items.length > 0) {
        itemsHtml = `
            <table class="table table-dark table-sm mt-3">
                <thead>
                    <tr>
                        <th>Produk</th>
                        <th>Qty</th>
                        <th>Harga</th>
                        <th>Subtotal</th>
                    </tr>
                </thead>
                <tbody>
                    ${order.items.map(item => `
                        <tr>
                            <td>${item.productName || 'N/A'}</td>
                            <td>${item.quantity}</td>
                            <td>${formatCurrency(item.price)}</td>
                            <td>${formatCurrency(item.subtotal)}</td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }

    detailCard.innerHTML = `
        <div class="d-flex justify-content-between align-items-start mb-3">
            <div>
                <h5 class="text-light mb-1">#${order.orderNumber || order.id}</h5>
                <small class="text-muted">${orderDate}</small>
            </div>
            <div>${statusBadge}</div>
        </div>
        <hr class="border-secondary">
        <p class="mb-1"><strong>Pelanggan:</strong> ${order.userName || 'N/A'}</p>
        <p class="mb-1"><strong>Email:</strong> ${order.userEmail || 'N/A'}</p>
        <p class="mb-1"><strong>Alamat:</strong> ${order.shippingAddress || 'N/A'}</p>
        <hr class="border-secondary">
        <h6 class="text-light">Item Pesanan</h6>
        ${itemsHtml || '<p class="text-muted">Tidak ada item</p>'}
        <hr class="border-secondary">
        <div class="d-flex justify-content-between">
            <strong>Total:</strong>
            <strong class="text-danger">${totalAmount}</strong>
        </div>
        ${getDetailActionButtons(order)}
    `;

    // Highlight the selected row
    document.querySelectorAll('#orderTableBody tr').forEach(tr => {
        tr.classList.remove('table-active');
        if (tr.dataset.id == order.id) {
            tr.classList.add('table-active');
        }
    });
}

/**
 * Get action buttons for detail card
 */
function getDetailActionButtons(order) {
    const status = order.status?.toLowerCase();
    
    if (status === 'pending') {
        return `
            <div class="mt-3 d-flex gap-2">
                <button class="btn btn-success flex-grow-1" onclick="approveOrder(${order.id})">✓ Setujui Pesanan</button>
                <button class="btn btn-danger flex-grow-1" onclick="rejectOrder(${order.id})">✗ Tolak Pesanan</button>
            </div>
        `;
    } else if (status === 'cancelled' || status === 'delivered') {
        return '';
    } else {
        const nextStatus = getNextStatus(status);
        if (nextStatus) {
            return `
                <div class="mt-3">
                    <button class="btn btn-primary w-100" onclick="updateOrderStatus(${order.id}, '${nextStatus.value}', '${status}')">
                        ${nextStatus.label}
                    </button>
                </div>
            `;
        }
        return '';
    }
}

/**
 * Get next status for order
 */
function getNextStatus(currentStatus) {
    const next = {
        approved: { value: 'processing', label: '→ Proses Pesanan' },
        processing: { value: 'shipped', label: '→ Kirim Pesanan' },
        shipped: { value: 'delivered', label: '→ Tandai Diterima' }
    };
    return next[currentStatus?.toLowerCase()];
}

/**
 * Approve order
 */
async function approveOrder(id) {
    if (!confirm('Setujui pesanan ini?')) return;

    const btn = event.target;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm"></span>';

    try {
        const response = await f1api.request('PATCH', `/orders/${id}/approve`);
        if (response.success) {
            showToast('Pesanan berhasil disetujui!', 'success');
            await loadOrders();
            if (selectedOrderId === id) {
                viewOrderDetail(id);
            }
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'danger');
    } finally {
        btn.disabled = false;
        btn.innerHTML = '✓ Setujui';
    }
}

/**
 * Reject order
 */
async function rejectOrder(id) {
    const reason = prompt('Alasan penolakan (opsional):');
    if (reason === null) return; // User cancelled

    const btn = event.target;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm"></span>';

    try {
        const response = await f1api.request('PATCH', `/orders/${id}/reject`);
        if (response.success) {
            showToast('Pesanan berhasil ditolak!', 'warning');
            await loadOrders();
            if (selectedOrderId === id) {
                viewOrderDetail(id);
            }
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'danger');
    } finally {
        btn.disabled = false;
        btn.innerHTML = '✗ Tolak';
    }
}

/**
 * Update order status
 */
async function updateOrderStatus(id, newStatus, currentStatus) {
    if (newStatus === currentStatus) return;

    try {
        const response = await f1api.request('PATCH', `/orders/${id}/status`, { status: newStatus });
        if (response.success) {
            showToast('Status pesanan berhasil diperbarui!', 'success');
            await loadOrders();
            if (selectedOrderId === id) {
                viewOrderDetail(id);
            }
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'danger');
    }
}

/**
 * Render pagination
 */
function renderPagination(pageData) {
    const pagination = document.getElementById('pagination');
    if (!pagination) return;

    const totalPages = pageData.totalPages || 1;
    const currentPageNum = pageData.page || 0;

    if (totalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }

    let html = '<nav><ul class="pagination pagination-sm justify-content-center">';
    
    // Previous button
    html += `<li class="page-item ${currentPageNum === 0 ? 'disabled' : ''}">
        <a class="page-link bg-dark text-light border-secondary" href="#" onclick="goToPage(${currentPageNum - 1})">&laquo;</a>
    </li>`;

    // Page numbers
    for (let i = 0; i < totalPages; i++) {
        html += `<li class="page-item ${i === currentPageNum ? 'active' : ''}">
            <a class="page-link ${i === currentPageNum ? 'bg-danger border-danger' : 'bg-dark text-light border-secondary'}" 
               href="#" onclick="goToPage(${i})">${i + 1}</a>
        </li>`;
    }

    // Next button
    html += `<li class="page-item ${currentPageNum === totalPages - 1 ? 'disabled' : ''}">
        <a class="page-link bg-dark text-light border-secondary" href="#" onclick="goToPage(${currentPageNum + 1})">&raquo;</a>
    </li>`;

    html += '</ul></nav>';
    pagination.innerHTML = html;
}

/**
 * Go to specific page
 */
async function goToPage(page) {
    event.preventDefault();
    currentPage = page;
    await loadOrders();
}

/**
 * Update summary statistics
 */
function updateSummaryStats(orders) {
    const pendingCount = document.getElementById('pendingCount');
    const processingCount = document.getElementById('processingCount');
    const completedCount = document.getElementById('completedCount');

    if (pendingCount) {
        const count = orders.filter(o => o.status?.toLowerCase() === 'pending').length;
        pendingCount.textContent = count;
    }
    if (processingCount) {
        const count = orders.filter(o => ['approved', 'processing', 'shipped'].includes(o.status?.toLowerCase())).length;
        processingCount.textContent = count;
    }
    if (completedCount) {
        const count = orders.filter(o => o.status?.toLowerCase() === 'delivered').length;
        completedCount.textContent = count;
    }
}

/**
 * Show toast notification
 */
function showToast(message, type = 'info') {
    // Create toast container if not exists
    let toastContainer = document.getElementById('toastContainer');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toastContainer';
        toastContainer.className = 'toast-container position-fixed top-0 end-0 p-3';
        toastContainer.style.zIndex = '9999';
        document.body.appendChild(toastContainer);
    }

    const toastId = 'toast-' + Date.now();
    const toastHtml = `
        <div id="${toastId}" class="toast align-items-center text-white bg-${type} border-0" role="alert">
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>
    `;
    
    toastContainer.insertAdjacentHTML('beforeend', toastHtml);
    
    const toastEl = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastEl, { delay: 3000 });
    toast.show();
    
    toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
}
