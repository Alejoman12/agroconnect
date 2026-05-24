package com.agroconnect.model;

import java.io.Serializable;

/**
 * Línea de producto dentro de un pedido guardado.
 * Contiene snapshot de los datos del producto al momento de la compra.
 */
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int    id;         // product_id en la BD
    private String name;
    private String farmer;
    private String location;
    private String phone;
    private double price;
    private String unit;
    private double quantity;
    private String image;

    public OrderItem() {}

    /**
     * Constructor de conveniencia: construye un OrderItem
     * a partir de un CartItem al momento del checkout.
     */
    public OrderItem(CartItem ci) {
        this.id       = ci.getId();
        this.name     = ci.getName();
        this.farmer   = ci.getFarmer();
        this.location = ci.getLocation();
        this.phone    = ci.getPhone();
        this.price    = ci.getPrice();
        this.unit     = ci.getUnit();
        this.quantity = ci.getQuantity();
        this.image    = ci.getImage();
    }

    public int    getId()               { return id; }
    public void   setId(int v)          { this.id = v; }

    public String getName()             { return name; }
    public void   setName(String v)     { this.name = v; }

    public String getFarmer()           { return farmer; }
    public void   setFarmer(String v)   { this.farmer = v; }

    public String getLocation()         { return location; }
    public void   setLocation(String v) { this.location = v; }

    public String getPhone()            { return phone; }
    public void   setPhone(String v)    { this.phone = v; }

    public double getPrice()            { return price; }
    public void   setPrice(double v)    { this.price = v; }

    public String getUnit()             { return unit; }
    public void   setUnit(String v)     { this.unit = v; }

    public double getQuantity()         { return quantity; }
    public void   setQuantity(double v) { this.quantity = v; }

    public String getImage()            { return image; }
    public void   setImage(String v)    { this.image = v; }

    /** Subtotal calculado: precio × cantidad. */
    public double getSubtotal() {
        return this.price * this.quantity;
    }

    @Override
    public String toString() {
        return "OrderItem{id=" + id + ", name='" + name + "', qty=" + quantity + "}";
    }
}
