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

public class ConflictChecker {
    private ClassSchedules classSchedules;
    private TeacherManager teacherManager;

    public ConflictChecker(ClassSchedules classSchedules, TeacherManager teacherManager) {
        this.classSchedules = classSchedules;
        this.teacherManager = teacherManager;
    }  
    public void smartRearrangeSchedule(ArrayList<String>[] weeklySchedule, int[] subjectHours, String className) {
        int maxRearrangementAttempts = 20;
        
        for (int attempt = 0; attempt < maxRearrangementAttempts; attempt++) {
            boolean improved = tryRearrangeOneConflict(weeklySchedule, subjectHours, className);
            if (!improved) {
                break; 
            }
        }
        fillMissingSubjects(weeklySchedule, subjectHours, className);
    }  
    private boolean tryRearrangeOneConflict(ArrayList<String>[] weeklySchedule, int[] subjectHours, String className) {
        
        HashMap<String, Integer> placedCount = getPlacedCount(weeklySchedule);
        String missingSubject = findMissingSubject(placedCount, subjectHours);
        
        if (missingSubject == null) {
            return false; 
        }
        for (int day = 0; day < classSchedules.days.length; day++) {
            for (int period = 0; period < getMaxClassesForDay(day); period++) {
                if (isSlotEmpty(weeklySchedule, day, period)) {
                    String teacher = getAvailableTeacher(missingSubject, className, classSchedules.days[day], period);
                    if (!teacher.equals("No teacher")) {
                        if (tryFreeUpSlot(weeklySchedule, day, period, missingSubject, className)) {
                            placeSubjectInSlot(weeklySchedule, missingSubject, teacher, day, period);
                            return true;
                        }
                    }
                }
            }
        }
        
        return false;
    }

    // 🔥 حاول تحرير مكان عن طريق نقل مادة منه
    private boolean tryFreeUpSlot(ArrayList<String>[] weeklySchedule, int targetDay, int targetPeriod, 
                                 String neededSubject, String className) {
        // إذا المكان أصلاً فاضي، لا داعي للتغيير
        if (isSlotEmpty(weeklySchedule, targetDay, targetPeriod)) {
            return true;
        }
        
        // احصل على المادة الحالية في هذا المكان
        String currentClass = weeklySchedule[targetDay].get(targetPeriod);
        String currentSubject = extractSubject(currentClass);
        String currentTeacher = extractTeacher(currentClass);
        
        // إذا المكان مشغول، حاول تنقل المادة الحالية لمكان آخر
        for (int day = 0; day < classSchedules.days.length; day++) {
            for (int period = 0; period < getMaxClassesForDay(day); period++) {
                if ((day != targetDay || period != targetPeriod) && isSlotEmpty(weeklySchedule, day, period)) {
                    // تحقق إذا المعلم متاح في المكان الجديد
                    if (teacherManager.isTeacherAvailable(currentTeacher, classSchedules.days[day], period)) {
                        // حرر المكان القديم
                        teacherManager.freeTeacherTime(currentTeacher, classSchedules.days[targetDay], targetPeriod);
                        
                        // احجز المكان الجديد
                        if (teacherManager.reserveTeacherTime(currentTeacher, classSchedules.days[day], period, currentSubject, className)) {
                            // انقل المادة
                            if (period >= weeklySchedule[day].size()) {
                                weeklySchedule[day].add(currentClass);
                            } else {
                                weeklySchedule[day].set(period, currentClass);
                            }
                            weeklySchedule[targetDay].set(targetPeriod, "---");
                            return true;
                        }
                    }
                }
            }
        }
        
        return false;
    }

    // 🔥 دالة ملء الحصص الناقصة البسيطة
    private void fillMissingSubjects(ArrayList<String>[] weeklySchedule, int[] subjectHours, String className) {
        HashMap<String, Integer> placedCount = getPlacedCount(weeklySchedule);
        
        for (int i = 0; i < classSchedules.subjects.length; i++) {
            String subject = classSchedules.subjects[i];
            int required = subjectHours[i];
            int placed = placedCount.get(subject);
            int missing = required - placed;
            
            for (int m = 0; m < missing; m++) {
                addSubjectToEmptySlot(weeklySchedule, subject, className);
            }
        }
    }

