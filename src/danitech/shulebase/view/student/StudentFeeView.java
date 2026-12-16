package danitech.shulebase.view.student;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.DateHelper;
import danitech.shulebase.util.FormHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Student fee payments & verification view aligned with {@code Fee} ({@code fee}).
 */
public class StudentFeeView {
    public record PaymentRow(
            long id,
            String registrationNo,
            String term,
            int year,
            LocalDate dateOfPayment,
            double amount,
            String modeOfPayment,
            String transactionCode,
            String checkoutId,
            String status
    ) {}

    private final VBox root;

    private final Label expectedFeeValue;
    private final Label amountPaidValue;
    private final Label balanceValue;
    private final Label activeStudentLabel;

    private final ComboBox<String> termCombo;
    private final ComboBox<Integer> yearCombo;
    private final DatePicker paymentDatePicker;
    private final TextField amountField;
    private final ComboBox<String> methodCombo;
    private final TextField transactionCodeField;
    private final TextField checkoutIdField;
    private final ComboBox<String> statusCombo;

    private final TextField searchField;
    private final TableView<PaymentRow> paymentTable;
    private final ObservableList<PaymentRow> paymentList = FXCollections.observableArrayList();

    private String currentRegistrationNo = null;
    private double expectedFee = 0.0;
    private double totalPaid = 0.0;

    private Consumer<PaymentRow> onRecordPayment;
    private Consumer<PaymentRow> onDeletePayment;
    private BiConsumer<PaymentRow, String> onUpdateStatus;

    public StudentFeeView() {
        root = new VBox(14);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f8fafc;");

        activeStudentLabel = new Label("No student selected — select a learner in Personal Details");
        activeStudentLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #475569;");

        expectedFeeValue = new Label("KES 0.00");
        amountPaidValue = new Label("KES 0.00");
        balanceValue = new Label("KES 0.00");

        VBox expectedCard = createSummaryCard("Expected Fee", expectedFeeValue, "#0f172a", "#ffffff");
        VBox paidCard = createSummaryCard("Confirmed Paid", amountPaidValue, "#15803d", "#f0fdf4");
        VBox balanceCard = createSummaryCard("Balance Due", balanceValue, "#b91c1c", "#fef2f2");

        HBox summaryRow = new HBox(14, expectedCard, paidCard, balanceCard);
        HBox.setHgrow(expectedCard, Priority.ALWAYS);
        HBox.setHgrow(paidCard, Priority.ALWAYS);
        HBox.setHgrow(balanceCard, Priority.ALWAYS);

        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.35);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        VBox formCard = new VBox(10);
        formCard.setPadding(new Insets(16));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Record Fee Payment (fee)");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        termCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        termCombo.setValue("Term 1");

        int yr = DateHelper.currentYear();
        yearCombo = new ComboBox<>(FXCollections.observableArrayList(yr - 1, yr, yr + 1));
        yearCombo.setValue(yr);

