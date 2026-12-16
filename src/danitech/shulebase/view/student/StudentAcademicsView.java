package danitech.shulebase.view.student;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.DateHelper;
import danitech.shulebase.util.FormHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Student CBC & Summative academics view aligned with {@code SubStrandMark} ({@code sub_strand_marks}),
 * {@code LearningAreaMark} ({@code learning_area_marks}), {@code LearnerCompetency} ({@code learner_competency}),
 * and {@code ReportCardComment} ({@code report_card_comment}).
 */
public class StudentAcademicsView {
    public record AcademicRow(
            long id,
            String registrationNo,
            String term,
            int year,
            String subject,
            String strand,
            long subStrandId,
            String subStrand,
            String assessmentType,
            int level,
            String rubricCode,
            double rawScore,
            double score,
            String remark
    ) {}

    public record SummativeRow(
            long id,
            String registrationNo,
            long learningAreaId,
            String learningAreaName,
            String grade,
            String stream,
            String term,
            int year,
            String examType,
            double marks,
            String remark
    ) {}

    public record CompetencyRow(
            long id,
            String registrationNo,
            String subject,
            String term,
            int year,
            String competency,
            int level,
            String comment
    ) {}

    private static final List<String> RUBRIC_OPTIONS = List.of(
            "4 - EE (Exceeding Expectations)",
            "3 - ME (Meeting Expectations)",
            "2 - AE (Approaching Expectations)",
            "1 - BE (Below Expectations)"
    );

    private static final List<String> CORE_COMPETENCIES = List.of(
            "Communication and Collaboration",
            "Critical Thinking and Problem Solving",
            "Creativity and Imagination",
            "Citizenship",
            "Digital Literacy",
            "Learning to Learn",
            "Self-Efficacy"
    );

    private final VBox root;
    private final Label activeStudentLabel;

    private final Label eeCountLabel = new Label("0");
    private final Label meCountLabel = new Label("0");
    private final Label aeCountLabel = new Label("0");
    private final Label beCountLabel = new Label("0");

    // CBC Sub-strand form
    private final ComboBox<String> termCombo;
    private final ComboBox<Integer> yearCombo;
    private final ComboBox<String> subjectCombo;
    private final ComboBox<String> strandCombo;
    private final ComboBox<String> subStrandCombo;
    private final ComboBox<String> assessmentTypeCombo;
    private final ComboBox<String> rubricCombo;
    private final TextField rawScoreField;
    private final TextField scoreField;
    private final TextArea remarksArea;

    // CBC Filter & Table
    private final ComboBox<String> termFilterCombo;
    private final ComboBox<String> areaFilterCombo;
    private final TextField searchField;
    private final TableView<AcademicRow> academicTable;
    private final ObservableList<AcademicRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<AcademicRow> filteredList;

    // Summative form & table
    private final ComboBox<String> sumTermCombo;
    private final ComboBox<Integer> sumYearCombo;
    private final ComboBox<String> sumAreaCombo;
    private final ComboBox<String> sumExamTypeCombo;
    private final TextField sumMarksField;
    private final TextField sumRemarkField;
    private final TableView<SummativeRow> summativeTable;
    private final ObservableList<SummativeRow> summativeList = FXCollections.observableArrayList();

    // Competencies & Report comments
    private final ComboBox<String> compTermCombo;
    private final ComboBox<String> compSubjectCombo;
    private final ComboBox<String> compNameCombo;
    private final ComboBox<String> compLevelCombo;
    private final TextField compCommentField;
    private final TextArea headteacherCommentArea;
    private final TextArea classTeacherCommentArea;
    private final TableView<CompetencyRow> competencyTable;
    private final ObservableList<CompetencyRow> competencyList = FXCollections.observableArrayList();

    private Map<String, Map<String, Map<String, Long>>> cbcHierarchy = Map.of();
    private Map<String, Long> learningAreaIds = Map.of();

    private String currentRegistrationNo = null;
    private String currentGrade = "";
    private String currentStream = "";

