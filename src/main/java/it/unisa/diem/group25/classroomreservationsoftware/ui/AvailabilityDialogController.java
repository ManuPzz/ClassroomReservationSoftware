package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.management.InvalidDataException;
import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @file AvailabilityDialogController.java
 * @brief Controller del modulo "aule disponibili" (IU 4.3, CU-11, FI 3.5).
 *
 * L'utente inserisce data, ora di inizio e ora di fine; il modulo mostra
 * le sole aule libere in quell'intervallo.
 * @author Clemente Meo
 */
public class AvailabilityDialogController {
    
    @FXML private DatePicker datePicker;                          // Selettore data da verificare
    @FXML private TextField startTimeField;                       // Casella per l'ora di inizio
    @FXML private TextField endTimeField;                         // Casella per l'ora di fine
    @FXML private TableView<Classroom> freeClassroomsTable;       // Tabella solo aule libere
    @FXML private TableColumn<Classroom, String> idColumn;        // Colonna codice aula
    @FXML private TableColumn<Classroom, String> nameColumn;      // Colonna nome aula
    @FXML private TableColumn<Classroom, String> buildingColumn;  // Colonna edificio
    @FXML private TableColumn<Classroom, String> floorColumn;     // Colonna piano
    @FXML private TableColumn<Classroom, String> capacityColumn;  // Colonna capienza

    private ServiceManager serviceManager; // Gestore centrale dei servizi.
    private Stage stage; // finestra modale di dialogo

    /**
     * @brief Crea il controller del modulo.
     *
     * @pre serviceManager != null
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     * @return Istanza configurata di AvailabilityDialogController.
     */
    public static AvailabilityDialogController create(ServiceManager serviceManager, Stage ownerStage) {
        try{
            // carica la grafica dal .fxml
            FXMLLoader loader = new FXMLLoader(AvailabilityDialogController.class.getResource("availabilityDialog.fxml"));
            Parent root = loader.load();
            AvailabilityDialogController controller = loader.getController();
            
            // finestra modale
            Scene scene = new Scene(root);
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Verifica disponibilità aule");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            ThemeSetter.themeScene(scene);

            // salva i riferimenti
            controller.serviceManager = serviceManager;
            controller.stage = dialogStage;

            // Collega ogni colonna della tabella ai getter di Classroom
            controller.idColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getId()))
            );
            controller.nameColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getName())
            );
            controller.buildingColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().getBuilding())
            );
            controller.floorColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(floorToLabel(cell.getValue().getFloor()))
            );
            controller.capacityColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getCapacity()))
            );

            // Imposta la data odierna come valore iniziale per comodità
            controller.datePicker.setValue(LocalDate.now());
            controller.datePicker.setEditable(false);
            controller.freeClassroomsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            return controller;
        } catch (IOException e ){
            DialogHelper.showError("Errore interfaccia","Impossibile aprire la finestra.", ownerStage);
            return null;
        }
    }

    /**
     * @brief Mostra il modulo (modale).
     */
    public void showDialog() {
        if(stage != null) stage.showAndWait();
    }

    /**
     * @brief Cerca le aule libere nella data e fascia oraria inserite.
     *
     * Una fascia oraria non valida (es. fine prima dell'inizio) è segnalata
     * con DialogHelper::showError e si può correggere l'input. Se nessuna
     * aula è libera, l'utente è informato.
     *
     * @post L'elenco mostrato contiene solo aule senza prenotazioni sovrapposte all'intervallo.
     * @see DialogHelper::showError(String, String)
     */
    @FXML
    private void onSearchAvailable() {
        // Legge la data e i due orari inseriti dall'utente
        LocalDate date = datePicker.getValue();
        String startText = startTimeField.getText().trim();
        String endText = endTimeField.getText().trim();

        // veriifica che tutti i campi siano validi
        if (date == null || startText.isEmpty() || endText.isEmpty()){
            DialogHelper.showError("Dati mancanti", "Inserisci data, ora di inizio e di fine.", this.stage);
            return;
        }

        // converte le stringhe degli orari in LocalTime
        LocalTime start;
        LocalTime end;
        try{
            start = LocalTime.parse(startText);
            end = LocalTime.parse(endText);
        } catch (DateTimeParseException e){
            DialogHelper.showError("Formato orario non valido", "Inserisci gli orari nel formato HH:mm.", this.stage);
            return;
        }

        // chiede al manager delle prenotazioni la lista delle aule libere in quella fascia oraria
        try {
            List<Classroom> freeClassrooms = serviceManager.getReservationOperations().getFreeClassrooms(date, start, end);
            // Aggiorna le righe con i risultati trovati
            freeClassroomsTable.setItems(FXCollections.observableArrayList(freeClassrooms));

            // se la lista è vuota, informa l'utente
            if(freeClassrooms.isEmpty()) {
                DialogHelper.showInfo("Nessuna aula libera.", "Non ci sono aule disponibili", this.stage);
            }
        } catch (InvalidDataException e) {
            DialogHelper.showError("Fascia oraria non valida.", e.getMessage(), this.stage);
        }
    }

    /**
     * @brief Chiude la finestra quando l'utente preme il pulsante Chiudi.
     */
    @FXML
    private void onClose() {
        if (stage != null) {
            stage.close();
        }
    }

    /**
     * @brief Traduce il numero intero del piano nella relativa etichetta leggibile.
     */
    private static String floorToLabel(int floor) {
        if (floor == 0) {
            return "Piano terra";
        }
        return floor + "° piano";
    }
}
