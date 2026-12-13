package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * @file MainApp.java
 * @brief Punto di ingresso dell'applicazione JavaFX.
 *
 * Crea il ServiceManager, carica la finestra principale e, alla chiusura,
 * salva l'archivio e ne crea il backup (RNF 1.3).
 * @author Clemente Meo
 */
public class MainApp extends Application {

    private ServiceManager serviceManager; ///< Gestore centrale dei servizi, condiviso tra i controller.

    /**
     * @brief Avvia l'interfaccia grafica principale.
     *
     * Carica l'archivio. Se l'archivio principale non è leggibile, tenta il
     * ripristino dal backup e informa l'utente dell'esito con DialogHelper,
     * senza dichiarare il recupero completato se non è riuscito (RNF 1.4, CU-15).
     *
     * @pre primaryStage != null
     * @post La finestra principale è visibile e i dati sono caricati (o l'utente è informato del fallimento).
     *
     * @param[in] primaryStage Finestra principale fornita da JavaFX.
     * @see MainController::init(ServiceManager)
     * @see DialogHelper::showError(String, String)
     */
    @Override
    public void start(Stage primaryStage) {
    }

    /**
     * @brief Chiude l'applicazione salvando archivio e backup.
     *
     * @post I dati sono salvati su file; se la scrittura del backup fallisce, l'utente è informato.
     */
    @Override
    public void stop() {
    }

    /**
     * @brief Lancia l'applicazione.
     *
     * @param[in] args Argomenti da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
