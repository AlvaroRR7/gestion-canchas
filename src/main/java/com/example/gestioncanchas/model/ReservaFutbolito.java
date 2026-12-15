package com.example.gestioncanchas.model;

public class ReservaFutbolito extends ReservaCancha {
    private boolean conIluminacion;
    private String tipoPasto;

    public ReservaFutbolito() {
    }

    public ReservaFutbolito(int id, String codigoReserva, int horasArriendo, String estado, Cliente cliente,
                            boolean conIluminacion, String tipoPasto) {
        super(id, codigoReserva, horasArriendo, estado, cliente);
        this.conIluminacion = conIluminacion;
        this.tipoPasto = tipoPasto;
    }

    @Override
    public int calcularTotal() {
        int total = getHorasArriendo() * 25000;
        if (conIluminacion) {
            total += 5000;
        }
        return total;
    }

    @Override
    public String getTipoCancha() {
        return "Futbolito";
    }

    @Override
    public String getDetalleExtra() {
        return "Pasto: " + tipoPasto + " | Iluminación: " + (conIluminacion ? "Sí" : "No");
    }

    public boolean isConIluminacion() { return conIluminacion; }
    public void setConIluminacion(boolean conIluminacion) { this.conIluminacion = conIluminacion; }

    public String getTipoPasto() { return tipoPasto; }
    public void setTipoPasto(String tipoPasto) { this.tipoPasto = tipoPasto; }
}