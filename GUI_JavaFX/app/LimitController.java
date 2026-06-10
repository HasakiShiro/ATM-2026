package app;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;

public class LimitController implements Initializable { // implements Initalizable interface
    private Stage stage; // create stage
    private Scene scene; // create scene
    // set buzzer sfx file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // LimitController page attributes
    @FXML
    private ComboBox<String> cbLTransferLimit;
    private String[] limit = { "500", "1000", "1500", "2000" }; // string array of possible limit amount selection

    @FXML
    private ComboBox<String> cbOTransferLimit;

    @FXML
    private ComboBox<String> cbLimitAccount;
    private String[] account; // array to store all accounts

    @FXML
    private TextArea taLimitBox;

    @FXML
    private Button btnLimit;

    @FXML
    private Button btnLimitBack;

    private User currUser; // create variable for User.java class
    private ATM currAtm; // create variable fo ATM.java class
    private sqlquery sql; // create variable for sqlquery.java class

    private int comboChoice = 0; // create variable for combobox dropdown, set to 0

    // Initialize
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        callClass holder = callClass.getInstance(); // singleton, get instance method from callClass.java
        currUser = holder.getUser(); // call getUser() method from callClass.java
        currAtm = holder.getATM();
        sql = holder.getSQL();
        account = new String[currUser.numAccounts()]; // set account to the user's number of accounts

        for (int i = 0; i < currUser.numAccounts(); i++) // loop through every user's accounts
        {
            account[i] = currUser.getAcctUUID(i); // get the accountuuid for each account
        }

        cbLimitAccount.getItems().addAll(account); // display all accountuuids in combobox UI
        cbLimitAccount.setOnAction(this::getType); // upon selection of combobox value, call getType() method
        cbLTransferLimit.getItems().addAll(limit); // add limit array to combobox
        cbOTransferLimit.getItems().addAll(limit); // add limit array to combobox
    }

    // Display the different limit types
    public void getType(ActionEvent event) { // upon selection of combobox value
        btnLimit.setVisible(true); // set to visible
        cbLTransferLimit.setVisible(true);
        cbOTransferLimit.setVisible(true);
        for (int i = 0; i < currUser.numAccounts(); i++) // loop through ever user's accounts
        {
            if (cbLimitAccount.getValue() == account[i]) // set comboChoice value
            {
                comboChoice = i;
            }
        }
        // choice: 1 for Local Transfer Limit, choice: 2 for Overseas Transfer Limit
        taLimitBox.setText("Local Transfer Limit: " + String.format("%.2f", currUser.findTransferLimit(comboChoice, 1))
                + "\nOverseas Transfer Limit: " + String.format("%.2f", currUser.findTransferLimit(comboChoice, 2)));
    }

    // Change the limit for both Local Transfer Limit and Overseas Transfer Limit
    public void changeLimit(ActionEvent event) { // on button click
        for (int i = 0; i < currUser.numAccounts(); i++) // loop through every account
        {
            if (cbLimitAccount.getValue() == account[i]) // set comboChoice value
            {
                comboChoice = i;
            }
        }

        // Change both Local Transfer Limit and Overseas Transfer Limit
        if (cbLTransferLimit.getValue() != null && cbOTransferLimit.getValue() != null) {
            // parse local transfer limit amount as double
            double localTransferLimitVal = Double.parseDouble(cbLTransferLimit.getValue());
            // parse overseas transfer limit amount as double
            double overseasTransferLimitVal = Double.parseDouble(cbOTransferLimit.getValue());
            // call changeTransferLimit() twice from ATM.java, passing in the following
            // parameters
            currAtm.changeTransferLimit(1, comboChoice, localTransferLimitVal, sql, currUser);
            currAtm.changeTransferLimit(2, comboChoice, overseasTransferLimitVal, sql, currUser);
            // call updateLocalLimit() from ATM.java, passing in the following parameters
            currUser.updateLocalLimit(comboChoice, localTransferLimitVal);
            // call updateOverseasLimit() from ATM.java, passing in the following parameters
            currUser.updateOverseasLimit(comboChoice, overseasTransferLimitVal);
            // display message
            taLimitBox.setText("Local Transfer Limit set to " + localTransferLimitVal + "\n"
                    + "Overseas Transfer Limit set to " + overseasTransferLimitVal);
        }
        // Change Local Transfer Limit
        else if (cbLTransferLimit.getValue() != null && cbOTransferLimit.getValue() == null) {
            // parse local transfer limit amount as double
            double localTransferLimitVal = Double.parseDouble(cbLTransferLimit.getValue());
            // call changeTransferLimit() from ATM.java, passing in the following parameters
            currAtm.changeTransferLimit(1, comboChoice, localTransferLimitVal, sql, currUser);
            // call updateLocalLimit() from ATM.java, passing in the following parameters
            currUser.updateLocalLimit(comboChoice, localTransferLimitVal);
            taLimitBox.setText("Local Transfer Limit set to " + localTransferLimitVal); // display message
        }
        // Change Overseas Transfer Limit
        else if (cbLTransferLimit.getValue() == null && cbOTransferLimit.getValue() != null) {
            // parse overseas transfer limit amount as double
            double overseasTransferLimitVal = Double.parseDouble(cbOTransferLimit.getValue());
            // call changeTransferLimit() from ATM.java, passing in the following parameters
            currAtm.changeTransferLimit(2, comboChoice, overseasTransferLimitVal, sql, currUser);
            // call updateLocalLimit() from ATM.java, passing in the following parameters
            currUser.updateOverseasLimit(comboChoice, overseasTransferLimitVal);
            taLimitBox.setText("Overseas Transfer Limit set to " + overseasTransferLimitVal); // display messgae
        } else {
            taLimitBox.setText(""); // reset text box message
        }
        buzzer.play(); // play buzzer sfx
    }

    // Navigation to Settings page
    public void switchToSettings(ActionEvent event) throws IOException { // on button click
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
