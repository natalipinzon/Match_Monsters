
package co.edu.upn.arena;

import java.io.IOException;
import co.edu.upn.arena.modelo.dao.JugadorDAO;
import co.edu.upn.arena.modelo.dao.EquipoDAO;
import co.edu.upn.arena.modelo.dao.PartidoDAO;
import co.edu.upn.arena.modelo.dao.ClasificacionDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class ControladorPrincipal {

    @FXML
    private BorderPane panelPrincipal;

    @FXML
    private void mostrarJugadores() throws IOException {

        FXMLLoader cargador = new FXMLLoader(
            getClass().getResource("/fxml/pantallas/Jugadores.fxml")
        );

        panelPrincipal.setCenter(cargador.load());
    }

    @FXML
    private void mostrarEquipos() throws IOException {

        FXMLLoader cargador = new FXMLLoader(
            getClass().getResource("/fxml/pantallas/Equipos.fxml")
        );

        panelPrincipal.setCenter(cargador.load());
    }

    @FXML
    private void mostrarInicio() throws IOException {

        FXMLLoader cargador = new FXMLLoader(
            getClass().getResource("/fxml/pantallas/PrincipalInicio.fxml")
        );

        panelPrincipal.setCenter(cargador.load());

        actualizarEstadisticas(cargador);
    }

    @FXML
    private void mostrarPartidos() throws IOException {

        FXMLLoader cargador = new FXMLLoader(
            getClass().getResource("/fxml/pantallas/Partidos.fxml")
        );

        panelPrincipal.setCenter(cargador.load());
    }

    @FXML
    private void mostrarClasificacion() throws IOException {

        FXMLLoader cargador = new FXMLLoader(
            getClass().getResource("/fxml/pantallas/Clasificacion.fxml")
        );

        panelPrincipal.setCenter(cargador.load());
    }

    private void actualizarEstadisticas(FXMLLoader cargador) {

        try {

            JugadorDAO jugadorDAO = new JugadorDAO();
            EquipoDAO equipoDAO = new EquipoDAO();
            PartidoDAO partidoDAO = new PartidoDAO();
            ClasificacionDAO clasificacionDAO = new ClasificacionDAO();

            int totalJugadores = jugadorDAO.listar().size();

            int totalEquipos = equipoDAO.listar().size();

            int totalPartidos = (int) partidoDAO.listar()
                .stream()
                .filter(partido ->
                    "Programado".equalsIgnoreCase(partido.getEstado())
                )
                .count();

            int totalClasificacion =
                clasificacionDAO.calcularClasificacion().size();

            Label lblJugadores = (Label) cargador.getNamespace()
                .get("lblTotalJugadores");

            Label lblEquipos = (Label) cargador.getNamespace()
                .get("lblTotalEquipos");

            Label lblPartidos = (Label) cargador.getNamespace()
                .get("lblTotalPartidos");

            Label lblClasificacion = (Label) cargador.getNamespace()
                .get("lblTotalClasificacion");

            lblJugadores.setText(String.valueOf(totalJugadores));
            lblEquipos.setText(String.valueOf(totalEquipos));
            lblPartidos.setText(String.valueOf(totalPartidos));
            lblClasificacion.setText(String.valueOf(totalClasificacion));

        } catch (Exception e) {

            System.err.println(
                "Error al actualizar las estadisticas de inicio: "
                + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
