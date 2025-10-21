package com.convergeNG.user_service.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SignUpRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String first_name;

    @NotBlank(message = "Last name is required")
    @Size(max = 50)
    private String last_name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be between 10 to 15 digits")
    private String phone_number;

    @Size(max = 11)
    @Pattern(regexp = "^\\d{11}$", message = "BVN must be exactly 11 digits")
    private String bvn;

    @Size(max = 11)
    @Pattern(regexp = "^\\d{11}$", message = "NIN must be exactly 11 digits")
    private String nin;

    @Size(max = 10)
    @Pattern(regexp = "^\\d{5,6}$", message = "Postal code must be 5-6 digits")
    private String postalCode;

    private String address;
    private String country;
    private String state;
    private String lga;
}
