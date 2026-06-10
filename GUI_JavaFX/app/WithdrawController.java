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

public class WithdrawController implements Initializable {
    private Stage stage;
    private Scene scene;
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // Withdraw Page attributes
    @FXML
    private TextField tfWithdrawAmount;

    @FXML
    private TextField tfWithdrawBalance;

    @FXML
    private ComboBox<String> cbWithdrawAccount;
    private String[] account;

    @FXML
    private TextArea taWithdrawBox;

    @FXML
    private Button btnWithdraw;

    @FXML
    private Label labelWithdrawBalance;

    @FXML
    private TextField tfWithdrawMemo;

    @FXML
    private Button btnWithdrawBack;

    private User currUser;
    private ATM currAtm;
    private sqlquery sql;
    private Bank theBank;

    private double withdrawLimit;
    // default combo choice to 0
    private int comboChoice = 0;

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
        // adds the withdraw account UUIDs to the items list
        cbWithdrawAccount.getItems().addAll(account);
        // sets event handler to display withdraw account
        cbWithdrawAccount.setOnAction(this::displayAccount);
    }

    // Display the different limit types
    public void displayAccount(ActionEvent event) {
        // set the textfields/buttons/labels all to visible
        btnWithdraw.setVisible(true);
        tfWithdrawAmount.setVisible(true);
        tfWithdrawBalance.setVisible(true);
        labelWithdrawBalance.setVisible(true);
        tfWithdrawMemo.setVisible(true);

        for (int i = 0; i < currUser.numAccounts(); i++) {
            if (cbWithdrawAccount.getValue() == account[i]) {
                comboChoice = i; // setting the index of the selected account
            }
        }
        // get current user account balance based on combo choice
        double bal = currUser.getAcctBalance(comboChoice);
        // set the text format to 2dp
        tfWithdrawBalance.setText(String.format("%.2f", bal));
    }

    // Only accepts numeric and . input
    public void checkWithdrawInput(KeyEvent event) {
        TextField input = ((TextField) event.getSource());
        if (!(event.getCharacter()).matches("[0-9.]")) {
            input.setText("");
            taWithdrawBox.setText("Please enter a number");
            input.setStyle("-jfx-focus-color: firebrick");
        } else {
            input.setStyle("-fx-border-color: transparent");
        }
    }

    // Withdraw
    public void withdraw(ActionEvent event) {
        // If TextField "Enter Amount" is empty or 0 or .
        if (tfWithdrawAmount.getText().equals("") || tfWithdrawAmount.getText().equals("0")
                || tfWithdrawAmount.getText().equals(".")) {
            tfWithdrawAmount.setStyle("-jfx-focus-color: firebrick");
            tfWithdrawAmount.setStyle("-jfx-unfocus-color: firebrick");
            taWithdrawBox.setText("Amount must be greater than 0");
        }
        // Fulfills all prior checks
        else {
            double withdrawAmount = Double.parseDouble(tfWithdrawAmount.getText());
            double balanceAmount = Double.parseDouble(tfWithdrawBalance.getText());
            // If amount is more than 2dp
            if (BigDecimal.valueOf(withdrawAmount).scale() > 2) {
                taWithdrawBox.setText("Only up to 2 decimal places is allowed.");
            }
            // If amount > balance
            else if (withdrawAmount > balanceAmount) {
                taWithdrawBox.setText("Withdraw unsuccessful, insufficient funds.");
                tfWithdrawAmount.setStyle("-jfx-focus-color: firebrick");
                tfWithdrawAmount.setStyle("-jfx-unfocus-color: firebrick");
            }
            // If amount <= balance
            else {
                // get memo text
                String memo = tfWithdrawMemo.getText();
                // call the withdraw funds function
                currAtm.withdrawFunds(currUser, sql, theBank, comboChoice, withdrawAmount, balanceAmount, memo);
                // set the text format to 2dp
                tfWithdrawBalance.setText(String.format("%.2f", balanceAmount - withdrawAmount));
                // set withdraw limit based on the updated withdraw limit
                setWithdrawLimit(currUser.getWithdrawLimit(comboChoice));
                taWithdrawBox.setText("Withdraw successful. Your remaining limit is $"
                        + String.format("%.2f", currUser.getWithdrawLimit(comboChoice)));
                tfWithdrawAmount.setStyle("-fx-border-color: transparent");
            }
        }
        buzzer.play(); // play sound effects
    }

    public double getWithdrawLimit() {
        return this.withdrawLimit; // get withdraw limit
    }

    public void setWithdrawLimit(double amt) {
        this.withdrawLimit = amt; // set withdraw limit
    }

    // Navigation
    public void switchToHome(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/FXML/Home.fxml")); // get the resource Home.fxml
        // Call another controller's (HomeController) method .displayName(), and pass in
        // the data from here
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXML/Home.fxml")); // load resource Home.fxml
        root = loader.load();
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
