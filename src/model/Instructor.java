package model;

import java.sql.Date;

public class Instructor extends User {

    private String qualification;

    public Instructor(int userId, String username, String name, String email, String phoneNo, Date dob, String gender, String qualification) {
        super(userId, username, name, email, phoneNo, dob, gender);
        this.qualification = qualification;
    }

    @Override
    public void displayProfileDetails() {
        System.out.println("  User ID: " + this.userId);
        System.out.println("  Username: " + this.username);
        System.out.println("  Role: Instructor");
        System.out.println("  Name: " + this.name);
        System.out.println("  Email: " + this.email);
        System.out.println("  Phone: " + this.phoneNo);
        System.out.println("  DOB: " + this.dob);
        System.out.println("  Gender: " + this.gender);
        System.out.println("  Qualification: " + this.qualification); // The extra field
    }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}