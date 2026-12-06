package com.freshmart.models;

public class Customer extends User {
    private String nic;
    private String contactNumber;
    private String deliveryAddress;

    public Customer(String userId, String fullName, String email, String nic, String contactNumber,
            String deliveryAddress) {
        super(userId, fullName, email);
        this.nic = nic;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
    }

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    @Override
    public void displayInfo() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return "Customer{" +
                "userId='" + userId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", nic='" + nic + '\'' +
                ", contactNumber='" + contactNumber + '\'' +
                ", deliveryAddress='" + deliveryAddress + '\'' +
                '}';
    }
}
