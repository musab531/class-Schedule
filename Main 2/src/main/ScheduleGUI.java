/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class ScheduleGUI extends JFrame {

    private JTextField[] hourFields;
    private JTextField numClassesField;
    private JComboBox<String>[] classComboBoxes;
    private ClassSchedules cs;
    private JTextArea teachersArea;

    private String[] availableClasses = {
        "Grade 5 A", "Grade 5 B",
        "Grade 6 A", "Grade 6 B", 
        "Grade 7 A", "Grade 7 B",
        "Grade 8 A", "Grade 8 B",
        "Grade 9 A", "Grade 9 B"
    };

    public ScheduleGUI() {
        cs = new ClassSchedules();
        
        
        setTitle("School Schedule Generation System for Multiple Classes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);

        JPanel inputPanel = new JPanel(new GridLayout(cs.subjects.length + 2, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Basic Settings:"));
        inputPanel.setBackground(Color.WHITE);

        hourFields = new JTextField[cs.subjects.length];

        for (int i = 0; i < cs.subjects.length; i++) {
            JLabel subjectLabel = new JLabel(cs.subjects[i]);
            subjectLabel.setFont(new Font("Arial", Font.BOLD, 14));
            subjectLabel.setForeground(Color.BLACK);
            inputPanel.add(subjectLabel);
            
            hourFields[i] = new JTextField("5");
            hourFields[i].setFont(new Font("Arial", Font.PLAIN, 14));
            hourFields[i].setPreferredSize(new Dimension(80, 30));
            hourFields[i].setForeground(Color.BLACK);
            hourFields[i].setBackground(Color.WHITE);
            inputPanel.add(hourFields[i]);
        }

        JLabel numClassesLabel = new JLabel("Number of classes to generate schedules for:");
        numClassesLabel.setForeground(Color.BLACK);
        inputPanel.add(numClassesLabel);
        
        numClassesField = new JTextField("3");
        numClassesField.setFont(new Font("Arial", Font.PLAIN, 14));
        numClassesField.setForeground(Color.BLACK);
        numClassesField.setBackground(Color.WHITE);
        numClassesField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateClassNamesFields(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateClassNamesFields(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateClassNamesFields(); }
        });
        inputPanel.add(numClassesField);

        JButton manageTeachersBtn = new JButton("📝 Manage Teachers (Subjects & Classes)");
        manageTeachersBtn.setFont(new Font("Arial", Font.BOLD, 16));
        manageTeachersBtn.setBackground(new Color(70, 130, 180));
        manageTeachersBtn.setForeground(Color.BLACK);
        manageTeachersBtn.setPreferredSize(new Dimension(300, 40));
        manageTeachersBtn.addActionListener(e -> manageAllTeachers());

        JPanel classNamesPanel = new JPanel();
        classNamesPanel.setLayout(new BoxLayout(classNamesPanel, BoxLayout.Y_AXIS));
        classNamesPanel.setBorder(BorderFactory.createTitledBorder("Class Names (select from list):"));
        classNamesPanel.setBackground(Color.WHITE);

        JPanel teachersPanel = new JPanel(new BorderLayout());
        teachersPanel.setBorder(BorderFactory.createTitledBorder("Registered Teachers:"));
        teachersPanel.setBackground(Color.WHITE);
        
        teachersArea = new JTextArea(20, 60);
        teachersArea.setEditable(false);
        teachersArea.setFont(new Font("Arial", Font.PLAIN, 14));
        teachersArea.setBackground(Color.WHITE);
        teachersArea.setForeground(Color.BLACK);
        updateTeachersDisplay();
        
        JScrollPane teachersScroll = new JScrollPane(teachersArea);
        teachersScroll.setPreferredSize(new Dimension(800, 300));

        JButton generateBtn = new JButton("🎓 Generate Schedules for All Classes");
        generateBtn.setFont(new Font("Arial", Font.BOLD, 18));
        generateBtn.setBackground(new Color(0, 100, 0));
        generateBtn.setForeground(Color.BLACK);
        generateBtn.setPreferredSize(new Dimension(350, 50));
        generateBtn.addActionListener(e -> generateAllSchedules());

        JButton conflictsBtn = new JButton("⚠️ Show Teachers Report");
        conflictsBtn.setFont(new Font("Arial", Font.BOLD, 14));
        conflictsBtn.setBackground(new Color(255, 165, 0));
        conflictsBtn.setForeground(Color.BLACK);
        conflictsBtn.setPreferredSize(new Dimension(200, 40));
        conflictsBtn.addActionListener(e -> showTeacherConflicts());

        JButton teacherSchedulesBtn = new JButton("📊 Teachers Schedules");
        teacherSchedulesBtn.setFont(new Font("Arial", Font.BOLD, 14));
        teacherSchedulesBtn.setBackground(new Color(75, 0, 130));
        teacherSchedulesBtn.setForeground(Color.BLACK);
        teacherSchedulesBtn.setPreferredSize(new Dimension(180, 40));
        teacherSchedulesBtn.addActionListener(e -> showTeacherSchedulesReport());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        
        JScrollPane classNamesScroll = new JScrollPane(classNamesPanel);
        classNamesScroll.setPreferredSize(new Dimension(400, 200));
        centerPanel.add(classNamesScroll, BorderLayout.CENTER);
        
        topPanel.add(centerPanel, BorderLayout.CENTER);
        
        JPanel manageButtonPanel = new JPanel(new FlowLayout());
        manageButtonPanel.setBackground(Color.WHITE);
        manageButtonPanel.add(manageTeachersBtn);
        topPanel.add(manageButtonPanel, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(generateBtn);
        bottomPanel.add(conflictsBtn);
        bottomPanel.add(teacherSchedulesBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(teachersScroll, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        updateClassNamesFields();
        addLogoutButton();
    }

    private void updateClassNamesFields() {
        try {
            int numClasses = Integer.parseInt(numClassesField.getText());
            if (numClasses < 1) numClasses = 1;
            if (numClasses > availableClasses.length) numClasses = availableClasses.length;
            
            Container contentPane = getContentPane();
            JPanel classNamesPanel = findClassNamesPanel(contentPane);
            
            if (classNamesPanel != null) {
                classNamesPanel.removeAll();
                classComboBoxes = new JComboBox[numClasses];
                
                for (int i = 0; i < numClasses; i++) {
                    JPanel rowPanel = new JPanel(new GridLayout(1, 2, 10, 5));
                    rowPanel.setBackground(Color.WHITE);
                    
                    JLabel label = new JLabel("Class " + (i + 1) + ":");
                    label.setFont(new Font("Arial", Font.BOLD, 14));
                    label.setForeground(Color.BLACK);
                    rowPanel.add(label);
                    
                    JComboBox<String> classComboBox = new JComboBox<>(availableClasses);
                    classComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
                    classComboBox.setPreferredSize(new Dimension(200, 35));
                    classComboBox.setForeground(Color.BLACK);
                    classComboBox.setBackground(Color.WHITE);
                    
                    if (i < availableClasses.length) {
                        classComboBox.setSelectedIndex(i);
                    } else {
                        classComboBox.setSelectedIndex(availableClasses.length - 1);
                    }
                    
                    rowPanel.add(classComboBox);
                    
                    classComboBoxes[i] = classComboBox;
                    classNamesPanel.add(rowPanel);
                }
                
                classNamesPanel.revalidate();
                classNamesPanel.repaint();
            }
        } catch (NumberFormatException e) {
            // Ignore parsing errors
        }
    }

    private JPanel findClassNamesPanel(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                if (panel.getBorder() != null && panel.getBorder().toString().contains("Class Names")) {
                    return panel;
                }
                JPanel found = findClassNamesPanel(panel);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void manageAllTeachers() {
        JDialog teacherDialog = new JDialog(this, "Manage Teachers - Define Subjects & Classes", true);
        
        teacherDialog.setPreferredSize(new Dimension(1200, 800));
        teacherDialog.setLayout(new BorderLayout(10, 10));

        JTabbedPane teacherTabs = new JTabbedPane();
        teacherTabs.setFont(new Font("Arial", Font.BOLD, 14));
        
        teacherTabs.addTab("Add New Teacher", createAddTeacherPanel());
        teacherTabs.addTab("View/Edit/Delete Teachers", createViewEditDeleteTeachersPanel());

        JButton closeBtn = new JButton("Done");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 14));
        closeBtn.setPreferredSize(new Dimension(100, 40));
        closeBtn.setForeground(Color.BLACK);
        closeBtn.addActionListener(e -> {
            updateTeachersDisplay();
            teacherDialog.dispose();
        });

        teacherDialog.add(teacherTabs, BorderLayout.CENTER);
        
        JPanel closePanel = new JPanel(new FlowLayout());
        closePanel.setBackground(Color.WHITE);
        closePanel.add(closeBtn);
        teacherDialog.add(closePanel, BorderLayout.SOUTH);
        
        teacherDialog.pack();
        teacherDialog.setLocationRelativeTo(this);
        teacherDialog.setVisible(true);
    }

    private JPanel createAddTeacherPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JTextArea instructions = new JTextArea(6, 60);
        instructions.setEditable(false);
        instructions.setFont(new Font("Arial", Font.PLAIN, 14));
        instructions.setBackground(new Color(255, 255, 200));
        instructions.setForeground(Color.BLACK);
        instructions.setText("Instructions for adding a new teacher:\n• Enter teacher name\n• Set maximum weekly periods\n• Select subjects the teacher can teach\n• Select classes the teacher can teach (can select multiple)\n• Example: You can select Grade 6 A and Grade 6 B together\n• The system will place the teacher only in selected classes");
        panel.add(instructions, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setBackground(Color.WHITE);
        
        JLabel nameLabel = new JLabel("Teacher Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(Color.BLACK);
        formPanel.add(nameLabel);
        
        JTextField teacherNameField = new JTextField();
        teacherNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        teacherNameField.setPreferredSize(new Dimension(200, 35));
        teacherNameField.setForeground(Color.BLACK);
        teacherNameField.setBackground(Color.WHITE);
        formPanel.add(teacherNameField);
        
        JLabel hoursLabel = new JLabel("Maximum Weekly Periods:");
        hoursLabel.setFont(new Font("Arial", Font.BOLD, 14));
        hoursLabel.setForeground(Color.BLACK);
        formPanel.add(hoursLabel);
        
        JTextField hoursField = new JTextField("20");
        hoursField.setFont(new Font("Arial", Font.PLAIN, 14));
        hoursField.setPreferredSize(new Dimension(100, 35));
        hoursField.setForeground(Color.BLACK);
        hoursField.setBackground(Color.WHITE);
        formPanel.add(hoursField);
        
        JLabel subjectsLabel = new JLabel("Subjects that can be taught:");
        subjectsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        subjectsLabel.setForeground(Color.BLACK);
        formPanel.add(subjectsLabel);
        
        JPanel subjectsPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        subjectsPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        subjectsPanel.setBackground(Color.WHITE);
        JCheckBox[] subjectCheckboxes = new JCheckBox[cs.subjects.length];
        for (int i = 0; i < cs.subjects.length; i++) {
            subjectCheckboxes[i] = new JCheckBox(cs.subjects[i]);
            subjectCheckboxes[i].setFont(new Font("Arial", Font.PLAIN, 12));
            subjectCheckboxes[i].setForeground(Color.BLACK);
            subjectCheckboxes[i].setBackground(Color.WHITE);
            subjectsPanel.add(subjectCheckboxes[i]);
        }
        
        JScrollPane subjectsScroll = new JScrollPane(subjectsPanel);
        subjectsScroll.setPreferredSize(new Dimension(400, 150));
        formPanel.add(subjectsScroll);
        
        JLabel classesLabel = new JLabel("Classes that can be taught:");
        classesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        classesLabel.setForeground(Color.BLACK);
        formPanel.add(classesLabel);
        
        JPanel classesPanel = new JPanel(new GridLayout(4, 3, 10, 10));
        classesPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        classesPanel.setBackground(Color.WHITE);
        JCheckBox[] classCheckboxes = new JCheckBox[availableClasses.length];
        for (int i = 0; i < availableClasses.length; i++) {
            classCheckboxes[i] = new JCheckBox(availableClasses[i]);
            classCheckboxes[i].setFont(new Font("Arial", Font.PLAIN, 12));
            classCheckboxes[i].setForeground(Color.BLACK);
            classCheckboxes[i].setBackground(Color.WHITE);
            classesPanel.add(classCheckboxes[i]);
        }
        
        JScrollPane classesScroll = new JScrollPane(classesPanel);
        classesScroll.setPreferredSize(new Dimension(400, 200));
        formPanel.add(classesScroll);

        panel.add(formPanel, BorderLayout.CENTER);

        JButton addBtn = new JButton("Add Teacher");
        addBtn.setFont(new Font("Arial", Font.BOLD, 16));
        addBtn.setBackground(new Color(0, 150, 0));
        addBtn.setForeground(Color.BLACK);
        addBtn.setPreferredSize(new Dimension(150, 45));
        addBtn.addActionListener(e -> {
            String teacherName = teacherNameField.getText().trim();
            String hoursText = hoursField.getText().trim();
            
            if (teacherName.isEmpty() || hoursText.isEmpty()) {
                JOptionPane.showMessageDialog(ScheduleGUI.this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                int maxHours = Integer.parseInt(hoursText);
                if (maxHours <= 0) throw new NumberFormatException();
                
                ArrayList<String> selectedSubjects = new ArrayList<>();
                for (int i = 0; i < subjectCheckboxes.length; i++) {
                    if (subjectCheckboxes[i].isSelected()) {
                        selectedSubjects.add(cs.subjects[i]);
                    }
                }
                
                if (selectedSubjects.isEmpty()) {
                    JOptionPane.showMessageDialog(ScheduleGUI.this, "Please select at least one subject", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                ArrayList<String> selectedClasses = new ArrayList<>();
                for (int i = 0; i < classCheckboxes.length; i++) {
                    if (classCheckboxes[i].isSelected()) {
                        selectedClasses.add(availableClasses[i]);
                    }
                }
                
                if (selectedClasses.isEmpty()) {
                    JOptionPane.showMessageDialog(ScheduleGUI.this, "Please select at least one class", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                cs.addTeacher(teacherName, maxHours, selectedSubjects, selectedClasses);
                
                teacherNameField.setText("");
                hoursField.setText("20");
                for (JCheckBox checkbox : subjectCheckboxes) {
                    checkbox.setSelected(false);
                }
                for (JCheckBox checkbox : classCheckboxes) {
                    checkbox.setSelected(false);
                }
                
                updateTeachersDisplay();
                JOptionPane.showMessageDialog(ScheduleGUI.this, 
                    "Teacher added successfully!\nTeacher: " + teacherName + "\nMax Periods: " + maxHours + "\nSubjects: " + String.join(", ", selectedSubjects) + "\nClasses: " + String.join(", ", selectedClasses) + "\n\nThis teacher will be placed only in the selected classes above",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(ScheduleGUI.this, "Please enter a positive integer for periods", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(addBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createViewEditDeleteTeachersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JTextArea teachersArea = new JTextArea();
        teachersArea.setEditable(false);
        teachersArea.setFont(new Font("Arial", Font.PLAIN, 14));
        teachersArea.setBackground(Color.WHITE);
        teachersArea.setForeground(Color.BLACK);
        teachersArea.setText(cs.getTeacherManager().getTeachersSummary());
        
        JScrollPane scrollPane = new JScrollPane(teachersArea);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        JPanel managementPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        managementPanel.setBorder(BorderFactory.createTitledBorder("Teachers Management:"));
        managementPanel.setBackground(Color.WHITE);
        
        JPanel selectionPanel = new JPanel(new FlowLayout());
        selectionPanel.setBackground(Color.WHITE);
        JLabel selectLabel = new JLabel("Select Teacher:");
        selectLabel.setFont(new Font("Arial", Font.BOLD, 14));
        selectLabel.setForeground(Color.BLACK);
        selectionPanel.add(selectLabel);
        
        JComboBox<String> teacherComboBox = new JComboBox<>();
        teacherComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        teacherComboBox.setPreferredSize(new Dimension(200, 35));
        teacherComboBox.setForeground(Color.BLACK);
        teacherComboBox.setBackground(Color.WHITE);
        updateTeacherComboBox(teacherComboBox);
        selectionPanel.add(teacherComboBox);
        
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.setBackground(Color.WHITE);
        
        JButton editBtn = new JButton("✏️ Edit Teacher");
        editBtn.setFont(new Font("Arial", Font.BOLD, 14));
        editBtn.setBackground(new Color(255, 165, 0));
        editBtn.setForeground(Color.BLACK);
        editBtn.setPreferredSize(new Dimension(150, 40));
        editBtn.addActionListener(e -> {
            String selectedTeacher = (String) teacherComboBox.getSelectedItem();
            if (selectedTeacher != null && !selectedTeacher.isEmpty() && !selectedTeacher.equals("No teachers")) {
                editTeacher(selectedTeacher);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a teacher to edit", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonsPanel.add(editBtn);
        
        JButton deleteBtn = new JButton("🗑️ Delete Teacher");
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 14));
        deleteBtn.setBackground(Color.RED);
        deleteBtn.setForeground(Color.BLACK);
        deleteBtn.setPreferredSize(new Dimension(150, 40));
        deleteBtn.addActionListener(e -> {
            String selectedTeacher = (String) teacherComboBox.getSelectedItem();
            if (selectedTeacher != null && !selectedTeacher.isEmpty() && !selectedTeacher.equals("No teachers")) {
                int result = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete teacher: " + selectedTeacher + "?\nAll data for this teacher including assigned classes will be deleted.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                
                if (result == JOptionPane.YES_OPTION) {
                    boolean success = cs.getTeacherManager().removeTeacher(selectedTeacher);
                    if (success) {
                        updateTeacherComboBox(teacherComboBox);
                        teachersArea.setText(cs.getTeacherManager().getTeachersSummary());
                        updateTeachersDisplay();
                        JOptionPane.showMessageDialog(this, 
                            "Teacher " + selectedTeacher + " deleted successfully",
                            "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a teacher to delete", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonsPanel.add(deleteBtn);
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 14));
        refreshBtn.setBackground(new Color(70, 130, 180));
        refreshBtn.setForeground(Color.BLACK);
        refreshBtn.setPreferredSize(new Dimension(120, 40));
        refreshBtn.addActionListener(e -> {
            updateTeacherComboBox(teacherComboBox);
            teachersArea.setText(cs.getTeacherManager().getTeachersSummary());
        });
        buttonsPanel.add(refreshBtn);
        
        managementPanel.add(selectionPanel);
        managementPanel.add(buttonsPanel);
        
        JButton clearAllBtn = new JButton("🗑️ Clear All Teachers");
        clearAllBtn.setFont(new Font("Arial", Font.BOLD, 14));
        clearAllBtn.setBackground(Color.RED);
        clearAllBtn.setForeground(Color.BLACK);
        clearAllBtn.setPreferredSize(new Dimension(180, 40));
        clearAllBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear all teacher data?\nThis action cannot be undone!",
                "Confirm Clear", JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                cs.getTeacherManager().clearAllData();
                updateTeacherComboBox(teacherComboBox);
                teachersArea.setText(cs.getTeacherManager().getTeachersSummary());
                updateTeachersDisplay();
                JOptionPane.showMessageDialog(this, "All teacher data cleared");
            }
        });
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(Color.WHITE);
        southPanel.add(managementPanel, BorderLayout.NORTH);
 
        JPanel clearPanel = new JPanel(new FlowLayout());
        clearPanel.setBackground(Color.WHITE);
        clearPanel.add(clearAllBtn);
        southPanel.add(clearPanel, BorderLayout.SOUTH);
        
        panel.add(southPanel, BorderLayout.SOUTH);
        return panel;
    }
    
    private void editTeacher(String teacherName) {
        JDialog editDialog = new JDialog(this, "Edit Teacher: " + teacherName, true);
        editDialog.setPreferredSize(new Dimension(800, 600));
        editDialog.setLayout(new BorderLayout(10, 10));
        
        TeacherManager tm = cs.getTeacherManager();
        
        int currentMaxHours = tm.getTeacherMaxHours(teacherName);
        ArrayList<String> currentSubjects = tm.getTeacherSubjects(teacherName);
        ArrayList<String> currentClasses = tm.getTeacherSpecificClasses(teacherName);
        
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setBackground(Color.WHITE);
        
        JLabel hoursLabel = new JLabel("Maximum Weekly Periods:");
        hoursLabel.setFont(new Font("Arial", Font.BOLD, 14));
        hoursLabel.setForeground(Color.BLACK);
        formPanel.add(hoursLabel);
        
        JTextField hoursField = new JTextField(String.valueOf(currentMaxHours));
        hoursField.setFont(new Font("Arial", Font.PLAIN, 14));
        hoursField.setForeground(Color.BLACK);
        hoursField.setBackground(Color.WHITE);
        formPanel.add(hoursField);
        
        JLabel subjectsLabel = new JLabel("Subjects that can be taught:");
        subjectsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        subjectsLabel.setForeground(Color.BLACK);
        formPanel.add(subjectsLabel);
        
        JPanel subjectsPanel = new JPanel(new GridLayout(3, 3, 10, 10));
        subjectsPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        subjectsPanel.setBackground(Color.WHITE);
        JCheckBox[] subjectCheckboxes = new JCheckBox[cs.subjects.length];
        for (int i = 0; i < cs.subjects.length; i++) {
            subjectCheckboxes[i] = new JCheckBox(cs.subjects[i]);
            subjectCheckboxes[i].setFont(new Font("Arial", Font.PLAIN, 12));
            subjectCheckboxes[i].setForeground(Color.BLACK);
            subjectCheckboxes[i].setBackground(Color.WHITE);
            if (currentSubjects.contains(cs.subjects[i])) {
                subjectCheckboxes[i].setSelected(true);
            }
            subjectsPanel.add(subjectCheckboxes[i]);
        }
        JScrollPane subjectsScroll = new JScrollPane(subjectsPanel);
        subjectsScroll.setPreferredSize(new Dimension(400, 150));
        formPanel.add(subjectsScroll);
        
        JLabel classesLabel = new JLabel("Classes that can be taught:");
        classesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        classesLabel.setForeground(Color.BLACK);
        formPanel.add(classesLabel);
        
        JPanel classesPanel = new JPanel(new GridLayout(4, 3, 10, 10));
        classesPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        classesPanel.setBackground(Color.WHITE);
        JCheckBox[] classCheckboxes = new JCheckBox[availableClasses.length];
        for (int i = 0; i < availableClasses.length; i++) {
            classCheckboxes[i] = new JCheckBox(availableClasses[i]);
            classCheckboxes[i].setFont(new Font("Arial", Font.PLAIN, 12));
            classCheckboxes[i].setForeground(Color.BLACK);
            classCheckboxes[i].setBackground(Color.WHITE);
            if (currentClasses.contains(availableClasses[i])) {
                classCheckboxes[i].setSelected(true);
            }
            classesPanel.add(classCheckboxes[i]);
        }
        JScrollPane classesScroll = new JScrollPane(classesPanel);
        classesScroll.setPreferredSize(new Dimension(400, 200));
        formPanel.add(classesScroll);
        
        JLabel infoLabel = new JLabel("Currently assigned periods: " + tm.getTeacherCurrentHours(teacherName) + " periods");
        infoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoLabel.setForeground(Color.BLUE);
        formPanel.add(infoLabel);
        formPanel.add(new JLabel());
        
        editDialog.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        
        JButton saveBtn = new JButton("💾 Save Changes");
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setBackground(new Color(0, 150, 0));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setPreferredSize(new Dimension(180, 40));
        saveBtn.addActionListener(e -> {
            try {
                int newMaxHours = Integer.parseInt(hoursField.getText());
                if (newMaxHours <= 0) throw new NumberFormatException();
                
                ArrayList<String> newSubjects = new ArrayList<>();
                for (int i = 0; i < subjectCheckboxes.length; i++) {
                    if (subjectCheckboxes[i].isSelected()) {
                        newSubjects.add(cs.subjects[i]);
                    }
                }
                
                if (newSubjects.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "Please select at least one subject", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                ArrayList<String> newClasses = new ArrayList<>();
                for (int i = 0; i < classCheckboxes.length; i++) {
                    if (classCheckboxes[i].isSelected()) {
                        newClasses.add(availableClasses[i]);
                    }
                }
                
                if (newClasses.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "Please select at least one class", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                boolean success = tm.updateTeacher(teacherName, newMaxHours, newSubjects, newClasses);
                if (success) {
                    updateTeachersDisplay();
                    editDialog.dispose();
                    JOptionPane.showMessageDialog(this, 
                        "Teacher data updated successfully!\nTeacher: " + teacherName + "\nNew Max Periods: " + newMaxHours + " periods\nSubjects: " + String.join(", ", newSubjects) + "\nClasses: " + String.join(", ", newClasses),
                        "Updated", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "Please enter a positive integer for periods", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveBtn);
        
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.addActionListener(e -> editDialog.dispose());
        buttonPanel.add(cancelBtn);
        
        editDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        editDialog.pack();
        editDialog.setLocationRelativeTo(this);
        editDialog.setVisible(true);
    }
    
    private void updateTeacherComboBox(JComboBox<String> comboBox) {
        comboBox.removeAllItems();
        ArrayList<String> teacherNames = cs.getTeacherManager().getAllTeacherNames();
        for (String teacher : teacherNames) {
            comboBox.addItem(teacher);
        }
        
        if (teacherNames.isEmpty()) {
            comboBox.addItem("No teachers");
        }
    }

    private void updateTeachersDisplay() {
        teachersArea.setText(cs.getTeacherManager().getTeachersSummary());
    }

 private void generateAllSchedules() {
    if (!cs.isAuthenticated()) {
        boolean authenticated = requestAdminPassword();
        if (!authenticated) {
            JOptionPane.showMessageDialog(this, 
                "❌ Access Denied: Invalid administrator password\n\nPlease contact system administrator.", 
                "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
    }

    try {
        if (!cs.getTeacherManager().allSubjectsHaveTeachers(cs.subjects)) {
            ArrayList<String> missingSubjects = cs.getTeacherManager().getSubjectsWithoutTeachers(cs.subjects);
            String message = "Some subjects don't have teachers:\n\n";
            for (String subject : missingSubjects) {
                message += "• " + subject + "\n";
            }
            message += "\nDo you want to continue anyway?";
            
            int result = JOptionPane.showConfirmDialog(this, message, "Warning", JOptionPane.YES_NO_OPTION);
            if (result != JOptionPane.YES_OPTION) {
                return;
            }
        }

        int[] subjectHours = new int[cs.subjects.length];
        for (int i = 0; i < cs.subjects.length; i++) {
            subjectHours[i] = Integer.parseInt(hourFields[i].getText());
        }

        int numClasses = Integer.parseInt(numClassesField.getText());
        if (numClasses <= 0) throw new Exception("Number of classes must be greater than zero");
        if (numClasses > availableClasses.length) throw new Exception("Maximum number of classes is " + availableClasses.length);

        String[] classNames = new String[numClasses];
        if (classComboBoxes != null) {
            for (int i = 0; i < numClasses && i < classComboBoxes.length; i++) {
                if (classComboBoxes[i] != null) {
                    classNames[i] = (String) classComboBoxes[i].getSelectedItem();
                } else {
                    classNames[i] = availableClasses[i % availableClasses.length];
                }
            }
        } else {
            for (int i = 0; i < numClasses; i++) {
                classNames[i] = availableClasses[i % availableClasses.length];
            }
        }

        createSchedulesWindow(numClasses, subjectHours, classNames);

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Please enter valid numbers only", "Input Error", JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}

    private void createSchedulesWindow(int numClasses, int[] subjectHours, String[] classNames) {
        JFrame resultFrame = new JFrame("Generated Schedules for " + numClasses + " classes");
        
        resultFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        resultFrame.setLayout(new BorderLayout());
        
        JTabbedPane resultTabs = new JTabbedPane();
        resultTabs.setFont(new Font("Arial", Font.BOLD, 14));
        
        for (int i = 0; i < numClasses; i++) {
            ArrayList<String>[] schedule = cs.generateSchedule(subjectHours, classNames[i]);
            resultTabs.addTab(classNames[i], createSchedulePanel(schedule, classNames[i], subjectHours));
        }
        
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("System Information:"));
        
        JTextArea infoArea = new JTextArea(4, 50);
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 14));
        infoArea.setForeground(Color.BLACK);
        infoArea.setBackground(Color.WHITE);
        infoArea.setText("• Generated " + numClasses + " different schedules\n" +
                        "• Teachers distributed according to subjects and classes\n" +
                        "• Maximum periods for each teacher considered\n" +
                        "• Each teacher placed only in allowed classes\n" +
                        "• No subject repeated more than twice per day\n" +
                        "• Subjects with less than 5 periods not repeated in the same day");
        
        infoPanel.add(infoArea, BorderLayout.CENTER);
        
        resultFrame.add(resultTabs, BorderLayout.CENTER);
        resultFrame.add(infoPanel, BorderLayout.SOUTH);
        resultFrame.setLocationRelativeTo(this);
        resultFrame.setVisible(true);
        
        StringBuilder message = new StringBuilder();
        message.append("Successfully generated schedules for ").append(numClasses).append(" classes!\n\n");
        message.append("Selected classes:\n");
        for (int i = 0; i < numClasses; i++) {
            message.append("• ").append(classNames[i]).append("\n");
        }
        message.append("\nApplied constraints:\n");
        message.append("• No subject repeated more than twice per day\n");
        message.append("• Subjects with less than 5 periods not repeated in the same day\n");
        message.append("• Thursday has only 5 classes\n");
        message.append("• Teachers distributed according to allowed classes.");
        
        JOptionPane.showMessageDialog(this, message.toString(),
            "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createSchedulePanel(ArrayList<String>[] schedule, String className, int[] subjectHours) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        String[] columnNames = {"Period/Day", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};
        String[][] tableData = new String[cs.MAX_CLASSES_PER_DAY + 1][columnNames.length];
        
        tableData[0][0] = "Period/Day";
        for (int i = 0; i < cs.days.length; i++) {
            tableData[0][i + 1] = cs.days[i];
        }
        
        for (int period = 0; period < cs.MAX_CLASSES_PER_DAY; period++) {
            tableData[period + 1][0] = "Period " + (period + 1);
            for (int day = 0; day < cs.days.length; day++) {
                if (period < schedule[day].size()) {
                    tableData[period + 1][day + 1] = schedule[day].get(period);
                } else {
                    tableData[period + 1][day + 1] = "---";
                }
            }
        }
        
        JTable table = new JTable(tableData, columnNames);
        table.setRowHeight(40);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setBackground(Color.WHITE);
        table.setGridColor(Color.GRAY);
        table.setDefaultEditor(Object.class, null);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("📚 " + className, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 100, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        
        JTextArea unplacedArea = new JTextArea();
        unplacedArea.setEditable(false);
        unplacedArea.setFont(new Font("Arial", Font.PLAIN, 12));
        unplacedArea.setBackground(new Color(255, 240, 240));
        unplacedArea.setForeground(Color.RED);
        unplacedArea.setBorder(BorderFactory.createTitledBorder("Unplaced Classes:"));
        
        String unplacedReport = calculateUnplacedClasses(schedule, subjectHours, className);
        unplacedArea.setText(unplacedReport);
        
        JScrollPane unplacedScroll = new JScrollPane(unplacedArea);
        unplacedScroll.setPreferredSize(new Dimension(800, 100));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(unplacedScroll, BorderLayout.SOUTH);
        
        return panel;
    }

    private String calculateUnplacedClasses(ArrayList<String>[] schedule, int[] subjectHours, String className) {
        StringBuilder report = new StringBuilder();
        
        HashMap<String, Integer> placedCount = new HashMap<>();
        for (String subject : cs.subjects) {
            placedCount.put(subject, 0);
        }
        
        for (int day = 0; day < schedule.length; day++) {
            for (String classSubject : schedule[day]) {
                if (!classSubject.equals("---")) {
                    for (String subject : cs.subjects) {
                        if (classSubject.startsWith(subject + " ")) {
                            placedCount.put(subject, placedCount.get(subject) + 1);
                            break;
                        }
                    }
                }
            }
        }
        
        boolean hasUnplaced = false;
        for (int i = 0; i < cs.subjects.length; i++) {
            String subject = cs.subjects[i];
            int required = subjectHours[i];
            int placed = placedCount.get(subject);
            
            if (placed < required) {
                if (!hasUnplaced) {
                    report.append("Unplaced classes in ").append(className).append(":\n");
                    hasUnplaced = true;
                }
                report.append("• ").append(subject).append(": ").append(placed).append("/").append(required)
                      .append(" periods (missing ").append(required - placed).append(" periods)\n");
            }
        }
        
        if (!hasUnplaced) {
            report.append("✅ All classes placed successfully!");
        }
        
        return report.toString();
    }

    private void showTeacherConflicts() {
        TeacherManager tm = cs.getTeacherManager();
        StringBuilder report = new StringBuilder();
        report.append("Teachers and Classes Report:\n");
        report.append("══════════════════════\n\n");

        HashMap<String, ArrayList<String>> teacherSubjects = tm.getTeacherSubjectsMap();
        HashMap<String, ArrayList<String>> teacherClasses = tm.getTeacherSpecificClassesMap();
        HashMap<String, Integer> teacherHours = tm.getTeacherHours();
        
        if (teacherSubjects.isEmpty()) {
            report.append("❌ No teachers registered yet\n");
        } else {
            for (String teacher : teacherSubjects.keySet()) {
                report.append("👨‍🏫 ").append(teacher).append("\n");
                report.append("   Assigned Periods: ").append(tm.getTeacherCurrentHours(teacher)).append(" periods\n");
                report.append("   Subjects: ").append(String.join(", ", teacherSubjects.get(teacher))).append("\n");
                report.append("   Allowed Classes: ").append(String.join(", ", teacherClasses.get(teacher))).append("\n");
                
                if (tm.getTeacherCurrentHours(teacher) > teacherHours.get(teacher)) {
                    report.append("   ⚠️  Exceeded maximum periods!\n");
                }
                report.append("\n");
            }
        }

        JTextArea reportArea = new JTextArea(report.toString());
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Arial", Font.PLAIN, 14));
        reportArea.setForeground(Color.BLACK);
        reportArea.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, 
            "Teachers and Classes Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showTeacherSchedulesReport() {
        TeacherManager tm = cs.getTeacherManager();
        HashMap<String, ArrayList<String>> teacherSubjects = tm.getTeacherSubjectsMap();
        
        if (teacherSubjects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No teachers registered yet", "No Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFrame reportFrame = new JFrame("Teacher Schedules - Detailed Periods");
        reportFrame.setPreferredSize(new Dimension(1000, 700));
        reportFrame.setLayout(new BorderLayout());
        reportFrame.getContentPane().setBackground(Color.WHITE);

        JTabbedPane teacherTabs = new JTabbedPane();
        teacherTabs.setFont(new Font("Arial", Font.BOLD, 14));

        for (String teacher : teacherSubjects.keySet()) {
            teacherTabs.addTab(teacher, createTeacherSchedulePanel(teacher));
        }

        reportFrame.add(teacherTabs, BorderLayout.CENTER);
        
        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 14));
        closeBtn.setForeground(Color.BLACK);
        closeBtn.addActionListener(e -> reportFrame.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(closeBtn);
        reportFrame.add(buttonPanel, BorderLayout.SOUTH);
        
        reportFrame.pack();
        reportFrame.setLocationRelativeTo(this);
        reportFrame.setVisible(true);
    }

    private JPanel createTeacherSchedulePanel(String teacherName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        TeacherManager tm = cs.getTeacherManager();
        
        String[] columnNames = {"Period/Day", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};
        String[][] tableData = new String[cs.MAX_CLASSES_PER_DAY + 1][columnNames.length];
        
        tableData[0][0] = "Period/Day";
        for (int i = 0; i < cs.days.length; i++) {
            tableData[0][i + 1] = cs.days[i];
        }
        
        for (int period = 0; period < cs.MAX_CLASSES_PER_DAY; period++) {
            tableData[period + 1][0] = "Period " + (period + 1);
            for (int day = 0; day < cs.days.length; day++) {
                tableData[period + 1][day + 1] = "---";
            }
        }
        
        Set<String> teacherSchedule = tm.getTeacherSchedule(teacherName);
        HashMap<String, Integer> subjectCount = new HashMap<>();
        
        for (String timeSlot : teacherSchedule) {
            String[] parts = timeSlot.split("_");
            if (parts.length == 2) {
                String day = parts[0];
                int period = Integer.parseInt(parts[1]);
                
                String classSubject = tm.getTeacherClassSubject(teacherName, day, period);
                if (classSubject != null) {
                    int dayIndex = getDayIndex(day);
                    if (dayIndex != -1 && period < cs.MAX_CLASSES_PER_DAY) {
                        tableData[period + 1][dayIndex + 1] = classSubject;
                        
                        String subject = extractSubject(classSubject);
                        subjectCount.put(subject, subjectCount.getOrDefault(subject, 0) + 1);
                    }
                }
            }
        }
        
        JTable table = new JTable(tableData, columnNames);
        table.setRowHeight(40);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setBackground(Color.WHITE);
        table.setGridColor(Color.GRAY);
        table.setDefaultEditor(Object.class, null);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(Color.WHITE);
        
        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Teacher Information:"));
        infoPanel.setBackground(new Color(240, 240, 255));
        
        int maxHours = tm.getTeacherMaxHours(teacherName);
        int currentHours = tm.getTeacherCurrentHours(teacherName);
        ArrayList<String> subjects = tm.getTeacherSubjects(teacherName);
        ArrayList<String> classes = tm.getTeacherSpecificClasses(teacherName);
        
        JLabel nameLabel = new JLabel("👨‍🏫 Teacher: " + teacherName);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setForeground(Color.BLACK);
        
        JLabel hoursLabel = new JLabel("📊 Periods: " + currentHours + "/" + maxHours + " periods");
        hoursLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        hoursLabel.setForeground(Color.BLACK);
        if (currentHours > maxHours) {
            hoursLabel.setForeground(Color.RED);
        }
        
        JLabel subjectsLabel = new JLabel("📚 Subjects: " + String.join(", ", subjects));
        subjectsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subjectsLabel.setForeground(Color.BLACK);
        
        JLabel classesLabel = new JLabel("🏫 Classes: " + String.join(", ", classes));
        classesLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        classesLabel.setForeground(Color.BLACK);
        
        infoPanel.add(nameLabel);
        infoPanel.add(hoursLabel);
        infoPanel.add(subjectsLabel);
        infoPanel.add(classesLabel);
        
        JTextArea statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Arial", Font.PLAIN, 14));
        statsArea.setBackground(new Color(255, 255, 240));
        statsArea.setForeground(Color.BLACK);
        statsArea.setText("Subject Periods Statistics:\n" + 
                         "══════════════════\n");
        
        for (String subject : subjectCount.keySet()) {
            statsArea.append("• " + subject + ": " + subjectCount.get(subject) + " periods\n");
        }
        
        if (subjectCount.isEmpty()) {
            statsArea.append("No classes assigned yet\n");
        }
        
        JScrollPane statsScroll = new JScrollPane(statsArea);
        statsScroll.setPreferredSize(new Dimension(300, 150));
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(Color.WHITE);
        southPanel.add(infoPanel, BorderLayout.NORTH);
        southPanel.add(statsScroll, BorderLayout.CENTER);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private int getDayIndex(String day) {
        for (int i = 0; i < cs.days.length; i++) {
            if (cs.days[i].equals(day)) {
                return i;
            }
        }
        return -1;
    }

    private String extractSubject(String classSubject) {
        if (classSubject.contains("-")) {
            return classSubject.split("-")[0].trim();
        }
        return classSubject;
    }
    private boolean requestAdminPassword() {
    JPasswordField passwordField = new JPasswordField(20);
    passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
    passwordField.setEchoChar('*');
    
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    panel.setBackground(Color.WHITE);
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    JLabel label = new JLabel("Enter Administrator Password:");
    label.setFont(new Font("Arial", Font.BOLD, 14));
    label.setForeground(Color.BLACK);
    
    panel.add(label, BorderLayout.NORTH);
    panel.add(passwordField, BorderLayout.CENTER);
    
    int option = JOptionPane.showConfirmDialog(this, panel, 
        "🔐 Administrator Authentication Required", 
        JOptionPane.OK_CANCEL_OPTION, 
        JOptionPane.PLAIN_MESSAGE);
    
    if (option == JOptionPane.OK_OPTION) {
        String password = new String(passwordField.getPassword()).trim();
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password cannot be empty", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return cs.authenticate(password);
    }
    return false;
}

private void addLogoutButton() {
    JButton logoutBtn = new JButton("🚪 Logout");
    logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
    logoutBtn.setBackground(new Color(220, 0, 0));
    logoutBtn.setForeground(Color.WHITE);
    logoutBtn.setPreferredSize(new Dimension(100, 30));
    logoutBtn.addActionListener(e -> {
        cs.logout();
        JOptionPane.showMessageDialog(this, "Logged out successfully", "Logout", JOptionPane.INFORMATION_MESSAGE);
    });

    JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    logoutPanel.setBackground(Color.WHITE);
    logoutPanel.add(logoutBtn);

    // ✅ هذا الحل الأضمن
    Container contentPane = getContentPane();
    if (contentPane instanceof JPanel) {
        ((JPanel) contentPane).add(logoutPanel, BorderLayout.NORTH);
    } else {
        // إذا كان BorderLayout مباشرة
        contentPane.add(logoutPanel, BorderLayout.NORTH);
    }
}
}