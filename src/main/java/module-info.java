module com.onepercent.one_percent {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;   // ভাল প্র্যাকটিস: graphics যোগ রাখো
    requires java.sql;
    requires de.jensd.fx.glyphs.fontawesome;
    requires java.mail;
    requires java.prefs;
    requires java.desktop;
    requires javafx.swing;
    requires activation;

    // FXML লোডার যাতে কন্ট্রোলার অ্যাক্সেস করতে পারে
    opens com.onepercent.one_percent to javafx.fxml;
    opens com.onepercent.one_percent.Controllers to javafx.fxml;

    // TableView PropertyValueFactory রিফ্লেকশনে Client getter দেখতে পারার জন্য
    opens com.onepercent.one_percent.models to javafx.base;

    // যেগুলো public API হিসেবে রাখতে চাও
    exports com.onepercent.one_percent;
    exports com.onepercent.one_percent.Controllers;
    // models সাধারণত export দরকার পড়ে না; চাইলে:
    // exports com.onepercent.one_percent.models;
}
