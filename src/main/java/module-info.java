module co.edu.univalle.cincuentazo {
    requires javafx.controls;
    requires javafx.fxml;

    exports co.edu.univalle;
    exports co.edu.univalle.cincuentazo.model;

    opens co.edu.univalle.cincuentazo.controller to javafx.fxml;
}
