package com.hyperlens.convergeng.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AddressValidationRequest {
    
    @NotBlank(message = "Address is required")
    @Size(max = 500)
    private String address;
    
    @NotBlank(message = "State is required")
    @Size(max = 100)
    private String state;
    
    @NotBlank(message = "LGA is required")
    @Size(max = 100)
    private String lga;
    
    @NotBlank(message = "Country is required")
    @Size(max = 100)
    private String country;
    
    @Size(max = 10)
    @Pattern(regexp = "^\\d{5,6}$", message = "Postal code must be 5-6 digits")
    private String postalCode;
    
    // Constructors
    public AddressValidationRequest() {}
    
    public AddressValidationRequest(String address, String state, String lga, String country, String postalCode) {
        this.address = address;
        this.state = state;
        this.lga = lga;
        this.country = country;
        this.postalCode = postalCode;
    }
    
    // Getters and Setters
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    
    public String getLga() { return lga; }
    public void setLga(String lga) { this.lga = lga; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
}
