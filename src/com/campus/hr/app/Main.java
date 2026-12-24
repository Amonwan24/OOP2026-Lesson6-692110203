package com.campus.hr.app;

import com.campus.hr.model.Employee;

public class Main {
    public static void main(String[] args) {
        Employee e = new Employee("E00", "Mana", 25000);
        System.out.println(e + " : " + e.monthlyPay());
        // TODO Task 6
    }
}
