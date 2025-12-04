package ru.demo.tradeapp.controller.supplier;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.demo.tradeapp.model.Supplier;
import ru.demo.tradeapp.service.SupplierService;
import ru.demo.tradeapp.util.Manager;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ru.demo.tradeapp.util.Manager.MessageBox;

public class SupplierEditViewController implements Initializable {
    boolean imageLoaded = false;
    @FXML
    private Button BtnCancel;
    @FXML
    private Button BtnLoadImage;
    @FXML
    private Button BtnSave;
    private SupplierService supplierService = new SupplierService();

    @FXML
    private TextField TextFieldTitle;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        if (Manager.currentSupllier != null) {
            TextFieldTitle.setText(Manager.currentSupllier.getTitle());
        } else {
            Manager.currentSupllier = new Supplier();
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
        Manager.currentSupllier.setTitle(TextFieldTitle.getText());
        if (Manager.currentSupllier.getSupplierId() == null) {
            Manager.currentSupllier.setTitle(TextFieldTitle.getText());
            supplierService.save(Manager.currentSupllier);
            MessageBox("Информация", "", "Данные сохранены успешно", Alert.AlertType.INFORMATION);
        } else {
            supplierService.update(Manager.currentSupllier);
            MessageBox("Информация", "", "Данные обновлены успешно", Alert.AlertType.INFORMATION);
        }
        BtnCancelAction(event);
    }

    StringBuilder checkFields() {
        StringBuilder error = new StringBuilder();
        if (TextFieldTitle.getText().isEmpty()) {
            error.append("Укажите имя поставщика\n");
        }
        return error;
    }
}
