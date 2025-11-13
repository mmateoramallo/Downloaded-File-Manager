/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package test;

import static domain.StartupFile.cleanFile;
import static domain.StartupFile.defaultStartupFile;
import java.io.File;
import java.io.FileNotFoundException;
import javax.swing.JOptionPane;


/**
 *
 * @author mateo
 */
public class TestStartup {
    public static void main(String[] args) {
        File file = defaultStartupFile();
        try {
            cleanFile(file);
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(null, "Error "+ex.getMessage());
        }
    }
}
