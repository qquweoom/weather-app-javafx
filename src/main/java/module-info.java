module org.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;
    requires org.jfree.jfreechart;
    requires com.google.gson;
    requires redis.clients.jedis;
    requires java.net.http;

    opens org.example to javafx.fxml;
    opens org.example.controllers to javafx.fxml;
    opens org.example.models to com.google.gson;

    exports org.example;
    exports org.example.controllers;
    exports org.example.services;
    exports org.example.models;
    exports org.example.utilities;
}