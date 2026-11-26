
package co.edu.upn.arena.controlador;

import co.edu.upn.arena.modelo.Equipo;
import co.edu.upn.arena.modelo.Jugador;
import co.edu.upn.arena.modelo.dao.EquipoDAO;
import co.edu.upn.arena.modelo.dao.JugadorDAO;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class ControladorEquipos {

    @FXML
    private TextField txtNombreEquipo;

    @FXML
    private TableView<Equipo> tablaEquipos;

    @FXML
    private TableColumn<Equipo, String> colNombre;

    @FXML
    private ListView<Jugador> listaIntegrantes;

    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final JugadorDAO jugadorDAO = new JugadorDAO();

    private Equipo equipoSeleccionado;

    @FXML
    public void initialize() {

        colNombre.setCellValueFactory(
            new PropertyValueFactory<>("nombre")
        );

        tablaEquipos.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, anterior, actual) -> {

                equipoSeleccionado = actual;
                cargarIntegrantes();
            });

        cargarEquipos();
    }

    private void cargarEquipos() {

        tablaEquipos.setItems(
            FXCollections.observableArrayList(equipoDAO.listar())
        );

        listaIntegrantes.getItems().clear();
    }

    @FXML
    private void registrarEquipo() {

        String nombre = txtNombreEquipo.getText().trim();

        if (nombre.isEmpty()) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Campo obligatorio",
                "Ingresa el nombre del equipo."
            );
            return;
        }

        Equipo equipo = new Equipo(nombre, " ");

        if (equipoDAO.registrar(equipo)) {

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Registro exitoso",
                "El equipo se registró correctamente."
            );

            txtNombreEquipo.clear();
            cargarEquipos();

        } else {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error",
                "No fue posible registrar el equipo. Comprueba que el nombre no esté repetido."
            );
        }
    }

    // Actualizar equipo
    @FXML
    private void actualizarEquipo() {

        if (equipoSeleccionado == null) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un equipo",
                "Debes seleccionar un equipo de la tabla."
            );
            return;
        }

        String nombre = txtNombreEquipo.getText().trim();

        if (nombre.isEmpty()) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Campo obligatorio",
                "Escribe el nuevo nombre del equipo."
            );
            return;
        }

        equipoSeleccionado.setNombre(nombre);

        if (equipoDAO.actualizar(equipoSeleccionado)) {

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Actualización exitosa",
                "El equipo se actualizó correctamente."
            );

            txtNombreEquipo.clear();
            cargarEquipos();

        } else {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error",
                "No fue posible actualizar el equipo."
            );
        }
    }

    @FXML
    private void eliminarEquipo() {

        if (equipoSeleccionado == null) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un equipo",
                "Debes seleccionar un equipo de la tabla."
            );
            return;
        }

        int id = equipoSeleccionado.getId();

        if (equipoDAO.tienePartidos(id)) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "No se puede eliminar",
                "No se puede eliminar este equipo porque tiene partidos registrados."
            );
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar equipo");
        confirmacion.setHeaderText("¿Deseas eliminar este equipo?");
        confirmacion.setContentText(
            "Los jugadores quedarán sin equipo."
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            if (equipoDAO.eliminar(id)) {

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Equipo eliminado",
                    "El equipo se eliminó correctamente."
                );

                txtNombreEquipo.clear();
                equipoSeleccionado = null;
                cargarEquipos();
                listaIntegrantes.getItems().clear();

            } else {

                mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No fue posible eliminar el equipo."
                );
            }
        }
    }

    private void cargarIntegrantes() {

        if (equipoSeleccionado == null) {
            listaIntegrantes.getItems().clear();
            return;
        }

        listaIntegrantes.setItems(
            FXCollections.observableArrayList(
                jugadorDAO.listarPorEquipo(equipoSeleccionado.getId())
            )
        );

        txtNombreEquipo.setText(equipoSeleccionado.getNombre());
    }

    @FXML
    private void agregarJugador() {

        if (equipoSeleccionado == null) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un equipo",
                "Primero selecciona un equipo."
            );
            return;
        }

        if (jugadorDAO.listarPorEquipo(equipoSeleccionado.getId()).size() >= 2) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Equipo completo",
                "Un equipo puede tener máximo 2 jugadores."
            );
            return;
        }

        var jugadoresDisponibles = jugadorDAO.listarSinEquipo();

        if (jugadoresDisponibles.isEmpty()) {
            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Sin jugadores disponibles",
                "No hay jugadores sin equipo registrados."
            );
            return;
        }

        ListView<Jugador> seleccion = new ListView<>(
            FXCollections.observableArrayList(jugadoresDisponibles)
        );

        seleccion.setPrefHeight(200);

        Alert ventana = new Alert(Alert.AlertType.CONFIRMATION);
        ventana.setTitle("Agregar jugador");
        ventana.setHeaderText("Selecciona un jugador disponible");
        ventana.getDialogPane().setContent(seleccion);

        Optional<ButtonType> respuesta = ventana.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            Jugador jugador = seleccion.getSelectionModel().getSelectedItem();

            if (jugador == null) {
                mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Sin selección",
                    "Selecciona un jugador de la lista."
                );
                return;
            }

            if (jugadorDAO.asignarEquipo(
                    jugador.getId(),
                    equipoSeleccionado.getId())) {

                cargarIntegrantes();

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Jugador agregado",
                    "El jugador se agregó correctamente."
                );
            }
        }
    }

    @FXML
    private void quitarJugador() {

        Jugador jugador = listaIntegrantes.getSelectionModel()
            .getSelectedItem();

        if (jugador == null) {
            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un jugador",
                "Selecciona el jugador que deseas quitar."
            );
            return;
        }

        if (jugadorDAO.asignarEquipo(jugador.getId(), 0)) {

            cargarIntegrantes();

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Jugador retirado",
                "El jugador ahora está disponible para otro equipo."
            );
        }
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
