package com.f1merchandise;

import com.f1merchandise.config.ConfigLoader;
import com.f1merchandise.controller.AuthHandler;
import com.f1merchandise.controller.CategoryHandler;
import com.f1merchandise.controller.CustomerAuthHandler;
import com.f1merchandise.controller.CustomerCartHandler;
import com.f1merchandise.controller.CustomerOrderHandler;
import com.f1merchandise.controller.DashboardHandler;
import com.f1merchandise.controller.OrderHandler;
import com.f1merchandise.controller.PaymentHandler;
import com.f1merchandise.controller.ProductHandler;
import com.f1merchandise.controller.PublicProductHandler;
import com.f1merchandise.controller.ReportHandler;
import com.f1merchandise.controller.StaticFileHandler;
import com.f1merchandise.controller.TeamHandler;
import com.f1merchandise.controller.UploadHandler;
import com.f1merchandise.controller.UserHandler;
import com.f1merchandise.repository.ApiTokenRepository;
import com.f1merchandise.repository.CartItemRepository;
import com.f1merchandise.repository.CategoryRepository;
import com.f1merchandise.repository.OrderItemRepository;
import com.f1merchandise.repository.OrderRepository;
import com.f1merchandise.repository.PaymentRepository;
import com.f1merchandise.repository.ProductRepository;
import com.f1merchandise.repository.TeamRepository;
import com.f1merchandise.repository.UserRepository;
import com.f1merchandise.security.AuthFilter;
import com.f1merchandise.security.CustomerAuthFilter;
import com.f1merchandise.service.AuthService;
import com.f1merchandise.service.CartService;
import com.f1merchandise.service.CategoryService;
import com.f1merchandise.service.CustomerAuthService;
import com.f1merchandise.service.CustomerOrderService;
import com.f1merchandise.service.DashboardService;
import com.f1merchandise.service.OrderService;
import com.f1merchandise.service.PaymentService;
import com.f1merchandise.service.ProductService;
import com.f1merchandise.service.PublicProductService;
import com.f1merchandise.service.ReportService;
import com.f1merchandise.service.TeamService;
import com.f1merchandise.service.UserService;
import com.f1merchandise.service.impl.AuthServiceImpl;
import com.f1merchandise.service.impl.CartServiceImpl;
import com.f1merchandise.service.impl.CategoryServiceImpl;
import com.f1merchandise.service.impl.CustomerAuthServiceImpl;
import com.f1merchandise.service.impl.CustomerOrderServiceImpl;
import com.f1merchandise.service.impl.DashboardServiceImpl;
import com.f1merchandise.service.impl.OrderServiceImpl;
import com.f1merchandise.service.impl.PaymentServiceImpl;
import com.f1merchandise.service.impl.ProductServiceImpl;
import com.f1merchandise.service.impl.PublicProductServiceImpl;
import com.f1merchandise.service.impl.ReportServiceImpl;
import com.f1merchandise.service.impl.TeamServiceImpl;
import com.f1merchandise.service.impl.UserServiceImpl;
import com.f1merchandise.util.DatabaseConnection;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Main application entry point for F1 Merchandise E-Commerce Backend.
 * Initializes the HTTP server and registers all endpoints.
 */
public class Application {

    private static final int DEFAULT_PORT = 8000;
    private static final int THREAD_POOL_SIZE = 10;

