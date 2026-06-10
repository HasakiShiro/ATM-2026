package app;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ResourceBundle;

import org.checkerframework.checker.units.qual.Length;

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

public class DepositController implements Initializable { // implements Initializable interface
    private Stage stage; // create stage
    private Scene scene; // cteaye scene
    // set buzzer sfx file
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // Deposit page attributes
    @FXML
    private TextField tfDepositAmount;

    @FXML
    private TextField tfDepositBalance;

    @FXML
    private ComboBox<String> cbDepositAccount;
    private String[] account; // account array to store the accounts to display in ComboBox

    @FXML
    private TextArea taDepositBox;

    @FXML
    private Button btnDeposit;

    @FXML
    private Label labelDepositBalance;

    @FXML
    private TextField tfDepositMemo;

    @FXML
    private Button btnDepositBack;

    private User currUser; // create variable for User.java class
    private ATM currAtm; // create variable for ATM.java class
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

        cbDepositAccount.getItems().addAll(account); // display all accountuuids in combobox UI
        cbDepositAccount.setOnAction(this::displayAccount); // upon selection of combobox value, call displayAccount()
                                                            // method
    }

    // Display the different limit types
    public void displayAccount(ActionEvent event) { // upon selection of combobox value
        tfDepositAmount.setVisible(true); // set to visible
        tfDepositBalance.setVisible(true);
        btnDeposit.setVisible(true);
        labelDepositBalance.setVisible(true);
        tfDepositMemo.setVisible(true);

        for (int i = 0; i < currUser.numAccounts(); i++) // loop through all accounts
        {
            if (cbDepositAccount.getValue() == account[i]) // set comboChoice value
            {
                comboChoice = i;
            }
        }

        double bal = currUser.getAcctBalance(comboChoice); // based on comboChoice value selected, get that account's
                                                           // balance

        tfDepositBalance.setText(String.format("%.2f", bal)); // format balance to 2dp and display it
    }

    // Only accepts numeric and . input
    public void checkDepositInput(KeyEvent event) { // on key typed
        TextField input = ((TextField) event.getSource()); // set event to TextField
        if (!(event.getCharacter()).matches("[0-9.]")) { // if typed characted mdoes not match numbers 0-9 or dot(.)
            input.setText(""); // clear text
            taDepositBox.setText("Please enter a number"); // display message
            input.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick color
        } else {
            input.setStyle("-fx-border-color: transparent"); // clear highlight
        }
    }

    // Deposit
    public void deposit(ActionEvent event) { // on button click
        // If TextField "Enter Amount" is empty or 0 or .
        if (tfDepositAmount.getText().equals("") || tfDepositAmount.getText().equals("0")
                || tfDepositAmount.getText().equals(".")) {
            tfDepositAmount.setStyle("-jfx-focus-color: firebrick"); // highlight firebrick color
            tfDepositAmount.setStyle("-jfx-unfocus-color: firebrick"); // highlight firebrick color
            taDepositBox.setText("Amount must be greater than 0"); // display message
        }
        // Fulfills all prior checks
        else {
            double depositAmount = Double.parseDouble(tfDepositAmount.getText()); // parse the user input amount as a
                                                                                  // double
            double balanceAmount = Double.parseDouble(tfDepositBalance.getText()); // parse the balance as a double
            // If amount is more than 2dp
            if (BigDecimal.valueOf(depositAmount).scale() > 2) {
                taDepositBox.setText("Only up to 2 decimal places is allowed."); // display message
            }
            // Amount is within 2dp
            else {
                // need to do deposit + transactions
                String memo = tfDepositMemo.getText(); // get text from user input memo
                // calls the method depositFunds() from ATM.java, passing in the following input
                // paramters
                currAtm.depositFunds(currUser, sql, comboChoice, depositAmount, balanceAmount, memo);
                // adds amount and balance, displaying new balance in 2dp
                tfDepositBalance.setText(String.format("%.2f", balanceAmount + depositAmount));
                taDepositBox.setText("Deposit successful."); // display message
                tfDepositAmount.setStyle("-fx-border-color: transparent"); // clear highlight
            }
        }
        buzzer.play(); // play buzzer sfx
    }

    public Double getDepositAmount() // get deposit amount
    {
        try {
            return Double.parseDouble(tfDepositAmount.getText()); // parse the user input amount as a double
        } catch (NullPointerException e) { // if NullPointerException
            return 0.0;
        }
    }

    // Navigation to Home
    public void switchToHome(ActionEvent event) throws IOException { // on button click
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Home.fxml"));
        // Call another controller's (HomeController) method .displayName(), and pass in
        // the data from here
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Home.fxml"));
        root = loader.load(); // load resource
        // Calling HomeController's method displayName()
        HomeController homeController = loader.getController();
        homeController.displayName();

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // set stage
        scene = new Scene(root); // create scene
        stage.setScene(scene); // set secene
        stage.show(); // display page
        // CSS file
        scene.getStylesheets().add(getClass().getResource("/app/application.css").toExternalForm()); // set css
        buzzer.play(); // play buzzer sfx
    }

}
