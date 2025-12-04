package ru.demo.tradeapp.controller.supplier;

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
import ru.demo.tradeapp.model.Manufacturer;
import ru.demo.tradeapp.model.Supplier;
import ru.demo.tradeapp.service.SupplierService;
import ru.demo.tradeapp.util.Manager;
import ru.demo.tradeapp.util.PdfExporter;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static ru.demo.tradeapp.util.Manager.*;
import static ru.demo.tradeapp.util.Manager.ShowEditWindow;

public class SuppliersTableViewController implements Initializable {

    private int itemsCount;
    private SupplierService supplierService = new SupplierService();

    @FXML
    private TableColumn<Supplier, String> TableColumnSupplierId;


    @FXML
    private TableColumn<Supplier, String> TableColumnTitle;
    @FXML
    private Label LabelInfo;
    @FXML
    private Label LabelUser;
    @FXML
    private TextField TextFieldSearch;


    @FXML
    private TableView<Supplier> TableViewSuppliers;

    @FXML
    void TextFieldSearchAction(ActionEvent event) {
        filterData();
    }

    @FXML
    void MenuItemAddAction(ActionEvent event) {
        currentSupllier = null;
        ShowEditWindow("supplier/supplier-edit-view.fxml");
        filterData();
    }

    @FXML
    void MenuItemBackAction(ActionEvent event) {
        Manager.LoadSecondStageScene("product/products-table-view.fxml", "Товары");
    }


    @FXML
    void MenuItemDeleteAction(ActionEvent event) {
        Supplier supplier = TableViewSuppliers.getSelectionModel().getSelectedItem();
        if (!supplier.getProducts().isEmpty()) {
            ShowErrorMessageBox("Ошибка целостности данных, у данного поставщика есть зависимые товары");
            return;
        }

        Optional<ButtonType> result = ShowConfirmPopup();
        if (result.get() == ButtonType.OK) {
            supplierService.delete(supplier);
            filterData();
        }
    }


    @FXML
    void MenuItemUpdateAction(ActionEvent event) {
        Supplier supplier = TableViewSuppliers.getSelectionModel().getSelectedItem();
        currentSupllier = supplier;
        ShowEditWindow("supplier/supplier-edit-view.fxml");
        filterData();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initController();
    }

    public void initController() {
        LabelUser.setText(Manager.currentUser.getFirstName());
        List<Supplier> supplierList = supplierService.findAll();
        supplierList.add(0, new Supplier(0L, "Все"));
        ObservableList<Supplier> suppliers = FXCollections.observableArrayList(supplierList);
        TableViewSuppliers.setItems(suppliers);
        setCellValueFactories();

        filterData();
    }

    void filterData() {
        List<Supplier> supplier = supplierService.findAll();
        itemsCount = supplier.size();

        String searchText = TextFieldSearch.getText();
        if (!searchText.isEmpty()) {
            supplier = supplier.stream().filter(suppliers -> suppliers.getTitle().toLowerCase().contains(searchText.toLowerCase())).collect(Collectors.toList());
        }
        TableViewSuppliers.getItems().clear();
        for (Supplier suppliers : supplier) {
            TableViewSuppliers.getItems().add(suppliers);
        }
        int filteredItemsCount = supplier.size();
        LabelInfo.setText("Всего записей " + filteredItemsCount + " из " + itemsCount);
        TableViewSuppliers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setCellValueFactories() {
        TableColumnSupplierId.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getSupplierId())));
        TableColumnTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    @FXML
    void BtnPrintToPDFAction(ActionEvent event) {
        try {
            List<Supplier> suppliers = supplierService.findAll();
            List<String[]> data = suppliers.stream()
                    .map(s -> new String[]{
                            s.getSupplierId().toString(),
                            s.getTitle()
                    })
                    .collect(Collectors.toList());

            String[] headers = {"ID", "Наименование"};
            PdfExporter.exportToPDF(data, headers, "Список поставщиков", Manager.mainStage);
        } catch (Exception e) {
            e.printStackTrace();
            Manager.ShowErrorMessageBox("Ошибка при экспорте в PDF: " + e.getMessage());
        }
    }
}
