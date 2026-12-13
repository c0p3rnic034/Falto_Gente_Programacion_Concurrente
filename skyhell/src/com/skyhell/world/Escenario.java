package com.skyhell.world;

import com.skyhell.entities.Fuego;
import com.skyhell.entities.Jugador;
import com.skyhell.items.ObjetoAntifuego;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Escenario {
    public static final int COLUMNAS = 6;
    public static final int FILAS = 6; // Ajustado a 6 filas visibles (0..5)

    private int anchoGrid;
    private Jugador jugador;
    private List<Fuego> fuegos;
    private List<ObjetoAntifuego> extintores;
    private Random random;

    // Control de aparición progresiva
    private long ultimoSpawnFuego;
    private long ultimoSpawnExtintor;

    // Coordenadas y temporizador para el efecto visual de espuma
    private int espumaX = -1;
    private int espumaY = -1;
    private long espumaExpiraEn = 0;

    public Escenario() {
        this(COLUMNAS);
    }

    public Escenario(int anchoGrid) {
        this.anchoGrid = anchoGrid;
        this.fuegos = new ArrayList<>();
        this.extintores = new ArrayList<>();
        this.random = new Random();
        inicializarNivel();
    }

    public void inicializarNivel() {
        for (Fuego f : fuegos) {
            f.extinguir();
        }
        fuegos.clear();
        extintores.clear();
        espumaExpiraEn = 0;

        int startGridX = 2;
        int startGridY = 5; // Fila inferior visible
        int startPxX = Jugador.OFFSET_X + (startGridX * Jugador.TAMANO_CELDA_X) + (Jugador.TAMANO_CELDA_X / 2);
        int startPxY = Jugador.OFFSET_Y + (startGridY * Jugador.TAMANO_CELDA_Y) + (Jugador.TAMANO_CELDA_Y / 2);

        this.jugador = new Jugador(startGridX, startGridY, startPxX, startPxY, 224);

        crearExtintorEn(2, 4, 3);
        crearFuegoEn(2, 1, 0.25f);

        long ahora = System.currentTimeMillis();
        this.ultimoSpawnFuego = ahora;
        this.ultimoSpawnExtintor = ahora;
    }

    public void actualizarGeneracion() {
        if (!jugador.getEstaVivo()) {
            return;
        }

        long ahora = System.currentTimeMillis();

        // Intervalo de fuegos: empieza cada 4.5s y baja hasta 2.0s según los puntos
        long intervaloFuego = Math.max(2000L, 4500L - (jugador.getPuntosObtenidos() * 15L));
        if (ahora - ultimoSpawnFuego >= intervaloFuego) {
            generarFuegoAleatorio();
            ultimoSpawnFuego = ahora;
        }

        // Intervalo de extintores: cada 6.5s si hay menos de 2 disponibles en el piso
        long intervaloExtintor = 6500L;
        if (ahora - ultimoSpawnExtintor >= intervaloExtintor) {
            if (contarExtintoresActivos() < 2) {
                generarExtintorAleatorio();
            }
            ultimoSpawnExtintor = ahora;
        }
    }

    private int contarExtintoresActivos() {
        int activos = 0;
        for (ObjetoAntifuego ext : extintores) {
            if (!ext.isRecolectado()) {
                activos++;
            }
        }
        return activos;
    }

    private void generarFuegoAleatorio() {
        for (int intento = 0; intento < 15; intento++) {
            int col = random.nextInt(COLUMNAS);
            int fila = random.nextInt(FILAS);
            if (!estaCasillaOcupada(col, fila)) {
                float velocidad = 0.22f + Math.min(0.25f, jugador.getPuntosObtenidos() * 0.001f);
                crearFuegoEn(col, fila, velocidad);
                return;
            }
        }
    }

    private void generarExtintorAleatorio() {
        for (int intento = 0; intento < 15; intento++) {
            int col = random.nextInt(COLUMNAS);
            int fila = random.nextInt(FILAS);
            if (!estaCasillaOcupada(col, fila)) {
                crearExtintorEn(col, fila, 3);
                return;
            }
        }
    }

    private boolean estaCasillaOcupada(int col, int fila) {
        if (jugador.getGridX() == col && jugador.getGridY() == fila) {
            return true;
        }
        for (Fuego f : fuegos) {
            if (f.getActivo() && f.getGridX() == col && Math.round(f.getGridY()) == fila) {
                return true;
            }
        }
        for (ObjetoAntifuego ext : extintores) {
            if (!ext.isRecolectado() && ext.getGridX() == col && ext.getGridY() == fila) {
                return true;
            }
        }
        return false;
    }

    public boolean esTransitable(int x, int y) {
        return x >= 0 && x <= Jugador.MAX_GRID_X && y >= 0 && y <= Jugador.MAX_GRID_Y;
    }

    public void crearFuegoEn(int col, float fila, float velocidad) {
        if (esTransitable(col, Math.round(fila))) {
            Fuego f = new Fuego(col, fila, velocidad);
            fuegos.add(f);
            f.iniciar(jugador);
        }
    }

    public void crearExtintorEn(int col, int fila, int cargas) {
        if (esTransitable(col, fila)) {
            extintores.add(new ObjetoAntifuego(col, fila, cargas));
        }
    }

    public void verificarInteraccionesJugador() {
        if (!jugador.getEstaVivo()) {
            return;
        }

        int jX = jugador.getGridX();
        int jY = jugador.getGridY();

        for (ObjetoAntifuego ext : extintores) {
            if (!ext.isRecolectado() && ext.getGridX() == jX && ext.getGridY() == jY) {
                ext.alInteractuar(jugador);
            }
        }

        for (Fuego f : fuegos) {
            if (f.getActivo() && f.getGridX() == jX && Math.round(f.getGridY()) == jY) {
                jugador.recibirDano(25.0f);
            }
        }
    }

    public void intentarApagarConJugador() {
        if (jugador.getCargasExtintor() <= 0) {
            return;
        }

        int jX = jugador.getGridX();
        int jY = jugador.getGridY();
        int objetivoX = jX + jugador.getUltimaDirX();
        int objetivoY = jY + jugador.getUltimaDirY();

        if (esTransitable(objetivoX, objetivoY)) {
            this.espumaX = objetivoX;
            this.espumaY = objetivoY;
            this.espumaExpiraEn = System.currentTimeMillis() + 260;
        }

        Iterator<Fuego> iter = fuegos.iterator();
        while (iter.hasNext()) {
            Fuego f = iter.next();
            if (!f.getActivo()) continue;

            int fuegoX = f.getGridX();
            int fuegoY = Math.round(f.getGridY());

            boolean enFrente = (fuegoX == objetivoX && fuegoY == objetivoY);
            boolean enMismaCasilla = (fuegoX == jX && fuegoY == jY);

            if (enFrente || enMismaCasilla) {
                if (jugador.usarExtintor(f)) {
                    iter.remove();
                    return;
                }
            }
        }
    }

    public boolean hayEspumaActiva() {
        return System.currentTimeMillis() < espumaExpiraEn && esTransitable(espumaX, espumaY);
    }

    public int getEspumaX() { return espumaX; }
    public int getEspumaY() { return espumaY; }
    public int getAnchoGrid() { return anchoGrid; }
    public void setAnchoGrid(int anchoGrid) { this.anchoGrid = anchoGrid; }
    public Jugador getJugador() { return jugador; }
    public List<Fuego> getFuegos() { return fuegos; }
    public List<ObjetoAntifuego> getExtintores() { return extintores; }
}