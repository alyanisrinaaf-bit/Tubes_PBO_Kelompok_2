/**
 * Admin Users Page - API Integration
 * Handles CRUD operations for user management
 */

document.addEventListener('DOMContentLoaded', async () => {
    // Check authentication
    if (!f1api.isAuthenticated()) {
        alert('Silakan login terlebih dahulu');
        window.location.href = '../../index.html';
        return;
    }

    await loadUsers();
    setupForm();
});

let currentEditId = null;

/**
 * Load users from API and render table
 */
async function loadUsers() {
    const tableBody = document.getElementById('userTable');
    tableBody.innerHTML = '<tr><td colspan="5" class="text-center">Loading...</td></tr>';

    try {
        const response = await f1api.getUsers({ size: 100 });
        if (response.success && response.data.content) {
            renderUserTable(response.data.content);
        } else {
            tableBody.innerHTML = '<tr><td colspan="5" class="text-center text-danger">Gagal memuat data</td></tr>';
        }
    } catch (error) {
        console.error('Error loading users:', error);
        tableBody.innerHTML = `<tr><td colspan="5" class="text-center text-danger">${error.message}</td></tr>`;
    }
}

/**
 * Render users to table
 */
function renderUserTable(users) {
    const tableBody = document.getElementById('userTable');
    tableBody.innerHTML = '';

    users.forEach(user => {
        const tr = document.createElement('tr');
        tr.dataset.id = user.id;
        
        const roleDisplay = user.role.charAt(0).toUpperCase() + user.role.slice(1).toLowerCase();
        const aksesText = getRoleAccess(user.role);
        const isAdmin = user.role.toUpperCase() === 'ADMIN';

        tr.innerHTML = `
            <td>${user.name}</td>
            <td>${user.email}</td>
            <td class="${isAdmin ? 'text-danger fw-bold' : ''}">${roleDisplay}</td>
            <td>${aksesText}</td>
            <td>
                ${isAdmin ? 
                    '<button class="btn btn-secondary btn-sm" disabled>Admin</button>' :
                    `<button class="btn btn-outline-light btn-sm" onclick="editUser(${user.id})">Edit</button>
                     <button class="btn btn-danger btn-sm" onclick="deleteUser(${user.id}, '${user.name}')">Hapus</button>`
                }
            </td>
        `;
        tableBody.appendChild(tr);
    });

    if (users.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="5" class="text-center">Tidak ada user</td></tr>';
    }
}

/**
 * Get access description based on role
 */
function getRoleAccess(role) {
    switch (role.toUpperCase()) {
        case 'ADMIN': return 'Semua Akses (Full Control)';
        case 'CUSTOMER': return 'Akses Pelanggan';
        default: return 'Akses Terbatas';
    }
}

/**
 * Setup form submission
 */
function setupForm() {
    const form = document.getElementById('formUser');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const submitBtn = form.querySelector('button[type="submit"]');
        const originalText = submitBtn.textContent;
        submitBtn.disabled = true;
        submitBtn.textContent = 'Loading...';

        const userData = {
            name: document.getElementById('nama').value,
            email: document.getElementById('email').value,
            password: document.getElementById('password').value,
            role: document.getElementById('role').value.toUpperCase()
        };

        try {
            let response;
            if (currentEditId) {
                // Update existing user
                response = await f1api.request('PUT', `/users/${currentEditId}`, userData);
                if (response.success) {
                    alert('User berhasil diperbarui!');
                }
            } else {
                // Create new user
                response = await f1api.request('POST', '/users', userData);
                if (response.success) {
                    alert('User berhasil ditambahkan!');
                }
            }

            currentEditId = null;
            form.reset();
            submitBtn.textContent = 'Tambah User';
            await loadUsers();
        } catch (error) {
            alert('Error: ' + error.message);
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = originalText;
        }
    });
}

/**
 * Edit user - populate form
 */
async function editUser(id) {
    try {
        const response = await f1api.getUserById(id);
        if (response.success && response.data) {
            const user = response.data;
            document.getElementById('nama').value = user.name;
            document.getElementById('email').value = user.email;
            document.getElementById('role').value = user.role.toLowerCase();
            document.getElementById('password').value = '';
            
            currentEditId = id;
            
            const submitBtn = document.querySelector('#formUser button[type="submit"]');
            submitBtn.textContent = 'Update User';
            
            window.scrollTo({ top: 0, behavior: 'smooth' });
        }
    } catch (error) {
        alert('Error memuat data user: ' + error.message);
    }
}

/**
 * Delete user
 */
async function deleteUser(id, name) {
    if (!confirm(`Yakin ingin menghapus user "${name}"?`)) {
        return;
    }

    try {
        const response = await f1api.request('DELETE', `/users/${id}`);
        if (response.success) {
            alert('User berhasil dihapus!');
            await loadUsers();
        }
    } catch (error) {
        alert('Error: ' + error.message);
    }
}

/**
 * Change user role (legacy function for compatibility)
 */
function ubahRole(btn) {
    const row = btn.closest('tr');
    const id = row.dataset.id;
    if (id) {
        editUser(parseInt(id));
    }
}

/**
 * Delete user (legacy function for compatibility)
 */
function hapusUser(btn) {
    const row = btn.closest('tr');
    const id = row.dataset.id;
    const nama = row.children[0].textContent;
    if (id) {
        deleteUser(parseInt(id), nama);
    }
}
