module cl.duocuc.tecnocel {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duocuc.tecnocel to javafx.fxml;
    exports cl.duocuc.tecnocel;
}