
package co.edu.upn.arena;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import co.edu.upn.arena.modelo.dao.ConexionBD;

public class App extends Application {

    @Override
    public void start(Stage escenario) throws Exception {

        // Inicializar la base de datos
        ConexionBD.inicializarBD();

        FXMLLoader cargador = new FXMLLoader(
            App.class.getResource("/fxml/Principal.fxml")
        );

        Scene escena = new Scene(cargador.load());

        escenario.setTitle("MATCH MONTERS - Sistema de Torneos");
        escenario.setScene(escena);
        escenario.setMinWidth(800);
        escenario.setMinHeight(550);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
