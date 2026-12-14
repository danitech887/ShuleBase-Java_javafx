package danitech.shulebase.util;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.function.BiPredicate;
import java.util.function.Function;

public final class TableHelper {
    private TableHelper(){}

    public static <T, V> TableColumn <T, V> addColumn(
            TableView<T> table,
            String header,
            Function<T, V> extractor,
            double minWidth
    ){
        TableColumn<T, V> col = new TableColumn<>(header);
        col.setCellValueFactory(cell -> new SimpleObjectProperty<>(extractor.apply(cell.getValue())));
        col.setMinWidth(minWidth);
        table.getColumns().add(col);
        return col;
    }

    public static <T> FilteredList<T> bindSearch(
            TableView<T> table,
            ObservableList<T> masterData,
            TextField searchField,
            BiPredicate<T, String> matcher
    ){
        FilteredList<T> filtered = new FilteredList<>(masterData,item ->true);
        searchField.textProperty().addListener((obs,oldVal,newVal) -> {
            String query = (newVal == null) ? "" : newVal.trim().toLowerCase();
            filtered.setPredicate(item -> query.isEmpty() || matcher.test(item,query));
        });
        return filtered;
    }

    public static  <T> void configureDefaults(TableView <T> tableView)
    {
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }
}










































