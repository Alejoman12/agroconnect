package com.agroconnect.model;

import java.io.Serializable;

/**
 * Ítem en el carrito de compras almacenado en la sesión HTTP.
 * Contiene snapshot de los datos del producto al momento de agregarlo.
 */
public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int    id;
    private String name;
    private String farmer;
    private double price;
    private String unit;
    private String image;
    private double quantity;
    private double stock;     // stock disponible al momento de agregar
    private String location;
    private String phone;

    public CartItem() {}

    /**
     * Constructor de conveniencia: construye un CartItem desde un Product.
     *
     * @param product  el producto del catálogo
     * @param quantity cantidad solicitada por el comprador
     */
    public CartItem(Product product, double quantity) {
        this.id       = product.getId();
        this.name     = product.getName();
        this.farmer   = product.getFarmer();
        this.price    = product.getPrice();
        this.unit     = product.getUnit();
        this.image    = product.getImage();
        this.stock    = product.getStock();
        this.location = product.getLocation();
        this.phone    = product.getPhone();
        this.quantity = quantity;
    }

    // ── Getters / Setters ─────────────────────────────────────

    public int    getId()               { return id; }
    public void   setId(int v)          { this.id = v; }

    public String getName()             { return name; }
    public void   setName(String v)     { this.name = v; }

    public String getFarmer()           { return farmer; }
    public void   setFarmer(String v)   { this.farmer = v; }

    public double getPrice()            { return price; }
    public void   setPrice(double v)    { this.price = v; }

    public String getUnit()             { return unit; }
    public void   setUnit(String v)     { this.unit = v; }

    public String getImage()            { return image; }
    public void   setImage(String v)    { this.image = v; }

    public double getQuantity()         { return quantity; }
    public void   setQuantity(double v) { this.quantity = v; }

    public double getStock()            { return stock; }
    public void   setStock(double v)    { this.stock = v; }

    public String getLocation()         { return location; }
    public void   setLocation(String v) { this.location = v; }

    public String getPhone()            { return phone; }
    public void   setPhone(String v)    { this.phone = v; }

    /** Subtotal calculado: precio × cantidad. */
    public double getSubtotal() {
        return this.price * this.quantity;
    }

    @Override
    public String toString() {
        return "CartItem{id=" + id + ", name='" + name + "', qty=" + quantity + "}";
    }
}
