package com.skyhell;

import com.skyhell.ui.PanelJuego;
import com.skyhell.world.Escenario;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Escenario escenario = new Escenario();
            PanelJuego panel = new PanelJuego(escenario);

            JFrame ventana = new JFrame("SkyHell");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setResizable(false);
            ventana.add(panel);
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);

            panel.requestFocusInWindow();
        });
    }
}