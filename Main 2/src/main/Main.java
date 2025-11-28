/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package main;

import javax.swing.SwingUtilities;

/**
 *
 * @author macbook
 */
public class Main {

    /**
     * @param args the command line arguments
     */
 // في الـMain.java أو مباشرة
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        new ScheduleGUI().setVisible(true);
    });
}
}
