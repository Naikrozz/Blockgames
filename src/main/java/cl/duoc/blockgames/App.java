
package cl.duoc.blockgames;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("view/main-view.fxml")
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("Blockgames — Registro de películas y videojuegos");

        stage.setScene(scene);
        stage.show();
    }
}
