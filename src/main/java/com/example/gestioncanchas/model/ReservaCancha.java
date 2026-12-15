package com.example.gestioncanchas.model;

public abstract class ReservaCancha {
    private int id;
    private String codigoReserva;
    private int horasArriendo;
    private String estado;
    private Cliente cliente;

    public ReservaCancha() {
    }

    public ReservaCancha(int id, String codigoReserva, int horasArriendo, String estado, Cliente cliente) {
        this.id = id;
        this.codigoReserva = codigoReserva;
        this.horasArriendo = horasArriendo;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract int calcularTotal();
    public abstract String getTipoCancha();
    public abstract String getDetalleExtra();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigoReserva() { return codigoReserva; }
    public void setCodigoReserva(String codigoReserva) { this.codigoReserva = codigoReserva; }

    public int getHorasArriendo() { return horasArriendo; }
    public void setHorasArriendo(int horasArriendo) { this.horasArriendo = horasArriendo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
