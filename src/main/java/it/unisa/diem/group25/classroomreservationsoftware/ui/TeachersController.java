package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.management.InvalidDataException;
import it.unisa.diem.group25.classroomreservationsoftware.management.ManagementException;
import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;


/**
 * @file TeachersController.java
 * @brief Controller della scheda Docenti (IU 2).
 *
 * Mostra i docenti ordinati per cognome e nome (IU 2.1), li filtra per
 * cognome o e-mail (IU 2.2) e gestisce inserimento, modifica ed eliminazione
 * (CU-01, CU-02, CU-03, CU-05).
 * @author Clemente Meo
 * 
 */
public class TeachersController implements TabController {

    private static final String FILTER_LAST_NAME = "Cognome";
    private static final String FILTER_EMAIL = "E-mail";
    private static final String CRITERION_LAST_NAME = "LastName";
    private static final String CRITERION_EMAIL = "Email";

    @FXML private ComboBox<String> filterTypeCombo; // Menù a tendina
    @FXML private TextField searchField; // Casella di ricerca
    @FXML private TableView<Teacher> teachersTable; // Tabella con oggetti Teacher
    @FXML private TableColumn<Teacher, String> lastNameColumn; // Colonna Cognome (tipo riga: Teacher, tipo cella: String)
    @FXML private TableColumn<Teacher, String> nameColumn; // Colonna nome
    @FXML private TableColumn<Teacher, String> emailColumn; // Colonna email 

    private ServiceManager serviceManager; //  Riferimento al gestore dei dati in archivio
    private Teacher selectedTeacher;       //  Memorizza il teacher della riga cliccata (null se nessuna)

