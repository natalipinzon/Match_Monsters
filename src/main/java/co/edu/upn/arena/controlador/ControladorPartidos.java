
package co.edu.upn.arena.controlador;

import co.edu.upn.arena.modelo.Equipo;
import co.edu.upn.arena.modelo.Partido;
import co.edu.upn.arena.modelo.dao.EquipoDAO;
import co.edu.upn.arena.modelo.dao.PartidoDAO;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.Optional;

public class ControladorPartidos {

    @FXML
    private ComboBox<Equipo> cmbEquipoLocal;

    @FXML
    private ComboBox<Equipo> cmbEquipoVisitante;

    @FXML
    private DatePicker fechaPartido;

    @FXML
    private TableView<Partido> tablaPartidos;

    @FXML
    private TableColumn<Partido, String> colEquipoLocal;

    @FXML
    private TableColumn<Partido, String> colEquipoVisitante;

    @FXML
    private TableColumn<Partido, LocalDate> colFecha;

    @FXML
    private TableColumn<Partido, String> colResultado;

    @FXML
    private TableColumn<Partido, String> colEstado;

    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final PartidoDAO partidoDAO = new PartidoDAO();

    @FXML
    public void initialize() {

        colEquipoLocal.setCellValueFactory(
            new PropertyValueFactory<>("equipoLocal")
        );

        colEquipoVisitante.setCellValueFactory(
            new PropertyValueFactory<>("equipoVisitante")
        );

        colFecha.setCellValueFactory(
            new PropertyValueFactory<>("fecha")
        );

        colEstado.setCellValueFactory(
            new PropertyValueFactory<>("estado")
        );

        colResultado.setCellValueFactory(datos -> {

            Partido partido = datos.getValue();

            String resultado = "--";

            if (partido.getPuntosLocal() != null
                    && partido.getPuntosVisitante() != null) {

                resultado = partido.getPuntosLocal()
                    + " - " + partido.getPuntosVisitante();
            }
            return new ReadOnlyStringWrapper(resultado);
        });

        // Bloquear fechas anteriores al dia actual
        fechaPartido.setDayCellFactory(picker ->
            new DateCell() {

                @Override
                public void updateItem(LocalDate fecha, boolean vacio) {

                    super.updateItem(fecha, vacio);

                    if (!vacio && fecha.isBefore(LocalDate.now())) {
                        setDisable(true);
                        setStyle("-fx-background-color: #4A2635;");
                    }
                }
            }
        );

        cargarEquipos();
        cargarPartidos();
    }

    // Cargar equipos disponibles
    private void cargarEquipos() {

        var equipos = FXCollections.observableArrayList(
            equipoDAO.listar()
        );

        cmbEquipoLocal.setItems(
            FXCollections.observableArrayList(equipos)
        );

        cmbEquipoVisitante.setItems(
            FXCollections.observableArrayList(equipos)
        );
    }

    // Cargar partidos desde la base de datos
    private void cargarPartidos() {

        tablaPartidos.setItems(
            FXCollections.observableArrayList(partidoDAO.listar())
        );
    }

    // Programar un partido
    @FXML
    private void programarPartido() {

        Equipo local = cmbEquipoLocal.getValue();
        Equipo visitante = cmbEquipoVisitante.getValue();

        if (local == null || visitante == null
                || fechaPartido.getValue() == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Datos incompletos",
                "Selecciona los dos equipos y la fecha del partido."
            );

            return;
        }

