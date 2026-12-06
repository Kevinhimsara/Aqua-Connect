package com.s23010225.myapplication;

public class Employee {
    private String name;
    private int assigned;
    private int completed;

    public Employee(String name, int assigned, int completed) {
        this.name = name;
        this.assigned = assigned;
        this.completed = completed;
    }

    public String getName() { return name; }
    public int getAssigned() { return assigned; }
    public int getCompleted() { return completed; }
}
