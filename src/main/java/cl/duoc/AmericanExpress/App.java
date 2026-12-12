
package cl.duoc.AmericanExpress;

import cl.duoc.AmericanExpress.controller.MainController;
import cl.duoc.AmericanExpress.dao.EncomiendaDAO;
import cl.duoc.AmericanExpress.dao.EncomiendaDAOImpl;
import cl.duoc.AmericanExpress.repository.EncomiendaRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application
{
    @Override
    public void start(Stage stage) throws Exception
    {
        EncomiendaDAO dao = new EncomiendaDAOImpl();

        EncomiendaRepository repository =
                new EncomiendaRepository(dao);

        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("view/main-view.fxml"));

        Scene scene = new Scene(loader.load());

        MainController controller = loader.getController();

        controller.setRepository(repository);

        stage.setTitle("AmericanExpress - Registro de Encomiendas");
        stage.setScene(scene);
        stage.show();
    }
}