        // Verificar que sean equipos diferentes
        if (local.getId() == visitante.getId()) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Equipos iguales",
                "Un equipo no puede enfrentarse a si mismo."
            );

            return;
        }

        // Verificar que la fecha no sea anterior al dia actual
        if (fechaPartido.getValue().isBefore(LocalDate.now())) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Fecha invalida",
                "No puedes programar partidos en fechas pasadas."
            );

            return;
        }

        String fecha = fechaPartido.getValue().toString();

        // Verificar enfrentamientos duplicados
        if (partidoDAO.existeEnfrentamiento(
                local.getId(),
                visitante.getId(),
                fecha)) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Partido duplicado",
                "Estos equipos ya tienen un partido registrado en esa fecha."
            );

            return;
        }

        // Verificar si el equipo local ya tiene un partido ese dia
        if (partidoDAO.equipoTienePartidoEnFecha(
                local.getId(),
                fecha)) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Equipo no disponible",
                "El equipo local ya tiene otro partido programado para esa fecha."
            );

            return;
        }

        // Verificar si el equipo visitante ya tiene un partido ese dia
        if (partidoDAO.equipoTienePartidoEnFecha(
                visitante.getId(),
                fecha)) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Equipo no disponible",
                "El equipo visitante ya tiene otro partido programado para esa fecha."
            );

            return;
        }

        // Crear el partido
        Partido partido = new Partido(
            0,
            local.getId(),
            visitante.getId(),
            local.getNombre(),
            visitante.getNombre(),
            fechaPartido.getValue(),
            null,
            null,
            "Programado"
        );

        if (partidoDAO.registrar(partido)) {

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Partido programado",
                "El partido se registro correctamente."
            );

            cmbEquipoLocal.getSelectionModel().clearSelection();
            cmbEquipoVisitante.getSelectionModel().clearSelection();
            fechaPartido.setValue(null);

            cargarPartidos();

        } else {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error",
                "No fue posible programar el partido."
            );
        }
    }

    // Registrar resultado de un partido
    @FXML
    private void registrarResultado() {

        Partido partido = tablaPartidos.getSelectionModel()
            .getSelectedItem();

        if (partido == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un partido",
                "Selecciona un partido de la tabla."
            );

            return;
        }

        // Impedir modificar partidos finalizados
        if ("Finalizado".equals(partido.getEstado())) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Partido finalizado",
                "Este partido ya tiene un resultado registrado y no puede modificarse."
            );

            return;
        }
        TextInputDialog dialogoLocal = new TextInputDialog();

        dialogoLocal.setTitle("Registrar resultado");

        dialogoLocal.setHeaderText(
            "Resultado de " + partido.getEquipoLocal()
        );

        dialogoLocal.setContentText("Puntos del equipo local:");

        Optional<String> respuestaLocal = dialogoLocal.showAndWait();

        if (respuestaLocal.isEmpty()) {
            return;
        }

        TextInputDialog dialogoVisitante = new TextInputDialog();

        dialogoVisitante.setTitle("Registrar resultado");

        dialogoVisitante.setHeaderText(
            "Resultado de " + partido.getEquipoVisitante()
        );

        dialogoVisitante.setContentText(
            "Puntos del equipo visitante:"
        );

        Optional<String> respuestaVisitante =
            dialogoVisitante.showAndWait();

        if (respuestaVisitante.isEmpty()) {
            return;
        }

        try {

            int puntosLocal = Integer.parseInt(
                respuestaLocal.get().trim()
            );

            int puntosVisitante = Integer.parseInt(
                respuestaVisitante.get().trim()
            );

            if (puntosLocal < 0 || puntosVisitante < 0) {
                throw new NumberFormatException();
            }

            if (partidoDAO.actualizarResultado(
                    partido.getId(),
                    puntosLocal,
                    puntosVisitante)) {

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Resultado registrado",
                    "El resultado se guardo correctamente."
                );

                cargarPartidos();

            } else {

                mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No fue posible guardar el resultado. "
                    + "Es posible que el partido ya haya sido finalizado."
                );
            }

        } catch (NumberFormatException e) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Resultado invalido",
                "Ingresa unicamente numeros enteros iguales o mayores que cero."
            );
        }
    }

    // Eliminar un partido
    @FXML
    private void eliminarPartido() {

        Partido partido = tablaPartidos.getSelectionModel()
            .getSelectedItem();

        if (partido == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un partido",
                "Selecciona el partido que deseas eliminar."
            );

            return;
        }

        Alert confirmacion = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Eliminar partido");

        confirmacion.setHeaderText(
            "¿Estas seguro de eliminar este partido?"
        );

        String mensaje =
            partido.getEquipoLocal()
            + " vs "
            + partido.getEquipoVisitante()
            + "\nFecha: "
            + partido.getFecha();

        if ("Finalizado".equals(partido.getEstado())) {

            mensaje += "\n\nATENCION: Este partido ya esta finalizado."
                + "\nAl eliminarlo, sus puntos y resultados "
                + "dejaran de contar en la clasificacion.";
        }

        mensaje += "\n\nEsta accion no se puede deshacer.";

        confirmacion.setContentText(mensaje);

        Optional<ButtonType> respuesta =
            confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            if (partidoDAO.eliminar(partido.getId())) {

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Partido eliminado",
                    "El partido se elimino correctamente."
                );

                cargarPartidos();

            } else {

                mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No fue posible eliminar el partido."
                );
            }
        }
    }

    // Mostrar mensajes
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
