package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import util.DatabaseConnector;

public class CourseService {

    public int createCourse(Connection conn, String title, String description, int instructorId) throws SQLException {
        String sql = "INSERT INTO courses (title, description, instructor_id) VALUES (?, ?, ?)";
        int courseId = -1;

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setInt(3, instructorId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        courseId = rs.getInt(1);
                    }
                }
            }
        }
        return courseId;
    }

    public int addUnitToCourse(Connection conn, int courseId, int unitNumber, String title) throws SQLException {
        String sql = "INSERT INTO course_units (course_id, unit_number, title) VALUES (?, ?, ?)";
        int unitId = -1;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, courseId);
            pstmt.setInt(2, unitNumber);
            pstmt.setString(3, title);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        unitId = rs.getInt(1);
                    }
                }
            }
        }
        return unitId;
    }


    public boolean addContentToUnit(Connection conn, int unitId, String contentType, String title, String contentData) throws SQLException {
        String sql = "INSERT INTO unit_content (unit_id, content_type, title, content_data) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, unitId);
            pstmt.setString(2, contentType); // e.g., "video", "pdf"
            pstmt.setString(3, title);
            pstmt.setString(4, contentData); // e.g., "http://youtube.com/...", "path/to/doc.pdf"
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Adds a new quiz to an existing unit.
     * @param conn A Connection object (for transactions)
     * @return The new quiz_id, or -1 if failed.
     */
    public int addQuizToUnit(Connection conn, int unitId, String title) throws SQLException {
        String sql = "INSERT INTO quizzes (unit_id, title) VALUES (?, ?)";
        int quizId = -1;
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, unitId);
            pstmt.setString(2, title);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        quizId = rs.getInt(1);
                    }
                }
            }
        }
        return quizId;
    }

    public boolean addQuestionToQuiz(Connection conn, int quizId, String text, String optA, String optB, String optC, String optD, char correctOpt) throws SQLException {
        String sql = "INSERT INTO quiz_questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_option) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quizId);
            pstmt.setString(2, text);
            pstmt.setString(3, optA);
            pstmt.setString(4, optB);
            
            // Handle optional fields
            if (optC != null && !optC.isEmpty()) {
                pstmt.setString(5, optC);
            } else {
                pstmt.setNull(5, java.sql.Types.VARCHAR);
            }
            if (optD != null && !optD.isEmpty()) {
                pstmt.setString(6, optD);
            } else {
                pstmt.setNull(6, java.sql.Types.VARCHAR);
            }
            
            pstmt.setString(7, String.valueOf(correctOpt).toLowerCase()); // 'a', 'b', 'c', or 'd'
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Displays all courses created by a specific instructor.
     * (This one creates its own connection as it's a simple read operation)
     */
    public void showInstructorCourses(int instructorId) throws Exception{
        String sql = "SELECT course_id, title, description FROM courses WHERE instructor_id = ?";
        
        System.out.println("\n--- Your Published Courses ---");
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, instructorId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.isBeforeFirst()) {
                    System.out.println("You have not published any courses yet.");
                    return;
                }
                while (rs.next()) {
                    System.out.printf("ID: %d | Title: %s\n      Description: %s\n",
                        rs.getInt("course_id"),
                        rs.getString("title"),
                        rs.getString("description"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching courses: " + e.getMessage());
        }
    }

    public void showCourseAnalytics(int courseId) throws Exception{
        String sqlEnrollments = "SELECT COUNT(*) AS student_count FROM student_enrollments WHERE course_id = ?";
        // More complex queries can be added here
        
        System.out.println("\n--- Course Analytics (Course ID: " + courseId + ") ---");
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlEnrollments)) {
            
            pstmt.setInt(1, courseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Total Students Registered: " + rs.getInt("student_count"));
                }
            }
            System.out.println("(More analytics coming soon...)");
            
        } catch (SQLException e) {
            System.out.println("Error fetching analytics: " + e.getMessage());
        }
    }

    public boolean updateCourse(int courseId, int instructorId, String newTitle, String newDesc) throws Exception {
        String sql = "UPDATE courses SET title = ?, description = ? WHERE course_id = ? AND instructor_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newTitle);
            pstmt.setString(2, newDesc);
            pstmt.setInt(3, courseId);
            pstmt.setInt(4, instructorId); // Security check
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Course updated successfully!");
                return true;
            } else {
                System.out.println("Update failed. You may not own this course or the course ID is invalid.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error updating course: " + e.getMessage());
            return false;
        }
    }
}
