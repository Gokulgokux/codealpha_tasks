import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Student Grade Tracker
 * ----------------------
 * A console-based Java application to input and manage student grades.
 * Features:
 *   - Add students with their scores
 *   - Calculate average, highest, and lowest scores (per student and overall)
 *   - Store data using an ArrayList of Student objects
 *   - Display a formatted summary report of all students
 */
public class StudentGradeTracker {

    // ---------- Student model ----------
    static class Student {
        String name;
        ArrayList<Double> scores;

        Student(String name) {
            this.name = name;
            this.scores = new ArrayList<>();
        }

        double getAverage() {
            if (scores.isEmpty()) return 0.0;
            double sum = 0;
            for (double s : scores) sum += s;
            return sum / scores.size();
        }

        double getHighest() {
            if (scores.isEmpty()) return 0.0;
            double max = scores.get(0);
            for (double s : scores) if (s > max) max = s;
            return max;
        }

        double getLowest() {
            if (scores.isEmpty()) return 0.0;
            double min = scores.get(0);
            for (double s : scores) if (s < min) min = s;
            return min;
        }

        String getGrade() {
            double avg = getAverage();
            if (avg >= 90) return "A";
            if (avg >= 80) return "B";
            if (avg >= 70) return "C";
            if (avg >= 60) return "D";
            return "F";
        }
    }

    // ---------- Application state ----------
    static ArrayList<Student> students = new ArrayList<>();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("      STUDENT GRADE TRACKER");
        System.out.println("=========================================");

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    addScoreToStudent();
                    break;
                case 3:
                    viewStudentReport();
                    break;
                case 4:
                    displaySummaryReport();
                    break;
                case 5:
                    removeStudent();
                    break;
                case 6:
                    running = false;
                    System.out.println("Exiting Student Grade Tracker. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select a valid option (1-6).\n");
            }
        }
        scanner.close();
    }

    // ---------- Menu ----------
    static void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Add New Student");
        System.out.println("2. Add Score to Existing Student");
        System.out.println("3. View Individual Student Report");
        System.out.println("4. Display Summary Report (All Students)");
        System.out.println("5. Remove Student");
        System.out.println("6. Exit");
        System.out.println("-----------------------------------------");
    }

    // ---------- Feature: Add Student ----------
    static void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Student name cannot be empty.\n");
            return;
        }
        if (findStudent(name) != null) {
            System.out.println("A student with this name already exists.\n");
            return;
        }

        Student student = new Student(name);

        int numScores = readInt("How many scores would you like to enter for " + name + "? ");
        for (int i = 0; i < numScores; i++) {
            double score = readScore("  Enter score #" + (i + 1) + " (0-100): ");
            student.scores.add(score);
        }

        students.add(student);
        System.out.println("Student \"" + name + "\" added successfully with " + numScores + " score(s).\n");
    }

    // ---------- Feature: Add score to existing student ----------
    static void addScoreToStudent() {
        if (students.isEmpty()) {
            System.out.println("No students available. Please add a student first.\n");
            return;
        }
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        Student student = findStudent(name);

        if (student == null) {
            System.out.println("Student not found.\n");
            return;
        }

        double score = readScore("Enter new score for " + student.name + " (0-100): ");
        student.scores.add(score);
        System.out.println("Score added to " + student.name + ".\n");
    }

    // ---------- Feature: View individual report ----------
    static void viewStudentReport() {
        if (students.isEmpty()) {
            System.out.println("No students available.\n");
            return;
        }
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        Student student = findStudent(name);

        if (student == null) {
            System.out.println("Student not found.\n");
            return;
        }

        System.out.println("\n---- Report for " + student.name + " ----");
        System.out.println("Scores       : " + student.scores);
        System.out.printf("Average      : %.2f%n", student.getAverage());
        System.out.printf("Highest      : %.2f%n", student.getHighest());
        System.out.printf("Lowest       : %.2f%n", student.getLowest());
        System.out.println("Letter Grade : " + student.getGrade());
        System.out.println("--------------------------------------\n");
    }

    // ---------- Feature: Summary report for all students ----------
    static void displaySummaryReport() {
        if (students.isEmpty()) {
            System.out.println("No students available to display.\n");
            return;
        }

        System.out.println("\n===================== SUMMARY REPORT =====================");
        System.out.printf("%-15s %-10s %-10s %-10s %-8s%n", "Name", "Average", "Highest", "Lowest", "Grade");
        System.out.println("------------------------------------------------------------");

        double classSum = 0;
        double classHighest = Double.MIN_VALUE;
        double classLowest = Double.MAX_VALUE;
        String topStudent = "";
        String bottomStudent = "";

        for (Student s : students) {
            double avg = s.getAverage();
            System.out.printf("%-15s %-10.2f %-10.2f %-10.2f %-8s%n",
                    s.name, avg, s.getHighest(), s.getLowest(), s.getGrade());

            classSum += avg;
            if (avg > classHighest) {
                classHighest = avg;
                topStudent = s.name;
            }
            if (avg < classLowest) {
                classLowest = avg;
                bottomStudent = s.name;
            }
        }

        double classAverage = classSum / students.size();

        System.out.println("------------------------------------------------------------");
        System.out.printf("Class Average Score : %.2f%n", classAverage);
        System.out.printf("Top Student         : %s (%.2f)%n", topStudent, classHighest);
        System.out.printf("Lowest Student      : %s (%.2f)%n", bottomStudent, classLowest);
        System.out.println("Total Students      : " + students.size());
        System.out.println("============================================================\n");
    }

    // ---------- Feature: Remove student ----------
    static void removeStudent() {
        if (students.isEmpty()) {
            System.out.println("No students available.\n");
            return;
        }
        System.out.print("Enter student name to remove: ");
        String name = scanner.nextLine().trim();
        Student student = findStudent(name);

        if (student == null) {
            System.out.println("Student not found.\n");
            return;
        }

        students.remove(student);
        System.out.println("Student \"" + name + "\" removed.\n");
    }

    // ---------- Helper methods ----------
    static Student findStudent(String name) {
        for (Student s : students) {
            if (s.name.equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    static int readInt(String prompt) {
        int value = -1;
        boolean valid = false;
        while (!valid) {
            try {
                System.out.print(prompt);
                value = Integer.parseInt(scanner.nextLine().trim());
                valid = true;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
        return value;
    }

    static double readScore(String prompt) {
        double value = -1;
        boolean valid = false;
        while (!valid) {
            try {
                System.out.print(prompt);
                value = Double.parseDouble(scanner.nextLine().trim());
                if (value < 0 || value > 100) {
                    System.out.println("Score must be between 0 and 100.");
                    continue;
                }
                valid = true;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
        return value;
    }
}
