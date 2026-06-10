package app;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.media.AudioClip;

public class DeleteAccountController implements Initializable { // implements Initializable interface
    private Stage stage; // create stage
    private Scene scene; // create scene
    // set buzzer sfx file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // DeleteAccount page attributes
    @FXML
    private ComboBox<String> cbDeleteAcc;
    private String[] account; // account array to store the accounts to display in ComboBox

    @FXML
    private TextField tfDeleteAcc;

    @FXML
    private TextArea taDeleteBox;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnDeleteBack;

    private User currUser; // create variable for User.java class
    private ATM currAtm; // create variable for ATM.java class
    private sqlquery sql; // create variable for sqlquery.java class

    private int comboChoice = 0; // create new variable for combobox dropdown, set to 0

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        currUser = holder.getUser(); // call getUser() method from callClass.java
        currAtm = holder.getATM();
        sql = holder.getSQL();
        account = new String[currUser.numAccounts()]; // set account to the user's number of accounts

        for (int i = 0; i < currUser.numAccounts(); i++) // loop through every account a user havee
        {
            account[i] = currUser.getAcctUUID(i); // get the accountuuid for each account
        }

        cbDeleteAcc.getItems().addAll(account); // display all the accountuuids in the combobox UI
        cbDeleteAcc.setOnAction(this::displayDelete); // upon selection of combobox value, call displayDelete() method
    }

    // Only accepts numeric input
    public void checkDeleteInput(KeyEvent event) { // on key typed
        TextField input = ((TextField) event.getSource()); // set event to TextField
        if (!(event.getCharacter()).matches("[0-9]")) { // if character typed don't match numbers 0-9
            input.setText(""); // clear text
            input.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick colour
        } else {
            input.setStyle("-fx-border-color: transparent"); // clear highlight
        }
    }

    // Delete acc
    public void deleteAccount(ActionEvent event) { // on button clicked
        String cbDeleteAccVal = cbDeleteAcc.getValue(); // get value of combobox dropdown selected
        String tfDeleteAccVal = tfDeleteAcc.getText(); // get text of TextField: tfDeleteAcc
        Alert alert = new Alert(AlertType.CONFIRMATION); // create confirmation alert
        DialogPane dialogPane = alert.getDialogPane(); // get dialog pane
        dialogPane.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // set its css
        alert.setTitle("Delete Account"); // set title text
        alert.setHeaderText("You are about to delete account"); // set header text
        alert.setContentText("Confirm deletion of account " + cbDeleteAccVal + " ?"); // set content text
        // If OK clicked, perform the following
        if (alert.showAndWait().get() == ButtonType.OK) {
            // If re-typed account number is same as initially chosen account, delete will
            // succeed
            if (cbDeleteAccVal.equals(tfDeleteAccVal)) {
                // Backend code here
                for (int i = 0; i < currUser.numAccounts(); i++) // loop through every account
                {
                    if (cbDeleteAcc.getValue() == account[i]) // set comboChoice value
                    {
                        comboChoice = i;
                    }
                }
                // calls the method deleteAccount() from ATM.java, passing in the following
                // parameters
                currAtm.deleteAccount(comboChoice, tfDeleteAccVal, sql, currUser);
                taDeleteBox.setText(tfDeleteAccVal + " account has been deleted."); // display messgae
                // Remove deleted account from Combo Box
                cbDeleteAcc.getItems().remove(comboChoice);
            }
            // If re-typed account number is different from initially chosen account, delete
            // will fail
            else {
                taDeleteBox.setText("Deletion failed. Account numbers do not match.");
            }
        }
        buzzer.play(); // play buzzer sfx
    }

    // Display delete
    public void displayDelete(ActionEvent event) { // combochoice dropdown value selected
        tfDeleteAcc.setVisible(true); // set to visible
        btnDelete.setVisible(true);
    }

    // Navigation to Settings
    public void switchToSettings(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Settings.fxml")); // load resource Settings.fxml
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play buzzer sfx
    }

}
