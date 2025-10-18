package com.hyperlens.convergeng.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hyperlens.convergeng.dto.OAuthResponse;
import com.hyperlens.convergeng.service.GoogleOAuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);
    
    @Autowired
    private GoogleOAuthService googleOAuthService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        
        try {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            OAuthResponse oauthResponse = googleOAuthService.processOAuthPostLogin(oauth2User);
            
            logger.info("OAuth authentication successful for user: {}", oauthResponse.getEmail());
            
            // Set response headers
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_OK);
            
            // Write JSON response
            String jsonResponse = objectMapper.writeValueAsString(oauthResponse);
            response.getWriter().write(jsonResponse);
            response.getWriter().flush();
            
        } catch (Exception e) {
            logger.error("Error in OAuth authentication success handler: {}", e.getMessage(), e);
            
            // Send error response
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            
            String errorResponse = objectMapper.writeValueAsString(
                new OAuthResponse(null, null, null, null, null, null, false, 
                               "Authentication failed: " + e.getMessage(), false)
            );
            response.getWriter().write(errorResponse);
            response.getWriter().flush();
        }
    }
}
