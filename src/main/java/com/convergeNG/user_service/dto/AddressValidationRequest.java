package com.convergeNG.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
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
}
