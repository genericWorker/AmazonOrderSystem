package com.amazon.order;

public class Customer {
    private String customerId;
    String customerName;
    Address billingAddress;
    Address shippingAddress;

    public String getEmail() {
        return email;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    String email;
    String mobilePhone;

    public Customer(String customerId, String customerName,String email, String mobilePhone,  Address billingAddress, Address shippingAddress) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.billingAddress = billingAddress;
        this.shippingAddress = shippingAddress;
        this.email = email;
        this.mobilePhone = mobilePhone;
    }

    public Address getShippingAddress() {
        if (this.shippingAddress == null) {
            return this.billingAddress; // Fallback to avoid NPE
        }
        return shippingAddress;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Address getBillingAddress() {
        return billingAddress;
    }


}
