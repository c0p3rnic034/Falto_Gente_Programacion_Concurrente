package com.skyhell.entities;

import com.skyhell.world.Escenario;
import com.skyhell.entities.*;
import com.skyhell.items.ObjetoAntifuego;
 
public class Jugador {
    public static final int OFFSET_X = 50;
    public static final int OFFSET_Y = 32;
    public static final int TAMANO_CELDA_X = 26;
    public static final int TAMANO_CELDA_Y = 32;
    public static final int MAX_GRID_X = 5;
    public static final int MAX_GRID_Y = 6;
    public static final int TAMANO_SPRITE = 20;
    private static final int GRAVEDAD = 1;

    private int gridX;
    private int gridY;
    private int cargasExtintor;
    private boolean estaVivo;
    private float saludOxigeno;
    private float estamina;
    private int puntosObtenidos;

    private int jugadorX;
    private int jugadorY;
    private int sueloY;
    private int tamano;
    private int velocidadY;
    private int fuerzaSalto;
    private boolean enElAire;

    public Jugador(int gridX, int gridY, int jugadorX, int jugadorY, int sueloY) {
        this.gridX = Math.max(0, Math.min(gridX, MAX_GRID_X));
        this.gridY = Math.max(0, Math.min(gridY, MAX_GRID_Y));
        this.cargasExtintor = 0;
        this.estaVivo = true;
        this.saludOxigeno = 100.0f;
        this.estamina = 100.0f;
        this.puntosObtenidos = 0;

        this.jugadorX = jugadorX;
        this.jugadorY = jugadorY;
        this.sueloY = sueloY;
        this.tamano = TAMANO_SPRITE;
        this.velocidadY = 0;
        this.fuerzaSalto = -12;
        this.enElAire = false;
    }

    public void mover(int deltaX, int deltaY, Escenario escenario) {
        if (!estaVivo) {
            return;
        }

        int nuevoX = gridX + deltaX;
        int nuevoY = gridY + deltaY;

        if (nuevoX < 0 || nuevoX > MAX_GRID_X || nuevoY < 0 || nuevoY > MAX_GRID_Y) {
            return;
        }

        if (escenario != null && !escenario.esTransitable(nuevoX, nuevoY)) {
            return;
        }

        gridX = nuevoX;
        gridY = nuevoY;
        actualizarPosicionPantalla(escenario);
    }

    public void actualizarPosicionPantalla(Escenario escenario) {
        if (escenario != null) {
            jugadorX = OFFSET_X + (gridX * TAMANO_CELDA_X) + (TAMANO_CELDA_X / 2);
            jugadorY = OFFSET_Y + (gridY * TAMANO_CELDA_Y) + (TAMANO_CELDA_Y / 2);
            return;
        }

        jugadorX = OFFSET_X + (gridX * TAMANO_CELDA_X) + (TAMANO_CELDA_X / 2);
        jugadorY = OFFSET_Y + (gridY * TAMANO_CELDA_Y) + (TAMANO_CELDA_Y / 2);
    }

    public boolean usarExtintor(Fuego fuegoObjetivo) {
        if (!estaVivo || cargasExtintor <= 0 || fuegoObjetivo == null) {
            return false;
        }

        fuegoObjetivo.extinguir();
        cargasExtintor--;
        puntosObtenidos += 10;
        return true;
    }

    public void recogerExtintor(int cargas) {
        if (estaVivo && cargas > 0) {
            cargasExtintor += cargas;
        }
    }

    public void recolectarExtintorEscenario(ObjetoAntifuego extintor) {
        if (!estaVivo || extintor == null || extintor.isRecolectado()) {
            return;
        }

        int cargasRecolectadas = 0;
        while (extintor.CargaConsumida()) {
            cargasRecolectadas++;
        }

        if (cargasRecolectadas > 0) {
            extintor.setRecolectado(true);
            recogerExtintor(cargasRecolectadas);
        }
    }

    public void recibirDano(float cantidad) {
        if (!estaVivo || cantidad <= 0.0f) {
            return;
        }

        saludOxigeno -= cantidad;
        if (saludOxigeno <= 0.0f) {
            saludOxigeno = 0.0f;
            estaVivo = false;
        }
    }

    public void moverY() {
        if (!estaVivo) {
            return;
        }
        velocidadY += GRAVEDAD;
        jugadorY += velocidadY;

        if (jugadorY >= sueloY) {
            jugadorY = sueloY;
            velocidadY = 0;
            enElAire = false;
        }
    }

    public void saltar() {
        if (!estaVivo || enElAire) {
            return;
        }
        velocidadY = fuerzaSalto;
        enElAire = true;
    }

    public void moverDe() {
        if (!estaVivo) {
            return;
        }
        jugadorX += 3;
        if (jugadorX >= 256 - tamano) {
            jugadorX = tamano;
        }
    }

    public void moverIz() {
        if (!estaVivo) {
            return;
        }
        jugadorX -= 3;
        if (jugadorX < 0) {
            jugadorX = 0;
        }
    }

    public int getGridX() { return gridX; }
    public void setGridX(int x) {
        this.gridX = Math.max(0, Math.min(x, MAX_GRID_X));
    }

    public int getGridY() { return gridY; }
    public void setGridY(int y) {
        this.gridY = Math.max(0, Math.min(y, MAX_GRID_Y));
    }

    public int getCargasExtintor() { return cargasExtintor; }
    public void setCargasExtintor(int c) { this.cargasExtintor = Math.max(0, c); }

    public boolean getEstaVivo() { return estaVivo; }
    public void setEstaVivo(boolean estaVivo) { this.estaVivo = estaVivo; }

    public float getSaludOxigeno() { return saludOxigeno; }
    public void setSaludOxigeno(float saludOxigeno) { this.saludOxigeno = Math.max(0.0f, saludOxigeno); }

    public float getEstamina() { return estamina; }
    public void setEstamina(float estamina) { this.estamina = Math.max(0.0f, estamina); }

    public int getPuntosObtenidos() { return puntosObtenidos; }
    public void setPuntosObtenidos(int puntosObtenidos) { this.puntosObtenidos = Math.max(0, puntosObtenidos); }

    public int getJugadorX() { return jugadorX; }
    public void setJugadorX(int jugadorX) { this.jugadorX = jugadorX; }

    public int getJugadorY() { return jugadorY; }
    public void setJugadorY(int jugadorY) { this.jugadorY = jugadorY; }

    public int getTamano() { return tamano; }
    public void setTamano(int t) { this.tamano = t; }

    public int getVelocidadY() { return velocidadY; }
    public void setVelocidadY(int velocidadY) { this.velocidadY = velocidadY; }

    public int getGRAVEDAD() { return GRAVEDAD; }

    public int getFuerza_Salto() { return fuerzaSalto; }
    public void setFuerza_Salto(int f) { this.fuerzaSalto = f; }

    public boolean isEnElAire() { return enElAire; }
    public void setEnElAire(boolean enElAire) { this.enElAire = enElAire; }
}