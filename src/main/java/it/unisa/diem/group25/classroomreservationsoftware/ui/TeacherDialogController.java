package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @file TeacherDialogController.java
 * @brief Controller della finestra di inserimento/modifica di un docente (IU 2.3).
 *
 * Raccoglie nome, cognome ed e-mail istituzionale (con controllo del formato).
 * In modifica i campi sono precompilati.
 * @author Clemente Meo
 */
public class TeacherDialogController {

    @FXML private TextField nameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;

    private Teacher editingTeacher; // ci permette di capire se siamo in modalità inserimento (== null) o modifica (!= null)
    private Stage stage;
    private Teacher result;

    /**
     * @brief Crea il controller del dialogo.
     *
     * @param[in] teacherToEdit Docente da modificare, oppure null per un nuovo inserimento.
     * @return Istanza configurata di TeacherDialogController.
     */
    public static TeacherDialogController create(Teacher teacherToEdit, Stage ownerStage) {
        try{
            FXMLLoader loader = new FXMLLoader(TeacherDialogController.class.getResource
                ("teacherDialog.fxml"));
            Parent root = loader.load();
            TeacherDialogController controller = loader.getController();

            Scene scene = new Scene(root);
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            ThemeSetter.themeScene(scene);
            
            controller.stage = dialogStage;
            controller.editingTeacher = teacherToEdit;

            if(teacherToEdit != null){
                dialogStage.setTitle("Modifica Docente");
                controller.nameField.setText(teacherToEdit.getName());
                controller.lastNameField.setText(teacherToEdit.getLastName());
                controller.emailField.setText(teacherToEdit.getMailAddr());
                controller.emailField.setDisable(true); // In questo modo, la mail non si può modifcare
            } else {
                dialogStage.setTitle("Nuovo Docente");
            }

            return controller;
        } catch (IOException e){
            DialogHelper.showError("Errore interfaccia", "Impossibile aprire la finestra docente.", ownerStage);
            return null;
        }
    }

    /**
     * @brief Mostra il dialogo (modale) e attende la scelta dell'utente.
     *
     * Campi mancanti o e-mail non valida sono segnalati con DialogHelper::showError.
     *
     * @return Il Teacher compilato se l'utente conferma, null se annulla.
     */
    public Teacher showDialog() {
        result = null;
        if(stage != null){
            stage.showAndWait();
        }
        return result;
    }

    /**
     * @brief Valida i dati inseriti quando l'utente preme Conferma
     */
    @FXML
    private void onConfirm(){
        String name = nameField.getText().trim(); // trim rimuove gli spazi vuoti all'inizio e alla fine della stringa
        String lastName = lastNameField.getText().trim();
        String email;
        
        if (editingTeacher != null) {
            email = editingTeacher.getMailAddr();
        } else {
            email = emailField.getText().trim();
        }

        // Controllo se sono stati inseriti i campi obbligatori
        if(name.isEmpty() || lastName.isEmpty() || email.isEmpty()){
            DialogHelper.showError("Dati mancanti", "Compila tutti i campi obbligatori", this.stage);
            return;
        }

        // Controllo che la mail rispetti il formato "nome@unisa.it"
        if (!email.endsWith("@unisa.it") || email.indexOf('@') <= 0){
            DialogHelper.showError("E-mail non valida", "L'indirizzo e-mail deve terminare con @unisa.it", this.stage);
            return;
        }
        
        if (name.contains(";") || lastName.contains(";") || email.contains(";")) {
           DialogHelper.showError("Carattere non valido", "I campi non possono contenere il carattere ';'.", this.stage);
            return;
        }

        result = new Teacher(name, lastName, email);
        stage.close();
    }

    /**
     * @brief Chiude la finestra senza salvare quando si preme Annulla.
     */
    @FXML
    private void onCancel(){
        result = null;
        stage.close();
    }
}
