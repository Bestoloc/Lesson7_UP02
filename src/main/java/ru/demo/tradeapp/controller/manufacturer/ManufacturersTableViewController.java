package ru.demo.tradeapp.controller.manufacturer;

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
import javafx.stage.Modality;
import javafx.stage.Stage;
import ru.demo.tradeapp.TradeApp;
import ru.demo.tradeapp.model.Category;
import ru.demo.tradeapp.model.Manufacturer;
import ru.demo.tradeapp.service.ManufacturerService;
import ru.demo.tradeapp.util.Manager;
import ru.demo.tradeapp.util.PdfExporter;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static ru.demo.tradeapp.util.Manager.*;
import static ru.demo.tradeapp.util.Manager.currentCategory;

public class ManufacturersTableViewController implements Initializable {

    private int itemsCount;
    private ManufacturerService manufacturerService = new ManufacturerService();

    @FXML
    private TableColumn<Manufacturer, String> TableColumnManufacturerId;

    @FXML
    private Button BtnAdd;

    @FXML
    private Button BtnDelete;

    @FXML
    private Button BtnUpdate;

    @FXML
    private TableColumn<Manufacturer, String> TableColumnTitle;
    @FXML
    private Label LabelInfo;
    @FXML
    private Label LabelUser;
    @FXML
    private TextField TextFieldSearch;


    @FXML
    private TableView<Manufacturer> TableViewManufacturers;

    @FXML
    void TextFieldSearchAction(ActionEvent event) {
        filterData();
    }

    @FXML
    void MenuItemAddAction(ActionEvent event) {
        currentManufacturer = null;
        ShowEditWindow("manufacturer/manufacturer-edit-view.fxml");
        filterData();
    }

    @FXML
    void MenuItemBackAction(ActionEvent event) {
        Manager.LoadSecondStageScene("product/products-table-view.fxml", "Товары");
    }


    @FXML
    void MenuItemDeleteAction(ActionEvent event) {
        Manufacturer manufacturer = TableViewManufacturers.getSelectionModel().getSelectedItem();
        if (!manufacturer.getProducts().isEmpty()) {
            ShowErrorMessageBox("Ошибка целостности данных, у данного товара есть зависимые товары");
            return;
        }

        Optional<ButtonType> result = ShowConfirmPopup();
        if (result.get() == ButtonType.OK) {
            manufacturerService.delete(manufacturer);
            filterData();
        }
    }


    @FXML
    void MenuItemUpdateAction(ActionEvent event) {
        Manufacturer manufacturer = TableViewManufacturers.getSelectionModel().getSelectedItem();
        currentManufacturer = manufacturer;
        ShowEditWindow("manufacturer/manufacturer-edit-view.fxml");
        filterData();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initController();
    }

    public void initController() {
        LabelUser.setText(Manager.currentUser.getFirstName());
        List<Manufacturer> manufacturerList = manufacturerService.findAll();
        manufacturerList.add(0, new Manufacturer(0L, "Все"));
        ObservableList<Manufacturer> manufacturers = FXCollections.observableArrayList(manufacturerList);
        TableViewManufacturers.setItems(manufacturers);
        setCellValueFactories();

        filterData();
    }

    void filterData() {
        List<Manufacturer> manufacturer = manufacturerService.findAll();
        itemsCount = manufacturer.size();

        String searchText = TextFieldSearch.getText();
        if (!searchText.isEmpty()) {
            manufacturer = manufacturer.stream().filter(manufacturers -> manufacturers.getTitle().toLowerCase().contains(searchText.toLowerCase())).collect(Collectors.toList());
        }
        TableViewManufacturers.getItems().clear();
        for (Manufacturer manufacturers : manufacturer) {
            TableViewManufacturers.getItems().add(manufacturers);
        }
        int filteredItemsCount = manufacturer.size();
        LabelInfo.setText("Всего записей " + filteredItemsCount + " из " + itemsCount);
        TableViewManufacturers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setCellValueFactories() {
        TableColumnManufacturerId.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getManufacturerId())));
        TableColumnTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    @FXML
    void BtnPrintToPDFAction(ActionEvent event) {
        try {
            List<Manufacturer> manufacturers = manufacturerService.findAll();
            List<String[]> data = manufacturers.stream()
                    .map(m -> new String[]{
                            m.getManufacturerId().toString(),
                            m.getTitle()
                    })
                    .collect(Collectors.toList());

            String[] headers = {"ID", "Наименование"};
            PdfExporter.exportToPDF(data, headers, "Список производителей", Manager.mainStage);
        } catch (Exception e) {
            e.printStackTrace();
            Manager.ShowErrorMessageBox("Ошибка при экспорте в PDF: " + e.getMessage());
        }
    }
}
