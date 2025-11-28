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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class TeacherManager {
    private HashMap<String, ArrayList<String>> subjectTeachers;
    private HashMap<String, Set<String>> teacherSchedule;
    private HashMap<String, Integer> teacherMaxHours;
    private HashMap<String, ArrayList<String>> teacherSubjects;
    private HashMap<String, ArrayList<String>> teacherSpecificClasses;
    private HashMap<String, HashMap<String, String>> teacherScheduleDetails;
    private FileHandler fileHandler;

    public TeacherManager() {
        this.subjectTeachers = new HashMap<>();
        this.teacherSchedule = new HashMap<>();
        this.teacherMaxHours = new HashMap<>();
        this.teacherSubjects = new HashMap<>();
        this.teacherSpecificClasses = new HashMap<>();
        this.teacherScheduleDetails = new HashMap<>();
        this.fileHandler = new FileHandler();
        
        loadAllData();
    }

    private void loadAllData() {
        fileHandler.loadAllTeachers(subjectTeachers, teacherSchedule);
        fileHandler.loadTeacherHours(teacherMaxHours);
        fileHandler.loadTeacherSubjects(teacherSubjects);
        fileHandler.loadTeacherSpecificClasses(teacherSpecificClasses);
        fileHandler.loadTeacherScheduleDetails(teacherScheduleDetails);
    }

    public void saveTeacher(String teacherName, int maxHours, ArrayList<String> subjects, ArrayList<String> specificClasses) {
        teacherMaxHours.put(teacherName, maxHours);
        teacherSubjects.put(teacherName, subjects);
        teacherSpecificClasses.put(teacherName, specificClasses);
        
        for (String subject : subjects) {
            if (!subjectTeachers.containsKey(subject)) {
                subjectTeachers.put(subject, new ArrayList<>());
            }
            if (!subjectTeachers.get(subject).contains(teacherName)) {
                subjectTeachers.get(subject).add(teacherName);
            }
        }
        
        if (!teacherSchedule.containsKey(teacherName)) {
            teacherSchedule.put(teacherName, new HashSet<>());
        }
        
        if (!teacherScheduleDetails.containsKey(teacherName)) {
            teacherScheduleDetails.put(teacherName, new HashMap<>());
        }

        saveAllData();
    }

    public boolean updateTeacher(String teacherName, int newMaxHours, ArrayList<String> newSubjects, ArrayList<String> newClasses) {
        if (!teacherMaxHours.containsKey(teacherName)) {
            return false;
        }
        
        ArrayList<String> oldSubjects = teacherSubjects.get(teacherName);
        if (oldSubjects != null) {
            for (String subject : oldSubjects) {
                if (subjectTeachers.containsKey(subject)) {
                    subjectTeachers.get(subject).remove(teacherName);
                    if (subjectTeachers.get(subject).isEmpty()) {
                        subjectTeachers.remove(subject);
                    }
                }
            }
        }
        
        teacherMaxHours.put(teacherName, newMaxHours);
        teacherSubjects.put(teacherName, newSubjects);
        teacherSpecificClasses.put(teacherName, newClasses);
        
        for (String subject : newSubjects) {
            if (!subjectTeachers.containsKey(subject)) {
                subjectTeachers.put(subject, new ArrayList<>());
            }
            if (!subjectTeachers.get(subject).contains(teacherName)) {
                subjectTeachers.get(subject).add(teacherName);
            }
        }
        
        saveAllData();
        return true;
    }

    public boolean removeTeacher(String teacherName) {
        if (!teacherMaxHours.containsKey(teacherName)) {
            return false;
        }
        
        teacherMaxHours.remove(teacherName);
        teacherSubjects.remove(teacherName);
        teacherSpecificClasses.remove(teacherName);
        teacherSchedule.remove(teacherName);
        teacherScheduleDetails.remove(teacherName);
        
        for (String subject : subjectTeachers.keySet()) {
            subjectTeachers.get(subject).remove(teacherName);
        }
        
        ArrayList<String> emptySubjects = new ArrayList<>();
        for (String subject : subjectTeachers.keySet()) {
            if (subjectTeachers.get(subject).isEmpty()) {
                emptySubjects.add(subject);
            }
        }
        for (String subject : emptySubjects) {
            subjectTeachers.remove(subject);
        }
        
        saveAllData();
        return true;
    }

    private void saveAllData() {
        fileHandler.saveAllTeachersToFile(subjectTeachers);
        fileHandler.saveTeacherHoursToFile(teacherMaxHours);
        fileHandler.saveTeacherSubjectsToFile(teacherSubjects);
        fileHandler.saveTeacherSpecificClassesToFile(teacherSpecificClasses);
        fileHandler.saveTeacherScheduleDetailsToFile(teacherScheduleDetails);
    }

    public ArrayList<String> getTeachersForSubjectAndClass(String subject, String className) {
        ArrayList<String> availableTeachers = new ArrayList<>();
        ArrayList<String> subjectTeachers = this.subjectTeachers.get(subject);
        
        if (subjectTeachers != null) {
            for (String teacher : subjectTeachers) {
                if (canTeacherTeachClass(teacher, className)) {
                    availableTeachers.add(teacher);
                }
            }
        }
        
        return availableTeachers;
    }

    public ArrayList<String> getTeachersForSubject(String subject) {
        return subjectTeachers.getOrDefault(subject, new ArrayList<>());
    }

    public boolean canTeacherTeachClass(String teacherName, String className) {
        ArrayList<String> classes = teacherSpecificClasses.get(teacherName);
        return classes != null && classes.contains(className);
    }

    public ArrayList<String> getTeacherSubjects(String teacherName) {
        return teacherSubjects.getOrDefault(teacherName, new ArrayList<>());
    }

    public ArrayList<String> getTeacherSpecificClasses(String teacherName) {
        return teacherSpecificClasses.getOrDefault(teacherName, new ArrayList<>());
    }

    public boolean isTeacherAvailable(String teacherName, String day, int period) {
        String timeSlot = day + "_" + period;
        Set<String> teacherSlots = teacherSchedule.get(teacherName);
        return teacherSlots == null || !teacherSlots.contains(timeSlot);
    }

    public boolean hasTeacherReachedMaxHours(String teacherName) {
        if (!teacherMaxHours.containsKey(teacherName)) {
            return false;
        }
        
        int maxHours = teacherMaxHours.get(teacherName);
        int currentHours = getTeacherCurrentHours(teacherName);
        
        return currentHours >= maxHours;
    }

    public int getTeacherCurrentHours(String teacherName) {
        Set<String> schedule = teacherSchedule.get(teacherName);
        return schedule != null ? schedule.size() : 0;
    }

    public int getTeacherMaxHours(String teacherName) {
        return teacherMaxHours.getOrDefault(teacherName, -1);
    }

    public boolean reserveTeacherTime(String teacherName, String day, int period, String subject, String className) {
        if (hasTeacherReachedMaxHours(teacherName)) {
            return false;
        }

        String timeSlot = day + "_" + period;
        if (!teacherSchedule.containsKey(teacherName)) {
            teacherSchedule.put(teacherName, new HashSet<>());
        }
        
        if (teacherSchedule.get(teacherName).contains(timeSlot)) {
            return false;
        }
        
        teacherSchedule.get(teacherName).add(timeSlot);
        
        if (!teacherScheduleDetails.containsKey(teacherName)) {
            teacherScheduleDetails.put(teacherName, new HashMap<>());
        }
        teacherScheduleDetails.get(teacherName).put(timeSlot, subject + " - " + className);
        
        fileHandler.saveTeacherScheduleDetailsToFile(teacherScheduleDetails);
        return true;
    }

    public void freeTeacherTime(String teacherName, String day, int period) {
        String timeSlot = day + "_" + period;
        if (teacherSchedule.containsKey(teacherName)) {
            teacherSchedule.get(teacherName).remove(timeSlot);
        }
        if (teacherScheduleDetails.containsKey(teacherName)) {
            teacherScheduleDetails.get(teacherName).remove(timeSlot);
        }
        fileHandler.saveTeacherScheduleDetailsToFile(teacherScheduleDetails);
    }

    public void resetTeacherSchedulesForClass(String className) {
        for (String teacher : getAllTeacherNames()) {
            HashMap<String, String> scheduleDetails = getTeacherScheduleDetails(teacher);
            if (scheduleDetails != null) {
                ArrayList<String> removeList = new ArrayList<>();

                for (String slot : scheduleDetails.keySet()) {
                    String cls = scheduleDetails.get(slot);
                    if (cls != null && cls.contains(className)) {
                        removeList.add(slot);
                    }
                }

                for (String slot : removeList) {
                    String[] p = slot.split("_");
                    if (p.length == 2) {
                        freeTeacherTime(teacher, p[0], Integer.parseInt(p[1]));
                    }
                }
            }
        }
    }

    public Set<String> getTeacherSchedule(String teacherName) {
        return teacherSchedule.getOrDefault(teacherName, new HashSet<>());
    }

    public HashMap<String, String> getTeacherScheduleDetails(String teacherName) {
        return teacherScheduleDetails.getOrDefault(teacherName, new HashMap<>());
    }

    public ArrayList<String> getAllTeacherNames() {
        return new ArrayList<>(teacherMaxHours.keySet());
    }

    public void clearAllData() {
        subjectTeachers.clear();
        teacherSchedule.clear();
        teacherMaxHours.clear();
        teacherSubjects.clear();
        teacherSpecificClasses.clear();
        teacherScheduleDetails.clear();
        
        fileHandler.deleteAllTeacherFiles();
    }

    public boolean allSubjectsHaveTeachers(String[] subjects) {
        for (String subject : subjects) {
            ArrayList<String> teachers = getTeachersForSubject(subject);
            if (teachers == null || teachers.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public ArrayList<String> getSubjectsWithoutTeachers(String[] subjects) {
        ArrayList<String> missingSubjects = new ArrayList<>();
        for (String subject : subjects) {
            ArrayList<String> teachers = getTeachersForSubject(subject);
            if (teachers == null || teachers.isEmpty()) {
                missingSubjects.add(subject);
            }
        }
        return missingSubjects;
    }

    public String getTeachersSummary() {
        StringBuilder summary = new StringBuilder();
        
        ArrayList<String> teacherNames = getAllTeacherNames();
        summary.append("إجمالي المعلمين المسجلين: ").append(teacherNames.size()).append("\n");
        summary.append("══════════════════════════════\n\n");
        
        if (teacherNames.isEmpty()) {
            summary.append("لا يوجد معلمون مسجلون بعد.\n");
            summary.append("يرجى استخدام زر 'إدارة المعلمين' لإضافة معلمين.");
        } else {
            for (String teacher : teacherNames) {
                summary.append("👨‍🏫 ").append(teacher).append("\n");
                int maxHours = getTeacherMaxHours(teacher);
                int currentHours = getTeacherCurrentHours(teacher);
                ArrayList<String> teacherSubjects = getTeacherSubjects(teacher);
                ArrayList<String> teacherClasses = getTeacherSpecificClasses(teacher);
                
                summary.append("   • الحد الأقصى للحصص: ").append(maxHours).append("\n");
                summary.append("   • الحصص الموزعة: ").append(currentHours).append("\n");
                summary.append("   • المواد: ").append(String.join("، ", teacherSubjects)).append("\n");
                summary.append("   • الصفوف: ").append(String.join("، ", teacherClasses)).append("\n");
                
                if (currentHours > maxHours) {
                    summary.append("   ⚠️  تجاوز الحد الأقصى للحصص!\n");
                }
                summary.append("\n");
            }
        }
        
        return summary.toString();
    }

    public HashMap<String, ArrayList<String>> getTeacherSubjectsMap() {
        return teacherSubjects;
    }

    public HashMap<String, ArrayList<String>> getTeacherSpecificClassesMap() {
        return teacherSpecificClasses;
    }

    public HashMap<String, Integer> getTeacherHours() {
        return teacherMaxHours;
    }

    public HashMap<String, HashMap<String, Integer>> getSubjectHoursPerClass() {
        HashMap<String, HashMap<String, Integer>> classSubjectHours = new HashMap<>();
        
        for (String teacher : teacherScheduleDetails.keySet()) {
            HashMap<String, String> schedule = teacherScheduleDetails.get(teacher);
            for (String classSubject : schedule.values()) {
                String[] parts = classSubject.split(" - ");
                if (parts.length == 2) {
                    String subject = parts[0].trim();
                    String className = parts[1].trim();
                    
                    if (!classSubjectHours.containsKey(className)) {
                        classSubjectHours.put(className, new HashMap<>());
                    }
                    
                    HashMap<String, Integer> subjectHours = classSubjectHours.get(className);
                    subjectHours.put(subject, subjectHours.getOrDefault(subject, 0) + 1);
                }
            }
        }
        
        return classSubjectHours;
    }
    // ... الكود الحالي ...

    // 🔽 إضافة الدالة الناقصة
    public String getTeacherClassSubject(String teacherName, String day, int period) {
        String timeSlot = day + "_" + period;
        if (teacherScheduleDetails.containsKey(teacherName)) {
            return teacherScheduleDetails.get(teacherName).get(timeSlot);
        }
        return null;
    }
}
