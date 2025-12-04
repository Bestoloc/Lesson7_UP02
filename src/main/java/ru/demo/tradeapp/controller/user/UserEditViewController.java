package ru.demo.tradeapp.controller.user;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.demo.tradeapp.model.Category;
import ru.demo.tradeapp.model.Role;
import ru.demo.tradeapp.model.Supplier;
import ru.demo.tradeapp.model.User;
import ru.demo.tradeapp.service.RoleService;
import ru.demo.tradeapp.service.UserService;
import ru.demo.tradeapp.util.Manager;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import static ru.demo.tradeapp.util.Manager.MessageBox;
import static ru.demo.tradeapp.util.Manager.currentEditUser;

public class UserEditViewController implements Initializable {
    boolean imageLoaded = false;
    @FXML
    private Button BtnCancel;
    @FXML
    private Button BtnLoadImage;
    @FXML
    private Button BtnSave;
    private UserService userService = new UserService();
    private RoleService roleService = new RoleService();

    @FXML
    private TextField TextFieldUserName;

    @FXML
    private TextField TextFieldFirstName;

    @FXML
    private TextField TextFieldSecondName;

    @FXML
    private TextField TextFieldMiddleName;

    @FXML
    private TextField TextFieldPassword;
    @FXML
    private ComboBox<Role> ComboBoxRole;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        ComboBoxRole.setItems(FXCollections.observableArrayList(roleService.findAll()));
        if (Manager.currentEditUser != null) {
            TextFieldUserName.setEditable(false);
            TextFieldUserName.setText(currentEditUser.getUsername());
            TextFieldFirstName.setText(currentEditUser.getFirstName());
            TextFieldSecondName.setText(currentEditUser.getSecondName());
            TextFieldMiddleName.setText(currentEditUser.getMiddleName());
            TextFieldPassword.setText(currentEditUser.getPassword());
            ComboBoxRole.setValue(currentEditUser.getRole());
        } else {
            currentEditUser = new User();
        }
    }

    @FXML
    void BtnCancelAction(ActionEvent event) {
        Stage stage = (Stage) BtnCancel.getScene().getWindow();
        // do what you have to do
        stage.close();
    }

    @FXML
    void BtnSaveAction(ActionEvent event) throws IOException {
        String error = checkFields().toString();
        if (!error.isEmpty()) {
            MessageBox("Ошибка", "Заполните поля", error, Alert.AlertType.ERROR);
            return;
        }
        currentEditUser.setFirstName(TextFieldFirstName.getText());
        currentEditUser.setSecondName(TextFieldSecondName.getText());
        currentEditUser.setMiddleName(TextFieldMiddleName.getText());
        currentEditUser.setPassword(TextFieldPassword.getText());
        currentEditUser.setRole(ComboBoxRole.getValue());
        if (currentEditUser.getUsername() == null) {
            currentEditUser.setUsername(TextFieldUserName.getText());
            userService.save(currentEditUser);
            MessageBox("Информация", "", "Данные сохранены успешно", Alert.AlertType.INFORMATION);
        } else {
            userService.update(currentEditUser);
            MessageBox("Информация", "", "Данные обновлены успешно", Alert.AlertType.INFORMATION);
        }
    }

    StringBuilder checkFields() {
        StringBuilder error = new StringBuilder();
        if (TextFieldUserName.getText().isEmpty()) {
            error.append("Укажите логин пользователя\n");
        }
        if (TextFieldFirstName.getText().isEmpty()) {
            error.append("Укажите имя пользователя\n");
        }
        if (TextFieldSecondName.getText().isEmpty()) {
            error.append("Укажите фамилию пользователя\n");
        }
        if (TextFieldMiddleName.getText().isEmpty()) {
            error.append("Укажите отчество пользователя\n");
        }
        if (TextFieldPassword.getText().isEmpty()) {
            error.append("Укажите пароль\n");
        }

        return error;
    }
}
