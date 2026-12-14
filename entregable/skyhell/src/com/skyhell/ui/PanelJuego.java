package com.skyhell.ui;

import com.skyhell.entities.Fuego;
import com.skyhell.entities.Jugador;
import com.skyhell.items.ObjetoAntifuego;
import com.skyhell.world.Escenario;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class PanelJuego extends JPanel {
    public static final int RESOLUCION_ANCHO = 256;
    public static final int RESOLUCION_ALTO = 224;
    public static final int ANCHO_PASILLO = 6 * Jugador.TAMANO_CELDA_X;

    private static final int ESCALA = 3;
    private Escenario escenario;

    private BufferedImage imgHud;
    private BufferedImage imgFuselajeIzq;
    private BufferedImage imgFuselajeDer;
    private BufferedImage imgPisoPasillo;
    private BufferedImage imgPiloto;

    private BufferedImage imgExtLleno;
    private BufferedImage imgExtEnUso;
    private BufferedImage imgExtVacio;
    private BufferedImage imgEspuma;

    public PanelJuego(Escenario escenario) {
        this.escenario = escenario;
        setPreferredSize(new Dimension(RESOLUCION_ANCHO * ESCALA, RESOLUCION_ALTO * ESCALA));
        setBackground(Color.BLACK);
        setFocusable(true);

        cargarSprites();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                procesarTecla(e.getKeyCode());
            }
        });

        new Timer(60, e -> {
            escenario.actualizarGeneracion();
            repaint();
        }).start();
    }

    private void cargarSprites() {
        imgHud = cargarImagen("/imagenes/HUD LIMPIO.png");
        imgFuselajeIzq = cargarImagen("/imagenes/FUSELAJE IZQUIERDO 1.png");
        imgFuselajeDer = cargarImagen("/imagenes/FUSELAJE DERECHO 1.png");
        imgPisoPasillo = cargarImagen("/imagenes/piso_pasillo.png");
        imgPiloto = cargarImagen("/imagenes/Sprite_Piloto.png");

        imgExtLleno = cargarImagen("/imagenes/Extintor_Lleno.png");
        imgExtEnUso = cargarImagen("/imagenes/Extintor_EnUso.png");
        imgExtVacio = cargarImagen("/imagenes/Extintor_Vacio.png");
        imgEspuma = cargarImagen("/imagenes/Espuma.png");
    }

    private BufferedImage cargarImagen(String ruta) {
        try (InputStream is = getClass().getResourceAsStream(ruta)) {
            if (is != null) {
                return ImageIO.read(is);
            }
        } catch (IOException e) {
            System.err.println("Error al cargar " + ruta + ": " + e.getMessage());
        }
        return null;
    }

    private void procesarTecla(int keyCode) {
        Jugador jugador = escenario.getJugador();

        if (!jugador.getEstaVivo()) {
            if (keyCode == KeyEvent.VK_R) {
                escenario.inicializarNivel();
                repaint();
            }
            return;
        }

        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                jugador.mover(0, -1, escenario);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                jugador.mover(0, 1, escenario);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                jugador.mover(-1, 0, escenario);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                jugador.mover(1, 0, escenario);
                break;
            case KeyEvent.VK_SPACE:
            case KeyEvent.VK_ENTER:
                escenario.intentarApagarConJugador();
                break;
        }

        escenario.verificarInteraccionesJugador();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.scale(ESCALA, ESCALA);

        int altoJugable = RESOLUCION_ALTO - Jugador.OFFSET_Y;

        // 1. Fuselajes y piso
        if (imgFuselajeIzq != null) {
            g2.drawImage(imgFuselajeIzq, 0, Jugador.OFFSET_Y, Jugador.OFFSET_X, altoJugable, null);
        } else {
            g2.setColor(new Color(45, 48, 55));
            g2.fillRect(0, Jugador.OFFSET_Y, Jugador.OFFSET_X, altoJugable);
        }

        if (imgFuselajeDer != null) {
            g2.drawImage(imgFuselajeDer, Jugador.OFFSET_X + ANCHO_PASILLO, Jugador.OFFSET_Y, 50, altoJugable, null);
        } else {
            g2.setColor(new Color(45, 48, 55));
            g2.fillRect(Jugador.OFFSET_X + ANCHO_PASILLO, Jugador.OFFSET_Y, 50, altoJugable);
        }

        if (imgPisoPasillo != null) {
            g2.drawImage(imgPisoPasillo, Jugador.OFFSET_X, Jugador.OFFSET_Y, ANCHO_PASILLO, altoJugable, null);
        } else {
            g2.setColor(new Color(75, 80, 90));
            g2.fillRect(Jugador.OFFSET_X, Jugador.OFFSET_Y, ANCHO_PASILLO, altoJugable);
        }

        // 2. Extintores en el suelo
        for (ObjetoAntifuego ext : escenario.getExtintores()) {
            if (!ext.isRecolectado()) {
                int px = Jugador.OFFSET_X + (ext.getGridX() * Jugador.TAMANO_CELDA_X);
                int py = Jugador.OFFSET_Y + (ext.getGridY() * Jugador.TAMANO_CELDA_Y);
                BufferedImage img = ext.obtenerImagen();
                if (img != null) {
                    g2.drawImage(img, px, py, Jugador.TAMANO_CELDA_X, Jugador.TAMANO_CELDA_Y, null);
                } else {
                    g2.setColor(new Color(220, 45, 45));
                    g2.fillRect(px + 6, py + 6, 14, 20);
                }
            }
        }

        // 3. Fuegos
        for (Fuego f : escenario.getFuegos()) {
            if (f.getActivo()) {
                f.dibujar(g2);
            }
        }

        // 4. Retícula de apuntado frontal
        Jugador j = escenario.getJugador();
        if (j.getEstaVivo() && j.getCargasExtintor() > 0) {
            int aimX = j.getGridX() + j.getUltimaDirX();
            int aimY = j.getGridY() + j.getUltimaDirY();

            if (escenario.esTransitable(aimX, aimY)) {
                int rx = Jugador.OFFSET_X + (aimX * Jugador.TAMANO_CELDA_X);
                int ry = Jugador.OFFSET_Y + (aimY * Jugador.TAMANO_CELDA_Y);
                g2.setColor(new Color(140, 230, 255, 130));
                g2.drawRect(rx + 2, ry + 2, Jugador.TAMANO_CELDA_X - 4, Jugador.TAMANO_CELDA_Y - 4);
            }
        }

        // 5. Piloto + Extintor equipado en la espalda
        if (j.getEstaVivo()) {
            int px = Jugador.OFFSET_X + (j.getGridX() * Jugador.TAMANO_CELDA_X);
            int py = Jugador.OFFSET_Y + (j.getGridY() * Jugador.TAMANO_CELDA_Y);

            BufferedImage extEquipado = null;
            if (j.getCargasExtintor() >= 3) {
                extEquipado = imgExtLleno;
            } else if (j.getCargasExtintor() > 0) {
                extEquipado = imgExtEnUso;
            }

            if (extEquipado != null) {
                g2.drawImage(extEquipado, px + 13, py + 6, 12, 16, null);
            }

            if (imgPiloto != null) {
                g2.drawImage(imgPiloto, px, py, Jugador.TAMANO_CELDA_X, Jugador.TAMANO_CELDA_Y, null);
            } else {
                g2.setColor(new Color(50, 180, 255));
                g2.fillOval(px + 3, py + 6, Jugador.TAMANO_SPRITE, Jugador.TAMANO_SPRITE);
            }
        }

        // 6. Ráfaga de Espuma
        if (escenario.hayEspumaActiva()) {
            int ex = Jugador.OFFSET_X + (escenario.getEspumaX() * Jugador.TAMANO_CELDA_X);
            int ey = Jugador.OFFSET_Y + (escenario.getEspumaY() * Jugador.TAMANO_CELDA_Y);
            if (imgEspuma != null) {
                g2.drawImage(imgEspuma, ex, ey, Jugador.TAMANO_CELDA_X, Jugador.TAMANO_CELDA_Y, null);
            } else {
                g2.setColor(new Color(240, 250, 255, 210));
                g2.fillOval(ex + 3, ey + 5, 20, 22);
            }
        }

        // 7. HUD Superior
        if (imgHud != null) {
            g2.drawImage(imgHud, 0, 0, RESOLUCION_ANCHO, Jugador.OFFSET_Y, null);
        } else {
            g2.setColor(new Color(20, 22, 26));
            g2.fillRect(0, 0, RESOLUCION_ANCHO, Jugador.OFFSET_Y);
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 9));
        g2.drawString("O2:" + (int) j.getSaludOxigeno() + "%", 8, 14);
        g2.drawString("PTS:" + j.getPuntosObtenidos(), 8, 26);
        g2.drawString("EXT:" + j.getCargasExtintor(), 188, 20);

        // 8. Pantalla de Juego Terminado al perder toda la vida
        if (!j.getEstaVivo()) {
            dibujarPantallaFinal(g2, "JUEGO TERMINADO", new Color(255, 75, 75), j.getPuntosObtenidos());
        }
    }

    private void dibujarPantallaFinal(Graphics2D g2, String titulo, Color colorTitulo, int puntos) {
        g2.setColor(new Color(0, 0, 0, 195));
        g2.fillRect(0, 0, RESOLUCION_ANCHO, RESOLUCION_ALTO);

        g2.setColor(new Color(30, 34, 42));
        g2.fillRect(32, 72, 192, 86);
        g2.setColor(colorTitulo);
        g2.drawRect(32, 72, 192, 86);

        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.drawString(titulo, 54, 98);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        g2.drawString("PUNTUACION: " + puntos, 74, 120);

        g2.setColor(new Color(180, 190, 205));
        g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2.drawString("Presiona [R] para reiniciar", 54, 144);
    }
}