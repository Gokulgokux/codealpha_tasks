# Student Grade Tracker

A console-based Java application to input and manage student grades.

## Features
- Add students and enter multiple scores per student
- Add additional scores to an existing student later
- Calculate each student's **average**, **highest**, and **lowest** score
- Automatic letter grade (A/B/C/D/F) based on average
- View an individual student's detailed report
- Display a **summary report** of all students, including:
  - Class average
  - Top-performing student
  - Lowest-performing student
- Remove a student from the tracker
- Input validation (rejects non-numeric input and scores outside 0-100)
- Data stored in memory using `ArrayList<Student>`

## Project Structure
```
StudentGradeTracker/
├── src/
│   └── StudentGradeTracker.java   # Full source code
├── bin/                           # Compiled .class files go here
└── README.md
```

## Requirements
- Java JDK 8 or higher (tested with OpenJDK 21)

## How to Compile
From the project root directory:
```bash
javac -d bin src/StudentGradeTracker.java
```

## How to Run
```bash
java -cp bin StudentGradeTracker
```

## Usage
Once running, you'll see a menu:
```
1. Add New Student
2. Add Score to Existing Student
3. View Individual Student Report
4. Display Summary Report (All Students)
5. Remove Student
6. Exit
```
Follow the prompts to enter student names and scores (0-100). Choose
option 4 at any time to see the full class summary report.

## Example Session
```
Enter your choice: 1
Enter student name: Alice
How many scores would you like to enter for Alice? 3
  Enter score #1 (0-100): 85
  Enter score #2 (0-100): 92
  Enter score #3 (0-100): 78
Student "Alice" added successfully with 3 score(s).
```

## Notes
- All data is stored in memory and will be lost when the program exits.
- The application uses `ArrayList<Student>`, where each `Student` object
  holds its own `ArrayList<Double>` of scores.
