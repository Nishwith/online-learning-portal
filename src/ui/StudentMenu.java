package ui;

import model.Student;
import service.StudentService;
import service.UserService;
import util.InputHelper;

import java.util.Scanner;

public class StudentMenu {

    private final StudentService studentService;
    private final UserService userService;

    public StudentMenu() {
        this.studentService = new StudentService();
        this.userService = new UserService(); // For profile
    }

    public void show(Scanner sc, Student student) throws Exception {
        while (true) {
            System.out.println("\n--- Student Dashboard ---");
            System.out.println("Logged in as: " + student.getName() + " (ID: " + student.getUserId() + ")");
            System.out.println("1. View All Courses (and Register)");
            System.out.println("2. View My Registered Courses");
            System.out.println("3. Take a Quiz");
            System.out.println("4. View My Progress & Certificates");
            System.out.println("5. Profile");
            System.out.println("6. Logout");
            int choice = InputHelper.getInt(sc, "Enter your choice (1-6): ", 1, 6); // Use overloaded getInt

            switch (choice) {
                case 1:
                    // Show all courses and offer to register
                    studentService.showAllCourses(sc, student.getUserId());
                    break;
                case 2:
                    // Show courses they are already in
                    handleMyRegisteredCourses(sc, student);
                    break;
                case 3:
                    // Handle taking a quiz
                    handleTakeQuiz(sc, student);
                    break;
                case 4:
                    // Handle viewing analytics
                    handleViewProgress(sc, student);
                    break;
                case 5:
                    handleProfile(sc, student);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    return;
                default:
                    // This is now handled by getInt(sc, prompt, min, max)
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    /**
     * Handles the menu for viewing courses the student is already enrolled in.
     */
    private void handleMyRegisteredCourses(Scanner sc, Student student) throws Exception {
        System.out.println("\n--- My Registered Courses ---");

        // 1. Show a list of courses they are enrolled in
        boolean hasCourses = studentService.showEnrolledCourses(student.getUserId());
        if (!hasCourses) {
            return; // Go back to menu if they have no courses
        }

        // 2. Ask which course to open
        int courseId = InputHelper.getInt(sc, "Enter Course ID to view units: ");
        if (!studentService.isEnrolled(student.getUserId(), courseId)) {
            System.out.println("Error: You are not enrolled in that course.");
            return;
        }

        // 3. Show units for that course
        System.out.println("\n--- Course Units ---");
        studentService.showCourseUnits(courseId);

        // 4. Ask which unit to view content for
        int unitId = InputHelper.getInt(sc, "Enter Unit ID to view content: ");

        // 5. Show content for that unit
        System.out.println("\n--- Unit Content ---");
        
        // --- THIS IS THE FIX ---
        // We must pass the studentId so the service can check completion status
        studentService.showUnitContent(sc, student.getUserId(), unitId); 
    }

    /**
     * Handles the menu for finding and taking a quiz.
     */
    private void handleTakeQuiz(Scanner sc, Student student) throws Exception {
        System.out.println("\n--- Take a Quiz ---");

        // 1. Show enrolled courses
        boolean hasCourses = studentService.showEnrolledCourses(student.getUserId());
        if (!hasCourses) {
            return;
        }

        // 2. Ask which course
        int courseId = InputHelper.getInt(sc, "Enter Course ID to see quizzes for: ");
        if (!studentService.isEnrolled(student.getUserId(), courseId)) {
            System.out.println("Error: You are not enrolled in that course.");
            return;
        }

        // 3. Show quizzes for that course
        boolean hasQuizzes = studentService.showQuizzesForCourse(courseId);
        if (!hasQuizzes) {
            return;
        }

        // 4. Ask which quiz to take
        int quizId = InputHelper.getInt(sc, "Enter Quiz ID to take: ");

        // 5. Run the quiz
        studentService.takeQuiz(sc, student.getUserId(), quizId);
    }

    /**
     * Handles showing the student their analytics.
     */
    private void handleViewProgress(Scanner sc, Student student) throws Exception {
        System.out.println("\n--- My Progress & Certificates ---");
        studentService.showStudentAnalytics(student.getUserId());
    }

    private void handleProfile(Scanner sc, Student student) throws Exception {
        System.out.println("\n--- My Profile ---");
        System.out.println("1. Display Profile");
        System.out.println("2. Edit Profile");
        System.out.println("3. Back to Main Menu");
        int choice = InputHelper.getInt(sc, "Enter your choice (1-3): ", 1, 3); // Use overloaded getInt

        switch (choice) {
            case 1:
                // This calls the overridden Student.displayProfileDetails()
                userService.displayProfile(student);
                break;
            case 2:
                System.out.println("Which field do you want to edit?");
                System.out.println(" (name, email, phone_no, dob, gender)");
                String field = InputHelper.getString(sc, "Enter field name: ");
                
                // Prevent student from trying to edit qualification
                if ("qualification".equalsIgnoreCase(field)) {
                    System.out.println("Error: Only instructors can edit qualification.");
                    break;
                }

                // We need to add validation for the new value here!
                // This is a good place for a future update.
                String newValue = InputHelper.getString(sc, "Enter new value: ");
                
                userService.updateProfileField(student, field, newValue);
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }
}