    private Consumer<AcademicRow> onSaveCbcMark;
    private Consumer<AcademicRow> onDeleteCbcMark;
    private Consumer<SummativeRow> onSaveSummative;
    private Consumer<SummativeRow> onDeleteSummative;
    private Consumer<CompetencyRow> onSaveCompetency;
    private Consumer<String[]> onSaveReportComment; // [term, year, classTeacherComment, headteacherComment]

    public StudentAcademicsView() {
        root = new VBox(12);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f8fafc;");

        activeStudentLabel = new Label("No student selected — select a learner in Personal Details");
        activeStudentLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #475569;");

        VBox eeCard = createRubricCard("EE (Level 4)", eeCountLabel, "#15803d", "#f0fdf4");
        VBox meCard = createRubricCard("ME (Level 3)", meCountLabel, "#1d4ed8", "#eff6ff");
        VBox aeCard = createRubricCard("AE (Level 2)", aeCountLabel, "#b45309", "#fffbeb");
        VBox beCard = createRubricCard("BE (Level 1)", beCountLabel, "#b91c1c", "#fef2f2");

        HBox summaryRow = new HBox(12, eeCard, meCard, aeCard, beCard);
        HBox.setHgrow(eeCard, Priority.ALWAYS);
        HBox.setHgrow(meCard, Priority.ALWAYS);
        HBox.setHgrow(aeCard, Priority.ALWAYS);
        HBox.setHgrow(beCard, Priority.ALWAYS);

        int yr = DateHelper.currentYear();

        // ================= TAB 1: CBC SUB-STRAND SBA =================
        termCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        termCombo.setValue("Term 1");
        yearCombo = new ComboBox<>(FXCollections.observableArrayList(yr - 1, yr, yr + 1));
        yearCombo.setValue(yr);

        subjectCombo = new ComboBox<>();
        subjectCombo.setPromptText("Select subject");
        subjectCombo.setOnAction(e -> refreshStrands());

        strandCombo = new ComboBox<>();
        strandCombo.setPromptText("Select strand");
        strandCombo.setOnAction(e -> refreshSubStrands());

        subStrandCombo = new ComboBox<>();
        subStrandCombo.setPromptText("Select sub-strand");

        assessmentTypeCombo = new ComboBox<>(FXCollections.observableArrayList("SBA-Written", "SBA-Oral", "SBA-Project", "Practical"));
        assessmentTypeCombo.setEditable(true);
        assessmentTypeCombo.setValue("SBA-Written");

        rubricCombo = new ComboBox<>(FXCollections.observableArrayList(RUBRIC_OPTIONS));
        rubricCombo.setValue(RUBRIC_OPTIONS.get(1));

        rawScoreField = new TextField("0");
        scoreField = new TextField("0");

        remarksArea = new TextArea();
        remarksArea.setPromptText("Teacher competency remarks...");
        remarksArea.setPrefRowCount(2);
        remarksArea.setWrapText(true);

        Button saveCbcBtn = new Button("Save CBC Mark");
        saveCbcBtn.setMaxWidth(Double.MAX_VALUE);
        saveCbcBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        saveCbcBtn.setOnAction(e -> handleSaveCbc());

        Button clearCbcBtn = new Button("Clear");
        clearCbcBtn.setMaxWidth(Double.MAX_VALUE);
        clearCbcBtn.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        clearCbcBtn.setOnAction(e -> resetCbcForm());

        HBox cbcBtnRow = new HBox(10, saveCbcBtn, clearCbcBtn);
        HBox.setHgrow(saveCbcBtn, Priority.ALWAYS);
        HBox.setHgrow(clearCbcBtn, Priority.ALWAYS);

        HBox termYrRow = new HBox(10, FormHelper.labeledField("Term *", termCombo), FormHelper.labeledField("Year *", yearCombo));
        HBox.setHgrow(termYrRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(termYrRow.getChildren().get(1), Priority.ALWAYS);

        HBox scoresRow = new HBox(10, FormHelper.labeledField("Raw Score", rawScoreField), FormHelper.labeledField("Score % *", scoreField));
        HBox.setHgrow(scoresRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(scoresRow.getChildren().get(1), Priority.ALWAYS);

        VBox cbcForm = new VBox(10,
                new Label("CBC Sub-Strand Assessment (sub_strand_marks)"),
                termYrRow,
                FormHelper.labeledField("Subject *", subjectCombo),
                FormHelper.labeledField("Strand *", strandCombo),
                FormHelper.labeledField("Sub-Strand *", subStrandCombo),
                FormHelper.labeledField("Assessment Type", assessmentTypeCombo),
                FormHelper.labeledField("Performance Level (1-4) *", rubricCombo),
                scoresRow,
                FormHelper.labeledField("Remark", remarksArea),
                cbcBtnRow
        );
        cbcForm.setPadding(new Insets(14));
        cbcForm.setStyle("-fx-background-color: white;");
        ScrollPane cbcFormScroll = new ScrollPane(cbcForm);
        cbcFormScroll.setFitToWidth(true);

        termFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Terms", "Term 1", "Term 2", "Term 3"));
        termFilterCombo.setValue("All Terms");
        areaFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Subjects"));
        areaFilterCombo.setValue("All Subjects");
        searchField = new TextField();
        searchField.setPromptText("Search strand, sub-strand, or rubric...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button deleteCbcBtn = new Button("Delete Entry");
        deleteCbcBtn.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;");
        deleteCbcBtn.setOnAction(e -> handleDeleteCbc());

        HBox cbcToolbar = new HBox(8, termFilterCombo, areaFilterCombo, searchField, deleteCbcBtn);
        cbcToolbar.setAlignment(Pos.CENTER_LEFT);

        academicTable = new TableView<>();
        TableHelper.configureDefaults(academicTable);
        VBox.setVgrow(academicTable, Priority.ALWAYS);

        TableHelper.addColumn(academicTable, "Term", AcademicRow::term, 65);
        TableHelper.addColumn(academicTable, "Year", AcademicRow::year, 55);
        TableHelper.addColumn(academicTable, "Subject", AcademicRow::subject, 115);
        TableHelper.addColumn(academicTable, "Strand", AcademicRow::strand, 115);
        TableHelper.addColumn(academicTable, "Sub-Strand", AcademicRow::subStrand, 125);
        TableHelper.addColumn(academicTable, "Type", AcademicRow::assessmentType, 90);
        TableHelper.addColumn(academicTable, "Level", AcademicRow::rubricCode, 60);
        TableHelper.addColumn(academicTable, "Score", AcademicRow::score, 65);
        TableHelper.addColumn(academicTable, "Remark", AcademicRow::remark, 120);

        filteredList = new FilteredList<>(masterList, row -> true);
        academicTable.setItems(filteredList);
        searchField.textProperty().addListener((obs, o, n) -> applyCbcFilters());
        termFilterCombo.valueProperty().addListener((obs, o, n) -> applyCbcFilters());
        areaFilterCombo.valueProperty().addListener((obs, o, n) -> applyCbcFilters());

        VBox cbcRight = new VBox(10, cbcToolbar, academicTable);
        cbcRight.setPadding(new Insets(14));
        cbcRight.setStyle("-fx-background-color: white;");

        SplitPane cbcSplit = new SplitPane(cbcFormScroll, cbcRight);
        cbcSplit.setDividerPositions(0.36);

        // ================= TAB 2: SUMMATIVE EXAM MARKS =================
        sumTermCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        sumTermCombo.setValue("Term 1");
        sumYearCombo = new ComboBox<>(FXCollections.observableArrayList(yr - 1, yr, yr + 1));
        sumYearCombo.setValue(yr);
        sumAreaCombo = new ComboBox<>();
        sumAreaCombo.setPromptText("Select learning area");
        sumExamTypeCombo = new ComboBox<>(FXCollections.observableArrayList("Opener", "Mid Term", "End Term"));
        sumExamTypeCombo.setValue("Mid Term");
        sumMarksField = new TextField();
        sumMarksField.setPromptText("0 - 100");
        sumRemarkField = new TextField();
        sumRemarkField.setPromptText("e.g. Meeting Expectation");

        Button saveSumBtn = new Button("Save Exam Mark");
        saveSumBtn.setMaxWidth(Double.MAX_VALUE);
        saveSumBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        saveSumBtn.setOnAction(e -> handleSaveSummative());

        VBox sumForm = new VBox(10,
                new Label("Summative Exam Marks (learning_area_marks)"),
                FormHelper.labeledField("Term *", sumTermCombo),
                FormHelper.labeledField("Year *", sumYearCombo),
                FormHelper.labeledField("Learning Area *", sumAreaCombo),
                FormHelper.labeledField("Exam Type *", sumExamTypeCombo),
                FormHelper.labeledField("Marks (0-100) *", sumMarksField),
                FormHelper.labeledField("Remark", sumRemarkField),
                saveSumBtn
        );
        sumForm.setPadding(new Insets(14));
        sumForm.setStyle("-fx-background-color: white;");

        summativeTable = new TableView<>();
        TableHelper.configureDefaults(summativeTable);
        VBox.setVgrow(summativeTable, Priority.ALWAYS);
        TableHelper.addColumn(summativeTable, "Term", SummativeRow::term, 70);
        TableHelper.addColumn(summativeTable, "Year", SummativeRow::year, 60);
        TableHelper.addColumn(summativeTable, "Exam", SummativeRow::examType, 90);
        TableHelper.addColumn(summativeTable, "Learning Area", SummativeRow::learningAreaName, 150);
        TableHelper.addColumn(summativeTable, "Marks", SummativeRow::marks, 75);
        TableHelper.addColumn(summativeTable, "Remark", SummativeRow::remark, 180);
        summativeTable.setItems(summativeList);

        Button deleteSumBtn = new Button("Delete Mark");
        deleteSumBtn.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;");
        deleteSumBtn.setOnAction(e -> {
            SummativeRow sel = summativeTable.getSelectionModel().getSelectedItem();
            if (sel != null && onDeleteSummative != null) onDeleteSummative.accept(sel);
        });

        VBox sumRight = new VBox(10, new HBox(10, deleteSumBtn), summativeTable);
        sumRight.setPadding(new Insets(14));
        sumRight.setStyle("-fx-background-color: white;");

        SplitPane sumSplit = new SplitPane(sumForm, sumRight);
        sumSplit.setDividerPositions(0.35);

        // ================= TAB 3: COMPETENCIES & REPORT COMMENTS =================
        compTermCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        compTermCombo.setValue("Term 1");
        compSubjectCombo = new ComboBox<>();
        compSubjectCombo.setEditable(true);
        compSubjectCombo.setPromptText("Subject");
        compNameCombo = new ComboBox<>(FXCollections.observableArrayList(CORE_COMPETENCIES));
        compNameCombo.setEditable(true);
        compNameCombo.setValue(CORE_COMPETENCIES.get(0));
        compLevelCombo = new ComboBox<>(FXCollections.observableArrayList(RUBRIC_OPTIONS));
        compLevelCombo.setValue(RUBRIC_OPTIONS.get(1));
        compCommentField = new TextField();
        compCommentField.setPromptText("Competency observation");

        Button saveCompBtn = new Button("Save Competency");
        saveCompBtn.setMaxWidth(Double.MAX_VALUE);
        saveCompBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        saveCompBtn.setOnAction(e -> handleSaveCompetency());

        classTeacherCommentArea = new TextArea();
        classTeacherCommentArea.setPrefRowCount(2);
        headteacherCommentArea = new TextArea();
        headteacherCommentArea.setPrefRowCount(2);

        Button saveReportBtn = new Button("Save Report Card Comments");
        saveReportBtn.setMaxWidth(Double.MAX_VALUE);
        saveReportBtn.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        saveReportBtn.setOnAction(e -> {
            if (currentRegistrationNo == null || currentRegistrationNo.isBlank()) {
                AlertHelper.warn("No Student Selected", "Select a student first.");
                return;
            }
            if (onSaveReportComment != null) {
                onSaveReportComment.accept(new String[]{
                        compTermCombo.getValue(),
                        String.valueOf(DateHelper.currentYear()),
                        classTeacherCommentArea.getText().trim(),
                        headteacherCommentArea.getText().trim()
                });
            }
        });

        VBox compForm = new VBox(10,
                new Label("Core Competencies (learner_competency)"),
                FormHelper.labeledField("Term *", compTermCombo),
                FormHelper.labeledField("Subject *", compSubjectCombo),
                FormHelper.labeledField("Competency *", compNameCombo),
                FormHelper.labeledField("Level *", compLevelCombo),
                FormHelper.labeledField("Comment", compCommentField),
                saveCompBtn,
                new Label("Report Card Remarks (report_card_comment)"),
                FormHelper.labeledField("Class Teacher Comment", classTeacherCommentArea),
                FormHelper.labeledField("Headteacher Comment", headteacherCommentArea),
                saveReportBtn
        );
        compForm.setPadding(new Insets(14));
        compForm.setStyle("-fx-background-color: white;");
        ScrollPane compFormScroll = new ScrollPane(compForm);
        compFormScroll.setFitToWidth(true);

        competencyTable = new TableView<>();
        TableHelper.configureDefaults(competencyTable);
        TableHelper.addColumn(competencyTable, "Term", CompetencyRow::term, 70);
        TableHelper.addColumn(competencyTable, "Subject", CompetencyRow::subject, 110);
        TableHelper.addColumn(competencyTable, "Competency", CompetencyRow::competency, 180);
        TableHelper.addColumn(competencyTable, "Level", CompetencyRow::level, 60);
        TableHelper.addColumn(competencyTable, "Comment", CompetencyRow::comment, 180);
        competencyTable.setItems(competencyList);

        VBox compRight = new VBox(10, new Label("Recorded Competencies"), competencyTable);
        compRight.setPadding(new Insets(14));
        compRight.setStyle("-fx-background-color: white;");
        VBox.setVgrow(competencyTable, Priority.ALWAYS);

        SplitPane compSplit = new SplitPane(compFormScroll, compRight);
        compSplit.setDividerPositions(0.38);

        TabPane modeTabs = new TabPane(
                new Tab("CBC Sub-Strand Assessment", cbcSplit),
                new Tab("Summative Exam Marks", sumSplit),
                new Tab("Competencies & Report Comments", compSplit)
        );
        modeTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(modeTabs, Priority.ALWAYS);

        root.getChildren().addAll(activeStudentLabel, summaryRow, modeTabs);
    }

    private VBox createRubricCard(String title, Label valueLabel, String color, String bgColor) {
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        valueLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        VBox card = new VBox(6, titleLbl, valueLabel);
        card.setPadding(new Insets(10, 14, 10, 14));
        card.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 8; -fx-border-color: #e2e8f0; -fx-border-radius: 8;");
        return card;
    }

    private void refreshStrands() {
        String subject = subjectCombo.getValue();
        strandCombo.getItems().clear();
        subStrandCombo.getItems().clear();
        if (subject != null && cbcHierarchy.containsKey(subject)) {
            strandCombo.setItems(FXCollections.observableArrayList(cbcHierarchy.get(subject).keySet()));
        }
    }

    private void refreshSubStrands() {
        String subject = subjectCombo.getValue();
        String strand = strandCombo.getValue();
        subStrandCombo.getItems().clear();
        if (subject != null && strand != null
                && cbcHierarchy.containsKey(subject)
                && cbcHierarchy.get(subject).containsKey(strand)) {
            subStrandCombo.setItems(FXCollections.observableArrayList(cbcHierarchy.get(subject).get(strand).keySet()));
        }
    }

    private void handleSaveCbc() {
        if (currentRegistrationNo == null || currentRegistrationNo.isBlank()) {
            AlertHelper.warn("No Student Selected", "Select a student in Personal Details first.");
            return;
        }
        String subject = subjectCombo.getValue();
        String strand = strandCombo.getValue();
        String subStrand = subStrandCombo.getValue();
        if (termCombo.getValue() == null || yearCombo.getValue() == null
                || subject == null || strand == null || subStrand == null || rubricCombo.getValue() == null) {
            AlertHelper.warn("Incomplete Assessment", "Select Term, Year, Subject, Strand, Sub-Strand, and Level.");
            return;
        }
        Double raw = FormHelper.parsePositiveDouble(rawScoreField.getText());
        Double score = FormHelper.parsePositiveDouble(scoreField.getText());
        if (score == null) {
            AlertHelper.warn("Invalid Score", "Enter a numeric score.");
            return;
        }
        long subStrandId = cbcHierarchy.getOrDefault(subject, Map.of())
                .getOrDefault(strand, Map.of())
                .getOrDefault(subStrand, 0L);
        int level = Character.getNumericValue(rubricCombo.getValue().charAt(0));
        String code = switch (level) {
            case 4 -> "EE";
            case 3 -> "ME";
            case 2 -> "AE";
            default -> "BE";
        };
        AcademicRow row = new AcademicRow(
                0,
                currentRegistrationNo,
                termCombo.getValue(),
                yearCombo.getValue(),
                subject,
                strand,
                subStrandId,
                subStrand,
                assessmentTypeCombo.getEditor().getText().trim(),
                level,
                code,
                raw != null ? raw : 0.0,
                score,
                remarksArea.getText().trim()
        );
        if (onSaveCbcMark != null) onSaveCbcMark.accept(row);
    }

    private void handleDeleteCbc() {
        AcademicRow sel = academicTable.getSelectionModel().getSelectedItem();
        if (sel != null && onDeleteCbcMark != null && AlertHelper.confirm("Delete Mark", "Remove " + sel.subStrand() + "?")) {
            onDeleteCbcMark.accept(sel);
        }
    }

    private void handleSaveSummative() {
        if (currentRegistrationNo == null || currentRegistrationNo.isBlank()) {
            AlertHelper.warn("No Student Selected", "Select a student first.");
            return;
        }
        String area = sumAreaCombo.getValue();
        Double marks = FormHelper.parsePositiveDouble(sumMarksField.getText());
        if (area == null || marks == null || sumExamTypeCombo.getValue() == null) {
            AlertHelper.warn("Incomplete Mark", "Select Learning Area, Exam Type, and valid Marks.");
            return;
        }
        long areaId = learningAreaIds.getOrDefault(area, 0L);
        SummativeRow row = new SummativeRow(
                0,
                currentRegistrationNo,
                areaId,
                area,
                currentGrade,
                currentStream,
                sumTermCombo.getValue(),
                sumYearCombo.getValue(),
                sumExamTypeCombo.getValue(),
                marks,
                sumRemarkField.getText().trim()
        );
        if (onSaveSummative != null) onSaveSummative.accept(row);
    }

    private void handleSaveCompetency() {
        if (currentRegistrationNo == null || currentRegistrationNo.isBlank()) {
            AlertHelper.warn("No Student Selected", "Select a student first.");
            return;
        }
        String subj = compSubjectCombo.getEditor().getText().trim();
        String comp = compNameCombo.getEditor().getText().trim();
        if (subj.isEmpty() || comp.isEmpty() || compLevelCombo.getValue() == null) {
            AlertHelper.warn("Incomplete", "Provide Subject, Competency, and Level.");
            return;
        }
        int level = Character.getNumericValue(compLevelCombo.getValue().charAt(0));
        CompetencyRow row = new CompetencyRow(
                0,
                currentRegistrationNo,
                subj,
                compTermCombo.getValue(),
                DateHelper.currentYear(),
                comp,
                level,
                compCommentField.getText().trim()
        );
        if (onSaveCompetency != null) onSaveCompetency.accept(row);
    }

    private void resetCbcForm() {
        strandCombo.setValue(null);
        subStrandCombo.setValue(null);
        rawScoreField.setText("0");
        scoreField.setText("0");
        remarksArea.clear();
    }

    private void applyCbcFilters() {
        String tf = termFilterCombo.getValue();
        String af = areaFilterCombo.getValue();
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        filteredList.setPredicate(r -> {
            if (tf != null && !"All Terms".equals(tf) && !tf.equalsIgnoreCase(r.term())) return false;
            if (af != null && !"All Subjects".equals(af) && !af.equalsIgnoreCase(r.subject())) return false;
            if (!q.isEmpty()) {
                return (r.subject() != null && r.subject().toLowerCase().contains(q))
                        || (r.strand() != null && r.strand().toLowerCase().contains(q))
                        || (r.subStrand() != null && r.subStrand().toLowerCase().contains(q))
                        || (r.rubricCode() != null && r.rubricCode().toLowerCase().contains(q));
            }
            return true;
        });
    }

    private void recalculateRubricCounts() {
        int ee = 0, me = 0, ae = 0, be = 0;
        for (AcademicRow r : masterList) {
            switch (r.level()) {
                case 4 -> ee++;
                case 3 -> me++;
                case 2 -> ae++;
                default -> be++;
            }
        }
        eeCountLabel.setText(String.valueOf(ee));
        meCountLabel.setText(String.valueOf(me));
        aeCountLabel.setText(String.valueOf(ae));
        beCountLabel.setText(String.valueOf(be));
    }

    public void setCbcHierarchy(Map<String, Map<String, Map<String, Long>>> hierarchy) {
        this.cbcHierarchy = hierarchy != null ? hierarchy : Map.of();
        ObservableList<String> subjects = FXCollections.observableArrayList(this.cbcHierarchy.keySet());
        subjectCombo.setItems(subjects);
        compSubjectCombo.setItems(subjects);
        areaFilterCombo.getItems().setAll("All Subjects");
        areaFilterCombo.getItems().addAll(subjects);
        areaFilterCombo.setValue("All Subjects");
    }

    public void setLearningAreaOptions(Map<String, Long> areas) {
        this.learningAreaIds = areas != null ? areas : Map.of();
        sumAreaCombo.setItems(FXCollections.observableArrayList(this.learningAreaIds.keySet()));
    }

    public void setStudentAcademicsContext(
            String registrationNo,
            String grade,
            String stream,
            String summaryBanner,
            ObservableList<AcademicRow> cbcRows,
            ObservableList<SummativeRow> sumRows,
            ObservableList<CompetencyRow> compRows
    ) {
        this.currentRegistrationNo = registrationNo;
        this.currentGrade = grade != null ? grade : "";
        this.currentStream = stream != null ? stream : "";
        activeStudentLabel.setText(summaryBanner);
        masterList.setAll(cbcRows);
        summativeList.setAll(sumRows);
        competencyList.setAll(compRows);
        recalculateRubricCounts();
        applyCbcFilters();
    }

    public void setOnSaveCbcMark(Consumer<AcademicRow> c) { this.onSaveCbcMark = c; }
    public void setOnDeleteCbcMark(Consumer<AcademicRow> c) { this.onDeleteCbcMark = c; }
    public void setOnSaveSummative(Consumer<SummativeRow> c) { this.onSaveSummative = c; }
    public void setOnDeleteSummative(Consumer<SummativeRow> c) { this.onDeleteSummative = c; }
    public void setOnSaveCompetency(Consumer<CompetencyRow> c) { this.onSaveCompetency = c; }
    public void setOnSaveReportComment(Consumer<String[]> c) { this.onSaveReportComment = c; }

    public Node getRoot() {
        return root;
    }
}
