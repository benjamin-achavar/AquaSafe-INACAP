package com.example.aquasafe;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Medicion implements Serializable {
    private double ph;
    private int turbidez;
    private int conductividad;
    private long timestamp;

    public Medicion() {}

    public Medicion(double ph, int turbidez, int conductividad, long timestamp) {
        this.ph = ph;
        this.turbidez = turbidez;
        this.conductividad = conductividad;
        this.timestamp = timestamp;
    }

    public double getPh() { return ph; }
    public int getTurbidez() { return turbidez; }
    public int getConductividad() { return conductividad; }
    public long getTimestamp() { return timestamp; }

    public String getFechaFormateada() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}
