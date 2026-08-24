package com.convergeNG.user_service.dto.ResponseDTO;

// FIXME: Use Lombok to reduce boilerplate code
public class BvnValidationResponse extends ValidationResponse {
    
    private String bvn;
    private String firstName;
    private String lastName;
    private String phone;
    private String bankName;
    private String accountNumber;
    
    // Constructors
    public BvnValidationResponse() {}
    
    public BvnValidationResponse(boolean isValid, String message, String status) {
        super(isValid, message, status);
    }
    
    public BvnValidationResponse(boolean isValid, String message, String status, String bvn, 
                               String firstName, String lastName, String phone, 
                               String bankName, String accountNumber) {
        super(isValid, message, status);
        this.bvn = bvn;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
    }
    
    // Getters and Setters
    public String getBvn() { return bvn; }
    public void setBvn(String bvn) { this.bvn = bvn; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
}
