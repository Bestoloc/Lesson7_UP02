package ru.demo.tradeapp.controller.status;


import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import ru.demo.tradeapp.model.Category;
import ru.demo.tradeapp.model.Status;
import ru.demo.tradeapp.service.CategoryService;
import ru.demo.tradeapp.service.StatusService;
import ru.demo.tradeapp.util.Manager;
import ru.demo.tradeapp.util.PdfExporter;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static ru.demo.tradeapp.util.Manager.*;

public class StatusTableViewController implements Initializable {

    @FXML
    private MenuItem MenuItemAdd;

    @FXML
    private MenuItem MenuItemBack;

    @FXML
    private MenuItem MenuItemDelete;


    @FXML
    private MenuItem MenuItemUpdate;


    @FXML
    private Label LabelInfo;

    @FXML
    private Label LabelUser;

    @FXML
    private TableColumn<Status, String> TableColumnId;

    @FXML
    private TableColumn<Status, String> TableColumnTitle;

    @FXML
    private TableView<Status> TableViewStatuses;

    @FXML
    private TextField TextFieldSearch;
    private int itemsCount;
    private StatusService statusService = new StatusService();


    @FXML
    void TextFieldSearchAction(ActionEvent event) {
        filterData();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initController();
    }

    public void initController() {
        LabelUser.setText("Вы вошли как " + currentUser.getSecondName() + " " + Manager.currentUser.getFirstName());
        setCellValueFactories();

        filterData();
    }

    void filterData() {
        List<Status> statuses = statusService.findAll();
        itemsCount = statuses.size();

        String searchText = TextFieldSearch.getText();
        if (!searchText.isEmpty()) {
            statuses = statuses.stream().filter(status -> status.getTitle().toLowerCase().contains(searchText.toLowerCase())).collect(Collectors.toList());
        }
        TableViewStatuses.getItems().clear();
        for (Status status : statuses) {
            TableViewStatuses.getItems().add(status);
        }

        int filteredItemsCount = statuses.size();
        LabelInfo.setText("Всего записей " + filteredItemsCount + " из " + itemsCount);
        TableViewStatuses.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setCellValueFactories() {

        TableColumnId.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatusId().toString()));
        TableColumnTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    @FXML
    void MenuItemAddAction(ActionEvent event) {
        currentStatus = null;
        ShowEditWindow("status/status-edit-view.fxml");
        filterData();
    }

    @FXML
    void MenuItemBackAction(ActionEvent event) {
        Manager.LoadSecondStageScene("order/orders-table-view.fxml", "Заказы");
    }


    @FXML
    void MenuItemDeleteAction(ActionEvent event) {
        Status status = TableViewStatuses.getSelectionModel().getSelectedItem();
        if (!status.getOrders().isEmpty()) {
            ShowErrorMessageBox("Ошибка целостности данных, у данного статуса есть зависимые заказы");
            return;
        }

        Optional<ButtonType> result = ShowConfirmPopup();
        if (result.get() == ButtonType.OK) {
            statusService.delete(status);
            filterData();
        }
    }

    @FXML
    void MenuItemUpdateAction(ActionEvent event) {
        Status status = TableViewStatuses.getSelectionModel().getSelectedItem();
        currentStatus = status;
        ShowEditWindow("status/status-edit-view.fxml");
        filterData();
    }

    @FXML
    void BtnPrintToPDFAction(ActionEvent event) {
        try {
            List<Status> statuses = statusService.findAll();
            List<String[]> data = statuses.stream()
                    .map(s -> new String[]{
                            s.getStatusId().toString(),
                            s.getTitle()
                    })
                    .collect(Collectors.toList());

            String[] headers = {"ID", "Наименование"};
            PdfExporter.exportToPDF(data, headers, "Список статусов", Manager.mainStage);
        } catch (Exception e) {
            e.printStackTrace();
            Manager.ShowErrorMessageBox("Ошибка при экспорте в PDF: " + e.getMessage());
        }
    }
}