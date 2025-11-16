package ui;

import model.Instructor;
import service.CourseService;
import service.UserService;
import util.DatabaseConnector;
import util.InputHelper;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.Arrays;
import java.util.List;   

public class InstructorMenu {
    
    private final CourseService courseService;
    private final UserService userService;
    
    private static final List<String> CONTENT_TYPES = Arrays.asList("video", "pdf", "article", "audio", "case_study");
    private static final List<String> QUIZ_ANSWERS = Arrays.asList("a", "b", "c", "d");


    public InstructorMenu() {
        this.courseService = new CourseService();
        this.userService = new UserService();
    }

    public void show(Scanner sc, Instructor instructor) throws Exception {
        while (true) {
            System.out.println("\n--- Instructor Dashboard ---");
            System.out.println("Logged in as: " + instructor.getName() + " (ID: " + instructor.getUserId() + ")");
            System.out.println("1. Add New Course");
            System.out.println("2. View My Published Courses (View, Edit, Analytics)");
            System.out.println("3. Profile");
            System.out.println("4. Logout");
            int choice = InputHelper.getInt(sc, "Enter your choice: ");

            switch (choice) {
                case 1:
                    handleAddCourse(sc, instructor);
                    break;
                case 2:
                    handleMyCourses(sc, instructor);
                    break;
                case 3:
                    handleProfile(sc, instructor);
                    break;
                case 4:
                    System.out.println("Logging out...");
                    return; // Exit the instructor menu loop
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void handleAddCourse(Scanner sc, Instructor instructor) {
        System.out.println("\n--- Add New Course Wizard ---");

        try (Connection conn = DatabaseConnector.getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            String title = InputHelper.getString(sc, "Enter course title: ");
            String desc = InputHelper.getString(sc, "Enter course description: ");
            
            int courseId = courseService.createCourse(conn, title, desc, instructor.getUserId());
            if (courseId == -1) throw new SQLException("Failed to create course.");
            System.out.println("Course created with ID: " + courseId);

            int numUnits = InputHelper.getInt(sc, "How many units for this course? ");
            for (int i = 1; i <= numUnits; i++) {
                System.out.printf("\n--- Adding Unit %d ---\n", i);
                String unitTitle = InputHelper.getString(sc, "Enter title for unit " + i + ": ");
                int unitId = courseService.addUnitToCourse(conn, courseId, i, unitTitle);
                if (unitId == -1) throw new SQLException("Failed to add unit.");

                int numContents = InputHelper.getInt(sc, "How many content items for this unit? ");
                for (int j = 1; j <= numContents; j++) {
                    System.out.println("Adding content item " + j);
                    
                    // Use new validated choice helper
                    String type = InputHelper.getValidatedChoice(sc, 
                        "Content type (video/pdf/article/audio/case_study): ", CONTENT_TYPES);
                    
                    String cTitle = InputHelper.getString(sc, "Content title: ");
                    String cData = InputHelper.getString(sc, "Content data (URL or text): ");
                    if (!courseService.addContentToUnit(conn, unitId, type, cTitle, cData)) {
                        throw new SQLException("Failed to add content.");
                    }
                }

                System.out.println("\nAdding a quiz for unit " + i + "...");
                String quizTitle = InputHelper.getString(sc, "Enter quiz title (e.g., 'Unit " + i + " Check'): ");
                int quizId = courseService.addQuizToUnit(conn, unitId, quizTitle);
                if (quizId == -1) throw new SQLException("Failed to add quiz.");
                
                int numQuestions = InputHelper.getInt(sc, "How many questions for this quiz? ");
                for (int q = 1; q <= numQuestions; q++) {
                    System.out.println("Adding question " + q);
                    String qText = InputHelper.getString(sc, "Question text: ");
                    String optA = InputHelper.getString(sc, "Option A: ");
                    String optB = InputHelper.getString(sc, "Option B: ");
                    String optC = InputHelper.getString(sc, "Option C: ");
                    String optD = InputHelper.getString(sc, "Option D: ");
                    
                    // Use new validated choice helper
                    String correct = InputHelper.getValidatedChoice(sc, 
                        "Correct option (a/b/c/d): ", QUIZ_ANSWERS);
                    
                    if (!courseService.addQuestionToQuiz(conn, quizId, qText, optA, optB, optC, optD, correct.charAt(0))) {
                        throw new SQLException("Failed to add question.");
                    }
                }
            }
            
            conn.commit(); // Commit transaction
            System.out.println("\n--- Course created successfully! ---");

        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            System.out.println("Transaction is being rolled back. No changes were saved.");
        }
    }

    private void handleMyCourses(Scanner sc, Instructor instructor) throws Exception {
        courseService.showInstructorCourses(instructor.getUserId());
        
        System.out.println("\n--- Course Management ---");
        System.out.println("1. View Analytics for a course");
        System.out.println("2. Edit a course's title/description");
        System.out.println("3. Back to Dashboard");
        int choice = InputHelper.getInt(sc, "Enter your choice: ");
        
        int courseId;
        switch (choice) {
            case 1:
                courseId = InputHelper.getInt(sc, "Enter Course ID for analytics: ");
                courseService.showCourseAnalytics(courseId);
                break;
            case 2:
                courseId = InputHelper.getInt(sc, "Enter Course ID to edit: ");
                String newTitle = InputHelper.getString(sc, "Enter NEW title: ");
                String newDesc = InputHelper.getString(sc, "Enter NEW description: ");
                courseService.updateCourse(courseId, instructor.getUserId(), newTitle, newDesc);
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleProfile(Scanner sc, Instructor instructor) throws Exception{
        System.out.println("\n--- My Profile ---");
        System.out.println("1. Display Profile");
        System.out.println("2. Edit Profile");
        System.out.println("3. Back to Main Menu");
        int choice = InputHelper.getInt(sc, "Enter your choice: ");

        switch (choice) {
            case 1:
                userService.displayProfile(instructor);
                break;
            case 2:
                System.out.println("Which field do you want to edit?");
                System.out.println(" (name, email, phone_no, dob, gender, qualification)");
                // TODO: You can also validate this field name
                String field = InputHelper.getString(sc, "Enter field name: ");
                String newValue = InputHelper.getString(sc, "Enter new value: ");
                 
                userService.updateProfileField(instructor, field, newValue);
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }
}