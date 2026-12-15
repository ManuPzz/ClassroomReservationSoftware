package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.management.ManagementException;
import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

/**
 * @file ReservationsController.java
 * @brief Controller della scheda Prenotazioni (IU 4).
 *
 * Mostra le prenotazioni ordinate per data e ora (IU 4.1), applica i filtri per
 * aula o docente (IU 4.2), gestisce l'inserimento (CU-12) e la cancellazione
 * singola o ricorrente (CU-13).
 * @author Clemente Meo
 */
public class ReservationsController implements TabController {
    
    // Grafica
    @FXML private ComboBox<String> classroomFilterCombo;
    @FXML private ComboBox<String> teacherFilterCombo;
    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, String> dateColumn;
    @FXML private TableColumn<Reservation, String> startTimeColumn;
    @FXML private TableColumn<Reservation, String> endTimeColumn;
    @FXML private TableColumn<Reservation, String> classroomColumn;
    @FXML private TableColumn<Reservation, String> teacherColumn;
    @FXML private TableColumn<Reservation, String> typeColumn;
    @FXML private TableColumn<Reservation, String> activityColumn;
    @FXML private TableColumn<Reservation, String> recurrenceColumn;

    private ServiceManager serviceManager;   // Gestore centrale dei servizi.
    private Reservation selectedReservation; // Prenotazione selezionata nella tabella (null se nessuna).

    // Liste di supporto per associare gli indici dei ComboBox agli oggetti Classroom
    private List<Classroom> classroomsList;
    private List<Teacher> teachersList;
    private Stage mainStage;

    /**
     * @brief Inizializza il controller e carica le prenotazioni.
     *
     * @pre serviceManager != null
     * @post La tabella è popolata e ordinata per data e ora.
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     * @see refresh()
     */
    public void init(ServiceManager serviceManager, Stage mainStage) {
        reservationsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        this.serviceManager = serviceManager;
        this.mainStage = mainStage;

        // Collega ciascuna colonna ai dati della prenotazione tramite SimpleStringProperty
        dateColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(cell.getValue().getReservationDate().toString())
        );
        startTimeColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(cell.getValue().getStartTime().toString())
        );
        endTimeColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(cell.getValue().getEndTime().toString())
        );
        classroomColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(getClassroomLabel(cell.getValue().getClassroomID()))
        );
        teacherColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(getTeacherLabel(cell.getValue().getTeacherMailAddr()))
        );
        typeColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(cell.getValue().getActivityType())
        );
        activityColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(cell.getValue().getActivityName())
        );
        recurrenceColumn.setCellValueFactory(
            cell -> new SimpleStringProperty(cell.getValue().isWeekRecurrence() ? "Sì" : "No")
        );

        // Listener: aggiorna selectedReservation quando si clicca su un'altra riga
        reservationsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> selectedReservation = newSel);

        refresh();
    }

    /**
     * @brief Inserisce una nuova prenotazione (singola o ricorrente).
     *
     * Apre ReservationDialogController. Se l'utente conferma, chiede a ServiceManager
     * di registrare la prenotazione; sovrapposizioni di aula o docente e dati non
     * validi sono mostrati con DialogHelper::showError, senza chiudere l'applicazione.
     *
     * @post Se l'operazione riesce, la prenotazione è salvata e la tabella è aggiornata.
     * @see ReservationDialogController::showDialog()
     * @see DialogHelper::showInfo(String, String)
     * @see DialogHelper::showError(String, String)
     */
    @Override
    public void onNew() {
        List<Classroom> classrooms = serviceManager.getClassroomOperations().getClassrooms();
        List<Teacher> teachers = serviceManager.getTeacherOperations().getTeachers();

        ReservationDialogController dialog = ReservationDialogController.create(classrooms, teachers, mainStage);
        if (dialog == null) return;

        Reservation newReservation = dialog.showDialog(); 
        if(newReservation != null) {
            try{
                serviceManager.getReservationOperations().addReservation(newReservation);
                DialogHelper.showInfo("Successo","Prenotazione inserita correttamente", this.mainStage);
                refresh();
            } catch (ManagementException e){
                DialogHelper.showError("Errore di inserimento", e.getMessage(), this.mainStage);
            } catch (ArchiveException e){
                DialogHelper.showError("Errore di salvataggio su file!", e.getMessage(), this.mainStage);
            }
        }
    }

    /**
     * @brief Non prevista per le prenotazioni.
     *
     * L'SRS (FI 3) non prevede la modifica delle prenotazioni: il metodo non
     * esegue nulla e MainController dovrebbe disabilitare il pulsante "Modifica"
     * quando questa scheda è attiva.
     */
    @Override
    public void onEdit() {} // operazione non prevista

    /**
     * @brief Elimina la prenotazione selezionata.
     *
     * Se la prenotazione è singola chiede conferma; se è ricorrente chiede se
     * eliminare solo l'occorrenza o tutte le occorrenze future.
     *
     * @pre selectedReservation != null
     * @post La prenotazione (o le occorrenze future) è rimossa e la tabella è aggiornata.
     * @see DialogHelper::showConfirm(String, String)
     * @see DialogHelper::showRecurringDeleteChoice()
     */
