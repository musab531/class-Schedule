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

public class ClassManager {
    private ArrayList<Class> classes;
    private String[] availableClasses = {
        "الصف الخامس A", "الصف الخامس B",
        "الصف السادس A", "الصف السادس B", 
        "الصف السابع A", "الصف السابع B",
        "الصف الثامن A", "الصف الثامن B",
        "الصف التاسع A", "الصف التاسع B"
    };
    
    public ClassManager() {
        this.classes = new ArrayList<>();
        initializeClasses();
    }
    
    private void initializeClasses() {
        for (String className : availableClasses) {
            classes.add(new Class(className));
        }
    }
    
    // الحصول على جميع الصفوف المتاحة
    public String[] getAvailableClasses() {
        return availableClasses;
    }
    
    // الحصول على كائن Class بواسطة الاسم
    public Class getClassByName(String className) {
        for (Class cls : classes) {
            if (cls.getClassName().equals(className)) {
                return cls;
            }
        }
        return null;
    }
    
    // الحصول على جميع كائنات الصفوف
    public ArrayList<Class> getAllClasses() {
        return classes;
    }
    
    // إنشاء جدول لصف معين
    public void createScheduleForClass(String className, ArrayList<String>[] weeklySchedule) {
        Class cls = getClassByName(className);
        if (cls != null) {
            // هنا بنخزن الجدول للصف
            System.out.println("تم إنشاء جدول للصف: " + className);
        }
    }
    
    // الحصول على إحصائيات الصفوف
    public HashMap<String, HashMap<String, Integer>> getSubjectHoursPerClass() {
        HashMap<String, HashMap<String, Integer>> classSubjectHours = new HashMap<>();
        
        // هذه الدالة بتكون مفيدة لعرض إحصائيات الحصص
        return classSubjectHours;
    }
}