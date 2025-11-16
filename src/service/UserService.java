package service;

import model.Instructor;
import model.User;
import util.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.List;

public class UserService {

	public void displayProfile(User user) {
        user.displayProfileDetails();
    }

	public void updateProfileField(User user, String fieldName, String newValue) {
        String sql = "UPDATE users SET " + fieldName + " = ? WHERE user_id = ?";
        
        // Basic validation to prevent SQL injection on fieldName
        if (!isValidField(fieldName)) {
            System.out.println("Error: Invalid field name.");
            return;
        }

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Handle data type for the new value
            if (fieldName.equals("dob")) {
                pstmt.setDate(1, java.sql.Date.valueOf(newValue)); // Assumes YYYY-MM-DD format
            } else {
                pstmt.setString(1, newValue);
            }
            pstmt.setInt(2, user.getUserId());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Profile updated successfully!");
                // Update the object in memory
                updateUserObject(user, fieldName, newValue);
            } else {
                System.out.println("Update failed.");
            }
        } catch (Exception e) {
            System.out.println("Error updating profile: " + e.getMessage());
        }
    }
    
    // Helper to prevent SQL injection from column names
    private boolean isValidField(String fieldName) {
        List<String> allowedFields = Arrays.asList("name", "email", "phone_no", "dob", "gender", "qualification");
        return allowedFields.contains(fieldName.toLowerCase());
    }

    // Helper to update the live User object after a successful DB change
    private void updateUserObject(User user, String field, String value) {
        switch (field.toLowerCase()) {
            case "name":
                user.setName(value);
                break;
            case "email":
                user.setEmail(value);
                break;
            case "phone_no":
                user.setPhoneNo(value);
                break;
            case "dob":
                user.setDob(java.sql.Date.valueOf(value));
                break;
            case "gender":
                user.setGender(value);
                break;
            case "qualification":
            	if (user instanceof Instructor) {
                    ((Instructor) user).setQualification(value);
                }
                break;
        }
    }
}


