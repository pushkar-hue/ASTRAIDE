package com.astra.ide;

import javax.swing.SwingUtilities;
import com.formdev.flatlaf.FlatDarculaLaf; 
import com.astra.ide.ui.MainFrame;

public class AstraIDE {
    public static void main(String[] args) {
        // Set up the modern look and feel
        FlatDarculaLaf.setup(); 

        SwingUtilities.invokeLater(() -> {
            MainFrame ide = new MainFrame();
            ide.setVisible(true);
        });
    }
}