    /**
     * Main entry point for the application.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            Application application = new Application();
            application.start();
        } catch (Exception exception) {
            System.err.println("Failed to start application: " + exception.getMessage());
            exception.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Starts the HTTP server and initializes all components.
     *
     * @throws IOException if the server cannot be started
     */
    public void start() throws IOException {
        System.out.println("==============================================");
        System.out.println("F1 Merchandise E-Commerce Backend");
        System.out.println("==============================================");

        // Load configuration
        ConfigLoader config = ConfigLoader.getInstance();
        int port = config.getIntOrDefault("server.port", DEFAULT_PORT);

        // Initialize database connection
        System.out.println("Initializing database connection...");
        DatabaseConnection databaseConnection = DatabaseConnection.getInstance();

        // Initialize repositories
        System.out.println("Initializing repositories...");
        UserRepository userRepository = new UserRepository(databaseConnection);
        ApiTokenRepository apiTokenRepository = new ApiTokenRepository(databaseConnection);
        TeamRepository teamRepository = new TeamRepository(databaseConnection);
        CategoryRepository categoryRepository = new CategoryRepository(databaseConnection);
        ProductRepository productRepository = new ProductRepository(databaseConnection);
        OrderRepository orderRepository = new OrderRepository(databaseConnection);
        OrderItemRepository orderItemRepository = new OrderItemRepository(databaseConnection);
        PaymentRepository paymentRepository = new PaymentRepository(databaseConnection);
        CartItemRepository cartItemRepository = new CartItemRepository(databaseConnection);

        // Initialize services
        System.out.println("Initializing services...");
        AuthService authService = new AuthServiceImpl(userRepository, apiTokenRepository);
        UserService userService = new UserServiceImpl(userRepository);
        TeamService teamService = new TeamServiceImpl(teamRepository);
        ProductService productService = new ProductServiceImpl(productRepository, teamRepository, categoryRepository);
        CategoryService categoryService = new CategoryServiceImpl(categoryRepository);
        DashboardService dashboardService = new DashboardServiceImpl(
            userRepository, productRepository, teamRepository, categoryRepository,
            orderRepository, orderItemRepository);
        ReportService reportService = new ReportServiceImpl(orderRepository, orderItemRepository);
        OrderService orderService = new OrderServiceImpl(orderRepository, orderItemRepository);
        PaymentService paymentService = new PaymentServiceImpl(paymentRepository);
        CustomerAuthService customerAuthService = new CustomerAuthServiceImpl(userRepository, apiTokenRepository);
        CartService cartService = new CartServiceImpl(cartItemRepository, productRepository);
        PublicProductService publicProductService = new PublicProductServiceImpl(
                productRepository, teamRepository, categoryRepository);
        CustomerOrderService customerOrderService = new CustomerOrderServiceImpl(
                orderRepository, orderItemRepository, cartItemRepository,
                productRepository, paymentRepository);

        // Initialize handlers
        System.out.println("Initializing handlers...");
        AuthHandler authHandler = new AuthHandler(authService);
        UserHandler userHandler = new UserHandler(userService);
        TeamHandler teamHandler = new TeamHandler(teamService);
        ProductHandler productHandler = new ProductHandler(productService);
        CategoryHandler categoryHandler = new CategoryHandler(categoryService);
        DashboardHandler dashboardHandler = new DashboardHandler(dashboardService);
        ReportHandler reportHandler = new ReportHandler(reportService);
        OrderHandler orderHandler = new OrderHandler(orderService);
        PaymentHandler paymentHandler = new PaymentHandler(paymentService);
        CustomerAuthHandler customerAuthHandler = new CustomerAuthHandler(customerAuthService);
        CustomerCartHandler customerCartHandler = new CustomerCartHandler(cartService);
        PublicProductHandler publicProductHandler = new PublicProductHandler(publicProductService);
        CustomerOrderHandler customerOrderHandler = new CustomerOrderHandler(customerOrderService);

        // Initialize filters
        AuthFilter authFilter = new AuthFilter(apiTokenRepository, userRepository);
        CustomerAuthFilter customerAuthFilter = new CustomerAuthFilter(apiTokenRepository, userRepository);

        // Create HTTP server
        System.out.println("Creating HTTP server on port " + port + "...");
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Register authentication endpoints
        registerAuthEndpoints(server, authHandler, authFilter);

        // Register user management endpoints
        registerUserEndpoints(server, userHandler, authFilter);

        // Register team management endpoints
        registerTeamEndpoints(server, teamHandler, authFilter);

        // Register product management endpoints
        registerProductEndpoints(server, productHandler, authFilter);

        // Register category management endpoints
        registerCategoryEndpoints(server, categoryHandler, authFilter);

        // Register dashboard endpoints
        registerDashboardEndpoints(server, dashboardHandler, authFilter);

        // Register report endpoints
        registerReportEndpoints(server, reportHandler, authFilter);

        // Register order management endpoints
        registerOrderEndpoints(server, orderHandler, authFilter);

        // Register payment management endpoints
        registerPaymentEndpoints(server, paymentHandler, authFilter);
        registerUploadEndpoints(server, authFilter);

        // Register customer endpoints
        registerCustomerAuthEndpoints(server, customerAuthHandler, customerAuthFilter);
        registerCustomerCartEndpoints(server, customerCartHandler, customerAuthFilter);
        registerCustomerOrderEndpoints(server, customerOrderHandler, customerAuthFilter);

        // Register public endpoints (no authentication required)
        registerPublicProductEndpoints(server, publicProductHandler);

        // Register static file handler for frontend
        // IMPORTANT: Register after API endpoints because HttpServer uses longest-match
        registerStaticFileEndpoints(server);

        // Set thread pool executor
        server.setExecutor(Executors.newFixedThreadPool(THREAD_POOL_SIZE));

        // Start server
        server.start();

        System.out.println("==============================================");
        System.out.println("Server started successfully!");
        System.out.println("Base URL: http://localhost:" + port);
        System.out.println("==============================================");
        System.out.println();
        System.out.println("Available endpoints:");
        System.out.println();
        System.out.println("Authentication:");
        System.out.println("  POST /api/admin/auth/login   - Login (no auth required)");
        System.out.println("  POST /api/admin/auth/logout  - Logout (auth required)");
        System.out.println("  GET  /api/admin/auth/me      - Get current user (auth required)");
        System.out.println();
        System.out.println("User Management:");
        System.out.println("  GET    /api/admin/users      - List users (auth required)");
        System.out.println("  GET    /api/admin/users/{id} - Get user by ID (auth required)");
        System.out.println("  POST   /api/admin/users      - Create user (auth required)");
        System.out.println("  PUT    /api/admin/users/{id} - Update user (auth required)");
        System.out.println("  DELETE /api/admin/users/{id} - Delete user (auth required)");
        System.out.println();
        System.out.println("Team Management:");
        System.out.println("  GET    /api/admin/teams      - List teams (auth required)");
        System.out.println("  GET    /api/admin/teams/{id} - Get team by ID (auth required)");
        System.out.println("  POST   /api/admin/teams      - Create team (auth required)");
        System.out.println("  PUT    /api/admin/teams/{id} - Update team (auth required)");
        System.out.println("  DELETE /api/admin/teams/{id} - Delete team (auth required)");
        System.out.println();
        System.out.println("Product Management:");
        System.out.println("  GET    /api/admin/products            - List products with filters (auth required)");
        System.out.println("  GET    /api/admin/products/{id}       - Get product by ID (auth required)");
        System.out.println("  POST   /api/admin/products            - Create product (auth required)");
        System.out.println("  PUT    /api/admin/products/{id}       - Update product (auth required)");
        System.out.println("  PATCH  /api/admin/products/{id}/stock - Update stock (auth required)");
        System.out.println("  DELETE /api/admin/products/{id}       - Delete product (auth required)");
        System.out.println();
        System.out.println("Category Management:");
        System.out.println("  GET    /api/admin/categories      - List categories (auth required)");
        System.out.println("  GET    /api/admin/categories/{id} - Get category by ID (auth required)");
        System.out.println("  POST   /api/admin/categories      - Create category (auth required)");
        System.out.println("  PUT    /api/admin/categories/{id} - Update category (auth required)");
        System.out.println("  DELETE /api/admin/categories/{id} - Delete category (auth required)");
        System.out.println();
        System.out.println("Dashboard:");
        System.out.println("  GET  /api/admin/dashboard              - All dashboard data (auth required)");
        System.out.println("  GET  /api/admin/dashboard/stats        - Statistics only (auth required)");
        System.out.println("  GET  /api/admin/dashboard/recent-orders - Recent orders (auth required)");
        System.out.println("  GET  /api/admin/dashboard/top-products  - Top products (auth required)");
        System.out.println();
        System.out.println("Reports:");
        System.out.println("  GET  /api/admin/reports/sales    - Sales report (auth required)");
        System.out.println("  GET  /api/admin/reports/products - Product report (auth required)");
        System.out.println("  GET  /api/admin/reports/orders   - Order report (auth required)");
        System.out.println();
        System.out.println("Order Management:");
        System.out.println("  GET   /api/admin/orders               - List orders with filters (auth required)");
        System.out.println("  GET   /api/admin/orders/{id}          - Get order details with items (auth required)");
        System.out.println("  PATCH /api/admin/orders/{id}/approve  - Approve pending order (auth required)");
        System.out.println("  PATCH /api/admin/orders/{id}/reject   - Reject/cancel order (auth required)");
        System.out.println("  PATCH /api/admin/orders/{id}/status   - Update order status (auth required)");
        System.out.println();
        System.out.println("Payment Management:");
        System.out.println("  GET   /api/admin/payments             - List payments with filters (auth required)");
        System.out.println("  GET   /api/admin/payments/{id}        - Get payment details (auth required)");
        System.out.println("  PATCH /api/admin/payments/{id}/verify - Verify pending payment (auth required)");
        System.out.println("  PATCH /api/admin/payments/{id}/reject - Reject payment (auth required)");
        System.out.println();
        System.out.println("Customer Authentication:");
        System.out.println("  POST /api/customer/auth/register - Register (no auth)");
        System.out.println("  POST /api/customer/auth/login    - Login (no auth)");
        System.out.println("  POST /api/customer/auth/logout   - Logout (customer auth required)");
        System.out.println("  GET  /api/customer/auth/me       - Get current user (customer auth required)");
        System.out.println();
        System.out.println("Customer Cart:");
        System.out.println("  GET    /api/customer/cart            - Get cart (customer auth required)");
        System.out.println("  POST   /api/customer/cart/items      - Add item to cart (customer auth required)");
        System.out.println("  PUT    /api/customer/cart/items/{id} - Update cart item (customer auth required)");
        System.out.println("  DELETE /api/customer/cart/items/{id} - Remove cart item (customer auth required)");
        System.out.println("  DELETE /api/customer/cart            - Clear cart (customer auth required)");
        System.out.println();
        System.out.println("Customer Orders:");
        System.out.println("  POST /api/customer/checkout          - Create order from cart (customer auth required)");
        System.out.println("  GET  /api/customer/orders            - List orders (customer auth required)");
        System.out.println("  GET  /api/customer/orders/{id}       - Get order details (customer auth required)");
        System.out.println("  GET  /api/customer/orders/{id}/payment - Get payment details (customer auth required)");
        System.out.println();
        System.out.println("Public Endpoints (no auth):");
        System.out.println("  GET  /api/products       - List products with filters");
        System.out.println("  GET  /api/products/{id}  - Get product by ID");
        System.out.println("  GET  /api/teams          - List active teams");
        System.out.println("  GET  /api/categories     - List active categories");
        System.out.println();
        System.out.println("Press Ctrl+C to stop the server.");
    }

