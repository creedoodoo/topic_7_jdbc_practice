module com.studentcrud {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.studentcrud to javafx.fxml;
    exports com.studentcrud;
}
