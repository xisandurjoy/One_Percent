module com.onepercent.one_percent {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires de.jensd.fx.glyphs.fontawesome;
    requires java.mail;




    opens com.onepercent.one_percent to javafx.fxml;
    exports com.onepercent.one_percent;
    opens com.onepercent.one_percent.Controllers to javafx.fxml;
    exports com.onepercent.one_percent.Controllers;
}