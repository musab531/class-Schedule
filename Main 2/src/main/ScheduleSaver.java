/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

public class ScheduleSaver {
    private static final String SCHEDULES_DIR = "saved_schedules";
    private static final String SCHEDULE_FILE = SCHEDULES_DIR + File.separator + "schedules.txt";
    private static final String SCHEDULE_DETAILS_FILE = SCHEDULES_DIR + File.separator + "schedule_details.txt";
    
    public ScheduleSaver() {
        createSchedulesDirectory();
    }
    
    private void createSchedulesDirectory() {
        File dir = new File(SCHEDULES_DIR);
        if (!dir.exists()) {
            dir.mkdir();
            System.out.println("Created schedules directory: " + SCHEDULES_DIR);
        }
    }
    
    // Save schedule for a class
    public void saveSchedule(String className, ArrayList<String>[] weeklySchedule, int[] subjectHours) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCHEDULE_FILE, true))) {
            writer.println("=== Schedule for: " + className + " ===");
            writer.println("Generated on: " + java.time.LocalDate.now());
            
            String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};
            for (int day = 0; day < weeklySchedule.length; day++) {
                writer.println(days[day] + ": " + String.join(" | ", weeklySchedule[day]));
            }
            
            writer.println("Subject Hours: ");
            for (int i = 0; i < subjectHours.length; i++) {
                writer.println("  - " + getSubjectName(i) + ": " + subjectHours[i] + " hours");
            }
            writer.println("---");
        } catch (IOException e) {
            System.err.println("Error saving schedule: " + e.getMessage());
        }
    }
    
    // Save detailed schedule information
    public void saveScheduleDetails(String className, HashMap<String, Integer> subjectDistribution, 
                                   int totalHours, String generatedDate) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCHEDULE_DETAILS_FILE, true))) {
            writer.println("Class: " + className);
            writer.println("Generation Date: " + generatedDate);
            writer.println("Total Hours: " + totalHours);
            writer.println("Subject Distribution:");
            for (String subject : subjectDistribution.keySet()) {
                writer.println("  " + subject + ": " + subjectDistribution.get(subject) + " hours");
            }
            writer.println("======================");
        } catch (IOException e) {
            System.err.println("Error saving schedule details: " + e.getMessage());
        }
    }
    
    // Load all saved schedules
    public String loadAllSchedules() {
        File file = new File(SCHEDULE_FILE);
        if (!file.exists()) {
            return "No saved schedules found.";
        }
        
        StringBuilder schedules = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(SCHEDULE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                schedules.append(line).append("\n");
            }
        } catch (IOException e) {
            return "Error loading schedules: " + e.getMessage();
        }
        
        return schedules.toString();
    }
    
    // Clear all saved schedules
    public void clearAllSchedules() {
        File file1 = new File(SCHEDULE_FILE);
        File file2 = new File(SCHEDULE_DETAILS_FILE);
        
        if (file1.exists()) file1.delete();
        if (file2.exists()) file2.delete();
        
        System.out.println("All saved schedules cleared.");
    }
    
    private String getSubjectName(int index) {
        String[] subjects = {"Math", "Science", "English", "Arabic", "History", "Geography", "Religion", "Art", "Sports"};
        if (index >= 0 && index < subjects.length) {
            return subjects[index];
        }
        return "Unknown Subject";
    }
}
