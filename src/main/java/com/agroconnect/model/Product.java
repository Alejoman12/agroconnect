package com.agroconnect.model;

import java.io.Serializable;

/**
 * Producto agrícola publicado en el catálogo por un campesino.
 */
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private int     id;
    private String  name;
    private String  farmer;     // username del campesino propietario
    private double  price;      // precio en COP
    private String  unit;       // kg, lb, unidad, docena, caja, saco
    private String  category;
    private String  image;      // URL de imagen
    private boolean organic;
    private double  stock;
    private String  location;   // vereda/municipio del campesino
    private String  phone;

    public Product() {}

    // ── Getters / Setters ─────────────────────────────────────

    public int     getId()               { return id; }
    public void    setId(int v)          { this.id = v; }

    public String  getName()             { return name; }
    public void    setName(String v)     { this.name = v; }

    public String  getFarmer()           { return farmer; }
    public void    setFarmer(String v)   { this.farmer = v; }

    public double  getPrice()            { return price; }
    public void    setPrice(double v)    { this.price = v; }

    public String  getUnit()             { return unit; }
    public void    setUnit(String v)     { this.unit = v; }

    public String  getCategory()         { return category; }
    public void    setCategory(String v) { this.category = v; }

    public String  getImage()            { return image; }
    public void    setImage(String v)    { this.image = v; }

    public boolean isOrganic()           { return organic; }
    public void    setOrganic(boolean v) { this.organic = v; }

    public double  getStock()            { return stock; }
    public void    setStock(double v)    { this.stock = v; }

    public String  getLocation()         { return location; }
    public void    setLocation(String v) { this.location = v; }

    public String  getPhone()            { return phone; }
    public void    setPhone(String v)    { this.phone = v; }

    public boolean isAvailable()         { return this.stock > 0; }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name
             + "', price=" + price + ", stock=" + stock + "}";
    }
}
