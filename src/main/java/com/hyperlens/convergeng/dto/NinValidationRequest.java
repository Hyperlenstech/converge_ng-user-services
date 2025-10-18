package com.hyperlens.convergeng.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class NinValidationRequest {
    
    @NotBlank(message = "NIN is required")
    @Size(min = 11, max = 11, message = "NIN must be exactly 11 digits")
    @Pattern(regexp = "^\\d{11}$", message = "NIN must contain only digits")
    private String nin;
    
    @NotBlank(message = "First name is required for NIN validation")
    @Size(max = 50)
    private String firstName;
    
    @NotBlank(message = "Last name is required for NIN validation")
    @Size(max = 50)
    private String lastName;
    
    @Size(max = 20)
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phone;
    
    // Constructors
    public NinValidationRequest() {}
    
    public NinValidationRequest(String nin, String firstName, String lastName, String phone) {
        this.nin = nin;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }
    
    // Getters and Setters
    public String getNin() { return nin; }
    public void setNin(String nin) { this.nin = nin; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
