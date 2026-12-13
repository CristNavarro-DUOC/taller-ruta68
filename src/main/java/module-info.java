module com.tallerruta68 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports com.tallerruta68;
    opens com.tallerruta68 to javafx.fxml;
    opens com.tallerruta68.controller to javafx.fxml;
    opens com.tallerruta68.model to javafx.base;
}
