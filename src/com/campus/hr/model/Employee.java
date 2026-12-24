package com.campus.hr.model;

public class Employee {
    private final String id;
    private final String name;
    private final double baseSalary;

    public Employee(String id, String name, double baseSalary) {
        this.id = id;
        this.name = name;
        this.baseSalary = baseSalary;
    }

    public String getId()         { return id; }
    public String getName()       { return name; }
    public double getBaseSalary() { return baseSalary; }

    public double monthlyPay() {
        return baseSalary;
    }

    public String getRole() {
        return "Employee";
    }

    @Override
    public String toString() {
        return id + " " + name;
    }

    // TODO Task 5: subclasses in other packages need this
    private double roundBaht(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
