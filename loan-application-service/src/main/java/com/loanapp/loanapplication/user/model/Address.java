package com.loanapp.loanapplication.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Address {

    @Column(name = "address_city", length = 80)
    private String city;

    @Column(name = "address_state", length = 80)
    private String state;

    @Column(name = "address_pincode", length = 10)
    private String pincode;

    protected Address() {
    }

    public Address(String city, String state, String pincode) {
        this.city = city;
        this.state = state;
        this.pincode = pincode;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }
}