package danitech.shulebase.view.config;

import danitech.shulebase.util.AlertHelper;
import danitech.shulebase.util.FormHelper;
import danitech.shulebase.util.TableHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class TimetableView {
    public record TimetableRow(
            long id,
            String term,
            int year,
            String dayOfWeek,
            String periodLabel,
            String timeSlot,
            String gradeName,
            String streamName,
            String learningArea,
            long learningAreaId,
            long slotId,
            String teacherId,
            String assignedTeacher,
            boolean published
    ) {}

    private static final List<String> DAYS_OF_WEEK = List.of(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    );

    private static final List<String> PERIOD_PRESETS = List.of(
            "Lesson 1 (08:00 - 08:40)",
            "Lesson 2 (08:40 - 09:20)",
            "Lesson 3 (09:20 - 10:00)",
            "Lesson 4 (10:20 - 11:00)",
            "Lesson 5 (11:00 - 11:40)",
            "Lesson 6 (11:40 - 12:20)",
            "Lesson 7 (13:20 - 14:00)",
            "Lesson 8 (14:00 - 14:40)"
    );

    private final SplitPane root;

    // Form Controls (Left)
    private final ComboBox<String> dayCombo;
    private final ComboBox<String> termCombo;
    private final ComboBox<Integer> yearCombo;
    private final ComboBox<String> periodPresetCombo;
    private final TextField timeSlotField;
    private final ComboBox<String> gradeCombo;
    private final ComboBox<String> streamCombo;
    private final ComboBox<String> learningAreaCombo;
    private final ComboBox<String> teacherCombo;
    private final CheckBox publishedCheckBox;

    // Filter & Table Controls (Right)
    private final ComboBox<String> dayFilterCombo;
    private final ComboBox<String> gradeFilterCombo;
    private final ComboBox<String> streamFilterCombo;
    private final TextField searchField;
    private final TableView<TimetableRow> timetableTable;
    private final ObservableList<TimetableRow> masterList = FXCollections.observableArrayList();
    private final FilteredList<TimetableRow> filteredList;

    private Long editingLessonId = null;
    private Map<String, Long> learningAreaIdsByName = Map.of();
    private Map<String, String> teacherIdsByOption = Map.of();

    private Consumer<TimetableRow> onSaveLesson;
    private Consumer<TimetableRow> onDeleteLesson;

    public TimetableView() {
        root = new SplitPane();
        root.setDividerPositions(0.36);
        root.setStyle("-fx-background-color: #f8fafc;");

        // ================= LEFT: LESSON SCHEDULING FORM =================
        VBox formCard = new VBox(11);
        formCard.setPadding(new Insets(18));
        formCard.setStyle("-fx-background-color: white;");

        Label formTitle = new Label("Class Timetable Slot");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label formSubtitle = new Label("Assign CBC learning areas and teachers to class periods with clash checks.");
        formSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        formSubtitle.setWrapText(true);

        dayCombo = new ComboBox<>(FXCollections.observableArrayList(DAYS_OF_WEEK));
        dayCombo.setValue("Monday");
        termCombo = new ComboBox<>(FXCollections.observableArrayList("Term 1", "Term 2", "Term 3"));
        termCombo.setValue(danitech.shulebase.util.DateHelper.inferCurrentTerm());
        int currentYear = java.time.Year.now().getValue();
        yearCombo = new ComboBox<>(FXCollections.observableArrayList(
                currentYear - 1, currentYear, currentYear + 1));
        yearCombo.setValue(currentYear);

        periodPresetCombo = new ComboBox<>(FXCollections.observableArrayList(PERIOD_PRESETS));
        periodPresetCombo.setPromptText("Select period slot");
        periodPresetCombo.setOnAction(e -> applyPeriodPreset());

        timeSlotField = new TextField();
        timeSlotField.setPromptText("e.g. 08:00 - 08:40");

        gradeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "PP1", "PP2",
                "Grade 1", "Grade 2", "Grade 3",
                "Grade 4", "Grade 5", "Grade 6",
                "Grade 7", "Grade 8", "Grade 9"
        ));
        gradeCombo.setPromptText("Select grade");

        streamCombo = new ComboBox<>(FXCollections.observableArrayList("A", "B", "C"));
        streamCombo.setPromptText("Stream");

        HBox classRow = new HBox(10,
                FormHelper.labeledField("Grade *", gradeCombo),
                FormHelper.labeledField("Stream *", streamCombo)
        );
        HBox.setHgrow(classRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(classRow.getChildren().get(1), Priority.ALWAYS);

        learningAreaCombo = new ComboBox<>(FXCollections.observableArrayList(
                "Mathematics",
                "English",
                "Kiswahili",
                "Integrated Science",
                "Social Studies",
                "Agriculture & Nutrition",
                "Pre-Technical Studies",
                "Creative Arts & Sports",
                "Religious Education (CRE)",
                "Life Skills Education"
        ));
        learningAreaCombo.setEditable(true);
        learningAreaCombo.setPromptText("Select a school learning area");
        learningAreaCombo.setEditable(false);

        teacherCombo = new ComboBox<>();
        teacherCombo.setEditable(true);
        teacherCombo.setPromptText("Select or enter assigned teacher");
        teacherCombo.setEditable(false);
        publishedCheckBox = new CheckBox("Publish this timetable entry");

        Button saveBtn = new Button("Save Lesson Slot");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle(
                "-fx-background-color: #2563eb; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> handleSave());

        Button clearBtn = new Button("Clear / New");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setStyle(
                "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; " +
                        "-fx-font-weight: bold; -fx-padding: 9 14; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        clearBtn.setOnAction(e -> resetForm());

        HBox buttonRow = new HBox(10, saveBtn, clearBtn);
        HBox.setHgrow(saveBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        formCard.getChildren().addAll(
                formTitle,
                formSubtitle,
                FormHelper.labeledField("Day of Week *", dayCombo),
                new HBox(10,
                        FormHelper.labeledField("Term *", termCombo),
                        FormHelper.labeledField("Year *", yearCombo)),
                FormHelper.labeledField("Period Preset *", periodPresetCombo),
                FormHelper.labeledField("Time Range *", timeSlotField),
                classRow,
                FormHelper.labeledField("Learning Area / Activity *", learningAreaCombo),
                FormHelper.labeledField("Assigned Teacher", teacherCombo),
                publishedCheckBox,
                buttonRow
        );

        ScrollPane formScroll = new ScrollPane(formCard);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        // ================= RIGHT: MASTER TIMETABLE GRID =================
        VBox tableCard = new VBox(12);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0;");

        Label tableTitle = new Label("School Class Timetable");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        dayFilterCombo = new ComboBox<>();
        dayFilterCombo.getItems().add("All Days");
        dayFilterCombo.getItems().addAll(DAYS_OF_WEEK);
        dayFilterCombo.setValue("All Days");
        dayFilterCombo.setPrefWidth(125);

        gradeFilterCombo = new ComboBox<>();
        gradeFilterCombo.getItems().add("All Grades");
        gradeFilterCombo.getItems().addAll(gradeCombo.getItems());
        gradeFilterCombo.setValue("All Grades");
        gradeFilterCombo.setPrefWidth(125);

        streamFilterCombo = new ComboBox<>(FXCollections.observableArrayList("All Streams", "A", "B", "C"));
        streamFilterCombo.setValue("All Streams");
        streamFilterCombo.setPrefWidth(120);

        searchField = new TextField();
        searchField.setPromptText("Search learning area, teacher, or room...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button deleteBtn = new Button("Delete Slot");
        deleteBtn.setStyle(
                "-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; " +
                        "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> handleDelete());

        HBox toolbar = new HBox(8, dayFilterCombo, gradeFilterCombo, streamFilterCombo, searchField, deleteBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        timetableTable = new TableView<>();
        TableHelper.configureDefaults(timetableTable);
        VBox.setVgrow(timetableTable, Priority.ALWAYS);

        TableHelper.addColumn(timetableTable, "Day", TimetableRow::dayOfWeek, 95);
        TableHelper.addColumn(timetableTable, "Period", TimetableRow::periodLabel, 95);
        TableHelper.addColumn(timetableTable, "Time", TimetableRow::timeSlot, 105);
        TableHelper.addColumn(timetableTable, "Class", r -> r.gradeName() + " " + r.streamName(), 100);
        TableHelper.addColumn(timetableTable, "Learning Area", TimetableRow::learningArea, 150);
        TableHelper.addColumn(timetableTable, "Teacher", TimetableRow::assignedTeacher, 145);

        filteredList = new FilteredList<>(masterList, row -> true);
        timetableTable.setItems(filteredList);

        dayFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        gradeFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        streamFilterCombo.valueProperty().addListener((obs, o, n) -> applyFilters());
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());

        timetableTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });

        tableCard.getChildren().addAll(tableTitle, toolbar, timetableTable);
        root.getItems().addAll(formScroll, tableCard);
    }

    private void applyPeriodPreset() {
        String preset = periodPresetCombo.getValue();
        if (preset == null) return;

        int openParen = preset.indexOf('(');
        int closeParen = preset.indexOf(')');
        if (openParen >= 0 && closeParen > openParen) {
            timeSlotField.setText(preset.substring(openParen + 1, closeParen).trim());
        }
    }

    private void handleSave() {
        String areaText = readComboText(learningAreaCombo);
        String teacherText = readComboText(teacherCombo);

        if (dayCombo.getValue() == null
                || termCombo.getValue() == null
                || yearCombo.getValue() == null
                || periodPresetCombo.getValue() == null
                || FormHelper.isBlank(timeSlotField)
                || gradeCombo.getValue() == null
                || streamCombo.getValue() == null
                || areaText.isEmpty()
                || !learningAreaIdsByName.containsKey(areaText)) {
            AlertHelper.warn("Incomplete Slot", "Select Term, Year, Day, Period, Time, Grade, Stream, and a configured learning area.");
            return;
        }

        String day = dayCombo.getValue();
        String periodRaw = periodPresetCombo.getValue();
        String periodShort = periodRaw.contains("(")
                ? periodRaw.substring(0, periodRaw.indexOf('(')).trim()
                : periodRaw;
        String timeSlot = timeSlotField.getText().trim();
        String grade = gradeCombo.getValue();
        String stream = streamCombo.getValue();
        String teacherId = teacherIdsByOption.get(teacherText);
        if (!teacherText.isEmpty() && teacherId == null) {
            AlertHelper.warn("Invalid Teacher", "Select a teacher from this school's teacher list.");
            return;
        }
        long ignoreId = editingLessonId == null ? -1 : editingLessonId;

        // 1. Check class double-booking (same Day + Time + Grade + Stream)
        boolean classClash = masterList.stream().anyMatch(r ->
                r.id() != ignoreId
                        && r.dayOfWeek().equalsIgnoreCase(day)
                        && r.term().equalsIgnoreCase(termCombo.getValue())
                        && r.year() == yearCombo.getValue()
                        && r.timeSlot().equalsIgnoreCase(timeSlot)
                        && r.gradeName().equalsIgnoreCase(grade)
                        && r.streamName().equalsIgnoreCase(stream)
        );
        if (classClash) {
            AlertHelper.warn("Class Schedule Clash", grade + " " + stream + " already has a lesson on " + day + " at " + timeSlot + ".");
            return;
        }

        // 2. Check teacher double-booking across streams/grades on same Day + Time
        if (!teacherText.isEmpty()) {
            boolean teacherClash = masterList.stream().anyMatch(r ->
                    r.id() != ignoreId
                            && r.dayOfWeek().equalsIgnoreCase(day)
                            && r.term().equalsIgnoreCase(termCombo.getValue())
                            && r.year() == yearCombo.getValue()
                            && r.timeSlot().equalsIgnoreCase(timeSlot)
                            && teacherId.equals(r.teacherId())
            );
            if (teacherClash) {
                AlertHelper.warn("Teacher Double-Booked", teacherText + " is already scheduled in another class on " + day + " at " + timeSlot + ".");
                return;
            }
        }

        TimetableRow row = new TimetableRow(
                editingLessonId == null ? 0 : editingLessonId,
                termCombo.getValue(),
                yearCombo.getValue(),
                day,
                periodShort,
                timeSlot,
                grade,
                stream,
                areaText,
                learningAreaIdsByName.get(areaText),
                editingLessonId == null ? 0 : timetableTable.getSelectionModel().getSelectedItem().slotId(),
                teacherId,
                teacherText,
                publishedCheckBox.isSelected()
        );

        if (onSaveLesson != null) {
            onSaveLesson.accept(row);
        } else {
            if (editingLessonId == null) {
                masterList.add(new TimetableRow(
                        masterList.size() + 1,
                        row.term(),
                        row.year(),
                        row.dayOfWeek(),
                        row.periodLabel(),
                        row.timeSlot(),
                        row.gradeName(),
                        row.streamName(),
                        row.learningArea(),
                        row.learningAreaId(),
                        row.slotId(),
                        row.teacherId(),
                        row.assignedTeacher(),
                        row.published()
                ));
            } else {
                for (int i = 0; i < masterList.size(); i++) {
                    if (masterList.get(i).id() == editingLessonId) {
                        masterList.set(i, row);
                        break;
                    }
                }
            }
            resetForm();
        }
    }

    private void handleDelete() {
        TimetableRow selected = timetableTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.warn("No Selection", "Select a timetable slot to delete.");
            return;
        }
        if (AlertHelper.confirm("Delete Timetable Slot", "Remove " + selected.learningArea() + " for " + selected.gradeName() + " " + selected.streamName() + "?")) {
            if (onDeleteLesson != null) {
                onDeleteLesson.accept(selected);
            } else {
                masterList.remove(selected);
                resetForm();
            }
        }
    }

    private void populateForm(TimetableRow row) {
        editingLessonId = row.id();
        dayCombo.setValue(row.dayOfWeek());
        for (String preset : PERIOD_PRESETS) {
            if (preset.startsWith(row.periodLabel())) {
                periodPresetCombo.setValue(preset);
                break;
            }
        }
        timeSlotField.setText(row.timeSlot());
        termCombo.setValue(row.term());
        yearCombo.setValue(row.year());
        gradeCombo.setValue(row.gradeName());
        streamCombo.setValue(row.streamName());
        learningAreaCombo.setValue(row.learningArea());
        teacherCombo.setValue(row.assignedTeacher());
        publishedCheckBox.setSelected(row.published());
    }

    public void resetForm() {
        editingLessonId = null;
        dayCombo.setValue("Monday");
        termCombo.setValue(danitech.shulebase.util.DateHelper.inferCurrentTerm());
        yearCombo.setValue(java.time.Year.now().getValue());
        periodPresetCombo.setValue(null);
        timeSlotField.clear();
        learningAreaCombo.setValue(null);
        teacherCombo.setValue(null);
        publishedCheckBox.setSelected(false);
        timetableTable.getSelectionModel().clearSelection();
    }

    private void applyFilters() {
        String dayFilter = dayFilterCombo.getValue();
        String gradeFilter = gradeFilterCombo.getValue();
        String streamFilter = streamFilterCombo.getValue();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        filteredList.setPredicate(row -> {
            if (dayFilter != null && !"All Days".equals(dayFilter) && !dayFilter.equalsIgnoreCase(row.dayOfWeek())) {
                return false;
            }
            if (gradeFilter != null && !"All Grades".equals(gradeFilter) && !gradeFilter.equalsIgnoreCase(row.gradeName())) {
                return false;
            }
            if (streamFilter != null && !"All Streams".equals(streamFilter) && !streamFilter.equalsIgnoreCase(row.streamName())) {
                return false;
            }
            if (!query.isEmpty()) {
                return (row.learningArea() != null && row.learningArea().toLowerCase().contains(query))
                        || (row.assignedTeacher() != null && row.assignedTeacher().toLowerCase().contains(query));
            }
            return true;
        });
    }

    private String readComboText(ComboBox<String> combo) {
        if (combo.isEditable() && combo.getEditor().getText() != null && !combo.getEditor().getText().isBlank()) {
            return combo.getEditor().getText().trim();
        }
        return combo.getValue() != null ? combo.getValue().trim() : "";
    }

    public void setAvailableGradesAndStreams(ObservableList<String> grades, ObservableList<String> streams) {
        gradeCombo.setItems(grades);
        streamCombo.setItems(streams);

        gradeFilterCombo.getItems().setAll("All Grades");
        gradeFilterCombo.getItems().addAll(grades);
        gradeFilterCombo.setValue("All Grades");

        streamFilterCombo.getItems().setAll("All Streams");
        streamFilterCombo.getItems().addAll(streams);
        streamFilterCombo.setValue("All Streams");
    }

    public void setAvailableLearningAreas(Map<String, Long> areas) {
        learningAreaIdsByName = areas != null ? Map.copyOf(areas) : Map.of();
        learningAreaCombo.setItems(FXCollections.observableArrayList(learningAreaIdsByName.keySet()));
    }

    public void setAvailableTeachers(Map<String, String> teachers) {
        teacherIdsByOption = teachers != null ? Map.copyOf(teachers) : Map.of();
        teacherCombo.setItems(FXCollections.observableArrayList(teacherIdsByOption.keySet()));
    }

    public void setTimetableRows(ObservableList<TimetableRow> rows) {
        masterList.setAll(rows);
        applyFilters();
    }

    public void setOnSaveLesson(Consumer<TimetableRow> onSaveLesson) {
        this.onSaveLesson = onSaveLesson;
    }

    public void setOnDeleteLesson(Consumer<TimetableRow> onDeleteLesson) {
        this.onDeleteLesson = onDeleteLesson;
    }

    public Node getRoot() {
        return root;
    }
}