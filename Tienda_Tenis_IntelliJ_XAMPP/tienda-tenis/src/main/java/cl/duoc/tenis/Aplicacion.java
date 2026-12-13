package cl.duoc.tenis;

import cl.duoc.tenis.controlador.TiendaController;
import cl.duoc.tenis.datos.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class Aplicacion extends Application {
    @Override public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(Aplicacion.class.getResource("tienda.fxml"));
        Scene scene = new Scene(loader.load());
        TiendaController controller = loader.getController();
        controller.configurar(new TiendaRepository(new JdbcTiendaDao(ConexionMysql.desdeEntorno())));
        stage.setTitle("Ambaruzz · Tienda de Tenis de Mesa");
        stage.setScene(scene);
        stage.setMinWidth(897);
        stage.setMinHeight(665);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
