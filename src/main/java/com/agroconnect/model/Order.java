package com.agroconnect.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * Representa un pedido completo persistido en la base de datos.
 *
 * Estados de pedido (status):
 *   pending | processing | completed | cancelled
 *
 * Estados de entrega (deliveryStatus):
 *   pending | preparing | in_transit | delivered
 */
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    private int             id;
    private String          orderNumber;
    private Date            date;
    private List<OrderItem> items;
    private double          subtotal;
    private double          tax;
    private double          total;
    private BuyerInfo       buyerInfo;
    private String          status;
    private String          deliveryStatus;

    public Order() {}

    // ── Getters / Setters ─────────────────────────────────────

    public int getId()                       { return id; }
    public void setId(int v)                 { this.id = v; }

    public String getOrderNumber()           { return orderNumber; }
    public void setOrderNumber(String v)     { this.orderNumber = v; }

    public Date getDate()                    { return date; }
    public void setDate(Date v)              { this.date = v; }

    public List<OrderItem> getItems()        { return items; }
    public void setItems(List<OrderItem> v)  { this.items = v; }

    public double getSubtotal()              { return subtotal; }
    public void setSubtotal(double v)        { this.subtotal = v; }

    public double getTax()                   { return tax; }
    public void setTax(double v)             { this.tax = v; }

    public double getTotal()                 { return total; }
    public void setTotal(double v)           { this.total = v; }

    public BuyerInfo getBuyerInfo()          { return buyerInfo; }
    public void setBuyerInfo(BuyerInfo v)    { this.buyerInfo = v; }

    public String getStatus()                { return status; }
    public void setStatus(String v)          { this.status = v; }

    public String getDeliveryStatus()        { return deliveryStatus; }
    public void setDeliveryStatus(String v)  { this.deliveryStatus = v; }

    @Override
    public String toString() {
        return "Order{number='" + orderNumber + "', total=" + total
             + ", status='" + status + "'}";
    }
}