    /**
     * @brief Inizializza il controller e carica i docenti.
     * @pre serviceManager != null
     * @post La tabella è popolata e ordinata per cognome e nome.
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     * @see refresh()
     * @author Clemente Meo
     */
    public void init(ServiceManager serviceManager) {
        this.serviceManager = serviceManager; // ServiceManager passato da MainController

        // Collega ciascuna colonna al rispettivo getter di Teacher
        lastNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLastName()));
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        emailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMailAddr()));

        // Popola il menù a tendina dei filtri con le due voci selezionabili
        filterTypeCombo.setItems(FXCollections.observableArrayList(FILTER_LAST_NAME, FILTER_EMAIL));
        filterTypeCombo.setValue(FILTER_LAST_NAME); // "Imposta" cognome come voce selezionata

        // Il listener fa si che ogni volta che l'utente clicca una riga, aggiorna selectedTeacher con newSel
        teachersTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSel, newSel) -> selectedTeacher = newSel
        );
        
        // carica i docenti nell'archivio e li mostra in tabella
        refresh();
    }

    /**
     * @brief Inserisce un nuovo docente tramite TeacherDialogController.
     *
     * Un'e-mail già presente o campi mancanti sono segnalati con DialogHelper::showError.
     *
     * @post Se l'utente conferma e i dati sono validi, il docente è salvato e la tabella aggiornata.
     * @see TeacherDialogController::showDialog()
     * @author Clemente Meo
     */
    @Override
    public void onNew() {
        // Crea il controller della finestra di dialogo, in modalità NUOVO (teacherToEdit = null)
        TeacherDialogController dialog = TeacherDialogController.create(null);
        if(dialog == null) return; // Se il caricamento è fallito, si esce subito

        Teacher newTeacher = dialog.showDialog();
        if(newTeacher != null){
            try{
                serviceManager.getTeacherOperations().addTeacher(newTeacher);
                DialogHelper.showInfo("Successo", "Docente inserito correttamente!");
                refresh();
            } catch (ManagementException e) {
                DialogHelper.showError("Errore di inserimento", e.getMessage());
            } catch (ArchiveException e ) {
                DialogHelper.showError("Errore di salvataggio su file!", e.getMessage());
            }
        }
    }

    /**
     * @brief Modifica il docente selezionato tramite TeacherDialogController.
     *
     * @pre selectedTeacher != null
     * @post Se l'utente conferma e i dati sono validi, il docente è aggiornato e la tabella ricaricata.
     * @author Clemente Meo
     */
    @Override
    public void onEdit() {
        if(selectedTeacher == null) {
            DialogHelper.showError("Nessuna selezione", "Seleziona un docente da modificare.");
            return;
        }

        TeacherDialogController dialog = TeacherDialogController.create(selectedTeacher);
        if (dialog == null) return;
        
        Teacher updateTeacher = dialog.showDialog();
        if(updateTeacher != null){
            try{
                serviceManager.getTeacherOperations().updateTeacher(updateTeacher);
                DialogHelper.showInfo("Successo", "Docente modificato correttamente!");
                refresh();
            } catch (ManagementException e) {
                DialogHelper.showError("Errore modifica", e.getMessage());
            } catch (ArchiveException e ) {
                DialogHelper.showError("Errore di salvataggio su file!", e.getMessage());
            }   
        }
    }

    /**
     * @brief Elimina il docente selezionato.
     *
     * Chiede una prima conferma; se al docente sono associate prenotazioni
     * (ServiceManager::countReservationsOf), chiede una seconda conferma
     * avvisando che saranno eliminate anch'esse (BF 1.2).
     *
     * @pre selectedTeacher != null
     * @post Se l'utente conferma, il docente e le sue prenotazioni sono eliminati e la tabella è aggiornata.
     * @see DialogHelper::showConfirm(String, String)
     * @see DialogHelper::showInfo(String, String)
     * @author Clemente Meo
     */
    @Override
    public void onDelete() {
        if(selectedTeacher == null){
            DialogHelper.showError("Nessuna selezione", "Seleziona un docente da eliminare");
            return;
        }

        boolean firstConfirm = DialogHelper.showConfirm("Conferma Eliminazione", 
        "Vuoi eliminare definitivamente il docente " 
        + selectedTeacher.getLastName() + " " + selectedTeacher.getName() + "?");
        if(!firstConfirm) return;

        int count = serviceManager.getTeacherOperations().countReservationsOf(selectedTeacher);
        // se count == 0 il docente non ha prenotazioni associate, quindi basta il primo confirm, eliminando solo il docente 
        // se count > 0, per il requisito CU-03 3.a, dobbiamo eliminare a cascata tutte le prenotazioni a lui associate.
        if(count > 0) { 
            boolean secondConfirm = DialogHelper.showConfirm("Attenzione", "Al docente sono assegnate " + count + " prenotazioni che verranno eliminate."
            + " Continuare?");
            if(!secondConfirm) return;
        }

        try {
            serviceManager.getTeacherOperations().deleteTeacher(selectedTeacher.getMailAddr());
            DialogHelper.showInfo("Successo", "Docente eliminato correttamente.");
            refresh();
        } catch (ManagementException e) {
            DialogHelper.showError("Errore di eliminazione", e.getMessage());
        } catch (ArchiveException e ){
            DialogHelper.showError("Errore di salvataggio su file!", e.getMessage());
        }
    }

    /**
     * @brief Legge dall'archivio i docenti da mostrare, ricordandosi del filtro attivo.
     *
     * Se searchField è vuoto restituisce tutti i docenti; altrimenti applica il
     * criterio scelto nel menù (cognome o e-mail).
     *
     * @post Nessuna modifica alla tabella, restituisce la lista
     * @return Lista dei docenti da mostrare (mai null).
     * @throws InvalidDataException se il criterio di ricerca non è valido.
     */
    private List<Teacher> loadFiltered() throws InvalidDataException{
        String query = searchField.getText().trim();
        if(query.isEmpty()) {
            return serviceManager.getTeacherOperations().getTeachers();
        }

        String criterion;
        if(FILTER_EMAIL.equals(filterTypeCombo.getValue())) {
            criterion = CRITERION_EMAIL;
        } else {
            criterion = CRITERION_LAST_NAME;
        }
        return serviceManager.getTeacherOperations().findTeachers(criterion, query);
    }

    /**
     * @brief Filtra i docenti per cognome o e-mail in base al criterio scelto dall'utente.
     *
     * @post La tabella mostra solo i docenti corrispondenti; se non ce ne sono,
     *       l'utente è informato che la ricerca non ha prodotto risultati.
     * @author Clemente Meo   
    */
    @FXML
    private void onSearch() {
        try {
            List<Teacher> result = loadFiltered();
            teachersTable.setItems(FXCollections.observableArrayList(result));
            selectedTeacher = null;

            if(result.isEmpty() && !searchField.getText().trim().isEmpty()) {
                DialogHelper.showInfo("Nessun Risultato", "La ricerca non ha prodotto risultati.");
            }
        } catch (InvalidDataException e ) {
            DialogHelper.showError("Errore di ricerca", e.getMessage());
        }
    }
    /**
     * @brief Ripristina l'elenco completo dei docenti svuotando il campo di ricerca.
     * @author Clemente Meo
     */
    @FXML
    private void onResetSearch() {
        searchField.clear();
        refresh();
    }

    /**
     * @brief Ricarica i docenti dall'archivio.
     * @post La tabella riflette lo stato corrente dell'archivio,
     *       filtrato secondo il testo presente in searchField (IU 1.3).
     * @author Clemente Meo
     */
    @Override
    public void refresh() {
        try {
            teachersTable.setItems(FXCollections.observableArrayList(loadFiltered()));
            selectedTeacher = null;
        } catch (InvalidDataException e){
            DialogHelper.showError("Errore di ricerca", e.getMessage());
        }
    }
}
