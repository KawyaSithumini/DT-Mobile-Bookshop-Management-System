package lk.ijse.dtmobilebookshop;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DTMobileBookshop extends Application {
    
    private static Scene scene;

    @Override
    public void start(Stage stage) throws Exception {
        scene = new Scene(loadFxml("Login"));
        stage.setTitle("DT Mobile & Bookshop Management System");
        
        stage.setResizable(true);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.setScene(scene);
        
        stage.show();
    }
    
    public static Parent loadFxml(String fxml) throws IOException{
        FXMLLoader fxmlLoader = new FXMLLoader(
                DTMobileBookshop.class.getResource(
                        "/views/" + fxml + ".fxml")
        );
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
