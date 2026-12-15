package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * @file MainController.java
 * @brief Controller della finestra principale.
 * 
 * Gestisce la barra degli strumenti superiore e il cambio tra le tre schede (Docenti, Aula e Prenotazioni).
 * Inoltra i comandi alla scheda attiva con l'interfaccia TabController
 * @author Clemente Meo
 */
public class MainController {
    
    @FXML private TabPane mainTabPane;
    @FXML private Tab teachersTab;
    @FXML private Tab classroomsTab;
    @FXML private Tab reservationsTab;

    @FXML private Button editButton; // editButton ci serve perché deve essere disabilitato singolarmente nella scheda prenotazioni.

    /* In JavaFX, quando nel file .fxml associato (mainWindow.fxml) si include un altro file FXML, FXMLLoader carica
       automaticamente anche il controller del file incluso e lo inietta in un attributo chiamato <fx:id>Controller
       
       Quindi, visto che nel .fxml sono inclusi teachersContent, reservationContent e classroomsContent, FXMLLoader inietta automaticamente
       i controller nei rispettivi <fx:id>Controller.
    */
    @FXML private TeachersController teachersContentController;
    @FXML private ClassroomsController classroomsContentController;
    @FXML private ReservationsController reservationsContentController;

    private ServiceManager serviceManager;
    private TabController activeTab;
    private Stage stage;

    /**
     * @brief Inizializza la finestra principale e i controller delle tre schede.
     *
     * @pre serviceManager != null
     * @post Le schede sono inizializzate e la scheda attiva è Docenti
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     */
    public void init(ServiceManager serviceManager, Stage mainStage) {
        this.serviceManager = serviceManager;
        this.stage = mainStage;

        // Passa il serviceManager ai controller delle tre schede
        teachersContentController.init(serviceManager, mainStage);
        classroomsContentController.init(serviceManager, mainStage);
        reservationsContentController.init(serviceManager, mainStage);

        // Imposta la scheda docenti come scheda attiva
        activeTab = teachersContentController;

        // Il listener ascolta il cambio di scheda nel TabPane
        mainTabPane.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldTab, newTab) -> onTabChanged(newTab)
        );
    }

    /**
     * @brief Aggiorna il riferimento alla scheda attiva e i pulsanti.
     * 
     * Nella tab Prenotazioni il pulsante di Modifica è disabilitato
     *
     * @param[in] selectedTab La nuova scheda selezionata
     */
    public void onTabChanged(Tab selectedTab) {
        // Controlla quale Tab è aperta, se è Docenti o Aule, aggiorna il controller e abilita il pulsante modifica.
        // Se è prenotazioni, aggiorna il controller e disabilita il tasto modifica.
        if (selectedTab == teachersTab) {
            activeTab = teachersContentController;
            editButton.setDisable(false);
        } else if (selectedTab == classroomsTab) {
            activeTab = classroomsContentController;
            editButton.setDisable(false);
        } else if (selectedTab == reservationsTab) {
            activeTab = reservationsContentController;
            editButton.setDisable(true);
        }

        // Aggiorna la scheda (l'if serve per evitare che, all'avvio del programma, si faccia refresh su una scheda nulla.)
        // Può capitare che il listener si attivi con newTab==null e, senza l'if, il programma crasherebbe con NullPointerException
        if (activeTab != null) {
            activeTab.refresh();
        }
    }

    /**
     * @brief Inoltra il comando "Nuovo" alla scheda attiva.
     */
    @FXML
    private void onNew() {
        if(activeTab != null)
            activeTab.onNew();
    }

    /**
     * @brief Inoltra il comando "Modifica" alla scheda attiva.
     * @see TabController::onEdit()
     */
    @FXML
    private void onEdit() {
        if(activeTab != null)
            activeTab.onEdit();
    }

    /**
     * @brief Inoltra il comando "Elimina" alla scheda attiva.
     * @see TabController::onDelete()
     */
    @FXML
    private void onDelete() {
        if(activeTab != null)
            activeTab.onDelete();
    }

    /**
     * @brief Apre il modulo di verifica della disponibilità delle aule.
     * @see AvailabilityDialogController
     */
    @FXML
    private void onCheckAvailability() {
        AvailabilityDialogController dialog = AvailabilityDialogController.create(serviceManager, this.stage);
        if(dialog != null)
            dialog.showDialog();
    }

    // I quattro metodi con @FXML sono collegati ai pulsanti nella UI. 
    // Visto che chiamiamo TabController, Java sceglie il metodo giusto dalla scheda attiva in autonomia.
}