@Override
    public void onDelete() {
        if (selectedReservation == null) {
            DialogHelper.showError("Nessuna selezione", "Seleziona una prenotazione da eliminare.", this.mainStage);
            return;
        }

        try {
            if (!selectedReservation.isWeekRecurrence()) {
                // Prenotazione singola -> chiede solo conferma
                boolean confirm = DialogHelper.showConfirm(
                    "Conferma Eliminazione",
                    "Vuoi eliminare definitivamente la prenotazione \""
                    + selectedReservation.getActivityName() + "\" del "
                    + selectedReservation.getReservationDate() + "?",
                    this.mainStage
                );
                if (!confirm) {
                    return;
                }

                serviceManager.getReservationOperations().deleteReservation(selectedReservation.getId());
            } else {
                // Prenotazione ricorrente -> scelta tra "Solo questa", "Tutte le future" o "Annulla"
                int choice = DialogHelper.showRecurringDeleteChoice(this.mainStage);
                if (choice == DialogHelper.CANCEL) {
                    return;
                }

                if (choice == DialogHelper.ONLY_THIS) {
                    serviceManager.getReservationOperations().deleteReservation(selectedReservation.getId());
                } else if (choice == DialogHelper.ALL_FUTURE) {
                    serviceManager.getReservationOperations().deleteRecurringReservations(
                        selectedReservation.getGroupId(),
                        selectedReservation.getReservationDate()
                    );
                }
            }

            DialogHelper.showInfo("Successo", "Eliminazione completata con successo!", this.mainStage);
            refresh();
        } catch (ManagementException e) {
            DialogHelper.showError("Errore di eliminazione", e.getMessage(), this.mainStage);
        } catch (ArchiveException e) {
            DialogHelper.showError("Errore di salvataggio su file!", e.getMessage(), this.mainStage);
        }
    }

    /**
     * @brief Applica i filtri per aula o docente all'elenco (IU 4.2).
     *
     * @post La tabella mostra solo le prenotazioni corrispondenti, sempre ordinate per data e ora;
     *       se non ce ne sono, l'utente è informato che la ricerca non ha prodotto risultati.
     */
    @FXML
    public void onFilter() {
        Classroom selectedClassroom = getSelectedFilterClassroom();
        Teacher selectedTeacher = getSelectedFilterTeacher();

        List<Reservation> result = serviceManager.getReservationOperations()
                .findReservations(selectedClassroom, selectedTeacher);
        reservationsTable.setItems(FXCollections.observableArrayList(result));
        selectedReservation = null;

        if (result.isEmpty() && (selectedClassroom != null || selectedTeacher != null)) {
            DialogHelper.showInfo("Nessun Risultato", "La ricerca non ha prodotto risultati.", this.mainStage);
        }
    }

    /**
     * @brief Azzera i filtri e mostra tutte le prenotazioni
     */
    @FXML
    private void onResetFilter() {
        classroomFilterCombo.getSelectionModel().clearSelection();
        teacherFilterCombo.getSelectionModel().clearSelection();
        refresh();
    }

    /**
     * @brief
     */


    /**
     * @brief Ricarica le prenotazioni dall'archivio.
     *
     * @post La tabella riflette lo stato corrente dell'archivio.
     */
    @Override
      public void refresh() {
        // Salva gli eventuali elementi selezionati nei filtri prima di ricaricare le liste
        Classroom previousClassroom = getSelectedFilterClassroom();
        Teacher previousTeacher = getSelectedFilterTeacher();

        // Ricarica le liste aggiornate di aule e docenti
        classroomsList = serviceManager.getClassroomOperations().getClassrooms();
        teachersList = serviceManager.getTeacherOperations().getTeachers();

        classroomFilterCombo.getItems().clear();
        for (Classroom c : classroomsList) {
            classroomFilterCombo.getItems().add(c.getId() + " - " + c.getName());
        }

        teacherFilterCombo.getItems().clear();
        for (Teacher t : teachersList) {
            teacherFilterCombo.getItems().add(t.getLastName() + " " + t.getName());
        }

        // Ripristina la selezione nei filtri se l'aula o il docente esistono ancora
        if (previousClassroom != null) {
            int index = classroomsList.indexOf(previousClassroom);
            if (index >= 0) {
                classroomFilterCombo.getSelectionModel().select(index);
            }
        }
        if (previousTeacher != null) {
            int index = teachersList.indexOf(previousTeacher);
            if (index >= 0) {
                teacherFilterCombo.getSelectionModel().select(index);
            }
        }

        // Carica le prenotazioni (già ordinate per data e ora) rispettando gli eventuali filtri attivi
        Classroom activeClassroom = getSelectedFilterClassroom();
        Teacher activeTeacher = getSelectedFilterTeacher();
        List<Reservation> reservations = serviceManager.getReservationOperations()
                .findReservations(activeClassroom, activeTeacher);

        reservationsTable.setItems(FXCollections.observableArrayList(reservations));
        selectedReservation = null;
    }

    /**
     * @brief Restituisce l'oggetto Classroom selezionato nel filtro, oppure null se nessuno.
     */
    private Classroom getSelectedFilterClassroom() {
        int index = classroomFilterCombo.getSelectionModel().getSelectedIndex();
        if (classroomsList == null || index < 0 || index >= classroomsList.size()) {
            return null;
        }
        return classroomsList.get(index);
    }

    /**
     * @brief Restituisce l'oggetto Teacher selezionato nel filtro, oppure null se nessuno.
     */
    private Teacher getSelectedFilterTeacher() {
        int index = teacherFilterCombo.getSelectionModel().getSelectedIndex();
        if (teachersList == null || index < 0 || index >= teachersList.size()) {
            return null;
        }
        return teachersList.get(index);
    }

    /**
     * @brief Restituisce il nome leggibile dell'aula a partire dal suo codice ID.
     */
    private String getClassroomLabel(int classroomId) {
        if (classroomsList != null) {
            for (Classroom c : classroomsList) {
                if (c.getId() == classroomId) {
                    return c.getName() + " (" + c.getBuilding() + ")";
                }
            }
        }
        return "Aula " + classroomId;
    }

    /**
     * @brief Restituisce cognome e nome del docente a partire dalla sua e-mail.
     */
    private String getTeacherLabel(String mailAddr) {
        if (teachersList != null) {
            for (Teacher t : teachersList) {
                if (t.getMailAddr().equals(mailAddr)) {
                    return t.getLastName() + " " + t.getName();
                }
            }
        }
        return mailAddr;
    }
}
