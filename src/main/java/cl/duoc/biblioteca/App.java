package cl.duoc.biblioteca;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/cl.duoc.biblioteca.view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 980, 520);
        stage.setTitle("Catálogo de Biblioteca - DSY1102");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}