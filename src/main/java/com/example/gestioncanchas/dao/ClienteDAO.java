package com.example.gestioncanchas.dao;

import com.example.gestioncanchas.database.ConexionBD;
import com.example.gestioncanchas.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    // Guarda un cliente nuevo o actualiza su nombre/teléfono si el RUT ya existe
    public void guardarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        }
    }

    public List<Cliente> listarClientes() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono FROM cliente";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                lista.add(c);
            }
        }
        return lista;
    }
}