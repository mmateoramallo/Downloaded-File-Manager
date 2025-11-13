/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package test;

import domain.Admin;
import domain.DownloadConfiguration;
import java.io.IOException;

/**
 *
 * @author mateo
 */
public class Test {

    public static void main(String[] args) {
        try {
            DownloadConfiguration configuration = DownloadConfiguration.loadDefault();
            int moved = Admin.organizeDownloads(configuration);
            System.out.println("Se movieron " + moved + " archivos desde " + configuration.getDownloadsDirectory());
        } catch (IOException ex) {
            System.out.println("No se pudo cargar la configuración: " + ex.getMessage());
        }
    }
}
