package online_learning_platform;

import model.User;
import model.Instructor;
import model.Student;
import service.AuthService;
import ui.InstructorMenu;
import ui.StudentMenu;
import util.DatabaseConnector;
import util.InputHelper;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DatabaseConnector.getConnection()) { 
            if (conn != null) {
                System.out.println("Database connection successful!");
            } else {
                System.out.println("Failed to connect to the database. Exiting.");
                return;
            }
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        Scanner sc = new Scanner(System.in);
        AuthService authService = new AuthService();
        StudentMenu studentMenu = new StudentMenu();
        InstructorMenu instructorMenu = new InstructorMenu();

        while (true) {
            System.out.println("\n--- Welcome to the Online learning portal ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            int choice = InputHelper.getInt(sc, "Enter your choice (1-3): ");
            switch (choice) {
                case 1:
                    handleLogin(sc, authService, studentMenu, instructorMenu);
                    break;
                case 2:
                    handleRegister(sc, authService);
                    break;
                case 3:
                    System.out.println("Thank you for using the portal. Goodbye!");
                    System.out.println("Online Learning Platform Done By:");
                    System.out.println("24071A3209 - B PRAGNA \n24071A3210 - B ANANYA\n24071A3211 - B HARISH\n24071A3212 - C HARSHA VARDHAN \n25075A3201 - A NISHWITH\n");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void handleLogin(Scanner sc, AuthService auth, StudentMenu sMenu, InstructorMenu iMenu) throws Exception {
        String username = InputHelper.getString(sc, "Enter username: ");
        String password = InputHelper.getString(sc, "Enter password: ");

        User user = auth.login(username, password);

        if (user != null) {
            System.out.println("Login successful! Welcome, " + user.getName());
            if (user instanceof Student) {
                sMenu.show(sc, (Student) user);
            } else if (user instanceof Instructor) {
                iMenu.show(sc, (Instructor) user);
            }
        } else {
            System.out.println("Login failed. Invalid username or password.");
        }
    }


    private static void handleRegister(Scanner sc, AuthService auth) throws Exception {
        System.out.println("\n--- Registration ---");
        System.out.println("1. Register as a Student");
        System.out.println("2. Register as an Instructor");
        int roleChoice = InputHelper.getInt(sc, "Enter your choice (1-2): ");

        if (roleChoice == 1) {
            auth.registerStudent(sc);
        } else if (roleChoice == 2) {
            auth.registerInstructor(sc);
        }
    }
}
