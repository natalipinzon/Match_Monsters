package co.edu.upn.arena.controlador;

import co.edu.upn.arena.modelo.Jugador;
import co.edu.upn.arena.modelo.dao.JugadorDAO;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.ButtonType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;

public class ControladorJugadores {

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtNickname;

    @FXML
    private TableView<Jugador> tablaJugadores;

    @FXML
    private TableColumn<Jugador, String> colNombre;

    @FXML
    private TableColumn<Jugador, String> colCorreo;

    @FXML
    private TableColumn<Jugador, String> colNickname;

    private final JugadorDAO jugadorDAO = new JugadorDAO();
    private Jugador jugadorSeleccionado;

    // Inicializar la tabla
    @FXML
    public void initialize() {

        colNombre.setCellValueFactory(
            new PropertyValueFactory<>("nombre")
        );

        colCorreo.setCellValueFactory(
            new PropertyValueFactory<>("correo")
        );

        colNickname.setCellValueFactory(
            new PropertyValueFactory<>("nickname")
        );

        // Detectar la seleccion de un jugador
        tablaJugadores.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, anterior, seleccionado) -> {

                if (seleccionado != null) {

                    jugadorSeleccionado = seleccionado;

                    txtNombre.setText(seleccionado.getNombre());
                    txtCorreo.setText(seleccionado.getCorreo());
                    txtNickname.setText(seleccionado.getNickname());
                }
            });

        cargarJugadores();
    }

    private void cargarJugadores() {

        tablaJugadores.setItems(
            FXCollections.observableArrayList(
                jugadorDAO.listar()
            )
        );
    }

    @FXML
    private void registrarJugador() {

        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String nickname = txtNickname.getText().trim();

        if (nombre.isEmpty() || correo.isEmpty() || nickname.isEmpty()) {

            mostrarAlerta(
                "Campos incompletos",
                "Por favor, completa todos los campos."
            );

            return;
        }

        Jugador jugador = new Jugador(nombre, correo, nickname);

        boolean registrado = jugadorDAO.registrar(jugador);

        if (registrado) {

            mostrarAlerta(
                "Registro exitoso",
                "El jugador se ha registrado correctamente."
            );

            txtNombre.clear();
            txtCorreo.clear();
            txtNickname.clear();

            cargarJugadores();

        } else {

            mostrarAlerta(
                "Error de registro",
                "No fue posible registrar el jugador. Verifica que el correo y el nickname no estén registrados."
            );
        }
    }

    @FXML
    private void actualizarJugador() {

        if (jugadorSeleccionado == null) {

            mostrarAlerta(
                "Jugador no seleccionado",
                "Primero debes seleccionar un jugador de la tabla."
            );

            return;
        }

        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String nickname = txtNickname.getText().trim();

        if (nombre.isEmpty() || correo.isEmpty() || nickname.isEmpty()) {

            mostrarAlerta(
                "Campos incompletos",
                "Por favor, completa todos los campos."
            );

            return;
        }

        jugadorSeleccionado.setNombre(nombre);
        jugadorSeleccionado.setCorreo(correo);
        jugadorSeleccionado.setNickname(nickname);

        boolean actualizado = jugadorDAO.actualizar(jugadorSeleccionado);

        if (actualizado) {

            mostrarAlerta(
                "Actualización exitosa",
                "Los datos del jugador se actualizaron correctamente."
            );

            cargarJugadores();

            jugadorSeleccionado = null;

            txtNombre.clear();
            txtCorreo.clear();
            txtNickname.clear();

        } else {

            mostrarAlerta(
                "Error al actualizar",
                "No fue posible actualizar el jugador. Verifica que el correo y el nickname no estén registrados por otro jugador."
            );
        }
    }

    @FXML
    private void eliminarJugador() {

        if (jugadorSeleccionado == null) {

            mostrarAlerta(
                "Jugador no seleccionado",
                "Primero debes seleccionar un jugador de la tabla."
            );

            return;
        }

        // Verificar si el jugador pertenece a un equipo
        if (jugadorDAO.perteneceAEquipo(jugadorSeleccionado.getId())) {

            mostrarAlerta(
                "No se puede eliminar",
                "Este jugador pertenece a un equipo. Primero debes retirarlo del equipo."
            );

            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("MATCH MONSTERS");
        confirmacion.setHeaderText("Eliminar jugador");
        confirmacion.setContentText(
            "¿Estás seguro de que deseas eliminar a "
            + jugadorSeleccionado.getNombre() + "?"
        );

        if (confirmacion.showAndWait().orElse(null) == ButtonType.OK) {

            boolean eliminado = jugadorDAO.eliminar(
                jugadorSeleccionado.getId()
            );

            if (eliminado) {

                mostrarAlerta(
                    "Eliminación exitosa",
                    "El jugador se eliminó correctamente."
                );

                jugadorSeleccionado = null;

                txtNombre.clear();
                txtCorreo.clear();
                txtNickname.clear();

                cargarJugadores();

            } else {

                mostrarAlerta(
                    "Error al eliminar",
                    "No fue posible eliminar el jugador."
                );
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("MATCH MONSTTERS");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
