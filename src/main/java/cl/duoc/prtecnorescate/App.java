package cl.duoc.prtecnorescate;

import cl.duoc.prtecnorescate.controller.MainController;
import cl.duoc.prtecnorescate.dao.OrdenMySqlDAO;
import cl.duoc.prtecnorescate.dao.SolicitanteMySqlDAO;
import cl.duoc.prtecnorescate.repository.TecnoRepository;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Los DAO concretos se entregan al Repository a través de sus interfaces.
        TecnoRepository repository = new TecnoRepository(new OrdenMySqlDAO(), new SolicitanteMySqlDAO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/main-view.fxml"));
        Parent raiz = loader.load();
        MainController controlador = loader.getController();
        controlador.setRepository(repository);

        Scene escena = new Scene(raiz, 1080, 660);
        escena.getStylesheets().add(App.class.getResource("/css/estilos.css").toExternalForm());

        stage.setTitle("TecnoRescate | Gestión de recuperación digital");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(escena);
        stage.show();
    }
}