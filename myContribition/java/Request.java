package com.s22010666.ManageRequestActivity;

public class Request {
    // Field names must match Firestore exactly (Case Sensitive!)
    private String Type;      // This holds Priority (e.g., Urgent)
    private String Status;
    private String Customer;
    private String JobType;   // <--- NEW FIELD

    // Empty constructor needed for Firebase
    public Request() {}

    public Request(String type, String status, String customer, String jobType) {
        this.Type = type;
        this.Status = status;
        this.Customer = customer;
        this.JobType = jobType;
    }

    // Getters
    public String getType() { return Type; }
    public String getStatus() { return Status; }
    public String getCustomer() { return Customer; }
    public String getJobType() { return JobType; } // <--- NEW GETTER
}