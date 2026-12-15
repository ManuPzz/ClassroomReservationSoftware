package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.management.InvalidDataException;
import it.unisa.diem.group25.classroomreservationsoftware.management.ManagementException;
import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @file ClassroomsController.java
 * @brief Controller della scheda Aule (IU 3).
 *
 * Mostra le aule (IU 3.1), le filtra per nome, codice o capienza minima (IU 3.2)
 * e gestisce inserimento, modifica ed eliminazione (CU-06 ... CU-10).
 * @author Clemente Meo
 */
public class ClassroomsController implements TabController {

    // Etichette mostrate all'utente nel menù a tendina
    private static final String FILTER_NAME = "Nome";
    private static final String FILTER_ID = "Codice";
    private static final String FILTER_CAPACITY = "Capienza minima";

    // Costanti dei criteri richiesti dal metodo findClassrooms()
    private static final String CRITERION_NAME = "Name";
    private static final String CRITERION_ID = "Id";
    private static final String CRITERION_CAPACITY = "Capacity";

    // Componenti grafici collegati a classroomsTab.fxml tramite @FXML
    @FXML private ComboBox<String> filterTypeCombo;               // Menù a tendina per scegliere il filtro
    @FXML private TextField searchField;                          // Casella di testo in cui l'utente scrive cosa cercare
    @FXML private TableView<Classroom> classroomsTable;           // Tabella che mostra l'elenco delle classi
    @FXML private TableColumn<Classroom, String> idColumn;        // Colonna per il codice univoco dell'aula
    @FXML private TableColumn<Classroom, String> nameColumn;      // Colonna per il nome dell'aula
    @FXML private TableColumn<Classroom, String> buildingColumn;  // Colonna per l'edificio in cui si trova l'aula
    @FXML private TableColumn<Classroom, String> floorColumn;     // Colonna per il piano dell'aula (formattato in testo)
    @FXML private TableColumn<Classroom, String> capacityColumn;  // Colonna per il numero di posti disponibili

    private ServiceManager serviceManager; // riferimento al manager
    private Classroom selectedClassroom; // aula della riga cliccata (null se nessuna selezione)
    private Stage mainStage;

