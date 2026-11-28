package com.recurringflex.user.dto;

import com.recurringflex.user.model.Role;

public class RegisterRequest {
    private String email;
    private String fullName;
    private String password;
    private Role role = Role.CUSTOMER;

    public RegisterRequest() {}

    public RegisterRequest(String email, String fullName, String password, Role role) {
        this.email = email;
        this.fullName = fullName;
        this.password = password;
        this.role = (role != null) ? role : Role.CUSTOMER;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
