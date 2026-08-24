package com.convergeNG.user_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.convergeNG.user_service.dto.GoogleOAuthUserInfo;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.entity.User;
import com.convergeNG.user_service.entity.enums.AuthProvider;
import com.convergeNG.user_service.mapper.GenericMapper;
import com.convergeNG.user_service.repositories.UserRepository;
import com.convergeNG.user_service.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GoogleOAuthService {

    private static final Logger logger = LoggerFactory.getLogger(GoogleOAuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    private final GenericMapper mapper;

    public GenericResponse<UserResponse> processOAuthPostLogin(OAuth2User oauth2User) {
        try {
            // Extract user information from Google OAuth
            GoogleOAuthUserInfo userInfo = extractUserInfo(oauth2User);

            // Check if user already exists
            Optional<User> existingUser = userRepository.findByProviderAndProviderId(
                    AuthProvider.GOOGLE.getValue(), userInfo.getId());

            User user;

            if (existingUser.isPresent()) {
                // Update existing user
                user = existingUser.get();
                updateUserFromOAuth(user, userInfo);
                user = userRepository.save(user);

            } else {
                // Check if user exists with same email but different provider
                Optional<User> userWithSameEmail = userRepository.findByEmail(userInfo.getEmail());

                if (userWithSameEmail.isPresent()) {
                    // Link OAuth account to existing user
                    user = userWithSameEmail.get();
                    user.setProvider(AuthProvider.GOOGLE.getValue());
                    user.setProviderId(userInfo.getId());
                    user.setProfile_image(userInfo.getPicture());
                    user.setEmailVerified(userInfo.getEmailVerified());
                    user = userRepository.save(user);
                } else {
                    // Create new user
                    user = createNewOAuthUser(userInfo);
                    user = userRepository.save(user);
                }
            }

            // Generate JWT token
            Authentication authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                    user.getUsername(), null,
                    Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name())));

            String token = tokenProvider.generateToken(authentication);

            UserResponse response = mapper.toDto(user, UserResponse.class);
            response.setToken(token); // attach token here

            return GenericResponse.<UserResponse>builder()
                    .success(true)
                    .message("User logged in successfully")
                    .data(response)
                    .timestamp(Instant.now())
                    .status(200)
                    .build();

        } catch (Exception e) {
            logger.error("Error processing OAuth login: {}", e.getMessage(), e);
            return GenericResponse.<UserResponse>builder()
                    .success(false)
                    .data(null)
                    .message("Internal server error")
                    .timestamp(Instant.now())
                    .status(500)
                    .build();
        }
    }

    private GoogleOAuthUserInfo extractUserInfo(OAuth2User oauth2User) {
        return new GoogleOAuthUserInfo(
                oauth2User.getAttribute("sub"), // Google uses 'sub' instead of 'id'
                oauth2User.getAttribute("email"),
                oauth2User.getAttribute("name"),
                oauth2User.getAttribute("given_name"),
                oauth2User.getAttribute("family_name"),
                oauth2User.getAttribute("picture"),
                oauth2User.getAttribute("email_verified"),
                oauth2User.getAttribute("locale"));
    }

    private User createNewOAuthUser(GoogleOAuthUserInfo userInfo) {
        return new User(
                userInfo.getEmail(),
                userInfo.getGivenName() != null ? userInfo.getGivenName() : "Unknown",
                userInfo.getFamilyName() != null ? userInfo.getFamilyName() : "User",
                AuthProvider.GOOGLE.getValue(),
                userInfo.getId(),
                userInfo.getPicture(),
                userInfo.getEmailVerified() != null ? userInfo.getEmailVerified() : false);
    }

    private void updateUserFromOAuth(User user, GoogleOAuthUserInfo userInfo) {
        if (userInfo.getGivenName() != null) {
            user.setFirst_name(userInfo.getGivenName());
        }
        if (userInfo.getFamilyName() != null) {
            user.setLast_name(userInfo.getFamilyName());
        }
        if (userInfo.getPicture() != null) {
            user.setProfile_image(userInfo.getPicture());
        }
        if (userInfo.getEmailVerified() != null) {
            user.setEmailVerified(userInfo.getEmailVerified());
        }
    }
}
