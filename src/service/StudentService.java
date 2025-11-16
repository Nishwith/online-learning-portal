package service;

import java.awt.Desktop;
import java.net.URI;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import util.DatabaseConnector;
import util.InputHelper;

import java.util.Arrays; 
import java.util.List;   

public class StudentService {
    private static final List<String> YES_NO_CHOICES = Arrays.asList("yes", "no");
   
    public void showAllCourses(Scanner sc, int studentId) throws Exception {
        String sql = "SELECT c.course_id, c.title, c.description, u.name as instructor_name " +
                     "FROM courses c JOIN users u ON c.instructor_id = u.user_id " +
                     "LEFT JOIN student_enrollments se ON c.course_id = se.course_id AND se.student_id = ? " +
                     "WHERE se.course_id IS NULL"; // Only show courses they are NOT in

        System.out.println("\n--- All Available Courses ---");
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("No new courses available or you are enrolled in all of them!");
                return;
            }

            while (rs.next()) {
                System.out.printf("ID: %d | Title: %s (Instructor: %s)\n      Desc: %s\n\n",
                    rs.getInt("course_id"),
                    rs.getString("title"),
                    rs.getString("instructor_name"),
                    rs.getString("description")
                );
            }

            // After showing, ask to register
            String choice = InputHelper.getValidatedChoice(sc, "Register for a course? (yes/no): ", YES_NO_CHOICES);
            if ("yes".equalsIgnoreCase(choice)) {
                int courseId = InputHelper.getInt(sc, "Enter Course ID to register: ");
                registerForCourse(studentId, courseId);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching courses: " + e.getMessage());
        }
    }
    
    public void registerForCourse(int studentId, int courseId) throws Exception {
        String sql = "INSERT INTO student_enrollments (student_id, course_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Successfully registered for the course!");
            } else {
                System.out.println("Registration failed.");
            }
        } catch (SQLException e) {
            System.out.println("Error registering: " + e.getMessage());
        }
    }

    public boolean showEnrolledCourses(int studentId) throws Exception {
        String sql = "SELECT c.course_id, c.title, u.name as instructor_name " +
                     "FROM courses c " +
                     "JOIN student_enrollments se ON c.course_id = se.course_id " +
                     "JOIN users u ON c.instructor_id = u.user_id " +
                     "WHERE se.student_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("You are not registered for any courses.");
                return false;
            }
            
            while (rs.next()) {
                System.out.printf("ID: %d | Title: %s (Instructor: %s)\n",
                    rs.getInt("course_id"),
                    rs.getString("title"),
                    rs.getString("instructor_name")
                );
            }
            return true;

        } catch (SQLException e) {
            System.out.println("Error fetching your courses: " + e.getMessage());
            return false;
        }
    }

    public boolean isEnrolled(int studentId, int courseId) throws Exception {
        String sql = "SELECT 1 FROM student_enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next(); // True if a record was found
            }
        } catch (SQLException e) {
            System.out.println("Error checking enrollment: " + e.getMessage());
            return false;
        }
    }

    public void showCourseUnits(int courseId) throws Exception {
        String sql = "SELECT unit_id, unit_number, title FROM course_units WHERE course_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                System.out.printf("  Unit ID: %d | (Unit %d) %s\n",
                    rs.getInt("unit_id"),
                    rs.getInt("unit_number"),
                    rs.getString("title")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching course units: " + e.getMessage());
        }
    }


    /**
     * Displays content for a unit AND asks to mark as complete.
     * Both yes/no prompts are now correctly validated.
     */
    public void showUnitContent(Scanner sc, int studentId, int unitId) throws Exception {
        String sql = "SELECT content_id, content_type, title, content_data FROM unit_content WHERE unit_id = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, unitId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("There is no content for this unit yet.");
            }

            while (rs.next()) {
                String type = rs.getString("content_type");
                String title = rs.getString("title");
                String data = rs.getString("content_data");

                System.out.printf("\n  Type: [%s] %s\n", type, title);
                System.out.printf("  Data: %s\n", data);

                if (data.startsWith("http://") || data.startsWith("https://")) {
                    // Use getValidatedChoice to force "yes" or "no"
                    String choice = InputHelper.getValidatedChoice(sc, 
                        "  Open this link in browser? (yes/no): ", YES_NO_CHOICES);
                    
                    if ("yes".equalsIgnoreCase(choice)) {
                        openLinkInBrowser(data);
                    }
                }
            
            if (isUnitCompleted(conn, studentId, unitId)) {
                System.out.println("\n[Status: You have already marked this unit as complete.]");
            } else {
                String choice = InputHelper.getValidatedChoice(sc, 
                    "\nMark this unit as complete? (yes/no): ", YES_NO_CHOICES);
                if ("yes".equalsIgnoreCase(choice)) {
                    markUnitAsComplete(studentId, unitId);
                }
            }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching unit content: " + e.getMessage());
        }
    }

    /**
     * Checks if a student has already completed a unit.
     */
    private boolean isUnitCompleted(Connection conn, int studentId, int unitId) throws SQLException {
        String sql = "SELECT 1 FROM student_unit_completion WHERE student_id = ? AND unit_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, unitId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next(); // True if a record exists
            }
        }
    }

    /**
     * Inserts a record to mark a unit as complete for a student.
     */
    private void markUnitAsComplete(int studentId, int unitId) throws Exception {
        String sql = "INSERT INTO student_unit_completion (student_id, unit_id, completed_at) VALUES (?, ?, NOW())";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setInt(2, unitId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Progress saved! Unit marked as complete.");
            } else {
                System.out.println("Failed to save progress.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate key error
                System.out.println("You have already marked this unit as complete.");
            } else {
                System.out.println("Error saving progress: " + e.getMessage());
            }
        }
    }

    private void openLinkInBrowser(String url) {
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.BROWSE)) {
                try {
                    desktop.browse(new URI(url));
                    System.out.println("Opening link in your browser...");
                } catch (Exception e) {
                    System.out.println("Error opening link: " + e.getMessage());
                }
            } else {
                System.out.println("Sorry, browsing is not supported on this system.");
            }
        } else {
            System.out.println("Sorry, Desktop features are not supported on this system.");
        }
    }

    public boolean showQuizzesForCourse(int courseId) throws Exception {
        String sql = "SELECT q.quiz_id, q.title AS quiz_title, u.unit_number, u.title AS unit_title " +
                     "FROM quizzes q " +
                     "JOIN course_units u ON q.unit_id = u.unit_id " +
                     "WHERE u.course_id = ?";
        
        System.out.println("\n--- Quizzes for this Course ---");
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("No quizzes found for this course.");
                return false;
            }
            
            while (rs.next()) {
                System.out.printf("  Quiz ID: %d | (Unit %d: %s) %s\n",
                    rs.getInt("quiz_id"),
                    rs.getInt("unit_number"),
                    rs.getString("unit_title"),
                    rs.getString("quiz_title")
                );
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Error fetching quizzes: " + e.getMessage());
            return false;
        }
    }

    public void takeQuiz(Scanner sc, int studentId, int quizId) throws Exception {
        String sql = "SELECT * FROM quiz_questions WHERE quiz_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, quizId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("This quiz has no questions! Please contact the instructor.");
                return;
            }
            
            int totalQuestions = 0;
            int correctAnswers = 0;
            
            while (rs.next()) {
                totalQuestions++;
                System.out.println("\nQuestion " + totalQuestions + ": " + rs.getString("question_text"));
                System.out.println("  a) " + rs.getString("option_a"));
                System.out.println("  b) " + rs.getString("option_b"));
                
                String optC = rs.getString("option_c");
                if (optC != null && !optC.isEmpty()) System.out.println("  c) " + optC); 
                
                String optD = rs.getString("option_d");
                if (optD != null && !optD.isEmpty()) System.out.println("  d) " + optD);
                
                String correctOption = rs.getString("correct_option");
                
                // Get a validated answer
                List<String> validAnswers = Arrays.asList("a", "b", "c", "d");
                String userAnswer = InputHelper.getValidatedChoice(sc, "Your answer (a/b/c/d): ", validAnswers);
                
                if (userAnswer.equals(correctOption)) {
                    correctAnswers++;
                    System.out.println("Correct!");
                } else {
                    System.out.println("Incorrect.");
                }
            }
            
            double score = 0.0;
            if (totalQuestions > 0) {
                score = ((double) correctAnswers / totalQuestions) * 100.0;
                System.out.printf("\nQuiz Complete! Your score: %d / %d (%.2f%%)\n", correctAnswers, totalQuestions, score);
            } else {
                System.out.println("Quiz finished, but no questions were found.");
            }
            
            // This now calls the corrected saveQuizAttempt method
            saveQuizAttempt(studentId, quizId, score, totalQuestions);

        } catch (SQLException e) {
            System.out.println("Error taking quiz: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            // Catch the exception thrown by the corrected saveQuizAttempt
            System.out.println("Error after taking quiz: " + e.getMessage());
        }
    }

    private void saveQuizAttempt(int studentId, int quizId, double score, int totalQuestions) throws Exception {
        String sql = "INSERT INTO quiz_attempts (student_id, quiz_id, score, total_questions, attempt_timestamp) " +
                     "VALUES (?, ?, ?, ?, NOW())";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, quizId);
            pstmt.setDouble(3, score);
            pstmt.setInt(4, totalQuestions);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Quiz attempt saved.");
            } else {
                System.out.println("Warning: Failed to save quiz attempt.");
            }
            
        } catch (SQLException e) {
            System.out.println("Error saving quiz attempt: " + e.getMessage());
            e.printStackTrace();
            // Re-throw the exception so the takeQuiz method can see it
            throw e; 
        }
    }

    public void showStudentAnalytics(int studentId) throws Exception {
        String sqlCourses = "SELECT c.course_id, c.title " +
                            "FROM courses c " +
                            "JOIN student_enrollments se ON c.course_id = se.course_id " +
                            "WHERE se.student_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmtCourses = conn.prepareStatement(sqlCourses)) {            
            pstmtCourses.setInt(1, studentId);
            ResultSet rsCourses = pstmtCourses.executeQuery();            
            if (!rsCourses.isBeforeFirst()) {
                System.out.println("You are not enrolled in any courses to analyze.");
                return;
            }            
            while (rsCourses.next()) {
                int courseId = rsCourses.getInt("course_id");
                String courseTitle = rsCourses.getString("title");                
                System.out.println("\n---------------------------------");
                System.out.println("Course: " + courseTitle);
                System.out.println("---------------------------------");
                int totalUnits = getTotalUnitsForCourse(conn, courseId);
                int completedUnits = getCompletedUnitsForCourse(conn, studentId, courseId);
                System.out.printf("Unit Progress:   You have completed %d out of %d units.\n", completedUnits, totalUnits);
                int totalQuizzes = getTotalQuizzesForCourse(conn, courseId);
                int attemptedQuizzes = getAttemptedQuizzesForCourse(conn, studentId, courseId);
                System.out.printf("Quiz Progress:   You have attempted %d out of %d quizzes.\n", attemptedQuizzes, totalQuizzes);
                System.out.println("Best Quiz Scores:");
                String sqlScores = "SELECT q.title, MAX(qa.score) AS best_score " +
                                   "FROM quiz_attempts qa " +
                                   "JOIN quizzes q ON qa.quiz_id = q.quiz_id " +
                                   "JOIN course_units cu ON q.unit_id = cu.unit_id " +
                                   "WHERE qa.student_id = ? AND cu.course_id = ? " +
                                   "GROUP BY q.quiz_id, q.title";                                   
                try (PreparedStatement pstmtScores = conn.prepareStatement(sqlScores)) {
                    pstmtScores.setInt(1, studentId);
                    pstmtScores.setInt(2, courseId);
                    ResultSet rsScores = pstmtScores.executeQuery();                    
                    if (!rsScores.isBeforeFirst()) {
                        System.out.println("  - No quiz attempts recorded for this course.");
                    }
                    while (rsScores.next()) {
                        System.out.printf("  - %s: %.2f%%\n", rsScores.getString("title"), rsScores.getDouble("best_score"));
                    }
                }
                System.out.print("Certificate Status: ");
                boolean allUnitsDone = (totalUnits > 0 && totalUnits == completedUnits);
                boolean allQuizzesDone = (totalQuizzes > 0 && totalQuizzes == attemptedQuizzes);                
                if (allUnitsDone && allQuizzesDone) {
                    System.out.println("ELIGIBLE! You have completed all units and quizzes.");
                } else {
                    System.out.println("Incomplete. You must complete all units AND quizzes.");
                    if (!allUnitsDone) System.out.println("  - You still need to complete units.");
                    if (!allQuizzesDone) System.out.println("  - You still need to attempt all quizzes.");
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error generating analytics: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gets the total number of units in a course.
     */
    private int getTotalUnitsForCourse(Connection conn, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM course_units WHERE course_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Gets the number of *unique* units a student has completed for a course.
     */
    private int getCompletedUnitsForCourse(Connection conn, int studentId, int courseId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT cu.unit_id) FROM student_unit_completion suc " +
                     "JOIN course_units cu ON suc.unit_id = cu.unit_id " +
                     "WHERE suc.student_id = ? AND cu.course_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private int getTotalQuizzesForCourse(Connection conn, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM quizzes q " +
                     "JOIN course_units cu ON q.unit_id = cu.unit_id " +
                     "WHERE cu.course_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private int getAttemptedQuizzesForCourse(Connection conn, int studentId, int courseId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT q.quiz_id) FROM quiz_attempts qa " +
                     "JOIN quizzes q ON qa.quiz_id = q.quiz_id " +
                     "JOIN course_units cu ON q.unit_id = cu.unit_id " +
                     "WHERE qa.student_id = ? AND cu.course_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}