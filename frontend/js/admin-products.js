/**
 * Admin Products Page - API Integration (Improved)
 * Handles CRUD operations for product management with filters, pagination, and better UX
 */

let currentEditId = null;
let categories = [];
let teams = [];
let currentPage = 0;
const pageSize = 10;
let currentCategoryFilter = '';
let currentTeamFilter = '';
let currentSearch = '';

document.addEventListener('DOMContentLoaded', async () => {
    // Check authentication
    if (!f1api.isAuthenticated()) {
        alert('Silakan login terlebih dahulu');
        window.location.href = '../../index.html';
        return;
    }

    await loadCategories();
    await loadTeams();
    await loadProducts();
    await loadExistingImages();
    setupForm();
    setupFilters();
});

/**
 * Setup filter and search handlers
 */
function setupFilters() {
    const categoryFilter = document.getElementById('categoryFilter');
    const teamFilter = document.getElementById('teamFilter');
    const searchInput = document.getElementById('searchInput');
    const searchBtn = document.getElementById('searchBtn');

    if (categoryFilter) {
        categoryFilter.addEventListener('change', async () => {
            currentCategoryFilter = categoryFilter.value;
            currentPage = 0;
            await loadProducts();
        });
    }

    if (teamFilter) {
        teamFilter.addEventListener('change', async () => {
            currentTeamFilter = teamFilter.value;
            currentPage = 0;
            await loadProducts();
        });
    }

    if (searchInput && searchBtn) {
        searchBtn.addEventListener('click', async () => {
            currentSearch = searchInput.value.trim();
            currentPage = 0;
            await loadProducts();
        });

        searchInput.addEventListener('keypress', async (e) => {
            if (e.key === 'Enter') {
                currentSearch = searchInput.value.trim();
                currentPage = 0;
                await loadProducts();
            }
        });
    }
}

/**
 * Load products from API with filters
 */
async function loadProducts() {
    const tableBody = document.getElementById('productTableBody');
    tableBody.innerHTML = '<tr><td colspan="7" class="text-center"><div class="spinner-border spinner-border-sm text-light"></div> Memuat...</td></tr>';

    try {
        const params = {
            page: currentPage,
            size: pageSize
        };
        
        if (currentCategoryFilter) params.categoryId = currentCategoryFilter;
        if (currentTeamFilter) params.teamId = currentTeamFilter;
        if (currentSearch) params.search = currentSearch;

        const response = await f1api.getProducts(params);
        
        if (response.success && response.data) {
            renderProductTable(response.data.content || []);
            renderPagination(response.data);
            updateStats(response.data.content || []);
        } else {
            tableBody.innerHTML = '<tr><td colspan="7" class="text-center text-danger">Gagal memuat data</td></tr>';
        }
    } catch (error) {
        console.error('Error loading products:', error);
        tableBody.innerHTML = `<tr><td colspan="7" class="text-center text-danger">${error.message}</td></tr>`;
    }
}

/**
 * Load categories for dropdown
 */
async function loadCategories() {
    try {
        const response = await f1api.getCategories({ size: 100 });
        if (response.success && response.data.content) {
            categories = response.data.content;
            updateCategoryDropdowns();
        }
    } catch (error) {
        console.error('Error loading categories:', error);
    }
}

/**
 * Load teams for dropdown
 */
async function loadTeams() {
    try {
        const response = await f1api.getTeams({ size: 100 });
        if (response.success && response.data.content) {
            teams = response.data.content;
            updateTeamDropdowns();
        }
    } catch (error) {
        console.error('Error loading teams:', error);
    }
}

/**
 * Update category dropdowns (form and filter)
 */
function updateCategoryDropdowns() {
    // Form dropdown
    const kategoriSelect = document.getElementById('kategori');
    if (kategoriSelect) {
        kategoriSelect.innerHTML = '<option value="">-- Pilih Kategori --</option>';
        categories.forEach(cat => {
            kategoriSelect.innerHTML += `<option value="${cat.id}">${cat.name}</option>`;
        });
    }

    // Filter dropdown
    const categoryFilter = document.getElementById('categoryFilter');
    if (categoryFilter) {
        categoryFilter.innerHTML = '<option value="">Semua Kategori</option>';
        categories.forEach(cat => {
            categoryFilter.innerHTML += `<option value="${cat.id}">${cat.name}</option>`;
        });
    }
}

/**
 * Update team dropdowns (form and filter)
 */