    /**
     * Registers authentication endpoints with the HTTP server.
     *
     * @param server      the HTTP server
     * @param authHandler the authentication handler
     * @param authFilter  the authentication filter
     */
    private void registerAuthEndpoints(HttpServer server, AuthHandler authHandler, AuthFilter authFilter) {
        // Login endpoint - NO authentication required
        server.createContext("/api/admin/auth/login", authHandler);

        // Logout endpoint - authentication required
        HttpContext logoutContext = server.createContext("/api/admin/auth/logout", authHandler);
        logoutContext.getFilters().add(authFilter);

        // Get current user endpoint - authentication required
        HttpContext meContext = server.createContext("/api/admin/auth/me", authHandler);
        meContext.getFilters().add(authFilter);

        System.out.println("Auth endpoints registered");
    }

    /**
     * Registers user management endpoints with the HTTP server.
     *
     * @param server      the HTTP server
     * @param userHandler the user handler
     * @param authFilter  the authentication filter
     */
    private void registerUserEndpoints(HttpServer server, UserHandler userHandler, AuthFilter authFilter) {
        // All user endpoints require authentication
        HttpContext usersContext = server.createContext("/api/admin/users", userHandler);
        usersContext.getFilters().add(authFilter);

        System.out.println("User endpoints registered");
    }

