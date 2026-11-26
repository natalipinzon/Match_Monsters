package co.edu.upn.arena.controlador;

import co.edu.upn.arena.modelo.Clasificacion;
import co.edu.upn.arena.modelo.dao.ClasificacionDAO;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class ControladorClasificacion {

    @FXML
    private TableView<Clasificacion> tablaClasificacion;

    @FXML
    private TableColumn<Clasificacion, Integer> colPosicion;

    @FXML
    private TableColumn<Clasificacion, String> colEquipo;

    @FXML
    private TableColumn<Clasificacion, Integer> colPJ;

    @FXML
    private TableColumn<Clasificacion, Integer> colPG;

    @FXML
    private TableColumn<Clasificacion, Integer> colPP;

    @FXML
    private TableColumn<Clasificacion, Integer> colPTS;

    private final ClasificacionDAO clasificacionDAO =
        new ClasificacionDAO();

    @FXML
    public void initialize() {

        colPosicion.setCellValueFactory(
            new PropertyValueFactory<>("posicion")
        );

        colEquipo.setCellValueFactory(
            new PropertyValueFactory<>("nombreEquipo")
        );

        colPJ.setCellValueFactory(
            new PropertyValueFactory<>("partidosJugados")
        );

        colPG.setCellValueFactory(
            new PropertyValueFactory<>("partidosGanados")
        );

        colPP.setCellValueFactory(
            new PropertyValueFactory<>("partidosPerdidos")
        );


        colPTS.setCellValueFactory(
            new PropertyValueFactory<>("puntos")
        );

        cargarClasificacion();
    }

    private void cargarClasificacion() {

        tablaClasificacion.setItems(
            FXCollections.observableArrayList(
                clasificacionDAO.calcularClasificacion()
            )
        );
    }
}
