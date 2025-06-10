package com.example.aquasafe;

import java.io.Serializable;
import java.util.Random;

public class Dispositivo implements Serializable {
    private String id; // Campo de ID único para Firebase
    private String nombre;
    private String ubicacion;
    private double ph;
    private int turbidez; // en NTU
    private int conductividad; // en µS/cm

    // Constructor vacío requerido para Firebase
    public Dispositivo() {
    }

    // Constructor para inicializar el dispositivo
    public Dispositivo(String nombre, String ubicacion) {
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        generarMedicionesAleatorias();
    }

    // Método para generar mediciones aleatorias
    public void generarMedicionesAleatorias() {
        Random random = new Random();

        // 50% de probabilidad de valores normales
        if (random.nextBoolean()) {
            // Valores normales
            this.ph = 6 + random.nextDouble() * 2; // pH entre 6 y 8
            this.turbidez = random.nextInt(6); // Turbidez entre 0 y 5 NTU
            this.conductividad = 200 + random.nextInt(201); // Conductividad entre 200 y 400 µS/cm
        } else {
            // Valores fuera de rango
            this.ph = 5 + random.nextDouble() * 4; // pH entre 5 y 9 (fuera de rango normal)
            this.turbidez = 5 + random.nextInt(46); // Turbidez entre 5 y 50 NTU
            this.conductividad = 50 + random.nextInt(501); // Conductividad entre 50 y 550 µS/cm
        }
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public double getPh() {
        return ph;
    }

    public int getTurbidez() {
        return turbidez;
    }

    public int getConductividad() {
        return conductividad;
    }
}


