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
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;

public class TransferOthersController implements Initializable {
    private Stage stage;
    private Scene scene;
    AudioClip buzzer = new AudioClip(getClass().getResource("/sfx/btnClick.mp3").toExternalForm());

    // Transfer others page attributes
    @FXML
    private TextField tfTOAmount;

    @FXML
    private TextField tfTOBalance;

    @FXML
    private ComboBox<String> cbTOFromAccount;
    private String[] account;

    @FXML
    private TextField tfTOToAccount;

    @FXML
    private TextArea taTOBox;

    @FXML
    private Button btnTO;

    @FXML
    private Label labelTOBalance;

    @FXML
    private TextField tfTOMemo;

    @FXML
    private Label labelTOTransfer;

    @FXML
    private RadioButton rbTOLocal;

    @FXML
    private RadioButton rbTOOverseas;

    @FXML
    private ToggleGroup tgTOTransferMode;

    @FXML
    private Button btnTOBack;

    private User currUser;
    private ATM currAtm;
    private sqlquery sql;
    private Bank theBank;

    private int comboChoice = 0; // default comboChoice to 0
    private int localOrOverseas = 0; // default localOrOverseas to 0

    // creating overseas/local transfer variables
    private double overseasTransfer;
    private double localTransfer;

    public void setLocalTransferLimit(double amt) {
        this.localTransfer = amt; // setting local transfer limit to the amount entered
    }

    public double getLocalTransferLimit() {
        return this.localTransfer; // return local transfer limit
    }

    public void setOverseasTransferLimit(double amt) {
        this.overseasTransfer = amt; // setting overseas transfer limit to the amount entered
    }

    public double getOverseasTransferLimit() {
        return this.overseasTransfer; // return overseas transfer limit
    }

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

