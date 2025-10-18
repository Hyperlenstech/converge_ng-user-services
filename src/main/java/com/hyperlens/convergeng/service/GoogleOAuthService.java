package com.hyperlens.convergeng.service;

import com.hyperlens.convergeng.dto.GoogleOAuthUserInfo;
import com.hyperlens.convergeng.dto.OAuthResponse;
import com.hyperlens.convergeng.entity.AuthProvider;
import com.hyperlens.convergeng.entity.User;
import com.hyperlens.convergeng.repository.UserRepository;
import com.hyperlens.convergeng.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class GoogleOAuthService {
    
    private static final Logger logger = LoggerFactory.getLogger(GoogleOAuthService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    public OAuthResponse processOAuthPostLogin(OAuth2User oauth2User) {
        try {
            // Extract user information from Google OAuth
            GoogleOAuthUserInfo userInfo = extractUserInfo(oauth2User);
            
            logger.info("Processing OAuth login for user: {}", userInfo.getEmail());
            
            // Check if user already exists
            Optional<User> existingUser = userRepository.findByProviderAndProviderId(
                AuthProvider.GOOGLE.getValue(), userInfo.getId()
            );
            
            User user;
            boolean isNewUser = false;
            
            if (existingUser.isPresent()) {
                // Update existing user
                user = existingUser.get();
                updateUserFromOAuth(user, userInfo);
                user = userRepository.save(user);
                logger.info("Updated existing OAuth user: {}", user.getEmail());
            } else {
                // Check if user exists with same email but different provider
                Optional<User> userWithSameEmail = userRepository.findByEmail(userInfo.getEmail());
                
                if (userWithSameEmail.isPresent()) {
                    // Link OAuth account to existing user
                    user = userWithSameEmail.get();
                    user.setProvider(AuthProvider.GOOGLE.getValue());
                    user.setProviderId(userInfo.getId());
                    user.setProfilePictureUrl(userInfo.getPicture());
                    user.setEmailVerified(userInfo.getEmailVerified());
                    user = userRepository.save(user);
                    logger.info("Linked OAuth account to existing user: {}", user.getEmail());
                } else {
                    // Create new user
                    user = createNewOAuthUser(userInfo);
                    user = userRepository.save(user);
                    isNewUser = true;
                    logger.info("Created new OAuth user: {}", user.getEmail());
                }
            }
            
            // Generate JWT token
            Authentication authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                user.getUsername(), null, Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name()))
            );
            
            String token = tokenProvider.generateToken(authentication);
            
            return new OAuthResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                user.getProvider(),
                user.getProfilePictureUrl(),
                user.getEmailVerified(),
                isNewUser ? "Welcome! Account created successfully." : "Welcome back!",
                isNewUser
            );
            
        } catch (Exception e) {
            logger.error("Error processing OAuth login: {}", e.getMessage(), e);
            throw new RuntimeException("OAuth login processing failed: " + e.getMessage());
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
            oauth2User.getAttribute("locale")
        );
    }
    
    private User createNewOAuthUser(GoogleOAuthUserInfo userInfo) {
        return new User(
            userInfo.getEmail(),
            userInfo.getGivenName() != null ? userInfo.getGivenName() : "Unknown",
            userInfo.getFamilyName() != null ? userInfo.getFamilyName() : "User",
            AuthProvider.GOOGLE.getValue(),
            userInfo.getId(),
            userInfo.getPicture(),
            userInfo.getEmailVerified() != null ? userInfo.getEmailVerified() : false
        );
    }
    
    private void updateUserFromOAuth(User user, GoogleOAuthUserInfo userInfo) {
        if (userInfo.getGivenName() != null) {
            user.setFirstName(userInfo.getGivenName());
        }
        if (userInfo.getFamilyName() != null) {
            user.setLastName(userInfo.getFamilyName());
        }
        if (userInfo.getPicture() != null) {
            user.setProfilePictureUrl(userInfo.getPicture());
        }
        if (userInfo.getEmailVerified() != null) {
            user.setEmailVerified(userInfo.getEmailVerified());
        }
    }
}
