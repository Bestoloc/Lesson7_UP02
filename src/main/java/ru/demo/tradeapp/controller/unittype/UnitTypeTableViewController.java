package ru.demo.tradeapp.controller.unittype;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import ru.demo.tradeapp.model.Unittype;
import ru.demo.tradeapp.service.UnittypeService;
import ru.demo.tradeapp.util.Manager;
import ru.demo.tradeapp.util.PdfExporter;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static ru.demo.tradeapp.util.Manager.*;

public class UnitTypeTableViewController implements Initializable {

    private int itemsCount;
    private UnittypeService unittypeService = new UnittypeService();

    @FXML
    private TableColumn<Unittype, String> TableColumnUnittypeId;


    @FXML
    private TableColumn<Unittype, String> TableColumnTitle;
    @FXML
    private Label LabelInfo;
    @FXML
    private Label LabelUser;
    @FXML
    private TextField TextFieldSearch;


    @FXML
    private TableView<Unittype> TableViewUnittypes;

    @FXML
    void TextFieldSearchAction(ActionEvent event) {
        filterData();
    }

    @FXML
    void MenuItemAddAction(ActionEvent event) {
        currentUnittype = null;
        ShowEditWindow("unittype/unittype-edit-view.fxml");
        filterData();
    }

    @FXML
    void MenuItemBackAction(ActionEvent event) {
        Manager.LoadSecondStageScene("product/products-table-view.fxml", "Товары");
    }


    @FXML
    void MenuItemDeleteAction(ActionEvent event) {
        Unittype unittype = TableViewUnittypes.getSelectionModel().getSelectedItem();
        if (!unittype.getProducts().isEmpty()) {
            ShowErrorMessageBox("Ошибка целостности данных, у данной единицы измерения есть зависимые товары");
            return;
        }

        Optional<ButtonType> result = ShowConfirmPopup();
        if (result.get() == ButtonType.OK) {
            unittypeService.delete(unittype);
            filterData();
        }
    }


    @FXML
    void MenuItemUpdateAction(ActionEvent event) {
        Unittype unittype = TableViewUnittypes.getSelectionModel().getSelectedItem();
        currentUnittype = unittype;
        ShowEditWindow("unittype/unittype-edit-view.fxml");
        filterData();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initController();
    }

    public void initController() {
        LabelUser.setText(Manager.currentUser.getFirstName());
        List<Unittype> unittypeList = unittypeService.findAll();
        unittypeList.add(0, new Unittype(0L, "Все"));
        ObservableList<Unittype> unittypes = FXCollections.observableArrayList(unittypeList);
        TableViewUnittypes.setItems(unittypes);
        setCellValueFactories();

        filterData();
    }

    void filterData() {
        List<Unittype> unittype = unittypeService.findAll();
        itemsCount = unittype.size();

        String searchText = TextFieldSearch.getText();
        if (!searchText.isEmpty()) {
            unittype = unittype.stream().filter(unittypes -> unittypes.getTitle().toLowerCase().contains(searchText.toLowerCase())).collect(Collectors.toList());
        }
        TableViewUnittypes.getItems().clear();
        for (Unittype unittypes : unittype) {
            TableViewUnittypes.getItems().add(unittypes);
        }
        int filteredItemsCount = unittype.size();
        LabelInfo.setText("Всего записей " + filteredItemsCount + " из " + itemsCount);
        TableViewUnittypes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setCellValueFactories() {
        TableColumnUnittypeId.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getUnittypeId())));
        TableColumnTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    @FXML
    void BtnPrintToPDFAction(ActionEvent event) {
        try {
            List<Unittype> unittypes = unittypeService.findAll();
            List<String[]> data = unittypes.stream()
                    .map(u -> new String[]{
                            u.getUnittypeId().toString(),
                            u.getTitle()
                    })
                    .collect(Collectors.toList());

            String[] headers = {"ID", "Наименование"};
            PdfExporter.exportToPDF(data, headers, "Список единиц измерения", Manager.mainStage);
        } catch (Exception e) {
            e.printStackTrace();
            Manager.ShowErrorMessageBox("Ошибка при экспорте в PDF: " + e.getMessage());
        }
    }
}