    /**
     * Registers team management endpoints with the HTTP server.
     *
     * @param server      the HTTP server
     * @param teamHandler the team handler
     * @param authFilter  the authentication filter
     */
    private void registerTeamEndpoints(HttpServer server, TeamHandler teamHandler, AuthFilter authFilter) {
        // All team endpoints require authentication
        HttpContext teamsContext = server.createContext("/api/admin/teams", teamHandler);
        teamsContext.getFilters().add(authFilter);

        System.out.println("Team endpoints registered");
    }

    /**
     * Registers product management endpoints with the HTTP server.
     *
     * @param server         the HTTP server
     * @param productHandler the product handler
     * @param authFilter     the authentication filter
     */
    private void registerProductEndpoints(HttpServer server, ProductHandler productHandler, AuthFilter authFilter) {
        // All product endpoints require authentication
        HttpContext productsContext = server.createContext("/api/admin/products", productHandler);
        productsContext.getFilters().add(authFilter);

        System.out.println("Product endpoints registered");
    }

    /**
     * Registers dashboard endpoints with the HTTP server.
     *
     * @param server           the HTTP server
     * @param dashboardHandler the dashboard handler
     * @param authFilter       the authentication filter
     */
    private void registerDashboardEndpoints(HttpServer server, DashboardHandler dashboardHandler, AuthFilter authFilter) {
        // All dashboard endpoints require authentication
        HttpContext dashboardContext = server.createContext("/api/admin/dashboard", dashboardHandler);
        dashboardContext.getFilters().add(authFilter);

        System.out.println("Dashboard endpoints registered");
    }

