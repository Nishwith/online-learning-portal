package model;

import java.sql.Date;


public class Student extends User {

    public Student(int userId, String username, String name, String email, String phoneNo, Date dob, String gender) {
        super(userId, username, name, email, phoneNo, dob, gender);
    }

    @Override
    public void displayProfileDetails() {
        System.out.println("  User ID: " + this.userId);
        System.out.println("  Username: " + this.username);
        System.out.println("  Role: Student");
        System.out.println("  Name: " + this.name);
        System.out.println("  Email: " + this.email);
        System.out.println("  Phone: " + this.phoneNo);
        System.out.println("  DOB: " + this.dob);
        System.out.println("  Gender: " + this.gender);
    }
}