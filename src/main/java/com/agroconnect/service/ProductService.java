package com.agroconnect.service;

import com.agroconnect.dao.AccountDAO;
import com.agroconnect.dao.ProductDAO;
import com.agroconnect.model.Account;
import com.agroconnect.model.Product;

import java.sql.SQLException;
import java.util.List;

/**
 * Lógica de negocio para la gestión de productos agrícolas.
 */
public class ProductService {

    private static final String DEFAULT_IMAGE =
        "https://images.unsplash.com/photo-1464226184884-fa280b87c399?w=400";

    private final ProductDAO productDAO;
    private final AccountDAO accountDAO;

    public ProductService(ProductDAO productDAO, AccountDAO accountDAO) {
        this.productDAO = productDAO;
        this.accountDAO = accountDAO;
    }

    /** Devuelve todos los productos del catálogo. */
    public List<Product> getAllProducts() throws SQLException {
        return productDAO.findAll();
    }

    /** Devuelve los productos de un campesino específico. */
    public List<Product> getProductsByFarmer(String farmerUsername) throws SQLException {
        return productDAO.findByFarmer(farmerUsername);
    }

    /** Busca un producto por su ID. */
    public Product findById(int id) throws SQLException {
        return productDAO.findById(id);
    }

    /**
     * Publica un nuevo producto en el catálogo.
     * Obtiene automáticamente la ubicación y teléfono del campesino.
     *
     * @throws IllegalArgumentException si los datos no son válidos.
     */
    public void publishProduct(String farmerUsername, String name, double price,
                                double stock, String category, String unit,
                                String image, boolean organic)
            throws IllegalArgumentException, SQLException {

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        if (price <= 0)
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        if (stock < 0)
            throw new IllegalArgumentException("El stock no puede ser negativo.");

        // Hereda ubicación y teléfono de la cuenta del campesino
        Account farmerAccount = accountDAO.findByUsername(farmerUsername);
        String location = (farmerAccount != null && farmerAccount.getLocation() != null)
                          ? farmerAccount.getLocation() : "";
        String phone    = (farmerAccount != null && farmerAccount.getPhone() != null)
                          ? farmerAccount.getPhone() : "";

        Product product = new Product();
        product.setFarmer  (farmerUsername);
        product.setName    (name.trim());
        product.setPrice   (price);
        product.setStock   (stock);
        product.setCategory(category != null && !category.isBlank() ? category : "Verduras");
        product.setUnit    (unit != null && !unit.isBlank() ? unit : "kg");
        product.setImage   (image != null && !image.isBlank() ? image.trim() : DEFAULT_IMAGE);
        product.setOrganic (organic);
        product.setLocation(location);
        product.setPhone   (phone);

        productDAO.create(product);
    }

    /**
     * Actualiza los datos de un producto existente.
     *
     * @throws IllegalArgumentException si los datos no son válidos.
     */
    public void updateProduct(int id, String name, double price, double stock,
                               String category, String unit, String image,
                               String location, String phone, boolean organic)
            throws IllegalArgumentException, SQLException {

        if (id <= 0)
            throw new IllegalArgumentException("ID de producto inválido.");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        if (price <= 0)
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");

        Product product = new Product();
        product.setId      (id);
        product.setName    (name.trim());
        product.setPrice   (price);
        product.setStock   (stock);
        product.setCategory(category);
        product.setUnit    (unit);
        product.setImage   (image != null && !image.isBlank() ? image.trim() : DEFAULT_IMAGE);
        product.setLocation(location);
        product.setPhone   (phone);
        product.setOrganic (organic);

        productDAO.update(product);
    }

    /** Incrementa el stock de un producto. */
    public void addStock(int productId, double amount) throws SQLException {
        if (productId <= 0)
            throw new IllegalArgumentException("ID de producto inválido.");
        if (amount <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        productDAO.addStock(productId, amount);
    }

    /** Elimina un producto del catálogo. */
    public void deleteProduct(int productId) throws SQLException {
        if (productId <= 0)
            throw new IllegalArgumentException("ID de producto inválido.");
        productDAO.delete(productId);
    }
}
