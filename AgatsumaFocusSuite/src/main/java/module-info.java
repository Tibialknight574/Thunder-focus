module com.zenitsu.focus {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires javafx.media;
    requires com.google.gson;

    opens com.zenitsu.focus to javafx.fxml;
    exports com.zenitsu.focus;
}