        // adds the transfer to account UUIDs to the items list
        cbTOFromAccount.getItems().addAll(account);
        // sets event handler to display transfer others to others from account
        cbTOFromAccount.setOnAction(this::displayTransferOthers);
    }

    // Display the different limit types
    public void displayTransferOthers(ActionEvent event) {
        // If both account ComboBoxes are not empty
        if (cbTOFromAccount.getValue() != null) {
            // set the textfields/buttons/labels/radioButton all to visible
            tfTOAmount.setVisible(true);
            tfTOBalance.setVisible(true);
            btnTO.setVisible(true);
            labelTOBalance.setVisible(true);
            tfTOMemo.setVisible(true);
            labelTOTransfer.setVisible(true);
            rbTOLocal.setVisible(true);
            rbTOOverseas.setVisible(true);

            for (int i = 0; i < currUser.numAccounts(); i++) {
                if (cbTOFromAccount.getValue() == account[i]) {
                    comboChoice = i; // setting the index of the selected account
                }
            }

            // get user account balance based on the dropdown list selection
            double bal = currUser.getAcctBalance(comboChoice);
            // setting the text for balance to a format of 2dp
            tfTOBalance.setText(String.format("%.2f", bal));
        }
    }

    // Only accepts numeric input
    public void checkTOAccInput(KeyEvent event) {
        TextField input = ((TextField) event.getSource());
        if (!(event.getCharacter()).matches("[0-9]")) {
            input.setText("");
            taTOBox.setText("Please enter a number");
            input.setStyle("-jfx-focus-color: firebrick");
        } else {
            input.setStyle("-fx-border-color: transparent");
        }
    }

    // Only accepts numeric and . input
    public void checkTOInput(KeyEvent event) {
        TextField input = ((TextField) event.getSource());
        if (!(event.getCharacter()).matches("[0-9.]")) {
            input.setText("");
            taTOBox.setText("Please enter a number");
            input.setStyle("-jfx-focus-color: firebrick");
        } else {
            input.setStyle("-fx-border-color: transparent");
        }
    }

    // Transfer Others
    public void transferOthers(ActionEvent event) {
        // Detects which Radio Button is selected
        if (rbTOLocal.isSelected()) {
            localOrOverseas = 1;
        } else if (rbTOOverseas.isSelected()) {
            localOrOverseas = 2;
        }
        // get the account number from which account to transfer to which
        String cbTOFromAccountVal = cbTOFromAccount.getValue();
        // get transfer to others account amount
        String tfTOToAccountVal = tfTOToAccount.getText();
        // Gets the selected value of the Radio Button group (Local/Overseas)
        RadioButton selectedRadioButton = (RadioButton) tgTOTransferMode.getSelectedToggle();
        // return the value of selected radio button
        String tgTOTransferModeVal = selectedRadioButton.getText();
        // check if account exists with database and save it as a variable
        String[] accountExist = sql.ifAccountExists();
        boolean ifExists = false; // set default to false
        boolean ifExistsAccount = false; // set default to false
        for (int i = 0; i < currUser.numAccounts(); i++) {
            if (tfTOToAccount.getText().equals(account[i])) {
                ifExists = true; // set to true if it is own account
            }
        }

        for (int i = 1; i < accountExist.length; i++) {
            if (tfTOToAccount.getText().equals(accountExist[i])) {
                ifExistsAccount = true; // set it to true if the account to transfer to exists
            }
        }
        // If To Account TextField is left blank
        if (tfTOToAccountVal.equals("")) {
            taTOBox.setText("Invalid transfer. Must be different accounts.");
            tfTOToAccount.setStyle("-jfx-focus-color: firebrick");
            tfTOToAccount.setStyle("-jfx-unfocus-color: firebrick");
            tfTOAmount.setStyle("-fx-border-color: transparent");
        }
        // Fulfills prior checks
        else {
            // This set of code checks if the two account are different.
            // If TextField "Enter Amount" is empty or 0 or .
            if (tfTOAmount.getText().equals("") || tfTOAmount.getText().equals("0")
                    || tfTOAmount.getText().equals(".")) {
                tfTOAmount.setStyle("-jfx-focus-color: firebrick");
                tfTOAmount.setStyle("-jfx-unfocus-color: firebrick");
                taTOBox.setText("Amount must be greater than 0");
            }
            // If both accounts are different
            else if (!cbTOFromAccountVal.equals(tfTOToAccountVal)) {
                // converting transfer to others amount to a double data type
                double toAmount = Double.parseDouble(tfTOAmount.getText());
                // converting transfer to others balance to a double data type
                double toBalance = Double.parseDouble(tfTOBalance.getText());
                // If amount is more than 2dp
                if (BigDecimal.valueOf(toAmount).scale() > 2) {
                    taTOBox.setText("Only up to 2 decimal places is allowed.");
                }
                // If amount > balance
                else if (toAmount > toBalance) {
                    taTOBox.setText("Transfer unsuccessful, insufficient funds.");
                    tfTOAmount.setStyle("-jfx-focus-color: firebrick");
                    tfTOAmount.setStyle("-jfx-unfocus-color: firebrick");
                }
                // If amount <= balance
                else if (!ifExists && ifExistsAccount) {
                    // get the transfer to others account number
                    String toAcct = tfTOToAccount.getText();
                    // updating the transfer account limit and transactions
                    boolean boo = currAtm.transferAcct(currUser, sql, theBank, comboChoice, toAcct, toAmount, toBalance,
                            localOrOverseas);
                    // get the transfer others from account number
                    String TSFromAcc = cbTOFromAccount.getValue();
                    // get the amount transferred to others account amount
                    String TSToAcc = tfTOToAccount.getText();
                    // If haven't reach limit
                    if (boo) {
                        // format text field to 2dp
                        tfTOBalance.setText(String.format("%.2f", toBalance - toAmount));
                        if (localOrOverseas == 1) { // local
                            // set local transfer limit
                            setLocalTransferLimit(currUser.findTransferLimit(comboChoice, localOrOverseas));
                        } else if (localOrOverseas == 2) { // overseas
                            // set overseas transfer limit
                            setOverseasTransferLimit(currUser.findTransferLimit(comboChoice, localOrOverseas));
                        }
                        // display the remaining limit
                        taTOBox.setText(tgTOTransferModeVal + " transfer from " + TSFromAcc + " to " + TSToAcc
                                + " successful. \nYour remaining limit is $"
                                + String.format("%.2f", currUser.findTransferLimit(comboChoice, localOrOverseas)));
                        tfTOAmount.setStyle("-fx-border-color: transparent");
                    }
                    // If limit reached
                    else {
                        taTOBox.setText("You have reached your daily limit");
                        tfTOAmount.setStyle("-fx-border-color: transparent");
                    }

                }
                // cannot transfer to own account
                else if (ifExists) {
                    taTOBox.setText("You cannot transfer to your own account");
                    tfTOAmount.setStyle("-fx-border-color: transparent");
                }
                // if account don exist
                else if (!ifExistsAccount) {
                    taTOBox.setText("Account does not exist");
                    tfTOAmount.setStyle("-fx-border-color: transparent");
                }
            }
            // If both accounts are the same
            else {
                taTOBox.setText("Invalid transfer. Must be different accounts.");
                tfTOAmount.setStyle("-fx-border-color: transparent");
            }

        }
        buzzer.play(); // play sound effect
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
