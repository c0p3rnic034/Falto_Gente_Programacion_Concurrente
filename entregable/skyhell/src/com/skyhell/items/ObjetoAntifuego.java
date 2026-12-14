package com.skyhell.items;

import com.skyhell.entities.Jugador;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;

public class ObjetoAntifuego {
    private int gridX;
    private int gridY;
    private int cargasOtorgadas;
    private boolean recolectado;
    private BufferedImage lleno, enuso, vacio;

    public ObjetoAntifuego(int gridX, int gridY, int cargasOtorgadas) {
        this.gridX = gridX;
        this.gridY = gridY;
        this.cargasOtorgadas = Math.max(0, Math.min(cargasOtorgadas, 3));
        this.recolectado = false;
        cargarImagenes();
    }

    public void alInteractuar(Jugador j) {
        if (j != null && !recolectado && cargasOtorgadas > 0 && j.getEstaVivo()) {
            int puntosGanados = calcularPuntos();
            j.recogerExtintor(cargasOtorgadas);
            j.setPuntosObtenidos(j.getPuntosObtenidos() + puntosGanados);
            recolectado = true;
        }
    }

    public int calcularPuntos() {
        return cargasOtorgadas * 10;
    }

    public String EstadoObjeto() {
        if (cargasOtorgadas == 3) {
            return "Extintor lleno.";
        } else if (cargasOtorgadas > 0) {
            return "Extintor en uso.";
        } else {
            return "Extintor vacío.";
        }
    }

    public boolean CargaConsumida() {
        if (cargasOtorgadas > 0) {
            cargasOtorgadas--;
            return true;
        } else {
            return false;
        }
    }

    private void cargarImagenes() {
        try {
            InputStream isLleno = getClass().getResourceAsStream("/imagenes/Extintor_Lleno.png");
            InputStream isEnUso = getClass().getResourceAsStream("/imagenes/Extintor_EnUso.png");
            InputStream isVacio = getClass().getResourceAsStream("/imagenes/Extintor_Vacio.png");

            if (isLleno != null) lleno = ImageIO.read(isLleno);
            if (isEnUso != null) enuso = ImageIO.read(isEnUso);
            if (isVacio != null) vacio = ImageIO.read(isVacio);
        } catch (IOException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    public BufferedImage obtenerImagen() {
        if (EstadoObjeto().equals("Extintor lleno.")) {
            return lleno;
        } else if (EstadoObjeto().equals("Extintor en uso.")) {
            return enuso;
        } else {
            return vacio;
        }
    }

    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public boolean isRecolectado() { return recolectado; }
    public void setGridX(int dx) { gridX = dx; }
    public void setGridY(int dy) { gridY = dy; }
    public void setRecolectado(boolean rec) { this.recolectado = rec; }
}