    /**
     * Registers category management endpoints with the HTTP server.
     *
     * @param server          the HTTP server
     * @param categoryHandler the category handler
     * @param authFilter      the authentication filter
     */
    private void registerCategoryEndpoints(HttpServer server, CategoryHandler categoryHandler, AuthFilter authFilter) {
        // All category endpoints require authentication
        HttpContext categoriesContext = server.createContext("/api/admin/categories", categoryHandler);
        categoriesContext.getFilters().add(authFilter);

        System.out.println("Category endpoints registered");
    }

    /**
     * Registers report endpoints with the HTTP server.
     *
     * @param server        the HTTP server
     * @param reportHandler the report handler
     * @param authFilter    the authentication filter
     */
    private void registerReportEndpoints(HttpServer server, ReportHandler reportHandler, AuthFilter authFilter) {
        // All report endpoints require authentication
        HttpContext reportsContext = server.createContext("/api/admin/reports", reportHandler);
        reportsContext.getFilters().add(authFilter);

        System.out.println("Report endpoints registered");
    }

    /**
     * Registers order management endpoints with the HTTP server.
     *
     * @param server       the HTTP server
     * @param orderHandler the order handler
     * @param authFilter   the authentication filter
     */
    private void registerOrderEndpoints(HttpServer server, OrderHandler orderHandler, AuthFilter authFilter) {
        // All order endpoints require authentication
        HttpContext ordersContext = server.createContext("/api/admin/orders", orderHandler);
        ordersContext.getFilters().add(authFilter);

        System.out.println("Order endpoints registered");
    }

    /**
     * Registers payment management endpoints with the HTTP server.
     *
     * @param server         the HTTP server
     * @param paymentHandler the payment handler
     * @param authFilter     the authentication filter
     */
    private void registerPaymentEndpoints(HttpServer server, PaymentHandler paymentHandler, AuthFilter authFilter) {
        // All payment endpoints require authentication
        HttpContext paymentsContext = server.createContext("/api/admin/payments", paymentHandler);
        paymentsContext.getFilters().add(authFilter);

        System.out.println("Payment endpoints registered");
    }

    /**
     * Registers upload endpoints for file uploads.
     *
     * @param server the HTTP server
     * @param authFilter the authentication filter
     */
    private void registerUploadEndpoints(HttpServer server, AuthFilter authFilter) {
        UploadHandler uploadHandler = new UploadHandler();
        
        HttpContext uploadContext = server.createContext("/api/admin/upload", uploadHandler);
        uploadContext.getFilters().add(authFilter);
        
        System.out.println("Upload endpoints registered");
    }