        HBox termYearRow = new HBox(10,
                FormHelper.labeledField("Term *", termCombo),
                FormHelper.labeledField("Year *", yearCombo)
        );
        HBox.setHgrow(termYearRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(termYearRow.getChildren().get(1), Priority.ALWAYS);

        paymentDatePicker = new DatePicker(LocalDate.now());

        amountField = new TextField();
        amountField.setPromptText("Amount (KES)");

        methodCombo = new ComboBox<>(FXCollections.observableArrayList("M-Pesa", "Bank Transfer", "Cash", "Cheque"));
        methodCombo.setValue("M-Pesa");

        transactionCodeField = new TextField();
        transactionCodeField.setPromptText("M-Pesa / Bank Transaction Code");

        checkoutIdField = new TextField();
        checkoutIdField.setPromptText("Optional Checkout ID");

        statusCombo = new ComboBox<>(FXCollections.observableArrayList("Confirmed", "Pending", "Rejected"));
        statusCombo.setValue("Confirmed");

        Button savePaymentBtn = new Button("Save Payment");
        savePaymentBtn.setMaxWidth(Double.MAX_VALUE);
        savePaymentBtn.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        savePaymentBtn.setOnAction(e -> handleSavePayment());

        Button clearBtn = new Button("Clear");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setStyle(
                "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; " +
                        "-fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        clearBtn.setOnAction(e -> clearForm());

        HBox actionRow = new HBox(10, savePaymentBtn, clearBtn);
        HBox.setHgrow(savePaymentBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        formCard.getChildren().addAll(
                formTitle,
                termYearRow,
                FormHelper.labeledField("Payment Date *", paymentDatePicker),
                FormHelper.labeledField("Amount (KES) *", amountField),
                FormHelper.labeledField("Mode of Payment *", methodCombo),
                FormHelper.labeledField("Transaction Code", transactionCodeField),
                FormHelper.labeledField("Checkout ID", checkoutIdField),
                FormHelper.labeledField("Verification Status *", statusCombo),
                actionRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        VBox historyCard = new VBox(12);
        historyCard.setPadding(new Insets(16));
        historyCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label historyTitle = new Label("Payment History & Verification");
        historyTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        searchField = new TextField();
        searchField.setPromptText("Filter by term, mode, status, or transaction code...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button confirmBtn = new Button("Confirm");
        confirmBtn.setStyle(
                "-fx-background-color: #dcfce7; -fx-text-fill: #15803d; " +
                        "-fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        confirmBtn.setOnAction(e -> changeSelectedStatus("Confirmed"));

        Button rejectBtn = new Button("Reject");
        rejectBtn.setStyle(
                "-fx-background-color: #fef3c7; -fx-text-fill: #b45309; " +
                        "-fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        rejectBtn.setOnAction(e -> changeSelectedStatus("Rejected"));

        Button deletePaymentBtn = new Button("Delete");
        deletePaymentBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 11; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deletePaymentBtn.setOnAction(e -> handleDeletePayment());

        HBox tableBar = new HBox(8, searchField, confirmBtn, rejectBtn, deletePaymentBtn);
        tableBar.setAlignment(Pos.CENTER_LEFT);

        paymentTable = new TableView<>();
        TableHelper.configureDefaults(paymentTable);
        VBox.setVgrow(paymentTable, Priority.ALWAYS);

        TableHelper.addColumn(paymentTable, "Date", PaymentRow::dateOfPayment, 95);
        TableHelper.addColumn(paymentTable, "Term", PaymentRow::term, 70);
        TableHelper.addColumn(paymentTable, "Year", PaymentRow::year, 60);
        TableHelper.addColumn(paymentTable, "Amount (KES)", r -> String.format("%,.2f", r.amount()), 105);
        TableHelper.addColumn(paymentTable, "Mode", PaymentRow::modeOfPayment, 100);
        TableHelper.addColumn(paymentTable, "Tx Code", PaymentRow::transactionCode, 110);
        TableHelper.addColumn(paymentTable, "Status", PaymentRow::status, 85);

        paymentTable.setItems(TableHelper.bindSearch(paymentTable, paymentList, searchField, (row, q) ->
                (row.term() != null && row.term().toLowerCase().contains(q))
                        || (row.modeOfPayment() != null && row.modeOfPayment().toLowerCase().contains(q))
                        || (row.status() != null && row.status().toLowerCase().contains(q))
                        || (row.transactionCode() != null && row.transactionCode().toLowerCase().contains(q))
        ));

        historyCard.getChildren().addAll(historyTitle, tableBar, paymentTable);
        splitPane.getItems().addAll(formScroll, historyCard);

        root.getChildren().addAll(activeStudentLabel, summaryRow, splitPane);
    }

    private VBox createSummaryCard(String title, Label valueLabel, String valueColor, String bgColor) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        valueLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + valueColor + ";");

        VBox card = new VBox(6, titleLabel, valueLabel);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setStyle(
                "-fx-background-color: " + bgColor + "; -fx-background-radius: 8; " +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 8;"
        );
        return card;
    }

    private void handleSavePayment() {
        if (currentRegistrationNo == null || currentRegistrationNo.isBlank()) {
            AlertHelper.warn("No Student Selected", "Select a student in Personal Details first.");
            return;
        }
        Double amount = FormHelper.parsePositiveDouble(amountField.getText());
        if (amount == null || amount <= 0 || paymentDatePicker.getValue() == null
                || termCombo.getValue() == null || yearCombo.getValue() == null) {
            AlertHelper.warn("Invalid Payment Data", "Enter a valid positive amount, date, term, and year.");
            return;
        }
        PaymentRow payment = new PaymentRow(
                0,
                currentRegistrationNo,
                termCombo.getValue(),
                yearCombo.getValue(),
                paymentDatePicker.getValue(),
                amount,
                methodCombo.getValue(),
                transactionCodeField.getText().trim(),
                checkoutIdField.getText().trim(),
                statusCombo.getValue()
        );

        if (onRecordPayment != null) {
            onRecordPayment.accept(payment);
        } else {
            paymentList.add(0, payment);
            recalculateTotalsFromList();
            clearForm();
        }
    }

    private void changeSelectedStatus(String newStatus) {
        PaymentRow selected = paymentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a fee payment row first.");
            return;
        }
        if (onUpdateStatus != null) {
            onUpdateStatus.accept(selected, newStatus);
        }
    }

    private void handleDeletePayment() {
        PaymentRow selected = paymentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a payment row to remove.");
            return;
        }
        if (AlertHelper.confirm("Delete Payment", "Remove payment of KES " + String.format("%,.2f", selected.amount()) + "?")) {
            if (onDeletePayment != null) {
                onDeletePayment.accept(selected);
            } else {
                paymentList.remove(selected);
                recalculateTotalsFromList();
            }
        }
    }

    public void setStudentFeeContext(String registrationNo, String studentSummary, double expectedFee, ObservableList<PaymentRow> history) {
        this.currentRegistrationNo = registrationNo;
        this.expectedFee = Math.max(0.0, expectedFee);
        activeStudentLabel.setText(studentSummary);
        paymentList.setAll(history);
        recalculateTotalsFromList();
    }

    private void recalculateTotalsFromList() {
        double paidSum = paymentList.stream()
                .filter(p -> "Confirmed".equalsIgnoreCase(p.status()))
                .mapToDouble(PaymentRow::amount)
                .sum();
        recalculateTotals(expectedFee, paidSum);
    }

    public void recalculateTotals(double expected, double paid) {
        this.expectedFee = Math.max(0.0, expected);
        this.totalPaid = Math.max(0.0, paid);
        double balance = this.expectedFee - this.totalPaid;
        expectedFeeValue.setText(String.format("KES %,.2f", this.expectedFee));
        amountPaidValue.setText(String.format("KES %,.2f", this.totalPaid));
        balanceValue.setText(String.format("KES %,.2f", balance));
    }

    public void clearForm() {
        FormHelper.clearFields(amountField, transactionCodeField, checkoutIdField);
        paymentDatePicker.setValue(LocalDate.now());
        methodCombo.setValue("M-Pesa");
        statusCombo.setValue("Confirmed");
    }

    public void setOnRecordPayment(Consumer<PaymentRow> onRecordPayment) {
        this.onRecordPayment = onRecordPayment;
    }

    public void setOnDeletePayment(Consumer<PaymentRow> onDeletePayment) {
        this.onDeletePayment = onDeletePayment;
    }

    public void setOnUpdateStatus(BiConsumer<PaymentRow, String> onUpdateStatus) {
        this.onUpdateStatus = onUpdateStatus;
    }

    public Node getRoot() {
        return root;
    }
}
