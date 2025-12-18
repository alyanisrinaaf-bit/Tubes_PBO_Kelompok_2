/**
 * F1 Merchandise API Client
 * JavaScript class for interacting with the F1 Merchandise E-Commerce Backend API.
 */

// API Configuration
const API_BASE_URL = 'http://localhost:8000/api/admin';

/**
 * F1 API Client Class
 * Handles authentication and API requests.
 */
class F1API {
    constructor() {
        this.token = localStorage.getItem('authToken');
    }

    /**
     * Sets the authentication token.
     * @param {string} token - The bearer token
     */
    setToken(token) {
        this.token = token;
        localStorage.setItem('authToken', token);
    }

    /**
     * Clears the authentication token.
     */
    clearToken() {
        this.token = null;
        localStorage.removeItem('authToken');
    }

    /**
     * Checks if user is authenticated.
     * @returns {boolean} True if token exists
     */
    isAuthenticated() {
        return this.token !== null && this.token !== '';
    }

    /**
     * Gets authorization headers.
     * @param {boolean} includeAuth - Whether to include Authorization header
     * @returns {Object} Headers object
     */
    getHeaders(includeAuth = true) {
        const headers = {
            'Content-Type': 'application/json'
        };
        if (includeAuth && this.token) {
            headers['Authorization'] = `Bearer ${this.token}`;
        }
        return headers;
    }

    /**
     * Generic request method.
     * @param {string} method - HTTP method
     * @param {string} endpoint - API endpoint
     * @param {Object} body - Request body (optional)
     * @param {boolean} requireAuth - Whether request requires auth
     * @returns {Promise<Object>} API response data
     */
    async request(method, endpoint, body = null, requireAuth = true) {
        const options = {
            method: method,
            headers: this.getHeaders(requireAuth)
        };

        if (body) {
            options.body = JSON.stringify(body);
        }

        try {
            const response = await fetch(`${API_BASE_URL}${endpoint}`, options);
            
            // Handle 401 Unauthorized - auto logout
            if (response.status === 401) {
                this.handleUnauthorized();
                throw new Error('Session expired. Please login again.');
            }
            
            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || `API Error: ${response.status}`);
            }

