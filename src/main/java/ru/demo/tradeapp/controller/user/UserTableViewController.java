package ru.demo.tradeapp.controller.user;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.InputMethodEvent;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ru.demo.tradeapp.TradeApp;
import ru.demo.tradeapp.model.Unittype;
import ru.demo.tradeapp.model.User;
import ru.demo.tradeapp.service.UserService;
import ru.demo.tradeapp.util.Manager;
import ru.demo.tradeapp.util.PdfExporter;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static ru.demo.tradeapp.util.Manager.*;

public class UserTableViewController implements Initializable {

    private int itemsCount;
    private static final UserService userService = new UserService();

    @FXML
    private Button BtnBack;

    @FXML
    private TableColumn<User, String> TableColumnUserName;

    @FXML
    private TableColumn<User, String> TableColumnFirstName;

    @FXML
    private TableColumn<User, String> TableColumnSecondName;

    @FXML
    private TableColumn<User, String> TableColumnMiddleName;

    @FXML
    private TableColumn<User, String> TableColumnRole;

    @FXML
    private TableColumn<User, String> TableColumnPassword;

    @FXML
    private Button BtnAdd;

    @FXML
    private Button BtnDelete;

    @FXML
    private Button BtnUpdate;

    @FXML
    private Label LabelInfo;
    @FXML
    private Label LabelUser;
    @FXML
    private TextField TextFieldSearch;


    @FXML
    private TableView<User> TableViewUsers;

    @FXML
    void TextFieldSearchAction(ActionEvent event) {
        filterData();
    }

    @FXML
    void MenuItemAddAction(ActionEvent event) {
        currentEditUser = null;
        ShowEditWindow("user/user-edit-view.fxml");
        filterData();
    }

    @FXML
    void MenuItemBackAction(ActionEvent event) {
        Manager.LoadSecondStageScene("order/orders-table-view.fxml","Заказы");
    }


    @FXML
    void MenuItemDeleteAction(ActionEvent event) {
        User user = TableViewUsers.getSelectionModel().getSelectedItem();
        if (!user.getOrders().isEmpty()) {
            ShowErrorMessageBox("Ошибка целостности данных, у данной пользователя есть заказы");
            return;
        }

        Optional<ButtonType> result = ShowConfirmPopup();
        if (result.get() == ButtonType.OK) {
            userService.delete(user);
            filterData();
        }
    }


    @FXML
    void MenuItemUpdateAction(ActionEvent event) {
        User user = TableViewUsers.getSelectionModel().getSelectedItem();
        currentEditUser = user;
        ShowEditWindow("user/user-edit-view.fxml");
        filterData();
    }



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initController();
    }

    public void initController() {
        LabelUser.setText(Manager.currentUser.getFirstName());
        List<User> userList = userService.findAll();
//        userList.add(0, new User(0L, "Все"));
        ObservableList<User> users = FXCollections.observableArrayList(userList);
        TableViewUsers.setItems(users);
        setCellValueFactories();

        filterData();

    }

    void filterData() {
        List<User> users = userService.findAll();
        itemsCount = users.size();

        String searchText = TextFieldSearch.getText();
        if (!searchText.isEmpty()) {
            users = users.stream().filter(user -> user.getUsername().toLowerCase().contains(searchText.toLowerCase())
                    || user.getFirstName().toLowerCase().contains(searchText.toLowerCase())
                    || user.getSecondName().toLowerCase().contains(searchText.toLowerCase())
            ).collect(Collectors.toList());
        }
        TableViewUsers.getItems().clear();
        for (User user : users) {
            TableViewUsers.getItems().add(user);
        }
        int filteredItemsCount = users.size();
        LabelInfo.setText("Всего записей " + filteredItemsCount + " из " + itemsCount);
        TableViewUsers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    }

    private void setCellValueFactories() {
        TableColumnUserName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUsername()));
        TableColumnFirstName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFirstName()));
        TableColumnSecondName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSecondName()));
        TableColumnMiddleName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMiddleName()));
        TableColumnPassword.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPassword()));
        TableColumnRole.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRole().toString()));
    }

    @FXML
    void BtnPrintToPDFAction(ActionEvent event) {
        try {
            List<User> users = userService.findAll(); // Или findAllWithRoles() если реализуете
            List<String[]> data = users.stream()
                    .map(u -> new String[]{
                            u.getUsername(),
                            u.getFirstName(),
                            u.getSecondName(),
                            u.getMiddleName(),
                            u.getPassword(),
                            u.getRole() != null ? u.getRole().getTitle() : "Не назначена"
                    })
                    .collect(Collectors.toList());

            String[] headers = {"Логин", "Имя", "Фамилия", "Отчество", "Пароль", "Роль"};
            PdfExporter.exportToPDF(data, headers, "Список пользователей", Manager.mainStage);
        } catch (Exception e) {
            e.printStackTrace();
            Manager.ShowErrorMessageBox("Ошибка при экспорте в PDF: " + e.getMessage());
        } // ГОТОВО
    }
}
