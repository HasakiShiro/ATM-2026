package app;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.media.AudioClip;

public class ChangePinController {
    private Stage stage; // create stage
    private Scene scene; // create scene
    // set buzzer sfx to following file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // all attributes of ChangePin page
    @FXML
    private PasswordField pwCurrent;

    @FXML
    private PasswordField pwNew;

    @FXML
    private PasswordField pwConfirmNew;

    @FXML
    private Button btnChangePin;

    @FXML
    private Button btnChangeBack;

    private User currUser; // create variable for User.java
    private ATM currAtm; // create variable for ATM.java
    private sqlquery sql; // create variable for sqlquery.java
    private Bank currBank; // create variable for Bank.java
    private sha256 hashing; // create variable for sha256.java

    // Only accepts numeric input
    public void checkChangePinInput(KeyEvent event) { // on key typed
        PasswordField input = ((PasswordField) event.getSource()); // set event to PasswordField
        if (!(event.getCharacter()).matches("[0-9]")) { // if typed character does not match numbers 0-9
            input.setText(""); // clear whole text
            input.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick colour
        } else {
            input.setStyle("-fx-border-color: transparent"); // clear highlight
        }
    }

    // Change pin
    public void changePin(ActionEvent event) throws IOException { // on button click
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        currUser = holder.getUser(); // call getUser() method from callClass.java
        currAtm = holder.getATM();
        sql = holder.getSQL();
        currBank = holder.getBank();
        hashing = holder.getHashing();
        // If current pin matches, and new pins match and pin length is 6
        if (pwNew.getText().equals(pwConfirmNew.getText()) && pwNew.getText().length() == 6
                && currAtm.changePassword(pwCurrent.getText(), pwNew.getText(), hashing, currBank, currUser, sql)) {
            Parent root = FXMLLoader.load(getClass().getResource("/FXML/Settings.fxml")); // load resource Settings.fxml
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set the stage
            scene = new Scene(root); // create scene
            stage.setScene(scene); // set scene
            stage.show(); // display scene
            // CSS file
            scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // load css
            Alert alert = new Alert(AlertType.INFORMATION); // create alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // loockup OK button of alert
            okButton.setId("btnOk"); // set its id
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set dialogpane id
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // apply
                                                                                                              // css to
                                                                                                              // dialogPane
            alert.setHeaderText("Success"); // set header text
            alert.setContentText("Your PIN has been changed successfully"); // set content text
            alert.show(); // display alert
        }
        // If pwNew or pwConfirmNew TextFields is empty
        else if (pwNew.getText().equals("")) {
            Alert alert = new Alert(AlertType.WARNING); // create warning alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup ok button of alert
            okButton.setId("btnOk"); // set its id
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // apply
                                                                                                              // its css
            alert.setContentText("Please enter new PINs"); // set content text
            alert.show(); // display alert
            pwNew.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick color
            pwConfirmNew.setStyle("-jfx-focus-color: firebrick");
            pwNew.setStyle("-jfx-unfocus-color: firebrick");
            pwConfirmNew.setStyle("-jfx-unfocus-color: firebrick");
        }
        // If PIN not 6 digits long
        else if (pwNew.getText().length() != 6) {
            Alert alert = new Alert(AlertType.WARNING); // create warning alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup ok button of alert
            okButton.setId("btnOk"); // set its id
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // apply
                                                                                                              // its css
            alert.setHeaderText("PIN must be 6 digits long"); // set its header text
            alert.show(); // display the alert
        }
        // If current pin doesn't matches, or new pins don't match, or pin length not 6
        else {
            Alert alert = new Alert(AlertType.WARNING); // create warning alert
            Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK); // lookup OK button of alert
            okButton.setId("btnOk"); // set its id
            // Set the font style of Alert
            DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
            dialogPane.setId("tfDialogPane"); // set its id
            dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // apply
                                                                                                              // its css
            alert.setHeaderText("Please try again"); // set its header text
            alert.setContentText("Incorrect PIN / PIN does not match"); // set its content text
            alert.show(); // display alert
            pwNew.setStyle("-fx-border-color: transparent"); // clear the highlight
            pwConfirmNew.setStyle("-fx-border-color: transparent");
        }
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Settings
    public void switchToSettings(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Settings.fxml")); // load resource Settings.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // apply css
        buzzer.play(); // play buzzer sfx
    }

}
