package com.convergeNG.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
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
}
