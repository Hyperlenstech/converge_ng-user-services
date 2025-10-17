package com.convergeNG.user_service.DTO;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RegisterUserDTO {

    @NotBlank(message = "First name is required")
    private String first_name;
    @NotBlank(message = "Last name is required")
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
    private String address;
    private String profile_image;
    private String id_type;
    private String id_number;
    private String wallet_id;
    private String transaction_pin;
    private Long countryId;
    private Long stateId;
    private Long localGovtId;
    @NotBlank(message = "User type is required")
    private String user_type;
}
