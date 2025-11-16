package service;

import model.User; 
import util.DatabaseConnector;
import util.InputHelper;
import model.Student; 
import model.Instructor; 

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.sql.Date;

public class AuthService {

    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    if ("student".equals(role)) {
                        return new Student(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone_no"),
                            rs.getDate("dob"),
                            rs.getString("gender")
                        );
                    } else if ("instructor".equals(role)) {
                        return new Instructor(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone_no"),
                            rs.getDate("dob"),
                            rs.getString("gender"),
                            rs.getString("qualification")
                        );
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error during login: " + e.getMessage());
            e.printStackTrace();
        }
        return null; // Login failed
    }

    public void registerStudent(Scanner sc) {
        System.out.println("\n--- Student Registration ---");
        String name = InputHelper.getString(sc, "Enter name: ");
        String email = InputHelper.getValidatedEmail(sc, "Enter email (e.g., user@gmail.com): ");
        String phoneNo = InputHelper.getValidatedPhone(sc, "Enter 10-digit phone number: ");
        Date dob = InputHelper.getValidatedDOB(sc, "Enter Date of Birth (YYYY-MM-DD): ");
        String gender = InputHelper.getValidatedGender(sc, "Enter gender (male/female/other): ");
        String username = InputHelper.getString(sc, "Enter username: ");
        String password = InputHelper.getValidatedPassword(sc, "Enter password (min 6 chars, 1 letter, 1 num): ");
        String sql = "INSERT INTO users (username, password, role, name, email, phone_no, dob, gender) " +
                     "VALUES (?, ?, 'student', ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, name);
            pstmt.setString(4, email);
            pstmt.setString(5, phoneNo);
            pstmt.setDate(6, dob); 
            pstmt.setString(7, gender);            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Student registration successful! Please login.");
            } else {
                System.out.println("Registration failed.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { 
                System.out.println("Error: Username or email already exists. Please try again.");
            } else {
                System.out.println("Error during registration: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (Exception e) {
             System.out.println("An unexpected error occurred: " + e.getMessage());
             e.printStackTrace();
        }
    }

    public void registerInstructor(Scanner sc) {
        System.out.println("\n--- Instructor Registration ---");
        String name = InputHelper.getString(sc, "Enter name: ");
        String email = InputHelper.getValidatedEmail(sc, "Enter email (e.g., user@gmail.com): ");
        String phoneNo = InputHelper.getValidatedPhone(sc, "Enter 10-digit phone number: ");
        Date dob = InputHelper.getValidatedDOB(sc, "Enter Date of Birth (YYYY-MM-DD): ");
        String gender = InputHelper.getValidatedGender(sc, "Enter gender (male/female/other): ");
        String qualification = InputHelper.getString(sc, "Enter highest qualification (e.g., M.Tech): ");
        String username = InputHelper.getString(sc, "Enter username: ");
        String password = InputHelper.getValidatedPassword(sc, "Enter password (min 6 chars, 1 letter, 1 num): ");
        String sql = "INSERT INTO users (username, password, role, name, email, phone_no, dob, gender, qualification) " +
                     "VALUES (?, ?, 'instructor', ?, ?, ?, ?, ?, ?)";        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, name);
            pstmt.setString(4, email);
            pstmt.setString(5, phoneNo);
            pstmt.setDate(6, dob); 
            pstmt.setString(7, gender);
            pstmt.setString(8, qualification);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Instructor registration successful! Please login.");
            } else {
                System.out.println("Registration failed.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Error: Username or email already exists. Please try again.");
            } else {
                System.out.println("Error during registration: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (Exception e) {
             System.out.println("An unexpected error occurred: " + e.getMessage());
             e.printStackTrace();
        }
    }
}