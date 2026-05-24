package com.agroconnect.model;

import java.io.Serializable;

/**
 * Información del comprador asociada a un pedido.
 * Modelo inmutable construido desde el checkout.
 */
public class BuyerInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String companyName;
    private String contactName;
    private String email;
    private String phone;

    public BuyerInfo() {}

    public BuyerInfo(String companyName, String contactName,
                     String email, String phone) {
        this.companyName = companyName;
        this.contactName = contactName;
        this.email       = email;
        this.phone       = phone;
    }

    public String getCompanyName()         { return companyName; }
    public void   setCompanyName(String v) { this.companyName = v; }

    public String getContactName()         { return contactName; }
    public void   setContactName(String v) { this.contactName = v; }

    public String getEmail()               { return email; }
    public void   setEmail(String v)       { this.email = v; }

    public String getPhone()               { return phone; }
    public void   setPhone(String v)       { this.phone = v; }

    @Override
    public String toString() {
        return "BuyerInfo{company='" + companyName + "', contact='" + contactName + "'}";
    }
}
