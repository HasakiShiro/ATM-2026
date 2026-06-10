package app;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.media.AudioClip;

public class AddAccountController {
    private Stage stage; // make new stage
    private Scene scene; // make new scene
    // set buzzer sfx to the following file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // all the attributes of the AddAccount page
    @FXML
    private TextField tfAccName;

    @FXML
    private TextArea taAccBox;

    @FXML
    private Button btnAddAcc;

    @FXML
    private Button btnAddBack;

    private User currUser; // create variable for User.java
    private ATM currAtm; // create variable for ATM.java
    private sqlquery sql; // create variable for sqlquery.java
    private Bank currBank; // create variable for Bank.java
    private Account newAcct; // create variable for Account.java
    private Limit newLimit; // create variable for Limit.java

    // Add account
    public void addAccount(ActionEvent event) {
        String tfAccNameVal = tfAccName.getText(); // get text from TextField: tfAccName
        if (tfAccNameVal.equals("")) { // if empty text
            tfAccName.setStyle("-jfx-focus-color: firebrick"); // change highlight to firebrick colour
            tfAccName.setStyle("-jfx-unfocus-color: firebrick"); // change highlight to firebrick colour
            taAccBox.setText("Please enter an account name"); // set text of TextArea: taAccBox to the following
        } else {
            tfAccName.setStyle("-fx-border-color: transparent"); // remove the firebrick highlight
            callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
            currUser = holder.getUser();
            currAtm = holder.getATM();
            sql = holder.getSQL();
            currBank = holder.getBank();
            newAcct = holder.getAccount();
            newLimit = holder.getLimit();
            // calls the method addNewAccount() from ATM.java, passing in the following
            // parameters
            currAtm.addNewAccount(tfAccNameVal, currBank, currUser, sql, newAcct, newLimit);
            taAccBox.setText(tfAccName.getText() + " account has been added."); // set text of TextArea: taAccBox to the
                                                                                // following
        }
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Settings page
    public void switchToSettings(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Settings.fxml")); // get resource of Settings.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // get the stage of the event
        scene = new Scene(root); // create the scene of Settings.fxml
        stage.setScene(scene); // set the scene of Settings.fxml
        stage.show(); // display the scene
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads the css
        buzzer.play(); // play buzzer sfx
    }

}
