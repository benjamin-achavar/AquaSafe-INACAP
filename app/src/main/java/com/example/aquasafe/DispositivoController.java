package com.example.aquasafe;

import java.util.ArrayList;
import java.util.List;

public class DispositivoController {
    private List<Dispositivo> listaDispositivos;

    public DispositivoController() {
        this.listaDispositivos = new ArrayList<>();
        // Inicializa algunos dispositivos por defecto
        listaDispositivos.add(new Dispositivo("AquaSensor 1", "Parque Quinta Normal, Santiago, Chile"));
        listaDispositivos.add(new Dispositivo("AquaSensor 2", "Cerro San Cristóbal, Santiago, Chile"));
        listaDispositivos.add(new Dispositivo("AquaSensor 3", "Parque O'Higgins, Santiago, Chile"));
    }

    public List<Dispositivo> obtenerDispositivos() {
        return listaDispositivos;
    }

    public void agregarDispositivo(Dispositivo dispositivo) {
        listaDispositivos.add(dispositivo);
    }

    public void actualizarDispositivo(int index, String nuevoNombre, String nuevaUbicacion) {
        Dispositivo dispositivo = listaDispositivos.get(index);
        dispositivo.setNombre(nuevoNombre);
        dispositivo.setUbicacion(nuevaUbicacion);
    }


}

