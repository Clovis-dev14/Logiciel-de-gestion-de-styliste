module com.mycompany.logiciel.projetlogiciel {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs; 

    opens com.mycompany.logiciel.projetlogiciel.controllers to javafx.fxml;
    opens com.mycompany.logiciel.projetlogiciel to javafx.fxml;
    opens com.mycompany.logiciel.projetlogiciel.services to javafx.base;

    opens com.mycompany.logiciel.projetlogiciel.models to javafx.base;

    exports com.mycompany.logiciel.projetlogiciel;
    exports com.mycompany.logiciel.projetlogiciel.controllers;
    
}
