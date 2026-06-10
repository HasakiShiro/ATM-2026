package app;

import java.io.IOException;
import java.math.BigDecimal;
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
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;

public class TransferSelfController implements Initializable {
    private Stage stage;
    private Scene scene;
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // Transfer self page attributes
    @FXML
    private TextField tfTSAmount;

    @FXML
    private TextField tfTSBalance;

    @FXML
    private ComboBox<String> cbTSFromAccount;

    @FXML
    private ComboBox<String> cbTSToAccount;
    private String[] account = { "Acc 1", "Acc 2" };

    @FXML
    private TextArea taTSBox;

    @FXML
    private Button btnTS;

    @FXML
    private Label labelTSBalance;

    @FXML
    private TextField tfTSMemo;

    @FXML
    private Button btnTSBack;

    private User currUser;
    private ATM currAtm;
    private sqlquery sql;
    private Bank theBank;

    // set default values to 0
    private int comboChoiceFrom = 0;
    private int comboChoiceTo = 0;

    // Initialize
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // declaring an instance of the callClass object
        callClass holder = callClass.getInstance();
        // retrieve user object from callClass
        currUser = holder.getUser();
        // retrieve atm object from callClass
        currAtm = holder.getATM();
        // retrieve sql object from callClass
        sql = holder.getSQL();
        // retrieve bank object from callClass
        theBank = holder.getBank();
        // initalize number of accounts
        account = new String[currUser.numAccounts()];

        for (int i = 0; i < currUser.numAccounts(); i++) {
            account[i] = currUser.getAcctUUID(i); // set the account number to the retrieved acc UUID
        }

        // adds the transfer self account UUIDs to the items list
        cbTSFromAccount.getItems().addAll(account);
        // sets event handler to display transfer self for transfer self from account
        cbTSFromAccount.setOnAction(this::displayTransferSelf);
        // adds the transfer to account UUIDs to the items list
        cbTSToAccount.getItems().addAll(account);
        // sets event handler to display transfer self for transfer self to account
        cbTSToAccount.setOnAction(this::displayTransferSelf);
    }

    // Display the different limit types
    public void displayTransferSelf(ActionEvent event) {
        // If both account ComboBoxes are not empty
        if (cbTSFromAccount.getValue() != null && cbTSToAccount.getValue() != null) {
            // set the textfields/buttons/labels all to visible
            tfTSAmount.setVisible(true);
            tfTSBalance.setVisible(true);
            btnTS.setVisible(true);
            labelTSBalance.setVisible(true);
            tfTSMemo.setVisible(true);

            for (int i = 0; i < currUser.numAccounts(); i++) {
                if (cbTSFromAccount.getValue() == account[i]) {
                    comboChoiceFrom = i; // setting the index of the selected account
                }
            }

            for (int i = 0; i < currUser.numAccounts(); i++) {
                if (cbTSToAccount.getValue() == account[i]) {
                    comboChoiceTo = i; // setting the index of the selected account
                }
            }

            // get current user account balance based on selected combo choice
            double bal = currUser.getAcctBalance(comboChoiceFrom);
            // set the text field to only take in 2dp
            tfTSBalance.setText(String.format("%.2f", bal));
        }
    }

    // Only accepts numeric and . input
    public void checkTSInput(KeyEvent event) {
        TextField input = ((TextField) event.getSource());
        if (!(event.getCharacter()).matches("[0-9.]")) {
            input.setText("");
            taTSBox.setText("Please enter a number");
            input.setStyle("-jfx-focus-color: firebrick");
        } else {
            input.setStyle("-fx-border-color: transparent");
        }
    }

    // Transfer Self
    public void transferSelf(ActionEvent event) {
        // If TextField "Enter Amount" is empty or 0 or .
        if (tfTSAmount.getText().equals("") || tfTSAmount.getText().equals("0") || tfTSAmount.getText().equals(".")) {
            tfTSAmount.setStyle("-jfx-focus-color: firebrick");
            tfTSAmount.setStyle("-jfx-unfocus-color: firebrick");
            taTSBox.setText("Amount must be greater than 0");
        }
        // Fulfills all prior checks
        else {
            // This set of code checks if the two account are different.
            String cbTSFromAccountVal = cbTSFromAccount.getValue();
            String cbTSToAccountVal = cbTSToAccount.getValue();
            // If both accounts are different
            if (cbTSFromAccountVal != cbTSToAccountVal) {
                // converting string to double data type for the textfields
                double TransferSelfAmount = Double.parseDouble(tfTSAmount.getText());
                double balanceAmount = Double.parseDouble(tfTSBalance.getText());
                // If amount is more than 2dp
                if (BigDecimal.valueOf(TransferSelfAmount).scale() > 2) {
                    taTSBox.setText("Only up to 2 decimal places is allowed.");
                }
                // If amount > balance
                else if (TransferSelfAmount > balanceAmount) {
                    taTSBox.setText("Transfer unsuccessful, insufficient funds.");
                    tfTSAmount.setStyle("-jfx-focus-color: firebrick");
                    tfTSAmount.setStyle("-jfx-unfocus-color: firebrick");
                }
                // If amount <= balance
                else {
                    // transfer funds between users
                    currAtm.transferFunds(currUser, sql, theBank, comboChoiceFrom, comboChoiceTo, TransferSelfAmount);
                    // set the text format to 2dp
                    tfTSBalance.setText(String.format("%.2f", balanceAmount - TransferSelfAmount));
                    // get the transfer self from account number
                    String TSFromAcc = cbTSFromAccount.getValue();
                    // get the transfer self to account number
                    String TSToAcc = cbTSToAccount.getValue();
                    taTSBox.setText("Transfer from " + TSFromAcc + " to " + TSToAcc + " successful.");
                    tfTSAmount.setStyle("-fx-border-color: transparent");
                }
            }
            // If both accounts are the same
            else {
                taTSBox.setText("Invalid transfer. Must be different accounts.");
                tfTSAmount.setStyle("-fx-border-color: transparent");
            }
        }
        buzzer.play();
    }

    // Navigation
    public void switchToHome(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Home.fxml")); // get the resource Home.fxml
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Home.fxml")); // load resource Home.fxml
        root = loader.load();
        // Call another controller's (HomeController) method .displayName(), and pass in
        // the data from here
        HomeController homeController = loader.getController();
        homeController.displayName(); // display name
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set scene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // loads css
        buzzer.play(); // play sound effect
    }

}