            return data;
        } catch (error) {
            if (error.name === 'TypeError') {
                throw new Error('Network error. Please check if the server is running.');
            }
            throw error;
        }
    }

    /**
     * Handle unauthorized (401) response - clear token and redirect to login.
     */
    handleUnauthorized() {
        this.clearToken();
        localStorage.removeItem('f1_token');
        localStorage.removeItem('f1_user');
        
        // Show alert and redirect to login
        alert('Sesi Anda telah berakhir. Silakan login kembali.');
        
        // Determine redirect path based on current location
        const currentPath = window.location.pathname;
        if (currentPath.includes('/pages/admin/')) {
            window.location.href = '../../index.html';
        } else if (currentPath.includes('/pages/')) {
            window.location.href = '../index.html';
        } else {
            window.location.href = 'index.html';
        }
    }

    // ==================== Authentication ====================

    /**
     * Login with email and password.
     * @param {string} email - User email
     * @param {string} password - User password
     * @returns {Promise<Object>} Login response with token and user info
     */
    async login(email, password) {
        const data = await this.request('POST', '/auth/login', { email, password }, false);
        if (data.success && data.data && data.data.token) {
            this.setToken(data.data.token);
        }
        return data;
    }

    /**
     * Logout the current user.
     * @returns {Promise<Object>} Logout response
     */
    async logout() {
        try {
            const result = await this.request('POST', '/auth/logout');
            return result;
        } finally {
            this.clearToken();
        }
    }

    /**
     * Get the current authenticated user.
     * @returns {Promise<Object>} Current user response
     */
    async getCurrentUser() {
        return this.request('GET', '/auth/me');
    }

    // ==================== Teams ====================

    /**
     * Get all teams.
     * @param {Object} params - Query parameters (page, size)
     * @returns {Promise<Object>} Paginated teams response
     */
    async getTeams(params = {}) {
        const query = new URLSearchParams(params).toString();
        return this.request('GET', `/teams?${query}`);
    }

    /**
     * Get team by ID.
     * @param {number} id - Team ID
     * @returns {Promise<Object>} Team response
     */
    async getTeamById(id) {
        return this.request('GET', `/teams/${id}`);
    }

    // ==================== Products ====================

    /**
     * Get all products with optional filters.
     * @param {Object} params - Query parameters (page, size, teamId, categoryId, active, inStock, search)
     * @returns {Promise<Object>} Paginated products response
     */
    async getProducts(params = {}) {
        const query = new URLSearchParams(params).toString();
        return this.request('GET', `/products?${query}`);
    }

    /**
     * Get product by ID.
     * @param {number} id - Product ID
     * @returns {Promise<Object>} Product response
     */
    async getProductById(id) {
        return this.request('GET', `/products/${id}`);
    }

    // ==================== Categories ====================

    /**
     * Get all categories.
     * @param {Object} params - Query parameters (page, size)
     * @returns {Promise<Object>} Paginated categories response
     */
    async getCategories(params = {}) {
        const query = new URLSearchParams(params).toString();
        return this.request('GET', `/categories?${query}`);
    }

    /**
     * Get category by ID.
     * @param {number} id - Category ID
     * @returns {Promise<Object>} Category response
     */
    async getCategoryById(id) {
        return this.request('GET', `/categories/${id}`);
    }

    // ==================== Dashboard ====================

    /**
     * Get all dashboard data.
     * @param {Object} params - Query parameters (recentOrdersLimit, topProductsLimit)
     * @returns {Promise<Object>} Dashboard response with stats, recent orders, and top products
     */
    async getDashboard(params = {}) {
        const query = new URLSearchParams(params).toString();
        return this.request('GET', `/dashboard?${query}`);
    }

    /**
     * Get dashboard statistics only.
     * @returns {Promise<Object>} Dashboard stats response
     */
    async getDashboardStats() {
        return this.request('GET', '/dashboard/stats');
    }

    // ==================== Users ====================

    /**
     * Get all users with optional filters.
     * @param {Object} params - Query parameters (page, size, role, active, search)
     * @returns {Promise<Object>} Paginated users response
     */
    async getUsers(params = {}) {
        const query = new URLSearchParams(params).toString();
        return this.request('GET', `/users?${query}`);
    }

    /**
     * Get user by ID.
     * @param {number} id - User ID
     * @returns {Promise<Object>} User response
     */
    async getUserById(id) {
        return this.request('GET', `/users/${id}`);
    }

    // ==================== Orders ====================

    /**
     * Get all orders with optional filters.
     * @param {Object} params - Query parameters (page, size, status, userId, search)
     * @returns {Promise<Object>} Paginated orders response
     */
    async getOrders(params = {}) {
        const query = new URLSearchParams(params).toString();
        return this.request('GET', `/orders?${query}`);
    }

    /**
     * Get order by ID.
     * @param {number} id - Order ID
     * @returns {Promise<Object>} Order response with items
     */
    async getOrderById(id) {
        return this.request('GET', `/orders/${id}`);
    }

    // ==================== Reports ====================

    /**
     * Get sales report.
     * @param {string} startDate - Start date (YYYY-MM-DD)
     * @param {string} endDate - End date (YYYY-MM-DD)
     * @param {string} groupBy - Group by (day, week, month)
     * @returns {Promise<Object>} Sales report response
     */
    async getSalesReport(startDate, endDate, groupBy = 'day') {
        return this.request('GET', `/reports/sales?startDate=${startDate}&endDate=${endDate}&groupBy=${groupBy}`);
    }

    /**
     * Get product report.
     * @param {string} startDate - Start date (YYYY-MM-DD)
     * @param {string} endDate - End date (YYYY-MM-DD)
     * @returns {Promise<Object>} Product report response
     */
    async getProductReport(startDate, endDate) {
        return this.request('GET', `/reports/products?startDate=${startDate}&endDate=${endDate}`);
    }
}

// Export singleton instance
const f1api = new F1API();
