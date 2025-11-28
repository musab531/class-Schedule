/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

/**
 *
 * @author macbook
 */
public class Subject {
    private String name;
    private int hoursPerWeek;
    private String subjectId;
    
    public Subject(String name, int hoursPerWeek) {
        this.name = name;
        this.hoursPerWeek = hoursPerWeek;
        this.subjectId = generateSubjectId(name);
    }
    
    public Subject(String name) {
        this(name, 0);
    }
    
    private String generateSubjectId(String subjectName) {
        return "SUB_" + subjectName.replace(" ", "_");
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public int getHoursPerWeek() {
        return hoursPerWeek;
    }
    
    public void setHoursPerWeek(int hours) {
        this.hoursPerWeek = hours;
    }
    
    public String getSubjectId() {
        return subjectId;
    }
    
    // التحقق من صحة المادة
    public boolean validate() {
        return hoursPerWeek > 0 && hoursPerWeek <= 10 && name != null && !name.trim().isEmpty();
    }
    
    // تحديث ساعات المادة
    public void updateHours(int hours) {
        this.hoursPerWeek = hours;
    }
    
    @Override
    public String toString() {
        return name + " (" + hoursPerWeek + " حصة/أسبوع)";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Subject subject = (Subject) obj;
        return name.equals(subject.name);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode();
    }
}