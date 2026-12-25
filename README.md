# Fitness & Nutrition Management System

<img width="1915" height="983" alt="dashboard png" src="https://github.com/user-attachments/assets/d7fb4331-3864-4f03-ae6b-97d7f618fc50" />

A desktop fitness and nutrition planning application, built as a four-person integrated college project at Damanhour National University, Faculty of Computers, Information and AI (December 2026).

Java Swing interface over a Microsoft SQL Server database, connected through JDBC.

## Features

- User registration and login, with a separate administrator login
- Profile and goals: weight loss, muscle gain, body recomposition, general fitness
- Plan recommendations: eligibility filtering first, then a compatibility score
- Browse all plans and activate one; only one active plan per type per user
- Log workouts, track body weight, and view progress
- Admin management of exercises, foods, allergens and plans, with undo of the last change
- A rule-based in-app coach bot (Arabic and English) answering from the same data layer

## Database

- 21 tables on Microsoft SQL Server
- Table-per-type inheritance for plans (Plan + WorkoutPlan + NutritionPlan)
- A filtered unique index enforcing one active plan per type per user
- Superseded assignments kept through status and end date rather than deleted
- This repository includes the schema script, the seed data, and the queries behind each screen

## Application structure

- *Frame.java — Swing screens
- *DAO.java — data access objects over JDBC with PreparedStatement
- DBConnection.java — connection handling
- CoachBot.java — rule-based chat responder
- Custom data structures, all wired into screens: a linked list for date-ordered workout history, a stack for admin undo, a queue for upcoming sessions, a priority queue in the recommendation engine, and HashMap and HashSet in the coach bot and DAO checks

## Running it

1. Run create.sql, then seed.sql, in SQL Server Management Studio
2. Point DBConnection at your SQL Server instance
3. Add the Microsoft JDBC driver to the project libraries
4. Run the application from IntelliJ

## Team and roles

Four-person team project.

- Ahmed El-Ghamry — database design and implementation: the ERD, the 21-table schema, table-per-type inheritance, indexes and constraints, the create, seed and query scripts, and the team's Jira board (9 epics across 3 sprints). Also worked on the Java application alongside Abdelrahman.
- Abdelrahman — application code and data structures, with Ahmed.
- Hassan and Seif — software engineering diagrams: use case, sequence, DFD, activity and class diagrams.
