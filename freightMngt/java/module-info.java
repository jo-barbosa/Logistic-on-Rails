module sem3.pi.projeto {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires com.oracle.database.jdbc;
    requires java.naming;

    // Exporta o pacote onde está o AppGUI
    exports uiFM;

    // Abre para o JavaFX
    opens uiFM to javafx.fxml;
}