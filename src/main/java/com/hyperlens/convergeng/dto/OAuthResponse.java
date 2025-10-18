package com.hyperlens.convergeng.dto;

public class OAuthResponse {
    
    private String token;
    private String username;
    private String email;
    private String role;
    private String provider;
    private String profilePictureUrl;
    private Boolean emailVerified;
    private String message;
    private Boolean isNewUser;
    
    // Constructors
    public OAuthResponse() {}
    
    public OAuthResponse(String token, String username, String email, String role, 
                        String provider, String profilePictureUrl, Boolean emailVerified, 
                        String message, Boolean isNewUser) {
        this.token = token;
        this.username = username;
        this.email = email;
        this.role = role;
        this.provider = provider;
        this.profilePictureUrl = profilePictureUrl;
        this.emailVerified = emailVerified;
        this.message = message;
        this.isNewUser = isNewUser;
    }
    
    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }
    
    public Boolean getEmailVerified() { return emailVerified; }
    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public Boolean getIsNewUser() { return isNewUser; }
    public void setIsNewUser(Boolean isNewUser) { this.isNewUser = isNewUser; }
}
