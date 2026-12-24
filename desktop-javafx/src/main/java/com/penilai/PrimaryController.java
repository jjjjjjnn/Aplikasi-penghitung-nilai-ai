package com.penilai;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class PrimaryController {

    @FXML
    private Label lblStatus;

    @FXML
    private void handleTestClick() {
        lblStatus.setText("JavaFX berhasil berjalan!");
    }
}