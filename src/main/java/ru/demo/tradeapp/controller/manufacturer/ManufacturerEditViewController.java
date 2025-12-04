package ru.demo.tradeapp.controller.manufacturer;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.demo.tradeapp.model.Manufacturer;
import ru.demo.tradeapp.service.ManufacturerService;
import ru.demo.tradeapp.util.Manager;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ru.demo.tradeapp.util.Manager.MessageBox;

public class ManufacturerEditViewController implements Initializable {
    boolean imageLoaded = false;
    @FXML
    private Button BtnCancel;
    @FXML
    private Button BtnLoadImage;
    @FXML
    private Button BtnSave;
    private ManufacturerService manufacturerService = new ManufacturerService();

    @FXML
    private TextField TextFieldTitle;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (Manager.currentManufacturer != null) {
            TextFieldTitle.setText(Manager.currentManufacturer.getTitle());
        } else {
            Manager.currentManufacturer = new Manufacturer();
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
        Manager.currentManufacturer.setTitle(TextFieldTitle.getText());
        if (Manager.currentManufacturer.getManufacturerId() == null) {
            Manager.currentManufacturer.setTitle(TextFieldTitle.getText());
            manufacturerService.save(Manager.currentManufacturer);
            MessageBox("Информация", "", "Данные сохранены успешно", Alert.AlertType.INFORMATION);
        } else {
            manufacturerService.update(Manager.currentManufacturer);
            MessageBox("Информация", "", "Данные обновлены успешно", Alert.AlertType.INFORMATION);
        }
        BtnCancelAction(event);
    }

    StringBuilder checkFields() {
        StringBuilder error = new StringBuilder();
        if (TextFieldTitle.getText().isEmpty()) {
            error.append("Укажите имя производителя\n");
        }
        return error;
    }
}
