module com.onepercent.one_percent {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.onepercent.one_percent to javafx.fxml;
    exports com.onepercent.one_percent;
    opens com.onepercent.one_percent.Controllers to javafx.fxml;
    exports com.onepercent.one_percent.Controllers;
}