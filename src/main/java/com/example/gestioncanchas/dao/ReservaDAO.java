package com.example.gestioncanchas.dao;

import com.example.gestioncanchas.database.ConexionBD;
import com.example.gestioncanchas.model.Cliente;
import com.example.gestioncanchas.model.ReservaBaby;
import com.example.gestioncanchas.model.ReservaCancha;
import com.example.gestioncanchas.model.ReservaFutbolito;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    // 1. CREAR (INSERT en reserva_cancha y luego en cancha_futbolito o cancha_baby)
    public void registrarReserva(ReservaCancha reserva) throws SQLException {
        // Primero aseguramos que el cliente exista en la tabla cliente
        clienteDAO.guardarCliente(reserva.getCliente());

        // Determinamos tipo_id según tu tabla tipo_cancha: 1 = Futbolito, 2 = Baby Fútbol
        int tipoId = (reserva instanceof ReservaFutbolito) ? 1 : 2;

        String sqlPadre = "INSERT INTO reserva_cancha (codigo_reserva, horas_arriendo, estado, cliente_rut, tipo_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlPadre, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, reserva.getCodigoReserva());
            ps.setInt(2, reserva.getHorasArriendo());
            ps.setString(3, reserva.getEstado());
            ps.setString(4, reserva.getCliente().getRut());
            ps.setInt(5, tipoId);
            ps.executeUpdate();

            // Obtenemos el id autoincremental generado en reserva_cancha
            int idGenerado = 0;
            try (ResultSet rsKeys = ps.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    idGenerado = rsKeys.getInt(1);
                    reserva.setId(idGenerado);
                }
            }

            // Insertamos en la tabla hija correspondiente usando el mismo id
            if (reserva instanceof ReservaFutbolito futbolito) {
                String sqlHija = "INSERT INTO cancha_futbolito (reserva_id, con_iluminacion, tipo_pasto) VALUES (?, ?, ?)";
                try (PreparedStatement psHija = conn.prepareStatement(sqlHija)) {
                    psHija.setInt(1, idGenerado);
                    psHija.setBoolean(2, futbolito.isConIluminacion());
                    psHija.setString(3, futbolito.getTipoPasto());
                    psHija.executeUpdate();
                }
            } else if (reserva instanceof ReservaBaby baby) {
                String sqlHija = "INSERT INTO cancha_baby (reserva_id, incluye_balon_peto, cantidad_jugadores) VALUES (?, ?, ?)";
                try (PreparedStatement psHija = conn.prepareStatement(sqlHija)) {
                    psHija.setInt(1, idGenerado);
                    psHija.setBoolean(2, baby.isIncluyeBalonPeto());
                    psHija.setInt(3, baby.getCantidadJugadores());
                    psHija.executeUpdate();
                }
            }
        }
    }

    // 2. LEER (SELECT con LEFT JOIN para reconstruir objetos ReservaFutbolito y ReservaBaby)
    public List<ReservaCancha> listarReservas() throws SQLException {
        List<ReservaCancha> lista = new ArrayList<>();

        String sql = "SELECT r.id, r.codigo_reserva, r.horas_arriendo, r.estado, r.tipo_id, " +
                "c.rut, c.nombre, c.telefono, " +
                "cf.con_iluminacion, cf.tipo_pasto, " +
                "cb.incluye_balon_peto, cb.cantidad_jugadores " +
                "FROM reserva_cancha r " +
                "INNER JOIN cliente c ON r.cliente_rut = c.rut " +
                "LEFT JOIN cancha_futbolito cf ON r.id = cf.reserva_id " +
                "LEFT JOIN cancha_baby cb ON r.id = cb.reserva_id " +
                "ORDER BY r.id DESC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );

                int tipoId = rs.getInt("tipo_id");
                ReservaCancha reserva;

                if (tipoId == 1) { // Futbolito
                    reserva = new ReservaFutbolito(
                            rs.getInt("id"),
                            rs.getString("codigo_reserva"),
                            rs.getInt("horas_arriendo"),
                            rs.getString("estado"),
                            cliente,
                            rs.getBoolean("con_iluminacion"),
                            rs.getString("tipo_pasto")
                    );
                } else { // Baby Fútbol (tipo_id == 2)
                    reserva = new ReservaBaby(
                            rs.getInt("id"),
                            rs.getString("codigo_reserva"),
                            rs.getInt("horas_arriendo"),
                            rs.getString("estado"),
                            cliente,
                            rs.getBoolean("incluye_balon_peto"),
                            rs.getInt("cantidad_jugadores")
                    );
                }
                lista.add(reserva);
            }
        }
        return lista;
    }

    // 3. ACTUALIZAR (UPDATE estado y horas)
    public void actualizarReserva(int id, int nuevasHoras, String nuevoEstado) throws SQLException {
        String sql = "UPDATE reserva_cancha SET horas_arriendo = ?, estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nuevasHoras);
            ps.setString(2, nuevoEstado);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    // 4. ELIMINAR (DELETE en hija y luego en reserva_cancha)
    public void eliminarReserva(int id) throws SQLException {
        String sqlDelFutbolito = "DELETE FROM cancha_futbolito WHERE reserva_id = ?";
        String sqlDelBaby = "DELETE FROM cancha_baby WHERE reserva_id = ?";
        String sqlDelPadre = "DELETE FROM reserva_cancha WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps1 = conn.prepareStatement(sqlDelFutbolito)) {
                ps1.setInt(1, id);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(sqlDelBaby)) {
                ps2.setInt(1, id);
                ps2.executeUpdate();
            }
            try (PreparedStatement ps3 = conn.prepareStatement(sqlDelPadre)) {
                ps3.setInt(1, id);
                ps3.executeUpdate();
            }
        }
    }
}
