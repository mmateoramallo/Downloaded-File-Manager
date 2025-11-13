/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package test;

import domain.DownloadConfiguration;
import domain.DownloadRule;
import java.io.IOException;

/**
 * Simple helper to print the current configuration to the console.
 */
public class test2 {

    public static void main(String[] args) {
        try {
            DownloadConfiguration configuration = DownloadConfiguration.loadDefault();
            System.out.println("Carpeta de descargas: " + configuration.getDownloadsDirectory().getAbsolutePath());
            for (DownloadRule rule : configuration.getRules()) {
                System.out.println("Regla: " + rule.getName());
                System.out.println("  Destino: " + rule.getDestinationDirectory().getAbsolutePath());
                if (rule.handlesDirectories()) {
                    System.out.println("  Tipo: directorio completo");
                } else {
                    System.out.println("  Extensiones: " + rule.getExtensions());
                }
            }
        } catch (IOException ex) {
            System.out.println("No se pudo cargar la configuración: " + ex.getMessage());
        }
    }
}