    // 🔥 دالة مساعدة: إضافة مادة إلى مكان فاضي
    private boolean addSubjectToEmptySlot(ArrayList<String>[] weeklySchedule, String subject, String className) {
        for (int day = 0; day < classSchedules.days.length; day++) {
            for (int period = 0; period < getMaxClassesForDay(day); period++) {
                if (isSlotEmpty(weeklySchedule, day, period)) {
                    String teacher = getAvailableTeacher(subject, className, classSchedules.days[day], period);
                    if (!teacher.equals("لا يوجد معلم") && 
                        teacherManager.reserveTeacherTime(teacher, classSchedules.days[day], period, subject, className)) {
                        
                        placeSubjectInSlot(weeklySchedule, subject, teacher, day, period);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // 🔥 دالة مساعدة: وضع مادة في مكان محدد
    private void placeSubjectInSlot(ArrayList<String>[] weeklySchedule, String subject, String teacher, int day, int period) {
        String classSubject = subject + " - " + teacher;
        if (period >= weeklySchedule[day].size()) {
            weeklySchedule[day].add(classSubject);
        } else {
            weeklySchedule[day].set(period, classSubject);
        }
    }

    // 🔥 دالة مساعدة: التحقق إذا المكان فاضي
    private boolean isSlotEmpty(ArrayList<String>[] weeklySchedule, int day, int period) {
        return period >= weeklySchedule[day].size() || weeklySchedule[day].get(period).equals("---");
    }

    // 🔥 دالة مساعدة: إيجاد مادة ناقصة
    private String findMissingSubject(HashMap<String, Integer> placedCount, int[] subjectHours) {
        for (int i = 0; i < classSchedules.subjects.length; i++) {
            String subject = classSchedules.subjects[i];
            int required = subjectHours[i];
            int placed = placedCount.get(subject);
            if (placed < required) {
                return subject;
            }
        }
        return null;
    }

    // 🔥 دالة مساعدة: حساب الحصص الموضوعة
    private HashMap<String, Integer> getPlacedCount(ArrayList<String>[] weeklySchedule) {
        HashMap<String, Integer> placedCount = new HashMap<>();
        for (String subject : classSchedules.subjects) {
            placedCount.put(subject, 0);
        }
        
        for (int day = 0; day < classSchedules.days.length; day++) {
            for (String classSubject : weeklySchedule[day]) {
                if (!classSubject.equals("---")) {
                    for (String subject : classSchedules.subjects) {
                        if (classSubject.startsWith(subject + " ")) {
                            placedCount.put(subject, placedCount.get(subject) + 1);
                            break;
                        }
                    }
                }
            }
        }
        return placedCount;
    }

    // 🔥 دالة مساعدة: استخراج المادة من النص
    private String extractSubject(String classSubject) {
        if (classSubject.contains(" - ")) {
            return classSubject.split(" - ")[0];
        }
        return classSubject;
    }

    // 🔥 دالة مساعدة: استخراج المعلم من النص
    private String extractTeacher(String classSubject) {
        if (classSubject.contains(" - ")) {
            return classSubject.split(" - ")[1];
        }
        return "لا يوجد معلم";
    }

    public boolean isSubjectRepeated(ArrayList<String> daySchedule, String subject, int totalSubjectHours) {
        int count = 0;
        for (String s : daySchedule) {
            if (s.startsWith(subject + " ")) {
                count++;
            }
        }
        
        if (totalSubjectHours < 5 && count >= 1) {
            return true;
        }
        if (totalSubjectHours >= 5 && count >= 2) {
            return true;
        }
        return false;
    }

    public boolean isSameSubjectConsecutive(ArrayList<String> daySchedule, String subject) {
        if (daySchedule.isEmpty()) return false;
        String last = daySchedule.get(daySchedule.size() - 1);
        return last.startsWith(subject + " ");
    }

    
    private String getAvailableTeacher(String subject, String className, String day, int period) {
        ArrayList<String> teachers = teacherManager.getTeachersForSubjectAndClass(subject, className);
        if (teachers.isEmpty()) {
            return "No teacher";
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
        return (d == 4) ? classSchedules.THURSDAY_CLASSES : classSchedules.MAX_CLASSES_PER_DAY;
    }
}
