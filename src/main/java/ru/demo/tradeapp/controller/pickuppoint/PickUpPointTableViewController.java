package ru.demo.tradeapp.controller.pickuppoint;


import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import ru.demo.tradeapp.model.PickupPoint;
import ru.demo.tradeapp.model.Role;
import ru.demo.tradeapp.service.PickupPointService;
import ru.demo.tradeapp.service.RoleService;
import ru.demo.tradeapp.util.Manager;
import ru.demo.tradeapp.util.PdfExporter;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static ru.demo.tradeapp.util.Manager.*;

public class PickUpPointTableViewController implements Initializable {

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
    private TableColumn<PickupPoint, String> TableColumnId;

    @FXML
    private TableColumn<PickupPoint, String> TableColumnTitle;

    @FXML
    private TableView<PickupPoint> TableViewPickupPoints;

    @FXML
    private TextField TextFieldSearch;
    private int itemsCount;
    private PickupPointService pickupPointService = new PickupPointService();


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
        List<PickupPoint> items = pickupPointService.findAll();
        itemsCount = items.size();

        String searchText = TextFieldSearch.getText();
        if (!searchText.isEmpty()) {
            items = items.stream().filter(item -> item.getTitle().toLowerCase().contains(searchText.toLowerCase())).collect(Collectors.toList());
        }
        TableViewPickupPoints.getItems().clear();
        for (PickupPoint pickupPoint : items) {
            TableViewPickupPoints.getItems().add(pickupPoint);
        }

        int filteredItemsCount = items.size();
        LabelInfo.setText("Всего записей " + filteredItemsCount + " из " + itemsCount);
        TableViewPickupPoints.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setCellValueFactories() {

        TableColumnId.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPickupPointId().toString()));
        TableColumnTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    @FXML
    void MenuItemAddAction(ActionEvent event) {
        currentPickupPoint = null;
        ShowEditWindow("pickuppoint/pickuppoint-edit-view.fxml");
        filterData();
    }

    @FXML
    void MenuItemBackAction(ActionEvent event) {
        Manager.LoadSecondStageScene("order/orders-table-view.fxml", "Заказы");
    }


    @FXML
    void MenuItemDeleteAction(ActionEvent event) {
        PickupPoint pickupPoint = TableViewPickupPoints.getSelectionModel().getSelectedItem();
        if (!pickupPoint.getOrders().isEmpty()) {
            ShowErrorMessageBox("Ошибка целостности данных, у данного роли есть зависимые пользователи");
            return;
        }

        Optional<ButtonType> result = ShowConfirmPopup();
        if (result.get() == ButtonType.OK) {
            pickupPointService.delete(pickupPoint);
            filterData();
        }
    }

    @FXML
    void MenuItemUpdateAction(ActionEvent event) {
        PickupPoint pickupPoint = TableViewPickupPoints.getSelectionModel().getSelectedItem();
        currentPickupPoint = pickupPoint;
        ShowEditWindow("pickuppoint/pickuppoint-edit-view.fxml");
        filterData();
    }

    @FXML
    void BtnPrintToPDFAction(ActionEvent event) {
        try {
            List<PickupPoint> pickupPoints = pickupPointService.findAll();
            List<String[]> data = pickupPoints.stream()
                    .map(p -> new String[]{
                            p.getPickupPointId().toString(),
                            p.getTitle()
                    })
                    .collect(Collectors.toList());

            String[] headers = {"ID", "Наименование"};
            PdfExporter.exportToPDF(data, headers, "Список пунктов выдачи", Manager.mainStage);
        } catch (Exception e) {
            e.printStackTrace();
            Manager.ShowErrorMessageBox("Ошибка при экспорте в PDF: " + e.getMessage());
        }
    }
}
