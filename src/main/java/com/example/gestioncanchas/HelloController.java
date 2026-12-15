package com.example.gestioncanchas;

import com.example.gestioncanchas.dao.ReservaDAO;
import com.example.gestioncanchas.model.Cliente;
import com.example.gestioncanchas.model.ReservaBaby;
import com.example.gestioncanchas.model.ReservaCancha;
import com.example.gestioncanchas.model.ReservaFutbolito;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

public class HelloController {

    @FXML private TextField txtCodigo, txtRut, txtNombre, txtTelefono, txtHoras;
    @FXML private ComboBox<String> cmbTipoCancha, cmbEstado;
    @FXML private VBox boxFutbolito, boxBaby;
    @FXML private TextField txtTipoPasto, txtJugadores;
    @FXML private CheckBox chkIluminacion, chkBalonPeto;

    @FXML private TableView<ReservaCancha> tablaReservas;
    @FXML private TableColumn<ReservaCancha, String> colCodigo, colTipo, colCliente, colDetalle, colEstado;
    @FXML private TableColumn<ReservaCancha, Integer> colHoras, colTotal;

    private final ReservaDAO reservaDAO = new ReservaDAO();

    @FXML
    public void initialize() {
        cmbTipoCancha.setItems(FXCollections.observableArrayList("Futbolito", "Baby Fútbol"));
        cmbTipoCancha.setValue("Futbolito");

        cmbEstado.setItems(FXCollections.observableArrayList("Confirmada", "Pagada", "Cancelada"));
        cmbEstado.setValue("Confirmada");

        // Enlace de columnas usando polimorfismo de ReservaCancha
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoReserva()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoCancha()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().getNombre()));
        colHoras.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getHorasArriendo()).asObject());
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDetalleExtra()));
        colTotal.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().calcularTotal()).asObject());
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));

        // Al hacer clic en una fila, carga sus horas y estado para editar fácil
        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, vieja, nueva) -> {
            if (nueva != null) {
                txtHoras.setText(String.valueOf(nueva.getHorasArriendo()));
                cmbEstado.setValue(nueva.getEstado());
            }
        });

        cargarTabla();
    }

    @FXML
    public void onCambiarTipoCancha() {
        boolean esFutbolito = "Futbolito".equals(cmbTipoCancha.getValue());
        boxFutbolito.setVisible(esFutbolito);
        boxFutbolito.setManaged(esFutbolito);
        boxBaby.setVisible(!esFutbolito);
        boxBaby.setManaged(!esFutbolito);
    }

    @FXML
    public void onGuardarReserva() {
        try {
            String codigo = txtCodigo.getText().trim();
            String rut = txtRut.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String horasTexto = txtHoras.getText().trim();

            // 1. Campos obligatorios
            if (codigo.isEmpty() || rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || horasTexto.isEmpty()) {
                mostrarAlerta("Datos incompletos", "Todos los campos obligatorios deben estar completos.");
                return;
            }

            // 2. Validar código (letras, números y guion, máximo 20 caracteres)
            if (!codigo.matches("^[a-zA-Z0-9-]{1,20}$")) {
                mostrarAlerta("Código inválido", "El código solo puede tener letras, números y guiones (máx. 20 caracteres).");
                return;
            }

            // 3. Validar RUT chileno (ej: 12.345.678-9 o 12345678-K, máx. 12 caracteres)
            if (rut.length() > 12 || !rut.matches("^[0-9]{1,2}(\\.[0-9]{3}){2}-[0-9kK]$|^[0-9]{7,8}-[0-9kK]$")) {
                mostrarAlerta("RUT inválido", "Ingresa un RUT válido (ej: 12.345.678-9 o 12345678-9).");
                return;
            }

            // 4. Validar nombre (solo letras y espacios, sin números ni símbolos)
            if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{2,60}$")) {
                mostrarAlerta("Nombre inválido", "El nombre del cliente solo debe contener letras y espacios.");
                return;
            }

            // 5. Validar teléfono (solo números, opcional + al inicio, entre 8 y 12 dígitos)
            if (!telefono.matches("^\\+?[0-9]{8,12}$")) {
                mostrarAlerta("Teléfono inválido", "El teléfono debe contener solo números (entre 8 y 12 dígitos).");
                return;
            }

            // 6. Validar horas
            int horas = Integer.parseInt(horasTexto);
            if (horas <= 0 || horas > 12) {
                mostrarAlerta("Horas inválidas", "Las horas de arriendo deben estar entre 1 y 12.");
                return;
            }

            Cliente cliente = new Cliente(rut, nombre, telefono);
            ReservaCancha nuevaReserva;

            if ("Futbolito".equals(cmbTipoCancha.getValue())) {
                String pasto = txtTipoPasto.getText().trim().isEmpty() ? "Sintético" : txtTipoPasto.getText().trim();

                // 7. Validar tipo de pasto (solo letras y espacios, sin números)
                if (!pasto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{3,30}$")) {
                    mostrarAlerta("Tipo de pasto inválido", "El tipo de pasto solo debe contener letras (ej: Sintético, Natural).");
                    return;
                }

                nuevaReserva = new ReservaFutbolito(0, codigo, horas, "Confirmada", cliente, chkIluminacion.isSelected(), pasto);
            } else {
                int jugadores = txtJugadores.getText().trim().isEmpty() ? 10 : Integer.parseInt(txtJugadores.getText().trim());
                if (jugadores < 6 || jugadores > 14) {
                    mostrarAlerta("Jugadores inválidos", "Para Baby Fútbol la cantidad de jugadores debe estar entre 6 y 14.");
                    return;
                }
                nuevaReserva = new ReservaBaby(0, codigo, horas, "Confirmada", cliente, chkBalonPeto.isSelected(), jugadores);
            }

            reservaDAO.registrarReserva(nuevaReserva);
            limpiarFormulario();
            cargarTabla();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Horas y cantidad de jugadores deben ser números enteros.");
        } catch (SQLException e) {
            mostrarAlerta("Error de Base de Datos", traducirErrorSQL(e));
        }
    }

    @FXML
    public void onActualizarReserva() {
        ReservaCancha seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Sin selección", "Selecciona una reserva de la tabla para actualizar.");
            return;
        }
        try {
            int nuevasHoras = Integer.parseInt(txtHoras.getText().trim());
            if (nuevasHoras <= 0 || nuevasHoras > 12) {
                mostrarAlerta("Horas inválidas", "Las horas de arriendo deben estar entre 1 y 12.");
                return;
            }
            reservaDAO.actualizarReserva(seleccionada.getId(), nuevasHoras, cmbEstado.getValue());
            cargarTabla();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Las horas ingresadas deben ser un número entero.");
        } catch (SQLException e) {
            mostrarAlerta("Error al actualizar", traducirErrorSQL(e));
        }
    }

    @FXML
    public void onEliminarReserva() {
        ReservaCancha seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Sin selección", "Selecciona una reserva de la tabla para eliminar.");
            return;
        }
        try {
            reservaDAO.eliminarReserva(seleccionada.getId());
            cargarTabla();
        } catch (SQLException e) {
            mostrarAlerta("Error al eliminar", traducirErrorSQL(e));
        }
    }

    private void cargarTabla() {
        try {
            tablaReservas.setItems(FXCollections.observableArrayList(reservaDAO.listarReservas()));
        } catch (SQLException e) {
            mostrarAlerta("Error al cargar datos", traducirErrorSQL(e));
        }
    }

    private void limpiarFormulario() {
        txtCodigo.clear();
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtHoras.clear();
        txtTipoPasto.clear();
        txtJugadores.clear();
        chkIluminacion.setSelected(false);
        chkBalonPeto.setSelected(false);
    }

    private String traducirErrorSQL(SQLException e) {
        String msg = e.getMessage().toLowerCase();
        if (msg.contains("duplicate entry")) {
            return "Ya existe una reserva registrada con ese código.";
        }
        if (msg.contains("data too long")) {
            return "Uno de los textos ingresados supera el largo máximo permitido.";
        }
        if (msg.contains("communications link failure") || msg.contains("connection refused")) {
            return "No hay conexión con la base de datos. Verifica que MySQL esté iniciado en XAMPP.";
        }
        return "Ocurrió un problema al comunicarse con la base de datos.";
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}