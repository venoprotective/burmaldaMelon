module com.cgvsu {
    requires javafx.controls;
    requires javafx.fxml;
    requires vecmath;
    requires java.desktop;
    requires static org.junit.jupiter.api;
    requires javafx.graphics;


    opens com.cgvsu to javafx.fxml;
    opens com.cgvsu.math;
    opens com.cgvsu.objreader;
    exports com.cgvsu;
    exports com.cgvsu.math;
}