    /**
     * @brief Inizializza il controller e carica le aule.
     *
     * @pre serviceManager != null
     * @post La tabella è popolata con le aule in archivio.
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     * @see refresh()
     */
    public void init(ServiceManager serviceManager, Stage mainStage) {
        classroomsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        this.serviceManager = serviceManager;
        this.mainStage = mainStage;

        // Collega ogni colonna della tabella al getter di Classroom
        // Converto id e capacity in stringhe per uniformare il formato
        idColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getId())));
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        buildingColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getBuilding()));
        floorColumn.setCellValueFactory(cell -> new SimpleStringProperty(floorToLabel(cell.getValue().getFloor())));
        capacityColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getCapacity())));

        // Riempe il menù a tendina con i tre filtri e imposta il filtro "Nome" come predefinito
        filterTypeCombo.setItems(FXCollections.observableArrayList(FILTER_NAME, FILTER_ID, FILTER_CAPACITY));
        filterTypeCombo.setValue(FILTER_NAME);

        // Listener, così ogni volta che l'utente clicca una riga, selectedClassroom viene aggiornato automaticamente
        classroomsTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSel, newSel) -> selectedClassroom = newSel);
        
        // carica le aule dal manager e le visualizza nella tabella
        refresh();
    }

    /**
     * @brief Inserisce una nuova aula tramite ClassroomDialogController.
     *
     * Un codice già presente o campi mancanti sono segnalati con DialogHelper::showError.
     *
     * @post Se l'utente conferma e i dati sono validi, l'aula è salvata e la tabella aggiornata.
     * @see ClassroomDialogController::showDialog()
     */
    @Override
    public void onNew() {
        // Finestra modale di inserimento
        ClassroomDialogController dialog = ClassroomDialogController.create(null, this.mainStage);
        if(dialog == null) return; // Se FXML fallisce, interrompe l'operazione

        Classroom newClassroom = dialog.showDialog(); // Mostra la finestra e aspetta l'utente
        if(newClassroom != null){ // in questo caso, l'utente ha confermato
            try{ 
                serviceManager.getClassroomOperations().addClassroom(newClassroom); // chiede al manager di inserire la nuova aula
                refresh();
                DialogHelper.showInfo("Successo", "Aula inserita correttamente!", this.mainStage);
            } catch (ManagementException e){
                DialogHelper.showError("Errore di inserimento", e.getMessage(), this.mainStage);
            } catch (ArchiveException e){
                DialogHelper.showError("Errore di salvataggio su", e.getMessage(), this.mainStage);
            }
        }
    }

    /**
     * @brief Modifica l'aula selezionata tramite ClassroomDialogController.
     *
     * @pre selectedClassroom != null
     * @post Se l'utente conferma e i dati sono validi, l'aula è aggiornata e la tabella ricaricata.
     */
    @Override
    public void onEdit() {
        if(selectedClassroom == null){
            DialogHelper.showError("Nessuna selezione", "Seleziona un'aula da modificare", this.mainStage);
            return;
        }
        // Apre il dialogo in modalità modifica passando l'aula selezionata
        ClassroomDialogController dialog = ClassroomDialogController.create(selectedClassroom, this.mainStage);
        if (dialog == null) return;

        // Aspetta l'utente: se annulla, updatedClassroom è null
        Classroom updatedClassroom = dialog.showDialog();
        if(updatedClassroom != null){
            try{
                serviceManager.getClassroomOperations().updateClassroom(updatedClassroom);
                DialogHelper.showInfo("Successo", "Aula modificata correttamente!", this.mainStage);
                refresh();
            } catch (ManagementException e) {
                DialogHelper.showError("Errore modifica", e.getMessage(), this.mainStage);
            } catch (ArchiveException e) {
                DialogHelper.showError("Errore di salvataggio su file!", e.getMessage(), this.mainStage);
            }
        }
    }

    /**
     * @brief Elimina l'aula selezionata.
     *
     * Chiede conferma; se esistono prenotazioni in quell'aula, chiede una
     * seconda conferma avvisando che saranno eliminate anch'esse (BF 2.2).
     *
     * @pre selectedClassroom != null
     * @post Se l'utente conferma, l'aula e le sue prenotazioni sono eliminate e la tabella è aggiornata.
     * @see DialogHelper::showConfirm(String, String)
     */
    @Override
    public void onDelete() {
        // Verifica che sia stata selezionata un'aula da eliminare
        if(selectedClassroom == null){
            DialogHelper.showError("Nessuna selezione", "Seleziona un'aula da eliminare", this.mainStage);
            return;
        }
        boolean firstConfirm = DialogHelper.showConfirm("Conferma Eliminazione",
            "Vuoi eliminare definitivamente l'aula " + selectedClassroom.getName()
            + " (codice " + selectedClassroom.getId() + ")?", this.mainStage);
        if(!firstConfirm) return; 

        // Chiede al manager quante prenotazioni sono legate a quest'aula
        int count = serviceManager.getClassroomOperations().countReservationsOf(selectedClassroom);
        if (count > 0){
            // Se ci sono prenotazioni, avvisa che verranno cancellate tutte (requisito BF 2.2)
            boolean secondConfirm = DialogHelper.showConfirm(
                "Attenzione",
                "All'aula sono associate " + count + " prenotazioni che verranno eliminate. Continuare?",
                this.mainStage);
            if (!secondConfirm) {
                return;
            }
        }

        try {
            // Elimina l'aula (e evenutali prenotazioni associate) usando il manager
            serviceManager.getClassroomOperations().deleteClassroom(selectedClassroom.getId());
            DialogHelper.showInfo("Successo", "Aula eliminata correttamente.", this.mainStage);
            refresh();
        } catch (ManagementException e) {
            DialogHelper.showError("Errore di eliminazione", e.getMessage(), this.mainStage);
        } catch (ArchiveException e){
            DialogHelper.showError("Errore di salvataggio su file!", e.getMessage(), this.mainStage);
        }
    }
    
    /**
     * @brief Filtra le aule per nome, codice o capienza minima.
     *
     * @post La tabella mostra solo le aule corrispondenti; se non ce ne sono,
     *       l'utente è informato che la ricerca non ha prodotto risultati.
     */
    @FXML
    public void onFilter() {
        try {
            List<Classroom> result = loadFiltered(); // Aule filtrate
            classroomsTable.setItems(FXCollections.observableArrayList(result)); // aggiorna le righe della tabella
            selectedClassroom = null; // Azzera la selezione precedente

            // se la ricerca è valida ma la lista è vuota, si avvisa l'utente
            if (result.isEmpty() && !searchField.getText().trim().isEmpty()){
                DialogHelper.showInfo("Nessun risultato", "La ricerca non ha prodotto risultati", this.mainStage);
            }
        } catch (InvalidDataException e){
            DialogHelper.showError("Filtro non valido", e.getMessage(), this.mainStage);
        }
    }

    /**
     * @brief Svuota il campo di ricerca e mostra tutte le aule
     */
    @FXML
    private void onResetFilter() {
        searchField.clear(); // Svuota la casella di ricerca
        refresh();
    }

    /**
     * @brief Ricarica le aule dall'archivio.
     *
     * @post La tabella riflette lo stato corrente dell'archivio.
     */
    @Override
    public void refresh() {
        try {
            classroomsTable.setItems(FXCollections.observableArrayList(loadFiltered()));
            selectedClassroom = null;
        } catch (InvalidDataException e) {
            searchField.clear();
            classroomsTable.setItems(FXCollections.observableArrayList(serviceManager.getClassroomOperations().getClassrooms()));
            selectedClassroom = null;
        }
    }

    /**
     * @brief Traduce il numero intero del piano nella stringa relativa
     */
    private static String floorToLabel(int floor) {
        if (floor == 0) {
            return "Piano terra";
        }
        return floor + "° piano";
    }

        /**
     * @brief Legge le aule da mostrare tenendo conto del filtro attivo.
     *
     * Metodo privato di supporto condiviso tra onFilter() e refresh() per non duplicare codice.
     *
     * @return Lista delle aule da mostrare.
     * @throws InvalidDataException se il filtro è "Capienza minima" e il testo non è un intero valido.
     */
    private List<Classroom> loadFiltered() throws InvalidDataException {
        String query = searchField.getText().trim(); // Legge il testo ricercato senza spazi iniziali/finali
        if(query.isEmpty()) { // se la ricerca è vuota, restituisce tutte le aule ordinate dal manager
            return serviceManager.getClassroomOperations().getClassrooms();
        }
        // Traduce la voce scelta nel menù a tendina nel criterio che si aspetta il manager
        String selectedFilter = filterTypeCombo.getValue();
        String criterion;
        if(FILTER_ID.equals(selectedFilter)) {
            criterion = CRITERION_ID;
        } else if (FILTER_CAPACITY.equals(selectedFilter)) {
            criterion = CRITERION_CAPACITY;
        } else {
            criterion = CRITERION_NAME;
        }
        // delega il filtraggio al manager
        return serviceManager.getClassroomOperations().findClassrooms(criterion, query);
    }
}
