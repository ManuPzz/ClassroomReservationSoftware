/**
 * @file App.java
 * @brief Contiene la classe principale dell'applicazione.
 *
 * File delle classe principale che dipende dai manager degli
 * archivi e dal controller delle finestra principale.
 *
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Mainclass dell'applicazione. Instanzia i manager per gli archivi necessari
 * all'applicazione, oltre ad instaniare il controller della finestra pricipale
 * passandogli i manager degli archivi come parametri di input.
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("primary"), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

    /**
     * @brief Funzione di test
     * 
     * Tale funzione è stata designata al solo scopo di
     * testare le funzionalità di doxygen e non svolge nessun
     * compito chiave.
     * 
     * @pre Non è richiesta nessuna precondizione.
     * @post Non altera nessun parametro.
     * 
     * @param p Valore intero che sarà poi restituito.
     * 
     * @return Valore passato come parametro.
     */
    public int testFunction(int p) {
        return p;
    }
}