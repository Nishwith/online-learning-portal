package model;

import java.sql.Date;


public abstract class User {
    protected int userId;
    protected String username;
    protected String name;
    protected String email;
    protected String phoneNo;
    protected Date dob;
    protected String gender;

    public User(int userId, String username, String name, String email, String phoneNo, Date dob, String gender) {
        this.userId = userId;
        this.username = username;
        this.name = name;
        this.email = email;
        this.phoneNo = phoneNo;
        this.dob = dob;
        this.gender = gender;
    }


    public abstract void displayProfileDetails();
    
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNo() { return phoneNo; }
    public Date getDob() { return dob; }
    public String getGender() { return gender; }
    
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }
    public void setDob(Date dob) { this.dob = dob; }
    public void setGender(String gender) { this.gender = gender; }
}