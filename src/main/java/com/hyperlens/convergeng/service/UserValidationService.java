package com.hyperlens.convergeng.service;

import com.hyperlens.convergeng.dto.*;
import com.hyperlens.convergeng.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class UserValidationService {

    // 🔹 1. Validate complete Sign-Up Request
    public Map<String, Object> validateUserCredentials(SignUpRequest request) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(request.getUsername()))
            errors.add("Username cannot be empty");

        if (!StringUtils.hasText(request.getEmail()) ||
                !request.getEmail().matches("^[\\w-.]+@[\\w-]+\\.[a-zA-Z]{2,}$"))
            errors.add("Invalid email format");

        if (!StringUtils.hasText(request.getPassword()) || request.getPassword().length() < 6)
            errors.add("Password must be at least 6 characters long");

        if (StringUtils.hasText(request.getBvn()) && !request.getBvn().matches("^\\d{11}$"))
            errors.add("Invalid BVN format (must be 11 digits)");

        if (StringUtils.hasText(request.getNin()) && !request.getNin().matches("^\\d{11}$"))
            errors.add("Invalid NIN format (must be 11 digits)");

        if (!StringUtils.hasText(request.getAddress()))
            errors.add("Address cannot be empty");

        boolean isValid = errors.isEmpty();

        Map<String, Object> result = new HashMap<>();
        result.put("isValid", isValid);
        result.put("errors", errors);

        return result;
    }

    // 🔹 2. Validate BVN Only (for /api/validation/bvn)
    public BvnValidationResponse validateBvnOnly(BvnValidationRequest request) {
        if (!StringUtils.hasText(request.getBvn())) {
            return new BvnValidationResponse(false, "BVN cannot be empty", "INVALID");
        }
        if (!request.getBvn().matches("^\\d{11}$")) {
            return new BvnValidationResponse(false, "Invalid BVN format (must be 11 digits)", "INVALID");
        }
        // Optional: integrate external BVN verification API here
        return new BvnValidationResponse(true, "BVN is valid", "SUCCESS");
    }

    // 🔹 3. Validate NIN Only (for /api/validation/nin)
    public NinValidationResponse validateNinOnly(NinValidationRequest request) {
        if (!StringUtils.hasText(request.getNin())) {
            return new NinValidationResponse(false, "NIN cannot be empty", "INVALID");
        }
        if (!request.getNin().matches("^\\d{11}$")) {
            return new NinValidationResponse(false, "Invalid NIN format (must be 11 digits)", "INVALID");
        }
        // Optional: integrate external NIN verification API here
        return new NinValidationResponse(true, "NIN is valid", "SUCCESS");
    }

    // 🔹 4. Validate Address Only (for /api/validation/address)
    public ValidationResponse validateAddressOnly(AddressValidationRequest request) {
        if (!StringUtils.hasText(request.getAddress()) ||
                !StringUtils.hasText(request.getState()) ||
                !StringUtils.hasText(request.getCountry())) {
            return new ValidationResponse(false, "Address, State, and Country are required", "INVALID");
        }
        return new ValidationResponse(true, "Address validation successful", "SUCCESS");
    }

    // --- Existing Helper Methods (optional, keep them) ---
    public boolean isValidUser(User user) {
        return user != null
                && StringUtils.hasText(user.getUsername())
                && StringUtils.hasText(user.getEmail())
                && StringUtils.hasText(user.getFirstName())
                && StringUtils.hasText(user.getLastName())
                && StringUtils.hasText(user.getCountry())
                && StringUtils.hasText(user.getState())
                && StringUtils.hasText(user.getLga())
                && StringUtils.hasText(user.getAddress())
                && StringUtils.hasText(user.getProvider());
    }

    public boolean isLocalUser(User user) {
        return user != null && "LOCAL".equalsIgnoreCase(user.getProvider());
    }

    public boolean isOAuthUser(User user) {
        return user != null && !"LOCAL".equalsIgnoreCase(user.getProvider());
    }

    public boolean hasPassword(User user) {
        return user != null && StringUtils.hasText(user.getPassword());
    }

    public boolean isEmailVerified(User user) {
        return user != null && Boolean.TRUE.equals(user.getEmailVerified());
    }

    public String getUserDisplayName(User user) {
        if (user == null) return "Unknown User";
        return user.getFirstName() + " " + user.getLastName();
    }

    public String getUserType(User user) {
        if (user == null) return "UNKNOWN";
        if (isOAuthUser(user)) {
            return "OAuth (" + user.getProvider() + ")";
        }
        return "Local";
    }
}
