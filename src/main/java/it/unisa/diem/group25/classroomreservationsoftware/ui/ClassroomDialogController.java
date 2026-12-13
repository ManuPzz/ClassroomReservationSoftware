package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveReadException;
import it.unisa.diem.group25.classroomreservationsoftware.archive.BuildingConfigReader;
import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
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
 * Raccoglie codice identificativo, nome, capienza e, tramite menù a tendina,
 * edificio e piano scelti tra quelli censiti. In modifica i campi sono precompilati.
 * @author Clemente Meo
 */
public class ClassroomDialogController {

    private static final String BUILDING_CONFIG_PATH = "data/buildings.txt";

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> buildingCombo;
    @FXML private ComboBox<String> floorCombo;
    @FXML private TextField capacityField;

    private Classroom editingClassroom;
    private Stage stage;
    private Classroom result;
    private Map<String, List<Integer>> buildingConfig;

    /**
     * @brief Crea il controller del dialogo.
     *
     * @param[in] classroomToEdit Aula da modificare, oppure null per un nuovo inserimento.
     * @return Istanza configurata di ClassroomDialogController, oppure null se si verifica un errore.
     */
    public static ClassroomDialogController create(Classroom classroomToEdit) {
        try {
            // Carica il file grafico
            FXMLLoader loader = new FXMLLoader(ClassroomDialogController.class.getResource("classroomDialog.fxml"));
            Parent root = loader.load();
            ClassroomDialogController controller = loader.getController();

            // Crea la finestra modale
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));

            controller.stage = dialogStage;
            controller.editingClassroom = classroomToEdit;

            // Carica gli edifici dal file di configurazione (con dati di riserva se il file manca)
            try {
                BuildingConfigReader reader = new BuildingConfigReader(Paths.get(BUILDING_CONFIG_PATH));
                controller.buildingConfig = reader.loadBuildingConfig();
            } catch (ArchiveReadException | UnsupportedOperationException e) {
                controller.buildingConfig = null;
            }
            if (controller.buildingConfig == null || controller.buildingConfig.isEmpty()) {
                controller.buildingConfig = new LinkedHashMap<>();
                controller.buildingConfig.put("Edificio F2", Arrays.asList(0, 1, 2));
                controller.buildingConfig.put("Edificio F3", Arrays.asList(0, 1, 2));
            }
            controller.buildingCombo.setItems(
                FXCollections.observableArrayList(controller.buildingConfig.keySet())
            );

            // Se siamo in modifica (dentro l'if), precompila i campi e blocca il codice aula
            if (classroomToEdit != null) {
                dialogStage.setTitle("Modifica Aula");
                controller.idField.setText(String.valueOf(classroomToEdit.getId()));
                controller.idField.setDisable(true);
                controller.nameField.setText(classroomToEdit.getName());
                controller.buildingCombo.setValue(classroomToEdit.getBuilding());
                controller.onBuildingSelected();
                controller.floorCombo.setValue(floorToLabel(classroomToEdit.getFloor()));
                controller.capacityField.setText(String.valueOf(classroomToEdit.getCapacity()));
            } else {
                dialogStage.setTitle("Nuova Aula");
            }

            return controller;
        } catch (IOException e) {
            DialogHelper.showError("Errore interfaccia", "Impossibile aprire la finestra aula.");
            return null;
        }
    }

    /**
     * @brief Mostra il dialogo (modale) e attende la scelta dell'utente.
     *
     * @return La Classroom compilata se l'utente conferma, null se annulla.
     */
    public Classroom showDialog() {
        // Apre la finestra di dialogo, mette in pausa il chiamante finché l'utente non chiude il form
        // e restituisce l'oggetto Classroom salvato in result (oppure null se si annulla)
        result = null;
        if (stage != null) {
            stage.showAndWait();
        }
        return result;
    }

    /**
     * @brief Aggiorna i piani disponibili quando l'utente sceglie un edificio dal menù.
     */
    @FXML
    private void onBuildingSelected() {
        /* Collegato al menù a tendina degli edifici, ogni volta che l'utente sceglie un edificio, 
           svuota il secondo menù e lo riempe con le etichette dei piani associati a quell'edificio.
           (convertite tramite floorToLaber)
        */

        String selectedBuilding = buildingCombo.getValue();
        floorCombo.getItems().clear();
        floorCombo.setValue(null);

        if (selectedBuilding != null && buildingConfig.containsKey(selectedBuilding)) {
            List<Integer> floors = buildingConfig.get(selectedBuilding);
            for (int floor : floors) {
                floorCombo.getItems().add(floorToLabel(floor));
            }
        }
    }

    /**
     * @brief Valida i dati inseriti quando l'utente preme Conferma.
     */
    @FXML
    private void onConfirm() {
        // Questo metodo è collegato al pulsante Conferma.
        // Qui legge i campi obbligatori
        String idText = idField.getText().trim();
        String name = nameField.getText().trim();
        String building = buildingCombo.getValue();
        String floorLabel = floorCombo.getValue();
        String capacityText = capacityField.getText().trim();

        // Verifica che i campi obbligatori siano inseriti
        if (idText.isEmpty() || name.isEmpty() || building == null || floorLabel == null || capacityText.isEmpty()) {
            DialogHelper.showError("Dati mancanti", "Compila tutti i campi obbligatori.");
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
            DialogHelper.showError("Formato non valido", "Codice aula e capienza devono essere numeri interi.");
            return;
        }

        if (id <= 0 || capacity <= 0) {
            DialogHelper.showError("Valori non validi", "Codice aula e capienza devono essere maggiori di zero.");
            return;
        }
        // Se è tutto ok, converte l'etichetta del piano nel rispettivo intero, crea l'oggetto Classroom in result e chiude la finestra.
        int floor = labelToFloor(floorLabel);
        result = new Classroom(id, name, building, floor, capacity);
        stage.close();
    }

    /**
     * @brief Chiude la finestra senza salvare quando l'utente preme Annulla.
     */
    @FXML
    private void onCancel() {
        // Imposta result a null e chiude senza salvare
        result = null;
        stage.close();
    }


    // questi due metodi sono da supporto per tradurre il numero del piano nella dicitura "Piano terra", 1° piano,..., "n"° piano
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
