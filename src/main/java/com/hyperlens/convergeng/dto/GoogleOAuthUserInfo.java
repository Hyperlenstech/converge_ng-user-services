package com.hyperlens.convergeng.dto;

public class GoogleOAuthUserInfo {
    
    private String id;
    private String email;
    private String name;
    private String givenName;
    private String familyName;
    private String picture;
    private Boolean emailVerified;
    private String locale;
    
    // Constructors
    public GoogleOAuthUserInfo() {}
    
    public GoogleOAuthUserInfo(String id, String email, String name, String givenName, 
                              String familyName, String picture, Boolean emailVerified, String locale) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.givenName = givenName;
        this.familyName = familyName;
        this.picture = picture;
        this.emailVerified = emailVerified;
        this.locale = locale;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getGivenName() { return givenName; }
    public void setGivenName(String givenName) { this.givenName = givenName; }
    
    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }
    
    public String getPicture() { return picture; }
    public void setPicture(String picture) { this.picture = picture; }
    
    public Boolean getEmailVerified() { return emailVerified; }
    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }
    
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
}
