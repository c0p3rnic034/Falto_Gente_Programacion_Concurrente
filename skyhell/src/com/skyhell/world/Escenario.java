package com.skyhell.world;

import com.skyhell.entities.Fuego;
import com.skyhell.entities.Jugador;
import com.skyhell.items.ObjetoAntifuego;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Escenario {
    public static final int COLUMNAS = 6;
    public static final int FILAS = 7;

    private Jugador jugador;
    private List<Fuego> fuegos;
    private List<ObjetoAntifuego> extintores;

    public Escenario() {
        this.fuegos = new ArrayList<>();
        this.extintores = new ArrayList<>();
        this.jugador = new Jugador(2, 5); // Posición inicial (col 2, fila 5)

        // Instanciar entidades iniciales de prueba
        crearFuegoEn(2, 3);
        crearExtintorEn(2, 4);
    }

    public boolean esPosicionValida(int col, int fila) {
        return col >= 0 && col < COLUMNAS && fila >= 0 && fila < FILAS;
    }

    public void crearFuegoEn(int col, int fila) {
        if (esPosicionValida(col, fila)) {
            fuegos.add(new Fuego(col, fila));
        }
    }

    public void crearExtintorEn(int col, int fila) {
        if (esPosicionValida(col, fila)) {
            extintores.add(new ObjetoAntifuego(col, fila));
        }
    }

    // Evalúa interacciones en la casilla actual del jugador tras moverse
    public void verificarInteraccionesJugador() {
        int jX = jugador.getGridX();
        int jY = jugador.getGridY();

        // 1. Verificar recolección de extintor
        for (ObjetoAntifuego ext : extintores) {
            if (!ext.isRecolectado() && ext.getGridX() == jX && ext.getGridY() == jY) {
                ext.alInteractuar(jugador);
            }
        }

        // 2. Verificar daño por fuego
        for (Fuego f : fuegos) {
            if (f.isActivo() && f.getGridX() == jX && f.getGridY() == jY) {
                jugador.recibirDano(25.0);
            }
        }
    }

    // Lógica de extinción al presionar Espacio o Enter
    public boolean apagarFuegoEn(int col, int fila) {
        Iterator<Fuego> iter = fuegos.iterator();
        while (iter.hasNext()) {
            Fuego f = iter.next();
            if (f.isActivo() && f.getGridX() == col && f.getGridY() == fila) {
                f.extinguir();
                iter.remove();
                System.out.println("¡Fuego extinguido en (" + col + ", " + fila + ")!");
                return true;
            }
        }
        return false;
    }

    public void intentarApagarConJugador() {
        if (jugador.getCargasExtintor() > 0) {
            if (apagarFuegoEn(jugador.getGridX(), jugador.getGridY())) {
                jugador.consumirUnaCarga();
            } else {
                System.out.println("No hay fuego en la casilla (" + jugador.getGridX() + ", " + jugador.getGridY() + ").");
            }
        } else {
            System.out.println("¡No tienes cargas de extintor!");
        }
    }

    // Getters
    public Jugador getJugador() {
        return jugador;
    }

    public List<Fuego> getFuegos() {
        return fuegos;
    }

    public List<ObjetoAntifuego> getExtintores() {
        return extintores;
    }
}