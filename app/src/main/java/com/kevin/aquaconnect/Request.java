package com.kevin.aquaconnect;

import com.google.firebase.firestore.PropertyName;

public class Request {

    private String requestId;
    private String type;
    private String customer;
    private String status;
    private String urgency;
    private String description;
    private String address;
    private String photoUrl;

    public Request() {
        // Empty constructor required by Firebase
    }

    @PropertyName("requestId")
    public String getRequestId() {
        return requestId;
    }

    @PropertyName("requestId")
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    @PropertyName("serviceType")
    public String getType() {
        return type;
    }

    @PropertyName("serviceType")
    public void setType(String type) {
        this.type = type;
    }

    @PropertyName("userName")
    public String getCustomer() {
        return customer;
    }

    @PropertyName("userName")
    public void setCustomer(String customer) {
        this.customer = customer;
    }

    @PropertyName("status")
    public String getStatus() {
        return status;
    }

    @PropertyName("status")
    public void setStatus(String status) {
        this.status = status;
    }

    @PropertyName("urgency")
    public String getUrgency() {
        return urgency;
    }

    @PropertyName("urgency")
    public void setUrgency(String urgency) {
        this.urgency = urgency;
    }

    @PropertyName("description")
    public String getDescription() {
        return description;
    }

    @PropertyName("description")
    public void setDescription(String description) {
        this.description = description;
    }

    @PropertyName("address")
    public String getAddress() {
        return address;
    }

    @PropertyName("address")
    public void setAddress(String address) {
        this.address = address;
    }

    @PropertyName("photoUrl")
    public String getPhotoUrl() {
        return photoUrl;
    }

    @PropertyName("photoUrl")
    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
}