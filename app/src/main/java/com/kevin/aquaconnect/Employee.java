package com.kevin.aquaconnect;

import com.google.firebase.firestore.PropertyName;

public class Employee {

    private String docId; // This is the Firebase Auth UID in Users/{uid}
    private String name;
    private String email;
    private String role;
    private Long assigned = 0L;
    private Long completed = 0L;

    public Employee() {
        // Required empty constructor for Firestore
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    // Checks "name" in Users collection (falls back to email in adapter if null)
    @PropertyName("name")
    public String getName() {
        return name;
    }

    @PropertyName("name")
    public void setName(String name) {
        this.name = name;
    }

    @PropertyName("email")
    public String getEmail() {
        return email;
    }

    @PropertyName("email")
    public void setEmail(String email) {
        this.email = email;
    }

    @PropertyName("role")
    public String getRole() {
        return role;
    }

    @PropertyName("role")
    public void setRole(String role) {
        this.role = role;
    }

    public Long getAssigned() {
        return assigned;
    }

    public void setAssigned(Long assigned) {
        this.assigned = assigned;
    }

    public Long getCompleted() {
        return completed;
    }

    public void setCompleted(Long completed) {
        this.completed = completed;
    }
}