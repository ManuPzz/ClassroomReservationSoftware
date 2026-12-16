package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.model.Reservation;
import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @file ReservationDialogController.java
 * @brief Controller della finestra di inserimento di una prenotazione (IU 4.4, CU-12).
 *
 * Raccoglie aula, docente responsabile, tipo e denominazione dell'attività,
 * data, ora di inizio e fine, ed eventuale ricorrenza settimanale con data
 * di fine ricorrenza.
 */
public class ReservationDialogController {

    // Componenti grafici collegati a reservationDialog.fxml tramite fx:id
    @FXML private ComboBox<String> classroomCombo;
    @FXML private ComboBox<String> teacherCombo;
    @FXML private TextField activityTypeField;
    @FXML private TextField activityNameField;
    @FXML private DatePicker datePicker;
    @FXML private TextField startTimeField;
    @FXML private TextField endTimeField;
    @FXML private CheckBox recurringCheckBox;
    @FXML private DatePicker recurrenceEndDatePicker;

    private List<Classroom> classrooms;
    private List<Teacher> teachers;
    private Reservation result;
    private Stage stage;

    /**
     * @brief Crea e configura la finestra modale di inserimento prenotazione.
     *
     * @param[in] classrooms Elenco delle aule selezionabili.
     * @param[in] teachers   Elenco dei docenti selezionabili.
     * @return Istanza configurata di ReservationDialogController, oppure null se il caricamento fallisce.
     */
    public static ReservationDialogController create(List<Classroom> classrooms, List<Teacher> teachers, Stage ownerStage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                ReservationDialogController.class.getResource("reservationDialog.fxml")
            );
            Parent root = loader.load();
            ReservationDialogController controller = loader.getController();

            Scene scene = new Scene(root);
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Nuova Prenotazione");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            ThemeSetter.themeScene(scene);

            controller.stage = dialogStage;
            controller.classrooms = classrooms;
            controller.teachers = teachers;

            // Popola i due menù a tendina con etichette leggibili tramite due semplici cicli for
            if (classrooms != null) {
                for (Classroom c : classrooms) {
                    controller.classroomCombo.getItems().add(
                        c.getId() + " - " + c.getName() + " (" + c.getBuilding() + ")"
                    );
                }
            }
            if (teachers != null) {
                for (Teacher t : teachers) {
                    controller.teacherCombo.getItems().add(
                        t.getLastName() + " " + t.getName() + " (" + t.getMailAddr() + ")"
                    );
                }
            }

            // Impedisce di scrivere testo libero nei DatePicker obbligando l'uso del calendario
            controller.datePicker.setEditable(false);
            controller.recurrenceEndDatePicker.setEditable(false);

            // Stato iniziale: ricorrenza disattivata -> DatePicker fine ricorrenza disabilitato
            controller.recurringCheckBox.setSelected(false);
            controller.recurrenceEndDatePicker.setDisable(true);

            return controller;
        } catch (IOException e) {
            DialogHelper.showError("Errore interfaccia", "Impossibile aprire la finestra prenotazione.", ownerStage);
            return null;
        }
    }

    /**
     * @brief Mostra la finestra modale e attende conferma o annullamento.
     *
     * @return La Reservation compilata se l'utente conferma, null se annulla.
     */
    public Reservation showDialog() {
        result = null;
        if (stage != null) {
            stage.showAndWait();
        }
        return result;
    }

    /**
     * @brief Abilita o disabilita la data di fine ricorrenza quando cambia la CheckBox.
     */
    @FXML
    private void onRecurringToggled() {
        boolean isRecurring = recurringCheckBox.isSelected();
        recurrenceEndDatePicker.setDisable(!isRecurring);
        if (!isRecurring) {
            recurrenceEndDatePicker.setValue(null);
        }
    }

    /**
     * @brief Valida tutti i campi e costruisce l'oggetto Reservation alla pressione di Conferma.
     */
    @FXML
    private void onConfirm() {
        int classIndex = classroomCombo.getSelectionModel().getSelectedIndex();
        int teacherIndex = teacherCombo.getSelectionModel().getSelectedIndex();
        String activityType = activityTypeField.getText().trim();
        String activityName = activityNameField.getText().trim();
        LocalDate date = datePicker.getValue();
        String startText = startTimeField.getText().trim();
        String endText = endTimeField.getText().trim();
        boolean isRecurring = recurringCheckBox.isSelected();
        LocalDate recurrenceEnd = recurrenceEndDatePicker.getValue();

        // 1. Controllo campi obbligatori
        if (classIndex < 0 || teacherIndex < 0
                || activityType.isEmpty() || activityName.isEmpty()
                || date == null || startText.isEmpty() || endText.isEmpty()) {
            DialogHelper.showError("Dati mancanti", "Compila tutti i campi obbligatori della prenotazione.", this.stage);
            return;
        }

        if (activityType.contains(";") || activityName.contains(";")) {
            DialogHelper.showError("Carattere non valido", "Tipo e denominazione attività non possono contenere il carattere ';'.", this.stage);
            return;
        }

        // 2. Conversione e controllo degli orari (formato HH:mm)
        LocalTime startTime;
        LocalTime endTime;
        try {
            startTime = LocalTime.parse(startText);
            endTime = LocalTime.parse(endText);
        } catch (DateTimeParseException e) {
            DialogHelper.showError("Orario non valido", "Inserisci gli orari nel formato HH:mm (es. 09:00).", this.stage);
            return;
        }

        if (!endTime.isAfter(startTime)) {
            DialogHelper.showError("Orario non valido", "L'ora di fine deve essere successiva all'ora di inizio.", this.stage);
            return;
        }

        // 3. Controllo data fine ricorrenza (solo se la ricorrenza settimanale è spuntata)
        if (isRecurring) {
            if (recurrenceEnd == null) {
                DialogHelper.showError("Data mancante", "Seleziona la data di fine ricorrenza.", this.stage);
                return;
            }
            if (recurrenceEnd.isBefore(date)) {
                DialogHelper.showError("Data non valida", "La data di fine ricorrenza non può precedere la data iniziale.", this.stage);
                return;
            }
        }

        // 4. Recupera gli oggetti Classroom e Teacher corrispondenti agli indici selezionati
        Classroom selectedClassroom = classrooms.get(classIndex);
        Teacher selectedTeacher = teachers.get(teacherIndex);

        int groupId = isRecurring ? (int) (System.currentTimeMillis() % 1000000000L) : 0;

        result = new Reservation(
            0,                                  // id (assegnato automaticamente da ReservationsArchiveManager)
            groupId,                            // groupId (0 se singola, univoco per serie se ricorrente)
            selectedClassroom.getId(),          // classroomID
            selectedTeacher.getMailAddr(),      // teacherMailAddr
            activityName,                       // activityName
            activityType,                       // activityType
            date,                               // reservationDate
            startTime,                          // startTime
            endTime,                            // endTime
            isRecurring,                        // weekRecurrence
            isRecurring ? recurrenceEnd : null  // weekRecurrenceEndDate
        );
        stage.close();
    }

    /**
     * @brief Chiude il dialogo senza salvare alla pressione di Annulla.
     */
    @FXML
    private void onCancel() {
        result = null;
        stage.close();
    }
}