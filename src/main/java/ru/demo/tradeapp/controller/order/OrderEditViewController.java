package ru.demo.tradeapp.controller.order;

import com.itextpdf.text.DocumentException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import ru.demo.tradeapp.model.*;
import ru.demo.tradeapp.service.*;
import ru.demo.tradeapp.util.Basket;
import ru.demo.tradeapp.util.Item;
import ru.demo.tradeapp.util.Manager;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;

import static ru.demo.tradeapp.util.Manager.*;
import static ru.demo.tradeapp.util.Manager.mainBasket;

public class OrderEditViewController implements Initializable {


    PickupPointService pickupPointService = new PickupPointService();
    StatusService statusService = new StatusService();
    OrderService orderService = new OrderService();
    ProductService productService = new ProductService();
    OrderProductService orderProductService = new OrderProductService();

    @FXML
    private Button BtnOk;

    @FXML
    private Button BtnPrintToPDF;

    @FXML
    private ComboBox<PickupPoint> ComboBoxPickupPoint;

    @FXML
    private ComboBox<Status> ComboStatus;

    @FXML
    private DatePicker DatePickerOrderCreateDate;

    @FXML
    private DatePicker DatePickerOrderDeliveryDate;

    @FXML
    private Label LabelBasketInfo;

    @FXML
    private Label LabelOrderGetCode;

    @FXML
    private Label LabelOrderNumber;

    @FXML
    private Label LabelUser;

    @FXML
    private TableColumn<OrderProduct, String> TableColumnCost;

    @FXML
    private TableColumn<OrderProduct, String> TableColumnCount;

    @FXML
    private TableColumn<OrderProduct, String> TableColumnDiscountAmount;

    @FXML
    private TableColumn<OrderProduct, String> TableColumnId;

    @FXML
    private TableColumn<OrderProduct, String> TableColumnPriceWithDiscount;

    @FXML
    private TableColumn<OrderProduct, String> TableColumnTitle;

    @FXML
    private TableColumn<OrderProduct, String> TableColumnTotal;

    @FXML
    private TableView<OrderProduct> TableViewOrderProduct;


    @FXML
    void BtnPrintToPDFAction(ActionEvent event) throws IOException, DocumentException {
        PrintOrderToPDF(currentOrder);
    }

    @FXML
    void BtnOkAction(ActionEvent event) {
        String error = checkFields().toString();
        if (!error.isEmpty()) {
            MessageBox("Ошибка", "Заполните поля", error, Alert.AlertType.ERROR);
            return;
        }
        currentOrder.setStatus(ComboStatus.getValue());
        currentOrder.setPickupPoint(ComboBoxPickupPoint.getValue());
        orderService.update(currentOrder);
        MessageBox("Информация", "", "Данные сохранены успешно", Alert.AlertType.INFORMATION);
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        LabelUser.setText("Вы вошли как " + currentUser.getSecondName() + " " + Manager.currentUser.getFirstName());
        ComboBoxPickupPoint.setItems(FXCollections.observableArrayList(pickupPointService.findAll()));
        ComboStatus.setItems(FXCollections.observableArrayList(statusService.findAll()));

        if (currentOrder.getUser() != null)
            LabelOrderNumber.setText("Заказ №" + currentOrder.getOrderId() + " на имя " + currentOrder.getUser().getSecondName() + " " + currentOrder.getUser().getFirstName());
        else
            LabelOrderNumber.setText("Заказ №" + currentOrder.getOrderId());
        DatePickerOrderCreateDate.setValue(currentOrder.getCreateDate());
        DatePickerOrderDeliveryDate.setValue(currentOrder.getDeliveryDate());
        LabelOrderGetCode.setText("Код выдачи: " + currentOrder.getGetCode());
        ComboStatus.setValue(currentOrder.getStatus());
        ComboBoxPickupPoint.setValue(currentOrder.getPickupPoint());
        setCellValueFactories();
        loadProducts();
    }

    public void loadProducts() {
        List<OrderProduct> orderProducts = orderService.findOne(currentOrder.getOrderId()).getOrderProducts();

        TableViewOrderProduct.getItems().clear();
        for (OrderProduct orderProduct : orderProducts) {
            TableViewOrderProduct.getItems().add(orderProduct);

        }

        LabelBasketInfo.setText("Общая сумма заказа: " + String.format("%.2f", currentOrder.getTotalCostWithDiscount())
                + ". Общий размер скидки: " + String.format("%.2f", currentOrder.getTotalDiscount()) + "%");
    }

    private void setCellValueFactories() {
        TableColumnTitle.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getProduct().getTitle()));
        TableColumnCount.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCount().toString()));
        TableColumnCost.setCellValueFactory(cellData -> new SimpleStringProperty(String.format("%.2f", cellData.getValue().getProduct().getCost())));
        TableColumnDiscountAmount.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getProduct().getDiscountAmount().toString()));
        TableColumnPriceWithDiscount.setCellValueFactory(cellData -> new SimpleStringProperty(String.format("%.2f", cellData.getValue().getProduct().getPriceWithDiscount())));
        TableColumnTotal.setCellValueFactory(cellData -> new SimpleStringProperty(String.format("%.2f", cellData.getValue().getProduct().getPriceWithDiscount() * cellData.getValue().getCount())));
    }

    StringBuilder checkFields() {
        StringBuilder error = new StringBuilder();
        if (ComboStatus.getValue() == null) {
            error.append("Выберите статус\n");
        }
        if (ComboBoxPickupPoint.getValue() == null) {
            error.append("Выберите пункт выдачи\n");
        }
        return error;
    }
}
