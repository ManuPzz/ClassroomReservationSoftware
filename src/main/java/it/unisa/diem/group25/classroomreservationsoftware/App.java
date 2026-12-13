/**
 * @file App.java
 * @brief Contiene la classe principale dell'applicazione.
 *
 * App è la classe principale dell'applicazione e si occupa
 * di lanciare l'applicazione e di incapsulare i principali
 * servii di gestione.
 *
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware;

import it.unisa.diem.group25.classroomreservationsoftware.archive.BackupManager;
import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import it.unisa.diem.group25.classroomreservationsoftware.ui.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {
    private static Scene scene;
    private ServiceManager serviceManager;
    private BackupManager backupManager;
    private MainController mainController;

    /**
     * @brief Viene lanciata all'avvio dell'applicazione.
     * 
     * Questa funzione è ereditata dalla superclasse [Application](https://openjfx.io/javadoc/27/javafx.graphics/javafx/application/Application.html)
     * e viene lanciata automaticamente all'avvio dell'applicativo.
     * 
     * @param stage [Stage](https://openjfx.io/javadoc/27/javafx.graphics/javafx/stage/Stage.html) delle finestra principale da mostrare.
     */
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("ui/mainWindow.fxml"), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @brief Arresta l'applicazione.
     * 
     * Tale funzione ha il semplice scopo di arrestare
     * il processo dell'applicazione JavaFX.
     * 
     * @pre L'applicazione è in esecuzione.
     */
    public void stop() {
    }

    static public void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * @brief Inizializza i servizi di gestione dei dati e delle interfacce
     * 
     * Tale ha lo scopo di instanziare gli oggetti necessari alle
     * funzionalità di base dell'applicazione come i gestori degli archivi
     * e i controller delle interfacce.
     * 
     * @pre Gli attributi serviceManager, backupManager e mainController non sono inizializzati.
     * @post Gli attributi serviceManager, backupManager e mainController sono instanziati e pronti all'uso.
     */
    private void initStorage() {
    }

    /**
     * @brief Controlla l'integrità dei file di backup.
     * 
     * Tale funzione ha lo scopo di controllare l'integrità dei
     * file di backup e se questi dovessero dimostrarsi corrotti
     * ne crea una nuova copia dalla situazione attuale.
     * 
     * @pre I file di backup esistono.
     * @post I file di backup sono aggiornati ed integri.
     */
    private void verifyAndRestoreBackup() {
    }

    public static void main(String[] args) {
        launch();
    }
}