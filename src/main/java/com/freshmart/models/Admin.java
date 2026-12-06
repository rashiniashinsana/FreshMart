package com.freshmart.models;

public class Admin extends User {
    private String employeeRole;

    public Admin(String userId, String fullName, String email, String employeeRole) {
        super(userId, fullName, email);
        this.employeeRole = employeeRole;
    }

    public String getEmployeeRole() {
        return employeeRole;
    }

    public void setEmployeeRole(String employeeRole) {
        this.employeeRole = employeeRole;
    }

    @Override
    public void displayInfo() {
        System.out.println("Admin{" +
                "userId='" + userId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", employeeRole='" + employeeRole + '\'' +
                '}');
    }
}
