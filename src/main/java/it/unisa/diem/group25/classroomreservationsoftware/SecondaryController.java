package it.unisa.diem.group25.classroomreservationsoftware;

import java.io.IOException;

import it.unisa.diem.group25.classroomreservationsoftware.model.App;
import javafx.fxml.FXML;

public class SecondaryController {

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}