    /**
     * Registers static file endpoints for serving frontend files.
     * These must be registered AFTER API endpoints because HttpServer uses longest-match.
     *
     * @param server the HTTP server
     */
    private void registerStaticFileEndpoints(HttpServer server) {
        StaticFileHandler staticFileHandler = new StaticFileHandler();

        // Register contexts for static file paths
        // The order doesn't matter here since HttpServer uses longest-match
        server.createContext("/", staticFileHandler);
        server.createContext("/css", staticFileHandler);
        server.createContext("/js", staticFileHandler);
        server.createContext("/images", staticFileHandler);
        server.createContext("/pages", staticFileHandler);
        server.createContext("/misc", staticFileHandler);

        System.out.println("Static file endpoints registered (serving frontend/)");
    }

    /**
     * Registers customer authentication endpoints with the HTTP server.
     *
     * @param server              the HTTP server
     * @param customerAuthHandler the customer authentication handler
     * @param customerAuthFilter  the customer authentication filter
     */
    private void registerCustomerAuthEndpoints(HttpServer server, CustomerAuthHandler customerAuthHandler,
                                               CustomerAuthFilter customerAuthFilter) {
        // Register endpoint - NO authentication required
        server.createContext("/api/customer/auth/register", customerAuthHandler);

        // Login endpoint - NO authentication required
        server.createContext("/api/customer/auth/login", customerAuthHandler);

        // Logout endpoint - authentication required
        HttpContext logoutContext = server.createContext("/api/customer/auth/logout", customerAuthHandler);
        logoutContext.getFilters().add(customerAuthFilter);

        // Get current user endpoint - authentication required
        HttpContext meContext = server.createContext("/api/customer/auth/me", customerAuthHandler);
        meContext.getFilters().add(customerAuthFilter);

        System.out.println("Customer auth endpoints registered");
    }

    /**
     * Registers customer cart endpoints with the HTTP server.
     *
     * @param server             the HTTP server
     * @param customerCartHandler the customer cart handler
     * @param customerAuthFilter the customer authentication filter
     */
    private void registerCustomerCartEndpoints(HttpServer server, CustomerCartHandler customerCartHandler,
                                               CustomerAuthFilter customerAuthFilter) {
        // All cart endpoints require customer authentication
        HttpContext cartContext = server.createContext("/api/customer/cart", customerCartHandler);
        cartContext.getFilters().add(customerAuthFilter);

        HttpContext cartItemsContext = server.createContext("/api/customer/cart/items", customerCartHandler);
        cartItemsContext.getFilters().add(customerAuthFilter);

        System.out.println("Customer cart endpoints registered");
    }

    /**
     * Registers customer order endpoints with the HTTP server.
     *
     * @param server              the HTTP server
     * @param customerOrderHandler the customer order handler
     * @param customerAuthFilter  the customer authentication filter
     */
    private void registerCustomerOrderEndpoints(HttpServer server, CustomerOrderHandler customerOrderHandler,
                                                CustomerAuthFilter customerAuthFilter) {
        // All order endpoints require customer authentication
        HttpContext ordersContext = server.createContext("/api/customer/orders", customerOrderHandler);
        ordersContext.getFilters().add(customerAuthFilter);

        HttpContext checkoutContext = server.createContext("/api/customer/checkout", customerOrderHandler);
        checkoutContext.getFilters().add(customerAuthFilter);

        System.out.println("Customer order endpoints registered");
    }

    /**
     * Registers public product browsing endpoints with the HTTP server.
     * These endpoints do not require authentication.
     *
     * @param server               the HTTP server
     * @param publicProductHandler the public product handler
     */
    private void registerPublicProductEndpoints(HttpServer server, PublicProductHandler publicProductHandler) {
        // All public product endpoints - NO authentication required
        server.createContext("/api/products", publicProductHandler);
        server.createContext("/api/teams", publicProductHandler);
        server.createContext("/api/categories", publicProductHandler);

        System.out.println("Public product endpoints registered");
    }
}

