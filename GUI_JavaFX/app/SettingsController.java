package app;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.media.AudioClip;

public class SettingsController {
    private Stage stage; // create stage
    private Scene scene; // create scene
    // load buzzer sfx file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // Settings page attributes
    @FXML
    private Button btnSettingsAdd;

    @FXML
    private Button btnSettingsDelete;

    @FXML
    private Button btnSettingsChange;

    @FXML
    private Button btnSettingsLimit;

    @FXML
    private Button btnSettingsBack;

    // Navigation to AddAccount page
    public void switchToAddAccount(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/AddAccount.fxml")); // load resource AddAccount.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to ChangePin page
    public void switchToChangePin(ActionEvent event) throws IOException { // on btn click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/ChangePin.fxml")); // loads resource ChangePin.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to DeleteAccount page
    public void switchToDeleteAccount(ActionEvent event) throws IOException { // on btn click
        // loads resource DeleteAccount.fxml
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/DeleteAccount.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Limit page
    public void switchToLimit(ActionEvent event) throws IOException { // on btn click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Limit.fxml")); // loads resource Limit.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Home page
    public void switchToHome(ActionEvent event) throws IOException { // on btn click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Home.fxml")); // load resource Home.fxml
        // Call another controller's (HomeController) method .displayName(), and pass in
        // the data from here
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Home.fxml")); // get resource Home.fxml
        root = loader.load();
        // Calling HomeController's method displayName()
        HomeController homeController = loader.getController();
        homeController.displayName();

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }
}
