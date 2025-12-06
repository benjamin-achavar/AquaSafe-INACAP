package com.example.aquasafe;

public class Cliente {

    private String uid;
    private String nombre;
    private String email;
    private String fechaAsociacion;
    private int cantidadDispositivos;
    private int facturacionMensual; // en CLP
    private boolean pagado;

    public Cliente() {
        // Constructor vacío requerido por Firebase si hicieras mapping directo
    }

    public Cliente(String uid, String email, String fechaAsociacion) {
        this.uid = uid;
        this.email = email;
        this.fechaAsociacion = fechaAsociacion;
        this.nombre = email; // Por ahora usamos el email como nombre
        this.cantidadDispositivos = 0;
        this.facturacionMensual = 0;
        this.pagado = false;
    }

    public String getUid() {
        return uid;
    }

    public String getNombre() {
        return nombre != null ? nombre : email;
    }

    public String getEmail() {
        return email;
    }

    public String getFechaAsociacion() {
        return fechaAsociacion;
    }

    public int getCantidadDispositivos() {
        return cantidadDispositivos;
    }

    public void setCantidadDispositivos(int cantidadDispositivos) {
        this.cantidadDispositivos = cantidadDispositivos;
    }

    public int getFacturacionMensual() {
        return facturacionMensual;
    }

    public void setFacturacionMensual(int facturacionMensual) {
        this.facturacionMensual = facturacionMensual;
    }

    public boolean isPagado() {
        return pagado;
    }

    public void setPagado(boolean pagado) {
        this.pagado = pagado;
    }
}
