package com.example.gestioncanchas.model;

public class ReservaBaby extends ReservaCancha {
    private boolean incluyeBalonPeto;
    private int cantidadJugadores;

    public ReservaBaby() {
    }

    public ReservaBaby(int id, String codigoReserva, int horasArriendo, String estado, Cliente cliente,
                       boolean incluyeBalonPeto, int cantidadJugadores) {
        super(id, codigoReserva, horasArriendo, estado, cliente);
        this.incluyeBalonPeto = incluyeBalonPeto;
        this.cantidadJugadores = cantidadJugadores;
    }

    @Override
    public int calcularTotal() {
        int total = getHorasArriendo() * 15000;
        if (incluyeBalonPeto) {
            total += 3000;
        }
        return total;
    }

    @Override
    public String getTipoCancha() {
        return "Baby Fútbol";
    }

    @Override
    public String getDetalleExtra() {
        return cantidadJugadores + " jugadores | Balón/Petos: " + (incluyeBalonPeto ? "Sí" : "No");
    }

    public boolean isIncluyeBalonPeto() { return incluyeBalonPeto; }
    public void setIncluyeBalonPeto(boolean incluyeBalonPeto) { this.incluyeBalonPeto = incluyeBalonPeto; }

    public int getCantidadJugadores() { return cantidadJugadores; }
    public void setCantidadJugadores(int cantidadJugadores) { this.cantidadJugadores = cantidadJugadores; }
}