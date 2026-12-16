package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @file ClassroomDialogController.java
 * @brief Controller della finestra di inserimento/modifica di un'aula (IU 3.3).
 *
 * Raccoglie codice identificativo, nome, edificio, piano e capienza.
 * In modifica i campi sono precompilati e il codice aula non è modificabile.
 * @author Clemente Meo
 */
public class ClassroomDialogController {

    private static final List<Integer> DEFAULT_FLOORS = Arrays.asList(0, 1, 2, 3, 4, 5);

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField buildingField;
    @FXML private ComboBox<String> floorCombo;
    @FXML private TextField capacityField;

    private Classroom editingClassroom;
    private Stage stage;
    private Classroom result;

    /**
     * @brief Crea il controller del dialogo.
     *
     * @param[in] classroomToEdit Aula da modificare, oppure null per un nuovo inserimento.
     * @return Istanza configurata di ClassroomDialogController, oppure null se si verifica un errore.
     */
    public static ClassroomDialogController create(Classroom classroomToEdit, Stage ownerStage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                ClassroomDialogController.class.getResource("classroomDialog.fxml")
            );
            Parent root = loader.load();
            ClassroomDialogController controller = loader.getController();

            Scene scene = new Scene(root);
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            ThemeSetter.themeScene(scene);

            controller.stage = dialogStage;
            controller.editingClassroom = classroomToEdit;

            // Popola il menù a tendina dei piani
            for (int floor : DEFAULT_FLOORS) {
                controller.floorCombo.getItems().add(floorToLabel(floor));
            }

            // Se siamo in modifica, precompila i campi e blocca il codice aula
            if (classroomToEdit != null) {
                dialogStage.setTitle("Modifica Aula");
                controller.idField.setText(String.valueOf(classroomToEdit.getId()));
                controller.idField.setDisable(true);
                controller.nameField.setText(classroomToEdit.getName());
                controller.buildingField.setText(classroomToEdit.getBuilding());

                String floorLabel = floorToLabel(classroomToEdit.getFloor());
                if (!controller.floorCombo.getItems().contains(floorLabel)) {
                    controller.floorCombo.getItems().add(floorLabel);
                }
                controller.floorCombo.setValue(floorLabel);

                controller.capacityField.setText(String.valueOf(classroomToEdit.getCapacity()));
            } else {
                dialogStage.setTitle("Nuova Aula");
            }

            return controller;
        } catch (IOException e) {
            DialogHelper.showError("Errore interfaccia", "Impossibile aprire la finestra aula.", ownerStage);
            return null;
        }
    }

    /**
     * @brief Mostra il dialogo (modale) e attende la scelta dell'utente.
     *
     * @return La Classroom compilata se l'utente conferma, null se annulla.
     */
    public Classroom showDialog() {
        result = null;
        if (stage != null) {
            stage.showAndWait();
        }
        return result;
    }

    /**
     * @brief Valida i dati inseriti quando l'utente preme Conferma.
     */
    @FXML
    private void onConfirm() {
        String idText = idField.getText().trim();
        String name = nameField.getText().trim();
        String building = buildingField.getText().trim();
        String floorLabel = floorCombo.getValue();
        String capacityText = capacityField.getText().trim();

        // Verifica che tutti i campi obbligatori siano compilati
        if (idText.isEmpty() || name.isEmpty() || building.isEmpty() || floorLabel == null || capacityText.isEmpty()) {
            DialogHelper.showError("Dati mancanti", "Compila tutti i campi obbligatori.", this.stage);
            return;
        }

        if (name.contains(";") || building.contains(";")) {
           DialogHelper.showError("Carattere non valido", "Nome ed edificio non possono contenere il carattere ';'.", this.stage);
           return;
        }

        int id;
        int capacity;
        try {
            if (editingClassroom != null) {
                id = editingClassroom.getId();
            } else {
                id = Integer.parseInt(idText);
            }
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException e) {
            DialogHelper.showError("Formato non valido", "Codice aula e capienza devono essere numeri interi.", this.stage);
            return;
        }

        if (id <= 0 || capacity <= 0) {
            DialogHelper.showError("Valori non validi", "Codice aula e capienza devono essere maggiori di zero.", this.stage);
            return;
        }

        int floor = labelToFloor(floorLabel);
        result = new Classroom(id, name, building, floor, capacity);
        stage.close();
    }

    /**
     * @brief Chiude la finestra senza salvare quando l'utente preme Annulla.
     */
    @FXML
    private void onCancel() {
        result = null;
        stage.close();
    }

    /**
     * @brief Converte il numero del piano nell'etichetta da mostrare ("Piano terra", "1° piano", ..., "n° piano").
     */
    private static String floorToLabel(int floor) {
        if (floor == 0) {
            return "Piano terra";
        }
        return floor + "° piano";
    }

    /**
     * @brief Converte l'etichetta selezionata nel menù nel corrispondente numero intero.
     */
    private static int labelToFloor(String label) {
        if ("Piano terra".equals(label)) {
            return 0;
        }
        return Integer.parseInt(label.replace("° piano", ""));
    }
}