package com.agroconnect.util;

import com.agroconnect.dao.*;
import com.agroconnect.service.*;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Inicializa la aplicación al arrancar Tomcat:
 * 1. Verifica la conexión a MySQL.
 * 2. Crea el esquema si no existe y siembra datos demo.
 * 3. Instancia DAOs y Services y los guarda en el ServletContext
 *    para que los servlets los usen sin crear instancias nuevas.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.log("[AgroConnect] Iniciando aplicación...");
        ctx.log("[AgroConnect] BD: " + ConnectionConfig.HOST
                + "/" + ConnectionConfig.DATABASE);

        // 1. Inicializar esquema y datos demo
        try {
            new SchemaInitializer().initialize();
            ctx.log("[AgroConnect] Esquema de BD verificado/creado correctamente.");
        } catch (Exception e) {
            ctx.log("[AgroConnect] ERROR crítico al inicializar BD: " + e.getMessage(), e);
        }

        // 2. Instanciar DAOs
        AccountDAO accountDAO = new AccountDAO();
        ProductDAO productDAO = new ProductDAO();
        OrderDAO   orderDAO   = new OrderDAO();

        // 3. Instanciar Services (inyección de dependencias manual)
        AccountService accountService = new AccountService(accountDAO);
        ProductService productService = new ProductService(productDAO, accountDAO);
        OrderService   orderService   = new OrderService(orderDAO);

        // 4. Guardar en el contexto de aplicación (scope "application")
        ctx.setAttribute("accountService", accountService);
        ctx.setAttribute("productService", productService);
        ctx.setAttribute("orderService",   orderService);

        // Mantener también los DAOs accesibles por si algún servlet los necesita
        ctx.setAttribute("accountDAO", accountDAO);
        ctx.setAttribute("productDAO", productDAO);
        ctx.setAttribute("orderDAO",   orderDAO);

        ctx.log("[AgroConnect] Servicios y DAOs inicializados. Aplicación lista.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().log("[AgroConnect] Aplicación detenida.");
    }
}
