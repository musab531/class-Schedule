/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

/**
 *
 * @author macbook
 */


import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class FileHandler {
    private static final String TEACHERS_DIR = "teachers_data";
    private static final String TEACHERS_FILE = TEACHERS_DIR + File.separator + "teachers.txt";
    private static final String TEACHER_HOURS_FILE = TEACHERS_DIR + File.separator + "teacher_hours.txt";
    private static final String TEACHER_SUBJECTS_FILE = TEACHERS_DIR + File.separator + "teacher_subjects.txt";
    private static final String TEACHER_CLASSES_FILE = TEACHERS_DIR + File.separator + "teacher_classes.txt";
    private static final String TEACHER_SCHEDULE_FILE = TEACHERS_DIR + File.separator + "teacher_schedule_details.txt";
    
    public FileHandler() {
        createTeachersDirectory();
    }

    private void createTeachersDirectory() {
        File dir = new File(TEACHERS_DIR);
        if (!dir.exists()) {
            dir.mkdir();
            System.out.println("تم إنشاء مجلد حفظ البيانات: " + TEACHERS_DIR);
        }
    }

    // حفظ بيانات المعلمين الأساسية
    public void saveAllTeachersToFile(HashMap<String, ArrayList<String>> subjectTeachers) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TEACHERS_FILE))) {
            for (String subject : subjectTeachers.keySet()) {
                for (String teacher : subjectTeachers.get(subject)) {
                    writer.println(subject + "|" + teacher);
                }
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ المعلمين: " + e.getMessage());
        }
    }

    // حفظ ساعات المعلمين
    public void saveTeacherHoursToFile(HashMap<String, Integer> teacherMaxHours) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TEACHER_HOURS_FILE))) {
            for (String teacher : teacherMaxHours.keySet()) {
                writer.println(teacher + "|" + teacherMaxHours.get(teacher));
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ ساعات المعلمين: " + e.getMessage());
        }
    }

    // حفظ مواد المعلمين
    public void saveTeacherSubjectsToFile(HashMap<String, ArrayList<String>> teacherSubjects) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TEACHER_SUBJECTS_FILE))) {
            for (String teacher : teacherSubjects.keySet()) {
                writer.println(teacher + "|" + String.join(",", teacherSubjects.get(teacher)));
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ مواد المعلمين: " + e.getMessage());
        }
    }

    // حفظ الصفوف المحددة للمعلمين
    public void saveTeacherSpecificClassesToFile(HashMap<String, ArrayList<String>> teacherSpecificClasses) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TEACHER_CLASSES_FILE))) {
            for (String teacher : teacherSpecificClasses.keySet()) {
                writer.println(teacher + "|" + String.join(",", teacherSpecificClasses.get(teacher)));
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ الصفوف المحددة للمعلمين: " + e.getMessage());
        }
    }

    // حفظ تفاصيل جدول المعلمين
    public void saveTeacherScheduleDetailsToFile(HashMap<String, HashMap<String, String>> teacherScheduleDetails) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TEACHER_SCHEDULE_FILE))) {
            for (String teacher : teacherScheduleDetails.keySet()) {
                HashMap<String, String> schedule = teacherScheduleDetails.get(teacher);
                for (String timeSlot : schedule.keySet()) {
                    writer.println(teacher + "|" + timeSlot + "|" + schedule.get(timeSlot));
                }
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ تفاصيل جدول المعلمين: " + e.getMessage());
        }
    }

    // تحميل بيانات المعلمين الأساسية
    public void loadAllTeachers(HashMap<String, ArrayList<String>> subjectTeachers, HashMap<String, Set<String>> teacherSchedule) {
        File file = new File(TEACHERS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(TEACHERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    String subject = parts[0];
                    String teacher = parts[1];
                    
                    if (!subjectTeachers.containsKey(subject)) {
                        subjectTeachers.put(subject, new ArrayList<>());
                    }
                    if (!subjectTeachers.get(subject).contains(teacher)) {
                        subjectTeachers.get(subject).add(teacher);
                    }
                    
                    if (!teacherSchedule.containsKey(teacher)) {
                        teacherSchedule.put(teacher, new HashSet<>());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل المعلمين: " + e.getMessage());
        }
    }

    // تحميل ساعات المعلمين
    public void loadTeacherHours(HashMap<String, Integer> teacherMaxHours) {
        File file = new File(TEACHER_HOURS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(TEACHER_HOURS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    String teacher = parts[0];
                    int hours = Integer.parseInt(parts[1]);
                    teacherMaxHours.put(teacher, hours);
                }
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل ساعات المعلمين: " + e.getMessage());
        }
    }

    // تحميل مواد المعلمين
    public void loadTeacherSubjects(HashMap<String, ArrayList<String>> teacherSubjects) {
        File file = new File(TEACHER_SUBJECTS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(TEACHER_SUBJECTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    String teacher = parts[0];
                    String[] subjects = parts[1].split(",");
                    ArrayList<String> subjectList = new ArrayList<>();
                    for (String subject : subjects) {
                        if (!subject.trim().isEmpty()) {
                            subjectList.add(subject.trim());
                        }
                    }
                    teacherSubjects.put(teacher, subjectList);
                }
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل مواد المعلمين: " + e.getMessage());
        }
    }

    // تحميل الصفوف المحددة للمعلمين
    public void loadTeacherSpecificClasses(HashMap<String, ArrayList<String>> teacherSpecificClasses) {
        File file = new File(TEACHER_CLASSES_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(TEACHER_CLASSES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    String teacher = parts[0];
                    String[] classes = parts[1].split(",");
                    ArrayList<String> classList = new ArrayList<>();
                    for (String className : classes) {
                        if (!className.trim().isEmpty()) {
                            classList.add(className.trim());
                        }
                    }
                    teacherSpecificClasses.put(teacher, classList);
                }
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل الصفوف المحددة للمعلمين: " + e.getMessage());
        }
    }

    // تحميل تفاصيل جدول المعلمين
    public void loadTeacherScheduleDetails(HashMap<String, HashMap<String, String>> teacherScheduleDetails) {
        File file = new File(TEACHER_SCHEDULE_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(TEACHER_SCHEDULE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    String teacher = parts[0];
                    String timeSlot = parts[1];
                    String classSubject = parts[2];
                    
                    if (!teacherScheduleDetails.containsKey(teacher)) {
                        teacherScheduleDetails.put(teacher, new HashMap<>());
                    }
                    teacherScheduleDetails.get(teacher).put(timeSlot, classSubject);
                }
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل تفاصيل جدول المعلمين: " + e.getMessage());
        }
    }

    // حذف جميع الملفات (للمسح الكامل)
    public void deleteAllTeacherFiles() {
        File file1 = new File(TEACHERS_FILE);
        File file2 = new File(TEACHER_HOURS_FILE);
        File file3 = new File(TEACHER_SUBJECTS_FILE);
        File file4 = new File(TEACHER_CLASSES_FILE);
        File file5 = new File(TEACHER_SCHEDULE_FILE);
        
        if (file1.exists()) file1.delete();
        if (file2.exists()) file2.delete();
        if (file3.exists()) file3.delete();
        if (file4.exists()) file4.delete();
        if (file5.exists()) file5.delete();
        
        System.out.println("تم مسح جميع ملفات المعلمين");
    }
}