package com.skyhell.entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Fuego implements Runnable {

    // Atributos con 'volatile' para garantizar visibilidad segura entre hilos (Hilo Fuego vs Hilo Gráfico)
    private volatile int gridX;
    private volatile float gridY;
    private volatile float velocidadAvance;
    private volatile boolean activo;

    private final int puntosPenalizacion = 10;
    private BufferedImage imagenFuego;
    private Jugador objetivo;
    private Thread hiloFuego;

    public Fuego(int gridX, float startY, float velocidadAvance) {
        this.gridX = Math.max(0, Math.min(gridX, Jugador.MAX_GRID_X));
        this.gridY = Math.max(0, Math.min(startY, Jugador.MAX_GRID_Y));
        this.velocidadAvance = velocidadAvance;
        this.activo = true;

        cargarImagen();
        reproducirSonidoAparicion();
    }

    // --- Concurrencia: Control del Hilo ---

    public synchronized void iniciar(Jugador jugador) {
        this.objetivo = jugador;
        if (hiloFuego == null || !hiloFuego.isAlive()) {
            activo = true;
            hiloFuego = new Thread(this, "Hilo-Fuego");
            hiloFuego.setDaemon(true); // Se cierra automáticamente al cerrar la ventana del juego
            hiloFuego.start();
        }
    }

    @Override
    public void run() {
        while (activo) {
            try {
                if (objetivo != null && objetivo.getEstaVivo()) {
                    perseguirJugador(objetivo);
                    verificarColision(objetivo);
                } else {
                    avanzar();
                }

                // Controla la velocidad del ciclo (500 ms = movimiento constante pero esquivable)
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    // --- Carga de Recursos (Imagen y Sonido Concurrente) ---

    private void cargarImagen() {
        try (InputStream is = getClass().getResourceAsStream("/imagenes/Fuego.png")) {
            if (is != null) {
                imagenFuego = ImageIO.read(is);
            } else {
                System.err.println("No se encontró /imagenes/Fuego.png");
            }
        } catch (IOException e) {
            System.err.println("Error al cargar imagen de fuego: " + e.getMessage());
        }
    }

    public void reproducirSonidoAparicion() {
        // Se ejecuta en un hilo independiente para no pausar el juego al cargar el audio
        Thread hiloSonido = new Thread(() -> {
            try (InputStream audioSrc = getClass().getResourceAsStream("/sonidos/fuego.wav")) {
                if (audioSrc == null) {
                    System.err.println("No se encontró /sonidos/fuego.wav");
                    return;
                }
                InputStream bufferedIn = new BufferedInputStream(audioSrc);
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.start();
            } catch (Exception e) {
                System.err.println("Error al reproducir sonido de fuego: " + e.getMessage());
            }
        }, "Hilo-Sonido-Fuego");
        hiloSonido.setDaemon(true);
        hiloSonido.start();
    }

    // --- Lógica de Movimiento y Colisión ---

    public synchronized void avanzar() {
        if (!activo) return;
        gridY -= velocidadAvance;
        if (gridY < 0) {
            gridY = 0;
        }
    }

    private synchronized void perseguirJugador(Jugador jugador) {
        // Acercamiento vertical hacia el jugador
        if (gridY > jugador.getGridY()) {
            gridY -= velocidadAvance;
        } else if (gridY < jugador.getGridY()) {
            gridY += velocidadAvance;
        }

        // Acercamiento horizontal (40% de probabilidad por ciclo para que "casi" lo siga)
        if (Math.random() < 0.40) {
            if (gridX < jugador.getGridX()) {
                gridX++;
            } else if (gridX > jugador.getGridX()) {
                gridX--;
            }
        }

        // Limitar siempre al área jugable del avión
        gridX = Math.max(0, Math.min(gridX, Jugador.MAX_GRID_X));
        gridY = Math.max(0, Math.min(gridY, Jugador.MAX_GRID_Y));
    }

    private synchronized void verificarColision(Jugador jugador) {
        if (this.gridX == jugador.getGridX() && Math.round(this.gridY) == jugador.getGridY()) {
            int puntosActuales = jugador.getPuntosObtenidos();
            jugador.setPuntosObtenidos(puntosActuales - puntosPenalizacion);
            System.out.println("¡Fuego tocó al jugador! Puntos: " + jugador.getPuntosObtenidos());
        }
    }

    public synchronized void extinguir() {
        this.activo = false;
        if (hiloFuego != null) {
            hiloFuego.interrupt();
        }
    }

    public boolean alcanzoAJugador(int jugadorY) {
        return activo && Math.round(gridY) == jugadorY;
    }

    // --- Dibujado (Llamado desde paintComponent en tu JPanel) ---

    public void dibujar(Graphics g) {
        if (!activo || imagenFuego == null) return;

        int posX = Jugador.OFFSET_X + (gridX * Jugador.TAMANO_CELDA_X);
        int posY = Jugador.OFFSET_Y + Math.round(gridY * Jugador.TAMANO_CELDA_Y);

        g.drawImage(imagenFuego, posX, posY, Jugador.TAMANO_CELDA_X, Jugador.TAMANO_CELDA_Y, null);
    }

    // --- Getters y Setters ---

    public int getGridX() { return gridX; }
    public float getGridY() { return gridY; }
    public boolean getActivo() { return activo; }
    public float getVelocidadAvance() { return velocidadAvance; }
    public synchronized void setVelocidadAvance(float velocidadAvance) { this.velocidadAvance = velocidadAvance; }
    public synchronized void setActivo(boolean a) { this.activo = a; }
    public synchronized void setGridX(int x) { this.gridX = Math.max(0, Math.min(x, Jugador.MAX_GRID_X)); }
    public synchronized void setGridY(int y) { this.gridY = Math.max(0, Math.min(y, Jugador.MAX_GRID_Y)); }
}