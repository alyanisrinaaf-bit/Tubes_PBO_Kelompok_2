window.openModal = function() {
    document.getElementById('login-modal').style.display = 'flex';
    switchToLogin();
}

window.closeModal = function() {
    document.getElementById('login-modal').style.display = 'none';
}


function switchToRegister() {
    document.getElementById('login-content').style.display = 'none';
    document.getElementById('register-content').style.display = 'block';
    
}


function switchToLogin() {
    document.getElementById('login-content').style.display = 'block';
    document.getElementById('register-content').style.display = 'none';
    
}

document.addEventListener('DOMContentLoaded', () => {
    const switchToRegisterLink = document.getElementById('switch-to-register-link');
    const switchToLoginLink = document.getElementById('switch-to-login-link');
    const loginForm = document.getElementById('login-form');
    const registerForm = document.getElementById('register-form');

    if (switchToRegisterLink) {
        switchToRegisterLink.addEventListener('click', function(event) {
            event.preventDefault();
            switchToRegister();
        });
    }

    if (switchToLoginLink) {
        switchToLoginLink.addEventListener('click', function(event) {
            event.preventDefault();
            switchToLogin();
        });
    }

    if (loginForm) {
        loginForm.addEventListener('submit', async function(event) {
            event.preventDefault(); 
            const email = document.getElementById('username').value;
            const password = document.getElementById('password').value;
            
            if (!email || !password) {
                alert('Harap isi semua field.');
                return;
            }

            // Disable submit button during request
            const submitBtn = loginForm.querySelector('button[type="submit"]');
            const originalText = submitBtn.textContent;
            submitBtn.disabled = true;
            submitBtn.textContent = 'Loading...';

            try {
                const result = await f1api.login(email, password);
                if (result.success) {
                    const userName = result.data.user.name;
                    const userRole = result.data.user.role;
                    alert('Login berhasil! Selamat datang, ' + userName);
                    closeModal();
                    
                    // Redirect to admin dashboard if user is admin
                    if (userRole === 'ADMIN') {
                        window.location.href = 'pages/admin/admin-dashboard.html';
                    }
                } else {
                    alert('Login gagal: ' + (result.message || 'Unknown error'));
                }
            } catch (error) {
                alert('Login gagal: ' + error.message);
            } finally {
                // Re-enable submit button
                submitBtn.disabled = false;
                submitBtn.textContent = originalText;
            }
        });
    }


    if (registerForm) {
        registerForm.addEventListener('submit', function(event) {
            event.preventDefault(); 
            const name = document.getElementById('reg-name').value;
            const email = document.getElementById('reg-email').value;
            const password = document.getElementById('reg-password').value;

            if (name && email && password) {
                alert('Pendaftaran berhasil! Silakan masuk dengan email Anda: ' + email);
                switchToLogin(); 
            } else {
                alert('Harap isi semua field pendaftaran.');
            }
        });
    }
});