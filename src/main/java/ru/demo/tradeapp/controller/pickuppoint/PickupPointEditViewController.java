package ru.demo.tradeapp.controller.pickuppoint;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.demo.tradeapp.model.PickupPoint;
import ru.demo.tradeapp.model.Role;
import ru.demo.tradeapp.service.PickupPointService;
import ru.demo.tradeapp.service.RoleService;
import ru.demo.tradeapp.util.Manager;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ru.demo.tradeapp.util.Manager.MessageBox;

public class PickupPointEditViewController implements Initializable {
    @FXML
    private Button BtnSave;
    @FXML
    private Button BtnCancel;
    private PickupPointService pickupPointService = new PickupPointService();

    @FXML
    private TextField TextFieldTitle;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (Manager.currentPickupPoint != null) {
            TextFieldTitle.setText(Manager.currentPickupPoint.getTitle());
        } else {
            Manager.currentPickupPoint = new PickupPoint();
        }
    }

    @FXML
    void BtnCancelAction(ActionEvent event) {
        Stage stage = (Stage) BtnCancel.getScene().getWindow();
        stage.close();
    }

    @FXML
    void BtnSaveAction(ActionEvent event) throws IOException {
        String error = checkFields().toString();
        if (!error.isEmpty()) {
            MessageBox("Ошибка", "Заполните поля", error, Alert.AlertType.ERROR);
            return;
        }
        Manager.currentPickupPoint.setTitle(TextFieldTitle.getText());
        if (Manager.currentPickupPoint.getPickupPointId() == null) {
            Manager.currentPickupPoint.setTitle(TextFieldTitle.getText());
            pickupPointService.save(Manager.currentPickupPoint);
            MessageBox("Информация", "", "Данные сохранены успешно", Alert.AlertType.INFORMATION);
        } else {
            pickupPointService.update(Manager.currentPickupPoint);
            MessageBox("Информация", "", "Данные обновлены успешно", Alert.AlertType.INFORMATION);
        }
        BtnCancelAction(event);
    }

    StringBuilder checkFields() {
        StringBuilder error = new StringBuilder();
        if (TextFieldTitle.getText().isEmpty()) {
            error.append("Укажите название\n");
        }
        return error;
    }
}
