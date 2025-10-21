package com.convergeNG.user_service.dto.ResponseDTO;

// FIXME: Use Lombok to reduce boilerplate code
public class NinValidationResponse extends ValidationResponse {
    
    private String nin;
    private String firstName;
    private String lastName;
    private String middleName;
    private String phone;
    private String dateOfBirth;
    private String gender;
    private String stateOfOrigin;
    private String lgaOfOrigin;
    
    // Constructors
    public NinValidationResponse() {}
    
    public NinValidationResponse(boolean isValid, String message, String status) {
        super(isValid, message, status);
    }
    
    public NinValidationResponse(boolean isValid, String message, String status, String nin,
                               String firstName, String lastName, String middleName,
                               String phone, String dateOfBirth, String gender,
                               String stateOfOrigin, String lgaOfOrigin) {
        super(isValid, message, status);
        this.nin = nin;
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.stateOfOrigin = stateOfOrigin;
        this.lgaOfOrigin = lgaOfOrigin;
    }
    
    // Getters and Setters
    public String getNin() { return nin; }
    public void setNin(String nin) { this.nin = nin; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getStateOfOrigin() { return stateOfOrigin; }
    public void setStateOfOrigin(String stateOfOrigin) { this.stateOfOrigin = stateOfOrigin; }
    
    public String getLgaOfOrigin() { return lgaOfOrigin; }
    public void setLgaOfOrigin(String lgaOfOrigin) { this.lgaOfOrigin = lgaOfOrigin; }
}
