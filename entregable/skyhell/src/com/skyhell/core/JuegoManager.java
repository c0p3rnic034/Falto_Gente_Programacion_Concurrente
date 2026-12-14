package com.skyhell.core;

import com.skyhell.entities.Fuego;
import com.skyhell.entities.Jugador;
import com.skyhell.world.Escenario;

public class JuegoManager {

    private int distanciaRecorrida;
    private int puntosPorFuego;
    private int puntuacionTotal;
    private EstadoJuego estado;

    private Jugador jugador;
    private Fuego fuegoPerseguidor;
    private Escenario escenario;

    public JuegoManager() {
        this.escenario = new Escenario(5);
        this.jugador = escenario.getJugador();
        this.fuegoPerseguidor = new Fuego(2, -2.0f, 0.10f);
        this.distanciaRecorrida = 0;
        this.puntosPorFuego = 0;
        this.puntuacionTotal = 0;
        this.estado = EstadoJuego.JUGANDO;
    }

    public void actualizar() {
        verificarEstado();
    }

    public void accionarExtintorFrontal() {
        if (escenario != null) {
            escenario.intentarApagarConJugador();
        }
    }

    public void sumarPuntosExtincion() {
        this.puntosPorFuego += 10;
        this.puntuacionTotal += 10;
    }

    public void verificarEstado() {
        if (jugador != null && !jugador.getEstaVivo()) {
            this.estado = EstadoJuego.GAME_OVER;
        }
    }

    public int obtenerPuntuacionTotal() {
        if (jugador != null) {
            return jugador.getPuntosObtenidos();
        }
        return puntuacionTotal;
    }

    public Jugador getJugador() { return jugador; }
    public Escenario getEscenario() { return escenario; }
    public EstadoJuego getEstado() { return estado; }
    public int getDistanciaRecorrida() { return distanciaRecorrida; }
    public int getPuntosPorFuego() { return puntosPorFuego; }
    public void setJugador(Jugador j) { jugador = j; }
    public void setEscenario(Escenario e) { escenario = e; }
    public void setEstado(EstadoJuego st) { estado = st; }
    public void setDistanciaRecorrida(int d) { distanciaRecorrida = d; }
    public void setPuntosPorFuego(int p) { puntosPorFuego = p; }
}