package danitech.shulebase.util;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;



public final class FormHelper {
    private FormHelper(){}

    public static VBox labeledField(String labelText, Control input){
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold;");
        input.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, label,input);
    }

    public static boolean isBlank(TextInputControl field){
            return field.getText() ==null || field.getText().trim().isEmpty();

    }

    public static Double parsePositiveDouble(String raw){
        if (raw == null || raw.trim().isEmpty()) return null;

        try {
            double val = Double.parseDouble(raw.trim());
            return  val >= 0 ? val : null;
        } catch (NumberFormatException e){
            return null;
        }
    }

    public static void clearFields(TextInputControl... fields){
        for (TextInputControl f : fields){
            f.clear();
        }
    }

}



