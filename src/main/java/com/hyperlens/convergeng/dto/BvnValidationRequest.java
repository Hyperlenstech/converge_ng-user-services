package com.hyperlens.convergeng.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class BvnValidationRequest {
    
    @NotBlank(message = "BVN is required")
    @Size(min = 11, max = 11, message = "BVN must be exactly 11 digits")
    @Pattern(regexp = "^\\d{11}$", message = "BVN must contain only digits")
    private String bvn;
    
    @NotBlank(message = "First name is required for BVN validation")
    @Size(max = 50)
    private String firstName;
    
    @NotBlank(message = "Last name is required for BVN validation")
    @Size(max = 50)
    private String lastName;
    
    @Size(max = 20)
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phone;
    
    // Constructors
    public BvnValidationRequest() {}
    
    public BvnValidationRequest(String bvn, String firstName, String lastName, String phone) {
        this.bvn = bvn;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }
    
    // Getters and Setters
    public String getBvn() { return bvn; }
    public void setBvn(String bvn) { this.bvn = bvn; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