function updateTeamDropdowns() {
    // Form dropdown
    const teamSelect = document.getElementById('team');
    if (teamSelect) {
        teamSelect.innerHTML = '<option value="">-- Pilih Tim --</option>';
        teams.forEach(team => {
            teamSelect.innerHTML += `<option value="${team.id}">${team.name}</option>`;
        });
    }

    // Filter dropdown
    const teamFilter = document.getElementById('teamFilter');
    if (teamFilter) {
        teamFilter.innerHTML = '<option value="">Semua Tim</option>';
        teams.forEach(team => {
            teamFilter.innerHTML += `<option value="${team.id}">${team.name}</option>`;
        });
    }
}

/**
 * Render products to table
 */
function renderProductTable(products) {
    const tableBody = document.getElementById('productTableBody');
    tableBody.innerHTML = '';

    if (products.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="7" class="text-center">Tidak ada produk</td></tr>';
        return;
    }

    products.forEach(product => {
        const tr = document.createElement('tr');
        tr.dataset.id = product.id;
        
        // Resolve image URL - handle different path formats
        let imageUrl = 'https://placehold.co/60x60/333333/FFFFFF?text=F1';
        if (product.image) {
            let imgPath = product.image;
            
            // Handle full URLs
            if (imgPath.startsWith('http')) {
                imageUrl = imgPath;
            } else {
                // Strip common prefixes to get just the filename
                imgPath = imgPath.replace(/^frontend\/images\/products\//, '');
                imgPath = imgPath.replace(/^images\/products\//, '');
                imgPath = imgPath.replace(/^products\//, '');
                
                // Build correct path
                imageUrl = '../../images/products/' + imgPath;
            }
        }
        
        const price = formatCurrency(product.price);
        const stockClass = getStockClass(product.stock);

        tr.innerHTML = `
            <td>
                <img src="${imageUrl}" alt="${product.name}" class="rounded" width="50" height="50" 
                     style="object-fit: cover;" 
                     onerror="this.src='https://placehold.co/60x60/333333/FFFFFF?text=F1'">
            </td>
            <td>
                <strong>${product.name}</strong>
                ${!product.isActive ? '<span class="badge bg-secondary ms-1">Nonaktif</span>' : ''}
            </td>
            <td><span class="badge bg-dark">${product.team?.name || 'N/A'}</span></td>
            <td>${product.category?.name || 'N/A'}</td>
            <td>${price}</td>
            <td class="${stockClass}">${product.stock}</td>
            <td>
                <button class="btn btn-outline-info btn-sm" onclick="editProduct(${product.id})" title="Edit">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-outline-danger btn-sm" onclick="deleteProduct(${product.id}, '${escapeHtml(product.name)}')" title="Hapus">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        `;
        tableBody.appendChild(tr);
    });
}

/**
 * Get stock CSS class
 */
function getStockClass(stock) {
    if (stock === 0) return 'stock-out fw-bold';
    if (stock < 10) return 'stock-low fw-bold';
    return 'stock-ok';
}

/**
 * Format currency
 */
function formatCurrency(amount) {
    return 'Rp ' + parseInt(amount || 0).toLocaleString('id-ID');
}

/**
 * Escape HTML to prevent XSS
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Setup form submission
 */
function setupForm() {
    const form = document.getElementById('productForm');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const submitBtn = document.getElementById('submitBtn');
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm"></span> Menyimpan...';

        const productData = {
            name: document.getElementById('namaProduk').value,
            teamId: parseInt(document.getElementById('team').value) || null,
            categoryId: parseInt(document.getElementById('kategori').value) || null,
            price: parseFloat(document.getElementById('harga').value),
            stock: parseInt(document.getElementById('stok').value),
            description: document.getElementById('deskripsi').value || '',
            image: document.getElementById('gambar').value || null,
            isActive: document.getElementById('isActive').checked
        };

        try {
            let response;
            if (currentEditId) {
                response = await f1api.request('PUT', `/products/${currentEditId}`, productData);
                if (response.success) {
                    showToast('Produk berhasil diperbarui!', 'success');
                }
            } else {
                response = await f1api.request('POST', '/products', productData);
                if (response.success) {
                    showToast('Produk berhasil ditambahkan!', 'success');
                }
            }

            resetForm();
            await loadProducts();
        } catch (error) {
            showToast('Error: ' + error.message, 'danger');
        } finally {
            submitBtn.disabled = false;
            submitBtn.innerHTML = currentEditId ? '<i class="bi bi-check-lg"></i> Update Produk' : '<i class="bi bi-plus-lg"></i> Tambah Produk';
        }
    });
}

/**
 * Edit product - populate form
 */
async function editProduct(id) {
    try {
        const response = await f1api.getProductById(id);
        if (response.success && response.data) {
            const product = response.data;
            
            document.getElementById('namaProduk').value = product.name;
            document.getElementById('harga').value = product.price;
            document.getElementById('stok').value = product.stock;
            document.getElementById('deskripsi').value = product.description || '';
            document.getElementById('gambar').value = product.image || '';
            document.getElementById('isActive').checked = product.isActive !== false;
            
            // Set dropdown values with a small delay to ensure options are loaded
            setTimeout(() => {
                const teamSelect = document.getElementById('team');
                const kategoriSelect = document.getElementById('kategori');
                
                const teamId = product.team?.id || product.teamId;
                const categoryId = product.category?.id || product.categoryId;
                const teamName = product.team?.name || product.teamName;
                const categoryName = product.category?.name || product.categoryName;
                
                if (teamSelect && teamId) {
                    teamSelect.value = teamId;
                    // If value not set, try to find by text
                    if (!teamSelect.value && teamName) {
                        for (let opt of teamSelect.options) {
                            if (opt.text === teamName) {
                                teamSelect.value = opt.value;
                                break;
                            }
                        }
                    }
                }
                
                if (kategoriSelect && categoryId) {
                    kategoriSelect.value = categoryId;
                    // If value not set, try to find by text
                    if (!kategoriSelect.value && categoryName) {
                        for (let opt of kategoriSelect.options) {
                            if (opt.text === categoryName) {
                                kategoriSelect.value = opt.value;
                                break;
                            }
                        }
                    }
                }
            }, 100);
            
            // Update image preview
            updateImagePreview(product.image);
            
            currentEditId = id;
            
            // Update UI
            document.getElementById('formTitle').textContent = 'Edit Produk';
            document.getElementById('submitBtn').innerHTML = '<i class="bi bi-check-lg"></i> Update Produk';
            document.getElementById('cancelBtn').style.display = 'block';
            
            // Highlight form
            document.querySelector('.product-form-card').scrollIntoView({ behavior: 'smooth' });
        }
    } catch (error) {
        showToast('Error memuat data produk: ' + error.message, 'danger');
    }
}

/**
 * Update image preview
 */
function updateImagePreview(imagePath) {
    const previewContainer = document.getElementById('imagePreview');
    if (!previewContainer) return;

    if (imagePath) {
        let imgPath = imagePath;
        let imageUrl = imagePath;
        
        if (!imgPath.startsWith('http') && !imgPath.startsWith('data:')) {
            // Strip common prefixes to get just the filename
            imgPath = imgPath.replace(/^frontend\/images\/products\//, '');
            imgPath = imgPath.replace(/^images\/products\//, '');
            imgPath = imgPath.replace(/^products\//, '');
            
            // Build correct path
            imageUrl = '../../images/products/' + imgPath;
        }
        previewContainer.innerHTML = `
            <img src="${imageUrl}" alt="Preview" class="img-thumbnail mt-2" 
                 style="max-height: 100px; background: #333;"
                 onerror="this.src='https://placehold.co/100x100/333333/FFFFFF?text=No+Image'">
            <small class="d-block text-muted mt-1">${imagePath}</small>
        `;
    } else {
        previewContainer.innerHTML = '';
    }
}

/**
 * Select existing image from dropdown
 */
function selectExistingImage(value) {
    if (value) {
        document.getElementById('gambar').value = value;
        document.getElementById('imageFile').value = '';
        updateImagePreview(value);
    }
}

/**
 * Preview image on input change
 */
function previewImage(value) {
    document.getElementById('imageFile').value = '';
    document.getElementById('imageSelect').value = '';
    updateImagePreview(value);
}

/**
 * Handle image file upload
 */
async function handleImageUpload(input) {
    const file = input.files[0];
    if (!file) return;

    // Validate file type
    const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
    if (!allowedTypes.includes(file.type)) {
        showToast('Tipe file tidak valid. Gunakan JPG, PNG, GIF, atau WebP.', 'warning');
        input.value = '';
        return;
    }

    // Validate file size (5MB)
    if (file.size > 5 * 1024 * 1024) {
        showToast('File terlalu besar. Maksimal 5MB.', 'warning');
        input.value = '';
        return;
    }

    // Show progress
    const progressDiv = document.getElementById('uploadProgress');
    const progressBar = progressDiv.querySelector('.progress-bar');
    progressDiv.style.display = 'block';
    progressBar.style.width = '30%';

    try {
        // Create FormData
        const formData = new FormData();
        formData.append('file', file);

        progressBar.style.width = '60%';

        // Upload via API
        const token = localStorage.getItem('f1_token');
        const response = await fetch('http://localhost:8000/api/admin/upload', {
            method: 'POST',
            headers: {
                'Authorization': 'Bearer ' + token
            },
            body: formData
        });

        progressBar.style.width = '90%';

        const result = await response.json();

        if (result.success && result.data) {
            // Set the image path
            document.getElementById('gambar').value = result.data.path;
            updateImagePreview(result.data.path);
            showToast('Gambar berhasil diupload!', 'success');
        } else {
            showToast('Upload gagal: ' + (result.message || 'Unknown error'), 'danger');
        }
    } catch (error) {
        console.error('Upload error:', error);
        showToast('Upload gagal: ' + error.message, 'danger');
    } finally {
        progressBar.style.width = '100%';
        setTimeout(() => {
            progressDiv.style.display = 'none';
            progressBar.style.width = '0%';
        }, 500);
    }
}

/**
 * Load existing images for dropdown
 */
async function loadExistingImages() {
    const imageSelect = document.getElementById('imageSelect');
    if (!imageSelect) return;

    try {
        // Get products to find existing images
        const response = await f1api.getProducts({ size: 50 });
        if (response.success && response.data.content) {
            const images = new Set();
            response.data.content.forEach(product => {
                if (product.image) {
                    images.add(product.image);
                }
            });

            imageSelect.innerHTML = '<option value="">-- Atau Pilih Gambar Existing --</option>';
            images.forEach(img => {
                const filename = img.split('/').pop();
                imageSelect.innerHTML += `<option value="${img}">${filename}</option>`;
            });
        }
    } catch (error) {
        console.error('Error loading existing images:', error);
    }
}

/**
 * Cancel edit mode
 */
function cancelEdit() {
    resetForm();
}

/**
 * Reset form to add mode
 */
function resetForm() {
    const form = document.getElementById('productForm');
    form.reset();
    document.getElementById('isActive').checked = true;
    
    currentEditId = null;
    document.getElementById('formTitle').textContent = 'Tambah Produk Baru';
    document.getElementById('submitBtn').innerHTML = '<i class="bi bi-plus-lg"></i> Tambah Produk';
    document.getElementById('cancelBtn').style.display = 'none';
}

/**
 * Delete product
 */
async function deleteProduct(id, name) {
    if (!confirm(`Hapus produk "${name}" dari daftar?`)) {
        return;
    }

    try {
        const response = await f1api.request('DELETE', `/products/${id}`);
        if (response.success) {
            showToast('Produk berhasil dihapus!', 'success');
            await loadProducts();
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
        pagination.innerHTML = `<small class="text-muted">Total: ${pageData.totalElements || 0} produk</small>`;
        return;
    }

    let html = `<div class="d-flex justify-content-between align-items-center">
        <small class="text-muted">Total: ${pageData.totalElements || 0} produk</small>
        <nav><ul class="pagination pagination-sm mb-0">`;
    
    // Previous
    html += `<li class="page-item ${currentPageNum === 0 ? 'disabled' : ''}">
        <a class="page-link bg-dark text-light border-secondary" href="#" onclick="goToPage(${currentPageNum - 1})">&laquo;</a>
    </li>`;

    // Pages
    for (let i = 0; i < Math.min(totalPages, 5); i++) {
        html += `<li class="page-item ${i === currentPageNum ? 'active' : ''}">
            <a class="page-link ${i === currentPageNum ? 'bg-danger border-danger' : 'bg-dark text-light border-secondary'}" 
               href="#" onclick="goToPage(${i})">${i + 1}</a>
        </li>`;
    }

    // Next
    html += `<li class="page-item ${currentPageNum === totalPages - 1 ? 'disabled' : ''}">
        <a class="page-link bg-dark text-light border-secondary" href="#" onclick="goToPage(${currentPageNum + 1})">&raquo;</a>
    </li>`;

    html += '</ul></nav></div>';
    pagination.innerHTML = html;
}

/**
 * Go to page
 */
async function goToPage(page) {
    event.preventDefault();
    currentPage = page;
    await loadProducts();
}

/**
 * Update stats cards
 */
function updateStats(products) {
    const totalEl = document.getElementById('totalProducts');
    const lowEl = document.getElementById('lowStock');
    const outEl = document.getElementById('outOfStock');

    if (totalEl) totalEl.textContent = products.length;
    if (lowEl) lowEl.textContent = products.filter(p => p.stock > 0 && p.stock < 10).length;
    if (outEl) outEl.textContent = products.filter(p => p.stock === 0).length;
}

/**
 * Show toast notification
 */
function showToast(message, type = 'info') {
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
