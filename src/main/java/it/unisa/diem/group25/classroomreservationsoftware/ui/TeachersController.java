package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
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
import javafx.stage.Stage;

/**
 * @file TeachersController.java
 * @brief Controller della scheda Docenti (IU 2).
 *
 * Mostra i docenti ordinati per cognome e nome (IU 2.1), li filtra per
 * cognome o e-mail (IU 2.2) e gestisce inserimento, modifica ed eliminazione
 * (CU-01, CU-02, CU-03, CU-05).
 * @author Clemente Meo
 */
public class TeachersController implements TabController {

    private static final String FILTER_LAST_NAME = "Cognome";
    private static final String FILTER_EMAIL = "E-mail";
    private static final String CRITERION_LAST_NAME = "LastName";
    private static final String CRITERION_EMAIL = "Email";

    @FXML private ComboBox<String> filterTypeCombo; // Menù a tendina
    @FXML private TextField searchField; // Casella di ricerca
    @FXML private TableView<Teacher> teachersTable; // Tabella con oggetti Teacher
    @FXML private TableColumn<Teacher, String> lastNameColumn; // Colonna Cognome
    @FXML private TableColumn<Teacher, String> nameColumn; // Colonna Nome
    @FXML private TableColumn<Teacher, String> emailColumn; // Colonna E-mail

    private ServiceManager serviceManager; // Riferimento al gestore dei dati in archivio
    private Stage mainStage;

    /**
     * @brief Inizializza il controller e carica i docenti.
     *
     * @pre serviceManager != null
     * @post La tabella è popolata e ordinata per cognome e nome.
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     * @see refresh()
     */
    public void init(ServiceManager serviceManager, Stage mainStage) {
        teachersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        this.serviceManager = serviceManager;
        this.mainStage = mainStage;

        // Collega ciascuna colonna al rispettivo getter di Teacher
        lastNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLastName()));
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        emailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMailAddr()));

        // Popola il menù a tendina dei filtri con le due voci selezionabili
        filterTypeCombo.setItems(FXCollections.observableArrayList(FILTER_LAST_NAME, FILTER_EMAIL));
        filterTypeCombo.setValue(FILTER_LAST_NAME);

        // Carica i docenti nell'archivio e li mostra in tabella
        refresh();
    }

    /**
     * @brief Inserisce un nuovo docente tramite TeacherDialogController.
     *
     * Un'e-mail già presente o campi mancanti sono segnalati con DialogHelper::showError.
     *
     * @post Se l'utente conferma e i dati sono validi, il docente è salvato e la tabella aggiornata.
     * @see TeacherDialogController::showDialog()
     */
    @Override
    public void onNew() {
        TeacherDialogController dialog = TeacherDialogController.create(null, this.mainStage);
        if (dialog == null) {
            return;
        }

        Teacher newTeacher = dialog.showDialog();
        if (newTeacher != null) {
            try {
                serviceManager.getTeacherOperations().addTeacher(newTeacher);
                DialogHelper.showInfo("Successo", "Docente inserito correttamente!", this.mainStage);
                refresh();
            } catch (ManagementException e) {
                DialogHelper.showError("Errore di inserimento", e.getMessage(), this.mainStage);
            } catch (ArchiveException e) {
                DialogHelper.showError("Errore di salvataggio su file!", e.getMessage(), this.mainStage);
            }
        }
    }

    /**
     * @brief Modifica il docente selezionato nella tabella tramite TeacherDialogController.
     *
     * @post Se l'utente conferma e i dati sono validi, il docente è aggiornato e la tabella ricaricata.
     */
    @Override
    public void onEdit() {
        Teacher selected = teachersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showError("Nessuna selezione", "Seleziona un docente da modificare.", this.mainStage);
            return;
        }

        TeacherDialogController dialog = TeacherDialogController.create(selected, this.mainStage);
        if (dialog == null) {
            return;
        }

        Teacher updatedTeacher = dialog.showDialog();
        if (updatedTeacher != null) {
            try {
                serviceManager.getTeacherOperations().updateTeacher(updatedTeacher);
                DialogHelper.showInfo("Successo", "Docente modificato correttamente!", this.mainStage);
                refresh();
            } catch (ManagementException | ArchiveException e) {
                DialogHelper.showError("Errore modifica", e.getMessage(), this.mainStage);
            }
        }
    }

    /**
     * @brief Elimina il docente selezionato nella tabella.
     *
     * Chiede una prima conferma; se al docente sono associate prenotazioni
     * (TeacherOperations::countReservationsOf), chiede una seconda conferma
     * avvisando che saranno eliminate anch'esse (BF 1.2).
     *
     * @post Se l'utente conferma, il docente e le sue prenotazioni sono eliminati e la tabella è aggiornata.
     * @see DialogHelper::showConfirm(String, String)
     * @see DialogHelper::showInfo(String, String)
     */
    @Override
    public void onDelete() {
        Teacher selected = teachersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showError("Nessuna selezione", "Seleziona un docente da eliminare.", this.mainStage);
            return;
        }

        boolean firstConfirm = DialogHelper.showConfirm(
            "Conferma Eliminazione",
            "Vuoi eliminare definitivamente il docente "
            + selected.getLastName() + " " + selected.getName() + "?", 
            this.mainStage);
        if (!firstConfirm) {
            return;
        }

        int count = serviceManager.getTeacherOperations().countReservationsOf(selected);
        if (count > 0) {
            boolean secondConfirm = DialogHelper.showConfirm(
                "Attenzione",
                "Al docente sono assegnate " + count + " prenotazioni che verranno eliminate. Continuare?",
                this.mainStage
            );
            if (!secondConfirm) {
                return;
            }
        }

        try {
            serviceManager.getTeacherOperations().deleteTeacher(selected.getMailAddr());
            DialogHelper.showInfo("Successo", "Docente eliminato correttamente.", this.mainStage);
            refresh();
        } catch (ManagementException e) {
            DialogHelper.showError("Errore di eliminazione", e.getMessage(), this.mainStage);
        } catch (ArchiveException e) {
            DialogHelper.showError("Errore di salvataggio su file!", e.getMessage(), this.mainStage);
        }
    }

    /**
     * @brief Legge dall'archivio i docenti da mostrare, tenendo conto del filtro attivo.
     *
     * @post Nessuna modifica alla tabella, restituisce la lista.
     * @return Lista dei docenti da mostrare (mai null).
     */
    private List<Teacher> loadFiltered() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            return serviceManager.getTeacherOperations().getTeachers();
        }

        String criterion;
        if (FILTER_EMAIL.equals(filterTypeCombo.getValue())) {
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
     */
    @FXML
    private void onSearch() {
        List<Teacher> result = loadFiltered();
        teachersTable.setItems(FXCollections.observableArrayList(result));

        if (result.isEmpty() && !searchField.getText().trim().isEmpty()) {
            DialogHelper.showInfo("Nessun Risultato", "La ricerca non ha prodotto risultati.", this.mainStage);
        }
    }

    /**
     * @brief Ripristina l'elenco completo dei docenti svuotando il campo di ricerca.
     */
    @FXML
    private void onResetSearch() {
        searchField.clear();
        refresh();
    }

    /**
     * @brief Ricarica i docenti dall'archivio mantenendo il filtro attivo.
     *
     * @post La tabella riflette lo stato corrente dell'archivio,
     *       filtrato secondo il testo presente in searchField (IU 1.3).
     */
    @Override
    public void refresh() {
        teachersTable.setItems(FXCollections.observableArrayList(loadFiltered()));
        teachersTable.refresh();
    }
}