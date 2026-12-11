package it.unisa.diem.group25.classroomreservationsoftware;

import java.io.IOException;

import it.unisa.diem.group25.classroomreservationsoftware.model.App;
import javafx.fxml.FXML;

public class PrimaryController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }
}
