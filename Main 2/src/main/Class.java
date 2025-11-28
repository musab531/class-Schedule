/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

/**
 *
 * @author macbook
 */


public class Class {
    private String classId;
    private String className;
    
    public Class(String className) {
        this.className = className;
        this.classId = generateClassId(className);
    }
    
    private String generateClassId(String className) {
        return "CLASS_" + className.replace(" ", "_");
    }
    
    // من الكود الحالي: getFullName()
    public String getFullName() {
        return className;
    }
    
    // من الكود الحالي: updateRoom()
    public void updateRoom(String room) {
        // هذه الدالة موجودة في النموذج الأصلي
        System.out.println("تم تحديث الغرفة للصف " + className + " إلى: " + room);
    }
    
    // Getters
    public String getClassId() {
        return classId;
    }
    
    public String getClassName() {
        return className;
    }
}