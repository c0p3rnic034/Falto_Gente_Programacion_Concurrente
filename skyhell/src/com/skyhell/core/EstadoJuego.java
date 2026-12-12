package com.skyhell.ui;

import com.skyhell.entities.Fuego;
import com.skyhell.entities.Jugador;
import com.skyhell.items.ObjetoAntifuego;
import com.skyhell.world.Escenario;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class PanelJuego extends JPanel {
    public static final int RESOLUCION_ANCHO = 256;
    public static final int RESOLUCION_ALTO = 224;
    public static final int TILE_SIZE = 26;
    public static final int OFFSET_X = 50;
    public static final int OFFSET_Y = 32;
    public static final int ANCHO_PASILLO = 156;
    public static final int ALTO_PASILLO = 182;

    private static final int ESCALA = 3;
    private Escenario escenario;

    public PanelJuego(Escenario escenario) {
        this.escenario = escenario;
        setPreferredSize(new Dimension(RESOLUCION_ANCHO * ESCALA, RESOLUCION_ALTO * ESCALA));
        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                procesarTecla(e.getKeyCode());
            }
        });
    }

    private void procesarTecla(int keyCode) {
        Jugador jugador = escenario.getJugador();
        if (!jugador.isEstaVivo()) return;

        boolean seMovio = false;
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                seMovio = jugador.mover(0, -1);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                seMovio = jugador.mover(0, 1);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                seMovio = jugador.mover(-1, 0);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                seMovio = jugador.mover(1, 0);
                break;
            case KeyEvent.VK_SPACE:
            case KeyEvent.VK_ENTER:
                escenario.intentarApagarConJugador();
                break;
        }

        if (seMovio) {
            escenario.verificarInteraccionesJugador();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.scale(ESCALA, ESCALA);

        // Paredes
        g2.setColor(new Color(45, 48, 55));
        g2.fillRect(0, OFFSET_Y, 50, ALTO_PASILLO);
        g2.fillRect(206, OFFSET_Y, 50, ALTO_PASILLO);

        // Piso del Pasillo (6x7)
        g2.setColor(new Color(75, 80, 90));
        g2.fillRect(OFFSET_X, OFFSET_Y, ANCHO_PASILLO, ALTO_PASILLO);

        // Cuadrícula
        g2.setColor(new Color(62, 66, 75));
        for (int c = 0; c <= Escenario.COLUMNAS; c++) {
            int x = OFFSET_X + (c * TILE_SIZE);
            g2.drawLine(x, OFFSET_Y, x, OFFSET_Y + ALTO_PASILLO);
        }
        for (int f = 0; f <= Escenario.FILAS; f++) {
            int y = OFFSET_Y + (f * TILE_SIZE);
            g2.drawLine(OFFSET_X, y, OFFSET_X + ANCHO_PASILLO, y);
        }

        // Extintores
        for (ObjetoAntifuego ext : escenario.getExtintores()) {
            if (!ext.isRecolectado()) {
                int px = OFFSET_X + (ext.getGridX() * TILE_SIZE);
                int py = OFFSET_Y + (ext.getGridY() * TILE_SIZE);
                g2.setColor(new Color(220, 45, 45));
                g2.fillRect(px + 6, py + 4, 14, 18);
                g2.setColor(Color.LIGHT_GRAY);
                g2.fillRect(px + 9, py + 2, 8, 3);
            }
        }

        // Fuegos
        for (Fuego f : escenario.getFuegos()) {
            if (f.isActivo()) {
                int px = OFFSET_X + (f.getGridX() * TILE_SIZE);
                int py = OFFSET_Y + (f.getGridY() * TILE_SIZE);
                g2.setColor(new Color(255, 110, 20));
                g2.fillOval(px + 3, py + 3, 20, 20);
                g2.setColor(new Color(255, 220, 50));
                g2.fillOval(px + 7, py + 7, 12, 12);
            }
        }

        // Jugador
        Jugador j = escenario.getJugador();
        if (j.isEstaVivo()) {
            int px = OFFSET_X + (j.getGridX() * TILE_SIZE);
            int py = OFFSET_Y + (j.getGridY() * TILE_SIZE);
            g2.setColor(new Color(50, 180, 255));
            g2.fillOval(px + 4, py + 4, 18, 18);
        }

        // HUD
        g2.setColor(new Color(20, 22, 26));
        g2.fillRect(0, 0, RESOLUCION_ANCHO, OFFSET_Y);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 9));
        g2.drawString("O2: " + (int) j.getSaludOxigeno() + "%", 10, 20);
        g2.drawString("EXTINTOR: " + j.getCargasExtintor(), 150, 20);

        if (!j.isEstaVivo()) {
            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRect(0, 0, RESOLUCION_ANCHO, RESOLUCION_ALTO);
            g2.setColor(Color.RED);
            g2.setFont(new Font("Monospaced", Font.BOLD, 18));
            g2.drawString("GAME OVER", 76, 115);
        }
    }
}