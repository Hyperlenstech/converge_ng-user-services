package com.convergeNG.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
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
}
