/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

/**
 *
 * @author macbook
 */





import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class ClassSchedules {
    public String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};

      public String[] subjects = {
        "Arabic", "English", "Math", "Science",
        "Social Studies", "Islamic Education",
        "TEC", "Art", "Sports"
    };
    private TeacherManager teacherManager;
    private ConflictChecker conflictChecker;

    final int MAX_CLASSES_PER_DAY = 6;
    final int THURSDAY_CLASSES = 5;
    final int TOTAL_WEEKLY_CLASSES = 29;
    final int MAX_SCHEDULING_ATTEMPTS = 50;

    private Random rand = new Random();

    public ClassSchedules() {
        this.teacherManager = new TeacherManager();
        this.conflictChecker = new ConflictChecker(this, teacherManager);
    }

    public void addTeacher(String teacherName, int maxHours, ArrayList<String> subjects, ArrayList<String> specificClasses) {
        teacherManager.saveTeacher(teacherName, maxHours, subjects, specificClasses);
    }
  private static final String ADMIN_PASSWORD = "admin123";
    private boolean isAuthenticated = false;

    // 🔐 أضف هذه الدالة فقط
    public boolean authenticate(String password) {
        if (password.equals(ADMIN_PASSWORD)) {
            isAuthenticated = true;
            return true;
        }
        return false;
    }

    // 🔐 أضف هذه الدالة فقط
    public void logout() {
        isAuthenticated = false;
    }

    // 🔐 أضف هذه الدالة فقط
    public boolean isAuthenticated() {
        return isAuthenticated;
    }
    
  public ArrayList<String>[] generateSchedule(int[] subjectHours, String className) {
    if (!isAuthenticated) {
        ArrayList<String>[] emptySchedule = new ArrayList[days.length];
        for (int i = 0; i < days.length; i++) {
            emptySchedule[i] = new ArrayList<>();
            for (int j = 0; j < getMaxClassesForDay(i); j++) {
                emptySchedule[i].add("🔒 Authentication Required");
            }
        }
        return emptySchedule;
    }

    ArrayList<String>[] weeklySchedule = new ArrayList[days.length];
    for (int i = 0; i < days.length; i++) {
        weeklySchedule[i] = new ArrayList<>();
    }

    for (int attempt = 0; attempt < MAX_SCHEDULING_ATTEMPTS; attempt++) {
        if (attempt > 0) {
            for (int i = 0; i < days.length; i++) {
                weeklySchedule[i] = new ArrayList<>();
            }
            resetTeacherSchedulesForClass(className);
        }

        boolean success = tryGenerateSchedule(weeklySchedule, subjectHours, className);
        if (success) {
            conflictChecker.smartRearrangeSchedule(weeklySchedule, subjectHours, className);
            ensureThursdayLimit(weeklySchedule[4]);
            return weeklySchedule;
        }
    }

    conflictChecker.smartRearrangeSchedule(weeklySchedule, subjectHours, className);
    ensureThursdayLimit(weeklySchedule[4]);
    return weeklySchedule;
}

    private boolean tryGenerateSchedule(ArrayList<String>[] weeklySchedule, int[] subjectHours, String className) {
        int[] remaining = subjectHours.clone();
        ArrayList<SubjectHour> tasks = new ArrayList<>();

        for (int i = 0; i < subjects.length; i++) {
            for (int j = 0; j < subjectHours[i]; j++) {
                tasks.add(new SubjectHour(subjects[i], i));
            }
        }
        Collections.shuffle(tasks, rand);
        for (SubjectHour t : tasks) {
            String subject = t.subject;
            int idx = t.subjectIndex;
            boolean placed = false;
            for (int d = 0; d < days.length && !placed; d++) {
                ArrayList<String> day = weeklySchedule[d];

                if (day.size() < getMaxClassesForDay(d) &&
                    !conflictChecker.isSubjectRepeated(day, subject, subjectHours[idx]) &&
                    !conflictChecker.isSameSubjectConsecutive(day, subject)) {

                    int period = day.size();
                    String teacher = getAvailableTeacher(subject, className, days[d], period);

                    if (!teacher.equals("لا يوجد معلم") &&
                        teacherManager.reserveTeacherTime(teacher, days[d], period, subject, className)) {

                        day.add(subject + " - " + teacher);
                        remaining[idx]--;
                        placed = true;
                    }
                }
            }
            if (!placed) {
                for (int d = 0; d < days.length; d++) {
                    ArrayList<String> day = weeklySchedule[d];
                    if (day.size() < getMaxClassesForDay(d)) {
                        int period = day.size();
                        String teacher = getAvailableTeacher(subject, className, days[d], period);
                        if (!teacher.equals("لا يوجد معلم") &&
                            teacherManager.reserveTeacherTime(teacher, days[d], period, subject, className)) {
                            day.add(subject + " - " + teacher);
                            remaining[idx]--;
                            break;
                        }
                    }
                }
            }
        }

        return true;
    }

    private String getAvailableTeacher(String subject, String className, String day, int period) {
        ArrayList<String> teachers = teacherManager.getTeachersForSubjectAndClass(subject, className);
        if (teachers.isEmpty()) {
            return "لا يوجد معلم";
        }

        for (String teacher : teachers) {
            if (teacherManager.isTeacherAvailable(teacher, day, period) &&
                !teacherManager.hasTeacherReachedMaxHours(teacher)) {
                return teacher;
            }
        }
        
        for (String teacher : teachers) {
            if (!teacherManager.hasTeacherReachedMaxHours(teacher)) {
                return teacher;
            }
        }
        
        return teachers.get(0);
    }

    private int getMaxClassesForDay(int d) {
        return (d == 4) ? THURSDAY_CLASSES : MAX_CLASSES_PER_DAY;
    }

    private void ensureThursdayLimit(ArrayList<String> thursdaySchedule) {
        while (thursdaySchedule.size() > THURSDAY_CLASSES) {
            thursdaySchedule.remove(thursdaySchedule.size() - 1);
        }
    }

    private void resetTeacherSchedulesForClass(String className) {
        teacherManager.resetTeacherSchedulesForClass(className);
    }

    private class SubjectHour {
        String subject;
        int subjectIndex;

        SubjectHour(String s, int i) {
            subject = s;
            subjectIndex = i;
        }
    }

    public TeacherManager getTeacherManager() {
        return teacherManager;
    }

    public String[] getSubjects() {
        return subjects;
    }
    
    
}