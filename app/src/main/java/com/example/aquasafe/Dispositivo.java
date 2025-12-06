package com.example.aquasafe;

import com.google.firebase.database.Exclude;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Dispositivo implements Serializable {

    private String id;
    private String nombre;
    private String ubicacion;
    private double latitud;
    private double longitud;
    private double ph;
    private int turbidez;
    private int conductividad;

    private long ultimaLectura; // timestamp en ms de la última lectura

    private String esp32Nombre; // nombre del esp32 emparejado

    @Exclude
    private transient List<Medicion> historialLocal; // solo en memoria
    private Object historial; // Firebase lo verá como mapa

    public Dispositivo() {
        historialLocal = new ArrayList<>();
    }

    public Dispositivo(String nombre, String ubicacion) {
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.latitud = 0;
        this.longitud = 0;
        this.historialLocal = new ArrayList<>();
        agregarMedicion();
    }

    public Dispositivo(String dispositivoId, String nombre, String ubicacion, int ph, int turbidez, int conductividad) {
        this.id = dispositivoId;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.ph = ph;
        this.turbidez = turbidez;
        this.conductividad = conductividad;
        this.latitud = 0;
        this.longitud = 0;
        this.historialLocal = new ArrayList<>();
        agregarMedicion();
    }

    // Constructor usado por el panel admin
    public Dispositivo(String id,
                       String nombre,
                       String ubicacion,
                       Double ph,
                       Integer turbidez,
                       Integer conductividad,
                       Double latitud,
                       Double longitud) {
        this.id = id;
        this.nombre = nombre;
        this.ubicacion = ubicacion;

        this.ph = (ph != null) ? ph : 0.0;
        this.turbidez = (turbidez != null) ? turbidez : 0;
        this.conductividad = (conductividad != null) ? conductividad : 0;
        this.latitud = (latitud != null) ? latitud : 0.0;
        this.longitud = (longitud != null) ? longitud : 0.0;

        this.historialLocal = new ArrayList<>();
    }

    public void agregarMedicion() {
        if (historialLocal == null) historialLocal = new ArrayList<>();
        historialLocal.add(new Medicion(ph, turbidez, conductividad, System.currentTimeMillis()));
    }

    public String getEsp32Nombre() { return esp32Nombre; }
    public void setEsp32Nombre(String esp32Nombre) { this.esp32Nombre = esp32Nombre; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre != null ? nombre : "-"; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUbicacion() { return ubicacion != null ? ubicacion : "-"; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public Double getPh() { return ph; }
    public void setPh(double ph) { this.ph = ph; }

    public Integer getTurbidez() { return turbidez; }
    public void setTurbidez(int turbidez) { this.turbidez = turbidez; }

    public Integer getConductividad() { return conductividad; }
    public void setConductividad(int conductividad) { this.conductividad = conductividad; }

    public long getUltimaLectura() { return ultimaLectura; }
    public void setUltimaLectura(long ultimaLectura) { this.ultimaLectura = ultimaLectura; }

    public Object getHistorial() { return historial; }
    public void setHistorial(Object historial) { this.historial = historial; }

    @Exclude
    public List<Medicion> getHistorialLocal() { return historialLocal; }
}
